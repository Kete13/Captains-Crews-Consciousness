package kete.fo;

import java.util.*;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;

/**
 * Fleet Command phase 4 (issue #70): losses, wrecks, missing captains, search and rescue.
 *
 * <p>Rules: a protected ship (one that must never be lost for good) that a fleet loses becomes a persistent, discoverable derelict
 * at the defeat site; every other ship is lost as the game decides. Each wreck and each captain is a single record with one state, so it
 * can be recovered or rescued exactly once, by the player or by one of the player's fleets, whichever gets there first. The wreck and
 * the captain exist in the world before the player knows: the player learns of a wreck by finding it or from a returning captain's
 * tracking codes, and of a captain by passing near a distress signal or when the captain comes home.
 */
public final class FleetRecovery{
 private FleetRecovery(){}
 public static final String WRECK="wreck",RECOVERED="recovered",LOST="lost";
 public static final String MISSING="missing",RETURNING="returning",HOME="home",ABOARD="aboard",RESCUED="rescued",DEAD="dead";
 public static final float SURVIVE=.8f,HIDE_MIN=3f,HIDE_MAX=6f,RESCUE_RANGE=300f,DETECT_POD=2500f,DETECT_DAMAGED=4000f,DETECT_SHELTER=6000f;
 /** Live ships seen this session, so a loss can use the real variant. After a reload the stored variant id is used instead. */
 static final Map<String,FleetMemberAPI> live=new HashMap<String,FleetMemberAPI>();
 static void reset(){live.clear();dumped=false;}

 static FleetCommand.World world(){return FleetCommand.world;}
 /** Writes to the game log without ever failing (there is no game in the tests). */
 static void warn(String text){try{com.fs.starfarer.api.Global.getLogger(FleetRecovery.class).warn("Fleet Command: "+text);}catch(Throwable ignored){}}
 /** Wrecks of a captain's fleet that the captain can tell the player about. */
 static final class Reveal{
  int n;final StringBuilder codes=new StringBuilder();
  String text(){return n==0?"":" Tracking codes for "+n+" unrecovered ship"+(n==1?"":"s")+": "+codes+".";}
 }
 /** Marks the unrecovered wrecks of the captain's fleet (lost no later than lostBy) as known to the player. */
 static Reveal reveal(FleetCommand.Captain c,float t,float lostBy){
  Reveal r=new Reveal();
  for(FleetCommand.Wreck w:state().wrecks)if(c.fleetId!=null&&c.fleetId.equals(w.fleetId)&&WRECK.equals(w.state)&&w.day<=lostBy){
   if(w.knownDay<0)w.knownDay=t;r.n++;r.codes.append(r.codes.length()==0?"":"; ").append(w.shipName).append(" at ").append(w.locName==null?"an unknown place":w.locName);
  }
  return r;
 }
 static float now(){return FleetCommand.now();}
 static FleetCommand.State state(){return FleetCommand.state();}
 /** News the player must not miss (a captain found, rescued or home, a wreck found): in the fleet log and on the campaign screen, with the captain's portrait when there is one, opening the fleet in Intel. */
 static void announce(String fleetId,String portrait,String text){
  FleetCommand.Fleet f=FleetCommand.get(fleetId);
  if(f==null){world().tell("Fleet Command: "+text);return;}
  FleetCommand.note(f,text);
  world().announce(f.id,portrait!=null?portrait:f.commanderPortrait,"Fleet Command: "+f.name+" - "+text);
 }
 /** The person of a captain this fleet lost and you have since rescued (or who came home), for the ship of that name; null if none. */
 public static String returnedCaptainFor(String fleetId,String shipName){
  if(fleetId==null||shipName==null)return null;
  for(FleetCommand.Captain c:state().captains)if(fleetId.equals(c.fleetId)&&shipName.equals(c.shipName)&&(RESCUED.equals(c.state)||HOME.equals(c.state))&&c.personId!=null)return c.personId;
  return null;
 }
 static void say(String fleetId,String text){FleetCommand.Fleet f=FleetCommand.get(fleetId);if(f!=null)FleetCommand.note(f,text);else world().tell("Fleet Command: "+text);}

