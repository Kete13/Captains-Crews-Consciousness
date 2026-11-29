package kete.fo;

import java.util.*;

/** Issues #83 and #88: Privateer fleets hunt the bounties they expect to win. Run from the repository root. */
public class PrivateerFleetTests extends ExplorerFleetTests{
 static FleetBounty.Target t(String id,float reward,float ratio,float ly){return new FleetBounty.Target(id,"Target "+id,"Pirates",reward,ratio,ly);}
 static FleetCommand.Fleet privateer(Man... ms){
  ok(FleetCommand.createAutonomous("Corsairs",list(ms),ms[0].api,base,FleetCommand.PRIVATEER)==null,"privateer fleet created");
  List<FleetCommand.Fleet> all=FleetCommand.fleets();return all.get(all.size()-1);
 }
 static FleetCommand.Fleet ready(Man a1,H[] out){
  FleetCommand.Fleet f=privateer(a1);H h=live.get(f.id);h.docked=true;h.arrived=true;FleetCommand.advance(1);f.restUntil=0;out[0]=h;return f;
 }
 public static void main(String[] a)throws Exception{
  rules();systemBounties();hunt();losses();shopping();traderGrowth();aggression();safety();creationAndWiring();
  System.out.println("PASS PrivateerFleetTests ("+checks+" checks)");
 }
 static boolean queued(FleetCommand.Fleet f,String part){for(FleetCommand.Msg m:f.outbox)if(m.text!=null&&m.text.contains(part))return true;return said(f,part);}
 static void quiet(){prep();sweepList=new ArrayList<String>();}
 static void rules()throws Exception{
  ok(Math.abs(FleetBounty.limit(1f)-.75f)<1e-4f&&FleetBounty.limit(2f)>FleetBounty.limit(.6f),"the limit scales with how willing the commander is to fight");
  ok(FleetBounty.refusal(t("a",20000f,.5f,3f),.75f)==null,"a weaker, well-paid target is acceptable");
  ok(FleetBounty.refusal(t("a",20000f,.9f,3f),.75f).contains("too strong"),"a stronger target is refused, with the numbers");
  ok(FleetBounty.refusal(t("a",100f,.2f,3f),.75f).contains("minimum"),"a pittance is not worth the trip");
  List<FleetBounty.Target> ts=new ArrayList<FleetBounty.Target>(Arrays.asList(t("big",90000f,1.5f,1f),t("far",30000f,.5f,20f),t("near",20000f,.5f,2f),t("cheap",1000f,.1f,0f)));
  FleetBounty.Target pick=FleetBounty.choose(ts,.75f);
  ok(pick!=null&&"near".equals(pick.id),"it takes the best reward for the distance of those it can beat, never the one too strong: "+(pick==null?"none":pick.id));
  ok(FleetBounty.choose(ts,.1f)==null&&FleetBounty.choose(new ArrayList<FleetBounty.Target>(),1f)==null&&FleetBounty.choose(null,1f)==null,"nothing acceptable gives no choice");
  ok(FleetBounty.choose(ts,2f).id.equals("big")||FleetBounty.choose(ts,2f).id.equals("near"),"a bolder commander can take harder targets");
  String d=FleetBounty.describe(ts,.75f,pick);
  ok(d.contains("TAKEN")&&d.contains("too strong")&&d.contains("minimum")&&d.contains("better one was taken")&&d.contains("75%"),"the decision text names the limit, the chosen target and why each other was refused: "+d);
  ok(FleetBounty.describe(new ArrayList<FleetBounty.Target>(),.75f,null).contains("No bounties"),"an empty list is described plainly");
 }
 static FleetCommand.Fleet sendOut(H h,FleetCommand.Fleet f){h.bountyList=new ArrayList<FleetBounty.Target>(Arrays.asList(t("t1",20000f,.4f,2f)));FleetCommand.advance(1);return f;}
 static void systemBounties()throws Exception{
  ok(FleetBounty.systemReward(2000f,new float[]{1f,2f,3f})==12000f,"a system bounty pays the base amount times each ship's size number, as the game's own does");
  ok(FleetBounty.systemReward(2000f,null)==0f&&FleetBounty.systemReward(-5f,new float[]{1f})==0f,"no ships or a bad base pays nothing");
  ok(FleetBounty.enoughTime(15f)&&!FleetBounty.enoughTime(14f),"a system bounty needs "+(int)FleetBounty.MIN_SYSTEM_DAYS+" days left to be worth a hunt");
  List<FleetBounty.Target> ts=new ArrayList<FleetBounty.Target>();for(int i=1;i<=6;i++)ts.add(t("f"+i,i*10000f,.3f,2f));
  List<FleetBounty.Target> top=FleetBounty.topPerSystem(ts);
  ok(top.size()==FleetBounty.PER_SYSTEM&&top.get(0).id.equals("f6")&&top.get(1).id.equals("f5"),"one system bounty offers its best "+FleetBounty.PER_SYSTEM+" fleets, most rewarding first");
  ok(FleetBounty.topPerSystem(null).isEmpty(),"no fleets, no targets");
  String w=AiVarietyTests.read("src/kete/fo/FleetCommandWorld.java");
  ok(w.contains("SystemBountyIntel")&&w.contains("noBountyForDefeating")&&w.contains("FleetBounty.topPerSystem"),"system bounties are read from the game's intel, skipping factions that pay nothing, and offered as targets");
 }
 static void hunt()throws Exception{
  quiet();Man a1=add("A");H[] hs=new H[1];
  FleetCommand.Fleet f=ready(a1,hs);H h=hs[0];f.purse=10000;
  ok(FleetCommand.PRIVATEER.equals(f.role)&&f.auto()&&"rest".equals(f.phase),"a privateer works from its base like the others");
  ok("Active privateer fleet: Corsairs".equals(new FleetIntel(f.id).getName()),"Intel names it with the privateer prefix");
  ok("Privateer".equals(FleetCommand.roleName(FleetCommand.PRIVATEER)),"roleName knows the role");
  sendOut(h,f);
  ok("bounty".equals(f.objType)&&"t1".equals(f.objId)&&"t1".equals(h.chasing)&&FleetCommand.TRAVELLING.equals(f.status)&&"out".equals(f.phase),"it sets out after the bounty");
  ok(said(f,"Bounty decision")&&said(f,"TAKEN")&&said(f,"hunt Target t1"),"the decision and the departure are in the fleet log");
  ok(FleetCommand.objective(f).contains("hunt Target t1"),"the objective says what it hunts");
  h.arrived=true;FleetCommand.advance(1);
  ok("bounty".equals(f.objType)&&FleetCommand.TRAVELLING.equals(f.status),"a hunt is not 'arrived' just because the game has nothing to go to");
  h.huntState="won";float p0=f.purse,c0=credits;FleetCommand.advance(1);
  ok(Math.abs(f.purse-(p0+10000f))<1f&&Math.abs(credits-(c0+10000f))<1f,"the fleet keeps its cut of the reward and the rest comes to you");
  ok(f.bounties==1&&f.earned==20000f&&f.kept==10000f&&f.objType==null&&FleetCommand.RECALLING.equals(f.status)&&said(f,"Bounty collected"),"the win is counted and reported, and it goes home");
  h.arrived=true;FleetCommand.advance(1);
  ok("rest".equals(f.phase)&&queued(f,"1 bounty collected"),"it docks and rests, reporting its total");
  // wrecks left behind are salvaged before going home
  quiet();a1=add("A");f=ready(a1,hs);h=hs[0];sendOut(h,f);sweepList=new ArrayList<String>(Arrays.asList("wreck1"));h.huntState="won";FleetCommand.advance(1);
  ok("sweep".equals(f.objType)&&"sys".equals(f.objId)&&"out".equals(f.phase)&&f.bounties==1&&queued(f,"what the fight left"),"after a win it sweeps the system for what the battle left");
  sweepList=new ArrayList<String>();
  // a changed cut applies
  quiet();a1=add("A");f=ready(a1,hs);h=hs[0];f.purse=0;f.cut=.2f;sendOut(h,f);h.huntState="won";c0=credits;FleetCommand.advance(1);
  ok(Math.abs(f.purse-4000f)<1f&&Math.abs(credits-(c0+16000f))<1f,"the cut is the agreed one");
 }
 static void losses()throws Exception{
  quiet();Man a1=add("A");H[] hs=new H[1];
  FleetCommand.Fleet f=ready(a1,hs);H h=hs[0];f.purse=1000;sendOut(h,f);
  h.huntState="gone";float c0=credits,p0=f.purse;FleetCommand.advance(1);
  ok(f.objType==null&&FleetCommand.RECALLING.equals(f.status)&&credits==c0&&f.purse==p0&&f.bounties==0&&said(f,"is gone"),"if someone else gets the target, nothing is paid and the fleet goes home");
  // never catches it
  quiet();a1=add("A");f=ready(a1,hs);h=hs[0];sendOut(h,f);
  for(int i=0;i<(int)FleetBounty.MAX_CHASE_DAYS+2&&f.objType!=null;i++)FleetCommand.advance(1);
  ok(f.objType==null&&said(f,"Giving up the hunt"),"a target it cannot catch is given up after "+(int)FleetBounty.MAX_CHASE_DAYS+" days");
  // the game drops its orders
  quiet();a1=add("A");f=ready(a1,hs);h=hs[0];sendOut(h,f);int n=h.chases;h.idleNow=true;FleetCommand.advance(1);
  ok(h.chases>n&&"bounty".equals(f.objType),"if the game leaves it idle it takes up the chase again");
  quiet();a1=add("A");f=ready(a1,hs);h=hs[0];sendOut(h,f);h.idleNow=true;h.chaseFails=true;FleetCommand.advance(1);
  ok(f.objType==null&&said(f,"Lost track"),"if it cannot pick the chase up again it says so and goes home");
  // nothing to hunt
  quiet();a1=add("A");f=ready(a1,hs);h=hs[0];h.bountyList=new ArrayList<FleetBounty.Target>(Arrays.asList(t("big",90000f,3f,1f)));
  FleetCommand.advance(1);
  ok(f.objType==null&&f.noTargets&&h.chases==0&&said(f,"too strong")&&queued(f,"No bounty worth taking"),"a bounty it cannot beat is refused, and the log says why");
  int k=f.history.size();FleetCommand.advance(1);ok(f.history.size()==k,"and it does not repeat itself");
  // two Privateers never hunt the same named target
  quiet();a1=add("A");Man b1=add("B");f=ready(a1,hs);h=hs[0];FleetCommand.Fleet f2=ready(b1,hs);H h2=hs[0];
  h.bountyList=new ArrayList<FleetBounty.Target>(Arrays.asList(t("same",20000f,.4f,2f)));h2.bountyList=new ArrayList<FleetBounty.Target>(h.bountyList);f.restUntil=0;f2.restUntil=0;
  FleetCommand.advance(1);
  ok(("same".equals(f.objId))!=("same".equals(f2.objId)),"only one of two Privateers takes the same bounty target");
  FleetCommand.Fleet loser="same".equals(f.objId)?f2:f;ok(loser.objType==null&&loser.noTargets,"the other one waits instead of joining the same hunt");
  // chase refused by the game
  quiet();a1=add("A");f=ready(a1,hs);h=hs[0];h.chaseFails=true;h.bountyList=new ArrayList<FleetBounty.Target>(Arrays.asList(t("t1",20000f,.4f,2f)));FleetCommand.advance(1);
  ok(f.objType==null&&f.restUntil>FleetCommand.now(),"if the target cannot be chased it stays home and tries again later");
 }
 static void shopping()throws Exception{
  float limit=FleetBounty.limit(1f);
  List<FleetBounty.Target> strong=Arrays.asList(t("big",90000f,3f,1f)),far=Arrays.asList(t("far",30000f,.3f,30f)),none=Arrays.asList(t("pittance",100f,.2f,1f));
  ok(FleetBounty.shortfall(strong,limit,10f)==FleetShopping.POWER&&FleetBounty.shortfall(far,limit,10f)==FleetShopping.RANGE&&FleetBounty.shortfall(none,limit,10f)==FleetShopping.NONE&&FleetBounty.shortfall(new ArrayList<FleetBounty.Target>(),limit,10f)==FleetShopping.NONE,"it knows whether it lacks power, lacks range or just has nothing worth taking");
  ok(FleetBounty.refusal(t("far",30000f,.3f,30f),limit,10f).contains("out of reach")&&FleetBounty.choose(far,limit,10f)==null&&FleetBounty.choose(far,limit,40f)!=null,"a target beyond the range is refused with the distances, and taken once the range allows");
  // a bounty beyond its range: it buys range with its purse
  quiet();Man a1=add("A");H[] hs=new H[1];FleetCommand.Fleet f=ready(a1,hs);H h=hs[0];f.purse=400000;
  h.rangeNow=10f;h.bountyList=new ArrayList<FleetBounty.Target>(far);h.offerList=new ArrayList<FleetShopping.Candidate>(Arrays.asList(cand("tanker",500f,100f,0f,false,50000f,2000f,500f)));h.nextBought=new FleetCommand.Bought();h.nextBought.id="b1";h.nextBought.name="Long Haul";h.nextBought.hull="Tanker";
  FleetCommand.advance(1);
  ok(h.buys==1&&f.shipsBought==1&&f.noTargets&&f.objType==null&&queued(f,"beyond its range")&&queued(f,"Bought Long Haul"),"with a bounty beyond its range and money in the purse, it buys a ship for range and says so");
  // too strong: it buys power
  quiet();a1=add("A");f=ready(a1,hs);h=hs[0];f.purse=400000;h.bountyList=new ArrayList<FleetBounty.Target>(strong);h.offerList=new ArrayList<FleetShopping.Candidate>(Arrays.asList(cand("cruiser",50f,50f,500f,true,80000f,4000f,900f)));h.nextBought=new FleetCommand.Bought();h.nextBought.id="b2";h.nextBought.name="Big Stick";h.nextBought.hull="Cruiser";
  FleetCommand.advance(1);
  ok(h.buys==1&&queued(f,"too strong for it")&&queued(f,"Bought Big Stick")&&queued(f,"military power"),"with bounties too strong for it, it buys military power");
  // nothing worth having: it does not spend
  quiet();a1=add("A");f=ready(a1,hs);h=hs[0];f.purse=400000;h.bountyList=new ArrayList<FleetBounty.Target>(none);
  FleetCommand.advance(1);
  ok(h.buys==0&&f.noTargets,"with nothing worth taking on offer and nothing for sale it just waits and keeps its money");
  // a small fleet grows without any shortage, in the role's priority order (a privateer: power, then range, then cargo)
  quiet();a1=add("A");f=ready(a1,hs);h=hs[0];f.purse=400000;h.bountyList=new ArrayList<FleetBounty.Target>(none);
  h.offerList=new ArrayList<FleetShopping.Candidate>(Arrays.asList(cand("tanker",500f,100f,0f,false,50000f,2000f,500f),cand("cruiser",50f,50f,500f,true,80000f,4000f,900f),cand("hauler",50f,900f,0f,false,40000f,2000f,500f)));
  h.nextBought=new FleetCommand.Bought();h.nextBought.id="g1";h.nextBought.name="Grown";h.nextBought.hull="Cruiser";
  FleetCommand.advance(1);
  ok(h.buys==1&&"cruiser".equals(h.boughtKey)&&queued(f,"Bought Grown"),"a small fleet with nothing lacking still buys, for its first priority (power) first: "+h.boughtKey);
 }
 static void traderGrowth()throws Exception{
  quiet();Man a1=add("A");H[] hs=new H[1];
  ok(FleetCommand.createAutonomous("Haulers",list(a1),a1.api,base,FleetCommand.TRADER)==null,"trader created");
  FleetCommand.Fleet f=FleetCommand.fleets().get(FleetCommand.fleets().size()-1);H h=live.get(f.id);h.docked=true;h.arrived=true;FleetCommand.advance(1);f.restUntil=0;f.purse=400000;
  h.quoteList=new ArrayList<FleetTrade.Quote>();
  h.offerList=new ArrayList<FleetShopping.Candidate>(Arrays.asList(cand("tanker",500f,100f,0f,false,50000f,2000f,500f),cand("cruiser",50f,50f,500f,true,80000f,4000f,900f),cand("hauler",50f,900f,0f,false,40000f,2000f,500f)));
  h.nextBought=new FleetCommand.Bought();h.nextBought.id="g2";h.nextBought.name="Big Hold";h.nextBought.hull="Hauler";
  FleetCommand.advance(1);
  ok(h.buys==1&&"hauler".equals(h.boughtKey)&&f.shipsBought==1,"a trader with nothing to trade and money to spend buys for cargo first, its first priority: "+h.boughtKey);
 }
 static void aggression()throws Exception{
  // a target judged beatable (up to 75% of the retreat point) must be fought, even though the fleet only engages freely below 60%
  quiet();Man a1=add("A");H[] hs=new H[1];FleetCommand.Fleet f=ready(a1,hs);H h=hs[0];sendOut(h,f);
  h.threat=new FleetDoctrine.Threat(.7f,1);h.engage=false;FleetCommand.advance(1);
  ok(h.engage&&"bounty".equals(f.objType),"on a hunt it stays aggressive towards a target it has judged beatable");
  quiet();a1=add("A");f=ready(a1,hs);h=hs[0];f.objType="sweep";f.objId="sys";f.phase="out";f.status=FleetCommand.TRAVELLING;h.threat=new FleetDoctrine.Threat(.7f,1);h.engage=true;FleetCommand.advance(1);
  ok(!h.engage,"an explorer in the same position still holds back");
  String world=AiVarietyTests.read("src/kete/fo/FleetCommandWorld.java");
  ok(world.contains("\"approach\"")&&world.contains("CLOSE_RANGE")&&world.contains("closing in on ")&&world.contains("createToken(t.getLocation().x"),"away from the target it steers for its position, re-aimed as it moves, and only intercepts when close");
  ok(world.contains("\"travel:\"")&&world.contains("FleetAssignment.INTERCEPT")&&world.contains("MEMORY_KEY_MAKE_AGGRESSIVE")&&world.contains("getCenter()"),"the chase intercepts in the target's location, travels to the target's system from elsewhere, and is aggressive");
  ok(world.indexOf("void endHunt")>0&&world.indexOf("endHunt();fleet.clearAssignments()")>0,"other orders end the hunt state");
 }
 static void safety()throws Exception{
  quiet();Man a1=add("A");H[] hs=new H[1];
  FleetCommand.Fleet f=ready(a1,hs);H h=hs[0];f.purse=10000;sendOut(h,f);
  h.threat=new FleetDoctrine.Threat(5f,3);FleetCommand.advance(1);
  ok(FleetCommand.RETREATING.equals(f.status)&&f.objType==null&&said(f,"Abandoning the hunt"),"a hunt that turns dangerous is abandoned and the fleet falls back");
  // resupply keeps the hunt
  quiet();a1=add("A");f=ready(a1,hs);h=hs[0];f.purse=10000;sendOut(h,f);
  FleetCommand.resume(f,h,"Resupply complete.");
  ok("bounty".equals(f.objType)&&FleetCommand.TRAVELLING.equals(f.status)&&queued(f,"Back to the hunt"),"after a resupply it goes back to the hunt if the target is still there");
  h.huntState="gone";FleetCommand.resume(f,h,"Resupply complete.");
  ok(f.objType==null,"and drops it if the target is gone");
  // recall order ends the hunt
  quiet();a1=add("A");f=ready(a1,hs);h=hs[0];sendOut(h,f);
  ok(FleetCommand.recall(f.id,base)==null,"recall is accepted");
  for(int i=0;i<3;i++)FleetCommand.advance(1);
  ok(f.objType==null&&(f.standDown||FleetCommand.RECALLING.equals(f.status)||"rest".equals(f.phase)),"a recall order ends the hunt");
 }
 static void creationAndWiring()throws Exception{
  String dialog=AiVarietyTests.read("src/kete/fo/FleetCommandDialog.java"),world=AiVarietyTests.read("src/kete/fo/FleetCommandWorld.java"),intel=AiVarietyTests.read("src/kete/fo/FleetCommandIntel.java");
  ok(dialog.contains("role:privateer")&&dialog.contains("'s privateers"),"the creation dialog offers the privateer role and names the fleet for its commander");
  ok(intel.contains("PRIVATEER")&&intel.contains("Privateer fleet"),"Intel describes the role");
  ok(world.contains("PersonBountyIntel")&&world.contains("FleetAssignment.INTERCEPT")&&world.contains("BountyWatch")&&world.contains("WON_KEY"),"the game side lists person bounties, intercepts the target and watches for its kill");
  ok(FleetCommand.createAutonomous("X",new ArrayList<com.fs.starfarer.api.fleet.FleetMemberAPI>(),null,null,"pirate")!=null,"an unknown role is refused");
  // saves
  quiet();Man a1=add("A");H[] hs=new H[1];FleetCommand.Fleet f=ready(a1,hs);hs[0].bountyList=new ArrayList<FleetBounty.Target>(Arrays.asList(t("t1",20000f,.4f,2f)));FleetCommand.advance(1);
  ok("bounty".equals(f.objType),"on a hunt before the save");
  FleetCommand.State st=FleetCommand.state();FleetCommand.Fleet g=st.fleets.get(st.fleets.size()-1);
  ok("t1".equals(g.objId)&&g.bountyReward==20000f&&"Target t1".equals(g.bountyName),"the hunt is in the saved record");
 }
}
