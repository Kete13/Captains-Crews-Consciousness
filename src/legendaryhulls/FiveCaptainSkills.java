package legendaryhulls;
import kete.fo.Safe;
import org.lwjgl.util.vector.Vector2f;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.listeners.*;
public class FiveCaptainSkills {
 public static class Reznik extends CaptainSkills.Sig {
  protected int idx(){return 24;}
  protected void mod(MutableShipStatsAPI s,String id){s.getPhaseCloakUpkeepCostBonus().modifyMult(id,0.9f);s.getCombatWeaponRepairTimeMult().modifyMult(id,0.8f);}
  protected void unmod(MutableShipStatsAPI s,String id){s.getPhaseCloakUpkeepCostBonus().unmodify(id);s.getCombatWeaponRepairTimeMult().unmodify(id);}
 }
 public static class Flint extends CaptainSkills.Sig {
  protected int idx(){return 25;}
  protected void mod(MutableShipStatsAPI s,String id){s.getBallisticProjectileSpeedMult().modifyPercent(id,15);s.getBallisticWeaponFluxCostMod().modifyMult(id,0.95f);}
  protected void unmod(MutableShipStatsAPI s,String id){s.getBallisticProjectileSpeedMult().unmodify(id);s.getBallisticWeaponFluxCostMod().unmodify(id);}
 }
 public static class Pike extends CaptainSkills.Sig {
  protected int idx(){return 26;}
  protected void mod(MutableShipStatsAPI s,String id){s.getSuppliesPerMonth().modifyMult(id,0.85f);s.getCombatWeaponRepairTimeMult().modifyMult(id,1f/1.15f);s.getCombatEngineRepairTimeMult().modifyMult(id,1f/1.15f);}
  protected void unmod(MutableShipStatsAPI s,String id){s.getSuppliesPerMonth().unmodify(id);s.getCombatWeaponRepairTimeMult().unmodify(id);s.getCombatEngineRepairTimeMult().unmodify(id);}
 }
 public static class Dacre extends CaptainSkills.Sig {
  protected int idx(){return 27;}
  protected void mod(MutableShipStatsAPI s,String id){s.getSystemCooldownBonus().modifyMult(id,0.9f);s.getDynamic().getMod("lh_emp_dealt").modifyPercent(id,15);}
  protected void unmod(MutableShipStatsAPI s,String id){s.getSystemCooldownBonus().unmodify(id);s.getDynamic().getMod("lh_emp_dealt").unmodify(id);}
  protected void onShip(ShipAPI s){SixCaptainSkills.emp(s);}
 }
 public static class Ysabet extends CaptainSkills.Sig {
  protected int idx(){return 28;}
  protected void onShip(ShipAPI s){if(!s.hasListenerOfClass(Mercy.class))s.addListener(new Mercy(s));}
 }
 public static class Mercy implements AdvanceableListener,DamageDealtModifier {
  final ShipAPI ship;public Mercy(ShipAPI s){ship=s;}
  public void advance(float a){
 try{if(!FiveHullmods.running(ship))return;String id="lh_mercy_in_fire";if(ship.getHullLevel()<0.35f){ship.getMutableStats().getArmorDamageTakenMult().modifyMult(id,0.9f);ship.getMutableStats().getHullDamageTakenMult().modifyMult(id,0.9f);}else{ship.getMutableStats().getArmorDamageTakenMult().unmodify(id);ship.getMutableStats().getHullDamageTakenMult().unmodify(id);}
 }catch(Throwable lhFail){Safe.fail("FiveCaptainSkills.advance:33",lhFail);}
}
  public String modifyDamageDealt(Object p,CombatEntityAPI t,DamageAPI d,Vector2f point,boolean shield){String id="lh_mercy_he";d.getModifier().unmodify(id);if(FiveHullmods.weapon(p,ship)==null||d.getType()!=DamageType.HIGH_EXPLOSIVE)return null;d.getModifier().modifyMult(id,1.1f);return id;}
 }
}
