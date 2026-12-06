package legendaryhulls;
import kete.fo.Safe;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.listeners.*;
import com.fs.starfarer.api.impl.combat.BaseShipSystemScript;
import org.lwjgl.util.vector.Vector2f;
/** Per-ship listeners: no global target or timer state shared between ships. */
public class LegendSystems {
 public static class UnderFire implements DamageTakenModifier,AdvanceableListener {
  private float left;
  public void advance(float amount){
 try{left=Math.max(0,left-amount);
 }catch(Throwable lhFail){Safe.fail("LegendSystems.advance:10",lhFail);}
}
  public String modifyDamageTaken(Object param,CombatEntityAPI source,DamageAPI damage,Vector2f point,boolean shieldHit){if(damage.getDamage()>0)left=2f;return null;}
 }
 public static class Hold extends BaseShipSystemScript {
  public void apply(MutableShipStatsAPI stats,String id,State state,float level){
   if(!(stats.getEntity() instanceof ShipAPI))return;ShipAPI ship=(ShipAPI)stats.getEntity();
   if(!ship.hasListenerOfClass(UnderFire.class))ship.addListener(new UnderFire());
   boolean hit=false;for(UnderFire l:ship.getListeners(UnderFire.class))if(l.left>0)hit=true;
   float mult=1f-(hit?0.2f*level:0f);
   stats.getHullDamageTakenMult().modifyMult(id,mult);stats.getArmorDamageTakenMult().modifyMult(id,mult);stats.getShieldDamageTakenMult().modifyMult(id,mult);
   stats.getBallisticWeaponFluxCostMod().modifyMult(id,mult);stats.getEnergyWeaponFluxCostMod().modifyMult(id,mult);stats.getMissileWeaponFluxCostMod().modifyMult(id,mult);
  }
  public void unapply(MutableShipStatsAPI s,String id){s.getHullDamageTakenMult().unmodify(id);s.getArmorDamageTakenMult().unmodify(id);s.getShieldDamageTakenMult().unmodify(id);s.getBallisticWeaponFluxCostMod().unmodify(id);s.getEnergyWeaponFluxCostMod().unmodify(id);s.getMissileWeaponFluxCostMod().unmodify(id);}
  public StatusData getStatusData(int index,State state,float level){return index==0?new StatusData("Under incoming fire: 20% resistance and firing-flux efficiency",false):null;}
 }
 public static class Target implements DamageDealtModifier {
  private final ShipAPI ship;private ShipAPI selected;private float level;
  public Target(ShipAPI s){ship=s;}
  public String modifyDamageDealt(Object param,CombatEntityAPI target,DamageAPI damage,Vector2f point,boolean shieldHit){
   String id="lh_calculated_annihilation";damage.getModifier().unmodify(id);
   WeaponAPI w=param instanceof DamagingProjectileAPI?((DamagingProjectileAPI)param).getWeapon():param instanceof BeamAPI?((BeamAPI)param).getWeapon():null;
   if(level<=0||selected==null||target!=selected||!selected.isAlive()||selected.getOwner()==ship.getOwner()||w==null||w.getShip()!=ship||w.getType()!=WeaponAPI.WeaponType.ENERGY)return null;
   damage.getModifier().modifyPercent(id,20f*level);return id;
  }
 }
 public static class Annihilation extends BaseShipSystemScript {
  public void apply(MutableShipStatsAPI stats,String id,State state,float level){
   if(!(stats.getEntity() instanceof ShipAPI))return;ShipAPI s=(ShipAPI)stats.getEntity();
   if(!s.hasListenerOfClass(Target.class))s.addListener(new Target(s));
   for(Target l:s.getListeners(Target.class)){if(l.level<=0)l.selected=s.getShipTarget();l.level=level;}
  }
  public void unapply(MutableShipStatsAPI stats,String id){if(stats.getEntity() instanceof ShipAPI)for(Target l:((ShipAPI)stats.getEntity()).getListeners(Target.class)){l.level=0;l.selected=null;}}
  public boolean isUsable(ShipSystemAPI system,ShipAPI ship){return ship!=null&&ship.getShipTarget()!=null&&ship.getShipTarget().getOwner()!=ship.getOwner()&&ship.getShipTarget().isAlive();}
  public String getInfoText(ShipSystemAPI system,ShipAPI ship){return isUsable(system,ship)?"TARGET LOCK":"SELECT ENEMY";}
 }
}
