package legendaryhulls;
import kete.fo.Safe;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.listeners.AdvanceableListener;
import com.fs.starfarer.api.combat.listeners.DamageTakenModifier;
import org.lwjgl.util.vector.Vector2f;

/**
 * Captain Ilyra Sable, the severed notable captain (Convergence): Still Occupied. Given only to her (npc_only in skill_data.csv).
 * Design: documentation/Ilyra_Sable_Unbroken_Vigil_Design.md.
 */
public final class SeveredSkills {
 private SeveredSkills(){}
 public static final String KEY="convergence_severed";
 public static final int INDEX=52;
 /** Hull the ship is left with when the save triggers, as a fraction of maximum hull. */
 public static final float FLOOR=0.10f;
 /** Hull damage multiplier and length of the window that follows. */
 public static final float WINDOW_MULT=0.5f,WINDOW_SECONDS=8f;

 /**
  * Pure rule: the multiplier for a hit, given the ship's hull, its maximum, and the hull damage the hit is expected to do.
  * 1 when the hit would not destroy it; otherwise just enough reduction to leave {@link #FLOOR} of maximum hull. The estimate
  * ignores armour, so a hit may trigger the save a little early; it never prevents one that is needed.
  */
 public static float saveMult(float hull,float maxHull,float expected){
  if(expected<=0f||hull>expected)return 1f;
  float keep=Math.max(0f,hull-FLOOR*maxHull);
  return Math.max(0f,Math.min(1f,keep/expected));
 }

 public static class S52 extends CaptainSkills.Sig{protected int idx(){return INDEX;}
  protected void onShip(ShipAPI s){if(!s.hasListenerOfClass(Occupied.class)){Occupied o=new Occupied(s);s.addListener(o);}}}

 /** Once per battle: a lethal hit is reduced to leave 10 percent hull, then 8 seconds of half hull damage. */
 public static class Occupied implements DamageTakenModifier,AdvanceableListener {
  static final String ID="lh_still_occupied";private final ShipAPI ship;private boolean used;private float left;
  public Occupied(ShipAPI s){ship=s;}
  public String modifyDamageTaken(Object param,CombatEntityAPI target,DamageAPI damage,Vector2f point,boolean shieldHit){
   if(used||target!=ship||shieldHit||!ship.isAlive()||ship.isHulk())return null;
   float expected=damage.getDamage()*ship.getMutableStats().getHullDamageTakenMult().getModifiedValue();
   float mult=saveMult(ship.getHitpoints(),ship.getMaxHitpoints(),expected);
   if(mult>=1f)return null;
   used=true;left=WINDOW_SECONDS;damage.getModifier().modifyMult(ID,mult);return ID;
  }
  public void advance(float amount){
 try{
   MutableShipStatsAPI st=ship.getMutableStats();
   if(left>0f&&ship.isAlive()){st.getHullDamageTakenMult().modifyMult(ID,WINDOW_MULT);left=Math.max(0f,left-amount);}
   else st.getHullDamageTakenMult().unmodify(ID);
  
 }catch(Throwable lhFail){Safe.fail("SeveredSkills.advance:45",lhFail);}
}
 }
}
