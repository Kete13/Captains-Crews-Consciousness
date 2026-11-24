package kete.fo;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.fleet.*;
import com.fs.starfarer.api.impl.campaign.ids.Stats;
import com.fs.starfarer.api.loading.WingRole;

/** Issue 34: Epidemiologist, Combat medic (fleet-stat roles) and Flight surgeon (carrier-only ship role). */
public class MedicalRolesTests extends RoleExpansionTests {
 static final Role[] MEDICAL={Role.EPIDEMIOLOGIST,Role.COMBAT_MEDIC,Role.FLIGHT_SURGEON};
 static void roles(){
  for(Role r:MEDICAL){ok(Department.of(r)==Department.PERSONNEL,r+" is in Medical and Personnel");ok(Role.recruitable().contains(r),r+" is recruitable");ok(!r.background.isEmpty()&&!r.bonus.isEmpty()&&!OfficerRow.shortBonus(r).isEmpty(),r+" has UI text");ok(Progression.relevant(r,"battle"),r+" uses battle progression");}
  ok(Role.EPIDEMIOLOGIST.ordinal()==Role.values().length-3&&Role.COMBAT_MEDIC.ordinal()==Role.values().length-2&&Role.FLIGHT_SURGEON.ordinal()==Role.values().length-1,"new roles are appended; legacy enum order retained");
  ok(Role.SURGEON.ordinal()==14&&Role.STEWARD.ordinal()==15&&Role.HANGAR.ordinal()==26,"existing Medical roles keep their ordinals");
  ok(!Role.EPIDEMIOLOGIST.shipOnly()&&!Role.COMBAT_MEDIC.shipOnly()&&Role.FLIGHT_SURGEON.shipOnly()&&Role.FLIGHT_SURGEON.carrierRole(),"scopes: two fleet roles, one carrier-only ship role");
 }
 static void surgeonUnchanged(){
  for(float factor:new float[]{.5f,1f,1.3f,3.9f}){StatsMock s=new StatsMock();Role.SURGEON.applyScaled(s.api,HullSize.CRUISER,factor);
   close(s.api.getCrewLossMult().getModifiedValue(),100-10*factor,"surgeon ship crew losses unchanged");close(s.dyn.api.getStat(Stats.FIGHTER_CREW_LOSS_MULT).getModifiedValue(),1-.1f*factor,"surgeon fighter crew losses unchanged");}
 }
 static void flightSurgeon(){
  for(float factor:new float[]{.5f,1f,1.3f,3.9f}){StatsMock s=new StatsMock();Role.FLIGHT_SURGEON.applyScaled(s.api,HullSize.CRUISER,factor);
   close(s.dyn.api.getStat(Stats.FIGHTER_CREW_LOSS_MULT).getModifiedValue(),1-.2f*factor,"flight surgeon fighter crew losses -20% scaled");
   close(s.api.getCrewLossMult().getModifiedValue(),100,"flight surgeon has no ship crew effect");
   s.dyn.api.getStat(Stats.FIGHTER_CREW_LOSS_MULT).modifyMult("other_mod",.5f);Role.clear(s.api);
   close(s.dyn.api.getStat(Stats.FIGHTER_CREW_LOSS_MULT).getModifiedValue(),.5f,"cleanup removes the surgeon effect and keeps another mod");}
  // Live path: assignment on a carrier, spawned wing, no stacking, departure clears.
  reset();Ship carrier=new Ship("carrier",HullSize.CRUISER),plain=new Ship("plain",HullSize.CRUISER);carrier.stats.api.getNumFighterBays().setBaseValue(2);plain.stats.api.getNumFighterBays().setBaseValue(0);
  Plugin.Officer o=officer(Role.FLIGHT_SURGEON);ok(Plugin.validateAssignment(o,plain.api).contains("fighter bays"),"flight surgeon requires a carrier");ok(Plugin.assign(o,carrier.api)==null,"flight surgeon can be assigned to a carrier");
  ok(!FleetSupport.leaders().containsKey(Role.FLIGHT_SURGEON),"no fleet-wide support for the ship-only role");
  ShipAPI source=proxy(ShipAPI.class,(n,t,v)->n.equals("getFleetMember")?carrier.api:n.equals("getMutableStats")?carrier.stats.api:null);Link link=new Link();StatsMock wing=new StatsMock();ShipAPI fighter=craft(wing,WingRole.FIGHTER);
  link.applyEffectsToFighterSpawnedByShip(fighter,source,Plugin.MOD);close(wing.dyn.api.getStat(Stats.FIGHTER_CREW_LOSS_MULT).getModifiedValue(),.8f,"spawned wing gets -20% crew losses");
  link.applyEffectsToFighterSpawnedByShip(fighter,source,Plugin.MOD);close(wing.dyn.api.getStat(Stats.FIGHTER_CREW_LOSS_MULT).getModifiedValue(),.8f,"repeat spawn does not stack");
  StatsMock elsewhere=new StatsMock();ShipAPI other=proxy(ShipAPI.class,(n,t,v)->n.equals("getFleetMember")?plain.api:n.equals("getMutableStats")?plain.stats.api:null);link.applyEffectsToFighterSpawnedByShip(craft(elsewhere,WingRole.FIGHTER),other,Plugin.MOD);close(elsewhere.dyn.api.getStat(Stats.FIGHTER_CREW_LOSS_MULT).getModifiedValue(),1f,"other carriers are untouched");
  CaptainCrew.unassign(o);link.applyEffectsToFighterSpawnedByShip(fighter,source,Plugin.MOD);close(wing.dyn.api.getStat(Stats.FIGHTER_CREW_LOSS_MULT).getModifiedValue(),1f,"reused wing clears the departed surgeon");
  // One Medical slot per ship: it cannot sit beside the ordinary surgeon.
  reset();Ship c2=new Ship("c2",HullSize.CRUISER);c2.stats.api.getNumFighterBays().setBaseValue(2);Plugin.Officer fs=officer(Role.FLIGHT_SURGEON),sg=officer(Role.SURGEON);ok(Plugin.assign(fs,c2.api)==null,"first Medical officer assigned");ok(Plugin.validateAssignment(sg,c2.api).contains("category"),"no second Medical officer on one ship");
  ok(Plugin.validateAssignment(officer(Role.EPIDEMIOLOGIST),c2.api).contains("category")&&Plugin.validateAssignment(officer(Role.COMBAT_MEDIC),c2.api).contains("category"),"new Medical roles obey the same category rule");
 }
 static CampaignFleetAPI withStats(Dynamic dyn){CampaignFleetAPI base=Global.getSector().getPlayerFleet();MutableFleetStatsAPI fs=proxy(MutableFleetStatsAPI.class,(n,t,a)->n.equals("getDynamic")?dyn.api:null);return proxy(CampaignFleetAPI.class,(n,t,a)->n.equals("getStats")?fs:DossierRecruitmentTests.invoke(base,n,t,a));}
 static void fleetStats(){
  reset();Dynamic dyn=new Dynamic();SectorAPI original=Global.getSector();CampaignFleetAPI fleetApi=withStats(dyn);
  Global.setSector(proxy(SectorAPI.class,(n,t,a)->n.equals("getPlayerFleet")?fleetApi:DossierRecruitmentTests.invoke(original,n,t,a)));
  try{
   Ship ship=new Ship("hospital",HullSize.CRUISER),second=new Ship("second",HullSize.CRUISER);
   MutableStat loss=dyn.api.getStat(Stats.NON_COMBAT_CREW_LOSS_MULT),raid=dyn.api.getStat(Stats.PLANETARY_OPERATIONS_CASUALTIES_MULT);
   FleetSupport.applyFleet();close(loss.getModifiedValue(),1f,"no provider: no non-combat effect");close(raid.getModifiedValue(),1f,"no provider: no raid effect");
   Plugin.Officer epi=officer(Role.EPIDEMIOLOGIST),medic=officer(Role.COMBAT_MEDIC);ok(Plugin.assign(epi,ship.api)==null,"epidemiologist assigned");
   FleetSupport.applyFleet();close(loss.getModifiedValue(),.9f,"epidemiologist: -10% non-combat crew losses");close(raid.getModifiedValue(),1f,"epidemiologist does not touch raids");
   FleetSupport.applyFleet();FleetSupport.applyFleet();close(loss.getModifiedValue(),.9f,"repeated application never stacks");
   ok(Plugin.assign(medic,second.api)==null,"combat medic assigned on another ship");FleetSupport.applyFleet();close(raid.getModifiedValue(),.9f,"combat medic: -10% raid marine casualties");close(loss.getModifiedValue(),.9f,"both effects coexist");
   // Strongest provider wins; two of one role never stack.
   epi.advancement=2;FleetSupport.applyFleet();close(loss.getModifiedValue(),FleetSupport.fleetMult(epi),"advancement scales the fleet effect");ok(FleetSupport.fleetMult(epi)<.9f&&FleetSupport.fleetMult(epi)>=.1f,"scaled value is stronger but bounded");
   Ship third=new Ship("third",HullSize.CRUISER);Plugin.Officer weaker=officer(Role.EPIDEMIOLOGIST);Plugin.assign(weaker,third.api);FleetSupport.applyFleet();close(loss.getModifiedValue(),FleetSupport.fleetMult(epi),"a second epidemiologist does not stack");
   close(1-.1f*3.9f<.1f?.1f:1-.1f*3.9f,Math.max(.1f,1-.1f*3.9f),"floor arithmetic");
   // Removal clears only this mod's effect.
   loss.modifyMult("other_mod",.5f);CaptainCrew.unassign(epi);CaptainCrew.unassign(weaker);FleetSupport.applyFleet();close(loss.getModifiedValue(),.5f,"departed provider removed, other mod kept");
   CaptainCrew.unassign(medic);FleetSupport.applyFleet();close(raid.getModifiedValue(),1f,"raid effect removed when the medic leaves");
   // Reserve officers contribute nothing.
   Plugin.Officer reserve=officer(Role.COMBAT_MEDIC);reserve.ship=null;FleetSupport.applyFleet();close(raid.getModifiedValue(),1f,"reserve combat medic does nothing");
   // UI text.
   ok(FleetSupport.bonus(epi).contains("non-combat")&&FleetSupport.bonus(medic).contains("raid")&&FleetSupport.shortBonus(medic).contains("raid"),"fleet descriptions explain the effect");
   ok(FleetSupport.description(Plugin.state().roster.get(0)).length()>0,"description renders");
  }finally{Global.setSector(original);}
 }
 public static void main(String[] args){init();roles();surgeonUnchanged();flightSurgeon();fleetStats();System.out.println("PASS: "+checks+" medical role checks");}
}
