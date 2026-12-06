package legendaryhulls;
import kete.fo.Safe;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.listeners.*;
import org.lwjgl.util.vector.Vector2f;
public class CaptainSignature extends BaseHullMod {
 public static final String MOD="lh_captain_signature",KEY="lh_signature";
 // Legacy hullmod: signatures are now captain skills (CaptainSkills). Kept, inert, so saves that still carry it load safely.
 public boolean isApplicableToShip(ShipAPI ship){return false;}
 public String getUnapplicableReason(ShipAPI ship){return "Superseded by the captain's signature skill.";}
 public static class LastStand implements AdvanceableListener {
  private final ShipAPI ship;private boolean used;private float left;
  public LastStand(ShipAPI s){ship=s;}
  public void advance(float amount){
 try{
   if(!ship.isAlive()||ship.isHulk())return;
   if(!used&&ship.getHullLevel()<0.3f){used=true;left=15f;}
   if(left>0f){ship.getMutableStats().getHullDamageTakenMult().modifyMult(KEY,0.8f);ship.getMutableStats().getArmorDamageTakenMult().modifyMult(KEY,0.8f);left=Math.max(0f,left-amount);}
   else{ship.getMutableStats().getHullDamageTakenMult().unmodify(KEY);ship.getMutableStats().getArmorDamageTakenMult().unmodify(KEY);}
  
 }catch(Throwable lhFail){Safe.fail("CaptainSignature.advance:13",lhFail);}
}
 }
 public static class Hit implements DamageDealtModifier {
  private final ShipAPI ship;private final int i;public Hit(ShipAPI s,int index){ship=s;i=index;}
  public String modifyDamageDealt(Object param,CombatEntityAPI target,DamageAPI damage,Vector2f point,boolean shieldHit){
   damage.getModifier().unmodify(KEY);
   WeaponAPI w=param instanceof DamagingProjectileAPI?((DamagingProjectileAPI)param).getWeapon():param instanceof BeamAPI?((BeamAPI)param).getWeapon():null;
   if(w==null||w.getShip()!=ship)return null;
   boolean active=i==10;
   if(target instanceof ShipAPI){ShipAPI enemy=(ShipAPI)target;
    if(enemy.getOwner()==ship.getOwner()||!enemy.isAlive())return null;
    if(i==1)active=enemy.getFluxTracker().isOverloaded();if(i==8)active=enemy.getHullLevel()<0.3f;
   }
   if(!active)return null;damage.getModifier().modifyMult(KEY,i==1?1.15f:1.1f);return KEY;
  }
 }
}
