package kete.fo;

import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.DomDriver;

/** Issue #67: Fleet Command phase 1 (registry, creation rules, orders, budget, loss tracking, persistence). Run from the repository root. */
public class FleetCommandTests extends BridgeCrewTests{
 static int ids;
 static class Man{
  final String id,name;boolean ai,player,def;PersonAPI captain;FleetMemberAPI api;
  Man(String name,boolean ai){this.id="m"+(ids++);this.name=name;this.ai=ai;newCaptain();
   api=proxy(FleetMemberAPI.class,(n,t,a)->{if(n.equals("getId"))return id;if(n.equals("getShipName"))return this.name;if(n.equals("getCaptain"))return captain;return null;});}
  void newCaptain(){final String cid="c"+(ids++);final String nm="Cap "+name;captain=proxy(PersonAPI.class,(n,t,a)->{if(n.equals("getId"))return cid;if(n.equals("getNameString"))return nm;if(n.equals("isAICore"))return ai;if(n.equals("isPlayer"))return player;if(n.equals("isDefault"))return def;if(n.equals("getPortraitSprite"))return "graphics/portraits/"+nm+".png";return null;});}
 }
 static class H implements FleetCommand.Handle{
  FleetCommand.Dock nextDock=new FleetCommand.Dock();String restockText="";int docks,restocks;float dockCut;
  java.util.List<FleetShopping.Candidate> offerList=new ArrayList<FleetShopping.Candidate>();FleetCommand.Bought nextBought;int buys;String boughtKey;float upkeepNow=100f;public java.util.List<FleetShopping.Candidate> offers(String b,float ly){return offerList;}public FleetCommand.Bought buyShip(String b,String key){buys++;boughtKey=key;return nextBought;}public float upkeepMonth(){return upkeepNow;}
  java.util.List<FleetShopping.Candidate> ownedList=new ArrayList<FleetShopping.Candidate>();public java.util.List<FleetShopping.Candidate> fleetShips(){return ownedList;}FleetCommand.ShipDrop nextSale;List<String> saleAsked;public FleetCommand.ShipDrop sellShips(String b,List<String> ids,float ly,float cut){saleAsked=ids;return nextSale==null?new FleetCommand.ShipDrop():nextSale;}float rangeNow=12f;static float lastRange;FleetCommand.ShipDrop nextDrop;List<String> dropAsked;public float rangeLY(){return rangeNow;}public FleetCommand.ShipDrop unloadShips(String b,List<String> ids){dropAsked=ids;return nextDrop==null?new FleetCommand.ShipDrop():nextDrop;}FleetCommand.Trip nextTrip;int provisions;float provisionFuel,provisionSpend;String storageText="storage ok";
  public FleetCommand.Trip plan(String b,String sys){return nextTrip;}public FleetCommand.Provision provision(String b,float fuel,float sup,float max){provisions++;FleetCommand.Provision p=new FleetCommand.Provision();if(nextTrip!=null&&provisionFuel>0){nextTrip.fuelHave+=provisionFuel;nextTrip.suppliesHave=Math.max(nextTrip.suppliesHave,nextTrip.supplies);p.spent=provisionSpend;p.text="took fuel from storage.";provisionFuel=0;}return p;}public String storageReport(String b){return storageText;}
  public FleetCommand.Dock dock(String b,float cut){docks++;dockCut=cut;return nextDock;}public String restock(String b){restocks++;return restockText;}
  com.fs.starfarer.api.campaign.SectorEntityToken token;Map<String,FleetCommand.Outcome> outcomes=new HashMap<String,FleetCommand.Outcome>();int surveys;boolean alive=true,arrived,near,docked,engage=true;FleetComms.Link link=FleetComms.UP;FleetDoctrine.Threat threat=FleetDoctrine.Threat.NONE;FleetDoctrine.Condition cond=FleetDoctrine.Condition.FINE;String personality="steady";FleetCommand.Place fallback=new FleetCommand.Place("home","Home Port");float resupplyCost=1000;boolean seeking;float lastMax;int visits;String lastKind,lastTarget;FleetCommand.Outcome outcome=new FleetCommand.Outcome(true,"Salvaged Wreck: 3 supplies.","3 supplies");FleetCommand.Position pos=new FleetCommand.Position("sys","Test system",10f,20f);List<FleetMemberAPI> members=new ArrayList<FleetMemberAPI>();FleetCommand.Place dest;int holds;String where="Test system";
  public boolean alive(){return alive;}public List<FleetMemberAPI> members(){return new ArrayList<FleetMemberAPI>(members);}public boolean arrived(){return arrived;}public boolean idleNow;public boolean idle(){return idleNow;}
  public void sendTo(FleetCommand.Place p){dest=p;arrived=false;}public void hold(){holds++;dest=null;}public int ensured;public String ensuredFor;public String ensuredShip;public int ensuredCaptains;public void ensureCaptains(Map<String,String> c){ensuredCaptains++;}public void ensureCommander(String id,String ship){ensured++;ensuredFor=id;ensuredShip=ship;}public boolean nearPlayer(){return near;}public String where(){return where;}public com.fs.starfarer.api.campaign.SectorEntityToken token(){return token;}
  public FleetComms.Link link(){return link;}public FleetDoctrine.Threat threat(){return threat;}public FleetDoctrine.Condition condition(){return cond;}public String personality(){return personality;}
  public FleetCommand.Place fallback(){return fallback;}public boolean docked(){return docked;}public void posture(boolean e){engage=e;}public void seek(boolean on){seeking=on;}
  public FleetCommand.Outcome visit(String kind,String id){visits++;lastKind=kind;lastTarget=id;FleetCommand.Outcome per=outcomes.get(id);return per!=null?per:outcome;}public String survey(String id){surveys++;return "Surveyed 2 planets.";}public FleetCommand.Position position(){return pos;}
  public float resupply(float max){lastMax=max;float spent=Math.min(max,resupplyCost);cond=FleetDoctrine.Condition.FINE;return spent;}
  public boolean returnToPlayer(){player.addAll(members);members.clear();alive=false;return true;}
 }
 static List<FleetMemberAPI> player;static FleetMemberAPI flagship;static float credits;static boolean enabled,spawnFails,spawnThrows;static long clock;
 static final Map<String,H> live=new HashMap<String,H>();static final Set<String> hidden=new HashSet<String>();static List<String> told=new ArrayList<String>();
 static java.util.Set<String> dealtWith=new java.util.HashSet<String>();static List<FleetCommand.Place> places,systemList,stopList;static int spawned;static String marked;static List<String> sweepList=new ArrayList<String>();static java.util.Set<String> farIds=new java.util.HashSet<String>();
 static final FleetCommand.World fake=new FleetCommand.World(){
  public boolean enabled(){return enabled;}public long timestamp(){return clock;}public String date(){return "day "+clock;}public float days(float s){return s;}
  public float credits(){return credits;}public void charge(float c){credits-=c;}public void refund(float c){credits+=c;}
  public List<FleetMemberAPI> playerShips(){return player;}public FleetMemberAPI flagship(){return flagship;}
  public List<FleetCommand.Place> places(){return places;}public FleetCommand.Place nearestPlace(){return places.isEmpty()?null:places.get(0);}
  public String spawnWreck(FleetCommand.Wreck w,FleetMemberAPI liveShip){if(wreckFails)return null;spawnedWrecks.add(w);lastLive=liveShip;String id="ent"+spawnedWrecks.size();wreckStates.put(id,"present");return id;}
  public String wreckStatus(String id){String s=wreckStates.get(id);return s==null?"gone":s;}
  public PersonAPI person(String id){return kept.get(id);}public void keepPerson(PersonAPI p){kept.put(p.getId(),p);}
  public boolean giveOfficer(String id){if(!berth)return false;given.add(id);return true;}
  public boolean playerNear(String loc,float x,float y,float range){if(loc==null||!loc.equals(playerLoc))return false;float dx=playerX-x,dy=playerY-y;return dx*dx+dy*dy<=range*range;}
  public float journeyDays(String loc,float x,float y){return 10f;}public boolean protectedShip(FleetMemberAPI m){return protectedIds.contains(m.getId());}
  public FleetCommand.Place place(String id){if(id!=null&&id.startsWith("ent"))return new FleetCommand.Place(id,"Wreck site");if(id!=null&&id.startsWith("pos:"))return new FleetCommand.Place(id,"a last known position");for(FleetCommand.Place p:places)if(p.id.equals(id))return p;return null;}
  public List<FleetCommand.Target> targets(){return new ArrayList<FleetCommand.Target>();}
  public boolean poiOpen(String id){return !dealtWith.contains(id);}
  public List<FleetCommand.Place> sweepSystems(){return systemList;}public FleetCommand.Place sweepPlace(String id){return "bad".equals(id)?null:new FleetCommand.Place("pos:"+id+":0:0",id);}public List<String> sweepTargets(String id){return new ArrayList<String>(sweepList);}public boolean tooFar(String id){return farIds.contains(id);}
  public List<FleetCommand.Place> systems(){return systemList;}public List<FleetCommand.Place> stops(String id){return stopList;}
  public com.fs.starfarer.api.campaign.SectorEntityToken markerAt(String loc,float x,float y){marked=loc+":"+x+","+y;return null;}
  public FleetCommand.Handle spawn(String id,String name,List<FleetMemberAPI> ships,PersonAPI commander){
   if(spawnThrows)throw new RuntimeException("boom");if(spawnFails)return null;
   H h=new H();for(FleetMemberAPI m:ships){player.remove(m);h.members.add(m);}live.put(id,h);spawned++;return h;
  }
  public FleetCommand.Handle find(String id){return hidden.contains(id)?null:live.get(id);}
  public void tell(String text){told.add(text);}
  public List<FleetCommand.Place> bases(){return baseList;}public FleetCommand.Place base(String id){for(FleetCommand.Place p:baseList)if(p.id.equals(id))return p;return null;}
  public List<FleetCommand.Place> exploreSystems(String b,float ly){H.lastRange=ly;return exploreList;}
 };
 static List<FleetCommand.Place> baseList=new ArrayList<FleetCommand.Place>(),exploreList=new ArrayList<FleetCommand.Place>();
 static void setup(){
  init();persistent.remove(FleetCommand.KEY);FleetCommand.world=fake;FleetCommand.upkeep=m->300f;// 10 credits a day per ship
  player=new ArrayList<FleetMemberAPI>();flagship=null;credits=200000;enabled=true;spawnFails=spawnThrows=false;clock=1;live.clear();hidden.clear();told.clear();spawned=0;marked=null;systemList=new ArrayList<FleetCommand.Place>(Arrays.asList(new FleetCommand.Place("sysA","Alpha")));stopList=new ArrayList<FleetCommand.Place>(Arrays.asList(new FleetCommand.Place("s1","Stop One"),new FleetCommand.Place("s2","Stop Two"),new FleetCommand.Place("s3","Stop Three")));
  places=new ArrayList<FleetCommand.Place>(Arrays.asList(new FleetCommand.Place("home","Home Port"),new FleetCommand.Place("far","Far Station"),new FleetCommand.Place("wreck1","Old Wreck")));
 }
 static Man add(String name){Man m=new Man(name,false);player.add(m.api);return m;}
 static List<FleetMemberAPI> list(Man... ms){List<FleetMemberAPI> l=new ArrayList<FleetMemberAPI>();for(Man m:ms)l.add(m.api);return l;}
 static FleetCommand.Fleet make(Man... ms){
  ok(FleetCommand.create("Test",list(ms),ms[0].api,50000)==null,"fleet created");
  List<FleetCommand.Fleet> all=FleetCommand.fleets();return all.get(all.size()-1);
 }

 public static void main(String[] a)throws Exception{rules();creation();orders();ticks();rejoin();reabsorb();persistence();integration();intel();wiring();funds();missions();commanderKept();hyper();sweep();recovery();comms();doctrine();objectives();knowledge();System.out.println("PASS: "+checks+" fleet command checks");}

