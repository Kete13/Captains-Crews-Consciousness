package legendaryhulls;
import java.util.*;
import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.characters.FullName;
import com.fs.starfarer.api.characters.FullName.Gender;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import kete.fo.Plugin;
/**
 * The Ninth Throne arc: Valeria and Aurelian, their first mates Jill and Jack, and the reunion that joins them.
 * Design: documentation/design/ninth_throne_jack_and_jill.md. Stage 4 (the joint Invictus) is separate work.
 */
public final class NinthThroneCaptains implements EveryFrameScript {
 public static final int VALERIA=47,AURELIAN=48;
 public static final String KEY="ccc_ninth_throne_v1";
 /** Each captain's independent chance to appear at one eligible market in one month. */
 public static final float MARKET_CHANCE=0.2f;
 /** Markets at or below this stability qualify, as do pirate-owned markets. */
 public static final float MAX_STABILITY=4f;
 public static final String JILL_ID="nc_ninth_jill",JACK_ID="nc_ninth_jack";

 /** Persistent arc state. Fields only ever change from false to true. */
 public static class Memo {public boolean jillJoined,jackJoined,reunionDone;}
 public static Memo memo(){
  Map<String,Object> data=Global.getSector().getPersistentData();Object value=data.get(KEY);
  if(!(value instanceof Memo)){value=new Memo();data.put(KEY,value);}
  return (Memo)value;
 }
 public static boolean is(int i){return i==VALERIA||i==AURELIAN;}
 public static int partner(int i){return i==VALERIA?AURELIAN:VALERIA;}

 // ---- recruitment ------------------------------------------------------------------------------------------------------
 /** Pure rule for recruitment markets: pirate-owned, or stability at or below the threshold. */
 public static boolean eligibleMarket(String factionId,float stability,boolean hidden){
  return !hidden&&("pirates".equals(factionId)||stability<=MAX_STABILITY);
 }
 public static boolean eligibleMarket(MarketAPI m){
  return m!=null&&m.getPrimaryEntity()!=null&&eligibleMarket(m.getFactionId(),m.getStabilityValue(),m.isHidden());
 }
 /** Seeded per market, month and captain, so re-entering or reloading never rerolls. */
 public static boolean rolls(String marketId,long monthBucket,int captain){
  long seed=(marketId==null?0L:marketId.hashCode())*7919L+monthBucket*104729L+captain*15485863L;
  return new Random(seed).nextFloat()<MARKET_CHANCE;
 }
 /** Still waiting to be offered: not yet accepted, recruited, closed or on a pause. */
 public static boolean offerable(int i){
  LegendState s=LegendRecruitment.state(i);
  return s.phase==LegendState.AVAILABLE&&!s.betrayed&&!LegendRecruitment.locked(i);
 }

 // ---- presence ---------------------------------------------------------------------------------------------------------
 /** In the player's service: serving as an officer, or away on an upgrade refit. */
 static boolean present(int captain){return HeroUpgrades.serving(captain)!=null||HeroUpgrades.away(captain);}
 /** Pure rule for stage 3 and later: every party is present, both have finished stage 2 and the reunion has happened. */
 public static boolean sharedStageAllowed(int completedStage,boolean reunionDone,boolean valeriaPresent,boolean aurelianPresent,
   boolean jillPresent,boolean jackPresent,int valeriaStage,int aurelianStage){
  if(completedStage<2)return true;
  return reunionDone&&valeriaPresent&&aurelianPresent&&jillPresent&&jackPresent&&valeriaStage>=2&&aurelianStage>=2;
 }
 /** Upgrade gate used by HeroUpgrades. Stage 2 is standard; later stages follow the shared rule. */
 public static boolean prerequisites(int captain,int completedStage){
  if(!is(captain)||completedStage<2)return true;
  return sharedStageAllowed(completedStage,memo().reunionDone,present(VALERIA),present(AURELIAN),
   crew(VALERIA)!=null,crew(AURELIAN)!=null,HeroUpgrades.completed(VALERIA),HeroUpgrades.completed(AURELIAN));
 }

