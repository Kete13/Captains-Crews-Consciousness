package legendaryhulls;
import kete.fo.Safe;
import com.fs.starfarer.api.characters.AfterShipCreationSkillEffect;
import com.fs.starfarer.api.characters.LevelBasedEffect;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.combat.FighterWingAPI;
import com.fs.starfarer.api.combat.listeners.AdvanceableListener;
/** The twelve captain signature skills. Each is given only to its legendary captain (npc_only in skill_data.csv keeps it out of level-up choices). */
public class CaptainSkills {
 public static abstract class Sig implements AfterShipCreationSkillEffect {
  protected abstract int idx();
  protected void mod(MutableShipStatsAPI s,String id){}
  protected void unmod(MutableShipStatsAPI s,String id){}
  protected void onShip(ShipAPI ship){}
  public void apply(MutableShipStatsAPI stats,HullSize hullSize,String id,float level){mod(stats,id);}
  public void unapply(MutableShipStatsAPI stats,HullSize hullSize,String id){unmod(stats,id);}
  public void applyEffectsAfterShipCreation(ShipAPI ship,String id){
 try{if(ship!=null){onShip(ship);CaptainChatter.attach(ship,idx());}
 }catch(Throwable lhFail){Safe.fail("CaptainSkills.applyEffectsAfterShipCreation:18",lhFail);}
}
  public void unapplyEffectsAfterShipCreation(ShipAPI ship,String id){}
  public String getEffectDescription(float level){return CaptainRoster.EFFECT[idx()];}
  public String getEffectPerLevelDescription(){return null;}
  public LevelBasedEffect.ScopeDescription getScopeDescription(){return LevelBasedEffect.ScopeDescription.PILOTED_SHIP;}
 }
 /** Keeps the Hit listener on every fighter the carrier fields, including replacements. */
 public static class FighterBuff implements AdvanceableListener {
  private final ShipAPI carrier;private float t;
  public FighterBuff(ShipAPI c){carrier=c;}
  public void advance(float amount){
 try{
   t+=amount;if(t<0.5f)return;t=0f;
   if(carrier.getAllWings()==null)return;
   for(FighterWingAPI w:carrier.getAllWings())if(w.getWingMembers()!=null)for(ShipAPI f:w.getWingMembers())
    if(f!=null&&!f.hasListenerOfClass(CaptainSignature.Hit.class))f.addListener(new CaptainSignature.Hit(f,10));
  
 }catch(Throwable lhFail){Safe.fail("CaptainSkills.advance:28",lhFail);}
}
 }
 public static class Voss extends Sig{protected int idx(){return 0;}
  protected void onShip(ShipAPI s){if(!s.hasListenerOfClass(CaptainSignature.LastStand.class))s.addListener(new CaptainSignature.LastStand(s));}}
 public static class Sable extends Sig{protected int idx(){return 1;}
  protected void onShip(ShipAPI s){if(!s.hasListenerOfClass(CaptainSignature.Hit.class))s.addListener(new CaptainSignature.Hit(s,1));}}
 public static class Rook extends Sig{protected int idx(){return 2;}
  protected void mod(MutableShipStatsAPI s,String id){s.getBallisticWeaponFluxCostMod().modifyMult(id,0.9f);}
  protected void unmod(MutableShipStatsAPI s,String id){s.getBallisticWeaponFluxCostMod().unmodify(id);}}
 public static class Hana extends Sig{protected int idx(){return 3;}
  protected void mod(MutableShipStatsAPI s,String id){s.getFighterRefitTimeMult().modifyMult(id,0.85f);}
  protected void unmod(MutableShipStatsAPI s,String id){s.getFighterRefitTimeMult().unmodify(id);}}
 public static class Lin extends Sig{protected int idx(){return 4;}
  protected void mod(MutableShipStatsAPI s,String id){s.getCombatWeaponRepairTimeMult().modifyMult(id,1f/1.2f);s.getCombatEngineRepairTimeMult().modifyMult(id,1f/1.2f);}
  protected void unmod(MutableShipStatsAPI s,String id){s.getCombatWeaponRepairTimeMult().unmodify(id);s.getCombatEngineRepairTimeMult().unmodify(id);}}
 public static class Lucien extends Sig{protected int idx(){return 5;}
  protected void mod(MutableShipStatsAPI s,String id){s.getBallisticProjectileSpeedMult().modifyPercent(id,15f);}
  protected void unmod(MutableShipStatsAPI s,String id){s.getBallisticProjectileSpeedMult().unmodify(id);}}
 public static class Nyx extends Sig{protected int idx(){return 6;}
  protected void mod(MutableShipStatsAPI s,String id){s.getSystemCooldownBonus().modifyMult(id,0.9f);}
  protected void unmod(MutableShipStatsAPI s,String id){s.getSystemCooldownBonus().unmodify(id);}}
 public static class Esme extends Sig{protected int idx(){return 7;}
  protected void mod(MutableShipStatsAPI s,String id){s.getAcceleration().modifyPercent(id,25f);s.getDeceleration().modifyPercent(id,25f);}
  protected void unmod(MutableShipStatsAPI s,String id){s.getAcceleration().unmodify(id);s.getDeceleration().unmodify(id);}}
 public static class Darius extends Sig{protected int idx(){return 8;}
  protected void onShip(ShipAPI s){if(!s.hasListenerOfClass(CaptainSignature.Hit.class))s.addListener(new CaptainSignature.Hit(s,8));}}
 public static class Sevrin extends Sig{protected int idx(){return 9;}
  protected void mod(MutableShipStatsAPI s,String id){s.getPhaseCloakActivationCostBonus().modifyMult(id,0.8f);}
  protected void unmod(MutableShipStatsAPI s,String id){s.getPhaseCloakActivationCostBonus().unmodify(id);}}
 public static class Amara extends Sig{protected int idx(){return 10;}
  protected void onShip(ShipAPI s){if(!s.hasListenerOfClass(FighterBuff.class))s.addListener(new FighterBuff(s));}}
 public static class Basilio extends Sig{protected int idx(){return 11;}
  protected void mod(MutableShipStatsAPI s,String id){s.getSuppliesPerMonth().modifyMult(id,0.8f);}
  protected void unmod(MutableShipStatsAPI s,String id){s.getSuppliesPerMonth().unmodify(id);}}

 public static class Thorne extends Sig{protected int idx(){return 12;}
 protected void mod(MutableShipStatsAPI s,String id){s.getArmorDamageTakenMult().modifyMult(id,0.9f);}
 protected void unmod(MutableShipStatsAPI s,String id){s.getArmorDamageTakenMult().unmodify(id);}}
 public static class Vey extends Sig{protected int idx(){return 13;}
 protected void mod(MutableShipStatsAPI s,String id){s.getEnergyWeaponFluxCostMod().modifyMult(id,0.9f);}
 protected void unmod(MutableShipStatsAPI s,String id){s.getEnergyWeaponFluxCostMod().unmodify(id);}}
 public static class Marr extends Sig{protected int idx(){return 14;}
 protected void mod(MutableShipStatsAPI s,String id){s.getSystemCooldownBonus().modifyMult(id,0.9f);}
 protected void unmod(MutableShipStatsAPI s,String id){s.getSystemCooldownBonus().unmodify(id);}}
}