 static void rules()throws Exception{
  setup();Man a1=add("A"),a2=add("B"),core=new Man("Core",true);player.add(core.api);Man flag=add("Flag");flagship=flag.api;
  ok(FleetCommand.check(list(a1),a1.api,50000)==null,"a valid fleet passes");
  enabled=false;ok(FleetCommand.check(list(a1),a1.api,50000)!=null,"switched off: refused");enabled=true;
  ok(FleetCommand.check(new ArrayList<FleetMemberAPI>(),a1.api,50000)!=null,"no ships: refused");
  ok(FleetCommand.check(list(flag),flag.api,50000)!=null,"the flagship cannot be sent");
  ok(FleetCommand.check(list(a1,a1),a1.api,50000)!=null,"a ship chosen twice is refused");
  Man stranger=new Man("Stranger",false);ok(FleetCommand.check(list(stranger),stranger.api,50000)!=null,"a ship that is not in your fleet is refused");
  ok(FleetCommand.check(list(core),core.api,50000)!=null,"an AI core cannot command");
  ok(FleetCommand.check(list(a1,core),core.api,50000)!=null,"the commander must be a human officer even if humans are present");
  ok(FleetCommand.check(list(a1,a2),null,50000)!=null,"a commander is required");
  ok(FleetCommand.check(list(a1),a2.api,50000)!=null,"the commander must captain one of the chosen ships");
  a1.player=true;ok(FleetCommand.check(list(a1),a1.api,50000)!=null,"the player cannot be the commander");a1.player=false;
  a1.def=true;ok(FleetCommand.check(list(a1),a1.api,50000)!=null,"a ship with no officer cannot provide the commander");a1.def=false;
  ok(FleetCommand.check(list(a1),a1.api,FleetCommand.minBudget()-1)!=null,"below the minimum budget is refused");
  ok(FleetCommand.check(list(a1),a1.api,credits+1)!=null,"a budget you cannot afford is refused");
  ok(FleetCommand.available().contains(a1.api)&&!FleetCommand.available().contains(flag.api),"the flagship is not available");
  ok(FleetCommand.commanders(list(a1,core)).size()==1&&FleetCommand.commanders(list(a1,core)).get(0)==a1.api,"only human captains are offered as commander");
 }

 static void creation()throws Exception{
  setup();Man a1=add("A"),a2=add("B"),a3=add("C");float before=credits;
  FleetCommand.Fleet f=make(a1,a2);
  ok(!player.contains(a1.api)&&!player.contains(a2.api)&&player.contains(a3.api),"chosen ships leave the player's fleet; others stay");
  ok(credits==before-50000&&f.budget==50000,"the budget is charged once and held by the fleet");
  ok(f.commanderId.equals(a1.captain.getId())&&f.commanderName.equals("Cap A")&&f.shipIds.equals(Arrays.asList(a1.id,a2.id)),"commander and ship identities are recorded");
  ok("Test".equals(f.name)&&"home".equals(f.homeId)&&FleetCommand.HOLDING.equals(f.status)&&f.history.size()==1&&f.history.get(0).text.contains("formed"),"named, homed, holding, with a first history entry");
  ok(FleetCommand.holds(a1.id)&&FleetCommand.holds(a2.id)&&!FleetCommand.holds(a3.id)&&!FleetCommand.holds(null),"holds() is true only for ships in an active fleet");
  ok(!FleetCommand.available().contains(a1.api)&&FleetCommand.available().contains(a3.api),"ships in a fleet are no longer available");
  ok(FleetCommand.check(list(a1),a1.api,50000)!=null,"a ship already in a fleet cannot be sent again");
  Man still=add("S");FleetCommand.get(f.id).shipIds.add(still.id);String held=FleetCommand.check(list(still),still.api,50000);ok(held!=null&&held.contains("already in a fleet"),"a ship the registry holds is refused even if it is still listed in your fleet");FleetCommand.get(f.id).shipIds.remove(still.id);player.remove(still.api);
  FleetCommand.create("Second",list(a3),a3.api,20000);List<FleetCommand.Fleet> all=FleetCommand.fleets();
  ok(all.size()==2&&!all.get(0).id.equals(all.get(1).id)&&spawned==2,"each fleet gets its own id and exactly one campaign fleet");
  // A failed spawn changes nothing.
  setup();Man b1=add("X");float c0=credits;spawnFails=true;String e1=FleetCommand.create("Nope",list(b1),b1.api,50000);
  ok(e1!=null&&FleetCommand.fleets().isEmpty()&&credits==c0&&player.contains(b1.api)&&!FleetCommand.holds(b1.id),"a refused spawn leaves no record, no charge and no missing ship");
  spawnFails=false;spawnThrows=true;String e2=FleetCommand.create("Nope",list(b1),b1.api,50000);
  ok(e2!=null&&FleetCommand.fleets().isEmpty()&&credits==c0&&!FleetCommand.holds(b1.id),"a spawn that throws is undone too");
  spawnThrows=false;ok(FleetCommand.create(null,list(b1),b1.api,50000)==null&&FleetCommand.fleets().get(0).name.startsWith("Fleet "),"a blank name gets a default");
 }

 static void orders()throws Exception{
  setup();Man a1=add("A");FleetCommand.Fleet f=make(a1);H h=live.get(f.id);FleetCommand.Place far=places.get(1);
  ok(FleetCommand.sendTo(f.id,far)==null&&h.dest==far&&FleetCommand.TRAVELLING.equals(f.status)&&"far".equals(f.destId),"send: the fleet is ordered and marked travelling");
  ok(FleetCommand.recall(f.id,null)==null&&h.dest==places.get(0)&&FleetCommand.RECALLING.equals(f.status),"recall goes home by default");
  ok(FleetCommand.recall(f.id,far)==null&&h.dest==places.get(0),"recall always goes home");
  ok(FleetCommand.sendTo(f.id,null)!=null,"a missing destination is refused");
  ok(FleetCommand.sendTo("nope",far)!=null&&FleetCommand.recall("nope",far)!=null,"unknown fleets are refused");
  hidden.add(f.id);ok(FleetCommand.sendTo(f.id,far)==null&&FleetCommand.pending(f).size()==1&&FleetCommand.RECALLING.equals(f.status),"a fleet that cannot be found yet is queued an order, not given it");hidden.clear();FleetCommand.advance(1);ok(FleetCommand.pending(f).isEmpty()&&FleetCommand.TRAVELLING.equals(f.status),"the order is carried out once the fleet is found");FleetCommand.recall(f.id,null);
  enabled=false;ok(FleetCommand.sendTo(f.id,far)!=null&&FleetCommand.recall(f.id,far)!=null,"orders are refused while the module is off");enabled=true;
  places.clear();int holds=h.holds;ok(FleetCommand.recall(f.id,null)==null&&FleetCommand.HOLDING.equals(f.status)&&h.holds==holds+1,"recall with nowhere to go holds position");
  float c=credits,fb=f.budget;ok(FleetCommand.fund(f.id,5000)==null&&f.budget==fb+5000&&credits==c-5000,"funding adds to the budget and charges you");
  ok(FleetCommand.fund(f.id,0)!=null&&FleetCommand.fund(f.id,credits+1)!=null&&f.budget==fb+5000,"bad or unaffordable funding changes nothing");
  f.status=FleetCommand.LOST;f.lostAnnounced=true;ok(FleetCommand.sendTo(f.id,far)!=null&&FleetCommand.fund(f.id,1000)!=null,"a lost fleet takes no orders or money");
 }

 static void ticks()throws Exception{
  setup();Man a1=add("A"),a2=add("B");FleetCommand.Fleet f=make(a1,a2);H h=live.get(f.id);
  ok(FleetCommand.dailyCost(list(a1,a2))==20f,"running cost: 300 a month per ship is 10 a day each");
  FleetCommand.advance(5);ok(f.budget==50000-100&&f.spent==100,"budget drops by cost x days: "+f.budget);
  FleetCommand.advance(0);FleetCommand.advance(-3);ok(f.budget==49900,"no time passing costs nothing");
  // Arrival.
  FleetCommand.sendTo(f.id,places.get(1));FleetCommand.advance(1);ok(FleetCommand.TRAVELLING.equals(f.status),"still travelling before it arrives");
  {// a fleet the game left without orders (its target vanished, say) is set on course again instead of drifting
   h.dest=null;h.idleNow=true;FleetCommand.advance(1);
   ok(h.dest!=null&&h.dest.id.equals(f.destId)&&FleetCommand.TRAVELLING.equals(f.status),"a drifting fleet is sent on its course again");
   ok(f.lastReheading>0,"the re-heading is noted");
   h.idleNow=false;h.dest=null;FleetCommand.advance(1);ok(h.dest==null,"a fleet with orders is left alone");
  }
  h.arrived=true;FleetCommand.advance(1);ok(FleetCommand.HOLDING.equals(f.status)&&f.destId==null&&h.holds>0,"arrival: the fleet holds position there");
  ok(f.history.get(f.history.size()-1).text.contains("Far Station"),"arrival is logged with the place");
  h.arrived=true;int calm=f.history.size();FleetCommand.advance(1);FleetCommand.advance(1);ok(f.history.size()==calm&&FleetCommand.HOLDING.equals(f.status),"a holding fleet does not announce arrival again and again");
  // Budget runs out.
  f.budget=15;h.arrived=false;FleetCommand.advance(1);
  ok(f.budget==0&&FleetCommand.AWAITING.equals(f.status)&&h.dest==h.fallback,"an empty budget sends the fleet to the nearest safe place to wait");
  int n=f.history.size();FleetCommand.advance(1);ok(f.budget==0&&f.history.size()==n&&FleetCommand.AWAITING.equals(f.status),"it enters the grace period once, not every tick");
  // Disabled: nothing runs.
  enabled=false;float b=f.budget;f.budget=500;FleetCommand.advance(10);ok(f.budget==500,"the module off: no simulation");enabled=true;f.budget=b;
  // Ships lost.
  setup();Man c1=add("C"),c2=add("D");FleetCommand.Fleet g=make(c1,c2);H gh=live.get(g.id);
  gh.members.remove(c2.api);FleetCommand.advance(1);
  ok(g.shipIds.equals(Arrays.asList(c1.id))&&"D".equals(g.lostShips.get(c2.id))&&g.active(),"a lost ship is recorded and removed from the fleet");
  ok(!FleetCommand.holds(c2.id),"a lost ship is no longer held");
  ok(told.stream().anyMatch(t->t.contains("D")&&t.contains("lost")),"the player is told");
  int logged=g.history.size();FleetCommand.advance(1);ok(g.history.size()==logged&&g.lostShips.size()==1,"a loss is recorded once");
  gh.members.clear();FleetCommand.advance(1);ok(FleetCommand.LOST.equals(g.status)&&g.lostShips.size()==2,"no ships left: the fleet is lost and every loss is kept");
  // Contact: repeated misses only.
  setup();Man d1=add("E");FleetCommand.Fleet k=make(d1);hidden.add(k.id);
  FleetCommand.advance(1);FleetCommand.advance(1);ok(k.active()&&k.missing==2,"two missed lookups do not end a fleet");
  hidden.clear();FleetCommand.advance(1);ok(k.active()&&k.missing==0,"finding it again resets the count");
  H kh=live.get(k.id);kh.alive=false;for(int i=0;i<FleetCommand.MISSING_LIMIT;i++)FleetCommand.advance(1);
  ok(FleetCommand.LOST.equals(k.status)&&k.shipIds.contains(d1.id),"repeated misses mark it lost but keep its ship list for recovery");
 }

 static void reabsorb()throws Exception{
  setup();Man a1=add("A");FleetCommand.Fleet f=make(a1);H h=live.get(f.id);
  ok(!FleetCommand.canReabsorb(f)&&FleetCommand.reabsorb(f.id)!=null,"far away it cannot be reabsorbed either");
  h.near=true;FleetCommand.sendTo(f.id,places.get(1));FleetCommand.advance(.5f);ok(FleetCommand.canReabsorb(f)&&FleetCommand.reabsorb(f.id)==null&&FleetCommand.DISBANDED.equals(f.status),"met in space mid-journey, it can be reabsorbed at once");
  setup();a1=add("A");f=make(a1);h=live.get(f.id);ok(FleetCommand.setHome(f.id,places.get(1))==null&&places.get(1).id.equals(f.homeId)&&FleetCommand.setHome(f.id,null)!=null,"home can be changed and needs a place");
  FleetCommand.recall(f.id,null);ok(places.get(1).id.equals(f.destId),"recall now goes to the new home");
 }
 static void rejoin()throws Exception{
  setup();Man a1=add("A"),a2=add("B");FleetCommand.Fleet f=make(a1,a2);H h=live.get(f.id);
  ok(!FleetCommand.canRejoin(f)&&FleetCommand.rejoin(f.id)!=null,"a fleet far from you cannot rejoin");
  h.near=true;FleetCommand.sendTo(f.id,places.get(1));ok(!FleetCommand.canRejoin(f),"a travelling fleet cannot rejoin");
  FleetCommand.recall(f.id,null);ok(!FleetCommand.canRejoin(f),"a recalling fleet cannot rejoin");
  f.status=FleetCommand.HOLDING;f.budget=1234;float c=credits;
  ok(FleetCommand.canRejoin(f)&&FleetCommand.rejoin(f.id)==null,"holding and near: it rejoins");
  ok(player.contains(a1.api)&&player.contains(a2.api)&&!h.alive&&credits==c+1234,"the same ships are back and the unspent budget is returned");
  ok(FleetCommand.DISBANDED.equals(f.status)&&f.budget==0&&!f.active()&&!FleetCommand.holds(a1.id),"the fleet is disbanded and no longer holds the ships");
  ok(FleetCommand.rejoin(f.id)!=null&&FleetCommand.sendTo(f.id,places.get(1))!=null,"a disbanded fleet cannot do anything");
  int once=0;for(FleetMemberAPI m:player)if(m==a1.api)once++;ok(once==1,"no ship is duplicated by rejoining");
  ok(FleetCommand.available().contains(a1.api),"the ships can be sent again");
  FleetCommand.advance(5);ok(f.budget==0,"disbanded fleets cost nothing");
 }

