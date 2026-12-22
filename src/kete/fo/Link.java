package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import java.util.*;
public class Link extends BaseHullMod {
 public void applyEffectsBeforeShipCreation(ShipAPI.HullSize size,MutableShipStatsAPI stats,String id){
 try{DossierEffects.clear(stats);NamedCrewEffects.clear(stats);Role.clear(stats);Trait.clear(stats);FleetSupport.clear(stats);AiSub.clear(stats);HullAffinity.clear(stats);if(!Plugin.fleetReady())return;for(Plugin.Officer o:Plugin.active(stats.getFleetMember())){o.role.applyScaled(stats,size,Affinity.factor(o,stats,size)*Familiarity.factor(o,stats.getFleetMember()));Trait.apply(o,stats);}FleetSupport.apply(stats,size);NamedCrewEffects.apply(stats);DossierEffects.apply(stats);AiSub.apply(stats,size);HullAffinity.applyTo(stats);
 }catch(Throwable lhFail){Safe.fail("Link.applyEffectsBeforeShipCreation:8",lhFail);}
}
 public void applyEffectsAfterShipCreation(ShipAPI ship,String id){
 try{Portraits.ensureRegistered(Global.getCombatEngine());NamedCrewEffects.attach(ship);DossierEffects.attach(ship);
 }catch(Throwable lhFail){Safe.fail("Link.applyEffectsAfterShipCreation:9",lhFail);}
}
 public void applyEffectsToFighterSpawnedByShip(ShipAPI fighter,ShipAPI carrier,String id){FleetSupport.fighters(fighter,carrier);FleetMemberAPI m=carrier.getFleetMember();fighter.getMutableStats().getDynamic().getStat(com.fs.starfarer.api.impl.campaign.ids.Stats.FIGHTER_CREW_LOSS_MULT).unmodify(Role.key(Role.FLIGHT_SURGEON));fighter.getMutableStats().getBallisticWeaponDamageMult().unmodify(Role.key(Role.STRIKE_COORDINATOR));fighter.getMutableStats().getEnergyWeaponDamageMult().unmodify(Role.key(Role.STRIKE_COORDINATOR));fighter.getMutableStats().getMissileWeaponDamageMult().unmodify(Role.key(Role.STRIKE_COORDINATOR));fighter.getMutableStats().getMaxSpeed().unmodify(Role.key(Role.STRIKE_COORDINATOR));for(Plugin.Officer o:Plugin.active(m)){float factor=Affinity.factor(o,carrier.getMutableStats(),m.getHullSpec().getHullSize())*Familiarity.factor(o,m);if(o.role==Role.FLIGHT)Role.damage(fighter.getMutableStats(),Role.key(Role.FLIGHT),5*factor);if(o.role==Role.STRIKE_COORDINATOR&&fighter.getWing()!=null&&fighter.getWing().getRole()==com.fs.starfarer.api.loading.WingRole.BOMBER){Role.damage(fighter.getMutableStats(),Role.key(o.role),5*factor);fighter.getMutableStats().getMaxSpeed().modifyPercent(Role.key(o.role),3*factor);}if(o.role==Role.HANGAR)fighter.getMutableStats().getHullBonus().modifyPercent(Role.key(Role.HANGAR),5*factor);if(o.role==Role.FLIGHT_SURGEON)fighter.getMutableStats().getDynamic().getStat(com.fs.starfarer.api.impl.campaign.ids.Stats.FIGHTER_CREW_LOSS_MULT).modifyMult(Role.key(o.role),1-.2f*factor);}}
 public void advanceInCombat(ShipAPI ship,float amount){
 try{Portraits.ensureRegistered(Global.getCombatEngine());if(!ship.isFighter())ship.getMutableStats().getMaxSpeed().unmodify(Role.key(Role.PURSUIT));
 }catch(Throwable lhFail){Safe.fail("Link.advanceInCombat:11",lhFail);}
}
 public boolean isApplicableToShip(ShipAPI ship){return false;}
 public String getUnapplicableReason(ShipAPI ship){return "Assign Command Crew through Intel > Command Crew.";}
 public void addPostDescriptionSection(TooltipMakerAPI t,ShipAPI.HullSize size,ShipAPI ship,float width,boolean spec){if(ship==null)return;List<Plugin.Officer> crew=Plugin.member(ship.getFleetMemberId())!=null?Plugin.assigned(ship.getFleetMemberId()):Plugin.active(ship.getFleetMember());if(crew.isEmpty())return;OfficerRow.text(t,"Command Crew: "+crew.size()+" / "+Role.slots(size),6);if(!Plugin.captain(ship.getFleetMember()))OfficerRow.text(t,"Inactive: a captain is required.",3);for(Plugin.Officer o:crew)CrewRefitPanel.describe(t,o,36);}
}

