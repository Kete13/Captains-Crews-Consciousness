package legendaryhulls;
import java.lang.reflect.*;
import java.util.*;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.fleet.*;
import org.lwjgl.util.vector.Vector2f;
import org.json.JSONObject;

/** Exercises the compiled production classes with API proxies; does not emulate the combat engine. */
public class HeroTests {
 static int checks=0;
 interface Call { Object run(Object[] args); }
 static class Mock implements InvocationHandler {
  Map<String,Object> values=new HashMap<String,Object>();
  Object proxy;
  Mock(Class<?> type) { proxy=Proxy.newProxyInstance(type.getClassLoader(),new Class[]{type},this); }
  Mock put(String method,Object value){values.put(method,value);return this;}
  public Object invoke(Object p,Method m,Object[] args) {
   if(m.getName().equals("equals"))return p==args[0];
   if(m.getName().equals("hashCode"))return System.identityHashCode(p);
   if(m.getName().equals("toString"))return "Mock";
   Object value=values.get(m.getName());
   if(value instanceof Call)return ((Call)value).run(args);
   if(value!=null)return value;
   Class<?> type=m.getReturnType();
   if(type==boolean.class)return false;
   if(type==float.class)return 0f;
   if(type==int.class)return 0;
   if(type==long.class)return 0L;
   if(type==double.class)return 0d;
   return null;
  }
 }
 static class Stats extends Mock {
  Map<String,MutableStat> stats=new HashMap<String,MutableStat>();
  Map<String,StatBonus> bonuses=new HashMap<String,StatBonus>();
  Stats(){super(MutableShipStatsAPI.class);}
  public Object invoke(Object p,Method m,Object[] args) {
   if(m.getReturnType()==MutableStat.class) {
    if(!stats.containsKey(m.getName()))stats.put(m.getName(),new MutableStat(100f));
    return stats.get(m.getName());
   }
   if(m.getReturnType()==StatBonus.class) {
    if(!bonuses.containsKey(m.getName()))bonuses.put(m.getName(),new StatBonus());
    return bonuses.get(m.getName());
   }
   return super.invoke(p,m,args);
  }
  MutableShipStatsAPI api(){return (MutableShipStatsAPI)proxy;}
  float get(String name){return stats.get(name).getModifiedValue();}
 }
 static class Ship extends Mock {
  Stats s=new Stats();
  Map<String,Object> data=new HashMap<String,Object>();
  List<Object> listeners=new ArrayList<Object>();
  Mock spec=new Mock(ShipHullSpecAPI.class);
  Ship(String id,int owner){
   super(ShipAPI.class);spec.put("getHullId",id);
   put("getHullSpec",spec.proxy);put("getMutableStats",s.proxy);put("getCustomData",data);
   put("getLocation",new Vector2f());put("getOwner",owner);put("isAlive",true);put("getHullLevel",1f);
   put("getAllWeapons",new ArrayList<WeaponAPI>());
   put("setCustomData",new Call(){public Object run(Object[] a){data.put((String)a[0],a[1]);return null;}});
   put("addListener",new Call(){public Object run(Object[] a){listeners.add(a[0]);return null;}});
   put("hasListenerOfClass",new Call(){public Object run(Object[] a){for(Object l:listeners)if(((Class<?>)a[0]).isInstance(l))return true;return false;}});
  }
  ShipAPI api(){return (ShipAPI)proxy;}
 }
 static void eq(float actual,float expected,String message){checks++;if(Math.abs(actual-expected)>0.001f)throw new AssertionError(message+": "+actual+" expected "+expected);}
 static void yes(boolean b,String msg){checks++;if(!b)throw new AssertionError(msg);}
 public static void main(String[] args)throws Exception{
  Mock engine=new Mock(CombatEngineAPI.class);Global.setCombatEngine((CombatEngineAPI)engine.proxy);
  HeroHullmod mod=new HeroHullmod();
  Ship unbroken=new Ship("lh_unbroken",0);
  mod.advanceInCombat(unbroken.api(),1f);eq(unbroken.s.get("getHullDamageTakenMult"),100f,"Unbroken pristine");
  unbroken.put("getHullLevel",0.75f);mod.advanceInCombat(unbroken.api(),1f);
  eq(unbroken.s.get("getArmorDamageTakenMult"),92.5f,"Unbroken half bonus");eq(unbroken.s.get("getBallisticRoFMult"),105f,"Unbroken half fire rate");
  unbroken.put("getHullLevel",0.2f);mod.advanceInCombat(unbroken.api(),1f);eq(unbroken.s.get("getHullDamageTakenMult"),85f,"Unbroken cap");
  eq(unbroken.s.get("getBallisticRoFMult"),110f,"Unbroken fire-rate cap");
  mod.advanceInCombat(unbroken.api(),1f);eq(unbroken.s.get("getHullDamageTakenMult"),85f,"No per-frame stacking");
  engine.put("isPaused",true);unbroken.put("getHullLevel",1f);mod.advanceInCombat(unbroken.api(),1f);eq(unbroken.s.get("getHullDamageTakenMult"),85f,"Pause freezes effects");engine.put("isPaused",false);
  Stats tide=new Stats();mod.applyEffectsBeforeShipCreation(ShipAPI.HullSize.CAPITAL_SHIP,tide.api(),"lh_tides");
  eq(tide.get("getMaxTurnRate"),125f,"Tides turn rate");eq(tide.get("getAcceleration"),120f,"Tides acceleration");
  yes(!tide.stats.containsKey("getMaxSpeed"),"Tides does not alter maximum speed");
  Stats horizon=new Stats();mod.applyEffectsBeforeShipCreation(ShipAPI.HullSize.CRUISER,horizon.api(),"lh_horizon");
  eq(horizon.bonuses.get("getPeakCRDuration").computeEffective(100f),150f,"Horizon endurance");eq(horizon.get("getCombatEngineRepairTimeMult"),80f,"Horizon 25% faster repair");
  Ship widow=new Ship("lh_widows_wake",0),enemy=new Ship("enemy",1);
  Mock flux=new Mock(FluxTrackerAPI.class);flux.put("isOverloaded",true);enemy.put("getFluxTracker",flux.proxy);enemy.put("getLocation",new Vector2f(900,0));widow.put("getShipTarget",enemy.proxy);
  mod.advanceInCombat(widow.api(),1f);eq(widow.s.get("getMaxSpeed"),120f,"Widow overload bonus");
  enemy.put("getLocation",new Vector2f(1001,0));mod.advanceInCombat(widow.api(),1f);eq(widow.s.get("getMaxSpeed"),100f,"Widow range removal");
  enemy.put("getLocation",new Vector2f(900,0));enemy.put("getOwner",0);mod.advanceInCombat(widow.api(),1f);eq(widow.s.get("getMaxSpeed"),100f,"Widow rejects allies");
  enemy.put("getOwner",1);widow.put("getShipTarget",null);mod.advanceInCombat(widow.api(),1f);eq(widow.s.get("getMaxSpeed"),100f,"Widow null target safe");
  final List<Float> empApplied=new ArrayList<Float>();
  engine.put("applyDamage",new Call(){public Object run(Object[] a){empApplied.add((Float)a[5]);eq((Float)a[3],0f,"Supplemental EMP causes no ordinary damage");return null;}});
  Mock empDamage=new Mock(DamageAPI.class);empDamage.put("getFluxComponent",100f);
  HeroHullmod.EmpBonus empBonus=new HeroHullmod.EmpBonus(widow.api());Mock empShot=new Mock(DamagingProjectileAPI.class);
  empBonus.modifyDamageDealt(empShot.proxy,enemy.api(),(DamageAPI)empDamage.proxy,new Vector2f(),false);
  empBonus.modifyDamageDealt(empShot.proxy,enemy.api(),(DamageAPI)empDamage.proxy,new Vector2f(),false);
  eq(empApplied.get(0),25f,"EMP supplemental amount");eq(empApplied.get(1),25f,"EMP does not compound on repeat hits");
  empBonus.modifyDamageDealt("lh_emp_bonus",enemy.api(),(DamageAPI)empDamage.proxy,new Vector2f(),false);
  yes(empApplied.size()==2,"Marked EMP supplement cannot recurse");
  Ship ledger=new Ship("lh_red_ledger",0);ledger.put("getShipTarget",enemy.proxy);
  Mock gun=new Mock(WeaponAPI.class);gun.put("getType",WeaponAPI.WeaponType.BALLISTIC).put("getRange",1000f).put("getShip",ledger.proxy);
  ledger.put("getAllWeapons",Arrays.asList((WeaponAPI)gun.proxy));
  HeroHullmod.Ledger l=new HeroHullmod.Ledger(ledger.api());l.advance(1.5f);eq(l.bonus(),0.075f,"Ledger reaches half strength in 1.5 seconds");l.advance(20f);eq(l.bonus(),0.15f,"Ledger cap");
  Mock projectile=new Mock(DamagingProjectileAPI.class);projectile.put("getWeapon",gun.proxy);
  Mock damage=new Mock(DamageAPI.class);MutableStat hit=new MutableStat(100f);damage.put("getModifier",hit);
  l.modifyDamageDealt(projectile.proxy,enemy.api(),(DamageAPI)damage.proxy,new Vector2f(),true);eq(hit.getModifiedValue(),115f,"Ledger correct target damage");
  hit.unmodify("lh_ledger");Ship other=new Ship("other",1);
  l.modifyDamageDealt(projectile.proxy,other.api(),(DamageAPI)damage.proxy,new Vector2f(),false);eq(hit.getModifiedValue(),100f,"Ledger stray shot no bonus");
  ledger.put("getShipTarget",other.proxy);l.advance(1f);eq(l.bonus(),0.05f,"New target starts its own fast ramp");
  other.put("getLocation",new Vector2f(3000,0));l.advance(8f);eq(l.bonus(),0f,"Ledger fully fades after eight seconds out of range");
  ledger.put("getShipTarget",enemy.proxy);HeroHullmod.Ledger retained=new HeroHullmod.Ledger(ledger.api());
  retained.advance(3f);eq(retained.bonus(),0.15f,"Ledger full strength at three seconds");
  enemy.put("getLocation",new Vector2f(3000,0));retained.advance(4f);eq(retained.bonus(),0.075f,"Half strength remains after four seconds out of range");
  enemy.put("getLocation",new Vector2f(900,0));retained.advance(0.5f);eq(retained.bonus(),0.10f,"Re-entering range resumes from retained progress");
  ledger.put("getShipTarget",other.proxy);retained.advance(1f);eq(retained.bonus(),0f,"Old charge cannot transfer to a different out-of-range target");
  ledger.put("getShipTarget",enemy.proxy);retained.advance(0f);eq(retained.bonus(),0.08125f,"Switching back retains that enemy's decaying solution");
  ledger.put("getShipTarget",null);retained.advance(8f);ledger.put("getShipTarget",enemy.proxy);retained.advance(0f);eq(retained.bonus(),0f,"Unselected target solution eventually expires");
  Ship carrier=new Ship("lh_lamplighter",0),fighter=new Ship("fighter",0);fighter.put("isFighter",true);
  Mock wing=new Mock(FighterWingAPI.class);wing.put("getSourceShip",carrier.proxy).put("isReturning",true);fighter.put("getWing",wing.proxy);
  HeroHullmod.Guidance g=new HeroHullmod.Guidance();g.advance(carrier.api(),Arrays.asList(fighter.api()));
  eq(fighter.s.get("getMaxSpeed"),130f,"Returning fighter speed");eq(fighter.s.get("getHullDamageTakenMult"),80f,"Returning fighter protection");
  fighter.put("getLocation",new Vector2f(1500,0));g.advance(carrier.api(),Arrays.asList(fighter.api()));eq(fighter.s.get("getMaxSpeed"),100f,"Guidance radius cleanup");
  fighter.put("getLocation",new Vector2f());g.advance(carrier.api(),Arrays.asList(fighter.api()));carrier.put("isAlive",false);
  new HeroHullmod.ReturnWatch(fighter.api()).advance(1f);eq(fighter.s.get("getHullDamageTakenMult"),100f,"Carrier destruction cleanup without carrier advance");
  testNewHeroes();
  testLegend();
  testCampaign();
  testNewPassives();
  RecruitmentTests.run();
  System.out.println("PASS: "+checks+" behavioural checks against compiled production classes. Full game runtime not exercised.");
 }
 static void testCaptains() {
  final Mock person=new Mock(com.fs.starfarer.api.characters.PersonAPI.class);
  person.put("setName",new Call(){public Object run(Object[] a){person.values.put("name",a[0]);return null;}});
  person.put("setPortraitSprite",new Call(){public Object run(Object[] a){person.values.put("getPortraitSprite",a[0]);return null;}});
  final int[] created={0};Mock factory=new Mock(FactoryAPI.class);
  factory.put("createPerson",new Call(){public Object run(Object[] a){created[0]++;return person.proxy;}});
  Global.setFactory((FactoryAPI)factory.proxy);
  final Mock member=new Mock(FleetMemberAPI.class);
  member.put("setCaptain",new Call(){public Object run(Object[] a){member.values.put("getCaptain",a[0]);return null;}});
  LegendaryCaptains.assignForMission((FleetMemberAPI)member.proxy,11);
  yes(((com.fs.starfarer.api.characters.FullName)person.values.get("name")).getFirst().equals("Basilio"),"Captain name assigned");
  yes(((String)person.values.get("getPortraitSprite")).endsWith("12_basilio_quill.png"),"Correct portrait assigned");
  LegendaryCaptains.assignForMission((FleetMemberAPI)member.proxy,-1);
  eq(created[0],1f,"Invalid hero does not create a captain");
  final List<String> textures=new ArrayList<String>();
  Mock portraitSettings=new Mock(SettingsAPI.class);
  portraitSettings.put("loadTexture",new Call(){public Object run(Object[] a){textures.add((String)a[0]);return null;}});
  Global.setSettings((SettingsAPI)portraitSettings.proxy);
  LegendaryCaptains.assignForMission((FleetMemberAPI)member.proxy,9);
  eq(created[0],2f,"Mission flagship gets a fresh captain");
  yes(((com.fs.starfarer.api.characters.FullName)person.values.get("name")).getFirst().equals("Sevrin"),"Mission flagship gets intended captain");
  yes(textures.size()==1 && textures.get(0).endsWith("10_sevrin_vale.png"),"Mission portrait explicitly loaded");
  for(int i=0;i<12;i++) {
   member.values.remove("getCaptain");
   LegendaryCaptains.assignForMission((FleetMemberAPI)member.proxy,i);
   yes(person.values.get("getPortraitSprite")!=null,"Mission portrait assigned for hero "+i);
  }
  eq(textures.size(),13f,"Every hero portrait preloaded in mission path");
  Mock mission=new Mock(com.fs.starfarer.api.mission.MissionDefinitionAPI.class);
  mission.put("getDefaultCommander",person.proxy);
  LegendaryCaptains.setMissionCommander((com.fs.starfarer.api.mission.MissionDefinitionAPI)mission.proxy,0);
  yes(((String)person.values.get("getPortraitSprite")).endsWith("01_irena_voss.png"),"Mission default commander portrait matches flagship");
 }
 static void testNewPassives() {
  NewLegends mod=new NewLegends(); Stats phase=new Stats();
  mod.applyEffectsBeforeShipCreation(ShipAPI.HullSize.CRUISER,phase.api(),"lh_silent_running");
  eq(phase.bonuses.get("getPhaseCloakUpkeepCostBonus").computeEffective(100f),75f,"Phase upkeep reduced 25 percent");
  eq(phase.bonuses.get("getPeakCRDuration").computeEffective(100f),120f,"Phase peak time extended 20 percent");
  yes(!phase.bonuses.containsKey("getPhaseCloakActivationCostBonus"),"Activation cost unchanged");
  Stats cargo=new Stats();mod.applyEffectsBeforeShipCreation(ShipAPI.HullSize.CAPITAL_SHIP,cargo.api(),"lh_royal_charter");
  eq(cargo.bonuses.get("getCargoMod").computeEffective(100f),120f,"Cargo increased 20 percent");
  eq(cargo.get("getMaxBurnLevel"),101f,"One flat burn level");
  yes(!cargo.stats.containsKey("getMaxSpeed"),"No combat speed change");
  Ship fighter=new Ship("talon",0);fighter.put("isFighter",true);Ship carrier=new Ship("lh_the_ark",0);
  mod.applyEffectsToFighterSpawnedByShip(fighter.api(),carrier.api(),"lh_sanctuary");
  eq(fighter.s.bonuses.get("getHullBonus").computeEffective(100f),125f,"Fighter hull increased");
  eq(fighter.s.bonuses.get("getArmorBonus").computeEffective(100f),125f,"Fighter armour increased");
  mod.applyEffectsToFighterSpawnedByShip(fighter.api(),carrier.api(),"lh_sanctuary");
  eq(fighter.s.bonuses.get("getHullBonus").computeEffective(100f),125f,"Repeat spawn callback cannot stack");
  Ship replacement=new Ship("talon",0);replacement.put("isFighter",true);
  mod.applyEffectsToFighterSpawnedByShip(replacement.api(),carrier.api(),"lh_sanctuary");
  eq(replacement.s.bonuses.get("getHullBonus").computeEffective(100f),125f,"Replacement fighter receives bonus");
  yes(HeroCampaign.HERO.length==12 && HeroCampaign.BASE.length==12 && HeroCampaign.NAME.length==12,"Twelve campaign entries aligned");
  yes(HeroCampaign.heroIndex("lh_kings_ransom_default_D")==11,"Damaged new hull identity resolves");
 }
 static void testNewHeroes(){
  Ship after=new Ship("lh_afterimage",0);Mock system=new Mock(ShipSystemAPI.class);after.put("getSystem",system.proxy);
  eq(PhaseEcho.update(after.api(),1f),0f,"Afterimage idle has no overcharge");
  system.put("isActive",true);PhaseEcho.update(after.api(),0.1f);
  eq(after.s.get("getEnergyWeaponDamageMult"),100f,"No bonus during first jump");
  system.put("isActive",false);eq(PhaseEcho.update(after.api(),0.1f),3f,"Finished jump starts three-second echo");
  eq(after.s.get("getEnergyWeaponDamageMult"),120f,"Phase Echo damage bonus");
  eq(after.s.bonuses.get("getEnergyWeaponFluxCostMod").computeEffective(100f),120f,"Phase Echo costs corresponding extra firing flux");
  eq(PhaseEcho.update(after.api(),2f),1f,"Phase Echo counts down");
  system.put("isActive",true);PhaseEcho.update(after.api(),0.1f);system.put("isActive",false);
  eq(PhaseEcho.update(after.api(),0.1f),3f,"Further jump refreshes rather than adding duration");
  eq(after.s.get("getEnergyWeaponDamageMult"),120f,"Repeated jump does not stack damage");
  PhaseEcho.update(after.api(),3.1f);eq(after.s.get("getEnergyWeaponDamageMult"),100f,"Expired echo removes damage bonus");
  eq(after.s.bonuses.get("getEnergyWeaponFluxCostMod").computeEffective(100f),100f,"Expired echo removes flux penalty too");
  Ship wolf=new Ship("lh_bloodhound",0),sunder=new Ship("lh_headsman_default_D",0),enemy=new Ship("target",1);
  sunder.put("getLocation",new Vector2f(1200f,0));
  yes(HuntingPair.update(wolf.api(),Arrays.asList(wolf.api(),sunder.api())),"Hunting Pair includes range boundary and damaged partner");
  eq(wolf.s.get("getFluxDissipation"),110f,"Wolf gets pair dissipation");
  HuntingPair.update(sunder.api(),Arrays.asList(wolf.api(),sunder.api()));eq(sunder.s.get("getFluxDissipation"),110f,"Sunder gets pair dissipation");
  HuntingPair.update(wolf.api(),Arrays.asList(wolf.api(),sunder.api(),sunder.api()));eq(wolf.s.get("getFluxDissipation"),110f,"Pair aura cannot stack");
  sunder.put("getLocation",new Vector2f(1201f,0));HuntingPair.update(wolf.api(),Arrays.asList(sunder.api()));eq(wolf.s.get("getFluxDissipation"),100f,"Aura removed out of range");
  sunder.put("getLocation",new Vector2f());sunder.put("isAlive",false);HuntingPair.update(wolf.api(),Arrays.asList(sunder.api()));eq(wolf.s.get("getFluxDissipation"),100f,"Lost partner gives no bonus");
  sunder.put("isAlive",true).put("getOwner",1);HuntingPair.update(wolf.api(),Arrays.asList(sunder.api()));eq(wolf.s.get("getFluxDissipation"),100f,"Enemy partner cannot activate aura");sunder.put("getOwner",0);
  Mock gun=new Mock(WeaponAPI.class);gun.put("getType",WeaponAPI.WeaponType.ENERGY).put("getShip",wolf.proxy);
  Mock projectile=new Mock(DamagingProjectileAPI.class);projectile.put("getWeapon",gun.proxy);
  Mock hit=new Mock(DamageAPI.class);MutableStat d=new MutableStat(100f);hit.put("getModifier",d);
  HunterWeapons.HitBonus hound=new HunterWeapons.HitBonus(wolf.api());
  hound.modifyDamageDealt(projectile.proxy,enemy.api(),(DamageAPI)hit.proxy,new Vector2f(),true);eq(d.getModifiedValue(),120f,"Wolf energy shield bonus");
  d.unmodify("lh_hunter_hit");hound.modifyDamageDealt(projectile.proxy,enemy.api(),(DamageAPI)hit.proxy,new Vector2f(),false);eq(d.getModifiedValue(),100f,"Wolf has no armour/hull bonus");
  gun.put("getType",WeaponAPI.WeaponType.BALLISTIC);hound.modifyDamageDealt(projectile.proxy,enemy.api(),(DamageAPI)hit.proxy,new Vector2f(),true);eq(d.getModifiedValue(),100f,"Wolf ballistic hit excluded");
  gun.put("getType",WeaponAPI.WeaponType.ENERGY).put("getShip",sunder.proxy);HunterWeapons.HitBonus headsman=new HunterWeapons.HitBonus(sunder.api());
  headsman.modifyDamageDealt(projectile.proxy,enemy.api(),(DamageAPI)hit.proxy,new Vector2f(),false);eq(d.getModifiedValue(),115f,"Sunder energy armour/hull bonus");
  d.unmodify("lh_hunter_hit");headsman.modifyDamageDealt(projectile.proxy,enemy.api(),(DamageAPI)hit.proxy,new Vector2f(),true);eq(d.getModifiedValue(),100f,"Sunder shield hit normal");
  gun.put("getShip",wolf.proxy);headsman.modifyDamageDealt(projectile.proxy,enemy.api(),(DamageAPI)hit.proxy,new Vector2f(),false);eq(d.getModifiedValue(),100f,"Unrelated projectile source excluded");
  gun.put("getShip",sunder.proxy);Mock beam=new Mock(BeamAPI.class);beam.put("getWeapon",gun.proxy);
  headsman.modifyDamageDealt(beam.proxy,enemy.api(),(DamageAPI)hit.proxy,new Vector2f(),false);eq(d.getModifiedValue(),115f,"Sunder energy beams supported");
 }
 static void testLegend() {
  final Set<String> tags=new HashSet<String>();
  Mock variant=new Mock(ShipVariantAPI.class);
  Mock spec=new Mock(ShipHullSpecAPI.class).put("getHullId","lh_unbroken");
  variant.put("getHullSpec",spec.proxy);
  variant.put("addTag",new Call(){public Object run(Object[] a){tags.add((String)a[0]);return null;}});
  ShipOfLegend legend=new ShipOfLegend();Stats stats=new Stats();stats.put("getVariant",variant.proxy);
  legend.applyEffectsBeforeShipCreation(ShipAPI.HullSize.CAPITAL_SHIP,stats.api(),"lh_ship_of_legend");
  yes(tags.contains("always_recoverable"),"Legend sets the exact native guaranteed recovery flag before combat");
  tags.clear();Ship ship=new Ship("lh_unbroken",0);ship.put("getVariant",variant.proxy);
  legend.applyEffectsAfterShipCreation(ship.api(),"lh_ship_of_legend");yes(tags.contains("always_recoverable"),"Combat ship variant protected");
  tags.clear();Mock member=new Mock(FleetMemberAPI.class);member.put("getVariant",variant.proxy);
  legend.advanceInCampaign((FleetMemberAPI)member.proxy,0f);yes(tags.contains("always_recoverable"),"Campaign variants protected on update");
  spec.put("getHullId","lh_unbroken_default_D");tags.clear();ShipOfLegend.protect((ShipVariantAPI)variant.proxy);
  yes(tags.contains("always_recoverable"),"Damaged hero variant protected");
  for(String hull:HeroCampaign.HERO){spec.put("getHullId",hull);tags.clear();ShipOfLegend.protect((ShipVariantAPI)variant.proxy);yes(tags.contains("always_recoverable"),"Every approved hero is protected: "+hull);}
  tags.clear();spec.put("getHullId","onslaught");ShipOfLegend.protect((ShipVariantAPI)variant.proxy);
  yes(tags.isEmpty(),"Ordinary vanilla ships are unaffected");ShipOfLegend.protect(null);
 }
 static void testCampaign()throws Exception{
  final Map<String,Object> persistent=new HashMap<String,Object>();
  Mock sector=new Mock(SectorAPI.class);sector.put("getPersistentData",persistent).put("getSeedString","test-sector");
  Mock clock=new Mock(CampaignClockAPI.class);
  clock.put("convertToDays",new Call(){public Object run(Object[] a){return a[0];}});
  sector.put("getClock",clock.proxy);
  Global.setSector((SectorAPI)sector.proxy);
  List<CampaignFleetAPI> fleets=new ArrayList<CampaignFleetAPI>();
  Fleet a=new Fleet("a","independent","omen");fleets.add(a.api());
  Mock location=new Mock(LocationAPI.class);location.put("getFleets",fleets);
  final List<CustomCampaignEntityAPI> wrecks=new ArrayList<CustomCampaignEntityAPI>();location.put("getCustomEntities",wrecks);
  sector.put("getAllLocations",Arrays.asList((LocationAPI)location.proxy));
  HeroCampaign script=new HeroCampaign();script.advance(1f);
  yes(!a.changed,"Fleets are never given hero ships at random");
  yes(HeroOwnership.claimed().isEmpty(),"Nothing counts as owned until the player has it");
  yes(HeroCampaign.heroIndex("lh_lamplighter_default_D")==3,"Damaged hero identity retained");
  Mock player=new Mock(CampaignFleetAPI.class);player.put("getFleetData",a.values.get("getFleetData"));sector.put("getPlayerFleet",player.proxy);
  script.advance(0f);// must not throw with a player fleet present
 }
 static class Fleet extends Mock {
  Mock member=new Mock(FleetMemberAPI.class),variant=new Mock(ShipVariantAPI.class);
  Object originalVariant,assignedVariant;boolean changed;
  Fleet(String id,String faction,String hull){
   super(CampaignFleetAPI.class);put("getId",id);
   put("getFaction",new Mock(FactionAPI.class).put("getId",faction).proxy);
   final Map<String,Object> memory=new HashMap<String,Object>();
   Mock mem=new Mock(com.fs.starfarer.api.campaign.rules.MemoryAPI.class);
   mem.put("getBoolean",new Call(){public Object run(Object[] a){return Boolean.TRUE.equals(memory.get(a[0]));}});
   mem.put("set",new Call(){public Object run(Object[] a){memory.put((String)a[0],a[1]);return null;}});put("getMemoryWithoutUpdate",mem.proxy);
   Mock spec=new Mock(ShipHullSpecAPI.class);spec.put("getHullId",hull);member.put("getHullSpec",spec.proxy).put("getId",id+"-member");
   member.put("getStats",new Stats().proxy);
   originalVariant=variant.proxy;variant.put("clone",variant.proxy);member.put("getVariant",variant.proxy);
   variant.put("setHullSpecAPI",new Call(){public Object run(Object[] a){variant.values.put("getHullSpec",a[0]);return null;}});
   member.put("setVariant",new Call(){public Object run(Object[] a){changed=true;assignedVariant=a[0];member.put("getHullSpec",variant.values.get("getHullSpec"));return null;}});
   member.put("setShipName",new Call(){public Object run(Object[] a){member.values.put("name",a[0]);return null;}});
   Mock data=new Mock(FleetDataAPI.class);data.put("getMembersListCopy",Arrays.asList((FleetMemberAPI)member.proxy));put("getFleetData",data.proxy);
  }
  CampaignFleetAPI api(){return (CampaignFleetAPI)proxy;}
 }
}
