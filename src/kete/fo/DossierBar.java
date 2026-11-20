package kete.fo;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.impl.campaign.intel.bar.*;
import com.fs.starfarer.api.impl.campaign.intel.bar.events.BaseBarEvent;
/** Stable market/month offers; no repeated opening lottery or duplicate recruitment. */
public class DossierBar extends BaseBarEvent {
 public static final String ID="nc_dossier_specialists";/** Runtime delegate only: persisting it captures the interaction UI and graphics graph. */
 private transient DossierDialog encounter;
 static String offer(MarketAPI market){if(market==null||!Plugin.marketAllowed(market))return null;boolean debug=legendaryhulls.LegendSettings.debugMode();String month=Plugin.month()+":";String saved=DossierCrew.state().barOffers.get(market.getId());if(!debug&&saved!=null&&saved.startsWith(month)){String id=saved.substring(month.length());return DossierCrew.def(id)!=null&&!DossierCrew.record(id).accepted&&!DossierCrew.record(id).joined?id:null;}List<String> eligible=new ArrayList<String>();for(DossierCrew.Definition d:DossierCrew.DEFINITIONS)if(!DossierCrew.record(d.id).accepted&&!DossierCrew.record(d.id).joined)eligible.add(d.id);if(eligible.isEmpty())return null;int roll=market.getId().hashCode()+Plugin.month()*31;if(!debug&&Math.floorMod(roll,32)!=0)return null;String id=eligible.get(Math.floorMod(roll/16,eligible.size()));if(!debug)DossierCrew.state().barOffers.put(market.getId(),month+id);return id;}
 public String getBarEventId(){return ID;}public boolean isAlwaysShow(){return true;}public boolean shouldRemoveEvent(){return false;}public boolean shouldShowAtMarket(MarketAPI m){return offer(m)!=null;}
 public void addPromptAndOption(InteractionDialogAPI d,Map<String,MemoryAPI> memory){String who=offer(d.getInteractionTarget()==null?null:d.getInteractionTarget().getMarket());if(who==null)return;d.getTextPanel().addPara(DossierCrew.def(who).intro);d.getOptionPanel().addOption("Follow up the specialist's personal commission",this);}
 public void init(InteractionDialogAPI d,Map<String,MemoryAPI> memory){super.init(d,memory);MarketAPI market=d.getInteractionTarget()==null?null:d.getInteractionTarget().getMarket();String who=offer(market);done=who==null;encounter=null;if(who!=null){encounter=new DossierDialog(who,false);encounter.origin=market;encounter.barExit=this::finishEncounter;encounter.init(d);}}
 void finishEncounter(){done=true;encounter=null;}
 public void optionSelected(String label,Object value){if(encounter!=null)encounter.optionSelected(label,value);}
 public static void install(){PortsideBarData data=PortsideBarData.getInstance();if(data==null){data=new PortsideBarData();Global.getSector().addScript(data);}boolean found=false;for(Iterator<PortsideBarEvent> it=data.getEvents().iterator();it.hasNext();)if(it.next() instanceof DossierBar){if(found)it.remove();else found=true;}if(!found)data.addEvent(new DossierBar());if(Global.getSector().getEconomy()!=null)for(MarketAPI m:Global.getSector().getEconomy().getMarketsCopy()){Object old=m.getMemoryWithoutUpdate().get("$BarCMD_shownEvents");if(old instanceof List){List<Object> ids=new ArrayList<Object>((List<?>)old);ids.remove(ID);if(offer(m)!=null)ids.add(ID);float expire=m.getMemoryWithoutUpdate().getExpire("$BarCMD_shownEvents");if(expire>0)m.getMemoryWithoutUpdate().set("$BarCMD_shownEvents",ids,expire);else m.getMemoryWithoutUpdate().set("$BarCMD_shownEvents",ids);}}}
}


