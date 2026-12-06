package legendaryhulls;
import kete.fo.Safe;
import java.util.*;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.combat.listeners.AdvanceableListener;
public class SixHullmods extends BaseHullMod {
 public boolean isApplicableToShip(ShipAPI s){return false;}
 public String getUnapplicableReason(ShipAPI s){return "Unique to its named notable hull.";}
 public void applyEffectsBeforeShipCreation(HullSize size,MutableShipStatsAPI s,String id){
 try{
  if(id.equals("lh_burden"))s.getSuppliesToRecover().modifyMult(id,1.25f);
  if(id.equals("lh_prerogative")){s.getBallisticWeaponRangeBonus().modifyPercent(id,15);s.getEnergyWeaponRangeBonus().modifyPercent(id,15);s.getFluxDissipation().modifyPercent(id,10);s.getAcceleration().modifyMult(id,0.9f);s.getDeceleration().modifyMult(id,0.9f);s.getTurnAcceleration().modifyMult(id,0.9f);s.getMaxTurnRate().modifyMult(id,0.9f);}
  if(id.equals("lh_reclamation")){s.getFighterRefitTimeMult().modifyMult(id,1f/1.2f);s.getArmorBonus().modifyMult(id,0.9f);}
  if(id.equals("lh_ghost_machine")){s.getPhaseCloakActivationCostBonus().modifyMult(id,0.8f);s.getArmorBonus().modifyMult(id,0.85f);}
  if(id.equals("lh_capacitor")){s.getEnergyWeaponDamageMult().modifyPercent(id,10);s.getDynamic().getMod("lh_emp_dealt").modifyPercent(id,30);s.getFluxCapacity().modifyMult(id,0.85f);}
  if(id.equals("lh_siege")){s.getBallisticWeaponRangeBonus().modifyPercent(id,15);s.getBallisticProjectileSpeedMult().modifyPercent(id,20);s.getMaxSpeed().modifyMult(id,0.9f);}
 
 }catch(Throwable lhFail){Safe.fail("SixHullmods.applyEffectsBeforeShipCreation:9",lhFail);}
}
 public void applyEffectsAfterShipCreation(ShipAPI ship,String id){
 try{if(id.equals("lh_capacitor"))SixCaptainSkills.emp(ship);if(!ship.hasListenerOfClass(Watch.class))ship.addListener(new Watch(ship));if(id.equals("lh_prerogative"))SixAuras.install(ship);
 }catch(Throwable lhFail){Safe.fail("SixHullmods.applyEffectsAfterShipCreation:17",lhFail);}
}
 public static class Watch implements AdvanceableListener {
  private final ShipAPI ship;private final Map<FighterLaunchBayAPI,Float> reserves=new HashMap<FighterLaunchBayAPI,Float>();
  public Watch(ShipAPI s){ship=s;}
  public void advance(float amount){
 try{
   if(!ship.isAlive()||ship.isHulk())return;MutableShipStatsAPI s=ship.getMutableStats();
   if(ship.getVariant().hasHullMod("lh_burden")){float missing=1f-ship.getHullLevel();s.getArmorDamageTakenMult().modifyMult("lh_burden",1f-0.2f*missing);float damage=0.15f*Math.max(0f,(0.5f-ship.getHullLevel())/0.5f);s.getBallisticWeaponDamageMult().modifyPercent("lh_burden",100*damage);s.getEnergyWeaponDamageMult().modifyPercent("lh_burden",100*damage);s.getMissileWeaponDamageMult().modifyPercent("lh_burden",100*damage);}
   if(ship.getVariant().hasHullMod("lh_ghost_machine")){if(ship.isPhased())s.getMaxSpeed().modifyPercent("lh_ghost_machine",15);else s.getMaxSpeed().unmodify("lh_ghost_machine");}
   if(ship.getVariant().hasHullMod("lh_reclamation"))for(FighterLaunchBayAPI bay:ship.getLaunchBaysCopy()){float now=bay.getCurrRate();Float old=reserves.get(bay);if(old!=null&&now<old){now=Math.min(1f,now+(old-now)*0.15f);bay.setCurrRate(now);}reserves.put(bay,now);}
  
 }catch(Throwable lhFail){Safe.fail("SixHullmods.advance:21",lhFail);}
}
 }
}
