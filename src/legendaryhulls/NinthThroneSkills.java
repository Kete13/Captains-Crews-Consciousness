package legendaryhulls;
import kete.fo.Safe;
import org.lwjgl.util.vector.Vector2f;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.listeners.AdvanceableListener;
import com.fs.starfarer.api.combat.listeners.DamageDealtModifier;
/** Ninth Throne captain signatures. Each is given only to its captain (npc_only in skill_data.csv). */
public final class NinthThroneSkills {
 private NinthThroneSkills(){}
 /** Valeria, Venom First: missile weapons deal 10 percent more damage. */
 public static class S47 extends CaptainSkills.Sig{protected int idx(){return NinthThroneCaptains.VALERIA;}
  protected void mod(MutableShipStatsAPI s,String id){s.getMissileWeaponDamageMult().modifyPercent(id,10f);}
  protected void unmod(MutableShipStatsAPI s,String id){s.getMissileWeaponDamageMult().unmodify(id);}}
 /** Aurelian, Count the Cost: shields take 5 percent less damage. */
 public static class S48 extends CaptainSkills.Sig{protected int idx(){return NinthThroneCaptains.AURELIAN;}
  protected void mod(MutableShipStatsAPI s,String id){s.getShieldDamageTakenMult().modifyMult(id,0.95f);}
  protected void unmod(MutableShipStatsAPI s,String id){s.getShieldDamageTakenMult().unmodify(id);}}

 public static final String COURT_TEXT="Allied ships within 2000 units deal 5 percent more weapon damage and take 5 percent less armour damage.";
 public static final String THRONE_TEXT="Once per battle, below 30 percent hull, this ship takes 20 percent less hull and armour damage for 20 seconds.";
 /** The Ninth Throne, Court of the Ninth Throne (Aurelian's crest): an aura for nearby allies. */
 public static class S49 extends CaptainSkills.Sig{protected int idx(){return NinthThroneCaptains.THRONE;}
  protected void onShip(ShipAPI s){Court.install(s);}
  public String getEffectDescription(float level){return COURT_TEXT;}}
 /** The Ninth Throne, The Throne Does Not Fall (Valeria's crest): a once-per-battle last stand. Second signature skill. */
 public static class S49b extends CaptainSkills.Sig{protected int idx(){return NinthThroneCaptains.THRONE;}
  protected void onShip(ShipAPI s){if(!s.hasListenerOfClass(Throne.class))s.addListener(new Throne(s));}
  public void applyEffectsAfterShipCreation(ShipAPI ship,String id){
 try{if(ship!=null)onShip(ship);
 }catch(Throwable lhFail){Safe.fail("NinthThroneSkills.applyEffectsAfterShipCreation:28",lhFail);}
}// chatter comes with S49
  public String getEffectDescription(float level){return THRONE_TEXT;}}
 /** Jill, Kick Them While They're Down: 15 percent more damage to overloaded, venting or engine-disabled ships. */
 public static class S50 extends CaptainSkills.Sig{protected int idx(){return NinthThroneCaptains.JILL;}
  protected void onShip(ShipAPI s){if(!s.hasListenerOfClass(Kick.class))s.addListener(new Kick(s));}}
 /** Jack, Keep Her Flying: less combat readiness lost per deployment, faster combat repairs. */
 public static class S51 extends CaptainSkills.Sig{protected int idx(){return NinthThroneCaptains.JACK;}
  protected void mod(MutableShipStatsAPI s,String id){s.getCRPerDeploymentPercent().modifyMult(id,0.8f);s.getCombatWeaponRepairTimeMult().modifyMult(id,0.8f);s.getCombatEngineRepairTimeMult().modifyMult(id,0.8f);}
  protected void unmod(MutableShipStatsAPI s,String id){s.getCRPerDeploymentPercent().unmodify(id);s.getCombatWeaponRepairTimeMult().unmodify(id);s.getCombatEngineRepairTimeMult().unmodify(id);}}

 public static final float COURT_RANGE=2000f;
 /** Pure rule for Jill's signature. */
 public static boolean vulnerable(boolean overloaded,boolean venting,boolean flamedOut){return overloaded||venting||flamedOut;}

