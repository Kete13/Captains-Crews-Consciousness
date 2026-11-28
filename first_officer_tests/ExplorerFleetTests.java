package kete.fo;

import java.util.*;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.DomDriver;

/** Issues #83 and #88: base-driven autonomous Explorer fleets that keep a share of what they find. Run from the repository root. */
public class ExplorerFleetTests extends FleetCommandTests{
 static FleetCommand.Place base,base2;
 static void prep(){
  setup();base=new FleetCommand.Place("home","Home Port");base2=new FleetCommand.Place("far","Far Station");
  baseList=new ArrayList<FleetCommand.Place>(Arrays.asList(base,base2));
  exploreList=new ArrayList<FleetCommand.Place>(Arrays.asList(new FleetCommand.Place("sysA","Sys A"),new FleetCommand.Place("sysB","Sys B")));
  sweepList=new ArrayList<String>(Arrays.asList("ent1"));
 }
 static FleetCommand.Fleet explorer(Man... ms){
  ok(FleetCommand.createAutonomous("Scouts",list(ms),ms[0].api,base)==null,"explorer fleet created");
  List<FleetCommand.Fleet> all=FleetCommand.fleets();return all.get(all.size()-1);
 }
 static FleetBase.Row row(String k,float q,float u){return new FleetBase.Row(k,q,u);}
 /** Arrives at the base and docks with a haul of the given value; the cut is whatever the fake returns. */
 static void dockWith(FleetCommand.Fleet f,H h,float value,float kept){
  FleetCommand.Dock d=new FleetCommand.Dock();d.ok=true;d.value=value;d.keptCredits=kept;d.stored="3 widgets";h.nextDock=d;h.arrived=true;FleetCommand.advance(1);
 }
 public static void main(String[] a)throws Exception{
  cutMaths();creation();dockAndRest();tripLoop();tripPlanning();rangeAndShips();pointsOfInterest();swapping();salvageRules();shopping();hazards();unreachable();player();baseRules();supplies();persistenceAndWiring();
  System.out.println("PASS ExplorerFleetTests ("+checks+" checks)");
 }

 static void cutMaths(){
  List<FleetBase.Row> haul=Arrays.asList(row("a",10,100),row("b",4,10),row("c",1,5000));// worth 1000+40+5000
  float total=FleetBase.value(haul);ok(Math.abs(total-6040f)<1e-3f,"the haul's value is quantity times unit value");
  List<FleetBase.Take> t=FleetBase.cut(haul,.25f);float kept=FleetBase.credits(t);
  ok(kept<=total*.25f+1e-3f,"the cut never exceeds the agreed share");
  ok(Math.abs(kept-1040f)<1e-3f,"the cut takes every cheap unit it can and skips the one item worth more than what is left of the share");
  ok(t.size()>=1&&t.get(0).key.equals("b"),"the cheapest items are taken first");
  for(FleetBase.Take x:t)ok(x.units>=1&&x.units==(int)x.units,"only whole units are taken");
  ok(FleetBase.cut(haul,0f).isEmpty()&&FleetBase.cut(null,.25f).isEmpty()&&FleetBase.cut(new ArrayList<FleetBase.Row>(),.25f).isEmpty(),"no share, no haul, no cut");
  List<FleetBase.Take> one=FleetBase.cut(Arrays.asList(row("x",1,1000)),.25f);ok(one.isEmpty(),"one item worth more than the share is never taken: rounding favours the player");
  ok(FleetBase.cut(Arrays.asList(row("free",50,0)),.5f).isEmpty(),"items with no value are never taken");
  List<FleetBase.Take> big=FleetBase.cut(Arrays.asList(row("s",100,10)),5f);ok(FleetBase.credits(big)<=1000f,"a share above 100% is capped at the whole haul");
  ok(FleetBase.cut(Arrays.asList(row("s",100,10)),.4f).get(0).units==40&&FleetBase.cut(Arrays.asList(row("s",100,10)),.1f).get(0).units==10,"40% and 10% of a stack of 100");
  ok(FleetBase.clampCut(.25f)==.25f&&FleetBase.clampCut(.9f)==FleetBase.DEFAULT_CUT&&FleetBase.clampCut(-1f)==FleetBase.DEFAULT_CUT,"only the allowed shares are accepted");
  ok(FleetBase.nextCut(.10f)==.25f&&FleetBase.nextCut(.25f)==.40f&&FleetBase.nextCut(.40f)==.50f&&FleetBase.nextCut(.50f)==.10f&&FleetBase.DEFAULT_CUT==.50f,"the share cycles through the allowed values");
 }

 static void creation()throws Exception{
  prep();Man a1=add("A"),a2=add("B");float before=credits;
  FleetCommand.Fleet f=explorer(a1,a2);
  ok(credits==before,"an explorer fleet costs nothing to form: no prepaid budget");
  ok(f.auto()&&FleetCommand.EXPLORER.equals(f.role)&&"home".equals(f.baseId)&&"home".equals(f.homeId)&&f.budget==0&&f.cut==FleetBase.DEFAULT_CUT,"role, base, home and the default share are recorded");
  ok(!player.contains(a1.api)&&FleetCommand.holds(a1.id)&&FleetCommand.holds(a2.id),"the ships move into the fleet like any other");
  ok(FleetCommand.RECALLING.equals(f.status)&&"home".equals(f.destId),"a new explorer heads for its base first");
  ok(f.history.get(0).text.contains("Explorer fleet formed")&&f.history.get(0).text.contains("Home Port")&&f.history.get(0).text.contains("50%"),"the first history line says what it is, where it works from and its share");
  // refusals leave nothing behind
  prep();Man b1=add("X");float c0=credits;
  ok(FleetCommand.createAutonomous("n",list(b1),b1.api,new FleetCommand.Place("nowhere","Nowhere"))!=null&&FleetCommand.fleets().isEmpty()&&player.contains(b1.api)&&credits==c0,"an invalid base is refused with nothing moved or charged");
  ok(FleetCommand.createAutonomous("n",list(b1),b1.api,null)!=null,"a missing base is refused");
  spawnFails=true;ok(FleetCommand.createAutonomous("n",list(b1),b1.api,base)!=null&&FleetCommand.fleets().isEmpty()&&!FleetCommand.holds(b1.id),"a refused spawn is undone");spawnFails=false;
  Man core=new Man("Core",true);player.add(core.api);ok(FleetCommand.createAutonomous("n",list(core),core.api,base)!=null,"an AI core still cannot command");
  enabled=false;ok(FleetCommand.createAutonomous("n",list(b1),b1.api,base)!=null,"refused while the module is off");enabled=true;
  Man fl=add("Flag");flagship=fl.api;ok(FleetCommand.createAutonomous("n",list(fl),fl.api,base)!=null,"the flagship cannot be sent");flagship=null;
 }

