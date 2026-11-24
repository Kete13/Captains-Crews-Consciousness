package kete.fo;

import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.impl.campaign.ids.Stats;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;

/** Small, independent bonuses. IDs are stable save-file data. */
public enum Role {
 HELM("Helm officer", "+3% maximum speed; +5% manoeuvrability", "A seasoned navigator accustomed to difficult approaches."),
 GUNNERY("Weapons officer", "+3% ballistic, energy and missile damage", "A weapons specialist with an eye for firing solutions."),
 ENGINEERING("Reactor engineer", "+3% flux dissipation", "An engineer who knows how far a reactor can be pushed."),
 TACTICAL("Point-defence officer", "+10% point-defence weapon range", "A watch officer skilled at coordinating defensive fire."),
 DAMAGE_CONTROL("Armourer", "+3% armour", "A veteran of emergency repairs and damage-control drills."),
 SCIENCE("Science officer", "Survey machinery requirement -5/-10/-15/-20 by hull size; vanilla rounding and minimum apply", "A field scientist who can make do with limited equipment."),
 SALVAGE("Salvage master", "+5 percentage points to this ship's salvage-gantry contribution; vanilla diminishing returns apply", "A scavenger who sees useful parts where others see wreckage."),
 QUARTERMASTER("Logistics officer", "-5% monthly supply maintenance", "A resourceful spacer who keeps ageing ships running."),
 FLIGHT("Flight officer", "+5% damage for this carrier's fighters and bomber weapons", "A former wing leader with practical combat experience."),
 SIGNALS("Signals officer", "-5% ship sensor profile", "An electronic-warfare specialist with a discreet past."),
 PURSUIT("Pursuit officer", "+5% maximum speed during pursuit engagements", "A raider familiar with both sides of a chase."),
 GROUND("Marine commander", "+10 ground-support strength contributed to planetary raids", "A marine veteran who coordinates landing parties."),
 FLIGHT_DECK("Flight-deck chief", "-5% fighter replacement time", "A deck mechanic who can turn a damaged wing around quickly."),
 JUMP("Jump navigator", "-5% ship fuel consumption", "A void nomad familiar with long journeys between ports."),
 SURGEON("Ship's surgeon", "-10% ship crew casualties; -10% casualties among its fighter crews", "A spacer medic accustomed to improvised operating theatres."),
 STEWARD("Chief steward", "+5% combat-readiness recovery rate", "An organiser who keeps the crew rested and ready."),
 BALLISTICS("Gunnery officer", "+5% projectile velocity", "A specialist in projectile ballistics and firing solutions."),
 MISSILES("Missile officer", "+5% missile ammunition; game rounding applies", "An ordnance specialist who manages missile magazines."),
 FIRE_CONTROL("Fire-control officer", "+5 percentage points autofire aiming accuracy; game cap applies", "A technician skilled in automated fire-control systems."),
 CHIEF_ENGINEER("Chief engineer", "-10% weapon and engine malfunction chance; only affects existing malfunction risk", "A veteran of worn machinery and emergency maintenance."),
 SHIELDS("Shield officer", "-3% shield damage taken", "A specialist in shield modulation."),
 REPAIRS("Damage-control officer", "-5% disabled weapon and engine repair time", "A veteran of emergency repairs and damage-control drills."),
 EXECUTIVE("Executive officer", "+5% peak-performance time", "An experienced executive who keeps a ship combat-ready for longer."),
 EW("Electronic-warfare officer", "+1 percentage point deployed-ship ECM contribution; game rules apply", "A specialist in electronic countermeasures."),
 SENSORS("Sensor officer", "+5% campaign sensor strength", "An observer who can distinguish contacts from background noise."),
 CARGO("Quartermaster", "+5% cargo capacity", "A cargo specialist who makes every compartment count."),
 HANGAR("Hangar chief", "+5% fighter hull strength", "A specialist in fighter airframe maintenance."),
 REACTOR_SPECIALIST("Reactor specialist", "+4% flux capacity; +2% flux dissipation", "A reactor specialist who balances storage capacity against sustained output."),
 PROPULSION_ENGINEER("Propulsion engineer", "+3% acceleration; +3% manoeuvrability", "A propulsion engineer trained to get precise responses from a ship's thrusters."),
 PHASE_SYSTEMS("Phase systems specialist", "-4% phase activation cost; +3% phased movement speed", "A phase systems specialist who tunes the cloak's entry cycle and movement envelope."),
 STRIKE_COORDINATOR("Strike coordinator", "+5% bomber weapon damage; +3% bomber maximum speed", "A strike coordinator who prepares bomber crews for fast, effective attack runs."),
 MISSILE_SPECIALIST("Missile specialist", "+3% missile maximum speed", "A missile specialist who tunes ordnance for faster attack runs."),
 SHIELD_TECHNICIAN("Shield technician", "-3% shield upkeep", "A shield technician who reduces the cost of maintaining the defensive field."),
 DAMAGE_CONTROL_CHIEF("Damage control chief", "+5% hull integrity", "A damage control chief who reinforces vulnerable hull structures."),
 EPIDEMIOLOGIST("Epidemiologist", "-10% crew lost in non-combat events (hazardous salvage and similar); fleet benefit", "A field epidemiologist who keeps hazardous salvage and exploration from costing lives."),
 COMBAT_MEDIC("Combat medic", "-10% marine casualties in planetary raids; fleet benefit", "A battlefield medic who goes in with the landing parties."),
 FLIGHT_SURGEON("Flight surgeon", "-20% crew losses among this carrier's fighter wings; carrier only, no effect on ship crew", "A flight surgeon who treats pilots between sorties and keeps wings flying.");