 // ---- watching the fleet ------------------------------------------------------------------------
 /** Called every tick for a fleet that can be seen: remembers where it is and what each ship is. */
 static void observe(FleetCommand.Fleet f,FleetCommand.Handle h){
  FleetCommand.Position p=h.position();if(p!=null){f.lastLoc=p.locId;f.lastLocName=p.locName;f.lastX=p.x;f.lastY=p.y;}
  for(FleetMemberAPI m:h.members()){
   if(m.getId()==null)continue;
   FleetCommand.ShipInfo si=f.info.get(m.getId());if(si==null){si=new FleetCommand.ShipInfo();f.info.put(m.getId(),si);}
   si.name=m.getShipName();
   if(m.getHullSpec()!=null)si.hull=m.getHullSpec().getHullId();
   if(m.getVariant()!=null)si.variant=m.getVariant().getHullVariantId();
   si.prot=world().protectedShip(m);
   if(FleetCommand.eligibleCommander(m)){PersonAPI c=m.getCaptain();si.captainId=c.getId();si.captainName=c.getNameString();world().keepPerson(c);}
   else{si.captainId=null;si.captainName=null;}
   live.put(m.getId(),m);
  }
 }

 // ---- a loss --------------------------------------------------------------------------------------
 /** A well-mixed random source per ship and day, so neighbouring ids do not roll alike. */
 static Random rng(String id){
  long z=id.hashCode()*0x9E3779B97F4A7C15L+(long)(now()*100f)*0xBF58476D1CE4E5B9L;
  z=(z^(z>>>30))*0xBF58476D1CE4E5B9L;z=(z^(z>>>27))*0x94D049BB133111EBL;z^=z>>>31;
  return new Random(z);
 }
 /** A ship left the fleet. Returns what the commander can say about the captain (empty when there is nothing to say). */
 static String shipLost(FleetCommand.Fleet f,String id,String name){
  State s=new State(state());FleetCommand.ShipInfo si=f.info.remove(id);FleetMemberAPI snap=live.remove(id);
  if(si==null)return "";
  Random rng=rng(id);
  if(si.captainId!=null||si.prot)warn("lost ship "+(name==null?si.name:name)+" of "+f.name+": hull "+si.hull+", variant "+si.variant+", protected "+si.prot+", captain "+si.captainName+", last seen "+f.lastLoc+".");
  if(si.prot){
   FleetCommand.Wreck w=new FleetCommand.Wreck();w.id="w"+s.st.nextWreck++;w.shipId=id;w.shipName=name==null?si.name:name;w.hull=si.hull;w.variant=si.variant;w.prot=true;
   w.fleetId=f.id;w.fleetName=f.name;w.locId=f.lastLoc;w.locName=f.lastLocName;w.x=f.lastX;w.y=f.lastY;w.day=now();
   w.entityId=f.lastLoc==null?null:world().spawnWreck(w,snap);
   if(w.entityId==null){w.state=LOST;warn("the wreck of protected ship "+w.shipName+" could not be placed (location "+w.locId+"); it will be tried again.");}
   s.st.wrecks.add(w);
  }
  if(si.captainId==null)return "";
  FleetCommand.Captain c=new FleetCommand.Captain();c.id="c"+s.st.nextCaptain++;c.personId=si.captainId;c.name=si.captainName;c.shipName=name==null?si.name:name;
  c.fleetId=f.id;c.fleetName=f.name;c.locId=f.lastLoc;c.locName=f.lastLocName;c.x=f.lastX;c.y=f.lastY;c.day=now();c.prot=si.prot;
  PersonAPI person=world().person(si.captainId);
  try{c.personality=person==null||person.getPersonalityAPI()==null?null:person.getPersonalityAPI().getId();}catch(RuntimeException e){c.personality=null;}
  try{c.portrait=person==null?null:person.getPortraitSprite();}catch(RuntimeException e){c.portrait=null;}
  boolean lives=si.prot||rng.nextFloat()<FleetSettings.surviveChance();
  float pick=rng.nextFloat();
  c.circumstance=pick<.55f?"pod":pick<.8f||"hyperspace".equals(c.locId)?(pick<.8f?"damaged":"pod"):"shelter";
  c.hideUntil=now()+FleetSettings.hideMin()+rng.nextFloat()*(FleetSettings.hideSpan()-FleetSettings.hideMin());
  c.state=lives&&c.locId!=null?MISSING:DEAD;
  s.st.captains.add(c);
  return c.name+" is unaccounted for.";
 }
 // ---- the world moves on --------------------------------------------------------------------------
 /** Daily upkeep of wrecks and captains, whether or not the player knows about them. */
 static void advance(){
  State s=new State(state());float t=now();
  if(!dumped){dumped=true;dump(s.st);}
  for(FleetCommand.Wreck w:s.st.wrecks)syncWreck(w,t);
  for(FleetCommand.Captain c:s.st.captains)tickCaptain(c,t);
 }
 static boolean dumped;
 /** Writes every wreck and captain record to the game log once per session, so a missing marker can be traced from the log alone. */
 static void dump(FleetCommand.State st){
  warn("records at load: "+st.wrecks.size()+" wreck(s), "+st.captains.size()+" captain(s).");
  for(FleetCommand.Wreck w:st.wrecks)warn("wreck "+w.shipName+" ("+w.hull+") of "+w.fleetName+": state "+w.state+", entity "+w.entityId+", location "+w.locId+" ("+w.locName+") at "+(int)w.x+","+(int)w.y+", lost day "+w.day+", known day "+w.knownDay+", protected "+w.prot+", spawn tries "+w.spawnTries+".");
  for(FleetCommand.Captain c:st.captains)warn("captain "+c.name+" of "+c.fleetName+" (ship "+c.shipName+"): state "+c.state+", location "+c.locId+", lost day "+c.day+", known day "+c.knownDay+", returned day "+c.returnedDay+", protected "+c.prot+".");
 }
 static final int MAX_SPAWN_TRIES=5;
 /** A protected ship's wreck that could not be placed is tried again each day, a few times, so a hero ship is never lost to one failure. */
 static void retrySpawn(FleetCommand.Wreck w){
  if(w.spawnTries>=MAX_SPAWN_TRIES)return;
  w.spawnTries++;
  if(w.locId==null){warn("cannot place the wreck of "+w.shipName+": the fleet's position was never recorded (try "+w.spawnTries+").");return;}
  String id=world().spawnWreck(w,live.get(w.shipId));
  if(id!=null){w.entityId=id;w.state=WRECK;warn("the wreck of "+w.shipName+" was placed on try "+w.spawnTries+".");}
  else if(w.spawnTries>=MAX_SPAWN_TRIES)warn("giving up on placing the wreck of "+w.shipName+" after "+w.spawnTries+" tries (location "+w.locId+").");
 }
 static void syncWreck(FleetCommand.Wreck w,float t){
  if(LOST.equals(w.state)&&w.prot){retrySpawn(w);if(!WRECK.equals(w.state))return;}
  if(!WRECK.equals(w.state))return;
  String st=world().wreckStatus(w.entityId);
  if("gone".equals(st)){warn("the wreck of "+w.shipName+" ("+w.entityId+") is gone, so it is counted as recovered.");w.state=RECOVERED;if(w.knownDay>=0)say(w.fleetId,w.shipName+" has been recovered.");return;}
  if("found".equals(st)&&w.knownDay<0){w.knownDay=t;announce(w.fleetId,null,"Found the wreck of "+w.shipName+" ("+(w.locName==null?"unknown location":w.locName)+"), lost by "+w.fleetName+". It can be recovered.");}
 }
 static float detectRange(String circumstance){return "shelter".equals(circumstance)?DETECT_SHELTER:"damaged".equals(circumstance)?DETECT_DAMAGED:DETECT_POD;}
 static void tickCaptain(FleetCommand.Captain c,float t){
  if(MISSING.equals(c.state)){
   if(world().playerNear(c.locId,c.x,c.y,RESCUE_RANGE)){
    c.state=RESCUED;c.returnedDay=t;c.knownDay=c.knownDay<0?t:c.knownDay;c.waiting=!world().giveOfficer(c.personId);
    Reveal told=reveal(c,t,t);
    announce(c.fleetId,c.portrait,Text.line("rescued",c.personality,c.circumstance,c.name,c.shipName)+told.text()+(c.waiting?" "+c.name+" will join you as soon as there is a berth.":" "+c.name+" has joined your fleet."));
    return;
   }
   if(c.knownDay<0&&world().playerNear(c.locId,c.x,c.y,detectRange(c.circumstance))){
    c.knownDay=t;announce(c.fleetId,c.portrait,Text.line("distress",c.personality,c.circumstance,c.name,c.shipName));
   }
   if(t>=c.hideUntil){c.state=RETURNING;c.eta=t+Math.max(1f,world().journeyDays(c.locId,c.x,c.y));}
  }else if(RETURNING.equals(c.state)){
   if(t>=c.eta)arrive(c,t);
  }else if((HOME.equals(c.state)||RESCUED.equals(c.state))&&c.waiting){
   if(world().giveOfficer(c.personId)){c.waiting=false;announce(c.fleetId,c.portrait,c.name+" has joined your fleet.");}
  }
  if((HOME.equals(c.state)||RESCUED.equals(c.state))&&c.returnedDay>=0)shareWrecks(c,t);
 }
 /** A captain who is back with the player tells them where the ship went down. Covers a rescue made before this was done, and a wreck that was only placed later. */
 static void shareWrecks(FleetCommand.Captain c,float t){
  boolean any=false;
  for(FleetCommand.Wreck w:state().wrecks)if(c.fleetId!=null&&c.fleetId.equals(w.fleetId)&&WRECK.equals(w.state)&&w.knownDay<0&&w.day<=c.returnedDay+0.01f){any=true;break;}
  if(!any)return;
  Reveal told=reveal(c,t,c.returnedDay+0.01f);
  announce(c.fleetId,c.portrait,c.name+" has told you where the ship went down."+told.text());
 }
 static void arrive(FleetCommand.Captain c,float t){
  c.state=HOME;c.returnedDay=t;
  FleetCommand.Fleet f=FleetCommand.get(c.fleetId);c.homeName=f==null?null:f.homeName;
  Reveal told=reveal(c,t,t);
  c.waiting=!world().giveOfficer(c.personId);
  announce(c.fleetId,c.portrait,Text.line("home",c.personality,c.circumstance,c.name,c.shipName)+told.text()+(c.waiting?" "+c.name+" will join you as soon as there is a berth.":" "+c.name+" has rejoined your fleet."));
 }