 static void persistence()throws Exception{
  setup();Man a1=add("A"),a2=add("B");FleetCommand.Fleet f=make(a1,a2);FleetCommand.sendTo(f.id,places.get(1));f.lostShips.put("old","Gone");
  XStream x=new XStream(new DomDriver());x.allowTypesByWildcard(new String[]{"kete.fo.**","java.**"});
  String xml=x.toXML(FleetCommand.state());
  ok(!xml.contains("$Proxy")&&!xml.contains("Proxy"),"the saved record holds ids, names and numbers only");
  FleetCommand.State back=(FleetCommand.State)x.fromXML(xml);persistent.put(FleetCommand.KEY,back);
  FleetCommand.Fleet g=FleetCommand.get(f.id);
  ok(g!=null&&g.name.equals("Test")&&g.shipIds.equals(f.shipIds)&&g.shipNames.equals(f.shipNames)&&g.budget==f.budget&&g.destId.equals("far")&&FleetCommand.TRAVELLING.equals(g.status)&&g.lostShips.containsKey("old")&&g.history.size()==f.history.size(),"a saved fleet loads back identical");
  ok(back.next==2&&FleetCommand.holds(a1.id),"the id counter and held ships survive a reload");
  FleetCommand.create("Third",list(add("C")),null,50000);Man c=add("D");ok(FleetCommand.create("Third",list(c),c.api,50000)==null&&!FleetCommand.get("fc2").id.equals(FleetCommand.get("fc2").name),"ids never repeat after a reload");
  // Old or partial data loads.
  FleetCommand.State partial=new FleetCommand.State();FleetCommand.Fleet p=new FleetCommand.Fleet();p.id="fcX";p.shipIds=null;p.shipNames=null;p.history=null;p.lostShips=null;p.status=null;partial.fleets.add(p);persistent.put(FleetCommand.KEY,partial);
  FleetCommand.State n=FleetCommand.state();ok(n.fleets.get(0).shipIds!=null&&n.fleets.get(0).history!=null&&n.fleets.get(0).status!=null,"missing fields are filled in on load");
  persistent.put(FleetCommand.KEY,"garbage");ok(FleetCommand.state()!=null&&FleetCommand.state().fleets.isEmpty(),"unreadable data is replaced with an empty registry");
  // Switching the module off keeps everything.
  setup();Man d=add("E");FleetCommand.Fleet k=make(d);enabled=false;
  ok(FleetCommand.get(k.id)!=null&&FleetCommand.holds(d.id)&&k.budget==50000,"switched off: records and holds are kept");
  FleetCommand.advance(30);ok(k.budget==50000,"switched off: nothing is spent or changed");
  ok(new FleetCommandIntel().isHidden(),"switched off: the Intel page is hidden");enabled=true;ok(!new FleetCommandIntel().isHidden(),"switched on: the Intel page shows");
 }

 static void integration()throws Exception{
  setup();Man a1=add("A");FleetCommand.Fleet f=make(a1);
  AiSub.Record r=new AiSub.Record();r.ship=a1.id;
  ok(AiSub.storage.apply(r)==AiSub.IN_STORAGE,"AI subroutines treat a ship in a fleet as safe, not lost");
  AiSub.Record other=new AiSub.Record();other.ship="elsewhere";ok(AiSub.storage.apply(other)!=AiSub.IN_STORAGE,"other missing ships are judged as before");
  ok(AiPersonality.storage.apply(a1.id)==AiSub.IN_STORAGE,"AI personalities treat it the same way");
  f.status=FleetCommand.LOST;ok(AiSub.storage.apply(r)!=AiSub.IN_STORAGE,"a lost fleet's ships are judged as lost again");
 }


 static final List<com.fs.starfarer.api.campaign.comm.IntelInfoPlugin> intelItems=new ArrayList<com.fs.starfarer.api.campaign.comm.IntelInfoPlugin>();
 static void withIntel(){
  intelItems.clear();
  final com.fs.starfarer.api.campaign.comm.IntelManagerAPI manager=proxy(com.fs.starfarer.api.campaign.comm.IntelManagerAPI.class,(n,t,a)->{
   if(n.equals("addIntel")){intelItems.add((com.fs.starfarer.api.campaign.comm.IntelInfoPlugin)a[0]);return null;}
   if(n.equals("removeIntel")){intelItems.remove(a[0]);return null;}
   if(n.equals("getIntel")&&a.length==1){List<com.fs.starfarer.api.campaign.comm.IntelInfoPlugin> out=new ArrayList<com.fs.starfarer.api.campaign.comm.IntelInfoPlugin>();for(com.fs.starfarer.api.campaign.comm.IntelInfoPlugin i:intelItems)if(((Class<?>)a[0]).isInstance(i))out.add(i);return out;}
   return null;});
  final com.fs.starfarer.api.campaign.SectorAPI base=Global.getSector();
  Global.setSector(proxy(com.fs.starfarer.api.campaign.SectorAPI.class,(n,t,a)->{if(n.equals("getIntelManager"))return manager;try{return base.getClass().getMethod(n,paramTypes(a)).invoke(base,a);}catch(Exception e){return n.equals("getPersistentData")?persistent:null;}}));
 }
 static Class<?>[] paramTypes(Object[] a){Class<?>[] c=new Class<?>[a.length];for(int i=0;i<a.length;i++)c[i]=a[i].getClass();return c;}
 static int count(Class<?> type){int n=0;for(Object i:intelItems)if(type.isInstance(i))n++;return n;}

 static void intel()throws Exception{
  setup();withIntel();
  Man a1=add("A"),a2=add("B"),a3=add("C");
  FleetCommand.Fleet f=make(a1);
  ok(count(FleetIntel.class)==1,"creating a fleet adds its Intel item straight away");
  FleetIntel item=null;for(Object i:intelItems)if(i instanceof FleetIntel)item=(FleetIntel)i;
  ok(item.getName().equals("Active fleet: Test")&&item.getIcon().equals("graphics/portraits/Cap A.png")&&f.commanderPortrait.equals(item.getIcon()),"the item is named for the fleet with the active-fleet prefix and its icon is the commander's portrait");
  ok(item.getIntelTags(null).contains(FleetCommandIntel.SECTION)&&!item.isHidden(),"the fleet item sits in the Fleet management section");
  ok(item.getMapLocation(null)==null,"no map marker is offered while the fleet has no entity");
  H marked=live.get(f.id);marked.token=proxy(com.fs.starfarer.api.campaign.SectorEntityToken.class,(n,t,x)->null);ok(item.getMapLocation(null)==marked.token,"the map marker is the fleet's own entity");
  marked.alive=false;ok(item.getMapLocation(null)==null,"a fleet that cannot be found has no marker");marked.alive=true;hidden.add(f.id);ok(item.getMapLocation(null)==null,"nor one that is not found at all");hidden.clear();
  FleetCommand.create("Two",list(a2),a2.api,20000);ok(count(FleetIntel.class)==2,"each active fleet has exactly one item");
  FleetCommand.advance(1);FleetCommand.advance(1);ok(count(FleetIntel.class)==2,"ticking does not add duplicates");
  intelItems.add(new FleetIntel(f.id));FleetCommandIntel.sync();ok(count(FleetIntel.class)==2,"a duplicate item is removed");
  H h=live.get(f.id);h.near=true;ok(FleetCommand.rejoin(f.id)==null,"rejoin");
  ok(count(FleetIntel.class)==1,"a finished fleet's item is removed; it stays listed in the overview");
  FleetIntel gone=new FleetIntel(f.id);ok(gone.isHidden(),"an item for a finished fleet is hidden");
  enabled=false;for(Object i:intelItems)if(i instanceof FleetIntel)ok(((FleetIntel)i).isHidden(),"switched off: fleet items are hidden");enabled=true;
  // The overview is created once and refreshes Intel after a change.
  FleetCommandIntel.ensure();FleetCommandIntel.ensure();ok(count(FleetCommandIntel.class)==1,"one overview item however often it is ensured");
  final int[] rebuilt={0};com.fs.starfarer.api.ui.IntelUIAPI ui=proxy(com.fs.starfarer.api.ui.IntelUIAPI.class,(n,t,x)->{if(n.equals("recreateIntelUI"))rebuilt[0]++;return null;});
  FleetCommandIntel.refresh(ui);ok(rebuilt[0]==1,"after a change Intel is rebuilt without leaving it");
  FleetCommandIntel.refresh(null);ok(rebuilt[0]==1,"no Intel window: nothing to rebuild, no error");
  Man a4=add("D");FleetCommand.create("Three",list(a4),a4.api,20000);rebuilt[0]=0;
  FleetCommandIntel.refresh(ui);ok(count(FleetIntel.class)==2&&rebuilt[0]==1,"a new fleet is in the list the moment Intel is rebuilt");
  String dialog=AiVarietyTests.read("src/kete/fo/FleetCommandDialog.java"),intel=AiVarietyTests.read("src/kete/fo/FleetCommandIntel.java");
  ok(dialog.contains("FleetCommandIntel.refresh(ui);// show the change")&&dialog.contains("if(\"close\".equals(s)){FleetCommandIntel.refresh(ui);"),"the dialog refreshes Intel when a change is made and when it closes");
  ok(intel.contains("new FleetCommandDialog(FleetCommandDialog.CREATE,null,ui)")&&intel.contains("FleetCommandDialog.SEND,fleet,ui")&&intel.contains("FleetCommandDialog.PATROL,fleet,ui")&&intel.contains("else{refresh(ui);return false;}"),"every action that changes fleets passes Intel to refresh");
  ok(AiVarietyTests.read("src/kete/fo/FleetIntel.java").contains("return h!=null&&h.alive()?h.token():null"),"the map marker is the live fleet");
 }

 static void wiring()throws Exception{
  ok("Fleet management".equals(FleetCommandIntel.SECTION),"the section is called Fleet management");
  String board=AiVarietyTests.read("src/kete/fo/CrewBoard.java"),fci=AiVarietyTests.read("src/kete/fo/FleetCommandIntel.java");
  ok(board.contains("tags.add(FleetCommandIntel.SECTION)")&&!board.contains("tags.add(\"Fleet log\")")&&!board.contains("tags.add(\"Personal\")")&&fci.contains("tags.add(SECTION)")&&!fci.contains("Fleet log"),"Command Crew and Fleet Command both sit in the Fleet management section and no longer in Fleet log or Personal");
  String plugin=AiVarietyTests.read("src/kete/fo/Plugin.java"),world=AiVarietyTests.read("src/kete/fo/FleetCommandWorld.java"),csv=AiVarietyTests.read("data/config/LunaSettings.csv");
  ok(plugin.contains("FleetCommand.advance(elapsed)")&&plugin.contains("FleetCommandIntel.ensure()")&&plugin.contains("FleetCommand.onLoad()")&&AiVarietyTests.read("src/kete/fo/FleetCommand.java").contains("FleetCommandIntel.ensure()"),"the tick, Intel page and load hook are wired in");
  ok(csv.contains("kete_fc_enabled,Fleet Command,Boolean,false")&&csv.contains("kete_fc_minBudget"),"the module toggle is off by default and the budget setting exists");
  ok(world.contains("move(player,fleet,ships)")&&world.contains("move(fleet,player,ships)")&&world.contains("removeFleetMember")&&world.contains("addOfficer"),"ships and officers are moved between fleets, not copied");
  ok(world.contains("setNoAutoDespawn(true)")&&world.contains("ID_KEY"),"the campaign fleet is tagged with its id and kept from auto-despawning");
 }

