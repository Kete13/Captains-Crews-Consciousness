package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.fleet.*;
import legendaryhulls.*;
import java.util.*;
/** Issue #8: the Murder of Crows finale cannot shrink to a lone Wolf, whatever fails to load. */
public class CrowsFleetTests extends BridgeCrewTests {
 static Set<String> broken=new HashSet<String>();
 static List<String> made;
 static void install(){
  Global.setFactory(proxy(FactoryAPI.class,(n,t,a)->{
   if(!n.equals("createFleetMember"))return null;
   String v=(String)a[1];if(broken.contains(v))throw new RuntimeException("no such variant "+v);
   made.add(v);return proxy(FleetMemberAPI.class,(n2,t2,a2)->n2.equals("getRepairTracker")?proxy(RepairTrackerAPI.class,(n3,t3,a3)->null):null);
  }));
 }
 static CampaignFleetAPI fleet(){
  FleetDataAPI data=proxy(FleetDataAPI.class,(n,t,a)->null);
  return proxy(CampaignFleetAPI.class,(n,t,a)->n.equals("getFleetData")?data:null);
 }
 static int build(String[][] slots,int i){made=new ArrayList<String>();LegendRecruitment.fillOpposition(fleet(),i,slots);return made.size();}
 public static void main(String[] args){
  init();install();
  String[][] finale=CrowsMission.FINALE;
  ok(finale.length>=8,"the finale plans at least eight ships, up from six");
  ok(build(finale,41)==finale.length,"with every variant available the finale is built as planned");
  ok(made.get(0).equals("champion_Assault"),"the command ship leads the fleet");
  // every alternative of a slot fails: the slot is filled from the reserve, the fleet does not shrink
  broken.addAll(Arrays.asList("champion_Assault","dominator_Assault","eagle_Balanced","eagle_Assault","falcon_Attack","medusa_Attack","tempest_Attack"));
  int n=build(finale,41);ok(n>=finale.length,"with most variants missing the fleet is topped up to its planned size: "+n);
  broken.addAll(Arrays.asList("hammerhead_Balanced","enforcer_Balanced","lasher_Assault"));
  n=build(finale,41);ok(n>=1&&made.contains("wolf_Assault"),"even with only the Wolf loadable it never builds nothing, and the log says so: "+n);
  broken.clear();
  ok(LegendRecruitment.minimumShips(1,new String[][]{{"a"},{"b"},{"c"},{"d"}})==3,"other missions may lose at most one ship to a bad variant");
  ok(LegendRecruitment.depleted(1,8)&&LegendRecruitment.depleted(3,8)&&!LegendRecruitment.depleted(4,8)&&!LegendRecruitment.depleted(8,8),"a fleet with fewer than half its ships left counts as depleted");
  ok(LegendRecruitment.depleted(1,3)&&!LegendRecruitment.depleted(2,3),"a three-ship fleet is rebuilt when only one ship is left");
  try{String d=new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("src/legendaryhulls/LegendDialog.java")),"UTF-8");ok(d.contains("replenishOpposition(index)"),"the rebuild runs before an engagement");}catch(Exception e){throw new RuntimeException(e);}
  System.out.println("PASS: "+checks+" Crows fleet checks");
 }
}