 public final String title, bonus, background;
 Role(String title,String bonus,String background){this.title=title;this.bonus=bonus;this.background=background;}
 public static java.util.List<Role> recruitable(){java.util.List<Role> roles=new java.util.ArrayList<Role>(java.util.Arrays.asList(values()));roles.remove(PURSUIT);return roles;}
 public boolean carrierRole(){return this==FLIGHT||this==FLIGHT_DECK||this==HANGAR||this==STRIKE_COORDINATOR||this==FLIGHT_SURGEON;}
 public boolean phaseRole(){return this==PHASE_SYSTEMS;}
 public boolean shipOnly(){return this==MISSILE_SPECIALIST||this==SHIELD_TECHNICIAN||this==DAMAGE_CONTROL_CHIEF||this==REACTOR_SPECIALIST||this==PROPULSION_ENGINEER||this==PHASE_SYSTEMS||this==STRIKE_COORDINATOR||this==FLIGHT_SURGEON;}
 public static String key(Role r){return "kete_bridge_"+r.name().toLowerCase(java.util.Locale.ROOT);}
 /** Officers allowed per ship. The crew board already displays one slot per department (6). */
 public static final int DEFAULT_OFFICERS=6,BOARD_SLOTS=6;
 /** Officers allowed per ship: LunaLib slider (1-6), default 6. */
 public static int maxOfficers(){try{Integer v=lunalib.lunaSettings.LunaSettings.getInt("legendary_hero_hulls","kete_officersPerShip");if(v!=null)return Math.max(1,Math.min(BOARD_SLOTS,v));}catch(Throwable ignored){}return DEFAULT_OFFICERS;}
 public static int slots(HullSize size){return hullScale(size)>0?maxOfficers():0;}
 public static int hullScale(HullSize size){if(size==null)return 0;switch(size){case FRIGATE:return 1;case DESTROYER:return 2;case CRUISER:return 3;case CAPITAL_SHIP:return 4;default:return 0;}}
 public static void clear(MutableShipStatsAPI s){
  String id=key(HELM);s.getMaxSpeed().unmodify(id);s.getAcceleration().unmodify(id);s.getDeceleration().unmodify(id);s.getTurnAcceleration().unmodify(id);s.getMaxTurnRate().unmodify(id);
  id=key(GUNNERY);s.getBallisticWeaponDamageMult().unmodify(id);s.getEnergyWeaponDamageMult().unmodify(id);s.getMissileWeaponDamageMult().unmodify(id);
  s.getFluxDissipation().unmodify(key(ENGINEERING));s.getBeamPDWeaponRangeBonus().unmodify(key(TACTICAL));s.getNonBeamPDWeaponRangeBonus().unmodify(key(TACTICAL));s.getArmorBonus().unmodify(key(DAMAGE_CONTROL));
  s.getDynamic().getMod(Stats.getSurveyCostReductionId(Commodities.HEAVY_MACHINERY)).unmodify(key(SCIENCE));s.getDynamic().getMod(Stats.SALVAGE_VALUE_MULT_MOD).unmodify(key(SALVAGE));s.getSuppliesPerMonth().unmodify(key(QUARTERMASTER));s.getSensorProfile().unmodify(key(SIGNALS));s.getMaxSpeed().unmodify(key(PURSUIT));s.getDynamic().getMod(Stats.FLEET_GROUND_SUPPORT).unmodify(key(GROUND));s.getFighterRefitTimeMult().unmodify(key(FLIGHT_DECK));s.getFuelUseMod().unmodify(key(JUMP));s.getCrewLossMult().unmodify(key(SURGEON));s.getDynamic().getStat(Stats.FIGHTER_CREW_LOSS_MULT).unmodify(key(SURGEON));s.getBaseCRRecoveryRatePercentPerDay().unmodify(key(STEWARD));
  s.getProjectileSpeedMult().unmodify(key(BALLISTICS));s.getMissileAmmoBonus().unmodify(key(MISSILES));s.getMissileMaxSpeedBonus().unmodify(key(MISSILES));s.getAutofireAimAccuracy().unmodify(key(FIRE_CONTROL));s.getWeaponMalfunctionChance().unmodify(key(CHIEF_ENGINEER));s.getEngineMalfunctionChance().unmodify(key(CHIEF_ENGINEER));s.getShieldDamageTakenMult().unmodify(key(SHIELDS));s.getShieldUpkeepMult().unmodify(key(SHIELDS));s.getCombatWeaponRepairTimeMult().unmodify(key(REPAIRS));s.getCombatEngineRepairTimeMult().unmodify(key(REPAIRS));s.getHullBonus().unmodify(key(REPAIRS));s.getPeakCRDuration().unmodify(key(EXECUTIVE));s.getDynamic().getMod(Stats.ELECTRONIC_WARFARE_FLAT).unmodify(key(EW));s.getSensorStrength().unmodify(key(SENSORS));s.getCargoMod().unmodify(key(CARGO));
  s.getMissileMaxSpeedBonus().unmodify(key(MISSILE_SPECIALIST));s.getShieldUpkeepMult().unmodify(key(SHIELD_TECHNICIAN));s.getHullBonus().unmodify(key(DAMAGE_CONTROL_CHIEF));
  s.getFluxCapacity().unmodify(key(REACTOR_SPECIALIST));s.getFluxDissipation().unmodify(key(REACTOR_SPECIALIST));s.getDynamic().getStat(Stats.FIGHTER_CREW_LOSS_MULT).unmodify(key(FLIGHT_SURGEON));
  id=key(PROPULSION_ENGINEER);s.getAcceleration().unmodify(id);s.getDeceleration().unmodify(id);s.getTurnAcceleration().unmodify(id);s.getMaxTurnRate().unmodify(id);
  id=key(PHASE_SYSTEMS);s.getPhaseCloakActivationCostBonus().unmodify(id);s.getDynamic().getMod(Stats.PHASE_CLOAK_SPEED_MOD).unmodify(id);
 }
 public void apply(MutableShipStatsAPI s,HullSize size){apply(s,size,0);}
 public void apply(MutableShipStatsAPI s,HullSize size,int advancement){applyScaled(s,size,Progression.factor(advancement));}
 public void applyScaled(MutableShipStatsAPI s,HullSize size,float factor){applyScaled(s,size,factor,key(this));}
 public void applyScaled(MutableShipStatsAPI s,HullSize size,float factor,String id){switch(this){
  case HELM:s.getMaxSpeed().modifyPercent(id,3*factor);s.getAcceleration().modifyPercent(id,5*factor);s.getDeceleration().modifyPercent(id,5*factor);s.getTurnAcceleration().modifyPercent(id,5*factor);s.getMaxTurnRate().modifyPercent(id,5*factor);break;
  case GUNNERY:damage(s,id,3*factor);break;
  case ENGINEERING:s.getFluxDissipation().modifyPercent(id,3*factor);break;
  case TACTICAL:s.getBeamPDWeaponRangeBonus().modifyPercent(id,10*factor);s.getNonBeamPDWeaponRangeBonus().modifyPercent(id,10*factor);break;
  case DAMAGE_CONTROL:s.getArmorBonus().modifyPercent(id,3*factor);break;
  case SCIENCE:s.getDynamic().getMod(Stats.getSurveyCostReductionId(Commodities.HEAVY_MACHINERY)).modifyFlat(id,5*hullScale(size)*factor);break;
  case SALVAGE:s.getDynamic().getMod(Stats.SALVAGE_VALUE_MULT_MOD).modifyFlat(id,.05f*factor);break;
  case QUARTERMASTER:s.getSuppliesPerMonth().modifyMult(id,1-.05f*factor);break;
  case SIGNALS:s.getSensorProfile().modifyMult(id,1-.05f*factor);break;
  case GROUND:s.getDynamic().getMod(Stats.FLEET_GROUND_SUPPORT).modifyFlat(id,10*factor);break;
  case FLIGHT_DECK:s.getFighterRefitTimeMult().modifyMult(id,1-.05f*factor);break;
  case JUMP:s.getFuelUseMod().modifyMult(id,1-.05f*factor);break;
  case SURGEON:s.getCrewLossMult().modifyMult(id,1-.1f*factor);s.getDynamic().getStat(Stats.FIGHTER_CREW_LOSS_MULT).modifyMult(id,1-.1f*factor);break;
  case STEWARD:s.getBaseCRRecoveryRatePercentPerDay().modifyPercent(id,5*factor);break;
  case BALLISTICS:s.getProjectileSpeedMult().modifyPercent(id,5*factor);break;
  case MISSILES:s.getMissileAmmoBonus().modifyPercent(id,5*factor);break;
  case FIRE_CONTROL:s.getAutofireAimAccuracy().modifyFlat(id,.05f*factor);break;
  case CHIEF_ENGINEER:s.getWeaponMalfunctionChance().modifyMult(id,1-.1f*factor);s.getEngineMalfunctionChance().modifyMult(id,1-.1f*factor);break;
  case SHIELDS:s.getShieldDamageTakenMult().modifyMult(id,1-.03f*factor);break;
  case REPAIRS:s.getCombatWeaponRepairTimeMult().modifyMult(id,1-.05f*factor);s.getCombatEngineRepairTimeMult().modifyMult(id,1-.05f*factor);break;
  case EXECUTIVE:s.getPeakCRDuration().modifyPercent(id,5*factor);break;
  case EW:s.getDynamic().getMod(Stats.ELECTRONIC_WARFARE_FLAT).modifyFlat(id,1*factor);break;
  case SENSORS:s.getSensorStrength().modifyPercent(id,5*factor);break;
  case CARGO:s.getCargoMod().modifyPercent(id,5*factor);break;
  case MISSILE_SPECIALIST:s.getMissileMaxSpeedBonus().modifyPercent(id,3*factor);break;
  case SHIELD_TECHNICIAN:s.getShieldUpkeepMult().modifyMult(id,1-.03f*factor);break;
  case DAMAGE_CONTROL_CHIEF:s.getHullBonus().modifyPercent(id,5*factor);break;
  case FLIGHT_SURGEON:s.getDynamic().getStat(Stats.FIGHTER_CREW_LOSS_MULT).modifyMult(id,1-.2f*factor);break;
  case REACTOR_SPECIALIST:s.getFluxCapacity().modifyPercent(id,4*factor);s.getFluxDissipation().modifyPercent(id,2*factor);break;
  case PROPULSION_ENGINEER:s.getAcceleration().modifyPercent(id,3*factor);s.getDeceleration().modifyPercent(id,3*factor);s.getTurnAcceleration().modifyPercent(id,3*factor);s.getMaxTurnRate().modifyPercent(id,3*factor);break;
  case PHASE_SYSTEMS:s.getPhaseCloakActivationCostBonus().modifyMult(id,1-.04f*factor);s.getDynamic().getMod(Stats.PHASE_CLOAK_SPEED_MOD).modifyMult(id,1+.03f*factor);break;
  default:break;
 }}
 public void clearId(MutableShipStatsAPI s,String id){s.getFluxCapacity().unmodify(id);s.getMissileMaxSpeedBonus().unmodify(id);s.getShieldUpkeepMult().unmodify(id);s.getPhaseCloakActivationCostBonus().unmodify(id);s.getDynamic().getMod(Stats.PHASE_CLOAK_SPEED_MOD).unmodify(id);s.getMaxSpeed().unmodify(id);s.getAcceleration().unmodify(id);s.getDeceleration().unmodify(id);s.getTurnAcceleration().unmodify(id);s.getMaxTurnRate().unmodify(id);s.getBallisticWeaponDamageMult().unmodify(id);s.getEnergyWeaponDamageMult().unmodify(id);s.getMissileWeaponDamageMult().unmodify(id);s.getFluxDissipation().unmodify(id);s.getBeamPDWeaponRangeBonus().unmodify(id);s.getNonBeamPDWeaponRangeBonus().unmodify(id);s.getArmorBonus().unmodify(id);s.getDynamic().getMod(Stats.getSurveyCostReductionId(Commodities.HEAVY_MACHINERY)).unmodify(id);s.getDynamic().getMod(Stats.SALVAGE_VALUE_MULT_MOD).unmodify(id);s.getSuppliesPerMonth().unmodify(id);s.getSensorProfile().unmodify(id);s.getDynamic().getMod(Stats.FLEET_GROUND_SUPPORT).unmodify(id);s.getFighterRefitTimeMult().unmodify(id);s.getFuelUseMod().unmodify(id);s.getCrewLossMult().unmodify(id);s.getDynamic().getStat(Stats.FIGHTER_CREW_LOSS_MULT).unmodify(id);s.getBaseCRRecoveryRatePercentPerDay().unmodify(id);s.getProjectileSpeedMult().unmodify(id);s.getMissileAmmoBonus().unmodify(id);s.getAutofireAimAccuracy().unmodify(id);s.getWeaponMalfunctionChance().unmodify(id);s.getEngineMalfunctionChance().unmodify(id);s.getShieldDamageTakenMult().unmodify(id);s.getCombatWeaponRepairTimeMult().unmodify(id);s.getCombatEngineRepairTimeMult().unmodify(id);s.getPeakCRDuration().unmodify(id);s.getDynamic().getMod(Stats.ELECTRONIC_WARFARE_FLAT).unmodify(id);s.getSensorStrength().unmodify(id);s.getCargoMod().unmodify(id);s.getHullBonus().unmodify(id);}
 public static void damage(MutableShipStatsAPI s,String id,float percent){s.getBallisticWeaponDamageMult().modifyPercent(id,percent);s.getEnergyWeaponDamageMult().modifyPercent(id,percent);s.getMissileWeaponDamageMult().modifyPercent(id,percent);}
}