 static void funds()throws Exception{
  setup();Man a1=add("A"),a2=add("B");FleetCommand.Fleet f=make(a1,a2);H h=live.get(f.id);FleetCommand.sendTo(f.id,places.get(1));FleetCommand.advance(1);
  ok(FleetCommand.daysLeft(f.budget,f.rate)==f.budget/20f&&FleetCommand.fundsText(f).contains("about 2")&&FleetCommand.fundsText(f).contains("days of running costs"),"the funds estimate is budget over daily cost: "+FleetCommand.fundsText(f));
  ok(FleetCommand.daysLeft(100,0)<0,"no running cost: no estimate");
  // Early warning, once.
  f.budget=20*FleetCommand.LOW_DAYS-1;FleetCommand.advance(1);int n=f.history.size();ok(said(f,"Funds are low")&&f.lowWarned,"a low-funds warning is sent");
  FleetCommand.advance(1);ok(f.history.size()==n&&!FleetCommand.AWAITING.equals(f.status),"it is sent once");
  // Out of funds.
  f.budget=5;FleetCommand.advance(1);
  ok(FleetCommand.AWAITING.equals(f.status)&&f.budget==0&&h.dest==h.fallback&&!h.engage&&"go".equals(f.objType),"funds spent: it goes to the nearest safe place and waits, keeping its objective");
  ok(said(f,"30 days")&&said(f,"send funds"),"the fleet tells the player, mentioning the 30 days");
  ok(FleetCommand.fundsText(f).contains("recall in 30 days"),"the player sees the countdown: "+FleetCommand.fundsText(f));
  float c=credits;float b=f.budget;for(int i=0;i<4;i++)FleetCommand.advance(1);ok(f.budget==0&&f.spent>0&&credits==c,"no running costs are charged while it waits");
  h.arrived=true;FleetCommand.advance(1);ok(FleetCommand.AWAITING.equals(f.status)&&f.destId==null,"it holds where it is once it arrives");
  // Reminders.
  int before=0;for(FleetCommand.Event e:f.history)if(e.text.startsWith("Reminder"))before++;
  for(int i=0;i<6;i++)FleetCommand.advance(1);int after=0;for(FleetCommand.Event e:f.history)if(e.text.startsWith("Reminder"))after++;
  ok(after>before,"reminders to top up are sent every few days");
  ok(FleetCommand.canRejoin(f)==false,"far from you it cannot rejoin yet");h.near=true;ok(FleetCommand.canRejoin(f),"but you can meet it and rejoin while it waits");h.near=false;
  // Funds arrive during the grace period.
  FleetCommand.fund(f.id,10000);ok(FleetCommand.TRAVELLING.equals(f.status)||FleetCommand.AWAITING.equals(f.status),"funding order sent");FleetCommand.advance(1);
  ok(FleetCommand.TRAVELLING.equals(f.status)&&h.dest==places.get(1)&&f.budget>9000&&said(f,"Funds received"),"funds during the grace period resume the mission");
  // Too little to carry on.
  FleetCommand.Fleet g;setup();a1=add("A");g=make(a1);H gh=live.get(g.id);g.budget=1;FleetCommand.advance(1);ok(FleetCommand.AWAITING.equals(g.status),"waiting");
  FleetCommand.fund(g.id,15);FleetCommand.advance(1);ok(FleetCommand.AWAITING.equals(g.status),"a token top-up that covers under 5 days does not restart it");
  // Grace runs out.
  setup();a1=add("A");g=make(a1);gh=live.get(g.id);FleetCommand.sendTo(g.id,places.get(1));g.budget=1;FleetCommand.advance(1);
  FleetCommand.advance(FleetCommand.GRACE_DAYS-1);ok(FleetCommand.AWAITING.equals(g.status),"still waiting just before 30 days");
  FleetCommand.advance(2);ok(FleetCommand.RECALLING.equals(g.status)&&g.objType==null&&gh.dest==places.get(0)&&said(g,"No funds arrived"),"after 30 days with no funds it is recalled home");
  // Out of contact: the reminder and the countdown reach the player late; no live data leaks.
  setup();a1=add("A");g=make(a1);gh=live.get(g.id);gh.link=CUT;FleetCommand.advance(1);g.budget=1;FleetCommand.advance(1);
  ok(!said(g,"budget is spent")&&FleetCommand.AWAITING.equals(g.status),"cut off: the player is not told yet");
  ok(!FleetCommand.fundsText(g).contains("recall in"),"and the countdown is not shown from live data");
  gh.link=FleetComms.UP;FleetCommand.advance(1);ok(said(g,"budget is spent"),"the news arrives when contact returns");
 }

 static void sweep()throws Exception{
  setup();Man a1=add("A");FleetCommand.Fleet f=make(a1);H h=live.get(f.id);
  sweepList=new ArrayList<String>(Arrays.asList("ent1","ent2","ent3"));
  FleetCommand.Outcome guarded=new FleetCommand.Outcome(false,"Scouted Fortress.",null);guarded.request="Fortress (guarded by defenders)";guarded.requestId="ent2";
  FleetCommand.Outcome ship=new FleetCommand.Outcome(true,"Recovered Wanderer from Hulk.",null);ship.ships.add(new String[]{"newship","Wanderer"});
  h.outcomes.put("ent2",guarded);h.outcomes.put("ent3",ship);h.outcome=new FleetCommand.Outcome(true,"Salvaged Crate: 3 supplies.","3 supplies");
  ok(FleetCommand.mission(f.id,"sweep","bad","Nowhere")!=null,"a system that cannot be swept is refused");
  ok(FleetCommand.mission(f.id,"sweep","sysA","Sys A")==null&&"sweep".equals(f.objType)&&"sweep Sys A".equals(FleetCommand.objective(f)),"a sweep order is accepted");
  h.arrived=true;FleetCommand.advance(1);
  ok("ent1".equals(f.legId)&&h.dest!=null&&"ent1".equals(h.dest.id)&&h.visits==0,"at the system the fleet heads for the first target");
  h.arrived=true;FleetCommand.advance(1);ok(h.visits==1&&"sweep".equals(h.lastKind)&&"ent2".equals(f.legId),"it visits a target then moves on to the next");
  h.arrived=true;FleetCommand.advance(1);ok(f.requests.size()==1&&said(f,"Needs you: Fortress (guarded by defenders)")&&"ent2".equals(f.requestIds.get(0)),"a guarded target becomes a request for the player, with where to find it");
  h.arrived=true;FleetCommand.advance(1);
  ok(h.surveys==1&&f.objType==null&&f.shipIds.contains("newship")&&"Wanderer".equals(f.shipNames.get("newship"))&&f.shipsTaken==1,"a recovered ship joins the fleet and the sweep ends with a survey");
  ok(said(f,"Sweep of Sys A complete")&&said(f,"1 needs your decision")&&"3 supplies".equals(f.carried),"the report lists what was done and what needs the player");
  ok(FleetCommand.holds("newship"),"the new ship counts as held by the fleet");
  // retreat in the middle of a sweep: resumes the same leg
  setup();a1=add("A");f=make(a1);h=live.get(f.id);sweepList=new ArrayList<String>(Arrays.asList("ent1","ent2"));h.outcome=new FleetCommand.Outcome(true,"Salvaged.","1 fuel");
  FleetCommand.mission(f.id,"sweep","sysA","Sys A");h.arrived=true;FleetCommand.advance(1);h.arrived=true;
  h.threat=new FleetDoctrine.Threat(5f,3);FleetCommand.advance(1);ok(FleetCommand.RETREATING.equals(f.status)&&"sweep".equals(f.objType),"hostile forces make a sweeping fleet fall back but keep the sweep");
  // a target absurdly far from the system's middle is skipped, not flown to
  setup();a1=add("A");f=make(a1);h=live.get(f.id);sweepList=new ArrayList<String>(Arrays.asList("ent1","ent2"));h.outcome=new FleetCommand.Outcome(true,"Salvaged.","1 fuel");
  FleetCommand.mission(f.id,"sweep","sysA","Sys A");h.arrived=true;FleetCommand.advance(1);
  ok("ent1".equals(f.legId)&&FleetCommand.TRAVELLING.equals(f.status),"the sweep heads for its first target");
  farIds.add("ent1");FleetCommand.advance(1);
  ok(said(f,"too far from the middle")&&"ent2".equals(f.legId)&&"ent2".equals(f.destId),"a target far beyond the system is skipped and the fleet goes on to the next");
  farIds.add("ent2");FleetCommand.advance(1);
  ok(f.legId==null&&(f.objType==null||FleetCommand.RECALLING.equals(f.status)||FleetCommand.HOLDING.equals(f.status)),"when every remaining target is too far the sweep ends instead of flying on");farIds.clear();
 }
 static void commanderKept()throws Exception{
  setup();Man a1=add("A");FleetCommand.Fleet f=make(a1);H h=live.get(f.id);
  ok(h.ensured>=1&&f.commanderId.equals(h.ensuredFor)&&f.commanderShipId!=null&&f.commanderShipId.equals(h.ensuredShip),"the commander is set on the ship they were chosen on as soon as the fleet is created");
  int before=h.ensured;FleetCommand.advance(.5f);ok(h.ensured>before&&h.ensuredCaptains>=2,"and checked again every tick, so the game cannot silently replace them");
 }
 static void hyper()throws Exception{
  setup();Man a1=add("A");FleetCommand.Fleet f=make(a1);H h=live.get(f.id);
  h.pos=new FleetCommand.Position("hyperspace","Hyperspace",0,0);
  FleetCommand.issue(f,"mission","salvage","gone1","Vanished Derelict","salvage Vanished Derelict",0f);
  FleetCommand.advance(.5f);
  ok(FleetCommand.RECALLING.equals(f.status)&&said(f,"will not wait in hyperspace"),"a fleet whose target vanished in hyperspace heads for safety instead of idling there");
 }
 static void missions()throws Exception{
  // Salvage: travel, visit once, carry the reward.
  setup();Man a1=add("A");FleetCommand.Fleet f=make(a1);H h=live.get(f.id);
  ok(FleetCommand.mission(f.id,"salvage","wreck1","Old Wreck")==null&&"salvage".equals(f.objType)&&FleetCommand.TRAVELLING.equals(f.status)&&h.dest!=null&&"wreck1".equals(h.dest.id),"a salvage order sends the fleet to the target");
  ok("salvage Old Wreck".equals(FleetCommand.objective(f)),"the objective reads as a salvage job");
  FleetCommand.advance(1);ok(h.visits==0,"nothing is visited before it arrives");
  h.arrived=true;FleetCommand.advance(1);
  ok(h.visits==1&&"salvage".equals(h.lastKind)&&"wreck1".equals(h.lastTarget),"on arrival the target is visited");
  ok("3 supplies".equals(f.carried)&&said(f,"Salvaged Wreck")&&f.objType==null&&FleetCommand.HOLDING.equals(f.status),"the reward is carried and the objective is complete");
  for(int i=0;i<4;i++)FleetCommand.advance(1);ok(h.visits==1,"the target is visited exactly once");
  h.outcome=new FleetCommand.Outcome(true,"Salvaged Other: 5 fuel.","5 fuel");FleetCommand.mission(f.id,"salvage","wreck1","Old Wreck");h.arrived=true;FleetCommand.advance(1);FleetCommand.advance(1);
  ok(f.carried.equals("3 supplies; 5 fuel"),"later finds are added to what is carried: "+f.carried);
  h.near=true;FleetCommand.advance(1);ok(FleetCommand.rejoin(f.id)==null&&f.carried==null&&said(f,"Recovered cargo delivered: 3 supplies; 5 fuel"),"on rejoining the cargo is handed over and logged");
  // Scout only.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.outcome=new FleetCommand.Outcome(false,"Scouted Old Wreck. It was left as it was.",null);
  FleetCommand.mission(f.id,"scout","wreck1","Old Wreck");h.arrived=true;FleetCommand.advance(1);
  ok("scout".equals(h.lastKind)&&f.carried==null&&said(f,"left as it was")&&f.objType==null,"scouting takes nothing and ends the objective");
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.outcome=new FleetCommand.Outcome(false,"Scouted Old Wreck. It cannot be recovered by a fleet on its own, so it was left as it was.",null);
  FleetCommand.mission(f.id,"salvage","wreck1","Old Wreck");h.arrived=true;FleetCommand.advance(1);FleetCommand.advance(1);
  ok(h.visits==1&&f.carried==null&&f.objType==null,"a target that cannot be salvaged is not retried or carried");
  // Standing order applies.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);FleetCommand.standing(f.id,"home");FleetCommand.mission(f.id,"salvage","wreck1","Old Wreck");h.arrived=true;FleetCommand.advance(1);
  ok(FleetCommand.RECALLING.equals(f.status)&&h.dest==places.get(0),"after the mission the fleet follows its standing order");
  // Refusals.
  setup();a1=add("A");f=make(a1);
  ok(FleetCommand.mission(f.id,"dance","x","X")!=null&&FleetCommand.mission(f.id,"salvage",null,"X")!=null&&FleetCommand.mission(f.id,"salvage","gone","Gone")!=null,"unknown missions, missing targets and unknown targets are refused");
  stopList.clear();ok(FleetCommand.mission(f.id,"hunt","sysA","Alpha")!=null,"a hunt with nowhere safe to base is refused");
  // Hunt.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.personality="steady";ok(FleetCommand.mission(f.id,"hunt","sysA","Alpha")==null&&FleetCommand.PATROLLING.equals(f.status)&&"hunt".equals(f.objType),"a hunt patrols the system");
  FleetCommand.advance(1);ok(h.seeking&&h.engage,"it looks for hostile fleets");
  h.threat=new FleetDoctrine.Threat(.9f,2);FleetCommand.advance(.5f);ok(h.engage&&h.seeking&&FleetCommand.PATROLLING.equals(f.status),"a hunter takes a fight a patrol would not seek (0.9 is under the steady limit)");
  h.threat=new FleetDoctrine.Threat(1.2f,3);FleetCommand.advance(.5f);ok(FleetCommand.RETREATING.equals(f.status)&&!h.seeking&&!h.engage,"but the safety rules still send it back when outmatched");
  h.threat=FleetDoctrine.Threat.NONE;FleetCommand.advance(1);FleetCommand.advance(1);ok(FleetCommand.PATROLLING.equals(f.status)&&"hunt".equals(f.objType),"and it resumes the hunt afterwards");
  FleetCommand.advance(FleetCommand.HUNT_DAYS);ok(f.objType==null&&said(f,"Hunt complete")&&FleetCommand.HOLDING.equals(f.status)&&!h.seeking,"a hunt ends after its time and stops seeking combat");
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.personality="reckless";FleetCommand.mission(f.id,"hunt","sysA","Alpha");h.threat=new FleetDoctrine.Threat(1.9f,4);FleetCommand.advance(1);
  ok(FleetCommand.RETREATING.equals(f.status)&&said(f,"Survival override"),"a reckless hunter is still forced back by the hard limit");
  // Out of contact.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.link=CUT;FleetCommand.advance(1);FleetCommand.mission(f.id,"salvage","wreck1","Old Wreck");
  ok(FleetCommand.pending(f).size()==1&&f.objType==null&&h.dest==null,"cut off: a mission order waits for contact");
  h.link=FleetComms.UP;FleetCommand.advance(1);ok("salvage".equals(f.objType),"it is carried out once contact returns");
  // Saves.
  setup();a1=add("A");f=make(a1);f.carried="9 supplies";
  XStream x=new XStream(new DomDriver());x.allowTypesByWildcard(new String[]{"kete.fo.**","java.**"});FleetCommand.State back=(FleetCommand.State)x.fromXML(x.toXML(FleetCommand.state()));persistent.put(FleetCommand.KEY,back);
  ok("9 supplies".equals(FleetCommand.get(f.id).carried),"what the fleet carries survives saving");
  // The game side: resolved once, supported targets only, nothing hidden.
  String world=AiVarietyTests.read("src/kete/fo/FleetCommandWorld.java");
  int mark=world.indexOf("m.set(DONE_KEY,true)"),add=world.indexOf("fleet.getCargo().addAll(loot)"),gen=world.indexOf("generateSalvage("),guard=world.indexOf("||!recoverable(e)){");
  ok(mark>0&&add>mark&&gen>0&&gen<mark,"the target is marked done before any reward is added, so it can never pay out twice");
  ok(world.contains("if(m.getBoolean(DONE_KEY))return new FleetCommand.Outcome(false")&&world.contains("getBoolean(DONE_KEY))continue"),"a done target is neither visited again nor offered again");
  ok(world.contains("Tags.STORY_CRITICAL")&&world.contains("isStoryCritical")&&world.contains("$hasDefenders")&&world.contains("$defenderFleet")&&world.contains("SALVAGE_SPECIAL_DATA")&&world.contains("SALVAGE_DEFENDER_OVERRIDE"),"story-critical, defended and special targets are never recovered");
  ok(guard>0&&guard<gen,"unsupported targets are scouted before any loot is generated");
  ok(world.contains("public void ensureCommander(String personId,String shipId)")&&world.contains("fleet.getFlagship()==lead")&&world.contains("putting them back")&&world.contains("public void ensureCaptains(Map<String,String> captains)")&&world.contains("keepPerson(commander);")&&world.contains("fleet.setCommander(person)"),"the chosen commander is re-asserted as fleet commander and flagship captain whenever the game has changed it");
  int mv=world.indexOf("static void move("),mvEnd=world.indexOf("public FleetCommand.Handle find");String move=world.substring(mv,mvEnd);
  ok(move.contains("getOfficerData(captain)==null)to.getFleetData().addOfficer(captain)")&&move.contains("captain.setFleet(to)"),"every captain who changes fleet has an officer record in the destination, hero or not");
  ok(world.contains("fleet.setCommander(Global.getFactory().createPerson())")&&world.contains("player.getFleetData().getOfficerData(c)==null)player.getFleetData().addOfficer(c)"),"rejoining lets go of the commander and re-checks every captain before the fleet despawns");
  int shipMark=world.indexOf("set(DONE_KEY,true);// flagged first"),shipAdd=world.indexOf("fleet.getFleetData().addFleetMember(member);\n    o.ships.add");
  ok(shipMark>0&&shipAdd>shipMark,"a derelict is flagged done before its ships are added, so its ships can only be taken once");
  String hero=AiVarietyTests.read("src/legendaryhulls/HeroCampaign.java");
  ok(!hero.contains("LegendaryCaptains.assign")&&!hero.contains("consider(")&&!hero.contains("rollDerelicts")&&!AiVarietyTests.read("src/legendaryhulls/LegendaryCaptains.java").contains("static void assign(FleetMemberAPI"),"the hero census and the random hero spawns are gone, so nothing strips hero captains from other fleets");
  ok(world.contains("static SectorEntityToken sweepStart")&&world.contains("JumpPointAPI.class")&&world.contains("start.getId()"),"a sweep starts from a jump point, not the star");
  String dlg=AiVarietyTests.read("src/kete/fo/FleetCommandDialog.java");
  ok(dlg.contains("MissionGrid.open")&&dlg.contains("\"cat:\"+c")&&dlg.contains("catch(Throwable e)"),"missions are chosen by kind, then from a grid, with a plain list as fallback");
  ok(world.contains("never reveal story secrets")&&world.contains("storyPointRecovery"),"a sweep never reveals story-critical finds and leaves story-point recoveries to the player");
  ok(world.contains("!e.isDiscoverable()")&&world.contains("isEnteredByPlayer()"),"only targets the player has already found are offered");
  ok(world.contains("player.getCargo().addAll(fleet.getCargo())"),"the cargo comes back with the ships");
  ok(world.contains("Tags.SALVAGE_ENTITY_NO_REMOVE"),"vanilla's no-remove rule is respected");
 }

