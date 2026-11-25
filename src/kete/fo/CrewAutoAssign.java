package kete.fo;

import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.loading.*;
import java.util.*;

/** On-demand, deterministic bounded fleet search. Never runs from a campaign tick. */
public final class CrewAutoAssign {
 private CrewAutoAssign(){}
 static final int BEAM_WIDTH=128;
 // Utility units: one useful standard ship-role talent = 1; fleet support uses its actual 20% scale.
 static final double COVERAGE=.15,EPS=1e-8;
 static final class Choice {
  final int ship,department,role;final double direct,support,supportFit;final String officerId;
  Choice(int ship,int department,int role,double direct,double support,double supportFit,String officerId){this.ship=ship;this.department=department;this.role=role;this.direct=direct;this.support=support;this.supportFit=supportFit;this.officerId=officerId;}
 }
 static final class Plan {
  final int[] placements,counts,masks;final double[] leaders,leaderValue,roleTotals;final String[] leaderIds;
  double score;int placed;
  Plan(int officers,int ships,int roles){placements=new int[officers];Arrays.fill(placements,-1);counts=new int[ships];masks=new int[ships];leaders=new double[roles];leaderValue=new double[roles];roleTotals=new double[roles];leaderIds=new String[roles];}
  Plan(Plan p){placements=p.placements.clone();counts=p.counts.clone();masks=p.masks.clone();leaders=p.leaders.clone();leaderValue=p.leaderValue.clone();roleTotals=p.roleTotals.clone();leaderIds=p.leaderIds.clone();score=p.score;placed=p.placed;}
 }
 static void provider(Plan p,Choice c){if(c.support<=0)return;int r=c.role;if(c.support>p.leaders[r]+EPS||(Math.abs(c.support-p.leaders[r])<=EPS&&(p.leaderIds[r]==null||c.officerId.compareTo(p.leaderIds[r])<0))){p.score-=p.leaderValue[r];p.leaders[r]=c.support;p.leaderIds[r]=c.officerId;p.leaderValue[r]=c.support*c.supportFit;p.score+=p.leaderValue[r];}}
 static final Comparator<Plan> ORDER=(a,b)->{int c=Double.compare(b.score,a.score);if(c!=0)return c;c=Integer.compare(b.placed,a.placed);if(c!=0)return c;for(int i=0;i<a.placements.length;i++){int av=a.placements[i]<0?Integer.MAX_VALUE:a.placements[i],bv=b.placements[i]<0?Integer.MAX_VALUE:b.placements[i];c=Integer.compare(av,bv);if(c!=0)return c;}return 0;};
 /** Includes reserve choices; retains competing whole-fleet plans rather than committing first-fit. */
 static Plan solve(List<List<Choice>> options,int[] capacity,Plan baseline){
  List<Plan> beam=new ArrayList<Plan>();beam.add(baseline);
  for(int i=0;i<options.size();i++){
   PriorityQueue<Plan> best=new PriorityQueue<Plan>(BEAM_WIDTH,ORDER.reversed());
   for(Plan p:beam){offer(best,p);for(Choice c:options.get(i)){if(p.counts[c.ship]>=capacity[c.ship]||(p.masks[c.ship]&(1<<c.department))!=0)continue;
     Plan q=new Plan(p);q.placements[i]=c.ship;double total=q.roleTotals[c.role];q.score+=c.role==Role.SALVAGE.ordinal()?2*(Math.sqrt(1+total+c.direct)-Math.sqrt(1+total)):c.direct;q.roleTotals[c.role]+=c.direct;provider(q,c);if(q.score<=p.score+EPS)continue;q.score+=COVERAGE/(1+p.counts[c.ship]);q.counts[c.ship]++;q.masks[c.ship]|=1<<c.department;q.placed++;offer(best,q);}}
   beam=new ArrayList<Plan>(best);Collections.sort(beam,ORDER);
  }
  return beam.get(0);
 }
 /** Exact maximum matching of remaining legal slots; zero/capped benefit is not an exclusion. */
 static Plan fillRemaining(List<List<Choice>> options,int[] capacity,Plan initial){
  int n=options.size(),ships=capacity.length,depts=Department.values().length;
  int shipStart=n+ships*depts,source=shipStart+ships,sink=source+1,size=sink+1;
  int[][] residual=new int[size][size];List<List<Integer>> edges=new ArrayList<List<Integer>>();for(int i=0;i<size;i++)edges.add(new ArrayList<Integer>());
  for(int i=0;i<n;i++)if(initial.placements[i]<0){edge(edges,residual,source,i,1);for(Choice c:options.get(i))if((initial.masks[c.ship]&(1<<c.department))==0)edge(edges,residual,i,n+c.ship*depts+c.department,1);}
  for(int j=0;j<ships;j++){for(int d=0;d<depts;d++)if((initial.masks[j]&(1<<d))==0)edge(edges,residual,n+j*depts+d,shipStart+j,1);edge(edges,residual,shipStart+j,sink,Math.max(0,capacity[j]-initial.counts[j]));}
  while(true){int[] parent=new int[size];Arrays.fill(parent,-1);parent[source]=source;ArrayDeque<Integer> queue=new ArrayDeque<Integer>();queue.add(source);
   while(!queue.isEmpty()&&parent[sink]<0){int v=queue.remove();for(int w:edges.get(v))if(parent[w]<0&&residual[v][w]>0){parent[w]=v;queue.add(w);}}
   if(parent[sink]<0)break;for(int v=sink;v!=source;v=parent[v]){residual[parent[v]][v]--;residual[v][parent[v]]++;}
  }
  Plan result=new Plan(initial);for(int i=0;i<n;i++)if(initial.placements[i]<0)for(Choice c:options.get(i)){int slot=n+c.ship*depts+c.department;if(residual[slot][i]>0){result.placements[i]=c.ship;result.counts[c.ship]++;result.masks[c.ship]|=1<<c.department;result.placed++;break;}}
  return result;
 }
 private static void edge(List<List<Integer>> edges,int[][] residual,int a,int b,int count){edges.get(a).add(b);edges.get(b).add(a);residual[a][b]=count;}
 public static String unassignAll(){
  if(!Plugin.fleetReady()||Plugin.state()==null)return "Crew assignment is unavailable.";
  int count=0;for(Plugin.Officer o:Plugin.state().roster){if(o.ship!=null||o.crewCaptain!=null)count++;CaptainCrew.unassign(o);}
  Plugin.sync(true);return count+" officer(s) unassigned. Captain associations released; familiarity history preserved.";
 }
 private static void offer(PriorityQueue<Plan> best,Plan p){if(best.size()<BEAM_WIDTH)best.add(p);else if(ORDER.compare(p,best.peek())<0){best.poll();best.add(p);}}
 static boolean idle(Plugin.Officer o){return (o.ship==null||Plugin.member(o.ship)==null)&&!Plugin.away(o);}
 static boolean available(Plugin.Officer o){return o.role!=null&&idle(o)&&o.crewCaptain==null;}
 static final class ShipFit {
  final FleetMemberAPI member;final double[] fit=new double[Role.values().length];
  ShipFit(FleetMemberAPI m){member=m;ShipHullSpecAPI h=m.getHullSpec();MutableShipStatsAPI s=m.getStats();double armed=0,pd=0,projectiles=0,missiles=0,magazines=0;
   Collection<String> slots=m.getVariant().getFittedWeaponSlots();if(slots!=null)for(String slot:slots){WeaponSpecAPI w=m.getVariant().getWeaponSpec(slot);if(w==null||w.getType()==WeaponAPI.WeaponType.DECORATIVE)continue;armed++;if(!w.isBeam())projectiles++;if(w.getType()==WeaponAPI.WeaponType.MISSILE){missiles++;if(w.usesAmmo()&&w.getAmmoPerSecond()<=0)magazines++;}if(w.getAIHints()!=null&&w.getAIHints().contains(WeaponAPI.AIHints.PD))pd++;}
   boolean shields=h.getShieldType()==ShieldAPI.ShieldType.FRONT||h.getShieldType()==ShieldAPI.ShieldType.OMNI;
   double bays=Math.max(0,s.getNumFighterBays().getModifiedValue()),bombers=0;List<String> wings=m.getVariant().getWings();if(wings!=null)for(int i=0;i<wings.size();i++){FighterWingSpecAPI w=m.getVariant().getWing(i);if(w!=null&&w.getRole()==WingRole.BOMBER)bombers++;}
   for(Role r:Role.values())fit[r.ordinal()]=1;
   put(Role.GUNNERY,armed);put(Role.TACTICAL,pd);put(Role.BALLISTICS,projectiles);put(Role.MISSILES,magazines);put(Role.MISSILE_SPECIALIST,missiles);put(Role.FIRE_CONTROL,armed*Math.max(0,1-s.getAutofireAimAccuracy().getModifiedValue()));
   put(Role.FLIGHT,bays);put(Role.FLIGHT_DECK,bays);put(Role.HANGAR,bays);put(Role.FLIGHT_SURGEON,bays);put(Role.STRIKE_COORDINATOR,bombers);
   put(Role.SHIELDS,shields?Math.max(0,h.getBaseShieldFluxPerDamageAbsorbed()):0);put(Role.SHIELD_TECHNICIAN,shields?Math.max(0,s.getShieldUpkeepMult().getModifiedValue()):0);
   put(Role.PHASE_SYSTEMS,h.isPhase()?1:0);put(Role.ENGINEERING,h.getFluxDissipation());put(Role.REACTOR_SPECIALIST,h.getFluxCapacity()+h.getFluxDissipation());put(Role.DAMAGE_CONTROL,h.getArmorRating());put(Role.DAMAGE_CONTROL_CHIEF,h.getHitpoints());
   put(Role.CHIEF_ENGINEER,Math.max(0,s.getWeaponMalfunctionChance().getModifiedValue())+Math.max(0,s.getEngineMalfunctionChance().getModifiedValue()));
   put(Role.SCIENCE,Role.hullScale(h.getHullSize()));put(Role.QUARTERMASTER,Math.max(0,s.getSuppliesPerMonth().getModifiedValue()));put(Role.JUMP,Math.max(0,s.getFuelUseMod().computeEffective(h.getFuelPerLY())));put(Role.CARGO,Math.max(0,s.getCargoMod().computeEffective(h.getCargo())));
   put(Role.SIGNALS,Math.max(0,s.getSensorProfile().getModifiedValue()));put(Role.SENSORS,Math.max(0,s.getSensorStrength().getModifiedValue()));
  }
  void put(Role r,double v){fit[r.ordinal()]=Double.isFinite(v)?Math.max(0,v):0;}
 }
 static boolean providerOnly(Role r){return r==Role.SCIENCE||r==Role.SALVAGE||r==Role.GROUND||r==Role.EW;}
 static double norm(ShipFit ship,Role role,double[] max){return max[role.ordinal()]>0?ship.fit[role.ordinal()]/max[role.ordinal()]:0;}
 static double fleetFit(Role role,List<ShipFit> ships,ShipFit provider,double[] max){if(role.shipOnly())return 0;if(providerOnly(role))return .2*norm(provider,role,max);double sum=0;for(ShipFit ship:ships){if(role==Role.HELM||role==Role.ENGINEERING||role==Role.DAMAGE_CONTROL||role==Role.TACTICAL)sum+=1;else sum+=norm(ship,role,max);}return role==Role.HELM?sum:.2*sum;}
 public static String assignIdle(){
  if(!Plugin.fleetReady()||Plugin.state()==null)return "Crew assignment is unavailable.";
  CaptainCrew.reconcile();
  List<ShipFit> recipients=new ArrayList<ShipFit>(),ships=new ArrayList<ShipFit>();for(FleetMemberAPI m:Plugin.members())if(!m.isFighterWing()&&!m.isMothballed()&&Plugin.slots(m)>0){ShipFit fit=new ShipFit(m);recipients.add(fit);if(Plugin.captain(m))ships.add(fit);}
  Collections.sort(ships,(a,b)->a.member.getId().compareTo(b.member.getId()));
  List<Plugin.Officer> officers=new ArrayList<Plugin.Officer>();int linked=0;for(Plugin.Officer o:Plugin.state().roster){if(available(o))officers.add(o);else if(idle(o)&&o.crewCaptain!=null)linked++;}
  Collections.sort(officers,(a,b)->a.person.getId().compareTo(b.person.getId()));
  double[] max=new double[Role.values().length];for(ShipFit ship:recipients)for(int r=0;r<max.length;r++)max[r]=Math.max(max[r],ship.fit[r]);
  int[] capacity=new int[ships.size()];Plan baseline=new Plan(officers.size(),ships.size(),Role.values().length);
  for(int i=0;i<ships.size();i++){FleetMemberAPI m=ships.get(i).member;capacity[i]=Plugin.slots(m);for(Plugin.Officer o:Plugin.assigned(m.getId())){baseline.counts[i]++;if(o.role!=null)baseline.masks[i]|=1<<Department.of(o.role).ordinal();if(o.role==Role.SALVAGE)baseline.roleTotals[o.role.ordinal()]+=norm(ships.get(i),o.role,max)*Affinity.factor(o,m)*Familiarity.factor(o,m);}}
  Map<Role,Plugin.Officer> existing=FleetSupport.leaders();for(Map.Entry<Role,Plugin.Officer> e:existing.entrySet())for(ShipFit ship:ships)if(ship.member.getId().equals(e.getValue().ship)){Role r=e.getKey();double strength=r==Role.HELM?1:FleetSupport.strength(e.getValue());provider(baseline,new Choice(0,0,r.ordinal(),0,strength,fleetFit(r,recipients,ship,max),e.getValue().person.getId()));}
  List<List<Choice>> options=new ArrayList<List<Choice>>();
  for(Plugin.Officer o:officers){List<Choice> row=new ArrayList<Choice>();for(int i=0;i<ships.size();i++){ShipFit ship=ships.get(i);if(Plugin.validateAssignment(o,ship.member)!=null)continue;double fit=norm(ship,o.role,max),direct=fit*Affinity.factor(o,ship.member)*Familiarity.factor(o,ship.member);if(o.role==Role.FIRE_CONTROL){double room=Math.max(0,1-ship.member.getStats().getAutofireAimAccuracy().getModifiedValue());double factor=Affinity.factor(o,ship.member)*Familiarity.factor(o,ship.member);if(factor>0)direct*=Math.min(1,room/(.05*factor));}double support=o.role.shipOnly()?0:o.role==Role.HELM?1:FleetSupport.strength(o);
    // Do not fill a slot merely for coverage when neither direct nor incremental support can help.
    if(direct<=EPS&&(support<=baseline.leaders[o.role.ordinal()]+EPS||fleetFit(o.role,recipients,ship,max)<=EPS))continue;
    row.add(new Choice(i,Department.of(o.role).ordinal(),o.role.ordinal(),direct,support,fleetFit(o.role,recipients,ship,max),o.person.getId()));}options.add(row);}
  Plan result=solve(options,capacity,baseline);
  List<List<Choice>> remaining=new ArrayList<List<Choice>>();
  for(Plugin.Officer o:officers){List<Choice> row=new ArrayList<Choice>();for(int j=0;j<ships.size();j++)if(Plugin.validateAssignment(o,ships.get(j).member)==null)
   row.add(new Choice(j,Department.of(o.role).ordinal(),o.role.ordinal(),0,0,0,o.person.getId()));remaining.add(row);}
  int productive=result.placed;result=fillRemaining(remaining,capacity,result);int standbyCount=result.placed-productive;
  Set<String> covered=new HashSet<String>();int done=0,affinity=0,familiar=0;for(int i=0;i<officers.size();i++){int j=result.placements[i];if(j<0)continue;Plugin.Officer o=officers.get(i);FleetMemberAPI m=ships.get(j).member;if(!available(o)||Plugin.validateAssignment(o,m)!=null)continue;o.ship=m.getId();CaptainCrew.bind(o,m);done++;covered.add(m.getId());if(Affinity.matches(o,m))affinity++;if(Familiarity.factor(o,m)>Familiarity.MIN)familiar++;}
  if(done>0)Plugin.sync(true);
  return done+" officer(s) assigned across "+covered.size()+" ship(s). "+affinity+" affinity match(es); "+familiar+" familiar pairing(s). "+(officers.size()-done)+" left idle."+(standbyCount>0?" "+standbyCount+" additional officer(s) assigned to remaining compatible slots.":"")+(linked>0?" "+linked+" captain-linked reserve crew preserved.":"");
 }
}
