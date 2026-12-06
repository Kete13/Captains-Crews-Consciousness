package kete.fo;
import java.util.*;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.listeners.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.impl.campaign.ids.*;
import com.fs.starfarer.api.impl.campaign.intel.events.*;
import com.fs.starfarer.api.impl.campaign.intel.events.ht.HyperspaceTopographyEventIntel;
import com.fs.starfarer.api.util.Misc;
/** Activity callbacks are claimed once; rare rewards never roll on campaign ticks. */
public class DossierActivity extends BaseCampaignEventListener implements SurveyPlanetListener,ShowLootListener,EveryFrameScript {
 public static final String SURVEY_KEY="nc_dossier_lyssara_survey";float elapsed;int frames;
 public DossierActivity(){super(false);}public boolean isDone(){return false;}public boolean runWhilePaused(){return true;}
 public void advance(float amount){
 try{if(!Plugin.fleetReady()||Global.getCurrentState()==GameState.COMBAT)return;elapsed+=amount;if(elapsed<.25f&&++frames<15)return;elapsed=0;frames=0;refreshSurvey();
 }catch(Throwable lhFail){Safe.fail("DossierActivity.advance:16",lhFail);}
}
 public static boolean qualifiesSurvey(PlanetAPI planet){return planet!=null&&planet.getMarket()!=null&&planet.getMarket().isPlanetConditionMarketOnly()&&planet.getMarket().getHazardValue()>=1.5f;}
 public static void refreshSurvey(){if(!Plugin.fleetReady())return;InteractionDialogAPI dialog=Global.getSector().getCampaignUI().getCurrentInteractionDialog();SectorEntityToken target=dialog==null?null:dialog.getInteractionTarget();MutableStat stat=Global.getSector().getPlayerFleet().getStats().getDynamic().getStat(Stats.SURVEY_COST_MULT);if(target instanceof PlanetAPI&&qualifiesSurvey((PlanetAPI)target)&&DossierCrew.active("lyssara_venn"))stat.modifyMult(SURVEY_KEY,.9f,"Lyssara's field adaptations");else stat.unmodify(SURVEY_KEY);}
 public void reportShownInteractionDialog(InteractionDialogAPI dialog){
 try{refreshSurvey();
 }catch(Throwable lhFail){Safe.fail("DossierActivity.reportShownInteractionDialog:19",lhFail);}
}
 static boolean claim(String key){return DossierCrew.state().processed.add(key);}
 static Random random(String key){return new Random(Events.rollSeed(Plugin.state().recruitmentSeed,"dossier:"+key));}
 public void reportPlayerSurveyedPlanet(PlanetAPI planet){
 try{if(planet!=null)processSurvey(planet,random("survey:"+planet.getId()));
 }catch(Throwable lhFail){Safe.fail("DossierActivity.reportPlayerSurveyedPlanet:22",lhFail);}
}
 static void processSurvey(PlanetAPI planet,Random random){if(planet==null||planet.getMarket()==null||planet.getMarket().getSurveyLevel()!=MarketAPI.SurveyLevel.FULL||!claim("survey:"+planet.getId()))return;
  if(DossierCrew.active("lyssara_venn")&&qualifiesSurvey(planet)&&random.nextFloat()<.2f){int qty=5+random.nextInt(11);Global.getSector().getPlayerFleet().getCargo().addCommodity(Commodities.ORGANICS,qty);DossierCrew.notice("lyssara_venn","Lyssara recovered "+qty+" units of usable organics from the hazardous survey.");}
  if(DossierCrew.active("iona_vey")){boolean ruins=random.nextFloat()<.15f,lead=random.nextFloat()<.1f;if(ruins&&planet.getMarket().isPlanetConditionMarketOnly()&&!Misc.hasRuins(planet.getMarket())){String condition=planet.getMarket().addCondition(Conditions.RUINS_SCATTERED);com.fs.starfarer.api.campaign.econ.MarketConditionAPI found=planet.getMarket().getSpecificCondition(condition);if(found==null)found=planet.getMarket().getCondition(Conditions.RUINS_SCATTERED);if(found!=null)found.setSurveyed(true);DossierCrew.notice("iona_vey","Iona uncovered scattered technological ruins beneath the survey's apparent geological noise on "+planet.getName()+".");}if(lead)reveal("iona_vey",planet,10,random);}
  stories("survey","survey:"+planet.getId(),null);
 }
 public void reportAboutToShowLootToPlayer(CargoAPI loot,InteractionDialogAPI dialog){
 try{SectorEntityToken target=dialog==null?null:dialog.getInteractionTarget();if(loot==null||target==null||target instanceof CampaignFleetAPI||!claim("salvage:"+target.getId()))return;Random random=random("salvage:"+target.getId());rewardCaches(loot,random,target);stories("salvage","salvage:"+target.getId(),null);
 }catch(Throwable lhFail){Safe.fail("DossierActivity.reportAboutToShowLootToPlayer:28",lhFail);}
}
 public void reportEncounterLootGenerated(FleetEncounterContextPlugin context,CargoAPI loot){
 try{if(loot==null||context==null||context.getBattle()==null)return;String key="battle-loot:"+context.getBattle().getSeed();if(!claim(key))return;rewardCaches(loot,random(key),Global.getSector().getPlayerFleet());
 }catch(Throwable lhFail){Safe.fail("DossierActivity.reportEncounterLootGenerated:29",lhFail);}
}
 static boolean cacheReady(String who){DossierCrew.Record r=DossierCrew.record(who);return !r.cacheUsed||Global.getSector().getClock().getElapsedDaysSince(r.lastCache)>=7;}
 static void rewardCaches(CargoAPI loot,Random random,SectorEntityToken source){for(String who:new String[]{"jax_moreno","marigold_finch","unit_k47_patch","calder_duo"})if(DossierCrew.active(who)&&cacheReady(who)&&random.nextFloat()<.125f){DossierCrew.Record record=DossierCrew.record(who);record.cacheUsed=true;record.lastCache=Global.getSector().getClock().getTimestamp();if(who.equals("calder_duo")){int n=3+random.nextInt(6);loot.addCommodity(Commodities.HEAVY_MACHINERY,n);DossierCrew.notice(who,"The Calders found "+n+" usable machinery in the salvage.");}else if(who.equals("unit_k47_patch")){loot.addCommodity(Commodities.RARE_METALS,3+random.nextInt(4));DossierCrew.notice(who,"Patch identified recoverable precision components.");}else{loot.addSupplies(5+random.nextInt(11));loot.getCredits().add(200+random.nextInt(601));if(who.equals("marigold_finch")&&random.nextFloat()<.25f)reveal(who,source,0,random);DossierCrew.notice(who,DossierCrew.def(who).name+" located an extra cache of supplies and credits.");}}}
 public void reportBattleFinished(CampaignFleetAPI winner,BattleAPI battle){
 try{if(Plugin.fleetReady())for(com.fs.starfarer.api.fleet.FleetMemberAPI m:Plugin.members())DossierEffects.clearExperiment(m.getStats());
 }catch(Throwable lhFail){Safe.fail("DossierActivity.reportBattleFinished:32",lhFail);}
}
 public void reportFleetJumped(CampaignFleetAPI fleet,SectorEntityToken from,JumpPointAPI.JumpDestination to){
 try{if(fleet!=Global.getSector().getPlayerFleet()||to==null||to.getDestination()==null)return;String key="explore:"+to.getDestination().getContainingLocation().getId();if(!claim(key))return;Random random=random(key);if(DossierCrew.active("sol_renn")&&random.nextFloat()<.125f)topography("Sol's route readings",5);if(DossierCrew.active("zadie_kwon")&&random.nextFloat()<.05f)topography("Zadie's intercepted navigation records",5);for(String who:new String[]{"nyra_sable","selka_marr","zadie_kwon","mei_lin_tan"})if(DossierCrew.active(who)&&random.nextFloat()<.08f){if(!(who.equals("nyra_sable")||who.equals("mei_lin_tan"))||!fleetIntelligence(who))reveal(who,fleet,0,random);}stories("exploration",key,null);
 }catch(Throwable lhFail){Safe.fail("DossierActivity.reportFleetJumped:33",lhFail);}
}
 static boolean fleetIntelligence(String who){CampaignFleetAPI player=Global.getSector().getPlayerFleet();if(player.getContainingLocation()==null||player.getFaction()==null)return false;List<CampaignFleetAPI> threats=new ArrayList<CampaignFleetAPI>();for(CampaignFleetAPI fleet:player.getContainingLocation().getFleets())if(fleet!=player&&fleet.getFaction().isHostileTo(player.getFaction().getId()))threats.add(fleet);if(threats.isEmpty())return false;Collections.sort(threats,(a,b)->a.getId().compareTo(b.getId()));CampaignFleetAPI threat=threats.get(0);SectorEntityToken fix=threat.getContainingLocation().createToken(threat.getLocation().x,threat.getLocation().y);Global.getSector().getIntelManager().addIntel(new OfficerFleetReport(fix,DossierCrew.def(who).name+" intercepted the last reported position of "+threat.getName()+". This is not live tracking."));DossierCrew.notice(who,"Intercepted hostile fleet intelligence. A seven-day location report is available in Intel.");return true;}
 public static boolean reveal(String who,SectorEntityToken origin,float minimumLY,Random random){DossierCrew.Record record=DossierCrew.record(who);if(!who.equals("iona_vey")&&record.leadUsed&&Global.getSector().getClock().getElapsedDaysSince(record.lastLead)<14)return false;List<SectorEntityToken> choices=new ArrayList<SectorEntityToken>();for(StarSystemAPI system:Global.getSector().getStarSystems())if(!system.hasTag("theme_core")&&!system.hasTag("theme_hidden")&&system!=origin.getStarSystem())for(SectorEntityToken entity:system.getAllEntities())if(!(entity instanceof PlanetAPI)&&!(entity instanceof CampaignFleetAPI)&&!entity.isExpired()&&!entity.hasTag("not_random_mission_target")&&!entity.hasTag("mission_critical")&&entity.isDiscoverable()&&(entity.hasTag("salvageable")||entity.hasSalvageXP())&&!entity.getMemoryWithoutUpdate().contains(DossierCrew.TARGET)&&!entity.getMemoryWithoutUpdate().contains(legendaryhulls.LegendRecruitment.ENTITY)&&Misc.getDistanceLY(origin,entity)>=minimumLY&&!DossierCrew.state().leads.contains(entity.getId()))choices.add(entity);Collections.sort(choices,(a,b)->a.getId().compareTo(b.getId()));if(choices.isEmpty())return false;SectorEntityToken found=choices.get(random.nextInt(choices.size()));record.leadUsed=true;record.lastLead=Global.getSector().getClock().getTimestamp();DossierCrew.state().leads.add(found.getId());found.setDiscoverable(false);Global.getSector().getIntelManager().addIntel(new DossierDiscoveryIntel(who,found));DossierCrew.notice(who,DossierCrew.def(who).name+" identified "+found.getName()+" in "+found.getStarSystem().getName()+". Coordinates added to Intel.");return true;}
 public void reportPlayerEngagement(EngagementResultAPI result){
 try{if(result==null||!result.didPlayerWin()||result.getBattle()==null||!result.getBattle().isPlayerInvolvedAtStart()||result.getWinnerResult()==null)return;List<String> ships=new ArrayList<String>();for(DeployedFleetMemberAPI deployed:Events.deployed(result.getWinnerResult()))if(deployed.getMember()!=null)ships.add(deployed.getMember().getId());stories("battle","battle:"+result.getBattle().getSeed(),ships);
 }catch(Throwable lhFail){Safe.fail("DossierActivity.reportPlayerEngagement:36",lhFail);}
}
 static void stories(String activity,String key,List<String> ships){if(!claim("story-activity:"+key)||DossierCrew.DEFINITIONS.isEmpty())return;int offset=Math.floorMod(key.hashCode(),DossierCrew.DEFINITIONS.size());for(int n=0;n<DossierCrew.DEFINITIONS.size();n++){DossierCrew.Definition d=DossierCrew.DEFINITIONS.get((offset+n)%DossierCrew.DEFINITIONS.size());Plugin.Officer officer=DossierCrew.officer(d.id);if(!DossierCrew.active(d.id)||(ships!=null&&!ships.contains(officer.ship)))continue;DossierCrew.Record r=DossierCrew.record(d.id);if(r.eventUsed&&Global.getSector().getClock().getElapsedDaysSince(r.lastEvent)<20)continue;for(int i=0;i<d.events.length();i++){org.json.JSONObject e=d.events.optJSONObject(i);String event=e.optString("id"),required=e.optString("requires");if(!e.optString("trigger").equals(activity)||r.events.contains(event)||(!required.isEmpty()&&DossierCrew.officer(required)==null))continue;DossierCrew.Story story=new DossierCrew.Story();story.who=d.id;story.event=event;DossierCrew.state().stories.add(story);r.events.add(event);r.eventUsed=true;r.lastEvent=Global.getSector().getClock().getTimestamp();DossierCrew.notice(d.id,"New personal conversation: "+e.optString("title")+". Open Command Crew > Officer Roster > Service Diary.");return;}}}
 static void topography(final String name,final int points){HyperspaceTopographyEventIntel.addFactorCreateIfNecessary(new BaseEventFactor(){public boolean isOneTime(){return true;}public int getProgress(BaseEventIntel intel){return points;}public String getDesc(BaseEventIntel intel){return name;}},null);}
}