 // ---- phase 4 (issue #70) -------------------------------------------------------------------------
 static final Map<String,PersonAPI> kept=new HashMap<String,PersonAPI>();static final Set<String> protectedIds=new HashSet<String>();
 static final Map<String,String> wreckStates=new HashMap<String,String>();static final List<FleetCommand.Wreck> spawnedWrecks=new ArrayList<FleetCommand.Wreck>();
 static final List<String> given=new ArrayList<String>();static boolean berth=true,wreckFails;static String playerLoc="elsewhere";static float playerX,playerY;static FleetMemberAPI lastLive;
 static void rsetup(){
  setup();kept.clear();protectedIds.clear();wreckStates.clear();spawnedWrecks.clear();given.clear();berth=true;wreckFails=false;playerLoc="elsewhere";playerX=playerY=0;lastLive=null;
 }
 static FleetCommand.Fleet loseShip(Man ship,boolean prot,FleetCommand.Fleet f,H h){
  if(prot)protectedIds.add(ship.id);FleetCommand.advance(1);h.members.remove(ship.api);FleetCommand.advance(1);return f;
 }
 static void recovery()throws Exception{
  // A protected ship is lost: wreck and captain exist, the player knows nothing yet.
  rsetup();Man a1=add("Hero"),a2=add("Plain");FleetCommand.Fleet f=make(a1,a2);H h=live.get(f.id);
  loseShip(a1,true,f,h);
  FleetCommand.State s=FleetCommand.state();
  ok(s.wrecks.size()==1&&FleetRecovery.WRECK.equals(s.wrecks.get(0).state)&&s.wrecks.get(0).entityId!=null,"a lost protected ship leaves a wreck");
  FleetCommand.Wreck w=s.wrecks.get(0);
  ok("sys".equals(w.locId)&&w.x==10f&&w.y==20f&&w.shipId.equals(a1.id)&&"Hero".equals(w.shipName)&&w.fleetId.equals(f.id),"at the defeat site, with the ship and fleet recorded");
  ok(spawnedWrecks.size()==1&&lastLive==a1.api,"the real ship is used for the wreck while it is known");
  ok(w.knownDay<0&&FleetRecovery.knownWrecks().isEmpty(),"the player has not heard of it");
  ok(said(f,"was lost")&&said(f,"is unaccounted for")&&!said(f,"Tracking")&&!said(f,"sys")&&!said(f,"Test system"),"the loss report names no position and no codes");
  ok(s.captains.size()==1&&FleetRecovery.MISSING.equals(s.captains.get(0).state)&&s.captains.get(0).knownDay<0,"the captain is missing, not yet known to be alive");
  FleetCommand.Captain c=s.captains.get(0);
  ok(c.hideUntil>=c.day+FleetRecovery.HIDE_MIN&&c.hideUntil<=c.day+FleetRecovery.HIDE_MAX&&Arrays.asList("pod","damaged","shelter").contains(c.circumstance),"it lies low for a few days in a plausible circumstance");
  // An ordinary ship: no wreck, as the game decides. Its captain still may be missing.
  rsetup();a1=add("Plain");Man a2b=add("Other");f=make(a1,a2b);h=live.get(f.id);loseShip(a1,false,f,h);
  ok(FleetCommand.state().wrecks.isEmpty(),"an ordinary ship leaves no wreck");
  // A failed wreck is recorded as lost and never offered.
  rsetup();wreckFails=true;a1=add("Hero");a2b=add("Other");f=make(a1,a2b);h=live.get(f.id);loseShip(a1,true,f,h);
  ok(FleetCommand.state().wrecks.get(0).state.equals(FleetRecovery.LOST)&&FleetRecovery.knownWrecks().isEmpty(),"if the game cannot place the wreck it is recorded as lost, not left half-made");
  // Captain's own journey home with tracking codes.
  rsetup();a1=add("Hero");a2b=add("Other");f=make(a1,a2b);h=live.get(f.id);loseShip(a1,true,f,h);c=FleetCommand.state().captains.get(0);w=FleetCommand.state().wrecks.get(0);
  for(int i=0;i<7;i++)FleetCommand.advance(1);
  ok(FleetRecovery.RETURNING.equals(c.state)&&c.eta>FleetCommand.now()&&c.eta-FleetCommand.now()<=10.5f,"after lying low the captain sets off for friendly space");
  ok(w.knownDay<0&&!said(f,"Tracking codes"),"still no tracking codes while on the way");
  for(int i=0;i<11;i++)FleetCommand.advance(1);
  ok(FleetRecovery.HOME.equals(c.state)&&c.returnedDay>0,"the captain arrives on their own, however far");
  ok(w.knownDay>=0&&said(f,"Tracking codes for 1 unrecovered ship")&&said(f,"Hero at Test system"),"the tracking codes arrive with them and name the wreck and its place");
  ok(FleetRecovery.knownWrecks().size()==1,"the wreck is now known");
  ok(given.contains(c.personId)&&!c.waiting&&said(f,"has rejoined your fleet"),"the captain rejoins the fleet");
  // No berth: waits, then joins.
  rsetup();berth=false;a1=add("Hero");a2b=add("Other");f=make(a1,a2b);h=live.get(f.id);loseShip(a1,true,f,h);c=FleetCommand.state().captains.get(0);
  for(int i=0;i<30;i++)FleetCommand.advance(1);
  ok(c.waiting&&given.isEmpty()&&said(f,"as soon as there is a berth"),"with no berth the captain waits");
  berth=true;FleetCommand.advance(1);ok(!c.waiting&&given.contains(c.personId)&&said(f,"has joined your fleet"),"and joins when there is room");
  // Find the wreck first.
  rsetup();a1=add("Hero");a2b=add("Other");f=make(a1,a2b);h=live.get(f.id);loseShip(a1,true,f,h);w=FleetCommand.state().wrecks.get(0);c=FleetCommand.state().captains.get(0);
  wreckStates.put(w.entityId,"found");FleetCommand.advance(1);
  ok(w.knownDay>=0&&said(f,"Found the wreck of Hero")&&c.knownDay<0,"finding the wreck first tells the player about the ship only");
  float seen=w.knownDay;for(int i=0;i<25;i++)FleetCommand.advance(1);ok(w.knownDay==seen&&FleetRecovery.HOME.equals(c.state),"the captain's return later changes nothing about the wreck's discovery");
  // A recovered wreck is not listed in later tracking codes.
  rsetup();a1=add("Hero");a2b=add("Other");f=make(a1,a2b);h=live.get(f.id);loseShip(a1,true,f,h);w=FleetCommand.state().wrecks.get(0);c=FleetCommand.state().captains.get(0);
  wreckStates.put(w.entityId,"gone");for(int i=0;i<25;i++)FleetCommand.advance(1);
  ok(FleetRecovery.RECOVERED.equals(w.state)&&FleetRecovery.HOME.equals(c.state)&&!said(f,"Tracking codes"),"a wreck that is already gone is not reported as a recovery target");
  // Distress call and rescue by the player.
  rsetup();a1=add("Hero");a2b=add("Other");f=make(a1,a2b);h=live.get(f.id);loseShip(a1,true,f,h);c=FleetCommand.state().captains.get(0);c.circumstance="pod";c.hideUntil=999f;
  playerLoc="sys";playerX=10f;playerY=20f+FleetRecovery.DETECT_POD+500f;FleetCommand.advance(1);ok(c.knownDay<0,"too far to hear a pod's distress call");
  playerY=20f+FleetRecovery.DETECT_POD-100f;FleetCommand.advance(1);ok(c.knownDay>=0&&FleetRecovery.MISSING.equals(c.state)&&said(f,"Distress call"),"close enough to hear it: a distress call, not yet a rescue");
  int n=f.history.size();FleetCommand.advance(1);ok(f.history.size()==n,"the call is announced once");
  c.circumstance="shelter";c.knownDay=-1;playerY=20f+FleetRecovery.DETECT_SHELTER-100f;FleetCommand.advance(1);ok(c.knownDay>=0,"a planetary shelter can be heard from further away");
  playerY=20f+100f;FleetCommand.advance(1);
  ok(FleetRecovery.RESCUED.equals(c.state)&&given.contains(c.personId)&&said(f,"was picked up"),"flying up to them rescues them");
  int once=given.size();for(int i=0;i<3;i++)FleetCommand.advance(1);ok(given.size()==once&&FleetRecovery.RESCUED.equals(c.state),"rescued exactly once");
  playerLoc="other";rsetup();a1=add("Hero");a2b=add("Other");f=make(a1,a2b);h=live.get(f.id);loseShip(a1,true,f,h);c=FleetCommand.state().captains.get(0);playerLoc="other";playerX=10f;playerY=20f;FleetCommand.advance(1);ok(c.knownDay<0&&FleetRecovery.MISSING.equals(c.state),"another system does not count as near");
  c.state=FleetRecovery.RETURNING;c.eta=999f;playerLoc="sys";FleetCommand.advance(1);ok(FleetRecovery.RETURNING.equals(c.state),"a captain already on the way home cannot be picked up where they were");
  // Recover by one of the player's fleets, once.
  rsetup();a1=add("Hero");a2b=add("Other");Man r1=add("Rec");f=make(a1,a2b);H h1=live.get(f.id);loseShip(a1,true,f,h1);w=FleetCommand.state().wrecks.get(0);
  FleetCommand.Fleet g=make(r1);H h2=live.get(g.id);
  ok(FleetCommand.mission(g.id,"recover",w.id,"the wreck of Hero")!=null,"an unknown wreck cannot be targeted");
  w.knownDay=FleetCommand.now();
  ok(FleetCommand.mission(g.id,"recover",w.id,"the wreck of Hero")==null&&"recover".equals(g.objType)&&h2.dest!=null&&w.entityId.equals(h2.dest.id),"a known wreck can be sent for");
  h2.outcome=new FleetCommand.Outcome(true,"Recovered Hero.",null);h2.outcome.shipId="newship";h2.outcome.shipName="Hero";
  h2.arrived=true;FleetCommand.advance(1);
  ok(h2.visits==1&&"recover".equals(h2.lastKind)&&w.entityId.equals(h2.lastTarget)&&FleetRecovery.RECOVERED.equals(w.state),"on arrival the wreck is recovered");
  ok(g.shipIds.contains("newship")&&"Hero".equals(g.shipNames.get("newship"))&&g.objType==null&&FleetRecovery.knownWrecks().isEmpty(),"the ship joins that fleet and the wreck is no longer offered");
  // A second fleet sent to the same place finds nothing: no second ship.
  Man r2=add("Rec2");FleetCommand.Fleet g2=make(r2);H h3=live.get(g2.id);w.state=FleetRecovery.WRECK;FleetCommand.mission(g2.id,"recover",w.id,"x");w.state=FleetRecovery.RECOVERED;
  h3.arrived=true;FleetCommand.advance(1);ok(h3.visits==0&&said(g2,"nothing left to recover"),"a second fleet arriving later recovers nothing");
  // Withdraw when it is unsafe.
  rsetup();a1=add("Hero");a2b=add("Other");r1=add("Rec");f=make(a1,a2b);h1=live.get(f.id);loseShip(a1,true,f,h1);w=FleetCommand.state().wrecks.get(0);w.knownDay=1;
  g=make(r1);h2=live.get(g.id);h2.personality="steady";FleetCommand.mission(g.id,"recover",w.id,"x");h2.arrived=true;h2.threat=new FleetDoctrine.Threat(1.5f,3);
  FleetCommand.advance(1);
  ok(h2.visits==0&&FleetRecovery.WRECK.equals(w.state)&&FleetCommand.RETREATING.equals(g.status)&&said(g,"Retreating")&&"recover".equals(g.objType),"with hostile forces at the wreck the fleet withdraws and reports, leaving it untouched and keeping the job");
  h2.threat=FleetDoctrine.Threat.NONE;h2.outcome=new FleetCommand.Outcome(true,"Recovered Hero.",null);h2.outcome.shipId="n2";h2.outcome.shipName="Hero";FleetCommand.advance(1);FleetCommand.advance(1);h2.arrived=true;FleetCommand.advance(1);
  ok(h2.visits==1&&FleetRecovery.RECOVERED.equals(w.state),"once it is safe the fleet goes back and does the job");
  // Rescue by a fleet; the captain comes home with it, once.
  rsetup();a1=add("Hero");a2b=add("Other");r1=add("Rec");f=make(a1,a2b);h1=live.get(f.id);loseShip(a1,true,f,h1);c=FleetCommand.state().captains.get(0);c.hideUntil=999f;
  g=make(r1);h2=live.get(g.id);
  ok(FleetCommand.mission(g.id,"rescue",c.id,c.name)!=null,"an unknown captain cannot be targeted");
  c.knownDay=FleetCommand.now();
  Man r3=add("Rec3");FleetCommand.Fleet g3=make(r3);H h4=live.get(g3.id);FleetCommand.mission(g3.id,"rescue",c.id,c.name);
  ok(FleetCommand.mission(g.id,"rescue",c.id,c.name)==null&&h2.dest!=null&&h2.dest.id.startsWith("pos:sys:"),"a known captain can be sent for, to the last known position");
  h2.arrived=true;FleetCommand.advance(1);
  ok(FleetRecovery.ABOARD.equals(c.state)&&g.id.equals(c.aboard)&&said(g,"is aboard"),"the fleet picks the captain up");
  playerLoc="sys";playerX=10f;playerY=20f;FleetCommand.advance(1);ok(FleetRecovery.ABOARD.equals(c.state),"nobody else can pick up a captain who is aboard");
  h4.arrived=true;FleetCommand.advance(1);ok(g.id.equals(c.aboard)&&said(g3,"nobody left to rescue")&&g3.objType==null,"a second fleet that arrives too late rescues nobody and the captain stays with the first");
  playerLoc="elsewhere";h2.near=true;FleetCommand.advance(1);ok(given.isEmpty(),"not handed over until the fleet returns");
  ok(FleetCommand.rejoin(g.id)==null&&FleetRecovery.RESCUED.equals(c.state)&&given.size()==1&&said(g,"Rescued captains handed over"),"when the fleet rejoins the captain is handed over, once");
  // Fleet lost with a captain aboard: missing again where it was last seen.
  rsetup();a1=add("Hero");a2b=add("Other");r1=add("Rec");f=make(a1,a2b);h1=live.get(f.id);loseShip(a1,true,f,h1);c=FleetCommand.state().captains.get(0);c.hideUntil=999f;c.knownDay=1;
  g=make(r1);h2=live.get(g.id);FleetCommand.mission(g.id,"rescue",c.id,c.name);h2.arrived=true;FleetCommand.advance(1);h2.pos=new FleetCommand.Position("sysZ","Far Place",5f,6f);FleetCommand.advance(1);
  h2.alive=false;for(int i=0;i<FleetCommand.MISSING_LIMIT;i++)FleetCommand.advance(1);
  ok(FleetCommand.LOST.equals(g.status)&&FleetRecovery.MISSING.equals(c.state)&&"sysZ".equals(c.locId)&&c.aboard==null,"a fleet lost with a rescued captain aboard leaves them missing at the fleet's last position");
  // Survival odds.
  rsetup();FleetCommand.Fleet dummy=new FleetCommand.Fleet();dummy.id="d";dummy.name="D";dummy.lastLoc="sys";dummy.lastLocName="Sys";
  int dead=0,alive=0;
  for(int i=0;i<200;i++){FleetCommand.ShipInfo si=new FleetCommand.ShipInfo();si.captainId="p"+i;si.captainName="P"+i;si.name="S"+i;dummy.info.put("s"+i,si);FleetRecovery.shipLost(dummy,"s"+i,"S"+i);}
  for(FleetCommand.Captain k:FleetCommand.state().captains)if(FleetRecovery.DEAD.equals(k.state))dead++;else alive++;
  ok(dead>10&&dead<80&&alive>dead,"ordinary captains usually survive, sometimes not: "+dead+" of 200 died");
  FleetCommand.state().captains.clear();for(int i=0;i<100;i++){FleetCommand.ShipInfo si=new FleetCommand.ShipInfo();si.captainId="q"+i;si.captainName="Q"+i;si.name="T"+i;si.prot=true;dummy.info.put("t"+i,si);FleetRecovery.shipLost(dummy,"t"+i,"T"+i);}
  boolean anyDead=false;for(FleetCommand.Captain k:FleetCommand.state().captains)if(FleetRecovery.DEAD.equals(k.state))anyDead=true;ok(!anyDead,"the captain of a protected ship always survives");
  // Dialogue.
  Set<String> lines=new HashSet<String>();for(String p:new String[]{"cautious","steady","aggressive","reckless"})lines.add(FleetRecovery.Text.line("home",p,"pod","Ana","Vigil"));
  ok(lines.size()==4,"a captain's words depend on their personality");
  ok(FleetRecovery.Text.line("distress","steady","pod","Ana","Vigil").contains("escape pod")&&FleetRecovery.Text.line("distress","steady","shelter","Ana","Vigil").contains("shelter")&&FleetRecovery.Text.line("distress","steady","damaged","Ana","Vigil").contains("damaged vessel"),"and on the circumstances");
  ok(FleetRecovery.Text.line("home",null,"pod","Ana","Vigil").contains("Ana"),"a captain with no known personality is handled");
  // Intel items.
  rsetup();withIntel();a1=add("Hero");a2b=add("Other");f=make(a1,a2b);h=live.get(f.id);loseShip(a1,true,f,h);w=FleetCommand.state().wrecks.get(0);c=FleetCommand.state().captains.get(0);c.hideUntil=999f;
  FleetCommandIntel.sync();ok(count(RecoveryIntel.class)==0,"nothing is listed in Intel while the player knows nothing");
  w.knownDay=1;c.knownDay=1;FleetCommandIntel.sync();ok(count(RecoveryIntel.class)==2,"a known wreck and a known missing captain each get an Intel item");
  RecoveryIntel ci=null;for(Object i:intelItems)if(i instanceof RecoveryIntel&&((RecoveryIntel)i).captain()!=null)ci=(RecoveryIntel)i;
  ci.getMapLocation(null);ok(marked!=null&&marked.startsWith("sys:10.0,20.0"),"the captain's marker is where they were last heard from: "+marked);
  w.state=FleetRecovery.RECOVERED;c.state=FleetRecovery.RESCUED;FleetCommandIntel.sync();ok(count(RecoveryIntel.class)==0&&ci.isHidden(),"resolved items disappear");
  // Saves.
  rsetup();a1=add("Hero");a2b=add("Other");f=make(a1,a2b);h=live.get(f.id);loseShip(a1,true,f,h);
  XStream x=new XStream(new DomDriver());x.allowTypesByWildcard(new String[]{"kete.fo.**","java.**"});FleetCommand.State back=(FleetCommand.State)x.fromXML(x.toXML(FleetCommand.state()));persistent.put(FleetCommand.KEY,back);
  ok(back.wrecks.size()==1&&back.captains.size()==1&&back.nextWreck==2&&back.nextCaptain==2&&back.wrecks.get(0).entityId!=null&&FleetCommand.get(f.id).info.containsKey(a2b.id),"wrecks, captains and ship records survive saving");
  FleetRecovery.reset();FleetCommand.State old=new FleetCommand.State();old.version=2;old.wrecks=null;old.captains=null;FleetCommand.Fleet o=new FleetCommand.Fleet();o.id="fcO";o.info=null;old.fleets.add(o);persistent.put(FleetCommand.KEY,old);
  FleetCommand.State up=FleetCommand.state();ok(up.version==3&&up.wrecks!=null&&up.captains!=null&&up.fleets.get(0).info!=null,"a phase 2 or 3 save loads with sensible defaults");
  // After a reload the stored variant is used (no live ship).
  rsetup();a1=add("Hero");a2b=add("Other");f=make(a1,a2b);h=live.get(f.id);protectedIds.add(a1.id);FleetCommand.advance(1);FleetRecovery.reset();h.members.remove(a1.api);FleetCommand.advance(1);
  ok(spawnedWrecks.size()==1&&lastLive==null,"after a reload the wreck is built from the stored record");
  // Game side wiring.
  String world=AiVarietyTests.read("src/kete/fo/FleetCommandWorld.java");
  ok(world.contains("Tags.VARIANT_ALWAYS_RECOVERABLE")&&world.contains("HeroCampaign.heroIndex"),"protected means the engine's always-recoverable flag or a legendary hull");
  ok(world.contains("params.durationDays=Float.MAX_VALUE")&&world.contains("e.setDiscoverable(true)")&&world.contains("lh_persistent_hero_wreck")&&world.contains("e.removeTag(Tags.EXPIRES)"),"wrecks never expire, can be discovered, and legendary ones carry the existing persistence tag");
  int mark=world.indexOf("e.getMemoryWithoutUpdate().set(DONE_KEY,true);\n   member.getRepairTracker()"),addm=world.indexOf("fleet.getFleetData().addFleetMember(member);\n   legendaryhulls.HeroOwnership.mark");
  ok(mark>0&&addm>mark,"a wreck is flagged done before its ship is added to the fleet, so it can be recovered once");
  ok(world.contains("e.isExpired()||e.getMemoryWithoutUpdate().getBoolean(DONE_KEY)){gone(entityId,e);return \"gone\";}"),"a recovered, expired or flagged wreck counts as gone");
  ok(world.contains("provision(player,fleet)")&&world.contains("player.getCargo().removeSupplies")||world.contains("from.getCargo().removeSupplies(supplies)"),"a new fleet is provisioned from the player's cargo, not created from nothing");
  ok(!world.contains("getMaxCapacity()*.7f-cargo.getSupplies()")&&!world.contains("cargo.getMaxFuel()-cargo.getFuel()")&&world.contains("supplyTarget(fleet)-cargo.getSupplies()")&&world.contains("fuelTarget(fleet)-cargo.getFuel()"),"resupply tops up to a month of supplies and a quarter tank, not to full");
  ok(world.contains("people().remove(personId)")&&world.contains("getNumNonMercOfficers(player)>=Misc.getMaxOfficers(player)"),"officers are handed over once and only if there is room");
 }

