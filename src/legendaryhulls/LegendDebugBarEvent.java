package legendaryhulls;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.impl.campaign.intel.bar.*;
import com.fs.starfarer.api.impl.campaign.intel.bar.events.BaseBarEvent;
/** Permanent debug contact: no creator lottery, timeout or new officer/ship copies. */
public class LegendDebugBarEvent extends BaseBarEvent {
 public static final String ID="lh_debug_player_bar",CACHE="$BarCMD_shownEvents";
 private transient LegendDialog talk;
 public static boolean enabled(){return LegendSettings.debugMode();}
 public static boolean enabledAt(MarketAPI m){return enabled()&&m!=null&&!m.isHidden();}
 public static void refresh(){install();if(Global.getSector().getEconomy()!=null)for(MarketAPI m:Global.getSector().getEconomy().getMarketsCopy())ensureMarket(m);}
 public static void install(){
  PortsideBarData data=PortsideBarData.getInstance();if(data==null){data=new PortsideBarData();Global.getSector().addScript(data);}
  List<PortsideBarEvent> events=data.getEvents();boolean found=false;
  for(Iterator<PortsideBarEvent> it=events.iterator();it.hasNext();)if(it.next() instanceof LegendDebugBarEvent){if(found)it.remove();else found=true;}
  if(!found)data.addEvent(new LegendDebugBarEvent());
 }
 public static void ensureMarket(MarketAPI m){
  if(m==null)return;install();syncCache(m.getMemoryWithoutUpdate(),enabledAt(m));
 }
 public static void includeCachedEvent(MemoryAPI memory){syncCache(memory,true);}
 public static void syncCache(MemoryAPI memory,boolean visible){
  Object value=memory.get(CACHE);if(!(value instanceof List))return;
  List<Object> ids=new ArrayList<Object>((List<?>)value);boolean changed=false;
  while(ids.remove(ID))changed=true;
  while(ids.remove("LegendDebugBarEvent"))changed=true;
  if(visible){ids.add(ID);changed=true;}if(!changed||ids.equals(value))return;
  float expire=memory.getExpire(CACHE);if(expire>0f)memory.set(CACHE,ids,expire);else memory.set(CACHE,ids);
 }
 public String getBarEventId(){return ID;}
 public boolean isAlwaysShow(){return true;}
 public boolean shouldShowAtMarket(MarketAPI m){return enabledAt(m);}
 public boolean shouldRemoveEvent(){return false;}
 public void addPromptAndOption(InteractionDialogAPI d,Map<String,MemoryAPI> memory){
  if(!enabled())return;
  d.getTextPanel().addPara("A dedicated terminal carries messages from the sector's notable captains.");
  d.getOptionPanel().addOption("Hero debug console",this);
 }
 public void init(InteractionDialogAPI d,Map<String,MemoryAPI> memory){super.init(d,memory);done=false;noContinue=false;talk=null;if(!enabled()){done=true;return;}menu();}
 private void menu(){
  talk=null;options.clearOptions();text.addPara("Select a captain to accept a commission or review an existing contact. Recruitment requirements, progress still apply; overflow captains join in reserve.");
  options.addOption("Instant recruitment (skip missions)","lh_debug_instant");
  options.addOption("Recruit all five named Command Crew","nc_debug_crew");
  options.addOption("Recruit all dossier specialists (Calders together)","nc_debug_dossiers");
  options.addOption("Captain conversations: testing tools","lh_debug_conversations");
  for(int i=0;i<CaptainRoster.NAMES.length;i++){if(LegendRecruitment.job(i)!=i)continue;
   int phase=LegendRecruitment.state(LegendRecruitment.job(i)).phase;
   String status=LegendRecruitment.state(i).betrayed?"recruitment forfeited":LegendRecruitment.recruited(i)?"recruited":phase==LegendState.AVAILABLE&&LegendRecruitment.locked(i)?"contact lost (temporarily closed)":phase==LegendState.AVAILABLE?"commission available":phase==LegendState.ACTIVE?"job in progress":phase==LegendState.RETURN?"return/debrief":"recruitment ready";
   options.addOption(HeroGroups.name(i)+" - "+status+(CaptainRoster.signedOff(i)?" [signed off]":""),"lh_debug_choose_"+i);
  }options.addOption("Return to the bar","lh_debug_leave");options.setShortcut("lh_debug_leave",org.lwjgl.input.Keyboard.KEY_ESCAPE,false,false,false,true);
 }
 private void instantMenu(){options.clearOptions();text.addPara("Instantly recruits a captain and grants their unique ship if you do not already own it. Skips their shared mission. Captains beyond your command limit join unassigned in reserve. Group partners remain available. Repeated recruitment does not duplicate rewards.");
  options.addOption("Recruit Murder of Crows (all five ships and captains)","lh_debug_crows");
  options.addOption("Recruit all seven conversation-test captains","lh_debug_testcast");
  for(int i=0;i<CaptainRoster.NAMES.length;i++)if(!LegendRecruitment.recruited(i))options.addOption(CaptainRoster.NAMES[i]+" - "+HeroCampaign.NAME[i],"lh_debug_recruit_"+i);
  options.addOption("Back","lh_debug_back");options.setShortcut("lh_debug_back",org.lwjgl.input.Keyboard.KEY_ESCAPE,false,false,false,true);
 }
 private void conversationMenu(){options.clearOptions();text.addPara("Conversation testing: unlock the next scene, respecting recruitment and previous completed scenes. This skips the shared-battle requirement only; it does not erase transcripts.");
  for(int a=0;a<3;a++)options.addOption("Unlock next: "+ConversationText.ARC[a],"lh_debug_scene_"+a);
  options.addOption("Back","lh_debug_back");options.setShortcut("lh_debug_back",org.lwjgl.input.Keyboard.KEY_ESCAPE,false,false,false,true);
 }
 public void optionSelected(String label,Object data){
  if(!enabled()){done=true;return;}
  String action=String.valueOf(data);
  if("nc_debug_dossiers".equals(action)){int added=0;for(kete.fo.DossierCrew.Definition d:kete.fo.DossierCrew.DEFINITIONS)if(kete.fo.DossierCrew.join(d.id))added++;text.addPara("Dossier specialists recruited: "+added+". They are in reserve; the Calders share one record.");menu();return;}
  if("nc_debug_crew".equals(action)){int added=0;for(int n=0;n<5;n++)if(kete.fo.NamedCrew.join(n))added++;text.addPara("Named Command Crew recruited: "+added+". Assign them through Command Crew.");menu();return;}
  if("lh_debug_back".equals(action)){menu();return;}
  if("lh_debug_instant".equals(action)){talk=null;instantMenu();return;}
  if("lh_debug_conversations".equals(action)){talk=null;conversationMenu();return;}
  if("lh_debug_crows".equals(action)){int n=0;for(int i=41;i<=45;i++)if(LegendRecruitment.debugRecruit(i))n++;text.addPara("Recruited "+n+" Crows with their ships.");instantMenu();return;}
  if("lh_debug_testcast".equals(action)){int n=0;for(int i:new int[]{2,29,32,33,34,39,40})if(LegendRecruitment.debugRecruit(i))n++;text.addPara("Recruited "+n+" captains. Open Captain Conversations in intel.");instantMenu();return;}
  if(action.startsWith("lh_debug_recruit_")){try{int i=Integer.parseInt(action.substring(17));text.addPara(LegendRecruitment.debugRecruit(i)?"Captain recruited with their unique ship.":"Captain already recruited or unavailable.");}catch(NumberFormatException ex){}instantMenu();return;}
  if(action.startsWith("lh_debug_scene_")){try{text.addPara(CaptainConversations.debugUnlock(Integer.parseInt(action.substring(15)))?"Next conversation unlocked in intel.":"Recruit the full cast and finish the previous conversation first.");}catch(NumberFormatException ex){}conversationMenu();return;}

  if("lh_debug_leave".equals(data)){done=true;return;}
  if(talk!=null){talk.optionSelected(label,data);if(talk!=null)dialog.getOptionPanel().setShortcut("leave",org.lwjgl.input.Keyboard.KEY_ESCAPE,false,false,false,true);return;}
  String id=String.valueOf(data);if(!id.startsWith("lh_debug_choose_"))return;
  int i;try{i=Integer.parseInt(id.substring("lh_debug_choose_".length()));}catch(NumberFormatException ex){return;}
  if(i<0||i>=CaptainRoster.NAMES.length)return;
  talk=new LegendDialog(i,false);talk.setClose(new Runnable(){public void run(){menu();}});talk.init(dialog);dialog.getOptionPanel().setShortcut("leave",org.lwjgl.input.Keyboard.KEY_ESCAPE,false,false,false,true);
 }
}
