package kete.fo;
import java.util.*;
import com.fs.starfarer.api.campaign.FactionAPI;

/** Department-balance weighting of recruitment rolls. Verified against fakes only. */
public class RecruitBalanceTests extends BridgeCrewTests {
 static Role in(Department d){for(Role r:Role.recruitable())if(Department.of(r)==d)return r;return null;}
 static List<Role> crew(Map<Department,Integer> counts){List<Role> out=new ArrayList<Role>();for(Map.Entry<Department,Integer> e:counts.entrySet())for(int i=0;i<e.getValue();i++)out.add(in(e.getKey()));return out;}
 public static void main(String[] args){init();
  // Pure maths.
  ok(RecruitBalance.factor(3,5,1)==1.0,"small roster is neutral");
  ok(RecruitBalance.factor(0,12,0)==1.0,"strength 0 is off");
  ok(Math.abs(RecruitBalance.factor(2,12,1)-1.0)<1e-9,"an even share is neutral");
  ok(RecruitBalance.factor(0,12,1)==RecruitBalance.MAX_BOOST,"an empty department gets the full boost");
  ok(RecruitBalance.factor(10,12,1)<1.0&&RecruitBalance.factor(10,12,1)>=RecruitBalance.MIN_FACTOR,"a crowded department is damped within limits");
  ok(RecruitBalance.factor(0,12,.5)>1.0&&RecruitBalance.factor(0,12,.5)<RecruitBalance.MAX_BOOST,"half strength is between neutral and full");
  // Skewed roster: 10 of one department, 1 of another.
  Map<Department,Integer> skew=new EnumMap<Department,Integer>(Department.class);skew.put(Department.COMMAND,10);skew.put(Department.PERSONNEL,1);
  Map<Department,Double> m=RecruitBalance.multipliers(crew(skew),1);
  ok(m.get(Department.ENGINEERING)==RecruitBalance.MAX_BOOST,"missing department boosted");
  ok(m.get(Department.PERSONNEL)>1.0&&m.get(Department.COMMAND)<1.0,"thin boosted, crowded damped");
  ok(!RecruitBalance.neutral(m),"skewed roster is not neutral");
  Map<Department,Integer> even=new EnumMap<Department,Integer>(Department.class);for(Department d:Department.values())even.put(d,2);
  ok(RecruitBalance.neutral(RecruitBalance.multipliers(crew(even),1)),"even roster is neutral");
  ok(RecruitBalance.neutral(RecruitBalance.multipliers(new ArrayList<Role>(),1)),"empty roster is neutral");
  // Live roll against the player's roster.
  reset();Plugin.State s=Plugin.state();
  for(Role r:crew(skew)){Plugin.Officer o=officer(null);o.role=r;s.roster.add(o);}
  List<Role> eligible=Role.recruitable();
  FactionAPI faction=proxy(FactionAPI.class,(n,t,v)->n.equals("getId")?"nofaction":null);
  Random random=new Random(77);int crowded=0,thin=0,n=60000;
  for(int i=0;i<n;i++){Department d=Department.of(Affinity.chooseRole(faction,random,eligible));if(d==Department.COMMAND)crowded++;else if(d==Department.ENGINEERING)thin++;}
  // Baseline share with no skew.
  reset();random=new Random(77);int crowded0=0,thin0=0;
  for(int i=0;i<n;i++){Department d=Department.of(Affinity.chooseRole(faction,random,eligible));if(d==Department.COMMAND)crowded0++;else if(d==Department.ENGINEERING)thin0++;}
  ok(thin>thin0*1.3,"skewed roster draws the missing department more often ("+thin+" vs "+thin0+")");
  ok(crowded<crowded0*0.8,"skewed roster draws the crowded department less often ("+crowded+" vs "+crowded0+")");
  // Small roster keeps the legacy path exactly.
  Random a=new Random(5),b=new Random(5);for(int i=0;i<200;i++)ok(Affinity.chooseRole(faction,a,eligible)==Affinity.chooseLegacy(faction,b,eligible),"neutral roster matches the legacy roll");
  System.out.println("PASS: "+checks+" department balance checks");
 }
}