 // ---- phase 2 (issue #68) -------------------------------------------------------------------------
 static FleetComms.Link delayed(float d){return new FleetComms.Link(FleetComms.DELAYED,d);}
 static final FleetComms.Link CUT=new FleetComms.Link(FleetComms.DISCONNECTED,0f);
 static boolean said(FleetCommand.Fleet f,String part){for(FleetCommand.Event e:f.history)if(e.text.contains(part))return true;return false;}
 static FleetCommand.Event event(FleetCommand.Fleet f,String part){for(FleetCommand.Event e:f.history)if(e.text.contains(part))return e;return null;}

 static void comms()throws Exception{
  // The rules for the link itself.
  ok(FleetComms.classify(true,false,50f).connected()&&FleetComms.classify(false,true,50f).connected(),"beside the player, or in a system with a comm relay: connected whatever the distance");
  FleetComms.Link d=FleetComms.classify(false,false,10f);
  ok(FleetComms.DELAYED.equals(d.state)&&d.delay==2.5f,"within range but with no relay: delayed by distance (10 LY = 2.5 days)");
  ok(FleetComms.classify(false,false,0.1f).delay==FleetComms.MIN_DELAY,"the delay never drops below the minimum");
  ok(FleetComms.classify(false,false,FleetComms.RANGE_LY+1f).disconnected(),"beyond range with no relay: disconnected");
  ok(FleetComms.classify(false,false,FleetComms.RANGE_LY).delay>0&&!FleetComms.classify(false,false,FleetComms.RANGE_LY).disconnected(),"exactly at range is still reachable");
  // Connected: orders arrive at once.
  setup();Man a1=add("A");FleetCommand.Fleet f=make(a1);H h=live.get(f.id);
  ok(FleetCommand.sendTo(f.id,places.get(1))==null&&h.dest==places.get(1)&&FleetCommand.pending(f).isEmpty()&&FleetCommand.TRAVELLING.equals(f.status),"connected: the order is carried out at once");
  // Delayed: the order and the reply both take time, and the reply carries both times.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.link=delayed(2f);FleetCommand.advance(1);
  ok(FleetCommand.sendTo(f.id,places.get(1))==null,"delayed: an order can be sent");
  ok(h.dest==null&&FleetCommand.pending(f).size()==1&&FleetCommand.HOLDING.equals(f.status),"delayed: the fleet has not heard yet");
  FleetCommand.advance(1);ok(h.dest==null&&FleetCommand.pending(f).size()==1,"one day on, still in flight");
  FleetCommand.advance(1);ok(h.dest==places.get(1)&&FleetCommand.pending(f).isEmpty()&&FleetCommand.TRAVELLING.equals(f.status),"two days on, the fleet gets the order and acts on it");
  ok(!said(f,"Order received"),"its acknowledgement is still on the way back");
  clock=7;FleetCommand.advance(1);FleetCommand.advance(1);
  FleetCommand.Event ack=event(f,"Order received");
  ok(ack!=null&&ack.received!=null&&ack.when!=null&&!ack.when.equals(ack.received),"the acknowledgement arrives later and records both when it happened and when it was received");
  // A report made while connected is received at once and has no separate received time.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);FleetCommand.sendTo(f.id,places.get(1));h.arrived=true;FleetCommand.advance(1);
  FleetCommand.Event arrived=event(f,"Arrived");ok(arrived!=null&&arrived.received==null,"in contact: reports arrive at once, with no delay recorded");
 }

