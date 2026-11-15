package legendaryhulls;
import java.util.*;
import org.json.JSONObject;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.*;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.fleet.*;
public class ConversationTests extends GroupTests {
 public static void main(String[] args){try{run();}catch(Exception ex){throw new RuntimeException(ex);}}
 static void run()throws Exception{
  setup();people();sector.put("getAllLocations",new ArrayList<LocationAPI>());
  final JSONObject config=new JSONObject();settings.put("getMergedJSONForMod",config);
  yes(!LegendSettings.debugMode(),"debug defaults off even with legacy config absent");config.put("debugPlayerBars",true);yes(!LegendSettings.debugMode(),"legacy always-on debug cannot leak into default");
  yes(!LegendRecruitment.debugRecruit(2),"instant recruitment cannot run with debug off");
  final List<FleetMemberAPI> ships=new ArrayList<FleetMemberAPI>();final List<OfficerDataAPI> officers=new ArrayList<OfficerDataAPI>();Mock fleetdata=new Mock(FleetDataAPI.class);fleetdata.put("getMembersListCopy",ships).put("getOfficersCopy",officers).put("addFleetMember",new Call(){public Object run(Object[] x){ships.add((FleetMemberAPI)x[0]);return null;}}).put("removeFleetMember",new Call(){public Object run(Object[] x){ships.remove(x[0]);return null;}}).put("addOfficer",new Call(){public Object run(Object[] x){Mock o=new Mock(OfficerDataAPI.class);o.put("getPerson",x[0]);officers.add((OfficerDataAPI)o.proxy);return null;}});player.put("getFleetData",fleetdata.proxy);Mock faction=new Mock(FactionAPI.class);faction.put("getId","independent");player.put("getFaction",faction.proxy);MutableStat limit=new MutableStat(0);Mock pc=new Mock(MutableCharacterStatsAPI.class);pc.put("getOfficerNumber",limit);Mock pp=new Mock(PersonAPI.class);pp.put("getStats",pc.proxy);sector.put("getPlayerPerson",pp.proxy);
  Mock factory=new Mock(FactoryAPI.class);factory.put("createFleetMember",new Call(){public Object run(Object[] x){String id=(String)x[1];return member(id+"-reward",id.substring(0,id.length()-9));}});Global.setFactory((FactoryAPI)factory.proxy);
  config.put("debugMode",true);yes(LegendSettings.debugMode(),"live debug config takes effect without cached value");
  LegendDebugBarEvent event=new LegendDebugBarEvent();event.init((InteractionDialogAPI)dialog.proxy,new HashMap<String,MemoryAPI>());yes(options.contains("lh_debug_instant")&&options.contains("lh_debug_conversations"),"bar console exposes recruitment and conversation tools");event.optionSelected("","lh_debug_instant");yes(options.contains("lh_debug_recruit_40"),"instant roster includes every hero");
  event.optionSelected("","lh_debug_recruit_2");yes(LegendRecruitment.recruited(2)&&officers.size()==1&&ships.size()==1,"actual console recruits despite zero officer limit");
  event.optionSelected("","lh_debug_testcast");yes(officers.size()==7&&ships.size()==7,"test cast recruits exactly seven unique captains and ships");event.optionSelected("","lh_debug_testcast");yes(officers.size()==7&&ships.size()==7,"repeat batch does not duplicate captains or ships");yes(!LegendRecruitment.recruited(30)&&HeroGroups.pending(29),"debug recruiting leader preserves unrecruited group partners");
  event.optionSelected("","lh_debug_crows");yes(officers.size()==12&&ships.size()==12&&HeroGroups.allRecruited(41),"Crows debug button recruits five distinct captains and ships");event.optionSelected("","lh_debug_crows");yes(officers.size()==12&&ships.size()==12,"Crows debug recruitment is repeat-safe");
  CaptainConversations.refresh();CaptainConversations log=CaptainConversations.get();for(int a=0;a<3;a++)yes(log.available(a),"opening scenes available for recruited cast");yes(log.listed,"journal registered once");yes(!log.complete(0,1,0),"cannot complete a future scene");
  ConversationDialog talk=new ConversationDialog(0,0);talk.init((InteractionDialogAPI)dialog.proxy);talk.optionSelected("","leave");yes(log.completed[0]==0,"interrupted conversation stays unread");
  talk=new ConversationDialog(0,0);talk.init((InteractionDialogAPI)dialog.proxy);talk.optionSelected("","choice_1");yes(log.completed[0]==0,"choice cannot bypass unread lines");for(int n=0;n<ConversationText.SCENES[0][0].length;n++)talk.optionSelected("","next");yes(options.contains("choice_0")&&options.contains("choice_1"),"scene presents player responses");talk.optionSelected("","choice_1");yes(log.completed[0]==1&&log.choices[0][0]==1,"choice and completion persisted");talk.optionSelected("","choice_0");yes(log.completed[0]==1&&log.choices[0][0]==1,"double selection cannot overwrite transcript");
  for(int a=1;a<3;a++)yes(log.complete(a,0,0),"other arcs start independently");
  ConversationCampaign.record(new HashSet<Integer>(Arrays.asList(2)));CaptainConversations.refresh();yes(!log.available(0),"solo deployment cannot progress pair");
  // Actual campaign engagement callback; disabled partners and duplicate callbacks cannot count.
  FleetMemberAPI rook=member("rook-deployed","lh_red_ledger"),rehn=member("rehn-deployed","lh_black_ledger");
  Mock rm=new Mock(FleetMemberAPI.class),om=new Mock(FleetMemberAPI.class);rm.put("getCaptain",LegendRecruitment.state(2).person);om.put("getCaptain",LegendRecruitment.state(29).person);rook=(FleetMemberAPI)rm.proxy;rehn=(FleetMemberAPI)om.proxy;
  ConversationCampaign listener=new ConversationCampaign();listener.reportPlayerEngagement(result(Arrays.asList(rook,rehn),Arrays.asList(rehn)));yes(log.battles[0]==0,"disabled partner does not count");EngagementResultAPI battle=result(Arrays.asList(rook,rehn),new ArrayList<FleetMemberAPI>());listener.reportPlayerEngagement(battle);listener.reportPlayerEngagement(battle);yes(log.battles[0]==1,"one engagement counts once");CaptainConversations.refresh();yes(log.available(0),"one surviving shared engagement unlocks second scene");
  for(int a=0;a<3;a++){
   if(a!=0){yes(CaptainConversations.debugUnlock(a),"debug skips shared battle gate");}
   yes(log.complete(a,1,a%2),"second scene completes");
   Set<Integer> cast=new HashSet<Integer>();for(int i:ConversationText.CAST[a])cast.add(i);ConversationCampaign.record(cast);CaptainConversations.refresh();yes(!log.available(a),"final scene needs two further engagements");ConversationCampaign.record(cast);CaptainConversations.refresh();yes(log.available(a),"two engagements unlock final scene");yes(log.complete(a,2,1),"final choice saved");yes(!CaptainConversations.debugUnlock(a)&&!log.available(a),"completed arcs cannot retrigger");
  }
  yes(CaptainConversations.get()==log&&CaptainConversations.stage(0)==3,"journal identity and completed stages persist");
  for(int a=0;a<3;a++)for(int n=0;n<3;n++){yes(ConversationText.SCENES[a][n].length>=6,"scene has substantive dialogue");for(String line:ConversationText.SCENES[a][n]){int who=CaptainConversations.speaker(line);yes(who>=0&&who<41&&!CaptainConversations.words(line).isEmpty(),"valid speaker and text");}}
  String callback=ConversationText.lines(0,1)[0];yes(callback.contains("giving me time"),"later scene acknowledges earlier player response");
  com.thoughtworks.xstream.XStream xml=new com.thoughtworks.xstream.XStream(new com.thoughtworks.xstream.io.xml.DomDriver());xml.allowTypes(new Class[]{CaptainConversations.class});
  CaptainConversations restored=(CaptainConversations)xml.fromXML(xml.toXML(log));yes(restored.completed[0]==3&&restored.choices[0][0]==1&&restored.choices[2][2]==1,"save roundtrip preserves stage and choices");
  Global.getSector().getPersistentData().put(CaptainConversations.KEY,restored);yes(CaptainConversations.get()==restored&&CaptainConversations.stage(2)==3,"restored journal resumes without reset");
  // Combat callbacks change after story progress and remain event-specific.
  Mock engine=new Mock(CombatEngineAPI.class);engine.put("getCustomData",new HashMap<String,Object>()).put("getTotalElapsedTime",0f);
  TShip one=new TShip("lh_first_voice",0),two=new TShip("lh_second_voice",0);one.put("getCaptain",LegendRecruitment.state(39).person);two.put("getCaptain",LegendRecruitment.state(40).person);engine.put("getShips",Arrays.asList(one.api(),two.api()));Global.setCombatEngine((CombatEngineAPI)engine.proxy);
  yes(GroupRadio.call(one.api(),39,CaptainChatter.DEPLOY).contains("May I open"),"post-conversation Choir asks consent in combat");
  engine.put("getCustomData",new HashMap<String,Object>());yes(GroupRadio.call(one.api(),39,CaptainChatter.KILL)==null,"conversation exchange cannot fire for unrelated kill event");
  // A setting edge grants once, never on initialization, unchanged saves, or disabled debug.
  float balance=credits.get();LegendLunaSettings creditControl=new LegendLunaSettings(Boolean.FALSE);
  yes(credits.get()==balance,"creating menu listener does not grant credits");
  yes(!creditControl.creditAction(Boolean.FALSE)&&credits.get()==balance,"unchanged settings save does nothing");
  yes(creditControl.creditAction(Boolean.TRUE)&&credits.get()==balance+1000000f,"explicit button change grants exactly one million");
  yes(!creditControl.creditAction(Boolean.TRUE)&&credits.get()==balance+1000000f,"repeated save cannot duplicate grant");
  yes(creditControl.creditAction(Boolean.FALSE)&&credits.get()==balance+2000000f,"button is repeatable in either direction");
  config.put("debugMode",false);yes(!creditControl.creditAction(Boolean.TRUE)&&credits.get()==balance+2000000f,"disabled debug rejects credit action");
  config.put("debugMode",true);yes(!creditControl.creditAction(Boolean.TRUE),"re-enabling debug does not replay denied action");
  Global.setSector(null);yes(!creditControl.creditAction(Boolean.FALSE)&&credits.get()==balance+2000000f,"main-menu changes cannot grant credits");Global.setSector((SectorAPI)sector.proxy);
  yes(!creditControl.creditAction(Boolean.FALSE),"loading campaign cannot replay main-menu action");
  // Live bar visibility and removal preserve normal offers and expiry.
  final Mem memory=new Mem();memory.map.put(LegendDebugBarEvent.CACHE,new ArrayList<String>(Arrays.asList("unrelated",LegendReturnBarEvent.ID,LegendDebugBarEvent.ID)));
  Mock market=new Mock(MarketAPI.class);market.put("getMemoryWithoutUpdate",memory.proxy);yes(event.shouldShowAtMarket((MarketAPI)market.proxy),"debug console available in ordinary bars when enabled");
  config.put("debugMode",false);LegendDebugBarEvent.ensureMarket((MarketAPI)market.proxy);List<?> ids=(List<?>)memory.map.get(LegendDebugBarEvent.CACHE);yes(!ids.contains(LegendDebugBarEvent.ID)&&ids.contains("unrelated")&&ids.contains(LegendReturnBarEvent.ID),"switching off removes debug without harming normal events");yes(!event.shouldShowAtMarket((MarketAPI)market.proxy),"bar visibility immediately follows switch");event.optionSelected("","lh_debug_recruit_0");yes(!LegendRecruitment.recruited(0),"stale debug menu cannot recruit when disabled");yes(!CaptainConversations.debugUnlock(0),"debug conversation controls also gated");
  System.out.println("PASS: "+checks+" conversation/debug assertions: recruitment, uniqueness, stage gates, UI choices, transcripts, shared battles and live bar visibility.");
 }
}
