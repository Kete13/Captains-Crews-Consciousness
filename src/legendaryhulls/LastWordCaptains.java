package legendaryhulls;
import kete.fo.Safe;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.combat.listeners.AdvanceableListener;
import com.fs.starfarer.api.combat.listeners.DamageDealtModifier;
import com.fs.starfarer.api.impl.campaign.ids.Stats;
import org.lwjgl.util.vector.Vector2f;

/**
 * The Last Word: Beatrice Havelock (60), Rafael Montoya (61) and Edith Farrow (62). Signature skills are npc_only in
 * skill_data.csv; ship hullmods are built into their hulls. Design: documentation/design/the_last_word.md.
 */
public final class LastWordCaptains {
 private LastWordCaptains(){}
 public static final int BEATRICE=60,RAFAEL=61,EDITH=62;
 /** Beatrice: targets above this flux level take this much more damage. */
 public static final float COMMITTED_FLUX=0.5f,COMMITTED_MULT=1.10f;
 /** Rafael: rate-of-fire bonus for this many seconds at the start of a battle. */
 public static final float OPEN_SECONDS=15f,OPEN_PERCENT=15f;

 /** Punish the Committed. */
 public static class S60 extends CaptainSkills.Sig{protected int idx(){return BEATRICE;}
  protected void onShip(ShipAPI s){if(!s.hasListenerOfClass(Punish.class))s.addListener(new Punish(s));}}
 /** Cold Open. */
 public static class S61 extends CaptainSkills.Sig{protected int idx(){return RAFAEL;}
  protected void onShip(ShipAPI s){if(!s.hasListenerOfClass(Open.class))s.addListener(new Open(s));}}
 /** Clean Solution: missile damage +8 percent, missile range +10 percent. */
 public static class S62 extends CaptainSkills.Sig{protected int idx(){return EDITH;}
  protected void mod(MutableShipStatsAPI s,String id){s.getMissileWeaponDamageMult().modifyPercent(id,8f);s.getMissileWeaponRangeBonus().modifyPercent(id,10f);}
  protected void unmod(MutableShipStatsAPI s,String id){s.getMissileWeaponDamageMult().unmodify(id);s.getMissileWeaponRangeBonus().unmodify(id);}}

 /** Damage to targets above half flux is increased. */
 public static class Punish implements DamageDealtModifier {
  static final String ID="lh_punish_the_committed";final ShipAPI ship;Punish(ShipAPI s){ship=s;}
  public String modifyDamageDealt(Object param,CombatEntityAPI target,DamageAPI damage,Vector2f point,boolean shieldHit){
   try{
    if(target instanceof ShipAPI&&target!=ship&&((ShipAPI)target).getFluxLevel()>=COMMITTED_FLUX&&((ShipAPI)target).getOwner()!=ship.getOwner()){damage.getModifier().modifyMult(ID,COMMITTED_MULT);return ID;}
   }catch(Throwable lhFail){Safe.fail("LastWordCaptains.Punish",lhFail);}
   return null;
  }
 }
 /** Rate of fire is raised for the first seconds of the battle. */
 public static class Open implements AdvanceableListener {
  static final String ID="lh_cold_open";final ShipAPI ship;float t;boolean on;Open(ShipAPI s){ship=s;}
  public void advance(float amount){
   try{
    t+=amount;MutableShipStatsAPI st=ship.getMutableStats();
    if(t<OPEN_SECONDS&&ship.isAlive()){if(!on){on=true;st.getBallisticRoFMult().modifyPercent(ID,OPEN_PERCENT);st.getEnergyRoFMult().modifyPercent(ID,OPEN_PERCENT);st.getMissileRoFMult().modifyPercent(ID,OPEN_PERCENT);}}
    else if(on){on=false;st.getBallisticRoFMult().unmodify(ID);st.getEnergyRoFMult().unmodify(ID);st.getMissileRoFMult().unmodify(ID);}
   }catch(Throwable lhFail){Safe.fail("LastWordCaptains.Open.advance",lhFail);}
  }
 }

 /** Ship hullmods: lh_lw_beatrice, lh_lw_rafael, lh_lw_edith. */
 public static class Mods extends BaseHullMod {
  public boolean isApplicableToShip(ShipAPI s){return false;}
  public String getUnapplicableReason(ShipAPI s){return "Built into its named hull.";}
  public void applyEffectsBeforeShipCreation(HullSize size,MutableShipStatsAPI s,String id){
   try{
    if(id.equals("lh_lw_beatrice")){s.getTurnAcceleration().modifyPercent(id,15f);s.getMaxTurnRate().modifyPercent(id,10f);}
    else if(id.equals("lh_lw_rafael"))s.getDynamic().getMod(Stats.ELECTRONIC_WARFARE_FLAT).modifyFlat(id,5f);
    else if(id.equals("lh_lw_edith")){s.getMissileAmmoBonus().modifyPercent(id,20f);s.getMissileAmmoRegenMult().modifyMult(id,1.15f);}
   }catch(Throwable lhFail){Safe.fail("LastWordCaptains.Mods.before",lhFail);}
  }
 }
}