 // ---- search and rescue ---------------------------------------------------------------------------
 /** Wreck by id, or null. */
 public static FleetCommand.Wreck wreck(String id){for(FleetCommand.Wreck w:state().wrecks)if(w.id.equals(id))return w;return null;}
 public static FleetCommand.Captain captain(String id){for(FleetCommand.Captain c:state().captains)if(c.id.equals(id))return c;return null;}
 /** What the player knows and can act on: wrecks not yet recovered and captains still out there. */
 public static List<FleetCommand.Wreck> knownWrecks(){List<FleetCommand.Wreck> out=new ArrayList<FleetCommand.Wreck>();for(FleetCommand.Wreck w:state().wrecks)if(WRECK.equals(w.state)&&w.knownDay>=0)out.add(w);return out;}
 public static List<FleetCommand.Captain> knownMissing(){List<FleetCommand.Captain> out=new ArrayList<FleetCommand.Captain>();for(FleetCommand.Captain c:state().captains)if(MISSING.equals(c.state)&&c.knownDay>=0)out.add(c);return out;}
 // ---- helper for passing the registry around ------------------------------------------------------
 private static final class State{final FleetCommand.State st;State(FleetCommand.State st){this.st=st;}}

 /** What captains say, by personality and circumstance. */
 public static final class Text{
  private Text(){}
  static final String[] KINDS={"distress","rescued","aboard","home"};
  public static String line(String kind,String personality,String circumstance,String name,String ship){
   String p=FleetDoctrine.normalise(personality),n=name==null?"The captain":name,s=ship==null?"their ship":ship;
   String where="pod".equals(circumstance)?"an escape pod":"shelter".equals(circumstance)?"a planetary shelter":"a drifting, damaged vessel";
   if("distress".equals(kind)){
    String voice="cautious".equals(p)?"\"Please. Keep your distance from anything hostile, but come.\"":"aggressive".equals(p)?"\"Whoever you are, get here. I have a score to settle.\"":"reckless".equals(p)?"\"Ha. Still breathing. Come and get me.\"":"\"This is "+n+". Requesting pickup.\"";
    return "Distress call: "+n+" of "+s+" is alive in "+where+". "+voice;
   }
   if("rescued".equals(kind)||"aboard".equals(kind)){
    String voice="cautious".equals(p)?"\"Thank you. I was beginning to think nobody was coming.\"":"aggressive".equals(p)?"\"About time. Point me at whoever sank "+s+".\"":"reckless".equals(p)?"\"Never doubted you. Where's the next fight?\"":"\"Thank you. "+s+" was lost, but we did what we could.\"";
    return n+" was picked up from "+where+". "+voice;
   }
   String voice="cautious".equals(p)?"\"I came home the careful way. Here is everything I know about where we fell.\"":"aggressive".equals(p)?"\"Walked the whole way. Here is where "+s+" went down; I want it back.\"":"reckless".equals(p)?"\"Made it. Don't ask how. These are the beacon codes for "+s+".\"":"\"Back, and in one piece. I have the beacon codes.\"";
   return n+" made it home on their own from "+where+". "+voice;
  }
 }
}
