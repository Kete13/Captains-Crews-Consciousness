package kete.fo;
import java.util.*;
import org.json.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;
import com.fs.starfarer.api.fleet.*;
import com.fs.starfarer.api.impl.campaign.fleets.FleetFactoryV3;
import com.fs.starfarer.api.impl.campaign.ids.MemFlags;
import com.fs.starfarer.api.util.Misc;
/** Recruitment only; personal quest/event scheduling is deliberately reserved for part three. */
public final class DossierMissions {
 public static void ensureIntel(String id){DossierCrew.Record r=DossierCrew.record(id);if(r.intel==null){r.intel=new DossierMissionIntel(id);r.intel.setImportant(!r.joined&&!r.refused);Global.getSector().getIntelManager().addIntel(r.intel);}}
 public static boolean start(String id){return start(id,null);}
 public static boolean start(String id,MarketAPI origin){DossierCrew.Record r=DossierCrew.record(id);if(r.joined||r.refused)return false;if(r.accepted){ensureIntel(id);restore(id);return true;}
  SectorEntityToken old=r.origin;r.origin=origin==null?null:origin.getPrimaryEntity();if(!place(id,0)){r.origin=old;return false;}r.accepted=true;ensureIntel(id);
  if(origin!=null&&stationStart(id)&&"scan".equals(stage(id).optString("action")))completeStage(id,r.site);
  DossierCrew.notice(id,"Commission accepted: "+DossierCrew.def(id).title+". Current objective and coordinates are in Intel > Command Crew > Recruit / promote.");return true;
 }
 static boolean stationStart(String id){return Arrays.asList("garrick_holt","nyra_sable","brother_malach","barnaby_wexler","marigold_finch","zadie_kwon").contains(id);}
 public static boolean place(String id,int stage){DossierCrew.Record r=DossierCrew.record(id);List<StarSystemAPI> systems=new ArrayList<StarSystemAPI>();for(StarSystemAPI s:Global.getSector().getStarSystems())if(s.getCenter()!=null&&!s.hasTag("theme_core")&&!s.hasTag("theme_hidden"))systems.add(s);Collections.sort(systems,(a,b)->a.getId().compareTo(b.getId()));
  StarSystemAPI chosen=null;SectorEntityToken anchor=null;if(stage==0&&stationStart(id)&&r.origin!=null&&r.origin.getStarSystem()!=null){chosen=r.origin.getStarSystem();anchor=r.origin;}else if(!systems.isEmpty())chosen=systems.get(Math.floorMod(id.hashCode()+stage*17,systems.size()));
  if(id.equals("calder_duo"))for(StarSystemAPI s:Global.getSector().getStarSystems())if(s.getCenter()!=null&&!s.hasTag("theme_hidden")&&s.getName().toLowerCase(Locale.ROOT).contains("magec")){chosen=s;break;}
  if(chosen==null)return false;if(r.site!=null&&chosen==r.site.getStarSystem()&&systems.size()>1)chosen=systems.get((systems.indexOf(chosen)+1)%systems.size());if(anchor==null||anchor.getStarSystem()!=chosen)anchor=chosen.getCenter();if(anchor==null)return false;
  JSONObject step=DossierCrew.def(id).stages.optJSONObject(stage);String title=step==null?DossierCrew.def(id).title:step.optString("title");
  SectorEntityToken site=chosen.addCustomEntity(null,title,legendaryhulls.MissionMarkers.TYPE,"neutral");if(site==null)return false;site.setCircularOrbit(anchor,Math.floorMod(id.hashCode(),360),anchor==r.origin?300:1400+stage*250,120);site.setDiscoverable(false);site.getMemoryWithoutUpdate().set(DossierCrew.TARGET,id);Misc.makeImportant(site,"nc_dossier_"+id);
  SectorEntityToken previous=r.site;r.site=site;if(previous!=null){previous.getMemoryWithoutUpdate().unset(DossierCrew.TARGET);previous.setExpired(true);}return true;
 }
 public static JSONObject stage(String id){DossierCrew.Record r=DossierCrew.record(id);DossierCrew.Definition d=DossierCrew.def(id);return r.stage>=0&&r.stage<d.stages.length()?d.stages.optJSONObject(r.stage):null;}
 public static boolean completeStage(String id,SectorEntityToken expected){DossierCrew.Record r=DossierCrew.record(id);JSONObject stage=stage(id);if(!r.accepted||r.joined||r.refused||stage==null||expected==null||r.site!=expected||r.site.isExpired())return false;
  String action=stage.optString("action");if((action.equals("battle")||action.equals("trial"))&&!r.battleWon)return false;int supplies=stage.optInt("supplies",0);CargoAPI cargo=Global.getSector().getPlayerFleet().getCargo();if(cargo.getSupplies()<supplies)return false;
  boolean last=r.stage+1>=DossierCrew.def(id).stages.length();if(!last&&!place(id,r.stage+1))return false;
  if(supplies>0)cargo.removeSupplies(supplies);if(action.equals("rescue")&&!id.equals("unit_k47_patch")&&r.stage>=r.recruitmentRewardStage)cargo.addCrew(10);r.stage++;r.recruitmentRewardStage=Math.max(r.recruitmentRewardStage,r.stage);r.battleWon=false;clearOpposition(r);
  if(last){if(r.site!=null){r.site.getMemoryWithoutUpdate().unset(DossierCrew.TARGET);r.site.setExpired(true);r.site=null;}DossierCrew.notice(id,"Objectives complete: "+DossierCrew.def(id).name+" is ready to join. Use 'Speak with the specialist' in Command Crew > Recruit / promote.");}else DossierCrew.notice(id,"Next objective recorded for "+DossierCrew.def(id).title+". Use its map button in Command Crew > Recruit / promote.");return true;
 }
 public static boolean restart(String id){DossierCrew.Record r=DossierCrew.record(id);if(!r.accepted||r.joined||r.refused)return false;if(!place(id,0))return false;r.recruitmentRewardStage=Math.max(r.recruitmentRewardStage,r.stage);clearOpposition(r);r.stage=0;r.battleWon=false;r.recruitLine=0;r.clientFeeAsked=r.clientFeePaid=false;ensureIntel(id);return true;}
 public static boolean ready(String id){DossierCrew.Record r=DossierCrew.record(id);return r.accepted&&!r.joined&&!r.refused&&r.stage>=DossierCrew.def(id).stages.length();}
 public static boolean recruit(String id){DossierCrew.Record r=DossierCrew.record(id);if(!ready(id)||r.recruitLine<DossierCrew.def(id).data.optJSONArray("recruitLines").length())return false;if(!DossierCrew.join(id))return false;r.recruitedThroughMission=true;return true;}
 static boolean canNegotiate(String id){JSONObject step=stage(id);DossierCrew.Record r=DossierCrew.record(id);return r.accepted&&!r.joined&&!r.refused&&!r.battleWon&&step!=null&&"battle".equals(step.optString("action"))&&!id.equals("selka_marr");}
 public static boolean negotiate(String id){if(!canNegotiate(id))return false;CargoAPI cargo=Global.getSector().getPlayerFleet().getCargo();if(cargo.getCredits().get()<5000)return false;cargo.getCredits().subtract(5000);DossierCrew.Record r=DossierCrew.record(id);r.battleWon=true;clearOpposition(r);return true;}
 static void clearOpposition(DossierCrew.Record r){if(r.opposition!=null){r.opposition.getMemoryWithoutUpdate().unset("$makeHostile");r.opposition.clearAssignments();r.opposition.despawn();r.opposition=null;}}
 public static boolean surrender(String id){DossierCrew.Record r=DossierCrew.record(id);if(!id.equals("zadie_kwon")||!r.accepted||r.joined||r.refused||!canNegotiate(id))return false;r.refused=true;DossierCrew.cleanup(r);if(r.intel!=null)r.intel.setImportant(false);return true;}
 public static CampaignFleetAPI opposition(String id){DossierCrew.Record r=DossierCrew.record(id);JSONObject step=stage(id);if(!r.accepted||r.joined||r.refused||r.battleWon||step==null||!"battle".equals(step.optString("action")))return null;if(r.opposition!=null&&!r.opposition.isExpired())return r.opposition;if(r.site==null)return null;
  String[] hulls=id.equals("selka_marr")?new String[]{"lumen","glimmer","glimmer"}:new String[]{"hammerhead","wolf","hound"};List<String> variants=new ArrayList<String>();for(String hull:hulls){String v=variant(hull);if(v==null)return null;variants.add(v);}
  CampaignFleetAPI fleet=FleetFactoryV3.createEmptyFleet(id.equals("selka_marr")?"remnant":id.equals("zadie_kwon")?"sindrian_diktat":"tritachyon","Recovery detachment",null);
  for(String v:variants){FleetMemberAPI m=Global.getFactory().createFleetMember(FleetMemberType.SHIP,v);m.getRepairTracker().setCR(.7f);fleet.getFleetData().addFleetMember(m);fleet.getCargo().addCrew((int)Math.ceil(m.getMinCrew()));}fleet.getMemoryWithoutUpdate().set("$makeHostile",true);fleet.getMemoryWithoutUpdate().set(MemFlags.MEMORY_KEY_NO_REP_IMPACT,true);fleet.setNoAutoDespawn(true);r.site.getContainingLocation().addEntity(fleet);fleet.setLocation(r.site.getLocation().x+200,r.site.getLocation().y);fleet.addAssignment(FleetAssignment.DEFEND_LOCATION,r.site,100000,"holding the intercept");r.opposition=fleet;return fleet;
 }
 static String variant(String hull){List<String> ids=new ArrayList<String>(Global.getSettings().getAllVariantIds());Collections.sort(ids);String fallback=null;for(String id:ids){com.fs.starfarer.api.combat.ShipVariantAPI v=Global.getSettings().getVariant(id);if(v!=null&&hull.equals(v.getHullSpec().getBaseHullId())&&!v.getFittedWeaponSlots().isEmpty()){if(v.isStockVariant())return id;if(fallback==null)fallback=id;}}return fallback;}
 public static boolean restore(String id){DossierCrew.Record r=DossierCrew.record(id);if(!r.accepted||r.joined||r.refused||ready(id))return false;if(r.site!=null&&!r.site.isExpired())return true;return place(id,r.stage);}
 public static void install(){for(DossierCrew.Definition d:DossierCrew.DEFINITIONS){DossierCrew.Record r=DossierCrew.record(d.id);if(r.accepted&&!r.joined&&!r.refused){ensureIntel(d.id);restore(d.id);}}
  CrewHub.ensure();
  for(CampaignEventListener old:new ArrayList<CampaignEventListener>(Global.getSector().getAllListeners()))if(old instanceof RecruitmentEvents)Global.getSector().removeListener(old);Global.getSector().addTransientListener(new RecruitmentEvents());DossierBar.install();DossierTrial.cleanupAbandoned();
 }
 public static class RecruitmentEvents extends BaseCampaignEventListener {public RecruitmentEvents(){super(false);}public void reportPlayerEngagement(EngagementResultAPI result){
 try{BattleAPI battle=result.getBattle();if(!result.didPlayerWin()||battle==null||!battle.isPlayerInvolvedAtStart())return;for(DossierCrew.Definition d:DossierCrew.DEFINITIONS){DossierCrew.Record r=DossierCrew.record(d.id);if(r.accepted&&!r.joined&&!r.refused&&!r.battleWon&&r.opposition!=null&&(contains(battle.getNonPlayerSideSnapshot(),r.opposition)||contains(battle.getNonPlayerSide(),r.opposition))){r.battleWon=true;DossierCrew.notice(d.id,"Opposition routed. Return to the marked objective for "+d.title+". Its Command Crew recruitment entry has the destination.");}}
 }catch(Throwable lhFail){Safe.fail("DossierMissions.reportPlayerEngagement:55",lhFail);}
}private boolean contains(List<CampaignFleetAPI> fleets,CampaignFleetAPI fleet){return fleets!=null&&fleets.contains(fleet);}}
 private DossierMissions(){}
}

