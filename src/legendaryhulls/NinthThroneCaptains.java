package legendaryhulls;
import kete.fo.Safe;
import java.util.*;
import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.characters.MutableCharacterStatsAPI;
import com.fs.starfarer.api.characters.OfficerDataAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.characters.FullName;
import com.fs.starfarer.api.characters.FullName.Gender;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import kete.fo.Plugin;
/**
 * The Ninth Throne arc: Valeria and Aurelian, their first mates Jill and Jack, and the reunion that joins them.
 * Design: documentation/design/ninth_throne_jack_and_jill.md.
 *
 * Stage 4: confirming the Invictus handover sends Valeria (her upgrade record) and Aurelian away together; Jill and Jack
 * leave Command Crew and take the Retribution and Onslaught as hero captains. On collection, the combined captain, The Ninth
 * Throne, returns in Valeria's place. Valeria and Aurelian are then "merged": still recorded as recruited, but they no
 * longer count for slots, the limit or departures, and cannot be rehired.
 */
public final class NinthThroneCaptains implements EveryFrameScript {
 public static final int VALERIA=47,AURELIAN=48,THRONE=49,JILL=50,JACK=51;
 public static final int FINAL_STAGE=4;
 public static final String KEY="ccc_ninth_throne_v1";
 /** Each captain's independent chance to appear at one eligible market in one month. */
 public static final float MARKET_CHANCE=0.2f;
 /** Markets at or below this stability qualify, as do pirate-owned markets. */
 public static final float MAX_STABILITY=4f;
 public static final String JILL_ID="nc_ninth_jill",JACK_ID="nc_ninth_jack";
 /** The Ninth Throne carries two signature skills, one per crest; the roster records the first. */
 public static final String THRONE_SECOND_SKILL="lh_sig_throne_endures";

 /** Persistent arc state. Fields only ever change from false to true. */
 public static class Memo {public boolean jillJoined,jackJoined,reunionDone,handoverDone,aurelianMerged,valeriaMerged,throneTrained;
  /** Story scenes waiting for a free moment (NinthThroneScenes). Null in saves from before scenes existed. */
  public List<String> scenes;}
 public static Memo memo(){
  Map<String,Object> data=Global.getSector().getPersistentData();Object value=data.get(KEY);
  if(!(value instanceof Memo)){value=new Memo();data.put(KEY,value);}
  return (Memo)value;
 }
  /** Aurelian starts cautious and settles to steady once his first upgrade is done. Applied once, so saves already past it are moved over and a later change sticks. */
 public static void settleAurelian(){
  try{
   if(HeroUpgrades.completed(AURELIAN)<2)return;
   PersonAPI p=LegendRecruitment.state(AURELIAN).person;
   if(p==null||p.hasTag(AURELIAN_STEADY_TAG))return;
   p.setPersonality("steady");p.addTag(AURELIAN_STEADY_TAG);
  }catch(RuntimeException ex){Safe.fail("NinthThroneCaptains.settleAurelian",ex);}
 }
 private static final String AURELIAN_STEADY_TAG="lh_aurelian_steady";
 public static boolean is(int i){return i==VALERIA||i==AURELIAN;}
 public static int partner(int i){return i==VALERIA?AURELIAN:VALERIA;}
 /** Every roster captain of the arc, including the stage 4 captains. None of them appear in the general hero offer. */
 public static boolean isArc(int i){return i>=VALERIA&&i<=JACK;}
 /** Valeria and Aurelian after joining the combined captain. */
 public static boolean merged(int i){
  try{if(Global.getSector()==null||!(i==VALERIA||i==AURELIAN))return false;Memo m=memo();return i==VALERIA?m.valeriaMerged:m.aurelianMerged;}
  catch(RuntimeException ex){return false;}
 }
 /** Pure rule: once handed over, the Retribution belongs to Jill and the Onslaught to Jack. */
 public static int successorIndex(String hull,boolean handoverDone){
  if(!handoverDone)return -1;String id=NinthThroneShips.normalise(hull);
  if("ccc_nt_valeria_retribution".equals(id))return JILL;
  if("ccc_nt_aurelian_onslaught".equals(id))return JACK;
  return -1;
 }
 /** Live ownership override used by HeroCampaign.heroIndex. Safe without a sector (tests, title screen). */
 public static int successor(String hull){
  try{if(Global.getSector()==null||Global.getSector().getPersistentData()==null)return -1;return successorIndex(hull,memo().handoverDone);}
  catch(RuntimeException ex){return -1;}
 }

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
 /** Pure rule for stage 3 and later: every party is present, both partners have reached the current stage and the reunion has happened. */
 public static boolean sharedStageAllowed(int completedStage,boolean reunionDone,boolean valeriaPresent,boolean aurelianPresent,
   boolean jillPresent,boolean jackPresent,int valeriaStage,int aurelianStage){
  if(completedStage<2)return true;
  return reunionDone&&valeriaPresent&&aurelianPresent&&jillPresent&&jackPresent&&valeriaStage>=completedStage&&aurelianStage>=completedStage;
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
  NinthThroneScenes.queue(captain==VALERIA?NinthThroneScenes.ARRIVAL_JILL:NinthThroneScenes.ARRIVAL_JACK);
  String msg=crewName(captain)+", "+CaptainRoster.NAMES[captain]+"'s first mate, joined as a Command Crew member ("+o.role.title+")."
   +(home==null?" Available in reserve through Intel > Command Crew.":" Assigned to "+home.getShipName()+".");
  try{Global.getSector().getCampaignUI().addMessage(msg);}catch(RuntimeException ignored){}
  return true;
 }
 /** Called when an upgraded ship is collected. */
 public static void collected(int captain,int stage){
  if(!is(captain))return;
  if(stage==2)joinCrew(captain);
  if(captain==VALERIA&&stage==FINAL_STAGE)crowned();
 }

