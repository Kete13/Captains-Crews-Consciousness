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
  com.fs.starfarer.api.campaign.SectorEntityToken token;boolean alive=true,arrived,near;List<FleetMemberAPI> members=new ArrayList<FleetMemberAPI>();FleetCommand.Place dest;int holds;String where="Test system";
  public boolean alive(){return alive;}public List<FleetMemberAPI> members(){return new ArrayList<FleetMemberAPI>(members);}public boolean arrived(){return arrived;}
  public void sendTo(FleetCommand.Place p){dest=p;arrived=false;}public void hold(){holds++;dest=null;}public boolean nearPlayer(){return near;}public String where(){return where;}public com.fs.starfarer.api.campaign.SectorEntityToken token(){return token;}
  public boolean returnToPlayer(){player.addAll(members);members.clear();alive=false;return true;}
 }
 static List<FleetMemberAPI> player;static FleetMemberAPI flagship;static float credits;static boolean enabled,spawnFails,spawnThrows;static long clock;
 static final Map<String,H> live=new HashMap<String,H>();static final Set<String> hidden=new HashSet<String>();static List<String> told=new ArrayList<String>();
 static List<FleetCommand.Place> places;static int spawned;
 static final FleetCommand.World fake=new FleetCommand.World(){
  public boolean enabled(){return enabled;}public long timestamp(){return clock;}public String date(){return "day "+clock;}public float days(float s){return s;}
  public float credits(){return credits;}public void charge(float c){credits-=c;}public void refund(float c){credits+=c;}
  public List<FleetMemberAPI> playerShips(){return player;}public FleetMemberAPI flagship(){return flagship;}
  public List<FleetCommand.Place> places(){return places;}public FleetCommand.Place nearestPlace(){return places.isEmpty()?null:places.get(0);}
  public FleetCommand.Handle spawn(String id,String name,List<FleetMemberAPI> ships,PersonAPI commander){
   if(spawnThrows)throw new RuntimeException("boom");if(spawnFails)return null;
   H h=new H();for(FleetMemberAPI m:ships){player.remove(m);h.members.add(m);}live.put(id,h);spawned++;return h;
  }
  public FleetCommand.Handle find(String id){return hidden.contains(id)?null:live.get(id);}
  public void tell(String text){told.add(text);}
 };
 static void setup(){
  init();persistent.remove(FleetCommand.KEY);FleetCommand.world=fake;FleetCommand.upkeep=m->300f;// 10 credits a day per ship
  player=new ArrayList<FleetMemberAPI>();flagship=null;credits=200000;enabled=true;spawnFails=spawnThrows=false;clock=1;live.clear();hidden.clear();told.clear();spawned=0;
  places=new ArrayList<FleetCommand.Place>(Arrays.asList(new FleetCommand.Place("home","Home Port"),new FleetCommand.Place("far","Far Station")));
 }
 static Man add(String name){Man m=new Man(name,false);player.add(m.api);return m;}
 static List<FleetMemberAPI> list(Man... ms){List<FleetMemberAPI> l=new ArrayList<FleetMemberAPI>();for(Man m:ms)l.add(m.api);return l;}
 static FleetCommand.Fleet make(Man... ms){
  ok(FleetCommand.create("Test",list(ms),ms[0].api,50000)==null,"fleet created");
  List<FleetCommand.Fleet> all=FleetCommand.fleets();return all.get(all.size()-1);
 }

 public static void main(String[] a)throws Exception{rules();creation();orders();ticks();rejoin();persistence();integration();intel();wiring();System.out.println("PASS: "+checks+" fleet command checks");}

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
  ok(FleetCommand.recall(f.id,far)==null&&h.dest==far,"recall can name another place");
  ok(FleetCommand.sendTo(f.id,null)!=null,"a missing destination is refused");
  ok(FleetCommand.sendTo("nope",far)!=null&&FleetCommand.recall("nope",far)!=null,"unknown fleets are refused");
  hidden.add(f.id);ok(FleetCommand.sendTo(f.id,far)!=null,"a fleet that cannot be reached takes no orders");hidden.clear();
  enabled=false;ok(FleetCommand.sendTo(f.id,far)!=null&&FleetCommand.recall(f.id,far)!=null,"orders are refused while the module is off");enabled=true;
  places.clear();int holds=h.holds;ok(FleetCommand.recall(f.id,null)==null&&FleetCommand.HOLDING.equals(f.status)&&h.holds==holds+1,"recall with nowhere to go holds position");
  float c=credits;ok(FleetCommand.fund(f.id,5000)==null&&f.budget==55000&&credits==c-5000,"funding adds to the budget and charges you");
  ok(FleetCommand.fund(f.id,0)!=null&&FleetCommand.fund(f.id,credits+1)!=null&&f.budget==55000,"bad or unaffordable funding changes nothing");
  f.status=FleetCommand.LOST;ok(FleetCommand.sendTo(f.id,far)!=null&&FleetCommand.fund(f.id,1000)!=null,"a lost fleet takes no orders or money");
 }

 static void ticks()throws Exception{
  setup();Man a1=add("A"),a2=add("B");FleetCommand.Fleet f=make(a1,a2);H h=live.get(f.id);
  ok(FleetCommand.dailyCost(list(a1,a2))==20f,"running cost: 300 a month per ship is 10 a day each");
  FleetCommand.advance(5);ok(f.budget==50000-100&&f.spent==100,"budget drops by cost x days: "+f.budget);
  FleetCommand.advance(0);FleetCommand.advance(-3);ok(f.budget==49900,"no time passing costs nothing");
  // Arrival.
  FleetCommand.sendTo(f.id,places.get(1));FleetCommand.advance(1);ok(FleetCommand.TRAVELLING.equals(f.status),"still travelling before it arrives");
  h.arrived=true;FleetCommand.advance(1);ok(FleetCommand.HOLDING.equals(f.status)&&f.destId==null&&h.holds>0,"arrival: the fleet holds position there");
  ok(f.history.get(f.history.size()-1).text.contains("Far Station"),"arrival is logged with the place");
  h.arrived=true;int calm=f.history.size();FleetCommand.advance(1);FleetCommand.advance(1);ok(f.history.size()==calm&&FleetCommand.HOLDING.equals(f.status),"a holding fleet does not announce arrival again and again");
  // Budget runs out.
  f.budget=15;h.arrived=false;FleetCommand.advance(1);
  ok(f.budget==0&&FleetCommand.RECALLING.equals(f.status)&&h.dest==places.get(0),"an empty budget recalls the fleet home");
  int n=f.history.size();FleetCommand.advance(1);ok(f.budget==0&&f.history.size()==n&&FleetCommand.RECALLING.equals(f.status),"it is recalled once, not every tick");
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
  ok(item.getName().equals("Test")&&item.getIcon().equals("graphics/portraits/Cap A.png")&&f.commanderPortrait.equals(item.getIcon()),"the item is named for the fleet and its icon is the commander's portrait");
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
  ok(intel.contains("new FleetCommandDialog(FleetCommandDialog.CREATE,null,ui)")&&intel.contains("FleetCommandDialog.SEND,fleet,ui")&&intel.contains("FleetCommandDialog.RECALL,fleet,ui")&&intel.contains("else{refresh(ui);return false;}"),"every action that changes fleets passes Intel to refresh");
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
}