 static void dockAndRest()throws Exception{
  prep();Man a1=add("A");FleetCommand.Fleet f=explorer(a1);H h=live.get(f.id);
  h.arrived=true;h.docked=true;h.restockText="Took 40 supplies.";
  dockWith(f,h,1000f,250f);
  ok(f.purse==125f&&f.earned==1000f&&f.kept==250f&&f.trips==1,"the haul's value, the fleet's cut and the trip are recorded (half the cut went on supplies)");
  ok(h.docks==1&&h.dockCut==FleetBase.DEFAULT_CUT&&h.restocks>=1,"docking unloads with the agreed share and restocks from the base");
  ok("rest".equals(f.phase)&&FleetCommand.HOLDING.equals(f.status)&&f.restUntil>FleetCommand.now(),"the fleet rests a day at the base");
  ok(said(f,"Unloaded a haul worth about 1000")&&said(f,"kept 250 credits")&&said(f,"Took 40 supplies"),"the report says what was unloaded, kept and taken from storage");
  ok(f.purse<250f&&h.lastMax==125f&&said(f,"from its purse"),"it buys supplies and repairs from its own purse, never more than half of it");
  ok(f.budget==0&&f.rate==0f,"no running cost is charged");
  ok(FleetCommand.fundsText(f).contains("own purse")&&FleetCommand.fundsText(f).contains("50%"),"funds are described as the purse and the share");
  // an empty haul and a base that cannot store
  prep();a1=add("A");f=explorer(a1);h=live.get(f.id);h.docked=true;FleetCommand.Dock empty=new FleetCommand.Dock();empty.ok=true;h.nextDock=empty;h.arrived=true;FleetCommand.advance(1);
  ok(f.trips==1&&f.purse==0&&said(f,"Nothing to unload"),"an empty hold is reported and costs nothing");
  prep();a1=add("A");f=explorer(a1);h=live.get(f.id);FleetCommand.Dock bad=new FleetCommand.Dock();bad.text="The base has no storage the fleet can use, so it keeps carrying the haul.";h.nextDock=bad;h.arrived=true;FleetCommand.advance(1);
  ok(f.trips==0&&f.purse==0&&said(f,"keeps carrying")&&"rest".equals(f.phase),"a base that cannot store leaves the haul aboard and says so");
 }

