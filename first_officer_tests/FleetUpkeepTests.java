package kete.fo;

import java.util.*;

/** Transferring ships to a fleet, dropping finished fleets, and clearing old routine log entries. Run from the repository root. */
public class FleetUpkeepTests extends ExplorerFleetTests{
 static FleetCommand.Fleet explorer(Man... ms){
  ok(FleetCommand.createAutonomous("Crew",list(ms),ms[0].api,base)==null,"fleet created");
  List<FleetCommand.Fleet> all=FleetCommand.fleets();return all.get(all.size()-1);
 }
 static FleetCommand.Event ev(String text,long ts){FleetCommand.Event e=new FleetCommand.Event();e.ts=ts;e.when="day "+ts;e.text=text;return e;}
 public static void main(String[] a)throws Exception{
  rules();transfer();finished();clearing();military();
  System.out.println("PASS FleetUpkeepTests ("+checks+" checks)");
 }
 static void rules(){
  ok(FleetLogRules.routine("Salvage decision for X: worth 5")&&FleetLogRules.routine("Bounty decision: a target")&&FleetLogRules.routine("Hunt for Y, day 4: the target is in Z")&&FleetLogRules.routine("Docked at Home."),"decision working, hunt progress and docking are routine");
  ok(!FleetLogRules.routine("Bought Big Stick (Cruiser) for more power")&&!FleetLogRules.routine("Bounty collected: X")&&!FleetLogRules.routine("Pickles was lost.")&&!FleetLogRules.routine("Rejoined your fleet.")&&!FleetLogRules.routine("Explorer fleet formed with 2 ships")&&!FleetLogRules.routine(null),"purchases, payouts, losses, rejoining and the founding are never routine");
  ok(FleetLogRules.expired("Salvage decision for X",61f)&&!FleetLogRules.expired("Salvage decision for X",59f)&&!FleetLogRules.expired("Bought a ship",500f),"only routine entries past 60 days expire");
 }
 static void transfer()throws Exception{
  prep();Man a1=add("A"),b1=add("B"),c1=add("C");
  FleetCommand.Fleet f=explorer(a1);H h=live.get(f.id);
  ok(FleetCommand.transfer(f.id,list(b1))!=null,"a fleet that is not beside you takes nothing");
  h.near=true;
  ok(FleetCommand.transfer(f.id,new ArrayList<com.fs.starfarer.api.fleet.FleetMemberAPI>())!=null,"nothing chosen is refused");
  ok(FleetCommand.transfer(f.id,list(a1))!=null,"a ship already in the fleet is refused");
  int before=f.shipIds.size();
  ok(FleetCommand.transfer(f.id,list(b1,c1))==null&&f.shipIds.size()==before+2&&f.shipIds.contains(b1.id)&&f.shipNames.get(c1.id).equals("C"),"ships beside you are handed over and recorded");
  ok(f.captains.containsKey(b1.id)&&f.captains.get(b1.id).equals(b1.captain.getId())&&h.ensuredCaptains>0,"their captains go with them and are kept aboard");
  ok(said(f,"Took on 2 ships from you: B, C"),"the log says what was taken");
  ok(FleetCommand.transfer(f.id,list(b1))!=null,"the same ship cannot be handed over twice");
  // a rescued captain goes back aboard their own ship
  prep();Man x=add("Lead"),orphan=add("Pickles");orphan.def=true;
  Man owner=new Man("Pickles",false);kept.put(owner.captain.getId(),owner.captain);
  f=explorer(x);h=live.get(f.id);h.near=true;
  FleetCommand.Captain rc=new FleetCommand.Captain();rc.id="cx";rc.personId=owner.captain.getId();rc.name="Cap Pickles";rc.shipName="Pickles";rc.fleetId=f.id;rc.state=FleetRecovery.RESCUED;FleetRecovery.state().captains.add(rc);
  ok(FleetCommand.transfer(f.id,list(orphan))==null&&orphan.captain==owner.captain&&f.captains.containsKey(orphan.id),"a captain rescued from this fleet is put back aboard their recovered ship when it is handed over");
  ok(said(f,"Back aboard: Cap Pickles with Pickles"),"and the log says so");
  // a ship at the limit
  prep();Man y=add("Y");f=explorer(y);h=live.get(f.id);h.near=true;
  for(int i=0;i<FleetShopping.MAX_SHIPS;i++){f.shipIds.add("pad"+i);}
  Man z=add("Z");ok(FleetCommand.transfer(f.id,list(z))!=null,"a full fleet takes no more");
  // not an automatic fleet / stood down fleets still can
  String world=AiVarietyTests.read("src/kete/fo/FleetCommandDialog.java"),w2=AiVarietyTests.read("src/kete/fo/FleetCommandWorld.java");
  ok(world.contains("\"transfer\"")&&world.contains("pickTransfer")&&w2.contains("public boolean addShips"),"the comms dialog offers the transfer and the game side moves the ships");
 }
 static void finished()throws Exception{
  prep();Man a1=add("A");FleetCommand.Fleet f=explorer(a1);String id=f.id;H h=live.get(id);h.near=true;
  ok(FleetCommand.reabsorb(id)==null,"a fleet is taken back");
  FleetCommand.advance(1);FleetCommand.advance(1);
  ok(FleetCommand.get(id)==null,"a finished fleet's record is dropped from the save");
  String intel=AiVarietyTests.read("src/kete/fo/FleetCommandIntel.java");
  ok(!intel.contains("past fleets"),"the overview no longer lists past fleets");
  prep();a1=add("A");f=explorer(a1);Man b1=add("B");FleetCommand.Fleet g=explorer(b1);
  ok(FleetCommand.get(f.id)!=null&&FleetCommand.get(g.id)!=null,"active fleets are untouched");
 }
 /** A fleet of 10 to 29 ships, lacking nothing, adds a military ship when it can pay for one. */
 static void military()throws Exception{
  for(int ships:new int[]{12,29,30}){
   prep();Man a1=add("A");FleetCommand.Fleet f=explorer(a1);H h=live.get(f.id);h.docked=true;f.purse=400000;
   for(int i=f.shipIds.size();i<ships;i++)f.shipIds.add("pad"+i);
   h.offerList=new ArrayList<FleetShopping.Candidate>(Arrays.asList(cand("cruiser",50f,50f,500f,true,80000f,4000f,900f)));
   h.nextBought=new FleetCommand.Bought();h.nextBought.id="mil"+ships;h.nextBought.name="Warship";h.nextBought.hull="Cruiser";
   f.nextShopping=0;f.nextGrow=0;f.lastFullness=0f;
   FleetCommand.shop(f,h,false);
   ok(ships<FleetShopping.MAX_SHIPS?h.buys==1&&"cruiser".equals(h.boughtKey):h.buys==0,"a fleet of "+ships+" ships with nothing lacking and money in the purse "+(ships<FleetShopping.MAX_SHIPS?"buys a military ship":"is full and buys nothing"));
  }
  prep();Man b1=add("B");FleetCommand.Fleet g=explorer(b1);H hg=live.get(g.id);hg.docked=true;g.purse=100f;
  for(int i=g.shipIds.size();i<15;i++)g.shipIds.add("pad"+i);
  hg.offerList=new ArrayList<FleetShopping.Candidate>(Arrays.asList(cand("cruiser",50f,50f,500f,true,80000f,4000f,900f)));g.nextShopping=0;g.nextGrow=0;
  FleetCommand.shop(g,hg,false);
  ok(hg.buys==0,"it does not buy a military ship it cannot afford");
 }
 static void clearing()throws Exception{
  prep();Man a1=add("A");FleetCommand.Fleet f=explorer(a1);H h=live.get(f.id);
  clock=200;f.history.clear();
  f.history.add(ev("Salvage decision for old: worth 5",100));f.history.add(ev("Hunt for Z, day 4: the target is in Q",110));f.history.add(ev("Bought Big Stick (Cruiser)",100));
  f.history.add(ev("Salvage decision for new: worth 5",190));f.history.add(ev("Bounty collected: X",100));
  FleetCommand.clearOldLog(f);
  boolean oldDecision=false,newDecision=false,bought=false,payout=false,hunt=false;
  for(FleetCommand.Event e:f.history){oldDecision|=e.text.contains("for old");newDecision|=e.text.contains("for new");bought|=e.text.startsWith("Bought");payout|=e.text.startsWith("Bounty collected");hunt|=e.text.startsWith("Hunt for");}
  ok(!oldDecision&&!hunt&&newDecision&&bought&&payout,"old routine entries go; recent ones, purchases and payouts stay");
  // at the base
  f.history.add(ev("Salvage decision for ancient: worth 1",10));
  h.docked=true;h.arrived=true;f.phase="dock";f.status=FleetCommand.HOLDING;
  FleetCommand.dockAtBase(f,h);
  boolean ancient=false;for(FleetCommand.Event e:f.history)ancient|=e.text.contains("ancient");
  ok(!ancient,"docking at the base clears them");
 }
}
