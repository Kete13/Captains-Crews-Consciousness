package legendaryhulls;
import kete.fo.Safe;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.combat.listeners.AdvanceableListener;
public class FinalHullmods extends BaseHullMod {
 public boolean isApplicableToShip(ShipAPI s){return false;}
 public String getUnapplicableReason(ShipAPI s){return "Unique to its named notable hull.";}
 public void applyEffectsBeforeShipCreation(HullSize size,MutableShipStatsAPI s,String id){
 try{
  if(id.equals("lh_defensive_obsession")){s.getShieldDamageTakenMult().modifyMult(id,0.85f);s.getShieldUpkeepMult().modifyMult(id,0.8f);s.getBallisticWeaponDamageMult().modifyMult(id,0.8f);s.getEnergyWeaponDamageMult().modifyMult(id,0.8f);s.getMissileWeaponDamageMult().modifyMult(id,0.8f);}
  if(id.equals("lh_spatial_instability")){s.getSystemRangeBonus().modifyPercent(id,25);s.getSystemCooldownBonus().modifyMult(id,0.8f);s.getAcceleration().modifyPercent(id,15);s.getDeceleration().modifyPercent(id,15);s.getMaxTurnRate().modifyPercent(id,15);s.getTurnAcceleration().modifyPercent(id,15);s.getHullBonus().modifyMult(id,0.85f);}
  if(id.equals("lh_patchwork")){s.getArmorBonus().modifyPercent(id,25);s.getHullDamageTakenMult().modifyMult(id,0.9f);s.getMaxSpeed().modifyMult(id,0.85f);}
 
 }catch(Throwable lhFail){Safe.fail("FinalHullmods.applyEffectsBeforeShipCreation:8",lhFail);}
}
 public void applyEffectsAfterShipCreation(ShipAPI s,String id){
 try{if(id.equals("lh_spatial_instability")&&!s.hasListenerOfClass(Heat.class))s.addListener(new Heat(s));if(id.equals("lh_defensive_obsession"))FinalSystems.install(s);
 }catch(Throwable lhFail){Safe.fail("FinalHullmods.applyEffectsAfterShipCreation:13",lhFail);}
}
 public static class Heat implements AdvanceableListener {
  private final ShipAPI ship;private Float base;private boolean was;private float heat,quiet;
  public Heat(ShipAPI s){ship=s;}
  public void advance(float a){
 try{ShipSystemAPI sys=ship.getSystem();if(sys==null||!ship.isAlive())return;if(base==null)base=sys.getFluxPerUse();boolean active=sys.isActive()||sys.isChargeup();quiet=Math.max(0,quiet-a);if(quiet<=0)heat=0;if(active&&!was){heat=Math.min(3,heat+1);quiet=10;}was=active;if(!active)sys.setFluxPerUse(base*0.8f*(1f+0.5f*heat));
 }catch(Throwable lhFail){Safe.fail("FinalHullmods.advance:17",lhFail);}
}
 }
}
