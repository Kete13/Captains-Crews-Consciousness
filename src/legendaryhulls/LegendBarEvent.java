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
 private int index=-1,rehireWho=-1;private transient LegendDialog talk;
 public static final String ID="lh_normal_hero_offer",CACHE="$BarCMD_shownEvents",TAKEN="$lh_hero_offer_taken_month";
 private transient MarketAPI market;
 public static float chance(){return 1f/LegendSettings.barsPerMission();}
 static final BarRollLog ROLLS=new BarRollLog();
 static void logRoll(MarketAPI m,long bucket,float roll,int eligible,boolean offer,int who){
  try{if(!LegendSettings.debugMode())return;String line=ROLLS.record(m.getName()+" ("+m.getId()+")",bucket,roll,chance(),eligible,offer,who>=0?CaptainRoster.NAMES[who]:"");if(line!=null)Global.getLogger(LegendBarEvent.class).info(line);}catch(RuntimeException|LinkageError ignored){}
 }
 public static long bucket(){return Global.getSector().getClock().getCycle()*12L+Global.getSector().getClock().getMonth();}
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
 public static final float REHIRE_WEIGHT=5f;
 public static float weight(int i){if(LegendRecruitment.state(i).departed)return REHIRE_WEIGHT;return CaptainGroups.oddsBoost(i)*(HeroGroups.group(i)>=0?0.5f:1f)/Math.max(1f,CaptainRoster.DIFFICULTY[i]);}
 public boolean shouldShowAtMarket(MarketAPI m){
  if(m==null||m.isHidden())return false;
  Object taken=m.getMemoryWithoutUpdate().get(TAKEN);if(taken instanceof Number&&((Number)taken).longValue()==bucket())return false;
  // Debriefs and recruitment use the guaranteed LegendReturnBarEvent.
  index=-1;
  List<Integer> choices=new ArrayList<Integer>();
  for(int i=0;i<CaptainRoster.NAMES.length;i++)if(i!=8&&LegendRecruitment.state(i).phase==LegendState.AVAILABLE&&CaptainRoster.barEligible(i)&&!LegendRecruitment.state(i).betrayed&&!LegendRecruitment.locked(i))choices.add(i);
  for(int i=0;i<CaptainRoster.NAMES.length;i++){LegendState d=LegendRecruitment.state(i);if(d.departed&&d.phase==LegendState.READY&&!d.betrayed)choices.add(i);}// captains who left your service can be met again
  if(choices.isEmpty()){logRoll(m,bucket(),0f,0,false,-1);return false;}
  // Seeded per bar and per month, so re-entering or reloading does not reroll the offer.
  long bucket=bucket();
  Random r=new Random(m.getId().hashCode()*7919L+bucket);
  float rolled=r.nextFloat();
  if(rolled>=chance()){logRoll(m,bucket,rolled,choices.size(),false,-1);return false;}
  float total=0f;for(int i:choices)total+=weight(i);
  float roll=r.nextFloat()*total;
  for(int i:choices){roll-=weight(i);if(roll<=0f){index=i;logRoll(m,bucket,rolled,choices.size(),true,i);return true;}}
  index=choices.get(choices.size()-1);logRoll(m,bucket,rolled,choices.size(),true,index);return true;
 }
 public void addPromptAndOption(InteractionDialogAPI d,Map<String,MemoryAPI> memory){if(!shouldShowAtMarket(d.getInteractionTarget().getMarket()))return;
  if(LegendRecruitment.state(index).departed){d.getTextPanel().addPara("A familiar figure sits alone at a corner table: "+CaptainRoster.NAMES[index]+", who once flew under your command. They look up as you come in.");d.getOptionPanel().addOption("Speak with "+CaptainRoster.NAMES[index],this);return;}
  d.getTextPanel().addPara("A familiar insignia catches your eye on a private comm terminal. A message from "+HeroGroups.name(index)+" offers an unfinished commission.");d.getOptionPanel().addOption("Approach "+HeroGroups.name(index),this);
 }
 public void init(InteractionDialogAPI d,Map<String,MemoryAPI> memory){super.init(d,memory);done=false;noContinue=false;rehireWho=-1;market=d.getInteractionTarget().getMarket();if(!shouldShowAtMarket(market)){talk=null;options.clearOptions();options.addOption("Return to the bar","lh_bar_done");return;}
  if(LegendRecruitment.state(index).departed){rehireWho=index;talk=null;rehireMenu();return;}
  talk=new LegendDialog(index,false);talk.setClose(new Runnable(){public void run(){done=true;options.clearOptions();options.addOption("Continue","lh_bar_done");}});talk.init(d);}
 /** A captain who left your service: no commission, just the chance to take them back. */
 private void rehireMenu(){
  int who=rehireWho;options.clearOptions();
  text.addPara(CaptainRoster.NAMES[who]+" says that the fleet has been quiet without a good hand on the helm, and that "+HeroCampaign.NAME[who]+" deserves better than a mothball. If you will have them back, they will serve as before.");
  options.addOption("Take "+CaptainRoster.NAMES[who]+" back into your fleet","lh_rehire");
  options.addOption("Not now","lh_bar_done");
 }
 public void optionSelected(String t,Object data){if("lh_bar_done".equals(data)){done=true;return;}
  if("lh_rehire".equals(data)&&rehireWho>=0){
   int who=rehireWho;boolean ok=LegendRecruitment.rehire(who);options.clearOptions();
   if(ok){text.addPara(CaptainRoster.NAMES[who]+" is back in your fleet with "+HeroCampaign.NAME[who]+", skills and all.");if(market!=null)market.getMemoryWithoutUpdate().set(TAKEN,bucket());}
   else text.addPara(LegendRecruitment.atHeroLimit()?"You already command the maximum number of notable captains your settings allow ("+LegendRecruitment.heroLimit()+").":CaptainRoster.NAMES[who]+" cannot rejoin right now.");
   rehireWho=-1;options.addOption("Continue","lh_bar_done");if(market!=null)ensureMarket(market);return;
  }if(talk!=null){talk.optionSelected(t,data);if("accept".equals(data)&&LegendRecruitment.state(index).phase==LegendState.ACTIVE&&market!=null)market.getMemoryWithoutUpdate().set(TAKEN,bucket());}if(market!=null)ensureMarket(market);}
 public boolean shouldRemoveEvent(){return false;}
 public static class Creator extends BaseBarEventCreator {public PortsideBarEvent createBarEvent(){return new LegendBarEvent();}public float getBarEventFrequencyWeight(){return 0f;}public float getBarEventAcceptedTimeoutDuration(){return 0f;}public float getBarEventTimeoutDuration(){return 0f;}}
}
