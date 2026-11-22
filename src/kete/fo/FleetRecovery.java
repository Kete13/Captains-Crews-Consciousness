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
 static void reset(){live.clear();}

 static FleetCommand.World world(){return FleetCommand.world;}
 static float now(){return FleetCommand.now();}
 static FleetCommand.State state(){return FleetCommand.state();}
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
  if(si.prot){
   FleetCommand.Wreck w=new FleetCommand.Wreck();w.id="w"+s.st.nextWreck++;w.shipId=id;w.shipName=name==null?si.name:name;w.hull=si.hull;w.variant=si.variant;w.prot=true;
   w.fleetId=f.id;w.fleetName=f.name;w.locId=f.lastLoc;w.locName=f.lastLocName;w.x=f.lastX;w.y=f.lastY;w.day=now();
   w.entityId=f.lastLoc==null?null:world().spawnWreck(w,snap);
   if(w.entityId==null)w.state=LOST;
   s.st.wrecks.add(w);
  }
  if(si.captainId==null)return "";
  FleetCommand.Captain c=new FleetCommand.Captain();c.id="c"+s.st.nextCaptain++;c.personId=si.captainId;c.name=si.captainName;c.shipName=name==null?si.name:name;
  c.fleetId=f.id;c.fleetName=f.name;c.locId=f.lastLoc;c.locName=f.lastLocName;c.x=f.lastX;c.y=f.lastY;c.day=now();c.prot=si.prot;
  PersonAPI person=world().person(si.captainId);
  try{c.personality=person==null||person.getPersonalityAPI()==null?null:person.getPersonalityAPI().getId();}catch(RuntimeException e){c.personality=null;}
  try{c.portrait=person==null?null:person.getPortraitSprite();}catch(RuntimeException e){c.portrait=null;}
  boolean lives=si.prot||rng.nextFloat()<SURVIVE;
  float pick=rng.nextFloat();
  c.circumstance=pick<.55f?"pod":pick<.8f||"hyperspace".equals(c.locId)?(pick<.8f?"damaged":"pod"):"shelter";
  c.hideUntil=now()+HIDE_MIN+rng.nextFloat()*(HIDE_MAX-HIDE_MIN);
  c.state=lives&&c.locId!=null?MISSING:DEAD;
  s.st.captains.add(c);
  return c.name+" is unaccounted for.";
 }
 /** A fleet was lost with captains aboard: they are missing again where the fleet was last seen. */
 static void fleetLost(FleetCommand.Fleet f){
  for(FleetCommand.Captain c:state().captains)if(ABOARD.equals(c.state)&&f.id.equals(c.aboard)){
   c.state=MISSING;c.aboard=null;c.locId=f.lastLoc;c.locName=f.lastLocName;c.x=f.lastX;c.y=f.lastY;c.circumstance="damaged";c.hideUntil=now()+HIDE_MIN;
  }
 }
 /** Captains carried by a fleet that rejoins the player are handed over. */
 static String handOver(FleetCommand.Fleet f){
  StringBuilder sb=new StringBuilder();
  for(FleetCommand.Captain c:state().captains)if(ABOARD.equals(c.state)&&f.id.equals(c.aboard)){
   c.state=RESCUED;c.aboard=null;c.returnedDay=now();c.waiting=!world().giveOfficer(c.personId);
   sb.append(sb.length()==0?"":", ").append(c.name).append(c.waiting?" (waiting for a berth)":"");
  }
  return sb.toString();
 }

 // ---- the world moves on --------------------------------------------------------------------------
 /** Daily upkeep of wrecks and captains, whether or not the player knows about them. */
 static void advance(){
  State s=new State(state());float t=now();
  for(FleetCommand.Wreck w:s.st.wrecks)syncWreck(w,t);
  for(FleetCommand.Captain c:s.st.captains)tickCaptain(c,t);
 }
 static void syncWreck(FleetCommand.Wreck w,float t){
  if(!WRECK.equals(w.state))return;
  String st=world().wreckStatus(w.entityId);
  if("gone".equals(st)){w.state=RECOVERED;if(w.knownDay>=0)say(w.fleetId,w.shipName+" has been recovered.");return;}
  if("found".equals(st)&&w.knownDay<0){w.knownDay=t;say(w.fleetId,"Found the wreck of "+w.shipName+" ("+(w.locName==null?"unknown location":w.locName)+"), lost by "+w.fleetName+". It can be recovered.");}
 }
 static float detectRange(String circumstance){return "shelter".equals(circumstance)?DETECT_SHELTER:"damaged".equals(circumstance)?DETECT_DAMAGED:DETECT_POD;}
 static void tickCaptain(FleetCommand.Captain c,float t){
  if(MISSING.equals(c.state)){
   if(world().playerNear(c.locId,c.x,c.y,RESCUE_RANGE)){
    c.state=RESCUED;c.returnedDay=t;c.knownDay=c.knownDay<0?t:c.knownDay;c.waiting=!world().giveOfficer(c.personId);
    say(c.fleetId,Text.line("rescued",c.personality,c.circumstance,c.name,c.shipName)+(c.waiting?" "+c.name+" will join you as soon as there is a berth.":" "+c.name+" has joined your fleet."));
    return;
   }
   if(c.knownDay<0&&world().playerNear(c.locId,c.x,c.y,detectRange(c.circumstance))){
    c.knownDay=t;say(c.fleetId,Text.line("distress",c.personality,c.circumstance,c.name,c.shipName));
   }
   if(t>=c.hideUntil){c.state=RETURNING;c.eta=t+Math.max(1f,world().journeyDays(c.locId,c.x,c.y));}
  }else if(RETURNING.equals(c.state)){
   if(t>=c.eta)arrive(c,t);
  }else if((HOME.equals(c.state)||RESCUED.equals(c.state))&&c.waiting){
   if(world().giveOfficer(c.personId)){c.waiting=false;say(c.fleetId,c.name+" has joined your fleet.");}
  }
 }
 static void arrive(FleetCommand.Captain c,float t){
  c.state=HOME;c.returnedDay=t;
  FleetCommand.Fleet f=FleetCommand.get(c.fleetId);c.homeName=f==null?null:f.homeName;
  StringBuilder codes=new StringBuilder();int n=0;
  for(FleetCommand.Wreck w:state().wrecks)if(c.fleetId.equals(w.fleetId)&&WRECK.equals(w.state)){
   if(w.knownDay<0)w.knownDay=t;n++;codes.append(codes.length()==0?"":"; ").append(w.shipName).append(" at ").append(w.locName==null?"an unknown place":w.locName);
  }
  c.waiting=!world().giveOfficer(c.personId);
  say(c.fleetId,Text.line("home",c.personality,c.circumstance,c.name,c.shipName)+(n==0?"":" Tracking codes for "+n+" unrecovered ship"+(n==1?"":"s")+": "+codes+".")+(c.waiting?" "+c.name+" will join you as soon as there is a berth.":" "+c.name+" has rejoined your fleet."));
 }

 // ---- search and rescue ---------------------------------------------------------------------------
 /** Wreck by id, or null. */
 public static FleetCommand.Wreck wreck(String id){for(FleetCommand.Wreck w:state().wrecks)if(w.id.equals(id))return w;return null;}
 public static FleetCommand.Captain captain(String id){for(FleetCommand.Captain c:state().captains)if(c.id.equals(id))return c;return null;}
 /** What the player knows and can act on: wrecks not yet recovered and captains still out there. */
 public static List<FleetCommand.Wreck> knownWrecks(){List<FleetCommand.Wreck> out=new ArrayList<FleetCommand.Wreck>();for(FleetCommand.Wreck w:state().wrecks)if(WRECK.equals(w.state)&&w.knownDay>=0)out.add(w);return out;}
 public static List<FleetCommand.Captain> knownMissing(){List<FleetCommand.Captain> out=new ArrayList<FleetCommand.Captain>();for(FleetCommand.Captain c:state().captains)if(MISSING.equals(c.state)&&c.knownDay>=0)out.add(c);return out;}
 /** Where to send a fleet for this target, or null when it is not available. */
 static FleetCommand.Place place(String kind,String id){
  if("recover".equals(kind)){FleetCommand.Wreck w=wreck(id);return w==null||!WRECK.equals(w.state)||w.knownDay<0||w.entityId==null?null:world().place(w.entityId);}
  if("rescue".equals(kind)){FleetCommand.Captain c=captain(id);return c==null||!MISSING.equals(c.state)||c.knownDay<0?null:new FleetCommand.Place("pos:"+c.locId+":"+c.x+":"+c.y,"the last known position of "+c.name);}
  return null;
 }
 static String targetName(String kind,String id){
  if("recover".equals(kind)){FleetCommand.Wreck w=wreck(id);return w==null?id:"the wreck of "+w.shipName;}
  FleetCommand.Captain c=captain(id);return c==null?id:c.name;
 }
 /** The fleet is at the target: do the job once. Returns what happened. */
 static String carryOut(FleetCommand.Fleet f,FleetCommand.Handle h,String kind,String id){
  if("recover".equals(kind)){
   FleetCommand.Wreck w=wreck(id);if(w==null||!WRECK.equals(w.state))return "There was nothing left to recover; someone else got there first.";
   FleetCommand.Outcome o=h.visit("recover",w.entityId);
   if(o==null||!o.done)return o==null?"Nothing could be done.":o.text;
   w.state=RECOVERED;
   if(o.shipId!=null){f.shipIds.add(o.shipId);f.shipNames.put(o.shipId,o.shipName==null?w.shipName:o.shipName);}
   return o.text;
  }
  FleetCommand.Captain c=captain(id);if(c==null||!MISSING.equals(c.state))return "There was nobody left to rescue; they had already been picked up.";
  c.state=ABOARD;c.aboard=f.id;if(c.knownDay<0)c.knownDay=now();
  return Text.line("aboard",c.personality,c.circumstance,c.name,c.shipName)+" "+c.name+" is aboard and comes back with the fleet.";
 }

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
