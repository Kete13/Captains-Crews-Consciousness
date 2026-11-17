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
 private static String key(BattleAPI battle){return Long.toString(battle.getSeed());}
 public void reportPlayerEngagement(EngagementResultAPI result){CrewHistory.battle(result);
  EventDebug.message("Battle engagement callback: "+(result.didPlayerWin()?"victory":"defeat")+". Checking survival traits.");Plugin.state().pursuitShips.clear();escapeTraits(result);if(!result.didPlayerWin()||result.getBattle()==null){EventDebug.message("Battle advancement/recruitment: skipped; requires victory and a campaign battle.");return;}
  BattleAPI battle=result.getBattle();String key=key(battle);List<String> ids=Plugin.state().battleSurvivors.get(key);if(ids==null){ids=new ArrayList<String>();Plugin.state().battleSurvivors.put(key,ids);}
  EngagementResultForFleetAPI winner=result.getWinnerResult();for(DeployedFleetMemberAPI d:winner.getAllEverDeployedCopy()){FleetMemberAPI m=d.getMember();if(m==null||Plugin.member(m.getId())==null||winner.getDestroyed().contains(m)||winner.getDisabled().contains(m)||!Plugin.captain(m)||m.getMinCrew()<=0)continue;if(!ids.contains(m.getId()))ids.add(m.getId());}
  EventDebug.message("Battle engagement: "+ids.size()+" eligible deployed survivors recorded.");
 }
 static void escapeTraits(EngagementResultAPI result){if(result.getBattle()==null){EventDebug.message("Escape Artist: no campaign battle; skipped.");return;}Plugin.State state=Plugin.state();EngagementResultForFleetAPI player=result.didPlayerWin()?result.getWinnerResult():result.getLoserResult();if(player==null)return;int eligible=0;for(DeployedFleetMemberAPI deployed:player.getAllEverDeployedCopy()){FleetMemberAPI member=deployed.getMember();if(member==null||Plugin.member(member.getId())==null||!state.escapeDangerShips.contains(member.getId())||player.getDestroyed().contains(member)||player.getDisabled().contains(member))continue;for(Plugin.Officer o:Plugin.active(member)){eligible++;if(!state.recruitmentEvents.add("escape-danger-trait:"+key(result.getBattle())+":"+member.getId()+":"+o.person.getId())){EventDebug.message("Escape Artist / "+o.person.getNameString()+": skipped duplicate battle roll.");continue;}float roll=new Random(rollSeed(state.recruitmentSeed,"escape-trait:"+key(result.getBattle())+":"+o.person.getId())).nextFloat();EventDebug.roll("Escape Artist",o.person.getNameString()+" aboard "+member.getShipName(),roll,.0625f);if(roll<.0625f)Trait.grant(o,Trait.ESCAPE_ARTIST);}}EventDebug.message("Escape Artist: "+eligible+" active officers survived recorded overload/flameout; disabled/destroyed ships excluded.");state.escapeDangerShips.clear();}
 public void reportBattleFinished(CampaignFleetAPI primaryWinner,BattleAPI battle){CrewHistory.battleFinished(primaryWinner,battle);
  EventDebug.message("Battle finished callback received.");if(battle==null){EventDebug.message("Battle: skipped; no campaign battle.");return;}Plugin.State s=Plugin.state();s.escapeDangerShips.clear();s.pursuitShips.clear();String key=key(battle);List<String> survivors=s.battleSurvivors.remove(key);Set<String> damaged=new HashSet<String>(s.damagedShips);s.damagedShips.clear();
  if(!battle.isPlayerInvolvedAtStart()||primaryWinner==null||!battle.wasFleetVictorious(Global.getSector().getPlayerFleet(),primaryWinner)||survivors==null||survivors.isEmpty()){EventDebug.message("Battle "+key+": advancement/recruitment skipped; no eligible victorious deployed survivors or player not involved.");return;}if(!s.processedBattles.add(key)){EventDebug.message("Battle "+key+": duplicate finished callback skipped.");return;}EventDebug.message("Battle "+key+": checking "+survivors.size()+" eligible surviving ships.");
  int damageEligible=0;for(String id:survivors)if(damaged.contains(id))for(Plugin.Officer o:Plugin.active(Plugin.member(id))){damageEligible++;float roll=new Random(rollSeed(s.recruitmentSeed,"damage-trait:"+key+":"+o.person.getId())).nextFloat();EventDebug.roll("Damage Control Veteran",o.person.getNameString(),roll,.0625f);if(roll<.0625f)Trait.grant(o,Trait.DAMAGE_VETERAN);}EventDebug.message("Damage Control Veteran: "+damageEligible+" active officers on survivors that reached 35% hull or lower.");s.damagedShips.clear();
  attempt("battle:"+key,"battle",null,survivors);
 }
 public void reportPlayerSurveyedPlanet(PlanetAPI planet){EventDebug.message("Survey callback: "+EventDebug.entity(planet));if(planet!=null)attempt("survey:"+planet.getId(),"survey",planet.getName(),null);}
 public void reportEntityDiscovered(SectorEntityToken entity){
  EventDebug.message("Discovery callback: "+EventDebug.entity(entity));if(!appropriate(entity)||entity instanceof PlanetAPI){EventDebug.message("Discovery skipped: fleet, inhabited market, invalid target or planet (planets use survey checks).");return;}
  if(!entity.hasDiscoveryXP()&&!entity.hasSalvageXP()&&!entity.hasTag("salvageable")){EventDebug.message("Discovery skipped: target has no discovery/salvage rewards or salvageable tag.");return;}
  attempt("discover:"+entity.getId(),"exploration",entity.getName(),null);
 }
 static boolean appropriate(SectorEntityToken entity){return entity!=null&&entity.getId()!=null&&!(entity instanceof CampaignFleetAPI)&&(entity.getMarket()==null||entity.getMarket().isPlanetConditionMarketOnly());}
 private void salvage(SectorEntityToken entity){EventDebug.message("Salvage target: "+EventDebug.entity(entity));if(appropriate(entity))attempt("salvage:"+entity.getId(),"salvage",entity.getName(),null);else EventDebug.message("Salvage skipped: invalid target, fleet or inhabited market.");}
 public void reportAboutToShowLootToPlayer(CargoAPI loot,InteractionDialogAPI dialog){EventDebug.message("Loot callback: "+(loot==null?"no loot":loot.isEmpty()?"empty loot":"non-empty loot")+"; dialog "+(dialog==null?"absent":"present"));if(loot!=null&&!loot.isEmpty()&&dialog!=null)salvage(dialog.getInteractionTarget());else EventDebug.message("Salvage checks skipped: loot must be non-empty and interaction dialog present.");}
 public void reportExtraSalvageShown(SectorEntityToken entity){EventDebug.message("Extra salvage callback received.");salvage(entity);}
 public void reportSpecialCargoGainedFromRecoveredDerelict(CargoAPI loot,InteractionDialogAPI dialog){EventDebug.message("Recovered derelict cargo callback received.");reportAboutToShowLootToPlayer(loot,dialog);}
 static long rollSeed(long seed,String key){long hash=0xcbf29ce484222325L;for(int i=0;i<key.length();i++){hash^=key.charAt(i);hash*=0x100000001b3L;}return seed^hash;}
 static boolean claim(Plugin.State state,String key){return state.recruitmentEvents.add(key);}
 void attempt(String key,String activity,String place,List<String> sourceIds){
  Plugin.State s=Plugin.state();EventDebug.message("Activity check: "+activity+" ["+key+"]"+(place==null?"":" at "+place));if(!claim(s,key)){EventDebug.message("Activity skipped: already processed; no recruitment, advancement or special-event rerolls.");return;}
  CrewHistory.activity(key,activity,place,sourceIds);Progression.advance(key,activity,sourceIds);
  OfficerEvents.attempt(key,activity,sourceIds);
  boolean battle="battle".equals(activity);if(!battle&&s.nonBattleRecruitmentUsed&&Global.getSector().getClock().getElapsedDaysSince(s.lastNonBattleRecruitment)<Plugin.nonBattleCooldownDays){EventDebug.message("Recruitment skipped: non-battle cooldown; "+FleetSupport.format(Plugin.nonBattleCooldownDays-Global.getSector().getClock().getElapsedDaysSince(s.lastNonBattleRecruitment))+" days remaining. Advancement/special-event checks were separate.");return;}
  List<FleetMemberAPI> eligible=new ArrayList<FleetMemberAPI>();
  for(FleetMemberAPI m:Plugin.members())if((sourceIds==null||sourceIds.contains(m.getId()))&&Plugin.captain(m)&&!m.isMothballed()&&m.getMinCrew()>0)eligible.add(m);
  int offered=0;EventDebug.message("Recruitment: "+eligible.size()+" eligible crewed, active, captained ships; chance "+EventDebug.percent(battle?Plugin.promotionChance:Plugin.nonBattleRecruitmentChance)+" each.");
  for(FleetMemberAPI source:eligible){Random random=new Random(rollSeed(s.recruitmentSeed,key+":recruit:"+source.getId()));float chance=battle?Plugin.promotionChance:Plugin.nonBattleRecruitmentChance;float roll=random.nextFloat();EventDebug.roll("Recruitment",source.getShipName(),roll,chance);if(roll>=chance)continue;
   FactionAPI origin=source.getCaptain().getFaction();if(origin==null)origin=Global.getSector().getPlayerFaction();Plugin.Officer o=Plugin.generate(origin,random,"Promoted after "+activity);
   if(activity.equals("survey")||activity.equals("exploration")){Role[] roles={Role.SCIENCE,Role.JUMP,Role.SIGNALS,Role.SENSORS};o.role=roles[random.nextInt(roles.length)];}
   if(activity.equals("salvage")){Role[] roles={Role.SALVAGE,Role.ENGINEERING,Role.QUARTERMASTER,Role.REPAIRS,Role.CHIEF_ENGINEER,Role.CARGO};o.role=roles[random.nextInt(roles.length)];}
   Affinity.assign(o,origin,random);o.story="Following "+activity+(place==null?"":" at "+place)+", the captain of "+source.getShipName()+" recommends this crew member for Command Crew duties. "+o.role.background;CrewHistory.created(o);s.promotions.add(o);offered++;
  }
  EventDebug.message("Recruitment result: "+offered+" recommendations from "+eligible.size()+" ship rolls.");if(offered>0&&!battle){s.nonBattleRecruitmentUsed=true;s.lastNonBattleRecruitment=Global.getSector().getClock().getTimestamp();}
  if(offered>0)Global.getSector().getCampaignUI().addMessage("Command Crew: "+offered+" crew member"+(offered==1?" has":"s have")+" been recommended after "+activity+". See Intel > Command Crew.");
 }
}

