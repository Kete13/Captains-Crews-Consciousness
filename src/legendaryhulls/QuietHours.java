package legendaryhulls;
import kete.fo.Safe;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.combat.listeners.AdvanceableListener;

/**
 * The Quiet Hours: Anouk Bisset (53), Oswald Nkrumah (54) and Leonie Sokolov (55). Signature skills are npc_only in
 * skill_data.csv; the ship hullmods are built into their hulls. Design: documentation/design/the_quiet_hours.md.
 */
public final class QuietHours {
 private QuietHours(){}
 public static final int ANOUK=53,OSWALD=54,LEONIE=55;
 /** Anouk: allied ships within this range take this much less damage while she is deployed. */
 public static final float WATCH_RANGE=600f,WATCH_MULT=0.94f;
 /** Oswald: enemy ships within this range have weapon turn rate reduced to this multiple. */
 public static final float LISTEN_RANGE=1000f,LISTEN_MULT=0.92f;
 static final float TICK=0.5f;

 /** Still on Watch. */
 public static class S53 extends CaptainSkills.Sig{protected int idx(){return ANOUK;}
  protected void onShip(ShipAPI s){if(!s.hasListenerOfClass(Watch.class))s.addListener(new Watch(s));}}
 /** Listen First. */
 public static class S54 extends CaptainSkills.Sig{protected int idx(){return OSWALD;}
  protected void onShip(ShipAPI s){if(!s.hasListenerOfClass(Listen.class))s.addListener(new Listen(s));}}
 /** Practised Departures: plain stat bonus. */
 public static class S55 extends CaptainSkills.Sig{protected int idx(){return LEONIE;}
  protected void mod(MutableShipStatsAPI s,String id){
   s.getMaxSpeed().modifyPercent(id,10f);s.getAcceleration().modifyPercent(id,10f);s.getDeceleration().modifyPercent(id,10f);
   s.getTurnAcceleration().modifyPercent(id,10f);s.getMaxTurnRate().modifyPercent(id,10f);}
  protected void unmod(MutableShipStatsAPI s,String id){
   s.getMaxSpeed().unmodify(id);s.getAcceleration().unmodify(id);s.getDeceleration().unmodify(id);
   s.getTurnAcceleration().unmodify(id);s.getMaxTurnRate().unmodify(id);}}

 /** Tracks ships in range and applies or removes a named modifier; shared by both aura skills. */
 abstract static class Aura implements AdvanceableListener {
  final ShipAPI ship;final String id;float clock;final Set<ShipAPI> held=new HashSet<ShipAPI>();
  Aura(ShipAPI s,String id){ship=s;this.id=id;}
  abstract boolean wants(ShipAPI other);abstract float range();
  abstract void on(MutableShipStatsAPI st);abstract void off(MutableShipStatsAPI st);
  public void advance(float amount){
   try{
    clock+=amount;if(clock<TICK)return;clock=0f;
    Set<ShipAPI> now=new HashSet<ShipAPI>();
    if(ship.isAlive()&&!ship.isHulk()&&Global.getCombatEngine()!=null)
     for(ShipAPI t:Global.getCombatEngine().getShips())
      if(t!=ship&&t.isAlive()&&!t.isHulk()&&!t.isFighter()&&!t.isShuttlePod()&&wants(t)&&FiveHullmods.near(ship,t,range()))now.add(t);
    for(ShipAPI t:now)if(held.add(t))on(t.getMutableStats());
    for(Iterator<ShipAPI> it=held.iterator();it.hasNext();){ShipAPI t=it.next();if(!now.contains(t)){off(t.getMutableStats());it.remove();}}
   }catch(Throwable lhFail){Safe.fail("QuietHours.Aura.advance",lhFail);}
  }
 }
 public static class Watch extends Aura{
  Watch(ShipAPI s){super(s,"lh_still_on_watch");}
  boolean wants(ShipAPI o){return o.getOwner()==ship.getOwner();}float range(){return WATCH_RANGE;}
  void on(MutableShipStatsAPI s){s.getShieldDamageTakenMult().modifyMult(id,WATCH_MULT);s.getArmorDamageTakenMult().modifyMult(id,WATCH_MULT);s.getHullDamageTakenMult().modifyMult(id,WATCH_MULT);}
  void off(MutableShipStatsAPI s){s.getShieldDamageTakenMult().unmodify(id);s.getArmorDamageTakenMult().unmodify(id);s.getHullDamageTakenMult().unmodify(id);}
 }
 public static class Listen extends Aura{
  Listen(ShipAPI s){super(s,"lh_listen_first");}
  boolean wants(ShipAPI o){return o.getOwner()!=ship.getOwner();}float range(){return LISTEN_RANGE;}
  void on(MutableShipStatsAPI s){s.getWeaponTurnRateBonus().modifyMult(id,LISTEN_MULT);}
  void off(MutableShipStatsAPI s){s.getWeaponTurnRateBonus().unmodify(id);}
 }

 /** Ship hullmods: lh_qh_anouk, lh_qh_oswald, lh_qh_leonie. */
 public static class Mods extends BaseHullMod {
  public boolean isApplicableToShip(ShipAPI s){return false;}
  public String getUnapplicableReason(ShipAPI s){return "Built into its named hull.";}
  public void applyEffectsBeforeShipCreation(HullSize size,MutableShipStatsAPI s,String id){
   try{
    if(id.equals("lh_qh_anouk"))s.getArmorBonus().modifyPercent(id,10f);
    else if(id.equals("lh_qh_oswald")){s.getPhaseCloakCooldownBonus().modifyMult(id,0.88f);s.getPhaseCloakUpkeepCostBonus().modifyMult(id,0.88f);}
    else if(id.equals("lh_qh_leonie")){s.getZeroFluxSpeedBoost().modifyPercent(id,15f);s.getEngineHealthBonus().modifyPercent(id,10f);}
   }catch(Throwable lhFail){Safe.fail("QuietHours.Mods.before",lhFail);}
  }
  public void applyEffectsAfterShipCreation(ShipAPI s,String id){
   try{if(id.equals("lh_qh_anouk")&&!s.hasListenerOfClass(Plating.class))s.addListener(new Plating(s,id));
   }catch(Throwable lhFail){Safe.fail("QuietHours.Mods.after",lhFail);}
  }
 }
 /** Anouk's hullmod: 8 percent more shield efficiency while below half flux. */
 public static class Plating implements AdvanceableListener {
  final ShipAPI ship;final String id;Plating(ShipAPI s,String id){ship=s;this.id=id;}
  public void advance(float amount){
   try{MutableShipStatsAPI st=ship.getMutableStats();
    if(ship.isAlive()&&ship.getFluxLevel()<0.5f)st.getShieldDamageTakenMult().modifyMult(id,0.92f);else st.getShieldDamageTakenMult().unmodify(id);
   }catch(Throwable lhFail){Safe.fail("QuietHours.Plating.advance",lhFail);}
  }
 }
}
