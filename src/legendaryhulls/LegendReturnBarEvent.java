package legendaryhulls;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.impl.campaign.intel.bar.*;
import com.fs.starfarer.api.impl.campaign.intel.bar.events.BaseBarEvent;
/** Persistent debrief/recruitment contact. No creator lottery or accepted-event timeout. */
public class LegendReturnBarEvent extends BaseBarEvent {
 public static final String ID="lh_returning_hero_contacts",CACHE="$BarCMD_shownEvents";
 private transient LegendDialog talk;
 private transient HeroUpgradeDialog upgrade;
 public static boolean pending(int i){
  if(i<0||i>=CaptainRoster.NAMES.length||LegendRecruitment.job(i)!=i)return false;
  if(HeroGroups.group(i)>=0)return HeroGroups.pending(i);
  LegendState s=LegendRecruitment.state(i);if(s.betrayed)return false;
  if(s.departed)return false;// a captain who left is met again through the bar rotation, not here
  return s.phase==LegendState.RETURN||s.phase==LegendState.READY||(i==7&&s.phase==LegendState.RECRUITED&&!LegendRecruitment.recruited(8)&&!LegendRecruitment.state(8).departed);
 }
 /** Captains whose upgraded ship is waiting at this market's bar (the rendezvous chosen in Intel). */
 public static List<Integer> upgrades(MarketAPI market){
  List<Integer> all=new ArrayList<Integer>();if(market==null)return all;
  for(HeroUpgrades.Record r:new ArrayList<HeroUpgrades.Record>(HeroUpgrades.records().values()))
   if(r.phase==HeroUpgradeProgress.READY&&HeroUpgrades.plan(r)!=null&&market.getId().equals(r.marketId)&&HeroUpgrades.market(r)!=null&&!all.contains(r.captain))all.add(r.captain);
  return all;
 }
 private MarketAPI here(){return dialog==null||dialog.getInteractionTarget()==null?null:dialog.getInteractionTarget().getMarket();}
 /** Contacts waiting at this market's bar: at their chosen rendezvous, or at any bar when none is set or it is no longer open. */
 public static List<Integer> contacts(MarketAPI market){
  List<Integer> here=new ArrayList<Integer>();if(market==null)return here;
  for(int i:contacts()){MarketAPI at=LegendRecruitment.rendezvous(i);if(at==null||at.getId().equals(market.getId()))here.add(i);}
  return here;
 }
 public static List<Integer> contacts(){List<Integer> all=new ArrayList<Integer>();for(int i=0;i<CaptainRoster.NAMES.length;i++)if(pending(i))all.add(i);return all;}
 public static void install(){
  PortsideBarData data=PortsideBarData.getInstance();if(data==null){data=new PortsideBarData();Global.getSector().addScript(data);}
  boolean found=false;for(Iterator<PortsideBarEvent> it=data.getEvents().iterator();it.hasNext();)if(it.next() instanceof LegendReturnBarEvent){if(found)it.remove();else found=true;}
  if(!found)data.addEvent(new LegendReturnBarEvent());
 }
 public static void syncCache(MemoryAPI memory,boolean visible){
  Object previous=memory.get(CACHE);if(!(previous instanceof List))return;
  List<?> old=(List<?>)previous;if(visible==old.contains(ID))return;
  List<Object> ids=new ArrayList<Object>(old);while(ids.remove(ID)){}if(visible)ids.add(ID);
  float expire=memory.getExpire(CACHE);if(expire>0)memory.set(CACHE,ids,expire);else memory.set(CACHE,ids);
 }
 public static void ensureMarket(MarketAPI market){if(market==null)return;install();syncCache(market.getMemoryWithoutUpdate(),!market.isHidden()&&(!contacts(market).isEmpty()||!upgrades(market).isEmpty()));}
 public static void refresh(){install();if(Global.getSector().getEconomy()!=null)for(MarketAPI m:Global.getSector().getEconomy().getMarketsCopy())ensureMarket(m);}
 public String getBarEventId(){return ID;}
 public boolean isAlwaysShow(){return true;}
 public boolean shouldRemoveEvent(){return false;}
 public boolean shouldShowAtMarket(MarketAPI m){return m!=null&&!m.isHidden()&&(!contacts(m).isEmpty()||!upgrades(m).isEmpty());}
 public void addPromptAndOption(InteractionDialogAPI d,Map<String,MemoryAPI> memory){
  MarketAPI market=d.getInteractionTarget()==null?null:d.getInteractionTarget().getMarket();List<Integer> up=upgrades(market);
  if(!up.isEmpty()){String who=CaptainRoster.NAMES[up.get(0)];d.getTextPanel().addPara((up.size()==1?who+" is":up.size()+" captains are")+" waiting at a quiet table with the upgraded ship"+(up.size()==1?"":"s")+" you arranged.");d.getOptionPanel().addOption(up.size()==1?"Meet "+who+" about the finished upgrade":"Meet the captains with finished upgrades",this);}
  List<Integer> all=contacts(market);if(all.isEmpty())return;
  if(all.size()==1){String who=HeroGroups.name(all.get(0));d.getTextPanel().addPara("A message from "+who+" is waiting at a private comm terminal. They are ready to discuss the commission you completed.");d.getOptionPanel().addOption("Meet "+who+" about the completed commission",this);}
  else{d.getTextPanel().addPara("Messages from "+all.size()+" notable contacts await you at a private comm terminal. They are ready to discuss your completed commissions.");d.getOptionPanel().addOption("Meet your returning notable contacts",this);}
 }
 public void init(InteractionDialogAPI d,Map<String,MemoryAPI> memory){super.init(d,memory);done=false;noContinue=false;talk=null;upgrade=null;menu();}
 private void menu(){
  talk=null;upgrade=null;options.clearOptions();List<Integer> all=contacts(here());List<Integer> up=upgrades(here());
  if(all.isEmpty()&&!up.isEmpty()){text.addPara("Your captains are ready to hand over their upgraded ships.");for(int i:up)options.addOption("Speak with "+CaptainRoster.NAMES[i]+" about "+HeroUpgrades.plan(HeroUpgrades.record(i)).shipName,"lh_upgrade_choose_"+i);options.addOption("Return to the bar","lh_return_leave");return;}
  if(all.isEmpty()){text.addPara("No notable contacts are awaiting a debrief or recruitment. Your existing contacts remain available through their intel entries.");options.addOption("Return to the bar","lh_return_leave");return;}
  text.addPara("Your contacts are ready to discuss their completed commissions. Any recovered evidence and officer-slot requirements still apply.");
  for(int i:all)options.addOption("Speak with "+HeroGroups.name(i)+" - "+CaptainRoster.TITLE[i],"lh_return_choose_"+i);
  for(int i:up)options.addOption("Speak with "+CaptainRoster.NAMES[i]+" about "+HeroUpgrades.plan(HeroUpgrades.record(i)).shipName,"lh_upgrade_choose_"+i);
  options.addOption("Return to the bar","lh_return_leave");
 }
 public void optionSelected(String label,Object data){
  if(upgrade!=null){upgrade.optionSelected(label,data);return;}
  if(talk!=null){talk.optionSelected(label,data);return;}
  if("lh_return_leave".equals(data)){done=true;LegendReturnBarEvent.refresh();return;}
  String id=String.valueOf(data);
  if(id.startsWith("lh_upgrade_choose_")){
   int c;try{c=Integer.parseInt(id.substring("lh_upgrade_choose_".length()));}catch(NumberFormatException ex){return;}
   HeroUpgrades.Record r=HeroUpgrades.record(c);HeroUpgradePlans.Plan plan=HeroUpgrades.plan(r);
   if(r==null||plan==null||!upgrades(here()).contains(c)){menu();return;}
   upgrade=new HeroUpgradeDialog(c,plan.stage,true).embedded();upgrade.setClose(new Runnable(){public void run(){LegendReturnBarEvent.refresh();menu();}});upgrade.init(dialog);return;
  }
  if(!id.startsWith("lh_return_choose_"))return;
  int i;try{i=Integer.parseInt(id.substring("lh_return_choose_".length()));}catch(NumberFormatException ex){return;}
  if(!pending(i)||!contacts(here()).contains(i)){menu();return;}
  talk=new LegendDialog(i,false);talk.setClose(new Runnable(){public void run(){LegendReturnBarEvent.refresh();menu();}});talk.init(dialog);
 }
}
