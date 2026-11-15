package legendaryhulls;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.impl.campaign.intel.bar.events.*;
import com.fs.starfarer.api.impl.campaign.intel.bar.PortsideBarEvent;
/** Hero job offers in bars of any faction. All implemented jobs are eligible; easier jobs are more likely. */
public class LegendBarEvent extends BaseBarEvent {
 private int index=-1;private transient LegendDialog talk;
 public static final String ID="lh_normal_hero_offer",CACHE="$BarCMD_shownEvents",TAKEN="$lh_hero_offer_taken_month";
 private transient MarketAPI market;
 public static float chance(){return 1f/LegendSettings.barsPerMission();}
 public static long bucket(){return Global.getSector().getClock().getCycle()*12L+Global.getSector().getClock().getMonth();}
 public static boolean passesRoll(String marketId,long month,int every){return new Random(marketId.hashCode()*7919L+month).nextFloat()<1f/LegendSettings.clamp(every);}
 public static void install(){
  com.fs.starfarer.api.impl.campaign.intel.bar.PortsideBarData data=com.fs.starfarer.api.impl.campaign.intel.bar.PortsideBarData.getInstance();
  if(data==null){data=new com.fs.starfarer.api.impl.campaign.intel.bar.PortsideBarData();Global.getSector().addScript(data);}
  boolean found=false;for(Iterator<PortsideBarEvent> it=data.getEvents().iterator();it.hasNext();)if(it.next() instanceof LegendBarEvent){if(found)it.remove();else found=true;}
  if(!found)data.addEvent(new LegendBarEvent());
 }
 public static void syncCache(MemoryAPI memory,boolean visible){
  Object old=memory.get(CACHE);if(!(old instanceof List))return;List<Object> ids=new ArrayList<Object>((List<?>)old);
  boolean changed=ids.remove("LegendBarEvent");if(visible&&!ids.contains(ID)){ids.add(ID);changed=true;}else if(!visible)while(ids.remove(ID))changed=true;
  if(!changed)return;float expire=memory.getExpire(CACHE);if(expire>0)memory.set(CACHE,ids,expire);else memory.set(CACHE,ids);
 }
 public static void ensureMarket(MarketAPI m){if(m==null)return;install();syncCache(m.getMemoryWithoutUpdate(),new LegendBarEvent().shouldShowAtMarket(m));}
 public static void refresh(){install();if(Global.getSector().getEconomy()!=null)for(MarketAPI m:Global.getSector().getEconomy().getMarketsCopy())ensureMarket(m);}
 public static void resetOnLoad(){
  com.fs.starfarer.api.impl.campaign.intel.bar.PortsideBarData data=com.fs.starfarer.api.impl.campaign.intel.bar.PortsideBarData.getInstance();
  if(data!=null)for(Iterator<PortsideBarEvent> it=data.getEvents().iterator();it.hasNext();)if(it.next() instanceof LegendBarEvent)it.remove();
  refresh();
 }
 public String getBarEventId(){return ID;}
 public boolean isAlwaysShow(){return true;}
 /** Offer weight: inversely proportional to difficulty. */
 public static float weight(int i){return (HeroGroups.group(i)>=0?0.5f:1f)/Math.max(1f,CaptainRoster.DIFFICULTY[i]);}
 public boolean shouldShowAtMarket(MarketAPI m){
  if(m==null||m.isHidden())return false;
  Object taken=m.getMemoryWithoutUpdate().get(TAKEN);if(taken instanceof Number&&((Number)taken).longValue()==bucket())return false;
  // Debriefs and recruitment use the guaranteed LegendReturnBarEvent.
  index=-1;
  List<Integer> choices=new ArrayList<Integer>();
  for(int i=0;i<CaptainRoster.NAMES.length;i++)if(i!=8&&LegendRecruitment.state(i).phase==LegendState.AVAILABLE&&CaptainRoster.barEligible(i)&&!LegendRecruitment.state(i).betrayed&&!LegendRecruitment.locked(i))choices.add(i);
  if(choices.isEmpty())return false;
  // Seeded per bar and per month, so re-entering or reloading does not reroll the offer.
  long bucket=bucket();
  Random r=new Random(m.getId().hashCode()*7919L+bucket);
  if(r.nextFloat()>=chance())return false;
  float total=0f;for(int i:choices)total+=weight(i);
  float roll=r.nextFloat()*total;
  for(int i:choices){roll-=weight(i);if(roll<=0f){index=i;return true;}}
  index=choices.get(choices.size()-1);return true;
 }
 public void addPromptAndOption(InteractionDialogAPI d,Map<String,MemoryAPI> memory){if(!shouldShowAtMarket(d.getInteractionTarget().getMarket()))return;
  d.getTextPanel().addPara("A familiar insignia catches your eye on a private comm terminal. A message from "+HeroGroups.name(index)+" offers an unfinished commission.");d.getOptionPanel().addOption("Approach "+HeroGroups.name(index),this);
 }
 public void init(InteractionDialogAPI d,Map<String,MemoryAPI> memory){super.init(d,memory);done=false;noContinue=false;market=d.getInteractionTarget().getMarket();if(!shouldShowAtMarket(market)){talk=null;options.clearOptions();options.addOption("Return to the bar","lh_bar_done");return;}talk=new LegendDialog(index,false);talk.setClose(new Runnable(){public void run(){done=true;options.clearOptions();options.addOption("Continue","lh_bar_done");}});talk.init(d);}
 public void optionSelected(String t,Object data){if("lh_bar_done".equals(data)){done=true;return;}if(talk!=null){talk.optionSelected(t,data);if("accept".equals(data)&&LegendRecruitment.state(index).phase==LegendState.ACTIVE&&market!=null)market.getMemoryWithoutUpdate().set(TAKEN,bucket());}if(market!=null)ensureMarket(market);}
 public boolean shouldRemoveEvent(){return false;}
 public static class Creator extends BaseBarEventCreator {public PortsideBarEvent createBarEvent(){return new LegendBarEvent();}public float getBarEventFrequencyWeight(){return 0f;}public float getBarEventAcceptedTimeoutDuration(){return 0f;}public float getBarEventTimeoutDuration(){return 0f;}}
}
