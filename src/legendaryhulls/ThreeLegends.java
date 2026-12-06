package legendaryhulls;
import kete.fo.Safe;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.combat.listeners.AdvanceableListener;
public class ThreeLegends extends BaseHullMod {
 public boolean isApplicableToShip(ShipAPI s){return false;}
 public String getUnapplicableReason(ShipAPI s){return "Unique to its named notable hull.";}
 public void applyEffectsBeforeShipCreation(HullSize size,MutableShipStatsAPI s,String id){
 try{
  if(id.equals("lh_unyielding_doctrine")){s.getArmorBonus().modifyPercent(id,20);s.getHullBonus().modifyPercent(id,15);s.getMaxSpeed().modifyMult(id,0.9f);}
  if(id.equals("lh_predictive_matrix")){s.getBallisticWeaponRangeBonus().modifyPercent(id,10);s.getEnergyWeaponRangeBonus().modifyPercent(id,10);s.getBallisticProjectileSpeedMult().modifyPercent(id,20);s.getEnergyProjectileSpeedMult().modifyPercent(id,20);s.getMaxRecoilMult().modifyMult(id,0.8f);s.getRecoilPerShotMult().modifyMult(id,0.8f);s.getBallisticWeaponFluxCostMod().modifyMult(id,1.1f);s.getEnergyWeaponFluxCostMod().modifyMult(id,1.1f);}
  if(id.equals("lh_fortune")){s.getMaxSpeed().modifyPercent(id,10);s.getAcceleration().modifyPercent(id,20);s.getDeceleration().modifyPercent(id,20);s.getMaxTurnRate().modifyPercent(id,20);s.getTurnAcceleration().modifyPercent(id,20);s.getArmorBonus().modifyMult(id,0.85f);}
 
 }catch(Throwable lhFail){Safe.fail("ThreeLegends.applyEffectsBeforeShipCreation:8",lhFail);}
}
 public void applyEffectsAfterShipCreation(ShipAPI s,String id){
 try{if(id.equals("lh_unyielding_doctrine")&&!s.hasListenerOfClass(LegendSystems.UnderFire.class))s.addListener(new LegendSystems.UnderFire());if(id.equals("lh_grand_entrance")&&!s.hasListenerOfClass(Entrance.class))s.addListener(new Entrance(s));
 }catch(Throwable lhFail){Safe.fail("ThreeLegends.applyEffectsAfterShipCreation:13",lhFail);}
}
 public static class Entrance implements AdvanceableListener {
  private final ShipAPI ship;private boolean was;private float left;
  public Entrance(ShipAPI s){ship=s;}
  public void advance(float amount){
 try{
   if(!ship.isAlive()||ship.isHulk())return;
   boolean active=ship.getSystem()!=null&&ship.getSystem().isActive();
   if(was&&!active)left=5f;was=active;
   MutableShipStatsAPI s=ship.getMutableStats();String id="lh_grand_entrance";
   if(left>0){s.getMaxSpeed().modifyPercent(id,15);s.getBallisticWeaponDamageMult().modifyPercent(id,15);s.getEnergyWeaponDamageMult().modifyPercent(id,15);s.getMissileWeaponDamageMult().modifyPercent(id,15);left=Math.max(0,left-amount);}
   else{s.getMaxSpeed().unmodify(id);s.getBallisticWeaponDamageMult().unmodify(id);s.getEnergyWeaponDamageMult().unmodify(id);s.getMissileWeaponDamageMult().unmodify(id);}
  
 }catch(Throwable lhFail){Safe.fail("ThreeLegends.advance:17",lhFail);}
}
 }
}
