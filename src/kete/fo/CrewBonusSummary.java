package kete.fo;

import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.*;
import java.util.*;
import java.util.function.Function;

/** Read-only view of the crew modifiers already applied by the production refresh path. */
public final class CrewBonusSummary {
 private CrewBonusSummary(){}
 static final int PERCENT=0,POINTS=1,FLAT=2,REDUCTION=3;
 static class Stat {
  final String label;final int kind;final Function<MutableShipStatsAPI,Object> read;
  Stat(String l,int k,Function<MutableShipStatsAPI,Object> r){label=l;kind=k;read=r;}
 }
 static Stat s(String l,Function<MutableShipStatsAPI,Object> r){return new Stat(l,PERCENT,r);}
 static final List<Stat> STATS=Arrays.asList(
  s("Maximum speed",x->x.getMaxSpeed()),s("Acceleration",x->x.getAcceleration()),s("Deceleration",x->x.getDeceleration()),s("Turn acceleration",x->x.getTurnAcceleration()),s("Maximum turn rate",x->x.getMaxTurnRate()),
  s("Ballistic weapon damage",x->x.getBallisticWeaponDamageMult()),s("Energy weapon damage",x->x.getEnergyWeaponDamageMult()),s("Missile weapon damage",x->x.getMissileWeaponDamageMult()),s("Flux capacity",x->x.getFluxCapacity()),s("Flux dissipation",x->x.getFluxDissipation()),
  s("Beam PD range",x->x.getBeamPDWeaponRangeBonus()),s("Non-beam PD range",x->x.getNonBeamPDWeaponRangeBonus()),s("Armour",x->x.getArmorBonus()),s("Hull integrity",x->x.getHullBonus()),
  new Stat("Survey machinery requirement",REDUCTION,x->x.getDynamic().getMod(Stats.getSurveyCostReductionId(Commodities.HEAVY_MACHINERY))),new Stat("Salvage-gantry contribution",POINTS,x->x.getDynamic().getMod(Stats.SALVAGE_VALUE_MULT_MOD)),
  s("Monthly supply maintenance",x->x.getSuppliesPerMonth()),s("Sensor profile",x->x.getSensorProfile()),new Stat("Ground support",FLAT,x->x.getDynamic().getMod(Stats.FLEET_GROUND_SUPPORT)),
  s("Fighter replacement time",x->x.getFighterRefitTimeMult()),s("Fuel consumption",x->x.getFuelUseMod()),s("Ship crew losses",x->x.getCrewLossMult()),s("Carrier fighter crew-loss modifier",x->x.getDynamic().getStat(Stats.FIGHTER_CREW_LOSS_MULT)),
  new Stat("Maximum CR",POINTS,x->x.getMaxCombatReadiness()),s("CR recovery rate",x->x.getBaseCRRecoveryRatePercentPerDay()),s("Campaign hull repair rate",x->x.getRepairRatePercentPerDay()),new Stat("Maximum burn",FLAT,x->x.getMaxBurnLevel()),
  s("Projectile speed",x->x.getProjectileSpeedMult()),s("Missile ammunition",x->x.getMissileAmmoBonus()),s("Missile maximum speed",x->x.getMissileMaxSpeedBonus()),new Stat("Autofire accuracy",POINTS,x->x.getAutofireAimAccuracy()),
  s("Weapon malfunction chance",x->x.getWeaponMalfunctionChance()),s("Engine malfunction chance",x->x.getEngineMalfunctionChance()),s("Shield damage taken",x->x.getShieldDamageTakenMult()),s("Shield upkeep",x->x.getShieldUpkeepMult()),
  s("Weapon repair time",x->x.getCombatWeaponRepairTimeMult()),s("Engine repair time",x->x.getCombatEngineRepairTimeMult()),s("Peak-performance time",x->x.getPeakCRDuration()),new Stat("ECM contribution",FLAT,x->x.getDynamic().getMod(Stats.ELECTRONIC_WARFARE_FLAT)),
  s("Sensor strength",x->x.getSensorStrength()),s("Cargo capacity",x->x.getCargoMod()),s("Weapon turn rate",x->x.getWeaponTurnRateBonus()),s("Beam weapon turn rate",x->x.getBeamWeaponTurnRateBonus()),
  s("Phase activation cost",x->x.getPhaseCloakActivationCostBonus()),s("Phased movement speed",x->x.getDynamic().getMod(Stats.PHASE_CLOAK_SPEED_MOD)));
 static boolean crewId(String id,boolean fleetOnly){if(id==null)return false;if(id.startsWith(DossierEffects.FLEET)||id.startsWith("kete_fo_fleet_")||id.equals("kete_fo_event_navigation"))return true;return !fleetOnly&&(id.startsWith(DossierEffects.LOCAL)||id.startsWith("kete_bridge_")||id.startsWith("kete_fo_trait_")||id.equals(NamedCrewEffects.KEY)||id.equals("kete_fo_event_cr"));}
 static StatBonus filtered(Object source,boolean fleetOnly){return filtered(source,fleetOnly?1:0);}
 static boolean inScope(String id,int scope){return scope==2?crewId(id,false)&&!crewId(id,true):crewId(id,scope==1);}
 static StatBonus filtered(Object source,int scope){
  StatBonus out=new StatBonus();Map<String,MutableStat.StatMod> flats,percents,mults;
  if(source instanceof MutableStat){MutableStat v=(MutableStat)source;flats=v.getFlatMods();percents=v.getPercentMods();mults=v.getMultMods();}
  else if(source instanceof StatBonus){StatBonus v=(StatBonus)source;flats=v.getFlatBonuses();percents=v.getPercentBonuses();mults=v.getMultBonuses();}else return out;
  for(Map.Entry<String,MutableStat.StatMod> e:flats.entrySet())if(inScope(e.getKey(),scope))out.modifyFlat(e.getKey(),e.getValue().value);
  for(Map.Entry<String,MutableStat.StatMod> e:percents.entrySet())if(inScope(e.getKey(),scope))out.modifyPercent(e.getKey(),e.getValue().value);
  for(Map.Entry<String,MutableStat.StatMod> e:mults.entrySet())if(inScope(e.getKey(),scope))out.modifyMult(e.getKey(),e.getValue().value);
  return out;
 }
 static String number(float v){return FleetSupport.format(Math.abs(v));}
 static String signed(float v){return (v<0?"-":"+")+number(v);}
 static String effect(Stat stat,StatBonus value){
  if(stat.kind!=PERCENT){float v=value.computeEffective(0);if(Math.abs(v)<.00001f)return null;if(stat.kind==REDUCTION)v=-v;return signed(stat.kind==POINTS?v*100:v)+(stat.kind==POINTS?" pp":"");}
  float v=value.computeEffective(100)-100;if(Math.abs(v)<.0001f)return null;return signed(v)+"%";
 }
 public static List<String> applied(FleetMemberAPI member,boolean fleetOnly){List<String> out=new ArrayList<String>();if(member==null)return out;for(Stat stat:STATS){String value=effect(stat,filtered(stat.read.apply(member.getStats()),fleetOnly));if(value!=null)out.add(stat.label+": "+value);}return out;}
 public static List<String> ship(FleetMemberAPI member){
  List<String> out=new ArrayList<String>();if(member==null)return out;
  for(Stat stat:STATS){Object raw=stat.read.apply(member.getStats());String total=effect(stat,filtered(raw,0)),local=effect(stat,filtered(raw,2));if(total!=null||local!=null){String zero=stat.kind==PERCENT?"0%":stat.kind==POINTS?"0 pp":"0";out.add(stat.label+": "+(total==null?zero:total)+" (local "+(local==null?zero:local)+")");}}
  Map<Role,Plugin.Officer> leaders=FleetSupport.leaders();float fighterDamage=0,hull=0,bomberDamage=0,bomberSpeed=0,localFighter=0,localHull=0;
  if(!member.isMothballed()){
   if(leaders.containsKey(Role.FLIGHT))fighterDamage+=FleetSupport.strength(leaders.get(Role.FLIGHT));
   if(leaders.containsKey(Role.HANGAR))hull+=FleetSupport.strength(leaders.get(Role.HANGAR));
   for(Plugin.Officer o:Plugin.active(member)){float f=Affinity.factor(o,member.getStats(),member.getHullSpec().getHullSize())*Familiarity.factor(o,member);if(o.role==Role.FLIGHT){fighterDamage+=5*f;localFighter+=5*f;}if(o.role==Role.HANGAR){hull+=5*f;localHull+=5*f;}if(o.role==Role.STRIKE_COORDINATOR){bomberDamage+=5*f;bomberSpeed+=3*f;}}
  }
  if(member.getStats().getNumFighterBays().getModifiedValue()>0){if(fighterDamage>0)out.add("Fighter/bomber weapon damage: "+signed(fighterDamage)+"% (local "+signed(localFighter)+"%; spawned wings)");if(bomberDamage>0)out.add("Bomber weapon damage: "+signed(fighterDamage+bomberDamage)+"% (local "+signed(localFighter+bomberDamage)+"%; bomber wings only)");if(bomberSpeed>0)out.add("Bomber maximum speed: "+signed(bomberSpeed)+"% (local "+signed(bomberSpeed)+"%; bomber wings only)");if(hull>0)out.add("Fighter/bomber hull: "+signed(hull)+"% (local "+signed(localHull)+"%; spawned wings)");}
  return out;
 }
 public static List<String> fleet(){
  Map<String,Integer> groups=new TreeMap<String,Integer>();int carriers=0;for(FleetMemberAPI m:Plugin.members()){if(m.isFighterWing())continue;for(String line:applied(m,true))groups.put(line,groups.containsKey(line)?groups.get(line)+1:1);if(!m.isMothballed()&&m.getStats().getNumFighterBays().getModifiedValue()>0)carriers++;}
  List<String> out=new ArrayList<String>();for(Map.Entry<String,Integer> e:groups.entrySet())out.add(e.getKey()+" ("+e.getValue()+" ship(s))");
  Map<Role,Plugin.Officer> leaders=FleetSupport.leaders();if(carriers>0){for(Role role:new Role[]{Role.FLIGHT,Role.HANGAR,Role.SURGEON}){Plugin.Officer o=leaders.get(role);if(o==null)continue;float v=FleetSupport.strength(o);out.add((role==Role.FLIGHT?"Spawned wing weapon damage: "+signed(v):role==Role.HANGAR?"Spawned wing hull: "+signed(v):"Spawned wing crew-loss modifier: "+signed(-2*v))+"% ("+carriers+" carrier(s))");}}
  Plugin.Officer epidemiologist=leaders.get(Role.EPIDEMIOLOGIST),medic=leaders.get(Role.COMBAT_MEDIC);
  if(epidemiologist!=null)out.add("Non-combat crew losses: "+signed(-10*FleetSupport.strength(epidemiologist))+"% (whole fleet)");
  if(medic!=null)out.add("Raid marine casualties: "+signed(-10*FleetSupport.strength(medic))+"% (whole fleet)");
  return out;
 }
 public static List<String> conditions(FleetMemberAPI member){List<String> out=new ArrayList<String>();if(member==null)return out;if(member.getStats().getFuelUseMod().getMultBonus("kete_fo_event_navigation")!=null)out.add("Charted currents: temporary fuel reduction (seven-day event).");if(member.getStats().getMaxCombatReadiness().getFlatStatMod("kete_fo_event_cr")!=null)out.add("Exceptional maintenance: temporary maximum CR (seven-day event).");if(member.isMothballed())out.add("Local duties suspended: ship is mothballed.");else if(!Plugin.captain(member))out.add("Local duties suspended: an eligible captain is required.");for(Plugin.Officer o:Plugin.assigned(member.getId())){if(o.role.phaseRole()&&!member.getHullSpec().isPhase())out.add(o.person.getNameString()+": requires a phase hull.");int named=NamedCrew.index(o);if(Plugin.active(member).contains(o)){if(named==0)out.add(o.person.getNameString()+": repair burst triggers after taking damage; cooldown applies.");if(named==3)out.add(o.person.getNameString()+": emergency thrust triggers below hull threshold, once per battle.");if(Trait.list(o).contains(Trait.EXPLORER))out.add(o.person.getNameString()+": rare-event chance trait applies to eligible events, not ship stats.");}}
  return out;
 }
 /** Only used by the open Intel page; no campaign-wide polling or saved cache. */
 public static String signature(){StringBuilder b=new StringBuilder().append(Role.maxOfficers());Map<String,FleetMemberAPI> members=new HashMap<String,FleetMemberAPI>();for(FleetMemberAPI m:Plugin.members()){members.put(m.getId(),m);b.append(m.getId()).append(':').append(m.isMothballed()).append(':').append(m.getCaptain()==null?"":m.getCaptain().getId()).append(':').append(m.getHullSpec().getHullId()).append(':').append(m.getVariant().getHullMods()).append(m.getStats().getNumFighterBays().getModifiedValue()).append(m.getStats().getFuelUseMod().getMult()).append(m.getStats().getMaxCombatReadiness().getFlatMod());}if(Plugin.state()!=null)for(Plugin.Officer o:Plugin.state().roster)b.append('|').append(o.person.getId()).append(o.person.getNameString()).append(o.person.getPortraitSprite()).append(':').append(o.ship).append(':').append(o.role).append(':').append(o.advancement).append(':').append(o.affinity).append(':').append(Trait.list(o)).append(':').append(Familiarity.factor(o,members.get(o.ship)));return b.toString();}
}
