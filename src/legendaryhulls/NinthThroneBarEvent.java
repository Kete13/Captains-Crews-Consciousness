package legendaryhulls;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.impl.campaign.intel.bar.PortsideBarData;
import com.fs.starfarer.api.impl.campaign.intel.bar.PortsideBarEvent;
import com.fs.starfarer.api.impl.campaign.intel.bar.events.BaseBarEvent;
/**
 * Valeria and Aurelian are met only in pirate-owned or low-stability bars. Each captain rolls independently, once per
 * eligible market and month (NinthThroneCaptains.MARKET_CHANCE). They never appear in the general hero offer.
 */
public class NinthThroneBarEvent extends BaseBarEvent {
 public static final String ID="ccc_ninth_throne_offer",CACHE="$BarCMD_shownEvents",TAKEN="$ccc_nt_offer_taken_month";
 private int index=-1;private transient LegendDialog talk;private transient MarketAPI market;
 public static void install(){
  PortsideBarData data=PortsideBarData.getInstance();
  if(data==null){data=new PortsideBarData();Global.getSector().addScript(data);}
  boolean found=false;
  for(Iterator<PortsideBarEvent> it=data.getEvents().iterator();it.hasNext();)if(it.next() instanceof NinthThroneBarEvent){if(found)it.remove();else found=true;}
  if(!found)data.addEvent(new NinthThroneBarEvent());
 }
 static void syncCache(MemoryAPI memory,boolean visible){
  Object old=memory.get(CACHE);if(!(old instanceof List))return;List<Object> ids=new ArrayList<Object>((List<?>)old);boolean changed=false;
  if(visible&&!ids.contains(ID)){ids.add(ID);changed=true;}else if(!visible)while(ids.remove(ID))changed=true;
  if(!changed)return;float expire=memory.getExpire(CACHE);if(expire>0)memory.set(CACHE,ids,expire);else memory.set(CACHE,ids);
 }
 public static void ensureMarket(MarketAPI m){if(m==null)return;install();syncCache(m.getMemoryWithoutUpdate(),new NinthThroneBarEvent().shouldShowAtMarket(m));}
 public static void refresh(){install();if(Global.getSector().getEconomy()!=null)for(MarketAPI m:Global.getSector().getEconomy().getMarketsCopy())ensureMarket(m);}
 public String getBarEventId(){return ID;}
 public boolean isAlwaysShow(){return true;}
 /** The captain waiting at this market this month, or -1. Valeria takes the table if both rolled. */
 public static int captainAt(MarketAPI m){
  if(!NinthThroneCaptains.eligibleMarket(m))return -1;
  long bucket=LegendBarEvent.bucket();
  Object taken=m.getMemoryWithoutUpdate().get(TAKEN);if(taken instanceof Number&&((Number)taken).longValue()==bucket)return -1;
  for(int i:new int[]{NinthThroneCaptains.VALERIA,NinthThroneCaptains.AURELIAN})
   if(NinthThroneCaptains.offerable(i)&&NinthThroneCaptains.rolls(m.getId(),bucket,i))return i;
  return -1;
 }
 public boolean shouldShowAtMarket(MarketAPI m){index=captainAt(m);return index>=0;}
 public void addPromptAndOption(InteractionDialogAPI d,Map<String,MemoryAPI> memory){
  if(!shouldShowAtMarket(d.getInteractionTarget().getMarket()))return;
  if(index==NinthThroneCaptains.VALERIA)d.getTextPanel().addPara("A woman in a scarlet coat holds court at the best table in the bar, though nobody seems to have offered it to her. The regulars call her the Red Viper, and keep their voices down when they do.");
  else d.getTextPanel().addPara("A man in black sits with his back to the wall, a written plan and a wax seal laid out in front of him. A note on the table invites anyone with a fleet to speak with the Baron.");
  d.getOptionPanel().addOption(index==NinthThroneCaptains.VALERIA?"Approach the Red Viper":"Speak with the Black Baron",this);
 }
 public void init(InteractionDialogAPI d,Map<String,MemoryAPI> memory){
  super.init(d,memory);done=false;noContinue=false;market=d.getInteractionTarget().getMarket();
  if(!shouldShowAtMarket(market)){talk=null;options.clearOptions();options.addOption("Return to the bar","nt_bar_done");return;}
  talk=new LegendDialog(index,false);
  talk.setClose(new Runnable(){public void run(){done=true;options.clearOptions();options.addOption("Continue","nt_bar_done");}});
  talk.init(d);
 }
 public void optionSelected(String text,Object data){
  if("nt_bar_done".equals(data)){done=true;return;}
  int who=index;
  if(talk!=null){talk.optionSelected(text,data);if("accept".equals(data)&&who>=0&&LegendRecruitment.state(who).phase==LegendState.ACTIVE&&market!=null)market.getMemoryWithoutUpdate().set(TAKEN,LegendBarEvent.bucket());}
  if(market!=null)ensureMarket(market);
 }
 public boolean shouldRemoveEvent(){return false;}
}
