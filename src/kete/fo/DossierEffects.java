package kete.fo;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.listeners.AdvanceableListener;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.Stats;
import com.fs.starfarer.api.util.Misc;
/** Fixed signatures use independent modifier keys and never multiply with familiarity. */
public final class DossierEffects {
 public static final String LOCAL="nc_dossier_local_",FLEET="nc_dossier_fleet_",EXPERIMENT="nc_dossier_experiment",DISRUPTION="nc_dossier_disruption";
 static String key(String id){return LOCAL+id;}
 public static void clear(MutableShipStatsAPI s){for(DossierCrew.Definition d:DossierCrew.DEFINITIONS){String id=key(d.id);s.getHullBonus().unmodify(id);String event=id+"_event";s.getFluxDissipation().unmodify(event);s.getBallisticWeaponDamageMult().unmodify(event);s.getEnergyWeaponDamageMult().unmodify(event);s.getMissileWeaponDamageMult().unmodify(event);s.getAutofireAimAccuracy().unmodify(event);s.getSensorStrength().unmodify(event);s.getBaseCRRecoveryRatePercentPerDay().unmodify(event);s.getFluxDissipation().unmodify(id);s.getFluxCapacity().unmodify(id);s.getBallisticWeaponFluxCostMod().unmodify(id);s.getEnergyWeaponFluxCostMod().unmodify(id);s.getMissileWeaponFluxCostMod().unmodify(id);s.getProjectileSpeedMult().unmodify(id);s.getBallisticWeaponDamageMult().unmodify(id);s.getCombatWeaponRepairTimeMult().unmodify(id);s.getCombatEngineRepairTimeMult().unmodify(id);s.getCrewLossMult().unmodify(id);s.getDynamic().getMod(Stats.SALVAGE_VALUE_MULT_MOD).unmodify(id);s.getDynamic().getMod(Stats.ELECTRONIC_WARFARE_FLAT).unmodify(id);}
  clearExperiment(s);s.getFuelUseMod().unmodify(FLEET+"event_fuel");s.getSensorStrength().unmodify(FLEET+"sensors");s.getFuelUseMod().unmodify(FLEET+"fuel");s.getMaxCombatReadiness().unmodify(FLEET+"patch");
 }
 public static void apply(MutableShipStatsAPI s){clear(s);FleetMemberAPI m=s.getFleetMember();if(m==null||!Plugin.fleetReady()||Plugin.member(m.getId())==null)return;
  if(!m.isMothballed()){if(DossierCrew.active("nyra_sable")||DossierCrew.active("mei_lin_tan"))s.getSensorStrength().modifyPercent(FLEET+"sensors",5);if(DossierCrew.active("sol_renn"))s.getFuelUseMod().modifyMult(FLEET+"fuel",.97f);if(DossierCrew.active("unit_k47_patch")&&Misc.isAutomated(m.getVariant()))s.getMaxCombatReadiness().modifyFlat(FLEET+"patch",.03f);}
  if(!m.isMothballed()&&DossierCrew.active("barnaby_wexler")&&DossierCrew.buffActive(DossierCrew.record("barnaby_wexler"))&&"fuel".equals(DossierCrew.record("barnaby_wexler").buff))s.getFuelUseMod().modifyMult(FLEET+"event_fuel",.98f);
  for(Plugin.Officer o:Plugin.active(m)){String who=DossierCrew.id(o);if(who==null)continue;String id=key(who);DossierCrew.Record record=DossierCrew.record(who);if(DossierCrew.buffActive(record)){String event=id+"_event";if(record.buff.equals("dissipation"))s.getFluxDissipation().modifyPercent(event,2);if(record.buff.equals("weapons"))Role.damage(s,event,2);if(record.buff.equals("accuracy"))s.getAutofireAimAccuracy().modifyFlat(event,.02f);if(record.buff.equals("sensors"))s.getSensorStrength().modifyPercent(event,2);if(record.buff.equals("morale"))s.getBaseCRRecoveryRatePercentPerDay().modifyPercent(event,2);}
   switch(who){
   case "garrick_holt":s.getFluxDissipation().modifyPercent(id,5);flux(s,id,3);break;
   case "brother_malach":s.getCrewLossMult().modifyMult(id,.88f);break;
   case "kira_voss":s.getProjectileSpeedMult().modifyPercent(id,5);s.getBallisticWeaponDamageMult().modifyPercent(id,3);break;
   case "tamsin_cole":s.getHullBonus().modifyPercent(id,6);break;
   case "selka_marr":case "zadie_kwon":case "mei_lin_tan":s.getDynamic().getMod(Stats.ELECTRONIC_WARFARE_FLAT).modifyFlat(id,3);break;
   case "jax_moreno":case "marigold_finch":s.getDynamic().getMod(Stats.SALVAGE_VALUE_MULT_MOD).modifyFlat(id,.05f);break;
   case "barnaby_wexler":s.getFluxCapacity().modifyPercent(id,3);break;
   case "lyssara_venn":s.getCrewLossMult().modifyMult(id,.95f);break;
   case "calder_duo":s.getHullBonus().modifyPercent(id,5);s.getCombatWeaponRepairTimeMult().modifyMult(id,1/1.04f);s.getCombatEngineRepairTimeMult().modifyMult(id,1/1.04f);if("tested".equals(DossierCrew.record(who).modification))s.getFluxDissipation().modifyPercent(id,2);else if("risky".equals(DossierCrew.record(who).modification)){s.getFluxDissipation().modifyPercent(id,4);flux(s,id,3);}break;
   default:break;
  }}
 }
 static void clearExperiment(MutableShipStatsAPI s){s.getFluxDissipation().unmodify(EXPERIMENT);s.getAcceleration().unmodify(EXPERIMENT);s.getDeceleration().unmodify(EXPERIMENT);s.getTurnAcceleration().unmodify(EXPERIMENT);s.getMaxTurnRate().unmodify(EXPERIMENT);s.getBallisticWeaponDamageMult().unmodify(EXPERIMENT);s.getEnergyWeaponDamageMult().unmodify(EXPERIMENT);s.getMissileWeaponDamageMult().unmodify(EXPERIMENT);s.getBallisticWeaponFluxCostMod().unmodify(EXPERIMENT);s.getEnergyWeaponFluxCostMod().unmodify(EXPERIMENT);s.getMissileWeaponFluxCostMod().unmodify(EXPERIMENT);}
 static void flux(MutableShipStatsAPI s,String id,float percent){s.getBallisticWeaponFluxCostMod().modifyPercent(id,percent);s.getEnergyWeaponFluxCostMod().modifyPercent(id,percent);s.getMissileWeaponFluxCostMod().modifyPercent(id,percent);}
 public static void attach(ShipAPI ship){if(ship==null||ship.isFighter()||ship.getFleetMember()==null||ship.hasListenerOfClass(Combat.class))return;Set<String> ids=new LinkedHashSet<String>();for(Plugin.Officer o:Plugin.active(ship.getFleetMember())){String id=DossierCrew.id(o);if(id!=null)ids.add(id);}if(!ids.isEmpty())ship.addListener(new Combat(ship,ids));}
 static int experimentForRoll(int roll){return roll<40?0:roll<75?1:2;}
 static final class Combat implements AdvanceableListener {
  final ShipAPI ship;final Set<String> ids;final Set<String> used=new HashSet<String>();final Map<ShipAPI,Float> disruption=new IdentityHashMap<ShipAPI,Float>();final Map<FighterLaunchBayAPI,Float> bayAdded=new IdentityHashMap<FighterLaunchBayAPI,Float>();int experiment=-1;float elapsed;
  Combat(ShipAPI ship,Set<String> ids){this.ship=ship;this.ids=ids;if(ids.contains("barnaby_wexler")){int roll=new Random().nextInt(100);experiment=experimentForRoll(roll);}}
  void experiment(){MutableShipStatsAPI s=ship.getMutableStats();if(experiment==0)s.getFluxDissipation().modifyPercent(EXPERIMENT,8);if(experiment==1){s.getAcceleration().modifyPercent(EXPERIMENT,10);s.getDeceleration().modifyPercent(EXPERIMENT,10);s.getTurnAcceleration().modifyPercent(EXPERIMENT,10);s.getMaxTurnRate().modifyPercent(EXPERIMENT,10);}if(experiment==2){Role.damage(s,EXPERIMENT,8);flux(s,EXPERIMENT,5);}}
  public void advance(float amount){CombatEngineAPI engine=Global.getCombatEngine();if(engine==null||engine.isPaused())return;boolean alive=ship.isAlive()&&!ship.isHulk();if(alive){experiment();for(String id:new String[]{"tamsin_cole","calder_duo"})if(ids.contains(id)&&!used.contains(id)&&ship.getHullLevel()<.3f){used.add(id);float fraction=id.equals("tamsin_cole")||DossierCrew.record(id).safeguard?.03f:.02f;ship.setHitpoints(Math.min(ship.getMaxHitpoints(),ship.getHitpoints()+ship.getMaxHitpoints()*fraction));}}
   elapsed+=amount;if(elapsed<.25f)return;float step=elapsed;elapsed=0;
   if(ids.contains("zadie_kwon")){Set<ShipAPI> now=Collections.newSetFromMap(new IdentityHashMap<ShipAPI,Boolean>());if(alive)for(ShipAPI enemy:engine.getShips())if(enemy.getOwner()!=ship.getOwner()&&enemy.getOwner()!=100&&enemy.isAlive()&&!enemy.isHulk()&&Misc.getDistance(ship.getLocation(),enemy.getLocation())<=1200){now.add(enemy);disruptionSources(engine,enemy).add(ship);enemy.getMutableStats().getAutofireAimAccuracy().modifyFlat(DISRUPTION,-.05f);}for(ShipAPI old:new ArrayList<ShipAPI>(disruption.keySet()))if(!now.contains(old)){Set<ShipAPI> sources=disruptionSources(engine,old);sources.remove(ship);if(sources.isEmpty())old.getMutableStats().getAutofireAimAccuracy().unmodify(DISRUPTION);disruption.remove(old);}for(ShipAPI target:now)disruption.put(target,step);}
   if(ids.contains("unit_k47_patch")){Set<FighterLaunchBayAPI> touched=Collections.newSetFromMap(new IdentityHashMap<FighterLaunchBayAPI,Boolean>());if(alive)for(FighterWingAPI wing:ship.getAllWings())if(wing.getLeader()!=null&&wing.getLeader().isDrone()&&wing.getSource()!=null){FighterLaunchBayAPI bay=wing.getSource();float base=Math.max(0,bay.getCurrRate()-(bayAdded.containsKey(bay)?bayAdded.get(bay):0));float target=Math.min(1,base*1.05f);bay.setCurrRate(target);bayAdded.put(bay,target-base);touched.add(bay);}for(FighterLaunchBayAPI bay:new ArrayList<FighterLaunchBayAPI>(bayAdded.keySet()))if(!touched.contains(bay)){bay.setCurrRate(Math.max(0,bay.getCurrRate()-bayAdded.remove(bay)));}}
  }
 }
 @SuppressWarnings("unchecked") static Set<ShipAPI> disruptionSources(CombatEngineAPI engine,ShipAPI target){String key="nc_dossier_disruption_sources";Map<ShipAPI,Set<ShipAPI>> map=(Map<ShipAPI,Set<ShipAPI>>)engine.getCustomData().get(key);if(map==null){map=new IdentityHashMap<ShipAPI,Set<ShipAPI>>();engine.getCustomData().put(key,map);}Set<ShipAPI> sources=map.get(target);if(sources==null){sources=Collections.newSetFromMap(new IdentityHashMap<ShipAPI,Boolean>());map.put(target,sources);}return sources;}
 private DossierEffects(){}
}
