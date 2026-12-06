package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.listeners.*;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.fleet.*;
import java.util.*;
/** Persistent per-ship rolls per completed activity, shared by overlapping salvage callbacks. */
public class Events extends BaseCampaignEventListener implements SurveyPlanetListener,DiscoverEntityListener,ShowLootListener,ExtraSalvageShownListener,CargoGainedListener {
 public Events(){super(false);}
 public void reportEncounterLootGenerated(FleetEncounterContextPlugin context,CargoAPI loot){
 try{try{AiRecovery.onLoot(context,loot);}catch(RuntimeException e){Global.getLogger(Events.class).warn("Personality recovery failed",e);}
 }catch(Throwable lhFail){Safe.fail("Events.reportEncounterLootGenerated:11",lhFail);}
}
 public void reportShownInteractionDialog(InteractionDialogAPI dialog){
 try{RecruitmentVisits.onDialog(dialog);
 }catch(Throwable lhFail){Safe.fail("Events.reportShownInteractionDialog:12",lhFail);}
}
 private static String key(BattleAPI battle){return Long.toString(battle.getSeed());}
 public void reportPlayerEngagement(EngagementResultAPI result){
 try{RecruitmentData.state().battleEngagements++;Safe.run("CrewHistory.battle",()->CrewHistory.battle(result));
  EventDebug.message("Battle engagement callback: "+(result.didPlayerWin()?"victory":"defeat")+". Checking survival traits.");Plugin.state().pursuitShips.clear();Safe.run("Events.escapeTraits",()->escapeTraits(result));if(!result.didPlayerWin()||result.getBattle()==null){EventDebug.message("Battle advancement/recruitment: skipped; requires victory and a campaign battle.");return;}
  BattleAPI battle=result.getBattle();String key=key(battle);List<String> ids=Plugin.state().battleSurvivors.get(key);if(ids==null){ids=new ArrayList<String>();Plugin.state().battleSurvivors.put(key,ids);}
  EngagementResultForFleetAPI winner=result.getWinnerResult();for(DeployedFleetMemberAPI d:deployed(winner)){FleetMemberAPI m=d.getMember();if(m==null||Plugin.member(m.getId())==null||winner.getDestroyed().contains(m)||winner.getDisabled().contains(m)||!Plugin.captain(m)||m.getMinCrew()<=0)continue;if(!ids.contains(m.getId()))ids.add(m.getId());}
  EventDebug.message("Battle engagement: "+ids.size()+" eligible deployed survivors recorded.");
 
 }catch(Throwable lhFail){Safe.fail("Events.reportPlayerEngagement:14",lhFail);}
}
 /** The ships a side deployed. The game can return null for this list (other mods' or unusual engagements), which crashed the battle dialog. */
 static List<DeployedFleetMemberAPI> deployed(EngagementResultForFleetAPI side){List<DeployedFleetMemberAPI> l=side==null?null:side.getAllEverDeployedCopy();return l==null?new ArrayList<DeployedFleetMemberAPI>():l;}
 static void escapeTraits(EngagementResultAPI result){if(result.getBattle()==null){EventDebug.message("Escape Artist: no campaign battle; skipped.");return;}Plugin.State state=Plugin.state();EngagementResultForFleetAPI player=result.didPlayerWin()?result.getWinnerResult():result.getLoserResult();if(player==null)return;int eligible=0;for(DeployedFleetMemberAPI deployed:deployed(player)){FleetMemberAPI member=deployed.getMember();if(member==null||Plugin.member(member.getId())==null||!state.escapeDangerShips.contains(member.getId())||player.getDestroyed().contains(member)||player.getDisabled().contains(member))continue;for(Plugin.Officer o:Plugin.active(member)){eligible++;if(!state.recruitmentEvents.add("escape-danger-trait:"+key(result.getBattle())+":"+member.getId()+":"+o.person.getId())){EventDebug.message("Escape Artist / "+o.person.getNameString()+": skipped duplicate battle roll.");continue;}float roll=new Random(rollSeed(state.recruitmentSeed,"escape-trait:"+key(result.getBattle())+":"+o.person.getId())).nextFloat();EventDebug.roll("Escape Artist",o.person.getNameString()+" aboard "+member.getShipName(),roll,.0625f);if(roll<.0625f)Trait.grant(o,Trait.ESCAPE_ARTIST);}}EventDebug.message("Escape Artist: "+eligible+" active officers survived recorded overload/flameout; disabled/destroyed ships excluded.");state.escapeDangerShips.clear();}
 public void reportBattleFinished(CampaignFleetAPI primaryWinner,BattleAPI battle){
 try{RecruitmentData.state().battleFinished++;Safe.run("CrewHistory.battleFinished",()->CrewHistory.battleFinished(primaryWinner,battle));
  EventDebug.message("Battle finished callback received.");if(battle==null){EventDebug.message("Battle: skipped; no campaign battle.");return;}Plugin.State s=Plugin.state();s.escapeDangerShips.clear();s.pursuitShips.clear();String key=key(battle);List<String> survivors=s.battleSurvivors.remove(key);Set<String> damaged=new HashSet<String>(s.damagedShips);s.damagedShips.clear();
  if(!battle.isPlayerInvolvedAtStart()||primaryWinner==null||!battle.wasFleetVictorious(Global.getSector().getPlayerFleet(),primaryWinner)||survivors==null||survivors.isEmpty()){RecruitmentData.state().battleRejected++;EventDebug.message("Battle "+key+": advancement/recruitment skipped; no eligible victorious deployed survivors or player not involved.");return;}if(!s.processedBattles.add(key)){EventDebug.message("Battle "+key+": duplicate finished callback skipped.");return;}EventDebug.message("Battle "+key+": checking "+survivors.size()+" eligible surviving ships.");
  int damageEligible=0;for(String id:survivors)if(damaged.contains(id))for(Plugin.Officer o:Plugin.active(Plugin.member(id))){damageEligible++;float roll=new Random(rollSeed(s.recruitmentSeed,"damage-trait:"+key+":"+o.person.getId())).nextFloat();EventDebug.roll("Damage Control Veteran",o.person.getNameString(),roll,.0625f);if(roll<.0625f)Trait.grant(o,Trait.DAMAGE_VETERAN);}EventDebug.message("Damage Control Veteran: "+damageEligible+" active officers on survivors that reached 35% hull or lower.");s.damagedShips.clear();
  attempt("battle:"+key,"battle",null,survivors);
 
 }catch(Throwable lhFail){Safe.fail("Events.reportBattleFinished:23",lhFail);}
}
 public void reportPlayerSurveyedPlanet(PlanetAPI planet){
 try{EventDebug.message("Survey callback: "+EventDebug.entity(planet));if(planet!=null)attempt("survey:"+planet.getId(),"survey",planet.getName(),null);
 }catch(Throwable lhFail){Safe.fail("Events.reportPlayerSurveyedPlanet:29",lhFail);}
}
 public void reportEntityDiscovered(SectorEntityToken entity){
 try{
  EventDebug.message("Discovery callback: "+EventDebug.entity(entity));if(!appropriate(entity)||entity instanceof PlanetAPI){EventDebug.message("Discovery skipped: fleet, inhabited market, invalid target or planet (planets use survey checks).");return;}
  if(!entity.hasDiscoveryXP()&&!entity.hasSalvageXP()&&!entity.hasTag("salvageable")){EventDebug.message("Discovery skipped: target has no discovery/salvage rewards or salvageable tag.");return;}
  attempt("discover:"+entity.getId(),"exploration",entity.getName(),null);
 
 }catch(Throwable lhFail){Safe.fail("Events.reportEntityDiscovered:30",lhFail);}
}
 static boolean appropriate(SectorEntityToken entity){return entity!=null&&entity.getId()!=null&&!(entity instanceof CampaignFleetAPI)&&(entity.getMarket()==null||entity.getMarket().isPlanetConditionMarketOnly());}
 private void salvage(SectorEntityToken entity){EventDebug.message("Salvage target: "+EventDebug.entity(entity));if(appropriate(entity))attempt("salvage:"+entity.getId(),"salvage",entity.getName(),null);else EventDebug.message("Salvage skipped: invalid target, fleet or inhabited market.");}
 public void reportAboutToShowLootToPlayer(CargoAPI loot,InteractionDialogAPI dialog){
 try{EventDebug.message("Loot callback: "+(loot==null?"no loot":loot.isEmpty()?"empty loot":"non-empty loot")+"; dialog "+(dialog==null?"absent":"present"));if(loot!=null&&!loot.isEmpty()&&dialog!=null)salvage(dialog.getInteractionTarget());else EventDebug.message("Salvage checks skipped: loot must be non-empty and interaction dialog present.");
 }catch(Throwable lhFail){Safe.fail("Events.reportAboutToShowLootToPlayer:37",lhFail);}
}
 public void reportExtraSalvageShown(SectorEntityToken entity){
 try{EventDebug.message("Extra salvage callback received.");salvage(entity);
 }catch(Throwable lhFail){Safe.fail("Events.reportExtraSalvageShown:38",lhFail);}
}
 public void reportSpecialCargoGainedFromRecoveredDerelict(CargoAPI loot,InteractionDialogAPI dialog){
 try{EventDebug.message("Recovered derelict cargo callback received.");reportAboutToShowLootToPlayer(loot,dialog);
 }catch(Throwable lhFail){Safe.fail("Events.reportSpecialCargoGainedFromRecoveredDerelict:39",lhFail);}
}
 static long rollSeed(long seed,String key){long hash=0xcbf29ce484222325L;for(int i=0;i<key.length();i++){hash^=key.charAt(i);hash*=0x100000001b3L;}return seed^hash;}
 static boolean claim(Plugin.State state,String key){return state.recruitmentEvents.add(key);}
 void attempt(String key,String activity,String place,List<String> sourceIds){
  RecruitmentData.Counter metrics=RecruitmentData.counter(activity);metrics.callbacks++;Plugin.State s=Plugin.state();EventDebug.message("Activity check: "+activity+" ["+key+"]"+(place==null?"":" at "+place));if(!claim(s,key)){metrics.duplicates++;EventDebug.message("Activity skipped: already processed; no recruitment, advancement or special-event rerolls.");return;}
  metrics.claimed++;CrewHistory.activity(key,activity,place,sourceIds);Progression.advance(key,activity,sourceIds);
  OfficerEvents.attempt(key,activity,sourceIds);
  ActivityRecruitment.attempt(key,activity,place,sourceIds);
 }
}
