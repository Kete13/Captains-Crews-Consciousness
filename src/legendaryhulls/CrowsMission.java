package legendaryhulls;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.combat.EngagementResultAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
/** A single commission: rescue, regroup, retaliation and survivor recruitment. */
public final class CrowsMission {
 static void say(InteractionDialogAPI d,int who,String text){GroupMissions.line(d,who,text);}
 public static boolean objective(LegendState s,InteractionDialogAPI d){
  if(s.opposition!=null){d.getTextPanel().addPara("The corporate ships still hold this stage. Retreat leaves the commission open.");GroupMissions.opt(d,"Engage the corporate fleet","engage");}
  else if(s.records==0){say(d,44,"They bought our transponder codes. Every exit is covered.");GroupMissions.opt(d,"Break the interception and rescue Jackdaw","fight");}
  else if(s.records==1){say(d,44,"They were paid to erase the whole Murder. I saved the rendezvous codes.");GroupMissions.opt(d,"Recover Jackdaw's crew and follow Carrion's signal","crows_rescue");}
  else if(s.records==2){say(d,42,"Mira made it. Good. Raven is listening from the next relay.");GroupMissions.opt(d,"Bring Carrion into the formation and contact Raven","crows_carrion");}
  else if(s.records==3){say(d,43,"The kill order is authentic. Magpie has the fleet's new location.");GroupMissions.opt(d,"Gather Raven and meet Magpie","crows_raven");}
  else if(s.records==4){say(d,45,"The Gallows is still running dark. I kept its approach clear.");GroupMissions.opt(d,"Bring Magpie to The Gallows","crows_magpie");}
  else if(s.records==5){say(d,41,"We take their command ship, preserve the evidence, and leave together.");say(d,44,"This time I have a way out.");d.getTextPanel().addPara("Deploy all five named guest ships. The Gallows must survive without being disabled; surviving escorts can join you afterwards.");GroupMissions.opt(d,"Join the Murder against the corporate strike fleet","fight");}
  else if(s.records==6){say(d,41,"Names first. Contracts later.");for(int m=42;m<=45;m++)if(LegendRecruitment.state(m).betrayed)d.getTextPanel().addPara("No survivor signal from "+HeroCampaign.NAME[m]+".");else say(d,m,"Still here. Ready to answer for myself.");GroupMissions.opt(d,"Recover the survivors and arrange recruitment at any bar","crows_finish");}
  GroupMissions.opt(d,"Leave for now","leave");return true;
 }
 static void move(LegendState s,String name){GroupMissions.move(s,41,name);}
 public static boolean act(String id,LegendState s,InteractionDialogAPI d){
  if(!id.startsWith("crows_"))return false;
  if(s.phase!=LegendState.ACTIVE||s.opposition!=null)return true;
  if(id.equals("crows_rescue")&&s.records==1){s.records=2;move(s,"Carrion Rendezvous");}
  else if(id.equals("crows_carrion")&&s.records==2){s.records=3;move(s,"Raven Listening Relay");}
  else if(id.equals("crows_raven")&&s.records==3){s.records=4;move(s,"Magpie Outer Screen");}
  else if(id.equals("crows_magpie")&&s.records==4){s.records=5;move(s,"The Gallows - Corporate Reckoning");}
  else if(id.equals("crows_finish")&&s.records==6){s.records=7;LegendRecruitment.returned(41);}
  return true;
 }
 public static int[] guests(){return LegendRecruitment.state(41).records==0?new int[]{44}:new int[]{41,42,43,44,45};}
 public static boolean won(EngagementResultAPI result){
  LegendState s=LegendRecruitment.state(41);EngagementResultForFleetAPI own=result.getWinnerResult();Set<String> destroyed=GroupMissions.ids(own.getDestroyed()),disabled=GroupMissions.ids(own.getDisabled()),deployed=GroupMissions.ids(own.getDeployed());deployed.addAll(GroupMissions.ids(own.getRetreated()));deployed.addAll(destroyed);deployed.addAll(disabled);
  if(s.records==0){boolean found=false;if(s.groupGuests!=null)for(FleetMemberAPI m:s.groupGuests)if(HeroCampaign.heroIndex(m.getHullSpec().getHullId())==44&&deployed.contains(m.getId())&&!destroyed.contains(m.getId()))found=true;if(!found){GroupMissions.msg("Jackdaw must deploy and avoid destruction. Return to the interception to retry the rescue.");return true;}s.records=1;}
  else if(s.records==5){boolean all=s.groupGuests!=null&&s.groupGuests.size()==5,gallows=false;Set<Integer> survivors=new HashSet<Integer>();if(s.groupGuests!=null)for(FleetMemberAPI m:s.groupGuests){int i=HeroCampaign.heroIndex(m.getHullSpec().getHullId());if(!deployed.contains(m.getId()))all=false;if(!destroyed.contains(m.getId()))survivors.add(i);if(i==41&&!destroyed.contains(m.getId())&&!disabled.contains(m.getId()))gallows=true;}
   if(!all||!gallows){GroupMissions.msg("The assault needs all five Crows deployed and The Gallows intact. The group can regroup and try again.");return true;}
   for(int i=42;i<=45;i++){LegendRecruitment.state(i).betrayed=!survivors.contains(i);if(!survivors.contains(i))HeroOwnership.claimed().add(HeroCampaign.HERO[i]);}s.records=6;
  }else return true;
  GroupMissions.msg("Murder of Crows: battle stage complete. Return to the marked rendezvous.");return true;
 }
 public static String[][] slots(){return LegendRecruitment.state(41).records==0?new String[][]{{"hammerhead_Balanced"},{"wolf_Assault"},{"lasher_Assault"}}:FINALE;}
 /** The corporate strike fleet at The Gallows: a heavy command element, three cruisers, and screening frigates. Eight ships. */
 public static final String[][] FINALE={{"champion_Assault","dominator_Assault","eagle_Balanced"},{"eagle_Balanced","eagle_Assault"},{"falcon_Attack","eagle_Balanced"},{"medusa_Attack","hammerhead_Balanced"},{"tempest_Attack","hammerhead_Balanced"},{"hammerhead_Balanced"},{"wolf_Assault"},{"wolf_Assault"}};
}