 static FleetCommand.Trip trip(float ly,float fuel,float sup,float fuelHave,float supHave,float cap){FleetCommand.Trip t=new FleetCommand.Trip();t.ly=ly;t.fuel=fuel;t.supplies=sup;t.fuelHave=fuelHave;t.suppliesHave=supHave;t.fuelCap=cap;return t;}
 static void tripPlanning()throws Exception{
  // enough aboard: it goes, and says what it worked out
  prep();Man a1=add("A");FleetCommand.Fleet f=explorer(a1);H h=live.get(f.id);h.docked=true;dockWith(f,h,1000f,250f);
  h.nextTrip=trip(8f,100f,60f,150f,90f,400f);FleetCommand.advance(.5f);FleetCommand.advance(1);
  ok("sweep".equals(f.objType)&&said(f,"Trip plan: 8.0 LY away; fuel needed about 100 (aboard 150), supplies about 60 (aboard 90)"),"with enough aboard it sets out and logs the trip plan with fuel, supplies and purse");
  ok(said(f,"Purse: ")&&said(f,"Base storage: storage ok"),"the dock report shows the purse and what the base's storage holds");
  // short of fuel but the base can make it up: it provisions, then goes
  prep();a1=add("A");f=explorer(a1);h=live.get(f.id);h.docked=true;dockWith(f,h,1000f,250f);
  h.nextTrip=trip(8f,100f,60f,20f,90f,400f);h.provisionFuel=90f;h.provisionSpend=40f;float purse=f.purse;FleetCommand.advance(.5f);FleetCommand.advance(1);
  ok(h.provisions>=1&&"sweep".equals(f.objType)&&said(f,"Preparing for Sys A: took fuel from storage")&&f.purse==purse-40f,"short of fuel it draws from storage and the purse first, and then sets out");
  // cannot be made up: it stays home, says why, and does not go
  prep();a1=add("A");f=explorer(a1);h=live.get(f.id);h.docked=true;dockWith(f,h,1000f,250f);
  h.nextTrip=trip(8f,100f,60f,20f,90f,400f);FleetCommand.advance(.5f);FleetCommand.advance(1);
  ok(f.objType==null&&"rest".equals(f.phase)&&said(f,"Not setting out for Sys A: it does not have enough fuel for the trip and back")&&said(f,"Base storage: storage ok"),"if it still lacks fuel it does not set out, and the log says what is missing and what the base holds");
  // too far for the tanks, ever
  prep();a1=add("A");f=explorer(a1);h=live.get(f.id);h.docked=true;dockWith(f,h,1000f,250f);
  h.nextTrip=trip(30f,500f,60f,20f,90f,400f);FleetCommand.advance(.5f);FleetCommand.advance(1);
  ok(f.objType==null&&said(f,"too far for this fleet's fuel tanks"),"a system beyond what the tanks can hold is refused with a reason");
 }
 static void rangeAndShips()throws Exception{
  // range comes from the fleet, not a fixed distance
  prep();Man a1=add("A");FleetCommand.Fleet f=explorer(a1);H h=live.get(f.id);h.docked=true;dockWith(f,h,1000f,250f);
  h.rangeNow=7.5f;FleetCommand.advance(.5f);FleetCommand.advance(1);
  ok(H.lastRange==7.5f&&"sweep".equals(f.objType),"the distance it will work from the base is what its own fuel tanks allow, passed to the search");
  // ships it recovers are put into the base's storage when it docks, and are not carried on the next trip
  Man nw=new Man("Wanderer",false);h.members.add(nw.api);
  FleetCommand.Outcome ship=new FleetCommand.Outcome(true,"Recovered Wanderer from Hulk.",null);ship.ships.add(new String[]{nw.id,"Wanderer"});h.outcome=ship;f.standing="hold";
  h.arrived=true;FleetCommand.advance(1);h.arrived=true;FleetCommand.advance(1);
  ok(f.shipIds.contains(nw.id)&&f.salvaged!=null&&f.salvaged.contains(nw.id),"a ship recovered on a sweep is carried home and noted as salvage");
  FleetCommand.ShipDrop sd=new FleetCommand.ShipDrop();sd.ids.add(nw.id);sd.names.add("Wanderer (Hulk-class)");h.nextDrop=sd;
  dockWith(f,h,500f,100f);
  ok(h.dropAsked!=null&&h.dropAsked.contains(nw.id)&&!f.shipIds.contains(nw.id)&&f.salvaged.isEmpty()&&f.shipsStored==1&&said(f,"Put 1 recovered ship into storage at the base: Wanderer (Hulk-class)"),"on docking the recovered ship goes into storage and the log says which");
  // a base that cannot take it leaves it aboard
  prep();a1=add("A");f=explorer(a1);h=live.get(f.id);h.docked=true;dockWith(f,h,1000f,250f);
  Man rv=new Man("Rover",false);h.members.add(rv.api);
  FleetCommand.Outcome s2=new FleetCommand.Outcome(true,"Recovered Rover from Hulk.",null);s2.ships.add(new String[]{rv.id,"Rover"});h.outcome=s2;f.standing="hold";
  FleetCommand.advance(.5f);FleetCommand.advance(1);h.arrived=true;FleetCommand.advance(1);h.arrived=true;FleetCommand.advance(1);
  h.nextDrop=null;dockWith(f,h,100f,10f);
  ok(f.shipIds.contains(rv.id)&&f.shipsStored==0,"if the base cannot take the ship it stays aboard rather than being lost");
 }
 static void swapping()throws Exception{
  FleetShopping.Candidate oldTank=cand("old-tank",100,50,2,false,800,0,10),oldWar=cand("old-war",60,50,30,true,1500,0,30);
  List<FleetShopping.Candidate> offers=new ArrayList<FleetShopping.Candidate>(Arrays.asList(cand("big-tank",400,50,2,false,3000,100,30),cand("slight",110,50,2,false,500,50,10),cand("hauler",90,900,1,false,2500,100,40)));
  List<FleetShopping.Candidate> owned=new ArrayList<FleetShopping.Candidate>(Arrays.asList(oldTank,oldWar));
  FleetShopping.Swap s=FleetShopping.chooseSwap(FleetShopping.RANGE,offers,owned,10000,100);
  ok(s!=null&&"big-tank".equals(s.buy.key)&&"old-tank".equals(s.sell.key),"for range it swaps its weakest tanker for the much bigger one");
  ok(FleetShopping.chooseSwap(FleetShopping.RANGE,Arrays.asList(offers.get(1)),Arrays.asList(oldTank),10000,100)==null,"a ship that is only slightly better is not worth a swap");
  ok(FleetShopping.chooseSwap(FleetShopping.RANGE,offers,owned,1500,100)==null,"it will not swap unless the difference in cost is affordable");
  ok(FleetShopping.chooseSwap(FleetShopping.CARGO,Arrays.asList(offers.get(2)),Arrays.asList(oldWar),10000,100)==null,"it will not trade a warship for a hauler and lose its strength to do it");
  ok(FleetShopping.chooseSwap(FleetShopping.NONE,offers,owned,10000,100)==null,"no shortage, no swap");
  // a fleet at the limit sells one and buys one instead of growing
  prep();exploreList.clear();Man a1=add("A");FleetCommand.Fleet f=explorer(a1);H h=live.get(f.id);h.docked=true;f.purse=6000f;
  for(int i=0;i<FleetShopping.MAX_SHIPS-1;i++){Man pad=new Man("Pad"+i,false);h.members.add(pad.api);f.shipIds.add(pad.id);}
  Man old=new Man("OldTank",false);h.members.add(old.api);f.shipIds.add(old.id);
  FleetShopping.Candidate mine=cand(old.id,100,50,2,false,800,0,10);mine.name="OldTank (Tanker-class)";h.ownedList=new ArrayList<FleetShopping.Candidate>(Arrays.asList(mine));
  h.offerList=new ArrayList<FleetShopping.Candidate>(offers);Man nb=new Man("Newcomer",false);FleetCommand.Bought b=new FleetCommand.Bought();b.id=nb.id;b.name="Newcomer";b.hull="Tanker-class";h.nextBought=b;h.members.add(nb.api);
  FleetCommand.ShipDrop sale=new FleetCommand.ShipDrop();sale.ids.add(old.id);sale.names.add("OldTank");sale.credits=800f;sale.where="Port";h.nextSale=sale;
  dockWith(f,h,0f,0f);FleetCommand.advance(1);FleetCommand.advance(1);
  ok(h.buys==1&&"big-tank".equals(h.boughtKey)&&f.swaps==1&&!f.shipIds.contains(old.id)&&f.shipIds.contains(nb.id),"at 30 ships it sold the old tanker and bought the bigger one");
  ok(f.spentOnShips==3100f&&f.shipsSold==1&&said(f,"Swapped OldTank"),"the sale pays towards the new ship and the log says so");
  // with nothing worth swapping to it says so and buys nothing
  prep();exploreList.clear();a1=add("A");f=explorer(a1);h=live.get(f.id);h.docked=true;f.purse=9000f;for(int i=0;i<FleetShopping.MAX_SHIPS;i++){Man pad=new Man("Pad"+i,false);h.members.add(pad.api);f.shipIds.add(pad.id);}
  h.ownedList=new ArrayList<FleetShopping.Candidate>(Arrays.asList(cand(f.shipIds.get(1),400,50,2,false,800,0,10)));h.offerList=new ArrayList<FleetShopping.Candidate>(offers);
  dockWith(f,h,0f,0f);FleetCommand.advance(1);FleetCommand.advance(1);
  ok(h.buys==0&&f.swaps==0&&said(f,"is at 30 ships and wants more range"),"a full fleet with nothing better on offer buys nothing and says why");
  // funding goes straight into the purse
  prep();a1=add("A");f=explorer(a1);float p0=f.purse;FleetCommandTests.credits=300000f;
  ok(FleetCommand.fundPurse(f.id,100000f)==null&&f.purse==p0+100000f&&FleetCommandTests.credits==200000f&&f.fundedByYou==100000f,"giving funds moves them from your credits to the purse at once");
  ok(FleetCommand.fundPurse(f.id,500000f)!=null&&f.purse==p0+100000f,"you cannot give more than you have");
 }
 static void pointsOfInterest(){
  prep();Man a1=add("A");FleetCommand.Fleet f=explorer(a1);FleetCommandTests.dealtWith.clear();
  FleetCommand.Outcome o=new FleetCommand.Outcome(false,"Scouted.",null);o.request="Hulk A in Alpha (needs a bigger crew)";o.requestId="e1";
  FleetCommand.notePoi(f,o);FleetCommand.notePoi(f,o);
  FleetCommand.Outcome o2=new FleetCommand.Outcome(false,"Scouted.",null);o2.request="Station B in Beta";o2.requestId="e2";FleetCommand.notePoi(f,o2);
  ok(FleetCommand.pois().size()==2,"each point of interest is listed once");
  ok(FleetCommand.pois().get(0).foundBy.equals(f.name)&&FleetCommand.pois().get(0).entityId.equals("e1"),"it records the place and the fleet that found it");
  FleetCommandTests.dealtWith.add("e1");
  ok(FleetCommand.pois().size()==1&&FleetCommand.pois().get(0).entityId.equals("e2"),"a place that has been dealt with drops off the list");
  ok(FleetCommand.pois().size()==1,"and stays off it");
  FleetCommand.notePoi(f,new FleetCommand.Outcome(true,"x",null));ok(FleetCommand.pois().size()==1,"an outcome with no place adds nothing");
  FleetCommandTests.dealtWith.clear();
 }
 static void salvageRules(){
  String l1=FleetSalvage.describe("Wolf",16000f,200000f,false,70000f,.5f,FleetSalvage.SCRAP),l2=FleetSalvage.describe("Onslaught",40000f,200000f,true,70000f,.5f,FleetSalvage.STORE),l3=FleetSalvage.describe("Medusa",80000f,1000000f,false,70000f,.5f,FleetSalvage.STORE),l4=FleetSalvage.describe("Lasher",15000f,20000f,false,70000f,.5f,FleetSalvage.STORE);
  ok(l1.contains("worth 16000")&&l1.contains("50% of your credits is 100000")&&l1.contains("recovery threshold is 70000")&&l1.contains("not worth carrying")&&l1.contains("salvaged instead"),"the log line gives the values and why a small ship is salvaged");
  ok(l2.contains("a cruiser or capital ship")&&l3.contains("worth at least the recovery threshold")&&l4.contains("worth more than 50% of your credits")&&l3.contains("base storage"),"and which rule recovered a ship");
  ok(l1.contains("Rules:")&&l1.contains("Here:"),"each decision log states the rules as well as the numbers");
  prep();Man sa=add("S");FleetCommand.Fleet sf=explorer(sa);FleetCommand.Outcome so=new FleetCommand.Outcome(true,"Recovered.",null);so.decisions.add(l1);so.decisions.add("Salvage of Hulk: taken aboard: 5 supplies.");FleetCommand.absorb(sf,so);
  ok(said(sf,"Salvage decision for Wolf")&&said(sf,"Salvage of Hulk"),"every salvage decision goes into the fleet log as its own entry");
  ok(FleetSalvage.decide(15000f,20000f,false,70000f,.5f).equals(FleetSalvage.STORE),"a ship worth more than half your credits is recovered, however small");
  ok(FleetSalvage.decide(10000f,20000f,false,70000f,.5f).equals(FleetSalvage.SCRAP),"exactly half your credits is not more than half: salvaged");
  ok(FleetSalvage.decide(30000f,200000f,true,70000f,.5f).equals(FleetSalvage.STORE),"cruisers and capitals are always recovered");
  ok(FleetSalvage.decide(70000f,1000000f,false,70000f,.5f).equals(FleetSalvage.STORE)&&FleetSalvage.decide(69999f,1000000f,false,70000f,.5f).equals(FleetSalvage.SCRAP),"the threshold is inclusive");
  ok(FleetSalvage.decide(15000f,20000f,false,70000f,0f).equals(FleetSalvage.SCRAP),"a share of 0 turns the credits rule off");
  ok(FleetSalvage.decide(1f,1000000f,false,0f,.5f).equals(FleetSalvage.STORE),"a threshold of 0 recovers everything");
  ok(FleetSalvage.decide(0f,0f,false,70000f,.5f).equals(FleetSalvage.SCRAP),"a worthless ship is not recovered just because you have no credits");
  ok(FleetSalvage.median(Arrays.asList(5f,1f,3f))==3f&&FleetSalvage.median(Arrays.asList(1f,2f,3f,10f))==2.5f&&FleetSalvage.median(new ArrayList<Float>())==0f,"median of odd, even and empty lists");
  // a ship marked to sell is carried, then sold at the dock for the fleet's cut
  prep();Man a1=add("A");FleetCommand.Fleet f=explorer(a1);H h=live.get(f.id);h.docked=true;dockWith(f,h,1000f,250f);
  Man sw=new Man("Seller",false),kp=new Man("Keeper",false);h.members.add(sw.api);h.members.add(kp.api);
  FleetCommand.Outcome o=new FleetCommand.Outcome(true,"Recovered two.",null);o.ships.add(new String[]{sw.id,"Seller",FleetSalvage.SELL});o.ships.add(new String[]{kp.id,"Keeper",FleetSalvage.STORE});o.scrapped=2;h.outcome=o;f.standing="hold";
  FleetCommand.advance(.5f);FleetCommand.advance(1);h.arrived=true;FleetCommand.advance(1);h.arrived=true;FleetCommand.advance(1);
  ok(f.forSale!=null&&f.forSale.contains(sw.id)&&!f.forSale.contains(kp.id)&&f.salvaged.contains(kp.id)&&!f.salvaged.contains(sw.id),"each recovered ship is kept in the list its disposition names");
  ok(f.shipsScrapped>=2,"scrapped ships are counted");
  FleetCommand.ShipDrop sale=new FleetCommand.ShipDrop();sale.ids.add(sw.id);sale.names.add("Seller (Hulk-class)");sale.credits=10000f;sale.where="Port Market";h.nextSale=sale;FleetCommand.ShipDrop keep=new FleetCommand.ShipDrop();keep.ids.add(kp.id);keep.names.add("Keeper (Hulk-class)");h.nextDrop=keep;
  float purse=f.purse;dockWith(f,h,500f,100f);
  ok(h.saleAsked!=null&&h.saleAsked.contains(sw.id)&&!h.saleAsked.contains(kp.id),"only the ships marked for sale are offered to the market");
  ok(!f.shipIds.contains(sw.id)&&f.forSale.isEmpty()&&f.shipsSold==1&&f.purse>purse&&said(f,"Sold 1 recovered ship at Port Market for 10000 credits"),"the sale is logged and the fleet keeps its cut in the purse");
  ok(!f.shipIds.contains(kp.id)&&f.shipsStored==1,"the ship worth keeping still goes to base storage");
  // nothing to sell to: it keeps them aboard
  prep();a1=add("A");f=explorer(a1);h=live.get(f.id);h.docked=true;dockWith(f,h,1000f,250f);sw=new Man("Seller",false);h.members.add(sw.api);
  o=new FleetCommand.Outcome(true,"Recovered one.",null);o.ships.add(new String[]{sw.id,"Seller",FleetSalvage.SELL});h.outcome=o;f.standing="hold";
  FleetCommand.advance(.5f);FleetCommand.advance(1);h.arrived=true;FleetCommand.advance(1);h.arrived=true;FleetCommand.advance(1);dockWith(f,h,500f,100f);
  ok(f.shipIds.contains(sw.id)&&f.forSale.contains(sw.id)&&said(f,"could not sell 1 recovered ship"),"with no market to sell to the ship stays aboard and the log says so");
 }
static FleetShopping.Candidate cand(String key,float fuel,float cargo,float power,boolean combat,float price,float crew,float upkeep){return new FleetShopping.Candidate(key,key,fuel,cargo,power,combat,price,crew,upkeep);}
 static void shopping()throws Exception{
  // the rules on their own
  ok(FleetShopping.need(true,.95f,5)==FleetShopping.RANGE&&FleetShopping.need(false,.95f,5)==FleetShopping.CARGO&&FleetShopping.need(false,.5f,2)==FleetShopping.POWER&&FleetShopping.need(false,.5f,1)==FleetShopping.NONE,"out of targets means range, a full hold means cargo, frequent retreats mean power, in that order");
  // each role weighs the shortages in its own order: explorer range, cargo, power; trader cargo, power, range; privateer power, range, cargo
  ok(FleetShopping.need("explorer",true,.95f,5)==FleetShopping.RANGE&&FleetShopping.need("trader",true,.95f,5)==FleetShopping.CARGO&&FleetShopping.need("privateer",true,.95f,5)==FleetShopping.POWER,"with every shortage at once each role goes for its own first priority");
  ok(FleetShopping.need("explorer",false,.95f,5)==FleetShopping.CARGO&&FleetShopping.need("trader",false,.95f,5)==FleetShopping.CARGO&&FleetShopping.need("privateer",false,.95f,5)==FleetShopping.POWER,"cargo and power together: explorer and trader take cargo, privateer power");
  ok(FleetShopping.need("explorer",true,.5f,5)==FleetShopping.RANGE&&FleetShopping.need("trader",true,.5f,5)==FleetShopping.POWER&&FleetShopping.need("privateer",true,.5f,5)==FleetShopping.POWER,"range and power together: the explorer takes range, trader and privateer power");
  ok(FleetShopping.need("explorer",true,.95f,0)==FleetShopping.RANGE&&FleetShopping.need("trader",true,.95f,0)==FleetShopping.CARGO&&FleetShopping.need("privateer",true,.95f,0)==FleetShopping.RANGE,"range and cargo together: explorer and privateer take range, trader cargo");
  ok(FleetShopping.need("trader",false,.5f,0)==FleetShopping.NONE&&FleetShopping.need("privateer",false,.5f,1)==FleetShopping.NONE&&FleetShopping.need("something else",true,0f,0)==FleetShopping.RANGE,"with no shortage nothing is bought, and an unknown role uses the explorer's order");
  List<FleetShopping.Candidate> l=new ArrayList<FleetShopping.Candidate>(Arrays.asList(cand("small",300,50,10,true,1000,50,20),cand("tanker",800,100,2,false,3000,100,40),cand("hauler",50,900,1,false,2500,100,40),cand("warship",100,100,40,true,4000,200,80)));
  ok("tanker".equals(FleetShopping.choose(FleetShopping.RANGE,l,10000,100).key),"for range it takes the most fuel capacity it can afford");
  ok("hauler".equals(FleetShopping.choose(FleetShopping.CARGO,l,10000,100).key),"for room it takes the most cargo capacity");
  ok("warship".equals(FleetShopping.choose(FleetShopping.POWER,l,10000,100).key),"for strength it takes the strongest warship");
  ok("small".equals(FleetShopping.choose(FleetShopping.RANGE,l,1500,100).key),"it takes the best it can afford, not the best there is");
  ok(FleetShopping.choose(FleetShopping.POWER,Arrays.asList(cand("t",900,0,5,false,500,10,5)),10000,0)==null,"a civilian ship does nothing for strength");
  ok(FleetShopping.choose(FleetShopping.RANGE,l,3239,100)==null||!"tanker".equals(FleetShopping.choose(FleetShopping.RANGE,l,3239,100).key),"it will not spend so much that a month's upkeep for the bigger fleet is not left");
  ok("tanker".equals(FleetShopping.choose(FleetShopping.RANGE,l,3240,100).key),"but it will when that month is covered");
  // out of targets: buys the ship that extends range, charges hull, fit and crew, and logs it
  prep();exploreList.clear();Man a1=add("A");FleetCommand.Fleet f=explorer(a1);H h=live.get(f.id);h.docked=true;f.purse=6000f;
  h.offerList=new ArrayList<FleetShopping.Candidate>(l);Man nb=new Man("Newcomer",false);FleetCommand.Bought b=new FleetCommand.Bought();b.id=nb.id;b.name="Newcomer";b.hull="Tanker-class";h.nextBought=b;h.members.add(nb.api);
  dockWith(f,h,0f,0f);FleetCommand.advance(1);FleetCommand.advance(1);
  ok(h.buys==1&&"tanker".equals(h.boughtKey)&&f.shipIds.contains(nb.id)&&f.shipsBought==1&&f.spentOnShips==3100f&&said(f,"Bought Newcomer (Tanker-class) for more range (fuel capacity)"),"out of targets it buys the tanker, pays hull, fit and crew from the purse, and says so");
  ok(f.salvaged==null||!f.salvaged.contains(nb.id),"a bought ship is not mistaken for salvage and put into storage");
  // cannot afford: nothing bought, and it says why
  prep();exploreList.clear();a1=add("A");f=explorer(a1);h=live.get(f.id);h.docked=true;f.purse=300f;h.offerList=new ArrayList<FleetShopping.Candidate>(l);
  dockWith(f,h,0f,0f);FleetCommand.advance(1);FleetCommand.advance(1);
  ok(h.buys==0&&said(f,"Would like more range (fuel capacity), but no ship for sale within reach is one it can afford"),"if nothing is affordable it buys nothing and explains");
  // a full hold buys cargo capacity; frequent retreats buy power
  prep();a1=add("A");f=explorer(a1);h=live.get(f.id);h.docked=true;f.purse=9000f;h.offerList=new ArrayList<FleetShopping.Candidate>(l);h.nextBought=b;
  FleetCommand.Dock d=new FleetCommand.Dock();d.ok=true;d.value=100;d.keptCredits=10;d.fullness=.95f;h.nextDock=d;h.arrived=true;FleetCommand.advance(1);f.purse=9000f;FleetCommand.advance(1);FleetCommand.advance(1);
  ok(h.buys==1&&"hauler".equals(h.boughtKey),"a hold that came home nearly full buys cargo capacity");
  prep();a1=add("A");f=explorer(a1);h=live.get(f.id);h.docked=true;f.purse=9000f;h.offerList=new ArrayList<FleetShopping.Candidate>(l);h.nextBought=b;f.retreatDays=new ArrayList<Float>(Arrays.asList(0f,0f));
  dockWith(f,h,100f,10f);f.purse=9000f;FleetCommand.advance(1);FleetCommand.advance(1);
  ok(h.buys==1&&"warship".equals(h.boughtKey),"two retreats in a short time buy military power");
 }
static void hazards()throws Exception{
  java.util.List<float[]> run=FleetHazard.along(0f,0f,1000f,0f);
  boolean spaced=true;for(int i=1;i<run.size();i++)if(run.get(i)[0]-run.get(i-1)[0]>FleetHazard.STEP+.01f)spaced=false;
  ok(run.size()==4&&run.get(0)[0]==0f&&run.get(run.size()-1)[0]==1000f&&spaced,"a run is tested at its start, its end and every 400 units between, so a crossing is not missed");
  ok(FleetHazard.along(5f,5f,5f,5f).size()==2,"a target at the start point is still tested");
  String csv=new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("data/config/LunaSettings.csv")),"UTF-8");
  ok(csv.contains("kete_fc_horizonMargin,Fleet keeps clear of event horizons by (units),Int,2000"),"the event horizon limit is a setting, 2000 units by default");
 }