 static void doctrine()throws Exception{
  String[] who={"cautious","steady","aggressive","reckless"};float[] limit={.6f,1.0f,1.4f,2.0f};
  for(int i=0;i<who.length;i++){
   ok(FleetDoctrine.retreatRatio(who[i])==limit[i],who[i]+" retreats above "+limit[i]);
   ok(FleetDoctrine.decide(who[i],limit[i]-.05f,FleetDoctrine.Condition.FINE).action==FleetDoctrine.CONTINUE||limit[i]-.05f>=FleetDoctrine.HARD_RATIO,who[i]+" holds just below its limit");
  }
  ok(FleetDoctrine.retreatRatio("timid")==.6f&&FleetDoctrine.retreatRatio("weird")==1.0f&&FleetDoctrine.retreatRatio(null)==1.0f,"timid counts as cautious; unknown personalities as steady");
  ok(FleetDoctrine.decide("cautious",.7f,FleetDoctrine.Condition.FINE).action==FleetDoctrine.RETREAT&&!FleetDoctrine.decide("cautious",.7f,FleetDoctrine.Condition.FINE).override,"personality retreat is not an override");
  FleetDoctrine.Decision hard=FleetDoctrine.decide("reckless",1.8f,FleetDoctrine.Condition.FINE);
  ok(hard.action==FleetDoctrine.RETREAT&&hard.override,"a reckless commander is still forced back by the hard limit, and it is flagged as an override");
  ok(FleetDoctrine.decide("reckless",1.5f,FleetDoctrine.Condition.FINE).action==FleetDoctrine.CONTINUE,"below the hard limit a reckless commander presses on");
  ok(FleetDoctrine.decide("reckless",0f,new FleetDoctrine.Condition(.3f,1f,1f,1f)).override,"hulls under the hard floor force a retreat even from a reckless commander");
  ok(FleetDoctrine.decide("steady",0f,new FleetDoctrine.Condition(1f,1f,.05f,1f)).action==FleetDoctrine.RESUPPLY,"nearly out of supplies: resupply");
  ok(FleetDoctrine.decide("cautious",0f,new FleetDoctrine.Condition(1f,1f,.4f,1f)).action==FleetDoctrine.RESUPPLY&&FleetDoctrine.decide("reckless",0f,new FleetDoctrine.Condition(1f,1f,.4f,1f)).action==FleetDoctrine.CONTINUE,"personality moves the resupply threshold");
  ok(FleetDoctrine.resumeRatio("steady")<FleetDoctrine.retreatRatio("steady"),"resuming needs a clearly lower threat than retreating (no flapping)");
  // In the simulation.
  setup();Man a1=add("A");FleetCommand.Fleet f=make(a1);H h=live.get(f.id);h.personality="cautious";FleetCommand.sendTo(f.id,places.get(1));
  h.threat=new FleetDoctrine.Threat(.8f,2);FleetCommand.advance(1);
  ok(FleetCommand.RETREATING.equals(f.status)&&h.dest==h.fallback&&!h.engage,"a cautious commander falls back from a strong enemy and stops seeking combat");
  ok(said(f,"Retreating")&&!said(f,"Survival override"),"the retreat is logged as a personal decision");
  h.threat=new FleetDoctrine.Threat(.5f,1);FleetCommand.advance(1);FleetCommand.advance(1);ok(FleetCommand.RETREATING.equals(f.status),"between the two thresholds it does not resume (hysteresis)");
  h.threat=FleetDoctrine.Threat.NONE;h.arrived=true;FleetCommand.advance(.5f);ok(FleetCommand.RETREATING.equals(f.status),"it waits a day of calm before resuming");
  FleetCommand.advance(.6f);ok(FleetCommand.TRAVELLING.equals(f.status)&&h.dest==places.get(1)&&h.engage,"once clear it resumes its objective");
  // Survival override.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.personality="reckless";FleetCommand.sendTo(f.id,places.get(1));h.threat=new FleetDoctrine.Threat(1.9f,4);FleetCommand.advance(1);
  ok(FleetCommand.RETREATING.equals(f.status)&&said(f,"Survival override"),"a hard limit overrides a reckless personality and the override is logged");
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.personality="reckless";FleetCommand.sendTo(f.id,places.get(1));h.threat=new FleetDoctrine.Threat(1.5f,2);FleetCommand.advance(1);
  ok(FleetCommand.TRAVELLING.equals(f.status),"the same threat does not turn a reckless commander back");
  // Being cut off never changes the decision.
  String[] seen=new String[2];
  for(int k=0;k<2;k++){
   setup();a1=add("A");f=make(a1);h=live.get(f.id);h.personality="steady";h.link=k==0?FleetComms.UP:CUT;FleetCommand.sendTo(f.id,places.get(1));
   if(k==1){FleetCommand.advance(1);h.link=CUT;}
   h.threat=new FleetDoctrine.Threat(1.2f,2);FleetCommand.advance(1);seen[k]=f.status+"/"+h.engage+"/"+(h.dest==h.fallback);
  }
  ok(seen[0].equals(seen[1]),"a disconnected commander decides exactly as a connected one: "+seen[0]+" vs "+seen[1]);
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.personality="steady";h.link=CUT;FleetCommand.advance(1);h.threat=new FleetDoctrine.Threat(1.0f,2);FleetCommand.advance(1);
  ok(!FleetCommand.RETREATING.equals(f.status),"being cut off does not make a steady commander retreat from a threat it would accept");
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.personality="aggressive";h.link=CUT;h.threat=new FleetDoctrine.Threat(1.5f,2);FleetCommand.advance(1);
  ok(FleetCommand.RETREATING.equals(f.status),"nor does it make an aggressive commander take a fight it would decline");
  // Resupply.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);FleetCommand.sendTo(f.id,places.get(1));h.cond=new FleetDoctrine.Condition(1f,1f,.05f,1f);FleetCommand.advance(1);
  ok(FleetCommand.RESUPPLYING.equals(f.status)&&h.dest==h.fallback,"short of supplies the fleet heads for a friendly market");
  float before=f.budget;h.arrived=true;h.docked=true;FleetCommand.advance(1);
  ok(h.cond==FleetDoctrine.Condition.FINE&&f.budget<before-10&&said(f,"Resupplied"),"it buys supplies at the market, paid from its own budget");
  ok(FleetCommand.TRAVELLING.equals(f.status)&&h.dest==places.get(1),"and returns to its objective when restocked");
  // A stop is capped and not repeated.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);f.budget=100000;h.cond=new FleetDoctrine.Condition(1f,1f,.05f,1f);h.resupplyCost=1e9f;FleetCommand.advance(1);h.arrived=true;h.docked=true;float b0=f.budget;
  h.cond=new FleetDoctrine.Condition(1f,1f,.05f,1f);FleetCommand.advance(1);
  ok(h.lastMax<=b0*FleetCommand.RESUPPLY_SHARE&&h.lastMax>=(b0-100)*FleetCommand.RESUPPLY_SHARE&&f.budget>=b0*(1-FleetCommand.RESUPPLY_SHARE)-100,"one resupply stop spends at most a quarter of the budget: asked for "+h.lastMax);
  ok(!FleetCommand.RESUPPLYING.equals(f.status),"it carries on afterwards even if it could not afford everything");
  h.cond=new FleetDoctrine.Condition(1f,1f,.05f,1f);float b1=f.budget;h.lastMax=-1;for(int i=0;i<5;i++)FleetCommand.advance(1);
  ok(h.lastMax==-1&&f.budget>b1-100,"it does not go straight back for more: there is a cooldown ("+h.lastMax+")");
  for(int i=0;i<6;i++)FleetCommand.advance(1);ok(FleetCommand.RESUPPLYING.equals(f.status)||h.lastMax>0,"after the cooldown it can resupply again");
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.cond=new FleetDoctrine.Condition(1f,1f,.05f,1f);FleetCommand.advance(1);f.budget=500;h.resupplyCost=1000;h.arrived=true;h.docked=true;
  h.cond=new FleetDoctrine.Condition(1f,1f,.05f,1f);FleetCommand.advance(1);ok(f.budget>=0,"resupply never spends more than the budget");
 }