 // ---- stage 4 ------------------------------------------------------------------------------------------------------------
 public static boolean finalStage(int captain,int stage){return captain==VALERIA&&stage==FINAL_STAGE;}
 /** Pure rule for the final handover: Aurelian serving, both first mates in Command Crew. Returns a refusal or null. */
 public static String handoverRefusal(boolean aurelianServing,boolean jillPresent,boolean jackPresent){
  if(!aurelianServing)return "Aurelian must be serving in your fleet. The Ninth Throne is crowned with both of them aboard.";
  if(!jillPresent||!jackPresent)return "Jill and Jack must both be in your Command Crew to take over the Queen's and King's ships.";
  return null;
 }
 /** Checked by HeroUpgrades.handover before anything moves. */
 public static String handoverBlocked(int captain,int stage){
  if(!finalStage(captain,stage))return null;
  return handoverRefusal(HeroUpgrades.serving(AURELIAN)!=null,crew(VALERIA)!=null,crew(AURELIAN)!=null);
 }
 /** Runs after Valeria's Invictus handover succeeded: Aurelian goes with her, Jill and Jack take their ships. */
 public static void finalHandover(int captain,int stage){
  if(!finalStage(captain,stage))return;
  CampaignFleetAPI player=Global.getSector().getPlayerFleet();if(player==null)return;
  Memo m=memo();m.handoverDone=true;
  // Aurelian leaves with Valeria. His record stays recruited but merged, so his slot and departure checks stop.
  PersonAPI aurelian=LegendRecruitment.state(AURELIAN).person;
  if(aurelian!=null){
   for(FleetMemberAPI ship:player.getFleetData().getMembersListCopy())if(ship.getCaptain()==aurelian){ship.setCaptain(null);CaptainTransfer.update(ship);}
   if(player.getFleetData().getOfficerData(aurelian)!=null)player.getFleetData().removeOfficer(aurelian);
   aurelian.setFleet(null);
  }
  m.aurelianMerged=true;
  promote(JILL,VALERIA,player);promote(JACK,AURELIAN,player);
  LegendRecruitment.syncLimit();Plugin.sync(true);
  message("Valeria and Aurelian have left together aboard the Invictus. Jill now commands the Scarlet Regnant and Jack the Iron Majesty.");
  NinthThroneScenes.queue(NinthThroneScenes.HANDOVER);
 }
 /** A first mate leaves Command Crew and joins as a hero captain. Ignores the notable captain limit. */
 static void promote(int successor,int captain,CampaignFleetAPI player){
  Plugin.Officer mate=crew(captain);
  if(mate!=null&&Plugin.state()!=null){
   String ship=successor==JILL?"Scarlet Regnant":"Iron Majesty";
   kete.fo.CaptainCrew.leaveRoster(mate,"Promoted to captain","Left Command Crew to command the "+ship+".","promote");
  }
  LegendState s=LegendRecruitment.state(successor);
  if(s.phase==LegendState.RECRUITED)return;
  PersonAPI person=LegendRecruitment.person(successor);
  s.phase=LegendState.RECRUITED;s.known=true;s.departed=false;s.betrayed=false;
  if(player.getFleetData().getOfficerData(person)==null)player.getFleetData().addOfficer(person);
  person.setFleet(player);
  assignToShip(successor,person,player);
 }
 /** Puts a stage 4 captain on their ship when it is in the fleet and has no captain. */
 static boolean assignToShip(int i,PersonAPI person,CampaignFleetAPI player){
  for(FleetMemberAPI ship:player.getFleetData().getMembersListCopy())if(ship.getCaptain()==person)return true;
  for(FleetMemberAPI ship:player.getFleetData().getMembersListCopy())
   if(HeroCampaign.heroIndex(ship.getHullSpec().getHullId())==i&&(ship.getCaptain()==null||ship.getCaptain().isDefault())){ship.setCaptain(person);CaptainTransfer.update(ship);return true;}
  return false;
 }
 /** Pure rule: the combined captain inherits the stronger partner's training when it exceeds its own starting level. Ties go to Valeria. */
 public static int trainingSource(int valeriaLevel,int aurelianLevel,int throneStartingLevel){
  int best=Math.max(valeriaLevel,aurelianLevel);if(best<=throneStartingLevel)return -1;
  return valeriaLevel>=aurelianLevel?VALERIA:AURELIAN;
 }
 static void train(PersonAPI throne){
  Memo m=memo();if(m.throneTrained)return;m.throneTrained=true;
  PersonAPI v=LegendRecruitment.state(VALERIA).person,a=LegendRecruitment.state(AURELIAN).person;
  int source=trainingSource(v==null?0:v.getStats().getLevel(),a==null?0:a.getStats().getLevel(),throne.getStats().getLevel());
  if(source<0)return;
  PersonAPI from=source==VALERIA?v:a;MutableCharacterStatsAPI to=throne.getStats();
  for(MutableCharacterStatsAPI.SkillLevelAPI skill:to.getSkillsCopy())if(!skill.getSkill().getId().startsWith("lh_sig_"))to.setSkillLevel(skill.getSkill().getId(),0f);
  for(MutableCharacterStatsAPI.SkillLevelAPI skill:from.getStats().getSkillsCopy()){
   String id=skill.getSkill().getId();if(id.startsWith("lh_sig_")||skill.getLevel()<=0f)continue;
   to.setSkillLevel(id,skill.getLevel());
  }
  to.setLevel(from.getStats().getLevel());to.setXP(from.getStats().getXP());to.setPoints(0);
  throne.setPersonality(CaptainRoster.PERSONALITY[THRONE]);
 }
 /** Called by HeroUpgrades.collect before the final return: the combined captain takes Valeria's place in the record. */
 public static OfficerDataAPI combinedOfficer(CampaignFleetAPI player){
  if(player==null)return null;
  PersonAPI throne=LegendRecruitment.person(THRONE);train(throne);ensureSecondSignature(throne);
  if(player.getFleetData().getOfficerData(throne)==null)player.getFleetData().addOfficer(throne);
  return player.getFleetData().getOfficerData(throne);
 }
 static void crowned(){
  Memo m=memo();m.valeriaMerged=true;
  LegendState s=LegendRecruitment.state(THRONE);s.phase=LegendState.RECRUITED;s.known=true;s.departed=false;
  if(s.person==null)s.person=LegendRecruitment.person(THRONE);
  LegendRecruitment.syncLimit();Plugin.sync(true);
  message("The Ninth Throne has taken command of the Invictus. Valeria and Aurelian now serve as one captain.");
  NinthThroneScenes.queue(NinthThroneScenes.CROWNING);
 }
 /** Adds The Throne Does Not Fall alongside the roster signature; idempotent, also run daily for older states. */
 static void ensureSecondSignature(PersonAPI throne){
  if(throne!=null&&throne.getStats().getSkillLevel(THRONE_SECOND_SKILL)<1f)throne.getStats().setSkillLevel(THRONE_SECOND_SKILL,1f);
 }
 static void message(String text){try{Global.getSector().getCampaignUI().addMessage(text);}catch(RuntimeException ignored){}}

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
 try{
  CampaignFleetAPI player=Global.getSector().getPlayerFleet();if(player==null)return;
  elapsed+=Global.getSector().getClock().convertToDays(amount);
  if(elapsed>=1f){elapsed=0f;
   // Catch-up: a first mate whose captain finished stage 2 while Command Crew was unavailable.
   for(int captain:new int[]{VALERIA,AURELIAN})if(!joined(captain)&&LegendRecruitment.recruited(captain)&&HeroUpgrades.completed(captain)>=2&&!memo().handoverDone)joinCrew(captain);
   // Stage 4 captains whose ship was away or lost take command when it is back in the fleet.
   if(LegendRecruitment.recruited(THRONE))ensureSecondSignature(LegendRecruitment.state(THRONE).person);
   if(memo().handoverDone)for(int i:new int[]{JILL,JACK}){
    PersonAPI p=LegendRecruitment.state(i).person;
    if(LegendRecruitment.recruited(i)&&p!=null&&player.getFleetData().getOfficerData(p)!=null)assignToShip(i,p,player);
   }
  }
  String scene=NinthThroneScenes.next();boolean reunion=reunionReady();
  if(scene==null&&!reunion)return;
  if(player.getBattle()!=null||Global.getSector().getCampaignUI().isShowingDialog()||Global.getSector().getCampaignUI().getCurrentCoreTab()!=null
   ||Global.getSector().getCampaignUI().isShowingMenu())return;
  // Queued scenes first, so a first mate's arrival plays before the reunion it unlocks.
  if(scene!=null)Global.getSector().getCampaignUI().showInteractionDialog(new NinthThroneScenes.SceneDialog(scene),player);
  else Global.getSector().getCampaignUI().showInteractionDialog(new NinthThroneReunionDialog(),player);
 
 }catch(Throwable lhFail){Safe.fail("NinthThroneCaptains.advance:263",lhFail);}
}
}
