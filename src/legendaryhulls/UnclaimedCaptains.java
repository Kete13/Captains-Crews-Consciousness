package legendaryhulls;
import kete.fo.Safe;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.combat.listeners.AdvanceableListener;

/**
 * The Unclaimed: Bridget Penrose (56), Felix Dumas (57), Dr Priya Deshmukh (58) and Oksana Belov (59). Signature skills are
 * npc_only in skill_data.csv; ship hullmods are built into their hulls. Design: documentation/design/the_unclaimed.md.
 */
public final class UnclaimedCaptains {
 private UnclaimedCaptains(){}
 public static final int BRIDGET=56,FELIX=57,PRIYA=58,OKSANA=59;
 public static final float RESCUE_RANGE=800f,RESCUE_MULT=0.92f;

 /** Nobody Left Behind. */
 public static class S56 extends CaptainSkills.Sig{protected int idx(){return BRIDGET;}
  protected void onShip(ShipAPI s){if(!s.hasListenerOfClass(Rescue.class))s.addListener(new Rescue(s));}}
 /** Always an Exit: 10 percent top speed while flux is below half. */
 public static class S57 extends CaptainSkills.Sig{protected int idx(){return FELIX;}
  protected void onShip(ShipAPI s){if(!s.hasListenerOfClass(Exit.class))s.addListener(new Exit(s));}}
 /** Cite Your Sources. */
 public static class S58 extends CaptainSkills.Sig{protected int idx(){return PRIYA;}
  protected void mod(MutableShipStatsAPI s,String id){s.getEnergyWeaponRangeBonus().modifyPercent(id,8f);}
  protected void unmod(MutableShipStatsAPI s,String id){s.getEnergyWeaponRangeBonus().unmodify(id);}}
 /** Right of Salvage: fighters are replaced 15 percent faster. */
 public static class S59 extends CaptainSkills.Sig{protected int idx(){return OKSANA;}
  protected void mod(MutableShipStatsAPI s,String id){s.getFighterRefitTimeMult().modifyMult(id,0.85f);}
  protected void unmod(MutableShipStatsAPI s,String id){s.getFighterRefitTimeMult().unmodify(id);}}

 /** Allied ships within range take less hull damage while the captain is deployed. */
 public static class Rescue implements AdvanceableListener {
  static final String ID="lh_nobody_left_behind";final ShipAPI ship;final Set<ShipAPI> held=new HashSet<ShipAPI>();float clock;
  Rescue(ShipAPI s){ship=s;}
  public void advance(float amount){
   try{
    clock+=amount;if(clock<0.5f)return;clock=0f;
    Set<ShipAPI> now=new HashSet<ShipAPI>();
    if(ship.isAlive()&&!ship.isHulk()&&Global.getCombatEngine()!=null)
     for(ShipAPI t:Global.getCombatEngine().getShips())
      if(t!=ship&&t.isAlive()&&!t.isHulk()&&!t.isFighter()&&!t.isShuttlePod()&&t.getOwner()==ship.getOwner()&&FiveHullmods.near(ship,t,RESCUE_RANGE))now.add(t);
    for(ShipAPI t:now)if(held.add(t))t.getMutableStats().getHullDamageTakenMult().modifyMult(ID,RESCUE_MULT);
    for(Iterator<ShipAPI> it=held.iterator();it.hasNext();){ShipAPI t=it.next();if(!now.contains(t)){t.getMutableStats().getHullDamageTakenMult().unmodify(ID);it.remove();}}
   }catch(Throwable lhFail){Safe.fail("UnclaimedCaptains.Rescue.advance",lhFail);}
  }
 }
 public static class Exit implements AdvanceableListener {
  static final String ID="lh_always_an_exit";final ShipAPI ship;Exit(ShipAPI s){ship=s;}
  public void advance(float amount){
   try{MutableShipStatsAPI st=ship.getMutableStats();
    if(ship.isAlive()&&ship.getFluxLevel()<0.5f)st.getMaxSpeed().modifyPercent(ID,10f);else st.getMaxSpeed().unmodify(ID);
   }catch(Throwable lhFail){Safe.fail("UnclaimedCaptains.Exit.advance",lhFail);}
  }
 }

 /** Ship hullmods: lh_unc_bridget, lh_unc_felix, lh_unc_priya, lh_unc_oksana. */
 public static class Mods extends BaseHullMod {
  public boolean isApplicableToShip(ShipAPI s){return false;}
  public String getUnapplicableReason(ShipAPI s){return "Built into its named hull.";}
  public void applyEffectsBeforeShipCreation(HullSize size,MutableShipStatsAPI s,String id){
   try{
    if(id.equals("lh_unc_bridget")){s.getArmorBonus().modifyPercent(id,10f);s.getRepairRatePercentPerDay().modifyPercent(id,10f);}
    else if(id.equals("lh_unc_felix")){s.getSystemRegenBonus().modifyPercent(id,15f);s.getSystemCooldownBonus().modifyMult(id,0.85f);}
    else if(id.equals("lh_unc_priya"))s.getEnergyWeaponFluxCostMod().modifyMult(id,0.90f);
    else if(id.equals("lh_unc_oksana"))s.getDynamic().getMod("individual_ship_recovery_mod").modifyFlat(id,0.15f);
   }catch(Throwable lhFail){Safe.fail("UnclaimedCaptains.Mods.before",lhFail);}
  }
 }
}
