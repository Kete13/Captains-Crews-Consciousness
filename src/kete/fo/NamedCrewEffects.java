package kete.fo;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.listeners.AdvanceableListener;
import com.fs.starfarer.api.impl.campaign.ids.*;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
/** Signatures are assigned-ship benefits, never fleetwide auras. */
public final class NamedCrewEffects {
 public static final String KEY="nc_senior_signature";
 public static void clear(MutableShipStatsAPI s){s.getFighterRefitTimeMult().unmodify(KEY);s.getCombatWeaponRepairTimeMult().unmodify(KEY);s.getCombatEngineRepairTimeMult().unmodify(KEY);s.getAcceleration().unmodify(KEY);s.getDeceleration().unmodify(KEY);s.getTurnAcceleration().unmodify(KEY);s.getSensorProfile().unmodify(KEY);s.getSuppliesPerMonth().unmodify(KEY);s.getDynamic().getMod(Stats.getSurveyCostReductionId(Commodities.HEAVY_MACHINERY)).unmodify(KEY);}
 public static void apply(MutableShipStatsAPI s){clear(s);if(!Plugin.fleetReady())return;FleetMemberAPI m=s.getFleetMember();if(m==null)return;for(Plugin.Officer o:Plugin.active(m)){switch(NamedCrew.index(o)){case 1:if(s.getNumFighterBays().getModifiedValue()>0)s.getFighterRefitTimeMult().modifyMult(KEY,.95f);else s.getCombatWeaponRepairTimeMult().modifyMult(KEY,.95f);break;case 2:s.getSensorProfile().modifyMult(KEY,.95f);s.getDynamic().getMod(Stats.getSurveyCostReductionId(Commodities.HEAVY_MACHINERY)).modifyFlat(KEY,5);break;case 4:s.getSuppliesPerMonth().modifyMult(KEY,.97f);break;default:break;}}
  // Celia's mothball benefit is explicitly allowed while duties are suspended.
  if(m.isMothballed()&&Plugin.captain(m))for(Plugin.Officer o:Plugin.assigned(m.getId()))if(NamedCrew.index(o)==4)s.getSuppliesPerMonth().modifyMult(KEY,.95f);
 }
 public static void attach(ShipAPI s){if(s==null||s.isFighter()||s.getFleetMember()==null)return;for(Plugin.Officer o:Plugin.active(s.getFleetMember())){int i=NamedCrew.index(o);if((i==0||i==3)&&!s.hasListenerOfClass(Trigger.class))s.addListener(new Trigger(s,i));}}
 public static class Trigger implements AdvanceableListener {
  final ShipAPI ship;final int who;float hp,left,cooldown;boolean used;
  public Trigger(ShipAPI s,int i){ship=s;who=i;hp=s.getHitpoints();}
  public void advance(float amount){
 try{if(Global.getCombatEngine()!=null&&Global.getCombatEngine().isPaused())return;MutableShipStatsAPI s=ship.getMutableStats();cooldown=Math.max(0,cooldown-amount);left=Math.max(0,left-amount);if(ship.isAlive()&&!ship.isHulk()){if(who==0&&ship.getHitpoints()<hp&&cooldown<=0){left=10;cooldown=25;}if(who==3&&!used&&ship.getHullLevel()<.3f){left=10;used=true;}}else left=0;hp=ship.getHitpoints();if(who==0){if(left>0){s.getCombatWeaponRepairTimeMult().modifyMult(KEY,.85f);s.getCombatEngineRepairTimeMult().modifyMult(KEY,.85f);}else{s.getCombatWeaponRepairTimeMult().unmodify(KEY);s.getCombatEngineRepairTimeMult().unmodify(KEY);}}else{if(left>0){s.getAcceleration().modifyPercent(KEY,15);s.getDeceleration().modifyPercent(KEY,15);s.getTurnAcceleration().modifyPercent(KEY,15);}else{s.getAcceleration().unmodify(KEY);s.getDeceleration().unmodify(KEY);s.getTurnAcceleration().unmodify(KEY);}}
 }catch(Throwable lhFail){Safe.fail("NamedCrewEffects.advance:19",lhFail);}
}
 }
}
