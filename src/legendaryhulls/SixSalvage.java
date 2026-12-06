package legendaryhulls;
import kete.fo.Safe;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
/** Only increases ordinary generated supplies/machinery, using actual encounter deployment records. */
public class SixSalvage extends BaseCampaignEventListener {
 public SixSalvage(){super(false);}
 public void reportEncounterLootGenerated(FleetEncounterContextPlugin context,CargoAPI loot){
 try{
  if(context==null||loot==null||context.getBattle()==null)return;CampaignFleetAPI player=Global.getSector().getPlayerFleet();FleetEncounterContextPlugin.DataForEncounterSide data=context.getDataFor(player);if(data==null)return;
  Set<FleetMemberAPI> deployed=new HashSet<FleetMemberAPI>(data.getFleetMemberDeploymentData().keySet());deployed.addAll(data.getDeployedInLastEngagement());boolean hull=false,captain=false;
  for(FleetMemberAPI m:deployed){if(m.getVariant()!=null&&m.getVariant().hasHullMod("lh_reclamation"))hull=true;if(CaptainRoster.index(m.getCaptain())==17)captain=true;}
  float extra=(hull?0.25f:0f)+(captain?0.1f:0f);if(extra<=0)return;
  // Context identity also prevents duplicate listener callbacks from applying the same bonus twice.
  if(context==lastContext)return;lastContext=context;
  for(String id:new String[]{"supplies","heavy_machinery"}){float original=loot.getCommodityQuantity(id);if(original>0)loot.addCommodity(id,original*extra);}
 
 }catch(Throwable lhFail){Safe.fail("SixSalvage.reportEncounterLootGenerated:9",lhFail);}
}
 private transient FleetEncounterContextPlugin lastContext;
}
