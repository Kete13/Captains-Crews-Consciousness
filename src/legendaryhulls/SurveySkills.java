package legendaryhulls;
import kete.fo.Safe;
import java.util.*;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.listeners.*;
import org.lwjgl.util.vector.Vector2f;
/**
 * Elian Voss's signature, Dead Reckoning. After a short spell of silence (no weapon fired, no damage taken) the ship reads the field
 * better: longer sight and steadier aim. The first hit it lands spends that edge and briefly spoils the target's aim. Nothing here
 * touches a ship system, and the only shared state is each listener's own timers.
 */
public class SurveySkills {
 public static final float QUIET=6f,SIGHT=20f,AIM=0.25f,SPOIL=3f,SPOIL_MULT=0.5f;
 static final String ID="lh_dead_reckoning_sig",SPOIL_ID="lh_dead_reckoning_spoil";
 public static class Voss extends CaptainSkills.Sig{
  protected int idx(){return 46;}
  protected void onShip(ShipAPI s){if(!s.hasListenerOfClass(Reckoning.class))s.addListener(new Reckoning(s));}
 }
 /** The edge: ready after QUIET seconds of silence, spent by the first damage the ship deals. */
 public static class Reckoning implements AdvanceableListener,DamageDealtModifier {
  private final ShipAPI ship;private float quiet,lastHull;private boolean ready;
  public Reckoning(ShipAPI s){ship=s;lastHull=s.getHitpoints();}
  boolean firing(){for(WeaponAPI w:ship.getAllWeapons())if(w.isFiring())return true;return false;}
  public void advance(float amount){
 try{
   MutableShipStatsAPI st=ship.getMutableStats();
   float hull=ship.getHitpoints();boolean hit=hull<lastHull-0.01f;lastHull=hull;
   if(!ship.isAlive()||hit||firing()){quiet=0f;}else quiet+=amount;
   if(hit)ready=false;
   if(quiet>=QUIET)ready=true;
   if(ready){st.getSightRadiusMod().modifyPercent(ID,SIGHT);st.getAutofireAimAccuracy().modifyFlat(ID,AIM);}
   else{st.getSightRadiusMod().unmodify(ID);st.getAutofireAimAccuracy().unmodify(ID);}
  
 }catch(Throwable lhFail){Safe.fail("SurveySkills.advance:23",lhFail);}
}
  public String modifyDamageDealt(Object p,CombatEntityAPI t,DamageAPI d,Vector2f point,boolean shield){
   WeaponAPI w=SixCaptainSkills.weapon(p);
   if(!ready||w==null||w.getShip()!=ship||!(t instanceof ShipAPI))return null;
   ShipAPI enemy=(ShipAPI)t;if(enemy.getOwner()==ship.getOwner()||enemy.isFighter())return null;
   ready=false;quiet=0f;
   if(!enemy.hasListenerOfClass(Spoil.class))enemy.addListener(new Spoil(enemy));
   for(Spoil s:enemy.getListeners(Spoil.class))s.left=SPOIL;
   return null;
  }
 }
 /** The disruption on the target: a few seconds of worse aim, then it lifts by itself. */
 public static class Spoil implements AdvanceableListener {
  private final ShipAPI ship;float left=SPOIL;
  public Spoil(ShipAPI s){ship=s;}
  public void advance(float amount){
 try{
   MutableShipStatsAPI st=ship.getMutableStats();
   if(left>0f&&ship.isAlive())st.getAutofireAimAccuracy().modifyMult(SPOIL_ID,SPOIL_MULT);else st.getAutofireAimAccuracy().unmodify(SPOIL_ID);
   left=Math.max(0f,left-amount);
  
 }catch(Throwable lhFail){Safe.fail("SurveySkills.advance:46",lhFail);}
}
 }
}