 /** Recipient-owned aura: each friendly ship checks for a living Ninth Throne captain in range and clears its own bonus otherwise. */
 public static class Court implements AdvanceableListener {
  static final String ID="lh_nt_court";private final ShipAPI ship;private float clock;
  public Court(ShipAPI s){ship=s;}
  public static void install(ShipAPI source){
   if(Global.getCombatEngine()==null)return;
   for(ShipAPI s:Global.getCombatEngine().getShips())if(!s.isFighter()&&s.getOwner()==source.getOwner()&&!s.hasListenerOfClass(Court.class))s.addListener(new Court(s));
  }
  public void advance(float amount){
 try{
   clock+=amount;if(clock<0.25f)return;clock=0f;if(Global.getCombatEngine()==null)return;
   boolean court=false;
   for(ShipAPI s:Global.getCombatEngine().getShips())
    if(s.isAlive()&&!s.isHulk()&&!s.isFighter()&&s.getOwner()==ship.getOwner()&&CaptainRoster.index(s.getCaptain())==NinthThroneCaptains.THRONE&&SixAuras.near(s,ship,COURT_RANGE)){court=true;break;}
   MutableShipStatsAPI st=ship.getMutableStats();
   st.getBallisticWeaponDamageMult().unmodify(ID);st.getEnergyWeaponDamageMult().unmodify(ID);st.getMissileWeaponDamageMult().unmodify(ID);st.getArmorDamageTakenMult().unmodify(ID);
   if(court&&ship.isAlive()){st.getBallisticWeaponDamageMult().modifyPercent(ID,5f);st.getEnergyWeaponDamageMult().modifyPercent(ID,5f);st.getMissileWeaponDamageMult().modifyPercent(ID,5f);st.getArmorDamageTakenMult().modifyMult(ID,0.95f);}
   if(CaptainRoster.index(ship.getCaptain())==NinthThroneCaptains.THRONE)install(ship);// reinforcements get their own listener
  
 }catch(Throwable lhFail){Safe.fail("NinthThroneSkills.advance:50",lhFail);}
}
 }
 /** The Throne Does Not Fall: once per battle, below 30 percent hull, 20 percent less hull and armour damage for 20 seconds. */
 public static class Throne implements AdvanceableListener {
  static final String ID="lh_nt_throne";private final ShipAPI ship;private boolean used;private float left;
  public Throne(ShipAPI s){ship=s;}
  public void advance(float amount){
 try{
   if(!ship.isAlive()||ship.isHulk())return;
   if(!used&&ship.getHullLevel()<0.3f){used=true;left=20f;}
   MutableShipStatsAPI st=ship.getMutableStats();
   if(left>0f){st.getHullDamageTakenMult().modifyMult(ID,0.8f);st.getArmorDamageTakenMult().modifyMult(ID,0.8f);left=Math.max(0f,left-amount);}
   else{st.getHullDamageTakenMult().unmodify(ID);st.getArmorDamageTakenMult().unmodify(ID);}
  
 }catch(Throwable lhFail){Safe.fail("NinthThroneSkills.advance:65",lhFail);}
}
 }
 public static class Kick implements DamageDealtModifier {
  static final String ID="lh_nt_kick";private final ShipAPI ship;
  public Kick(ShipAPI s){ship=s;}
  public String modifyDamageDealt(Object param,CombatEntityAPI target,DamageAPI damage,Vector2f point,boolean shieldHit){
   damage.getModifier().unmodify(ID);
   WeaponAPI w=param instanceof DamagingProjectileAPI?((DamagingProjectileAPI)param).getWeapon():param instanceof BeamAPI?((BeamAPI)param).getWeapon():null;
   if(w==null||w.getShip()!=ship||!(target instanceof ShipAPI))return null;
   ShipAPI enemy=(ShipAPI)target;if(enemy.getOwner()==ship.getOwner()||!enemy.isAlive())return null;
   boolean flamedOut=enemy.getEngineController()!=null&&enemy.getEngineController().isFlamedOut();
   if(!vulnerable(enemy.getFluxTracker().isOverloaded(),enemy.getFluxTracker().isVenting(),flamedOut))return null;
   damage.getModifier().modifyMult(ID,1.15f);return ID;
  }
 }
}
