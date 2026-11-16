package kete.fo;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.loading.*;
import java.util.*;

public class CrewAutoAssignTests extends BridgeCrewTests {
 static CrewAutoAssign.Choice c(int ship,int dept,int role,double value,double support,String id){return new CrewAutoAssign.Choice(ship,dept,role,value,support,.2,id);}
 static CrewAutoAssign.Plan solve(int[] caps,List<CrewAutoAssign.Choice>... rows){return CrewAutoAssign.solve(Arrays.asList(rows),caps,new CrewAutoAssign.Plan(rows.length,caps.length,Role.values().length));}
 static void matching(){
  CrewAutoAssign.Plan p=solve(new int[]{1,1},Arrays.asList(c(0,0,0,1,0,"a"),c(1,0,0,.9,0,"a")),Arrays.asList(c(0,0,1,1,0,"b")));
  ok(p.placements[0]==1&&p.placements[1]==0,"whole-fleet choice avoids first-fit stealing the only compatible hull");
  p=solve(new int[]{2,2},Arrays.asList(c(0,0,0,1,0,"a"),c(1,0,0,1,0,"a")),Arrays.asList(c(0,1,1,1,0,"b"),c(1,1,1,1,0,"b")));
  ok(p.placements[0]!=p.placements[1],"fairness spreads equally useful crew");
  p=solve(new int[]{2,2},Arrays.asList(c(0,0,0,3,0,"a"),c(1,0,0,.5,0,"a")),Arrays.asList(c(0,1,1,3,0,"b"),c(1,1,1,.5,0,"b")));
  ok(p.placements[0]==0&&p.placements[1]==0,"large useful bonus wins over even coverage");
  p=solve(new int[]{6},Arrays.asList(c(0,0,0,1,0,"a")),Arrays.asList(c(0,0,1,2,0,"b")));
  ok(p.placed==1&&p.placements[1]==0,"department collision chooses stronger match");
  p=solve(new int[]{0},Arrays.asList(c(0,0,0,1,0,"a")));ok(p.placed==0,"full ships rejected");
  p=solve(new int[]{2},Arrays.asList(c(0,0,0,0,0,"a")));ok(p.placed==0,"no-effect placement gets no coverage reward");
  CrewAutoAssign.Plan initial=new CrewAutoAssign.Plan(1,1,Role.values().length);initial.counts[0]=1;initial.masks[0]=1;
  p=CrewAutoAssign.solve(Arrays.asList(Arrays.asList(c(0,0,1,2,0,"a"))),new int[]{2},initial);ok(p.placed==0,"existing department locks preserved");
  for(int i=0;i<20;i++){p=solve(new int[]{1,1},Arrays.asList(c(0,0,0,1,0,"a"),c(1,0,0,1,0,"a")),Arrays.asList(c(0,0,0,1,0,"b"),c(1,0,0,1,0,"b")));ok(p.placements[0]==0&&p.placements[1]==1,"deterministic tie");}
 }
 static void support(){
  CrewAutoAssign.Plan p=solve(new int[]{2},Arrays.asList(c(0,0,0,1,1,"a")),Arrays.asList(c(0,1,0,1,1,"b")));
  close((float)p.score,2+.15f+.075f+.2f,"same-role fleet support counted once");
  CrewAutoAssign.Plan initial=new CrewAutoAssign.Plan(1,1,Role.values().length);CrewAutoAssign.provider(initial,c(0,0,0,0,2,"old"));
  p=CrewAutoAssign.solve(Arrays.asList(Arrays.asList(c(0,0,0,1,1,"new"))),new int[]{2},initial);
  close((float)p.leaders[0],2,"weaker officer cannot replace existing fleet provider");
  initial=new CrewAutoAssign.Plan(1,1,Role.values().length);CrewAutoAssign.provider(initial,c(0,0,0,0,1,"old"));
  p=CrewAutoAssign.solve(Arrays.asList(Arrays.asList(c(0,0,0,1,2,"new"))),new int[]{2},initial);close((float)p.leaderValue[0],.4f,"stronger provider replaces rather than stacks");
 }
 static void fitting(){
  reset();Ship a=new Ship("a",HullSize.DESTROYER),b=new Ship("b",HullSize.CAPITAL_SHIP);Plugin.Officer o=officer(Role.HELM);o.affinity="escort";
  String summary=CrewAutoAssign.assignIdle();ok(a.id.equals(o.ship),"actual hull-size affinity chooses destroyer");ok(summary.contains("1 affinity match"),"summary reports affinity");String captain=o.crewCaptain;
  ok(CrewAutoAssign.assignIdle().startsWith("0 officer"),"repeat action is stable");ok(a.id.equals(o.ship)&&captain.equals(o.crewCaptain),"existing placement and captain binding preserved");
  reset();a=new Ship("a",HullSize.CRUISER);b=new Ship("b",HullSize.CRUISER);o=officer(Role.HELM);Familiarity.history(o).put(a.captain.getId(),0f);Familiarity.history(o).put(b.captain.getId(),250f);
  CrewAutoAssign.assignIdle();ok(b.id.equals(o.ship),"candidate captain familiarity evaluated before assignment");close(Familiarity.days(o,b.api),250,"service history retained");
  reset();a=new Ship("a",HullSize.CRUISER);b=new Ship("b",HullSize.CRUISER);o=officer(Role.HELM);o.crewCaptain="absent";o.crewAssociationKnown=true;o.crewPlacement=null;
  summary=CrewAutoAssign.assignIdle();ok(o.ship==null&&"absent".equals(o.crewCaptain),"linked reserve pairing never silently broken");ok(summary.contains("1 captain-linked"),"linked reserve summary");
  reset();a=new Ship("a",HullSize.CRUISER);b=new Ship("b",HullSize.CRUISER);a.captain=person(true);b.mothballed=true;o=officer(Role.HELM);CrewAutoAssign.assignIdle();ok(o.ship==null,"captainless and mothballed ships excluded");
  reset();a=new Ship("a",HullSize.CRUISER);o=officer(Role.PHASE_SYSTEMS);CrewAutoAssign.assignIdle();ok(o.ship==null,"phase validation enforced");
  reset();a=new Ship("a",HullSize.CRUISER);a.stats.api.getNumFighterBays().setBaseValue(0);o=officer(Role.FLIGHT);CrewAutoAssign.assignIdle();ok(o.ship==null,"carrier validation enforced");
  reset();a=new Ship("a",HullSize.CRUISER);o=officer(Role.MISSILE_SPECIALIST);CrewAutoAssign.assignIdle();ok(a.id.equals(o.ship),"legal zero-current-benefit specialist fills spare slot");
  CrewAutoAssign.ShipFit fit=new CrewAutoAssign.ShipFit(a.api);ok(fit.fit[Role.SHIELDS.ordinal()]==0&&fit.fit[Role.GUNNERY.ordinal()]==0,"shieldless unarmed hull has no shield or weapon utility");
 }
 static void capabilities() throws Exception {
  reset();Ship ship=new Ship("armed",HullSize.CRUISER);ship.stats.api.getAutofireAimAccuracy().setBaseValue(.99f);
  ship.hull=proxy(ShipHullSpecAPI.class,(n,t,a)->{if(n.equals("getHullSize"))return HullSize.CRUISER;if(n.equals("getShieldType"))return ShieldAPI.ShieldType.OMNI;if(n.equals("getBaseShieldFluxPerDamageAbsorbed"))return 1f;if(n.equals("getArmorRating"))return 500f;if(n.equals("getHullId")||n.equals("getBaseHullId"))return "onslaught";return null;});
  WeaponSpecAPI missile=proxy(WeaponSpecAPI.class,(n,t,a)->{if(n.equals("getType"))return WeaponAPI.WeaponType.MISSILE;if(n.equals("usesAmmo"))return true;if(n.equals("getAIHints"))return EnumSet.of(WeaponAPI.AIHints.PD);return null;});
  ship.variant=proxy(ShipVariantAPI.class,(n,t,a)->{if(n.equals("getHullSpec"))return ship.hull;if(n.equals("clone"))return ship.variant;if(n.equals("getFittedWeaponSlots"))return Arrays.asList("one");if(n.equals("getWeaponSpec"))return missile;if(n.equals("getWings"))return Arrays.asList("bomber");if(n.equals("getWing"))return proxy(FighterWingSpecAPI.class,(wn,wt,wa)->wn.equals("getRole")?WingRole.BOMBER:null);if(n.equals("getHullMods"))return new HashSet<String>();return null;});
  CrewAutoAssign.ShipFit fit=new CrewAutoAssign.ShipFit(ship.api);ok(fit.fit[Role.TACTICAL.ordinal()]>0&&fit.fit[Role.MISSILE_SPECIALIST.ordinal()]>0&&fit.fit[Role.MISSILES.ordinal()]>0,"fitted PD and finite missile magazine detected");ok(fit.fit[Role.SHIELDS.ordinal()]>0&&fit.fit[Role.STRIKE_COORDINATOR.ordinal()]>0,"shields and fitted bomber wings detected");
  Ship neutral=new Ship("a-neutral",HullSize.CRUISER);Plugin.Officer o=officer(Role.HELM);o.affinity="faction:hegemony";Affinity.configure(new org.json.JSONObject(new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("data/config/kete_senior_affinities.json")),java.nio.charset.StandardCharsets.UTF_8)));
  ok(Affinity.matches(o,ship.api),"configured faction-family affinity available to scorer");CrewAutoAssign.assignIdle();ok(ship.id.equals(o.ship),"actual faction affinity beats earlier nonmatching hull");
  reset();Ship a=new Ship("a",HullSize.CRUISER),b=new Ship("b",HullSize.CRUISER);Plugin.Officer x=officer(Role.SALVAGE),y=officer(Role.CARGO);x.ship=a.id;CaptainCrew.bind(x,a.api);y.ship=a.id;CaptainCrew.bind(y,a.api);Plugin.Officer idle=officer(Role.QUARTERMASTER);CrewAutoAssign.assignIdle();ok(b.id.equals(idle.ship),"existing department occupancy is enforced in live assignment");
  // Shared support saturates, while salvage's direct contribution has diminishing marginal utility.
  CrewAutoAssign.Plan p=solve(new int[]{2},Arrays.asList(c(0,0,Role.SALVAGE.ordinal(),1,0,"a")),Arrays.asList(c(0,1,Role.SALVAGE.ordinal(),1,0,"b")));
  close((float)p.score,(float)(2*(Math.sqrt(3)-1)+.15+.075),"salvage marginal utility diminishes");
 }
 static void standbyMalfunction(){
  reset();Ship a=new Ship("a",HullSize.CRUISER);a.stats.api.getWeaponMalfunctionChance().setBaseValue(0);a.stats.api.getEngineMalfunctionChance().setBaseValue(0);
  Plugin.Officer o=officer(Role.CHIEF_ENGINEER);Familiarity.history(o).clear();String summary=CrewAutoAssign.assignIdle();
  ok(a.id.equals(o.ship),"no-affinity unfamiliar malfunction specialist fills valid spare slot at zero risk");ok(summary.contains("1 additional officer(s) assigned to remaining compatible slots"),"standby placement reported");
  ok(CrewAutoAssign.assignIdle().startsWith("0 officer"),"standby placement stable on repeat");
  reset();a=new Ship("a",HullSize.CRUISER);a.stats.api.getWeaponMalfunctionChance().setBaseValue(0);a.stats.api.getEngineMalfunctionChance().setBaseValue(0);
  Plugin.Officer chief=officer(Role.CHIEF_ENGINEER),reactor=officer(Role.ENGINEERING);String result=CrewAutoAssign.assignIdle();
  ok(a.id.equals(reactor.ship)&&chief.ship==null,"standby never displaces productive same-department specialist");ok(result.startsWith("1 officer"),"counts exclude standby rejected by occupied department");
  reset();a=new Ship("a",HullSize.CRUISER);Ship b=new Ship("b",HullSize.CRUISER);a.stats.api.getWeaponMalfunctionChance().setBaseValue(0);a.stats.api.getEngineMalfunctionChance().setBaseValue(0);
  chief=officer(Role.CHIEF_ENGINEER);CrewAutoAssign.assignIdle();ok(b.id.equals(chief.ship),"real malfunction protection preferred over standby zero-risk hull");
  reset();a=new Ship("a",HullSize.CRUISER);a.captain=person(true);chief=officer(Role.CHIEF_ENGINEER);CrewAutoAssign.assignIdle();ok(chief.ship==null,"standby still requires eligible captain");
 }
 static void allLegalAndUnassign(){
  reset();Ship a=new Ship("a",HullSize.CRUISER);a.stats.api.getAutofireAimAccuracy().setBaseValue(1);Plugin.Officer fire=officer(Role.FIRE_CONTROL);Familiarity.history(fire).clear();
  CrewAutoAssign.assignIdle();ok(a.id.equals(fire.ship),"capped fire control still assigned without affinity or familiarity");
  Familiarity.addDays(fire,a.captain,73);String id=a.captain.getId();CrewBoard board=new CrewBoard();board.buttonPressConfirmed("unassignAll",null);
  ok(fire.ship==null&&fire.crewCaptain==null,"board Unassign all clears placement and captain association");close(Familiarity.history(fire).get(id),73,"Unassign all retains familiarity history");
  fire.crewCaptain="absent";fire.crewAssociationKnown=true;CrewAutoAssign.unassignAll();ok(fire.crewCaptain==null,"Unassign all releases captain-linked reserve too");
  CrewAutoAssign.assignIdle();ok(a.id.equals(fire.ship),"released crew can be automatically reassigned");
  List<List<CrewAutoAssign.Choice>> rows=Arrays.asList(Arrays.asList(c(0,0,0,0,0,"a"),c(1,0,0,0,0,"a")),Arrays.asList(c(0,0,0,0,0,"b")));
  CrewAutoAssign.Plan p=CrewAutoAssign.fillRemaining(rows,new int[]{1,1},new CrewAutoAssign.Plan(2,2,Role.values().length));ok(p.placed==2&&p.placements[0]==1,"remaining-slot matching reroutes flexible officer to fill scarce match");
  reset();a=new Ship("a",HullSize.CRUISER);for(Role role:Role.recruitable())officer(role);CrewAutoAssign.assignIdle();for(Plugin.Officer o:Plugin.state().roster)if(o.ship==null)for(com.fs.starfarer.api.fleet.FleetMemberAPI m:fleet)ok(Plugin.validateAssignment(o,m)!=null||o.crewCaptain!=null,"no legal free slot remains for idle unlinked crew");
 }
 static void scaleAndOrder(){
  reset();for(int i=0;i<30;i++)new Ship(String.format("ship%02d",i),HullSize.CRUISER);
  for(int i=0;i<45;i++)officer(i%3==0?Role.HELM:i%3==1?Role.STEWARD:Role.GROUND);
  long start=System.nanoTime();String summary=CrewAutoAssign.assignIdle();long elapsed=(System.nanoTime()-start)/1000000;
  Map<String,String> first=new TreeMap<String,String>();for(Plugin.Officer o:Plugin.state().roster){ok(o.ship!=null,"large fleet officer assigned");first.put(o.person.getId(),o.ship);CaptainCrew.unassign(o);}
  Collections.reverse(Plugin.state().roster);Collections.reverse(fleet);CrewAutoAssign.assignIdle();for(Plugin.Officer o:Plugin.state().roster)ok(Objects.equals(first.get(o.person.getId()),o.ship),"input ordering does not affect stable identities");
  System.out.println("30 ships / 45 officers: "+elapsed+" ms; "+summary);
 }
 static void exhaustive(){
  Random random=new Random(13);
  for(int run=0;run<100;run++){
   List<List<CrewAutoAssign.Choice>> rows=new ArrayList<List<CrewAutoAssign.Choice>>();for(int o=0;o<3;o++){List<CrewAutoAssign.Choice> row=new ArrayList<CrewAutoAssign.Choice>();for(int s=0;s<3;s++)if(random.nextBoolean())row.add(c(s,o,0,.2+random.nextDouble()*3,random.nextInt(3),"o"+o));rows.add(row);}
   CrewAutoAssign.Plan p=CrewAutoAssign.solve(rows,new int[]{1,1,1},new CrewAutoAssign.Plan(3,3,Role.values().length));
   double exact=brute(rows,0,new boolean[3],new int[3],0,0);close((float)p.score,(float)exact,"small fleet matches exhaustive optimum");
  }
 }
 static double brute(List<List<CrewAutoAssign.Choice>> rows,int i,boolean[] used,int[] counts,double direct,double support){if(i==rows.size())return direct+.2*support;double best=brute(rows,i+1,used,counts,direct,support);for(CrewAutoAssign.Choice c:rows.get(i))if(!used[c.ship]){used[c.ship]=true;best=Math.max(best,brute(rows,i+1,used,counts,direct+c.direct+.15,Math.max(support,c.support)));used[c.ship]=false;}return best;}
 public static void main(String[] args) throws Exception {init();matching();support();fitting();capabilities();exhaustive();standbyMalfunction();allLegalAndUnassign();scaleAndOrder();System.out.println("PASS: "+checks+" auto-assignment checks");}
}
