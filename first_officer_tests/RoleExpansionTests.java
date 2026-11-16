package kete.fo;
import java.util.*;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.loading.WingRole;
import com.fs.starfarer.api.impl.campaign.ids.Stats;

/** Exercises live role modifiers and the same assignment/spawn hooks used by the game. */
public class RoleExpansionTests extends BridgeCrewTests {
 static final Role[] NEW={Role.REACTOR_SPECIALIST,Role.PROPULSION_ENGINEER,Role.PHASE_SYSTEMS,Role.STRIKE_COORDINATOR,Role.MISSILE_SPECIALIST,Role.SHIELD_TECHNICIAN,Role.DAMAGE_CONTROL_CHIEF};
 static void stats(){
  for(float factor:new float[]{.5f,1f,1.3f,3.9f}){
   StatsMock s=new StatsMock();Role.REACTOR_SPECIALIST.applyScaled(s.api,HullSize.CRUISER,factor);
   close(s.api.getFluxCapacity().getModifiedValue(),100+4*factor,"reactor capacity scaling");close(s.api.getFluxDissipation().getModifiedValue(),100+2*factor,"reactor dissipation scaling");
   Role.PROPULSION_ENGINEER.applyScaled(s.api,HullSize.CRUISER,factor);
   close(s.api.getAcceleration().getModifiedValue(),100+3*factor,"propulsion acceleration");close(s.api.getDeceleration().getModifiedValue(),100+3*factor,"propulsion braking");close(s.api.getMaxTurnRate().getModifiedValue(),100+3*factor,"propulsion turn rate");close(s.api.getTurnAcceleration().getModifiedValue(),100+3*factor,"propulsion turn acceleration");close(s.api.getMaxSpeed().getModifiedValue(),100,"propulsion does not add top speed");
   Role.PHASE_SYSTEMS.applyScaled(s.api,HullSize.FRIGATE,factor);
   close(s.api.getPhaseCloakActivationCostBonus().computeEffective(100),100-4*factor,"phase activation cost");close(s.api.getDynamic().getMod(Stats.PHASE_CLOAK_SPEED_MOD).getMult(),1+.03f*factor,"phase speed uses vanilla multiplicative hook");
   Role.MISSILES.applyScaled(s.api,HullSize.CRUISER,factor);close(s.api.getMissileAmmoBonus().computeEffective(100),100+5*factor,"existing missile ammo preserved");close(s.api.getMissileMaxSpeedBonus().computeEffective(100),100,"old missile role has no speed extension");Role.MISSILE_SPECIALIST.applyScaled(s.api,HullSize.CRUISER,factor);close(s.api.getMissileMaxSpeedBonus().computeEffective(100),100+3*factor,"separate missile specialist speed");
   Role.SHIELDS.applyScaled(s.api,HullSize.CRUISER,factor);close(s.api.getShieldDamageTakenMult().getModifiedValue(),100-3*factor,"existing shield damage reduction preserved");close(s.api.getShieldUpkeepMult().getModifiedValue(),100,"old shield role has no upkeep extension");Role.SHIELD_TECHNICIAN.applyScaled(s.api,HullSize.CRUISER,factor);close(s.api.getShieldUpkeepMult().getModifiedValue(),100-3*factor,"separate shield technician upkeep");
   Role.REPAIRS.applyScaled(s.api,HullSize.CRUISER,factor);close(s.api.getHullBonus().computeEffective(100),100,"old repair role has no hull extension");Role.DAMAGE_CONTROL_CHIEF.applyScaled(s.api,HullSize.CRUISER,factor);close(s.api.getHullBonus().computeEffective(100),100+5*factor,"separate damage control chief hull");close(s.api.getCombatEngineRepairTimeMult().getModifiedValue(),100-5*factor,"existing repair bonus preserved");
   s.api.getFluxCapacity().modifyPercent("other_mod",20);Role.clear(s.api);
   close(s.api.getFluxCapacity().getModifiedValue(),120,"cleanup retains another mod");close(s.api.getFluxDissipation().getModifiedValue(),100,"reactor cleanup");close(s.api.getAcceleration().getModifiedValue(),100,"propulsion cleanup");close(s.api.getPhaseCloakActivationCostBonus().computeEffective(100),100,"phase cost cleanup");close(s.api.getDynamic().getMod(Stats.PHASE_CLOAK_SPEED_MOD).getMult(),1,"phase speed cleanup");close(s.api.getMissileMaxSpeedBonus().computeEffective(100),100,"missile speed cleanup");close(s.api.getShieldUpkeepMult().getModifiedValue(),100,"shield upkeep cleanup");close(s.api.getHullBonus().computeEffective(100),100,"hull bonus cleanup");
   // Fleet support uses separate IDs: cleanup must handle the added legacy-role stats too.
   for(Role r:new Role[]{Role.MISSILES,Role.SHIELDS,Role.REPAIRS}){r.applyScaled(s.api,HullSize.CRUISER,factor,"test-support");r.clearId(s.api,"test-support");}
   close(s.api.getMissileMaxSpeedBonus().computeEffective(100),100,"custom ID missile cleanup");close(s.api.getShieldUpkeepMult().getModifiedValue(),100,"custom ID shield cleanup");close(s.api.getHullBonus().computeEffective(100),100,"custom ID hull cleanup");
  }
 }
 static void assignment(){reset();Ship a=new Ship("phase",HullSize.FRIGATE),b=new Ship("normal",HullSize.CRUISER);a.hull=proxy(ShipHullSpecAPI.class,(n,t,v)->n.equals("isPhase")?true:n.equals("getHullSize")?HullSize.FRIGATE:null);
  Plugin.Officer p=officer(Role.PHASE_SYSTEMS);ok(Plugin.validateAssignment(p,b.api).contains("phase"),"Intel rejects nonphase hull");ok(RefitAssignments.validate(p,b.api,b.variant).contains("phase"),"Refit rejects nonphase hull");ok(RefitAssignments.validate(p,a.api,a.variant)==null,"Refit permits phase hull");ok(Plugin.assign(p,a.api)==null,"Intel permits phase hull");close(a.stats.api.getPhaseCloakActivationCostBonus().computeEffective(100),96,"assigned phase role applies");close(b.stats.api.getPhaseCloakActivationCostBonus().computeEffective(100),100,"phase role does not leak across fleet");ok(!FleetSupport.leaders().containsKey(p.role),"new role excluded from fleet leaders");
  Plugin.Officer reactor=officer(Role.REACTOR_SPECIALIST);ok(Plugin.validateAssignment(reactor,a.api).contains("category"),"phase and reactor share existing engineering category");
  b.captain=a.captain;a.captain=person(true);Plugin.sync(false);ok(p.ship==null&&p.crewTransferWarning.contains("phase"),"captain transfer to nonphase hull reserves specialist");
  a.captain=b.captain;b.captain=person(true);Plugin.sync(false);ok(a.id.equals(p.ship),"specialist rejoins captain on eligible phase hull");
  p.ship=b.id;CaptainCrew.bind(p,b.api);ok(!Plugin.active(b.api).contains(p),"incompatible saved assignment inactive");ok(OfficerRow.duty(p).contains("requires a phase"),"inactive UI gives phase restriction");
  for(Role r:NEW){ok(Role.recruitable().contains(r),"new role in recruitment pool");ok(r.shipOnly(),"new role has ship-only scope");ok(!OfficerRow.shortBonus(r).isEmpty(),"new role has UI bonus text");ok(!r.background.isEmpty(),"new role has recruitment story");ok(Progression.relevant(r,"battle"),"new role uses battle progression");}
  ok(Role.HANGAR.ordinal()==26,"legacy enum order retained");ok(Role.maxOfficers()==6,"configurable default capacity preserved");
  b.captain=person(false);Plugin.Officer strike=officer(Role.STRIKE_COORDINATOR);b.stats.api.getNumFighterBays().setBaseValue(0);ok(Plugin.validateAssignment(strike,b.api).contains("fighter bays"),"strike requires carrier");ok(RefitAssignments.validate(strike,b.api,b.variant).contains("fighter bays"),"Refit strike requires carrier");
  Random random=new Random(6);Set<Role> generated=new HashSet<Role>();for(int i=0;i<10000;i++)generated.add(Affinity.chooseRole(null,random));for(Role r:NEW)ok(generated.contains(r),"new role actually generated");
 }
 static void separateRoles(){
  for(Role role:new Role[]{Role.MISSILE_SPECIALIST,Role.SHIELD_TECHNICIAN,Role.DAMAGE_CONTROL_CHIEF}){
   reset();Ship ship=new Ship("new-role",HullSize.CRUISER);Plugin.Officer o=officer(role);
   ok(Plugin.assign(o,ship.api)==null,"separate new role can be assigned");
   ok(!FleetSupport.leaders().containsKey(role),"separate new role has no fleet support");
   Role legacy=role==Role.MISSILE_SPECIALIST?Role.MISSILES:role==Role.SHIELD_TECHNICIAN?Role.SHIELDS:Role.REPAIRS;
   Plugin.Officer old=officer(legacy);ok(Plugin.validateAssignment(old,ship.api).contains("category"),"legacy and new roles retain category conflict");
   if(role==Role.MISSILE_SPECIALIST){close(ship.stats.api.getMissileMaxSpeedBonus().computeEffective(100),103,"new missile role live speed");close(ship.stats.api.getMissileAmmoBonus().computeEffective(100),100,"new missile role does not inherit old ammo bonus");}
   if(role==Role.SHIELD_TECHNICIAN){close(ship.stats.api.getShieldUpkeepMult().getModifiedValue(),97,"new shield role live upkeep");close(ship.stats.api.getShieldDamageTakenMult().getModifiedValue(),100,"new shield role does not inherit old damage reduction");}
   if(role==Role.DAMAGE_CONTROL_CHIEF){close(ship.stats.api.getHullBonus().computeEffective(100),105,"new chief live hull");close(ship.stats.api.getCombatEngineRepairTimeMult().getModifiedValue(),100,"new chief does not inherit old repair bonus");}
   String savedId=o.person.getId();Plugin.state().version=5;Plugin.migrate(Plugin.state());ok(o.role==role&&savedId.equals(o.person.getId()),"migration preserves separate new role");
  }
 }
 static ShipAPI craft(StatsMock stats,WingRole role){FighterWingAPI wing=proxy(FighterWingAPI.class,(n,t,v)->n.equals("getRole")?role:null);return proxy(ShipAPI.class,(n,t,v)->n.equals("getMutableStats")?stats.api:n.equals("getWing")?wing:null);}
 static void bombers(){reset();Ship carrier=new Ship("carrier",HullSize.CRUISER),other=new Ship("other",HullSize.CRUISER);Plugin.Officer o=officer(Role.STRIKE_COORDINATOR);o.ship=carrier.id;
  ShipAPI source=proxy(ShipAPI.class,(n,t,v)->n.equals("getFleetMember")?carrier.api:n.equals("getMutableStats")?carrier.stats.api:null);Link link=new Link();StatsMock bomber=new StatsMock(),fighter=new StatsMock();ShipAPI bomb=craft(bomber,WingRole.BOMBER),interceptor=craft(fighter,WingRole.INTERCEPTOR);
  link.applyEffectsToFighterSpawnedByShip(bomb,source,Plugin.MOD);close(bomber.api.getMissileWeaponDamageMult().getModifiedValue(),105,"bomber ordnance damage");close(bomber.api.getBallisticWeaponDamageMult().getModifiedValue(),105,"bomber guns damage");close(bomber.api.getMaxSpeed().getModifiedValue(),103,"bomber speed");
  link.applyEffectsToFighterSpawnedByShip(bomb,source,Plugin.MOD);close(bomber.api.getMissileWeaponDamageMult().getModifiedValue(),105,"repeated spawn does not stack");link.applyEffectsToFighterSpawnedByShip(interceptor,source,Plugin.MOD);close(fighter.api.getMaxSpeed().getModifiedValue(),100,"interceptors excluded");close(fighter.api.getEnergyWeaponDamageMult().getModifiedValue(),100,"interceptor weapons excluded");
  ShipAPI unrelated=proxy(ShipAPI.class,(n,t,v)->n.equals("getFleetMember")?other.api:n.equals("getMutableStats")?other.stats.api:null);StatsMock elsewhere=new StatsMock();link.applyEffectsToFighterSpawnedByShip(craft(elsewhere,WingRole.BOMBER),unrelated,Plugin.MOD);close(elsewhere.api.getMaxSpeed().getModifiedValue(),100,"other carrier excluded");
  o.advancement=2;Familiarity.history(o).put(carrier.captain.getId(),250f);link.applyEffectsToFighterSpawnedByShip(bomb,source,Plugin.MOD);close(bomber.api.getMaxSpeed().getModifiedValue(),110.8f,"bomber advancement and familiarity scale once");
  CaptainCrew.unassign(o);link.applyEffectsToFighterSpawnedByShip(bomb,source,Plugin.MOD);close(bomber.api.getMaxSpeed().getModifiedValue(),100,"reused bomber clears departed coordinator");close(bomber.api.getMissileWeaponDamageMult().getModifiedValue(),100,"reused bomber clears old damage");
 }
 public static void main(String[] args){init();stats();assignment();separateRoles();bombers();System.out.println("PASS: "+checks+" role expansion stats, scope, eligibility, recruitment and bomber checks");}
}
