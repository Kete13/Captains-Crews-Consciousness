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
   api=proxy(FleetMemberAPI.class,(n,t,a)->{if(n.equals("getId"))return id;if(n.equals("getShipName"))return this.name;if(n.equals("getCaptain"))return captain;if(n.equals("setCaptain")){captain=(PersonAPI)a[0];return null;}return null;});}
  void newCaptain(){final String cid="c"+(ids++);final String nm="Cap "+name;captain=proxy(PersonAPI.class,(n,t,a)->{if(n.equals("getId"))return cid;if(n.equals("getNameString"))return nm;if(n.equals("isAICore"))return ai;if(n.equals("isPlayer"))return player;if(n.equals("isDefault"))return def;if(n.equals("getPortraitSprite"))return "graphics/portraits/"+nm+".png";return null;});}
 }
 static class H implements FleetCommand.Handle{
  FleetCommand.Dock nextDock=new FleetCommand.Dock();String restockText="";int docks,restocks;float dockCut;
  java.util.List<FleetShopping.Candidate> offerList=new ArrayList<FleetShopping.Candidate>();FleetCommand.Bought nextBought;int buys;String boughtKey;float upkeepNow=100f;public java.util.List<FleetShopping.Candidate> offers(String b,float ly){return offerList;}public FleetCommand.Bought buyShip(String b,String key){buys++;boughtKey=key;return nextBought;}public float upkeepMonth(){return upkeepNow;}
  java.util.List<FleetShopping.Candidate> ownedList=new ArrayList<FleetShopping.Candidate>();public java.util.List<FleetShopping.Candidate> fleetShips(){return ownedList;}FleetCommand.ShipDrop nextSale;List<String> saleAsked;public FleetCommand.ShipDrop sellShips(String b,List<String> ids,float ly,float cut){saleAsked=ids;saleAt=b;saleCut=cut;return nextSale==null?new FleetCommand.ShipDrop():nextSale;}String saleAt;float saleCut=-1f;
  FleetCommand.ShipDrop nextCollect,nextReturn;int collects;String collectAt,returnAt;List<String> returnAsked;
  public FleetCommand.ShipDrop collectShips(String m,int max){collects++;collectAt=m;return nextCollect==null?new FleetCommand.ShipDrop():nextCollect;}
  public FleetCommand.ShipDrop returnShips(String m,List<String> ids){returnAt=m;returnAsked=new ArrayList<String>(ids);return nextReturn==null?new FleetCommand.ShipDrop():nextReturn;}float rangeNow=12f;static float lastRange;FleetCommand.ShipDrop nextDrop;List<String> dropAsked;public float rangeLY(){return rangeNow;}public FleetCommand.ShipDrop unloadShips(String b,List<String> ids){dropAsked=ids;return nextDrop==null?new FleetCommand.ShipDrop():nextDrop;}FleetCommand.Trip nextTrip;int provisions;float provisionFuel,provisionSpend;String storageText="storage ok";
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
  // trading
  List<FleetTrade.Quote> quoteList=new ArrayList<FleetTrade.Quote>();Map<String,Integer> storedMap=new HashMap<String,Integer>();int room=500,deposited,depositCap=100000,buys2,sells2;String depositedWhat;float buyUnit=10f,sellUnit=15f;int sellCap=100000;
  public List<FleetTrade.Quote> quotes(String b,float ly){return quoteList;}public Map<String,Integer> stored(String b){return storedMap;}public int cargoRoom(){return room;}
  public Map<String,Float> basePrices(){Map<String,Float> m=new HashMap<String,Float>();m.put("supplies",100f);m.put("fuel",25f);m.put("heavy_machinery",200f);return m;}
  public FleetTrade.Deal buy(String mk,String c,int qty,float max){buys2++;int u=Math.min(Math.min(qty,room),(int)(max/buyUnit));return new FleetTrade.Deal(u,u*buyUnit);}
  public FleetTrade.Deal sell(String mk,String c,int qty){sells2++;int u=Math.min(qty,sellCap);return new FleetTrade.Deal(u,u*sellUnit);}
  public int deposit(String b,String c,int qty){int u=Math.min(qty,depositCap);deposited+=u;depositedWhat=c;return u;}
  // bounties
  List<FleetBounty.Target> bountyList=new ArrayList<FleetBounty.Target>();String chasing,huntState="alive";int chases;boolean chaseFails;
  public List<FleetBounty.Target> bounties(String b,float ly){return bountyList;}
  public boolean chase(String id){if(chaseFails)return false;chases++;chasing=id;return true;}
  public String bountyState(String id){return huntState;}
 }
 static List<FleetMemberAPI> player;static FleetMemberAPI flagship;static float credits;static boolean enabled,spawnFails,spawnThrows;static long clock;
 static final Map<String,H> live=new HashMap<String,H>();static final Set<String> hidden=new HashSet<String>();static List<String> told=new ArrayList<String>();
 static java.util.Set<String> dealtWith=new java.util.HashSet<String>();static List<FleetCommand.Place> places,systemList,stopList;static int spawned;static String marked;static List<String> sweepList=new ArrayList<String>();static java.util.Set<String> farIds=new java.util.HashSet<String>();
 static final FleetCommand.World fake=new FleetCommand.World(){
  public boolean enabled(){return enabled;}public long timestamp(){return clock;}public float daysSince(long ts){return clock-ts;}public String date(){return "day "+clock;}public float days(float s){return s;}
  public float credits(){return credits;}public void charge(float c){credits-=c;}public void refund(float c){credits+=c;}
  public List<FleetMemberAPI> playerShips(){return player;}public FleetMemberAPI flagship(){return flagship;}
  public List<FleetCommand.Place> places(){return places;}public FleetCommand.Place nearestPlace(){return places.isEmpty()?null:places.get(0);}
  public String spawnWreck(FleetCommand.Wreck w,FleetMemberAPI liveShip){if(wreckFails)return null;spawnedWrecks.add(w);lastLive=liveShip;String id="ent"+spawnedWrecks.size();wreckStates.put(id,"present");return id;}
  public String wreckStatus(String id){String s=wreckStates.get(id);return s==null?"gone":s;}
  public PersonAPI person(String id){return kept.get(id);}public void keepPerson(PersonAPI p){kept.put(p.getId(),p);}
  public boolean giveOfficer(String id){if(!berth)return false;given.add(id);return true;}
  public boolean playerNear(String loc,float x,float y,float range){if(loc==null||!loc.equals(playerLoc))return false;float dx=playerX-x,dy=playerY-y;return dx*dx+dy*dy<=range*range;}
  public float journeyDays(String loc,float x,float y){return 10f;}public boolean withPlayer(String id){for(FleetMemberAPI m:player)if(id.equals(m.getId()))return true;return false;}public boolean protectedShip(FleetMemberAPI m){return protectedIds.contains(m.getId());}
  public FleetCommand.Place place(String id){if(id!=null&&id.startsWith("ent"))return new FleetCommand.Place(id,"Wreck site");if(id!=null&&id.startsWith("pos:"))return new FleetCommand.Place(id,"a last known position");for(FleetCommand.Place p:places)if(p.id.equals(id))return p;return null;}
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
  public List<FleetSaleDock.Dock> saleDocks(String b,float ly){return new ArrayList<FleetSaleDock.Dock>(dockList);}
  public FleetCommand.Place saleMarket(String from,float ly){return saleMkt;}
  public void ensureSaleDocks(boolean want){docksWanted=want;}
  public float saleCommission(){return commission;}
 };
 static List<FleetSaleDock.Dock> dockList=new ArrayList<FleetSaleDock.Dock>();static FleetCommand.Place saleMkt;static float commission=.1f;static Boolean docksWanted;
 static List<FleetCommand.Place> baseList=new ArrayList<FleetCommand.Place>(),exploreList=new ArrayList<FleetCommand.Place>();
 static void setup(){
  init();baseList=new ArrayList<FleetCommand.Place>(Arrays.asList(new FleetCommand.Place("home","Home Port")));persistent.remove(FleetCommand.KEY);FleetCommand.world=fake;FleetCommand.upkeep=m->300f;// 10 credits a day per ship
  player=new ArrayList<FleetMemberAPI>();flagship=null;credits=200000;enabled=true;spawnFails=spawnThrows=false;clock=1;live.clear();hidden.clear();told.clear();spawned=0;marked=null;systemList=new ArrayList<FleetCommand.Place>(Arrays.asList(new FleetCommand.Place("sysA","Alpha")));stopList=new ArrayList<FleetCommand.Place>(Arrays.asList(new FleetCommand.Place("s1","Stop One"),new FleetCommand.Place("s2","Stop Two"),new FleetCommand.Place("s3","Stop Three")));
  places=new ArrayList<FleetCommand.Place>(Arrays.asList(new FleetCommand.Place("home","Home Port"),new FleetCommand.Place("far","Far Station"),new FleetCommand.Place("wreck1","Old Wreck")));
  dockList=new ArrayList<FleetSaleDock.Dock>();saleMkt=null;commission=.1f;docksWanted=null;
 }
 static Man add(String name){Man m=new Man(name,false);player.add(m.api);return m;}
 static List<FleetMemberAPI> list(Man... ms){List<FleetMemberAPI> l=new ArrayList<FleetMemberAPI>();for(Man m:ms)l.add(m.api);return l;}
 /** Puts a fleet on the road to a place, as an order used to. */
 static String go(String id,FleetCommand.Place p){FleetCommand.Fleet f=FleetCommand.get(id);H h=live.get(id);if(f==null||p==null)return "no";h.dest=p;f.status=FleetCommand.TRAVELLING;f.destId=p.id;f.destName=p.name;f.objType="sweep";f.objId="sysA";f.objName="Sys A";f.phase="out";return null;}
 static FleetCommand.Fleet make(Man... ms){
  ok(FleetCommand.createAutonomous("Test",list(ms),ms[0].api,baseList.get(0))==null,"fleet created");
  List<FleetCommand.Fleet> all=FleetCommand.fleets();FleetCommand.Fleet made=all.get(all.size()-1);made.purse=50000;go(made.id,places.get(1));return made;
 }

 public static void main(String[] a)throws Exception{rules();ticks();rejoin();reabsorb();persistence();integration();intel();wiring();worldRules();commanderKept();recovery();comms();doctrine();knowledge();System.out.println("PASS: "+checks+" fleet command checks");}

 static void rules()throws Exception{
  setup();Man a1=add("A"),a2=add("B"),core=new Man("Core",true);player.add(core.api);Man flag=add("Flag");flagship=flag.api;
  ok(FleetCommand.checkAutonomous(list(a1),a1.api,baseList.get(0))==null,"a valid fleet passes");
  enabled=false;ok(FleetCommand.checkAutonomous(list(a1),a1.api,baseList.get(0))!=null,"switched off: refused");enabled=true;
  ok(FleetCommand.checkAutonomous(new ArrayList<FleetMemberAPI>(),a1.api,baseList.get(0))!=null,"no ships: refused");
  ok(FleetCommand.checkAutonomous(list(flag),flag.api,baseList.get(0))!=null,"the flagship cannot be sent");
  ok(FleetCommand.checkAutonomous(list(a1,a1),a1.api,baseList.get(0))!=null,"a ship chosen twice is refused");
  Man stranger=new Man("Stranger",false);ok(FleetCommand.checkAutonomous(list(stranger),stranger.api,baseList.get(0))!=null,"a ship that is not in your fleet is refused");
  ok(FleetCommand.checkAutonomous(list(core),core.api,baseList.get(0))!=null,"an AI core cannot command");
  ok(FleetCommand.checkAutonomous(list(a1,core),core.api,baseList.get(0))!=null,"the commander must be a human officer even if humans are present");
  ok(FleetCommand.checkAutonomous(list(a1,a2),null,baseList.get(0))!=null,"a commander is required");
  ok(FleetCommand.checkAutonomous(list(a1),a2.api,baseList.get(0))!=null,"the commander must captain one of the chosen ships");
  a1.player=true;ok(FleetCommand.checkAutonomous(list(a1),a1.api,baseList.get(0))!=null,"the player cannot be the commander");a1.player=false;
  a1.def=true;ok(FleetCommand.checkAutonomous(list(a1),a1.api,baseList.get(0))!=null,"a ship with no officer cannot provide the commander");a1.def=false;
  ok(FleetCommand.available().contains(a1.api)&&!FleetCommand.available().contains(flag.api),"the flagship is not available");
  ok(FleetCommand.commanders(list(a1,core)).size()==1&&FleetCommand.commanders(list(a1,core)).get(0)==a1.api,"only human captains are offered as commander");
 }



 static void ticks()throws Exception{
  setup();Man a1=add("A"),a2=add("B");FleetCommand.Fleet f=make(a1,a2);H h=live.get(f.id);
  // The module off: nothing runs.
  int quiet=f.history.size();enabled=false;FleetCommand.advance(10);ok(f.history.size()==quiet,"the module off: no simulation");enabled=true;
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
  ok(FleetCommand.LOST.equals(k.status)&&(k.shipIds.contains(d1.id)||k.lostShips.containsKey(d1.id)),"repeated misses mark it lost, and its ships are accounted for (still with you, or recorded as lost)");
 }

 static void reabsorb()throws Exception{
  setup();Man a1=add("A");FleetCommand.Fleet f=make(a1);H h=live.get(f.id);
  ok(!FleetCommand.canReabsorb(f)&&FleetCommand.reabsorb(f.id)!=null,"far away it cannot be reabsorbed either");
  h.near=true;go(f.id,places.get(1));FleetCommand.advance(.5f);ok(FleetCommand.canReabsorb(f)&&FleetCommand.reabsorb(f.id)==null&&FleetCommand.DISBANDED.equals(f.status),"met in space mid-journey, it can be reabsorbed at once");
 }
 static void rejoin()throws Exception{
  setup();Man a1=add("A"),a2=add("B");FleetCommand.Fleet f=make(a1,a2);H h=live.get(f.id);
  ok(!FleetCommand.canRejoin(f)&&FleetCommand.rejoin(f.id)!=null,"a fleet far from you cannot rejoin");
  h.near=true;go(f.id,places.get(1));ok(!FleetCommand.canRejoin(f),"a travelling fleet cannot rejoin");
  FleetCommand.recall(f.id,null);ok(!FleetCommand.canRejoin(f),"a recalling fleet cannot rejoin");
  f.status=FleetCommand.HOLDING;f.purse=1234;float c=credits;
  ok(FleetCommand.canRejoin(f)&&FleetCommand.rejoin(f.id)==null,"holding and near: it rejoins");
  ok(player.contains(a1.api)&&player.contains(a2.api)&&!h.alive&&credits==c+1234,"the same ships are back and the purse is returned");
  ok(FleetCommand.DISBANDED.equals(f.status)&&f.purse==0&&!f.active()&&!FleetCommand.holds(a1.id),"the fleet is disbanded and no longer holds the ships");
  ok(FleetCommand.rejoin(f.id)!=null&&FleetCommand.recall(f.id,null)!=null,"a disbanded fleet cannot do anything");
  int once=0;for(FleetMemberAPI m:player)if(m==a1.api)once++;ok(once==1,"no ship is duplicated by rejoining");
  ok(FleetCommand.available().contains(a1.api),"the ships can be sent again");
  FleetCommand.advance(5);ok(f.purse==0,"disbanded fleets do nothing");
 }

 static void persistence()throws Exception{
  setup();Man a1=add("A"),a2=add("B");FleetCommand.Fleet f=make(a1,a2);go(f.id,places.get(1));f.lostShips.put("old","Gone");
  XStream x=new XStream(new DomDriver());x.allowTypesByWildcard(new String[]{"kete.fo.**","java.**"});
  String xml=x.toXML(FleetCommand.state());
  ok(!xml.contains("$Proxy")&&!xml.contains("Proxy"),"the saved record holds ids, names and numbers only");
  FleetCommand.State back=(FleetCommand.State)x.fromXML(xml);persistent.put(FleetCommand.KEY,back);
  FleetCommand.Fleet g=FleetCommand.get(f.id);
  ok(g!=null&&g.name.equals("Test")&&g.shipIds.equals(f.shipIds)&&g.shipNames.equals(f.shipNames)&&g.purse==f.purse&&g.destId.equals("far")&&FleetCommand.TRAVELLING.equals(g.status)&&g.lostShips.containsKey("old")&&g.history.size()==f.history.size(),"a saved fleet loads back identical");
  ok(back.next==2&&FleetCommand.holds(a1.id),"the id counter and held ships survive a reload");
  Man c=add("D");ok(FleetCommand.createAutonomous("Third",list(c),c.api,baseList.get(0))==null&&!FleetCommand.get("fc2").id.equals(FleetCommand.get("fc2").name),"ids never repeat after a reload");
  // Old or partial data loads.
  FleetCommand.State partial=new FleetCommand.State();FleetCommand.Fleet p=new FleetCommand.Fleet();p.id="fcX";p.shipIds=null;p.shipNames=null;p.history=null;p.lostShips=null;p.status=null;partial.fleets.add(p);persistent.put(FleetCommand.KEY,partial);
  FleetCommand.State n=FleetCommand.state();ok(n.fleets.get(0).shipIds!=null&&n.fleets.get(0).history!=null&&n.fleets.get(0).status!=null,"missing fields are filled in on load");
  persistent.put(FleetCommand.KEY,"garbage");ok(FleetCommand.state()!=null&&FleetCommand.state().fleets.isEmpty(),"unreadable data is replaced with an empty registry");
  // Switching the module off keeps everything.
  setup();Man d=add("E");FleetCommand.Fleet k=make(d);enabled=false;
  ok(FleetCommand.get(k.id)!=null&&FleetCommand.holds(d.id)&&k.purse==50000,"switched off: records and holds are kept");
  FleetCommand.advance(30);ok(k.purse==50000,"switched off: nothing is spent or changed");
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
  ok(item.getName().equals("Active explorer fleet: Test")&&item.getIcon().equals("graphics/portraits/Cap A.png")&&f.commanderPortrait.equals(item.getIcon()),"the item is named for the fleet with the active-fleet prefix and its icon is the commander's portrait");
  ok(item.getIntelTags(null).contains(FleetCommandIntel.SECTION)&&!item.isHidden(),"the fleet item sits in the Fleet management section");
  ok(item.getMapLocation(null)==null,"no map marker is offered while the fleet has no entity");
  H marked=live.get(f.id);marked.token=proxy(com.fs.starfarer.api.campaign.SectorEntityToken.class,(n,t,x)->null);ok(item.getMapLocation(null)==marked.token,"the map marker is the fleet's own entity");
  marked.alive=false;ok(item.getMapLocation(null)==null,"a fleet that cannot be found has no marker");marked.alive=true;hidden.add(f.id);ok(item.getMapLocation(null)==null,"nor one that is not found at all");hidden.clear();
  FleetCommand.createAutonomous("Two",list(a2),a2.api,baseList.get(0));ok(count(FleetIntel.class)==2,"each active fleet has exactly one item");
  FleetCommand.advance(1);FleetCommand.advance(1);ok(count(FleetIntel.class)==2,"ticking does not add duplicates");
  intelItems.add(new FleetIntel(f.id));FleetCommandIntel.sync();ok(count(FleetIntel.class)==2,"a duplicate item is removed");
  H h=live.get(f.id);h.near=true;f.status=FleetCommand.HOLDING;ok(FleetCommand.rejoin(f.id)==null,"rejoin");
  ok(count(FleetIntel.class)==1,"a finished fleet's item is removed; it stays listed in the overview");
  FleetIntel gone=new FleetIntel(f.id);ok(gone.isHidden(),"an item for a finished fleet is hidden");
  enabled=false;for(Object i:intelItems)if(i instanceof FleetIntel)ok(((FleetIntel)i).isHidden(),"switched off: fleet items are hidden");enabled=true;
  // The overview is created once and refreshes Intel after a change.
  FleetCommandIntel.ensure();FleetCommandIntel.ensure();ok(count(FleetCommandIntel.class)==1,"one overview item however often it is ensured");
  final int[] rebuilt={0};com.fs.starfarer.api.ui.IntelUIAPI ui=proxy(com.fs.starfarer.api.ui.IntelUIAPI.class,(n,t,x)->{if(n.equals("recreateIntelUI"))rebuilt[0]++;return null;});
  FleetCommandIntel.refresh(ui);ok(rebuilt[0]==1,"after a change Intel is rebuilt without leaving it");
  FleetCommandIntel.refresh(null);ok(rebuilt[0]==1,"no Intel window: nothing to rebuild, no error");
  Man a4=add("D");FleetCommand.createAutonomous("Three",list(a4),a4.api,baseList.get(0));rebuilt[0]=0;
  FleetCommandIntel.refresh(ui);ok(count(FleetIntel.class)==2&&rebuilt[0]==1,"a new fleet is in the list the moment Intel is rebuilt");
  String dialog=AiVarietyTests.read("src/kete/fo/FleetCommandDialog.java"),intel=AiVarietyTests.read("src/kete/fo/FleetCommandIntel.java");
  ok(dialog.contains("FleetCommandIntel.refresh(ui);// show the change")&&dialog.contains("if(\"close\".equals(s)){FleetCommandIntel.refresh(ui);"),"the dialog refreshes Intel when a change is made and when it closes");
  ok(intel.contains("new FleetCommandDialog(FleetCommandDialog.CREATE,null,ui)")&&intel.contains("FleetCommandDialog.BASE,fleet,ui")&&intel.contains("else{refresh(ui);return false;}"),"every action that changes fleets passes Intel to refresh");
  ok(AiVarietyTests.read("src/kete/fo/FleetIntel.java").contains("return h!=null&&h.alive()?h.token():null"),"the map marker is the live fleet");
 }

 static void wiring()throws Exception{
  ok("Fleet management".equals(FleetCommandIntel.SECTION),"the section is called Fleet management");
  String board=AiVarietyTests.read("src/kete/fo/CrewBoard.java"),fci=AiVarietyTests.read("src/kete/fo/FleetCommandIntel.java");
  ok(board.contains("tags.add(FleetCommandIntel.SECTION)")&&!board.contains("tags.add(\"Fleet log\")")&&!board.contains("tags.add(\"Personal\")")&&fci.contains("tags.add(SECTION)")&&!fci.contains("Fleet log"),"Command Crew and Fleet Command both sit in the Fleet management section and no longer in Fleet log or Personal");
  String plugin=AiVarietyTests.read("src/kete/fo/Plugin.java"),world=AiVarietyTests.read("src/kete/fo/FleetCommandWorld.java"),csv=AiVarietyTests.read("data/config/LunaSettings.csv");
  ok(plugin.contains("FleetCommand.advance(elapsed)")&&plugin.contains("FleetCommandIntel.ensure()")&&plugin.contains("FleetCommand.onLoad()")&&AiVarietyTests.read("src/kete/fo/FleetCommand.java").contains("FleetCommandIntel.ensure()"),"the tick, Intel page and load hook are wired in");
  ok(csv.contains("kete_fc_enabled,Fleet Command,Boolean,true")&&!csv.contains("kete_fc_minBudget"),"the module toggle is on by default and the old budget setting is gone");
  ok(world.contains("move(player,fleet,ships)")&&world.contains("move(fleet,player,ships)")&&world.contains("removeFleetMember")&&world.contains("addOfficer"),"ships and officers are moved between fleets, not copied");
  ok(world.contains("setNoAutoDespawn(true)")&&world.contains("ID_KEY"),"the campaign fleet is tagged with its id and kept from auto-despawning");
 }


 static void commanderKept()throws Exception{
  setup();Man a1=add("A");FleetCommand.Fleet f=make(a1);H h=live.get(f.id);
  ok(h.ensured>=1&&f.commanderId.equals(h.ensuredFor)&&f.commanderShipId!=null&&f.commanderShipId.equals(h.ensuredShip),"the commander is set on the ship they were chosen on as soon as the fleet is created");
  int before=h.ensured;FleetCommand.advance(.5f);ok(h.ensured>before&&h.ensuredCaptains>=2,"and checked again every tick, so the game cannot silently replace them");
 }
 static void worldRules()throws Exception{
  // The game side: resolved once, supported targets only, nothing hidden.
  String world=AiVarietyTests.read("src/kete/fo/FleetCommandWorld.java");
  String poi=AiVarietyTests.read("src/kete/fo/PoiIntel.java");
  String rec=AiVarietyTests.read("src/kete/fo/FleetRecovery.java");
  ok(rec.contains("announce(c.fleetId,c.portrait,Text.line(\"rescued\"")&&rec.contains("announce(c.fleetId,c.portrait,Text.line(\"distress\"")&&rec.contains("announce(c.fleetId,c.portrait,Text.line(\"home\"")&&rec.contains("has joined your fleet.\");}")&&rec.contains("world().announce(f.id"),"a captain found, rescued, home or joined, and a wreck found, are announced on the campaign screen and not only logged");
  ok(poi.contains("poiIcon")&&poi.contains("beginImageWithText")&&world.contains("DerelictShipEntityPlugin)plugin")&&world.contains("ship.getVariant()")&&!world.contains("ship.variant!=null")&&world.contains("getCustomEntitySpec().getSpriteName()"),"the points-of-interest report shows each object with its campaign-view sprite (a derelict as its hull), and still lists it without one when none is found");
  int mark=world.indexOf("m.set(DONE_KEY,true)"),add=world.indexOf("fleet.getCargo().addAll(loot)"),gen=world.indexOf("generateSalvage("),guard=world.indexOf("||!recoverable(e)){");
  ok(mark>0&&add>mark&&gen>0&&gen<mark,"the target is marked done before any reward is added, so it can never pay out twice");
  ok(world.contains("if(m.getBoolean(DONE_KEY))return new FleetCommand.Outcome(false"),"a done target is not visited again");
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
  ok(world.contains("never reveal story secrets")&&world.contains("storyPointRecovery"),"a sweep never reveals story-critical finds and leaves story-point recoveries to the player");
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
  // A hero ship whose wreck could not be placed is tried again, and the player is told once it exists.
  rsetup();wreckFails=true;a1=add("Hero");a2b=add("Other");f=make(a1,a2b);h=live.get(f.id);loseShip(a1,true,f,h);w=FleetCommand.state().wrecks.get(0);c=FleetCommand.state().captains.get(0);
  ok(FleetRecovery.LOST.equals(w.state)&&w.entityId==null,"a failed protected wreck is recorded as lost");
  int tries=w.spawnTries;FleetCommand.advance(1);ok(FleetRecovery.LOST.equals(w.state)&&w.spawnTries==tries+1&&w.entityId==null,"each day it is tried again while the game still refuses");
  wreckFails=false;FleetCommand.advance(1);
  ok(FleetRecovery.WRECK.equals(w.state)&&w.entityId!=null&&spawnedWrecks.size()==1,"once the game accepts it the wreck exists after all");
  for(int i=0;i<25;i++)FleetCommand.advance(1);
  ok(FleetRecovery.HOME.equals(c.state)&&w.knownDay>=0&&said(f,"Tracking codes for 1 unrecovered ship: Hero")&&FleetRecovery.knownWrecks().size()==1,"and the captain's return then reports it");
  rsetup();wreckFails=true;a1=add("Hero");a2b=add("Other");f=make(a1,a2b);h=live.get(f.id);loseShip(a1,true,f,h);w=FleetCommand.state().wrecks.get(0);
  for(int i=0;i<FleetRecovery.MAX_SPAWN_TRIES+4;i++)FleetCommand.advance(1);
  ok(w.spawnTries==FleetRecovery.MAX_SPAWN_TRIES&&FleetRecovery.LOST.equals(w.state)&&spawnedWrecks.isEmpty(),"the retries stop after a few tries");
  rsetup();wreckFails=true;a1=add("Plain");a2b=add("Other");f=make(a1,a2b);h=live.get(f.id);loseShip(a1,false,f,h);
  ok(FleetCommand.state().wrecks.isEmpty(),"an ordinary ship never gets a wreck, so nothing is retried");
  // Rescue: the captain tells you where the ship went down.
  rsetup();a1=add("Hero");a2b=add("Other");f=make(a1,a2b);h=live.get(f.id);loseShip(a1,true,f,h);c=FleetCommand.state().captains.get(0);w=FleetCommand.state().wrecks.get(0);c.circumstance="pod";c.hideUntil=999f;
  playerLoc="sys";playerX=10f;playerY=20f+100f;FleetCommand.advance(1);
  ok(FleetRecovery.RESCUED.equals(c.state)&&w.knownDay>=0&&FleetRecovery.knownWrecks().size()==1,"rescuing the captain makes the wreck known (it used to wait for the captain to reach home)");
  ok(said(f,"was picked up")&&said(f,"Tracking codes for 1 unrecovered ship: Hero at "),"and the rescue report carries the tracking codes");
  float told=w.knownDay;int hist=f.history.size();for(int i=0;i<30;i++)FleetCommand.advance(1);
  ok(w.knownDay==told&&f.history.size()==hist,"nothing is said twice");
  // A captain rescued before this was fixed: the wreck is revealed the next day.
  rsetup();a1=add("Hero");a2b=add("Other");f=make(a1,a2b);h=live.get(f.id);loseShip(a1,true,f,h);c=FleetCommand.state().captains.get(0);w=FleetCommand.state().wrecks.get(0);
  c.state=FleetRecovery.RESCUED;c.returnedDay=FleetCommand.state().wrecks.get(0).day+1f;c.hideUntil=999f;c.knownDay=1f;
  FleetCommand.advance(1);ok(w.knownDay>=0&&said(f,"has told you where the ship went down")&&said(f,"Tracking codes for 1"),"an earlier rescue with no marker is put right");
  // Only ships lost before the captain was back are told of.
  rsetup();a1=add("Hero");a2b=add("Other");f=make(a1,a2b);h=live.get(f.id);loseShip(a1,true,f,h);c=FleetCommand.state().captains.get(0);
  for(int i=0;i<25;i++)FleetCommand.advance(1);
  FleetCommand.Wreck later=new FleetCommand.Wreck();later.id="later";later.shipId="x";later.shipName="Later";later.fleetId=f.id;later.state=FleetRecovery.WRECK;later.entityId="entL";later.day=FleetCommand.state().wrecks.get(0).day+500f;later.locName="Elsewhere";FleetCommand.state().wrecks.add(later);wreckStates.put("entL","present");
  FleetCommand.advance(1);ok(later.knownDay<0,"a ship lost after the captain returned is not revealed by that return");
  // A fleet that vanishes whole: its remaining ships are lost with it and are not forgotten.
  rsetup();Man hA=add("Hero");Man pB=add("Plain");Man pC=add("Third");f=make(hA,pB,pC);h=live.get(f.id);protectedIds.add(hA.id);FleetCommand.advance(1);
  h.alive=false;for(int i=0;i<FleetCommand.MISSING_LIMIT+1;i++)FleetCommand.advance(1);
  ok(FleetCommand.LOST.equals(f.status)&&f.settled&&f.shipIds.isEmpty()&&f.lostShips.size()==3,"a fleet that vanishes whole has every ship recorded as lost");
  ok(FleetCommand.state().wrecks.size()==1&&FleetRecovery.WRECK.equals(FleetCommand.state().wrecks.get(0).state)&&"Hero".equals(FleetCommand.state().wrecks.get(0).shipName),"its protected ship leaves a wreck");
  ok(FleetCommand.state().captains.size()==3,"and every captained ship leaves a captain record, so nobody is unaccounted for");
  int wr=FleetCommand.state().wrecks.size(),cp=FleetCommand.state().captains.size();for(int i=0;i<5;i++)FleetCommand.advance(1);
  ok(FleetCommand.state().wrecks.size()==wr&&FleetCommand.state().captains.size()==cp,"settled once only");
  // The lost fleet's record stays on the Fleet Command page after its own entry is gone.
  rsetup();Man ra=add("Alpha"),rb=add("Beta");FleetCommand.Fleet lf=make(ra,rb);H lh=live.get(lf.id);FleetCommand.advance(1);
  lf.role=FleetCommand.PRIVATEER;lf.trips=4;lf.bounties=3;lf.earned=12345f;lf.kept=2469f;
  for(int i=0;i<10;i++)FleetCommand.note(lf,"Entry "+i);
  lh.alive=false;for(int i=0;i<FleetCommand.MISSING_LIMIT+3;i++)FleetCommand.advance(1);
  FleetCommand.pruneFleets();
  ok(FleetCommand.get(lf.id)==null,"the lost fleet's own entry is removed");
  List<FleetCommand.Fallen> fl=FleetMemorial.list();
  ok(fl.size()==1&&lf.id.equals(fl.get(0).id)&&"Test".equals(fl.get(0).name)&&fl.get(0).trips==4&&fl.get(0).bounties==3,"but its record is kept with its figures");
  ok(fl.get(0).entries.size()==FleetMemorial.KEEP_ENTRIES&&fl.get(0).entries.get(fl.get(0).entries.size()-1).text.contains("Contact lost")&&fl.get(0).lostWhen!=null,"with the last few log entries, ending with the loss");
  String rec=FleetMemorial.serviceRecord(fl.get(0));
  ok(rec.contains("4 trips")&&rec.contains("3 bounties")&&rec.contains("12345")&&rec.contains("2469")&&rec.contains("Alpha")&&rec.contains("Beta"),"and the service record in words: "+rec);
  FleetMemorial.record(lf);ok(FleetMemorial.list().size()==1,"recording twice keeps one entry");
  FleetCommand.state().fallen=null;FleetMemorial.record(lf);ok(FleetMemorial.list().size()==1,"a save with no fallen list is handled");
  for(int i=0;i<FleetMemorial.MAX_FALLEN+5;i++){FleetCommand.Fleet z=new FleetCommand.Fleet();z.id="zz"+i;z.name="Z"+i;FleetMemorial.record(z);}
  ok(FleetMemorial.list().size()==FleetMemorial.MAX_FALLEN&&FleetMemorial.list().get(0).name.equals("Z"+(FleetMemorial.MAX_FALLEN+4)),"the oldest are forgotten beyond the cap, newest listed first");
  String page=AiVarietyTests.read("src/kete/fo/FleetCommandIntel.java");
  ok(page.contains("Fallen fleets")&&page.contains("fc:fallen:")&&page.contains("FleetMemorial.list()"),"the Fleet Command page lists fallen fleets");
  rsetup();
  // Ships that are back in your own fleet are never treated as lost with it.
  rsetup();hA=add("Hero");pB=add("Plain");f=make(hA,pB);h=live.get(f.id);protectedIds.add(hA.id);FleetCommand.advance(1);
  h.members.remove(hA.api);player.add(hA.api);h.alive=false;for(int i=0;i<FleetCommand.MISSING_LIMIT+1;i++)FleetCommand.advance(1);
  ok(FleetCommand.state().wrecks.isEmpty()&&FleetCommand.state().captains.size()==1&&f.shipIds.contains(hA.id),"a ship now in your fleet is left alone when its old fleet is lost");
  // A fleet lost before this was done (not settled, recently): settled on the next day.
  rsetup();hA=add("Hero");pB=add("Plain");f=make(hA,pB);h=live.get(f.id);protectedIds.add(hA.id);FleetCommand.advance(1);
  f.status=FleetCommand.LOST;f.lostDay=FleetCommand.state().day-5f;f.settled=false;FleetCommand.advance(1);
  ok(f.settled&&FleetCommand.state().wrecks.size()==1&&FleetCommand.state().captains.size()==2,"a fleet already lost in an old save is settled on the next day");
  rsetup();hA=add("Hero");pB=add("Plain");f=make(hA,pB);h=live.get(f.id);protectedIds.add(hA.id);FleetCommand.advance(1);
  FleetCommand.state().day=300f;f.status=FleetCommand.LOST;f.lostDay=FleetCommand.state().day-200f;f.settled=false;FleetCommand.advance(1);
  ok(f.settled&&FleetCommand.state().wrecks.isEmpty()&&FleetCommand.state().captains.isEmpty(),"a fleet lost long ago is only marked, not reworked");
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
  ok(world.contains("Tags.VARIANT_ALWAYS_RECOVERABLE")&&world.contains("HeroCampaign.isHeroHull"),"protected means the engine's always-recoverable flag or a legendary hull");
  ok(world.contains("params.durationDays=Float.MAX_VALUE")&&world.contains("e.setDiscoverable(true)")&&world.contains("lh_persistent_hero_wreck")&&world.contains("e.removeTag(Tags.EXPIRES)"),"wrecks never expire, can be discovered, and legendary ones carry the existing persistence tag");
  int mark=world.indexOf("e.getMemoryWithoutUpdate().set(DONE_KEY,true);\n   member.getRepairTracker()"),addm=world.indexOf("fleet.getFleetData().addFleetMember(member);\n   legendaryhulls.HeroOwnership.mark");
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
  ok(FleetCommand.setCut(f.id,.4f)==null&&f.cut==.4f&&FleetCommand.pending(f).isEmpty(),"connected: the order is carried out at once");
  // Delayed: the order and the reply both take time, and the reply carries both times.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.link=delayed(2f);FleetCommand.advance(1);
  ok(FleetCommand.setCut(f.id,.4f)==null,"delayed: an order can be sent");
  ok(f.cut==FleetBase.DEFAULT_CUT&&FleetCommand.pending(f).size()==1,"delayed: the fleet has not heard yet");
  FleetCommand.advance(1);ok(f.cut==FleetBase.DEFAULT_CUT&&FleetCommand.pending(f).size()==1,"one day on, still in flight");
  FleetCommand.advance(1);ok(f.cut==.4f&&FleetCommand.pending(f).isEmpty(),"two days on, the fleet gets the order and acts on it");
  ok(!said(f,"New terms"),"its acknowledgement is still on the way back");
  clock=7;FleetCommand.advance(1);FleetCommand.advance(1);
  FleetCommand.Event ack=event(f,"New terms");
  ok(ack!=null&&ack.received!=null&&ack.when!=null&&!ack.when.equals(ack.received),"the acknowledgement arrives later and records both when it happened and when it was received");
  // A report made while connected is received at once and has no separate received time.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);FleetCommand.setCut(f.id,.4f);FleetCommand.advance(.0005f);
  FleetCommand.Event arrived=event(f,"New terms");ok(arrived!=null&&arrived.received==null,"in contact: reports arrive at once, with no delay recorded");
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
  setup();Man a1=add("A");FleetCommand.Fleet f=make(a1);H h=live.get(f.id);h.personality="cautious";go(f.id,places.get(1));
  h.threat=new FleetDoctrine.Threat(.8f,2);FleetCommand.advance(1);
  ok(FleetCommand.RETREATING.equals(f.status)&&h.dest==h.fallback&&!h.engage,"a cautious commander falls back from a strong enemy and stops seeking combat");
  ok(said(f,"Retreating")&&!said(f,"Survival override"),"the retreat is logged as a personal decision");
  h.threat=new FleetDoctrine.Threat(.5f,1);FleetCommand.advance(1);FleetCommand.advance(1);ok(FleetCommand.RETREATING.equals(f.status),"between the two thresholds it does not resume (hysteresis)");
  h.threat=FleetDoctrine.Threat.NONE;h.arrived=true;FleetCommand.advance(.5f);ok(FleetCommand.RETREATING.equals(f.status),"it waits a day of calm before resuming");
  FleetCommand.advance(.6f);ok((FleetCommand.TRAVELLING.equals(f.status)||FleetCommand.RECALLING.equals(f.status))&&h.dest!=null&&h.engage,"once clear it carries on");
  // Survival override.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.personality="reckless";go(f.id,places.get(1));h.threat=new FleetDoctrine.Threat(1.9f,4);FleetCommand.advance(1);
  ok(FleetCommand.RETREATING.equals(f.status)&&said(f,"Survival override"),"a hard limit overrides a reckless personality and the override is logged");
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.personality="reckless";go(f.id,places.get(1));h.threat=new FleetDoctrine.Threat(1.5f,2);FleetCommand.advance(1);
  ok(FleetCommand.TRAVELLING.equals(f.status),"the same threat does not turn a reckless commander back");
  // Being cut off never changes the decision.
  String[] seen=new String[2];
  for(int k=0;k<2;k++){
   setup();a1=add("A");f=make(a1);h=live.get(f.id);h.personality="steady";h.link=k==0?FleetComms.UP:CUT;go(f.id,places.get(1));
   if(k==1){FleetCommand.advance(1);h.link=CUT;}
   h.threat=new FleetDoctrine.Threat(1.2f,2);FleetCommand.advance(1);seen[k]=f.status+"/"+h.engage+"/"+(h.dest==h.fallback);
  }
  ok(seen[0].equals(seen[1]),"a disconnected commander decides exactly as a connected one: "+seen[0]+" vs "+seen[1]);
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.personality="steady";h.link=CUT;FleetCommand.advance(1);h.threat=new FleetDoctrine.Threat(1.0f,2);FleetCommand.advance(1);
  ok(!FleetCommand.RETREATING.equals(f.status),"being cut off does not make a steady commander retreat from a threat it would accept");
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.personality="aggressive";h.link=CUT;h.threat=new FleetDoctrine.Threat(1.5f,2);FleetCommand.advance(1);
  ok(FleetCommand.RETREATING.equals(f.status),"nor does it make an aggressive commander take a fight it would decline");
  // Resupply.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);go(f.id,places.get(1));h.cond=new FleetDoctrine.Condition(1f,1f,.05f,1f);FleetCommand.advance(1);
  ok(FleetCommand.RESUPPLYING.equals(f.status)&&h.dest==h.fallback,"short of supplies the fleet heads for a friendly market");
  float before=f.purse;h.arrived=true;h.docked=true;FleetCommand.advance(1);
  ok(h.cond==FleetDoctrine.Condition.FINE&&f.purse<before-10&&said(f,"Resupplied"),"it buys supplies at the market, paid from its own budget");
  ok(FleetCommand.TRAVELLING.equals(f.status)&&h.dest!=null&&h.dest.id.startsWith("pos:"),"and returns to its objective when restocked");
  // A stop is capped and not repeated.
  setup();a1=add("A");f=make(a1);h=live.get(f.id);f.purse=100000;h.cond=new FleetDoctrine.Condition(1f,1f,.05f,1f);h.resupplyCost=1e9f;FleetCommand.advance(1);h.arrived=true;h.docked=true;float b0=f.purse;
  h.cond=new FleetDoctrine.Condition(1f,1f,.05f,1f);FleetCommand.advance(1);
  ok(h.lastMax<=b0*FleetCommand.RESUPPLY_SHARE&&h.lastMax>=(b0-100)*FleetCommand.RESUPPLY_SHARE&&f.purse>=b0*(1-FleetCommand.RESUPPLY_SHARE)-100,"one resupply stop spends at most a quarter of the budget: asked for "+h.lastMax);
  ok(!FleetCommand.RESUPPLYING.equals(f.status),"it carries on afterwards even if it could not afford everything");
  h.cond=new FleetDoctrine.Condition(1f,1f,.05f,1f);float b1=f.purse;h.lastMax=-1;for(int i=0;i<5;i++)FleetCommand.advance(1);
  ok(h.lastMax==-1&&f.purse>b1-100,"it does not go straight back for more: there is a cooldown ("+h.lastMax+")");
  for(int i=0;i<6;i++)FleetCommand.advance(1);ok(FleetCommand.RESUPPLYING.equals(f.status)||h.lastMax>0,"after the cooldown it can resupply again");
  setup();a1=add("A");f=make(a1);h=live.get(f.id);h.cond=new FleetDoctrine.Condition(1f,1f,.05f,1f);FleetCommand.advance(1);f.purse=500;h.resupplyCost=1000;h.arrived=true;h.docked=true;
  h.cond=new FleetDoctrine.Condition(1f,1f,.05f,1f);FleetCommand.advance(1);ok(f.purse>=0,"resupply never spends more than the budget");
 }


 static void knowledge()throws Exception{
  // Saves.
  setup();Man a1=add("A");FleetCommand.Fleet f=make(a1);H h=live.get(f.id);h.link=delayed(2f);FleetCommand.advance(1);go(f.id,places.get(1));FleetCommand.advance(1);
  XStream x=new XStream(new DomDriver());x.allowTypesByWildcard(new String[]{"kete.fo.**","java.**"});
  FleetCommand.State back=(FleetCommand.State)x.fromXML(x.toXML(FleetCommand.state()));persistent.put(FleetCommand.KEY,back);FleetCommand.Fleet g=FleetCommand.get(f.id);
  ok(g.orders.size()==f.orders.size()&&g.outbox.size()==f.outbox.size()&&g.known.any==f.known.any&&back.day==FleetCommand.now()&&g.link.equals(FleetComms.DELAYED),"orders in flight, held reports and last-known state survive saving");
  FleetCommand.State old=new FleetCommand.State();old.version=1;FleetCommand.Fleet o=new FleetCommand.Fleet();o.id="fcOld";o.orders=null;o.outbox=null;o.known=null;o.standing=null;o.link=null;old.fleets.add(o);persistent.put(FleetCommand.KEY,old);
  FleetCommand.State up=FleetCommand.state();ok(up.version==3&&up.fleets.get(0).orders!=null&&up.fleets.get(0).known!=null&&"hold".equals(up.fleets.get(0).standing)&&FleetComms.CONNECTED.equals(up.fleets.get(0).link),"a phase 1 save loads with sensible defaults");
 }
 static void c0(){}
}