static void unreachable()throws Exception{
  // a target the fleet keeps having to turn back from (a corona draining readiness, say) is given up, not retried until the money is gone
  prep();sweepList=new ArrayList<String>(Arrays.asList("ent1","ent2"));Man a1=add("A");FleetCommand.Fleet f=explorer(a1);H h=live.get(f.id);h.docked=true;dockWith(f,h,1000f,250f);
  FleetCommand.advance(.5f);FleetCommand.advance(1);h.arrived=true;FleetCommand.advance(1);
  ok("sweep".equals(f.objType)&&"ent1".equals(f.legId),"on its way to the first target");
  h.cond=new FleetDoctrine.Condition(1f,.1f,1f,1f);FleetCommand.advance(1);
  ok(FleetCommand.RESUPPLYING.equals(f.status)&&f.legFails!=null&&f.legFails.get("ent1")==1&&"ent1".equals(f.legId),"the first time it must resupply on the way, the attempt is counted and the target kept");
  h.cond=FleetDoctrine.Condition.FINE;h.arrived=true;h.docked=true;FleetCommand.advance(1);FleetCommand.advance(1);
  ok("ent1".equals(f.legId)&&FleetCommand.TRAVELLING.equals(f.status),"after resupplying it tries the same target again");
  f.nextResupply=0f;h.cond=new FleetDoctrine.Condition(1f,.1f,1f,1f);FleetCommand.advance(1);
  ok(f.legId==null&&FleetCommand.skipped(f,"ent1")&&said(f,"Giving up on a target it has had to turn back from 2 times"),"the second time it gives that target up and says why");
  h.cond=FleetDoctrine.Condition.FINE;h.arrived=true;h.docked=true;for(int i=0;i<4;i++){FleetCommand.advance(1);h.arrived=true;}
  ok(!"ent1".equals(f.legId)&&f.legFails.get("ent1")>=2,"it then carries on with the rest of the sweep and does not go back for it");
  ok(!FleetCommand.skipped(f,"ent2")&&FleetCommand.skipped(f,"ent1"),"only the unreachable target is left alone");
 }
 static void tripLoop()throws Exception{
  prep();Man a1=add("A");FleetCommand.Fleet f=explorer(a1);H h=live.get(f.id);h.docked=true;
  dockWith(f,h,1000f,250f);
  FleetCommand.advance(.5f);ok(f.objType==null&&"rest".equals(f.phase),"it rests before the next trip");
  FleetCommand.advance(1);
  ok("sweep".equals(f.objType)&&"sysA".equals(f.objId)&&"out".equals(f.phase)&&said(f,"Setting out from Home Port to explore Sys A"),"after resting it sets out for the nearest place with something left to explore");
  h.outcome=new FleetCommand.Outcome(true,"Salvaged Crate.","1 fuel");f.standing="hold";
  h.arrived=true;FleetCommand.advance(1);h.arrived=true;FleetCommand.advance(1);
  ok(said(f,"Sweep of Sys A complete")&&f.objType==null&&FleetCommand.RECALLING.equals(f.status)&&"home".equals(f.destId)&&"home".equals(f.phase),"when the sweep is done the fleet returns to its base, whatever the standing order says");
  dockWith(f,h,500f,100f);
  ok(f.trips==2&&f.purse>=100f-1f&&f.earned==1500f,"the second trip is unloaded and added up");
  for(int i=0;i<40;i++){h.arrived=true;FleetCommand.advance(1);}
  ok(f.active()&&f.trips>=3&&f.budget==0,"it keeps working for weeks without any budget");
  // needs-you items survive into the next trip
  prep();a1=add("A");f=explorer(a1);h=live.get(f.id);h.docked=true;dockWith(f,h,0f,0f);
  f.requests.add("Fortress (guarded)");f.requestIds.add("ent9");FleetCommand.advance(1);FleetCommand.advance(1);
  ok("sweep".equals(f.objType)&&f.requests.size()==1&&"ent9".equals(f.requestIds.get(0)),"things flagged for the player are kept when the explorer sets out again");
  // nothing left to explore
  prep();exploreList.clear();a1=add("A");f=explorer(a1);h=live.get(f.id);h.docked=true;dockWith(f,h,0f,0f);FleetCommand.advance(1);FleetCommand.advance(1);
  ok(f.objType==null&&said(f,"Nothing left to explore")&&f.noTargets,"with nothing to explore it waits at the base and says so");
  float until=f.restUntil;int said=count(f,"Nothing left to explore");FleetCommand.advance(1);ok(count(f,"Nothing left to explore")==said&&f.restUntil==until,"it does not repeat itself every day");
  exploreList.add(new FleetCommand.Place("sysC","Sys C"));for(int i=0;i<12;i++)FleetCommand.advance(1);
  ok("sweep".equals(f.objType)&&"sysC".equals(f.objId),"it looks again after a while and sets out when something turns up");
  // withdrawal: keeps away from a dangerous system
  prep();exploreList=new ArrayList<FleetCommand.Place>(Arrays.asList(new FleetCommand.Place("sysA","Sys A"),new FleetCommand.Place("sysB","Sys B")));
  a1=add("A");f=explorer(a1);h=live.get(f.id);h.docked=true;dockWith(f,h,0f,0f);FleetCommand.advance(1);FleetCommand.advance(1);
  ok("sysA".equals(f.objId),"first target");h.threat=new FleetDoctrine.Threat(5f,3);FleetCommand.advance(1);
  ok(f.avoid.containsKey("sysA")&&said(f,"keep away for 30 days")&&FleetCommand.RETREATING.equals(f.status)&&f.objType==null,"a fleet that falls back abandons the system and avoids it");
  h.threat=FleetDoctrine.Threat.NONE;for(int i=0;i<3;i++)FleetCommand.advance(1);
  ok(FleetCommand.RECALLING.equals(f.status)&&"home".equals(f.destId),"once it is safe it goes home instead of going back");
  dockWith(f,h,0f,0f);FleetCommand.advance(1);FleetCommand.advance(1);
  ok("sweep".equals(f.objType)&&"sysB".equals(f.objId),"the next trip goes somewhere else");
 }
 static int count(FleetCommand.Fleet f,String part){int n=0;for(FleetCommand.Event e:f.history)if(e.text.contains(part))n++;return n;}

 static void player()throws Exception{
  prep();Man a1=add("A");FleetCommand.Fleet f=explorer(a1);H h=live.get(f.id);h.docked=true;dockWith(f,h,1000f,250f);
  ok(FleetCommand.standDown(f.id,true)==null&&f.standDown,"stand down is an order and takes effect");
  for(int i=0;i<5;i++)FleetCommand.advance(1);ok(f.objType==null&&"rest".equals(f.phase),"a stood-down fleet stays at the base");
  ok(FleetCommand.standDown(f.id,false)==null&&!f.standDown,"resume is an order too");FleetCommand.advance(1);ok("sweep".equals(f.objType),"a resumed fleet sets out at once");
  ok(FleetCommand.recall(f.id,null)==null&&f.standDown&&FleetCommand.RECALLING.equals(f.status),"recalling an explorer sends it to its base and stands it down");
  dockWith(f,h,100f,25f);for(int i=0;i<5;i++)FleetCommand.advance(1);ok(f.objType==null&&said(f,"Standing down"),"it unloads, then waits");
  ok(FleetCommand.setCut(f.id,.4f)==null&&f.cut==.4f,"the share can be changed");FleetCommand.advance(.1f);ok(said(f,"keeps 40%"),"and the fleet confirms the new terms");
  ok(FleetCommand.setCut(f.id,.77f)==null&&f.cut==FleetBase.DEFAULT_CUT,"a share that is not on offer falls back to the default");
  FleetCommand.setCut(f.id,.1f);FleetCommand.standDown(f.id,false);int d0=h.docks;for(int i=0;i<12&&h.docks==d0;i++){h.arrived=true;FleetCommand.advance(1);}ok(h.docks>d0&&h.dockCut==.1f,"the new share is what the next unloading uses");
  // rejoin returns the purse
  prep();a1=add("A");f=explorer(a1);h=live.get(f.id);h.docked=true;dockWith(f,h,1000f,250f);float c=credits,p=f.purse;h.near=true;
  ok(FleetCommand.reabsorb(f.id)==null&&credits==c+p&&said(f,"from the fleet's purse"),"rejoining returns what is left of the purse to you");
 }

 static void baseRules()throws Exception{
  prep();Man a1=add("A");FleetCommand.Fleet f=explorer(a1);H h=live.get(f.id);h.docked=true;dockWith(f,h,0f,0f);FleetCommand.advance(1);FleetCommand.advance(1);
  ok("sweep".equals(f.objType),"out exploring");
  baseList.remove(base);FleetCommand.advance(1);
  ok(f.baseLost&&f.objType==null&&said(f,"no longer available"),"a lost base stops the fleet and says why");
  int n=f.history.size();for(int i=0;i<5;i++)FleetCommand.advance(1);ok(f.history.size()==n&&f.objType==null,"it does not keep complaining or wander off");
  ok(FleetCommand.setBase(f.id,new FleetCommand.Place("gone","Gone"))!=null,"an invalid new base is refused");
  ok(FleetCommand.setBase(f.id,base2)==null&&"far".equals(f.baseId)&&"far".equals(f.homeId)&&!f.baseLost&&FleetCommand.RECALLING.equals(f.status)&&"far".equals(f.destId),"a new base is adopted and the fleet goes there");FleetCommand.advance(.1f);ok(said(f,"New base: Far Station"),"and it says so");
  baseList.add(base);
  h.arrived=true;FleetCommand.advance(1);ok("rest".equals(f.phase)&&f.trips>=1&&said(f,"Docked at Far Station"),"it unloads at the new base");
  baseList.remove(base2);FleetCommand.advance(1);baseList.add(base2);FleetCommand.advance(1);ok(!f.baseLost&&said(f,"is available again"),"a base that comes back is noticed");
 }

 static void supplies()throws Exception{
  prep();Man a1=add("A");FleetCommand.Fleet f=explorer(a1);H h=live.get(f.id);h.docked=true;h.cond=new FleetDoctrine.Condition(1f,1f,.05f,.05f);f.nextResupply=1e9f;dockWith(f,h,0f,0f);
  for(int i=0;i<7;i++)FleetCommand.advance(1);
  ok(f.objType==null&&said(f,"Waiting at Home Port for supplies"),"a fleet short of supplies waits at the base instead of setting out");
  int n=count(f,"Waiting at");FleetCommand.advance(1);ok(count(f,"Waiting at")==n,"the reminder is not repeated daily");
  h.cond=FleetDoctrine.Condition.FINE;FleetCommand.advance(1);ok("sweep".equals(f.objType),"once stocked it sets out");
  ok(h.restocks>=2,"it asked the base's storage again before giving up");
  // while out, a fleet resupplies from its purse
  prep();a1=add("A");f=explorer(a1);h=live.get(f.id);h.docked=true;dockWith(f,h,2000f,500f);FleetCommand.advance(1);FleetCommand.advance(1);
  float purse=f.purse;h.cond=new FleetDoctrine.Condition(1f,1f,.1f,1f);h.arrived=false;FleetCommand.advance(1);
  ok(FleetCommand.RESUPPLYING.equals(f.status),"low supplies send it to resupply");h.arrived=true;FleetCommand.advance(1);
  ok(f.purse<purse&&h.lastMax==purse*FleetCommand.RESUPPLY_SHARE,"the stop is paid from the purse, within the usual limit");
  // an empty purse never blocks it; it simply buys nothing
  prep();a1=add("A");f=explorer(a1);h=live.get(f.id);h.docked=true;dockWith(f,h,0f,0f);f.purse=0;FleetCommand.advance(1);FleetCommand.advance(1);
  h.cond=new FleetDoctrine.Condition(1f,1f,.1f,1f);h.arrived=true;FleetCommand.advance(1);FleetCommand.advance(1);
  ok(f.active()&&f.purse==0&&f.budget==0,"a dry purse is never negative and never ends the fleet");
 }

 static void persistenceAndWiring()throws Exception{
  prep();Man a1=add("A");FleetCommand.Fleet f=explorer(a1);H h=live.get(f.id);h.docked=true;dockWith(f,h,1000f,250f);f.avoid.put("sysA",99f);f.requests.add("x");f.requestIds.add("e1");
  XStream x=new XStream(new DomDriver());x.allowTypesByWildcard(new String[]{"kete.fo.**","java.**"});
  String xml=x.toXML(FleetCommand.state());ok(!xml.contains("Proxy"),"saved data is ids, names and numbers");
  FleetCommand.State back=(FleetCommand.State)x.fromXML(xml);persistent.put(FleetCommand.KEY,back);FleetCommand.Fleet g=FleetCommand.get(f.id);
  ok(g.auto()&&"home".equals(g.baseId)&&g.purse==f.purse&&g.earned==1000f&&g.kept==250f&&g.trips==1&&g.cut==FleetBase.DEFAULT_CUT&&"rest".equals(g.phase)&&g.avoid.get("sysA")==99f,"an explorer loads back identical");
  // an old save has no explorer fields
  String old=xml.replaceAll("<role>[^<]*</role>","").replaceAll("<avoid>.*?</avoid>","").replaceAll("<avoid/>","");
  FleetCommand.State o=(FleetCommand.State)x.fromXML(old);persistent.put(FleetCommand.KEY,o);FleetCommand.Fleet og=FleetCommand.get(f.id);
  ok(og!=null&&!og.auto()&&og.avoid!=null,"a save without explorer data loads as a directed fleet with safe defaults");
  // source wiring of the real game side
  String world=read("src/kete/fo/FleetCommandWorld.java"),cmd=read("src/kete/fo/FleetCommand.java"),dlg=read("src/kete/fo/FleetCommandDialog.java"),intel=read("src/kete/fo/FleetCommandIntel.java");
  ok(world.contains("Misc.getStorageCargo(m)")&&world.contains("Misc.playerHasStorageAccess(m)"),"a base must be a friendly market with storage the player can use");
  ok(world.contains("FleetBase.cut(rows,cut)")&&world.contains("st.isCrewStack()||st.isMarineStack()"),"the cut is computed by the tested routine and crew are never hauled away");
  ok(world.contains("keep(st.isFuelStack()?Commodities.FUEL:st.getCommodityId(),fleet)"),"working supplies, fuel and machinery stay aboard when unloading");
  ok(world.indexOf("cargo.removeItems(st.getType(),st.getData(),qty)")<world.indexOf("store.addItems(st.getType(),st.getData(),toStore)"),"an item leaves the fleet before it is stored: never duplicated");
  ok(cmd.contains("startRecall(f,h,\"Trip complete.\")"),"an explorer always returns to base after a trip");
  ok(dlg.contains("createAutonomous")&&!dlg.contains("kind:directed")&&dlg.contains("BASE=7"),"the create dialog offers an Explorer fleet and a way to move its base");
  ok(intel.contains("fc:standdown:")&&intel.contains("fc:cut:")&&intel.contains("fc:base:"),"the fleet page has stand down, share and base controls");
  ok(!intel.contains("Send 10,000")&&!intel.contains("fc:send:")&&!intel.contains("fc:patrol:")&&!intel.contains("fc:mission:")&&!intel.contains("fc:home:"),"the directed-fleet buttons are gone");
 }
 static String read(String path)throws Exception{return new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(path)),"UTF-8");}
}
