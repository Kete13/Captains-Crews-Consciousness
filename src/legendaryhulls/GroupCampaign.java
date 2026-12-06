package legendaryhulls;
import kete.fo.Safe;
import java.util.*;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.fleet.*;
/** Active player-fleet hulls only. Named modifiers prevent duplicate fleetwide stacking. */
public class GroupCampaign extends BaseCampaignEventListener implements EveryFrameScript {
 float elapsed;boolean cleaned;final Set<FleetMemberAPI> previous=new HashSet<FleetMemberAPI>();transient FleetEncounterContextPlugin last;
 public GroupCampaign(){super(false);}
 static void clear(FleetMemberAPI m){m.getStats().getSensorProfile().unmodify("lh_convoy_profile");m.getStats().getFuelUseMod().unmodify("lh_convoy_fuel");m.getStats().getSuppliesPerMonth().unmodify("lh_supply_network");}
 public boolean isDone(){return false;}public boolean runWhilePaused(){return true;}
 public void advance(float amount){
 try{elapsed+=amount;if(elapsed<0.5f)return;elapsed=0;CampaignFleetAPI player=Global.getSector().getPlayerFleet();if(player==null)return;
  Set<FleetMemberAPI> current=new HashSet<FleetMemberAPI>(player.getFleetData().getMembersListCopy());
  if(!cleaned){for(LocationAPI location:Global.getSector().getAllLocations())for(CampaignFleetAPI fleet:location.getFleets())for(FleetMemberAPI m:fleet.getFleetData().getMembersListCopy())clear(m);if(Global.getSector().getEconomy()!=null)for(com.fs.starfarer.api.campaign.econ.MarketAPI market:Global.getSector().getEconomy().getMarketsCopy())for(com.fs.starfarer.api.campaign.econ.SubmarketAPI sub:market.getSubmarketsCopy())if(sub.getCargo()!=null&&sub.getCargo().getMothballedShips()!=null)for(FleetMemberAPI m:sub.getCargo().getMothballedShips().getMembersListCopy())clear(m);cleaned=true;}
  for(FleetMemberAPI m:previous)if(!current.contains(m))clear(m);previous.clear();previous.addAll(current);
  Set<Integer> convoy=new HashSet<Integer>();boolean network=false;
  for(FleetMemberAPI m:player.getFleetData().getMembersListCopy())if(!m.isMothballed()){int i=HeroCampaign.heroIndex(m.getHullSpec().getHullId());if(i>=35&&i<=38)convoy.add(i);if(i==38)network=true;}
  for(FleetMemberAPI m:player.getFleetData().getMembersListCopy()){if(convoy.size()>=2)m.getStats().getSensorProfile().modifyMult("lh_convoy_profile",0.95f);else m.getStats().getSensorProfile().unmodify("lh_convoy_profile");if(convoy.size()==4)m.getStats().getFuelUseMod().modifyMult("lh_convoy_fuel",0.95f);else m.getStats().getFuelUseMod().unmodify("lh_convoy_fuel");if(network)m.getStats().getSuppliesPerMonth().modifyMult("lh_supply_network",0.97f);else m.getStats().getSuppliesPerMonth().unmodify("lh_supply_network");}
 
 }catch(Throwable lhFail){Safe.fail("GroupCampaign.advance:12",lhFail);}
}
 public void reportEncounterLootGenerated(FleetEncounterContextPlugin context,CargoAPI loot){
 try{if(context==null||loot==null||context==last)return;FleetEncounterContextPlugin.DataForEncounterSide data=context.getDataFor(Global.getSector().getPlayerFleet());if(data==null)return;Set<FleetMemberAPI> deployed=new HashSet<FleetMemberAPI>(data.getFleetMemberDeploymentData().keySet());deployed.addAll(data.getDeployedInLastEngagement());boolean active=false;for(FleetMemberAPI m:deployed)if(HeroCampaign.heroIndex(m.getHullSpec().getHullId())==38)active=true;if(!active)return;last=context;for(String id:new String[]{"supplies","heavy_machinery"}){float quantity=loot.getCommodityQuantity(id);if(quantity>0)loot.addCommodity(id,quantity*0.05f);}
 }catch(Throwable lhFail){Safe.fail("GroupCampaign.reportEncounterLootGenerated:20",lhFail);}
}
}