 static void objectives()throws Exception{
  // Go and hold, then the standing order.
  setup();Man a1=add("A");FleetCommand.Fleet f=make(a1);H h=live.get(f.id);
  FleetCommand.sendTo(f.id,places.get(1));ok("go".equals(f.objType)&&"Far Station".equals(f.objName),"the objective is recorded");
  h.arrived=true;FleetCommand.advance(1);ok(FleetCommand.HOLDING.equals(f.status)&&f.objType==null&&said(f,"Objective complete")&&said(f,"holding position"),"default standing order: hold where the objective ended");
  setup();a1=add("A");f=make(a1);h=live.get(f.id);ok(FleetCommand.standing(f.id,"home")==null&&"home".equals(f.standing),"the standing order can be changed");
  FleetCommand.sendTo(f.id,places.get(1));h.arrived=true;FleetCommand.advance(1);
  ok(FleetCommand.RECALLING.equals(f.status)&&h.dest==places.get(0),"standing order 'home': it returns by itself when the objective is done");
  ok(FleetCommand.standing(f.id,"nonsense")==null&&"hold".equals(f.standing),"anything else means hold position");
  // Patrol.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);ok(FleetCommand.patrol(f.id,systemList.get(0))==null,"patrol order accepted");
  ok(FleetCommand.PATROLLING.equals(f.status)&&h.dest==stopList.get(0)&&"patrol".equals(f.objType),"a patrol starts at the first stop");
  FleetCommand.advance(1);ok(h.dest==stopList.get(0),"it does not move on before reaching the stop");
  h.arrived=true;FleetCommand.advance(.5f);ok(h.dest==stopList.get(0),"it dwells at a stop");
  FleetCommand.advance(.6f);ok(h.dest==stopList.get(1)&&f.patrolIndex==1,"then goes to the next");
  h.arrived=true;FleetCommand.advance(1);FleetCommand.advance(1);h.arrived=true;FleetCommand.advance(1);ok(h.dest==stopList.get(0)&&f.patrolIndex==0,"the patrol loops");
  stopList.clear();FleetCommand.advance(1);ok(FleetCommand.HOLDING.equals(f.status)&&f.objType==null&&said(f,"Patrol ended"),"a patrol with nothing left to visit ends and holds");
  setup();a1=add("A");f=make(a1);stopList.clear();ok(FleetCommand.patrol(f.id,systemList.get(0))!=null&&FleetCommand.patrol(f.id,null)!=null,"nothing to patrol, or no system: refused");
  // Recall ends the objective.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);FleetCommand.patrol(f.id,systemList.get(0));FleetCommand.recall(f.id,null);
  ok(FleetCommand.RECALLING.equals(f.status)&&f.objType==null,"a recall ends the objective");
  h.arrived=true;FleetCommand.advance(1);ok(FleetCommand.HOLDING.equals(f.status),"and the fleet waits at home");
  // Money arrives with the order.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.link=delayed(2f);FleetCommand.advance(1);float fb=f.budget,c=credits;
  FleetCommand.fund(f.id,5000);ok(credits==c-5000&&f.budget<=fb,"funding leaves your account at once but is not in the fleet's budget yet");
  FleetCommand.advance(2);ok(f.budget>fb+4000,"it reaches the budget when the order is delivered");
  // Rejoining returns money still in flight.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.link=delayed(5f);FleetCommand.advance(1);c=credits;FleetCommand.fund(f.id,5000);h.near=true;h.link=FleetComms.UP;
  FleetCommand.refreshLink(f,h);f.orders.get(0).deliverDay=999f;float left=f.budget;FleetCommand.rejoin(f.id);ok(credits==c-5000+5000+left,"rejoining refunds the budget and any funding still in flight");
 }

 static void knowledge()throws Exception{
  // Unreachable commander: continues the mission sensibly.
  setup();Man a1=add("A");FleetCommand.Fleet f=make(a1);H h=live.get(f.id);FleetCommand.standing(f.id,"home");FleetCommand.sendTo(f.id,places.get(1));
  h.link=CUT;FleetCommand.advance(1);ok(said(f,"Out of contact"),"the player is told contact was lost");
  h.arrived=true;FleetCommand.advance(1);
  ok(FleetCommand.RECALLING.equals(f.status)&&h.dest==places.get(0),"cut off, the commander finishes the objective and follows the standing order");
  ok(!said(f,"Arrived"),"but the player has not been told yet: no instant remote knowledge");
  ok(f.known.day<FleetCommand.now()&&!FleetCommand.RECALLING.equals(f.known.status),"the last-known state is old, not live");
  String shown=FleetCommandIntel.statusText(f);ok(shown.startsWith("last reported"),"the Intel page says it is the last report: "+shown);
  ok(!shown.contains("returning"),"and shows the stale state, not what is really happening");
  // Pending recall is not applied early.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);FleetCommand.sendTo(f.id,places.get(1));h.link=CUT;FleetCommand.advance(1);
  FleetCommand.recall(f.id,null);for(int i=0;i<5;i++)FleetCommand.advance(1);
  ok(FleetCommand.pending(f).size()==1&&FleetCommand.TRAVELLING.equals(f.status)&&h.dest==places.get(1),"a recall sent into silence waits; the fleet carries on with its mission");
  ok(f.orders.get(f.orders.size()-1).deliverDay<0,"it has no delivery time until contact returns");
  // Contact returns: held orders flow, reports synchronise.
  h.arrived=true;FleetCommand.advance(1);h.near=false;h.members.clear();h.members.add(a1.api);
  h.link=delayed(1f);FleetCommand.advance(1);
  ok(said(f,"Contact restored")&&FleetCommand.pending(f).size()==1&&f.orders.get(f.orders.size()-1).deliverDay>0,"contact restored: the held order now has a delivery time");
  ok(!FleetCommand.RECALLING.equals(f.status),"still not applied before it arrives");
  FleetCommand.advance(1);ok(FleetCommand.RECALLING.equals(f.status)&&FleetCommand.pending(f).isEmpty(),"it is applied once delivered");
  FleetCommand.advance(1);FleetCommand.advance(1);
  FleetCommand.Event e=event(f,"Arrived at Far Station");
  ok(e!=null&&e.received!=null&&e.when!=null,"reports made while cut off arrive after contact returns, with the event time and the received time");
  ok(f.outbox.stream().noneMatch(m->"event".equals(m.kind)),"no report is left behind");
  ok(f.known.any&&f.known.day>0&&"Test system".equals(f.known.locName),"the last-known state is synchronised");
  // Held reports wait for contact; the player cannot see the fleet's real position.
  setup();withIntel();a1=add("A");f=make(a1);h=live.get(f.id);FleetCommand.advance(1);h.pos=new FleetCommand.Position("sysOld","Old Place",1f,2f);FleetCommand.advance(2);
  h.link=CUT;h.pos=new FleetCommand.Position("sysNew","New Place",50f,60f);FleetCommand.advance(3);
  FleetIntel item=null;for(Object i:intelItems)if(i instanceof FleetIntel)item=(FleetIntel)i;
  item.getMapLocation(null);ok("sysOld:1.0,2.0".equals(marked),"cut off, the map marks where the fleet was last reported, not where it is: "+marked);
  h.token=proxy(com.fs.starfarer.api.campaign.SectorEntityToken.class,(n,t,x)->null);ok(item.getMapLocation(null)==null,"it never returns the live entity while out of contact");
  h.link=FleetComms.UP;FleetCommand.advance(1);ok(item.getMapLocation(null)==h.token,"in contact again, the marker follows the fleet");
  // Fleet lost while out of contact: the player finds out after a silence.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);for(int i=0;i<15;i++)FleetCommand.advance(1);h.link=CUT;FleetCommand.advance(1);h.alive=false;
  for(int i=0;i<FleetCommand.MISSING_LIMIT;i++)FleetCommand.advance(1);
  ok(FleetCommand.LOST.equals(f.status)&&!f.lostAnnounced&&f.shownActive(),"a fleet lost out of contact is still shown as active: the player does not know");
  ok(FleetCommand.sendTo(f.id,places.get(1))==null,"so orders can still be sent to it");
  c0();FleetCommand.advance(FleetCommand.SILENCE_DAYS);ok(f.lostAnnounced&&!f.shownActive()&&said(f,"Contact lost"),"after a long silence the player concludes it is lost");
  ok(event(f,"Contact lost").received!=null,"the loss is recorded with when it was discovered");
  // Fleet lost while in contact: reported at once.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.alive=false;for(int i=0;i<FleetCommand.MISSING_LIMIT;i++)FleetCommand.advance(1);
  ok(f.lostAnnounced&&!f.shownActive(),"in contact, a lost fleet is reported straight away");
  // Delayed: after the delay.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.link=delayed(3f);FleetCommand.advance(1);h.alive=false;
  for(int i=0;i<FleetCommand.MISSING_LIMIT;i++)FleetCommand.advance(1);ok(!f.lostAnnounced,"delayed: the news of a loss is still travelling");
  FleetCommand.advance(3);ok(f.lostAnnounced,"and arrives after the delay");
  // Funding in flight is returned when a loss is discovered.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.link=CUT;FleetCommand.advance(1);float c=credits;FleetCommand.fund(f.id,4000);h.alive=false;
  for(int i=0;i<FleetCommand.MISSING_LIMIT;i++)FleetCommand.advance(1);FleetCommand.advance(FleetCommand.SILENCE_DAYS);
  ok(credits==c,"money sent to a fleet that turns out to be lost is returned");
  // Saves.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.link=delayed(2f);FleetCommand.advance(1);FleetCommand.sendTo(f.id,places.get(1));FleetCommand.advance(1);
  XStream x=new XStream(new DomDriver());x.allowTypesByWildcard(new String[]{"kete.fo.**","java.**"});
  FleetCommand.State back=(FleetCommand.State)x.fromXML(x.toXML(FleetCommand.state()));persistent.put(FleetCommand.KEY,back);FleetCommand.Fleet g=FleetCommand.get(f.id);
  ok(g.orders.size()==f.orders.size()&&g.outbox.size()==f.outbox.size()&&g.known.any==f.known.any&&back.day==FleetCommand.now()&&g.link.equals(FleetComms.DELAYED),"orders in flight, held reports and last-known state survive saving");
  FleetCommand.State old=new FleetCommand.State();old.version=1;FleetCommand.Fleet o=new FleetCommand.Fleet();o.id="fcOld";o.orders=null;o.outbox=null;o.known=null;o.standing=null;o.link=null;old.fleets.add(o);persistent.put(FleetCommand.KEY,old);
  FleetCommand.State up=FleetCommand.state();ok(up.version==3&&up.fleets.get(0).orders!=null&&up.fleets.get(0).known!=null&&"hold".equals(up.fleets.get(0).standing)&&FleetComms.CONNECTED.equals(up.fleets.get(0).link),"a phase 1 save loads with sensible defaults");
 }
 static void c0(){}
}