 // ---- Jill and Jack ----------------------------------------------------------------------------------------------------
 public static String crewId(int captain){return captain==VALERIA?JILL_ID:JACK_ID;}
 public static String crewName(int captain){return captain==VALERIA?"Jill":"Jack";}
 public static String crewPortrait(int captain){return captain==VALERIA?"graphics/portraits/ninth_throne_jill_first_mate.png":"graphics/portraits/ninth_throne_jack_first_mate.png";}
 public static kete.fo.Role crewRole(int captain){return captain==VALERIA?kete.fo.Role.GUNNERY:kete.fo.Role.EXECUTIVE;}
 static boolean joined(int captain){Memo m=memo();return captain==VALERIA?m.jillJoined:m.jackJoined;}
 static void markJoined(int captain){Memo m=memo();if(captain==VALERIA)m.jillJoined=true;else m.jackJoined=true;}
 /** The first mate's Command Crew record, or null when they are not on the roster. */
 public static Plugin.Officer crew(int captain){
  if(Plugin.state()==null)return null;String id=crewId(captain);
  for(Plugin.Officer o:Plugin.state().roster)if(o.person!=null&&id.equals(o.person.getId()))return o;
  return null;
 }
 static Plugin.Officer createCrew(int captain){
  Plugin.Officer o=new Plugin.Officer();boolean jill=captain==VALERIA;
  o.person=Global.getFactory().createPerson();o.person.setId(crewId(captain));
  o.person.setName(new FullName(crewName(captain),"",jill?Gender.FEMALE:Gender.MALE));
  o.person.setFaction("independent");o.person.setPortraitSprite(crewPortrait(captain));
  o.person.setPersonality(jill?"aggressive":"steady");o.person.getStats().setLevel(1);
  o.role=crewRole(captain);o.background="pirates";o.source="Recruited with "+CaptainRoster.NAMES[captain];
  o.story=jill?"Valeria's first mate, a pirate veteran with a gold-toothed grin who has been quietly running the Red Viper's ship for longer than Valeria admits."
   :"Aurelian's first mate, a weathered pirate veteran with a dry sense of humour who keeps the Black Baron's plans working in practice.";
  return o;
 }
 /** Adds the first mate once, after their captain's first upgrade. Places them on the captain's ship when possible. */
 public static boolean joinCrew(int captain){
  if(!is(captain)||Plugin.state()==null||joined(captain))return false;
  if(crew(captain)!=null){markJoined(captain);return false;}
  try{Global.getSettings().loadTexture(crewPortrait(captain));}catch(java.io.IOException ex){Global.getLogger(NinthThroneCaptains.class).warn("Missing first-mate portrait "+crewPortrait(captain),ex);}
  Plugin.Officer o=createCrew(captain);
  Plugin.state().roster.add(o);kete.fo.CrewHistory.recruited(o);markJoined(captain);
  FleetMemberAPI home=null;
  for(FleetMemberAPI ship:Plugin.members())if(CaptainRoster.index(ship.getCaptain())==captain&&Plugin.validateAssignment(o,ship)==null){home=ship;break;}
  if(home!=null)Plugin.assign(o,home);else Plugin.sync(true);
  String msg=crewName(captain)+", "+CaptainRoster.NAMES[captain]+"'s first mate, joined as a Command Crew member ("+o.role.title+")."
   +(home==null?" Available in reserve through Intel > Command Crew.":" Assigned to "+home.getShipName()+".");
  try{Global.getSector().getCampaignUI().addMessage(msg);}catch(RuntimeException ignored){}
  return true;
 }
 /** Called when an upgraded ship is collected. */
 public static void collected(int captain,int stage){if(is(captain)&&stage>=2)joinCrew(captain);}

 // ---- reunion ----------------------------------------------------------------------------------------------------------
 /** Pure rule: the reunion can begin once both captains and both first mates are in the fleet. */
 public static boolean reunionReady(boolean done,boolean valeriaServing,boolean aurelianServing,boolean jillPresent,boolean jackPresent){
  return !done&&valeriaServing&&aurelianServing&&jillPresent&&jackPresent;
 }
 static boolean reunionReady(){
  return reunionReady(memo().reunionDone,HeroUpgrades.serving(VALERIA)!=null,HeroUpgrades.serving(AURELIAN)!=null,crew(VALERIA)!=null,crew(AURELIAN)!=null);
 }
 public static void completeReunion(){memo().reunionDone=true;}

 // ---- driver -----------------------------------------------------------------------------------------------------------
 public static void install(){
  Global.getSector().removeTransientScriptsOfClass(NinthThroneCaptains.class);
  Global.getSector().addTransientScript(new NinthThroneCaptains());
  // Textures are per session; first mates may already be on the roster from an earlier session.
  for(int captain:new int[]{VALERIA,AURELIAN})
   try{Global.getSettings().loadTexture(crewPortrait(captain));}catch(java.io.IOException ex){Global.getLogger(NinthThroneCaptains.class).warn("Missing first-mate portrait "+crewPortrait(captain),ex);}
  NinthThroneBarEvent.refresh();
 }
 private float elapsed=1f;
 public boolean isDone(){return false;}
 public boolean runWhilePaused(){return false;}
 public void advance(float amount){
  CampaignFleetAPI player=Global.getSector().getPlayerFleet();if(player==null)return;
  elapsed+=Global.getSector().getClock().convertToDays(amount);
  if(elapsed>=1f){elapsed=0f;
   // Catch-up: a first mate whose captain finished stage 2 while Command Crew was unavailable.
   for(int captain:new int[]{VALERIA,AURELIAN})if(!joined(captain)&&LegendRecruitment.recruited(captain)&&HeroUpgrades.completed(captain)>=2)joinCrew(captain);
  }
  if(!reunionReady())return;
  if(player.getBattle()!=null||Global.getSector().getCampaignUI().isShowingDialog()||Global.getSector().getCampaignUI().getCurrentCoreTab()!=null
   ||Global.getSector().getCampaignUI().isShowingMenu())return;
  Global.getSector().getCampaignUI().showInteractionDialog(new NinthThroneReunionDialog(),player);
 }
}
