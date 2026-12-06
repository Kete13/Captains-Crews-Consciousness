package legendaryhulls;
import kete.fo.Safe;
import java.util.*;
import org.lwjgl.util.vector.Vector2f;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.listeners.*;
/** Combat-local pack state; no campaign references, permanent debuffs or duplicate auras. */
public class CrowsHullmods extends BaseHullMod {
 public boolean isApplicableToShip(ShipAPI s){return false;}
 public String getUnapplicableReason(ShipAPI s){return "Built into a Murder of Crows ship.";}
 public void applyEffectsAfterShipCreation(ShipAPI s,String id){
 try{attach(s);
 }catch(Throwable lhFail){Safe.fail("CrowsHullmods.applyEffectsAfterShipCreation:11",lhFail);}
}
 static boolean crow(ShipAPI s){if(s==null||!s.isAlive()||s.isHulk()||s.isFighter())return false;int i=GroupHullmods.hull(s);return i>=41&&i<=45;}
 static State state(ShipAPI s){attach(s);return s.getListeners(State.class).get(0);}
 static void attach(ShipAPI s){if(!s.hasListenerOfClass(State.class))s.addListener(new State(s));}
 static List<ShipAPI> pack(ShipAPI source,float range){List<ShipAPI> out=new ArrayList<ShipAPI>();for(ShipAPI t:Global.getCombatEngine().getShips())if(crow(t)&&t.getOwner()==source.getOwner()&&FiveHullmods.near(source,t,range))out.add(t);return out;}
 static State gallows(ShipAPI ship){for(ShipAPI t:pack(ship,2000))if(GroupHullmods.hull(t)==41)return state(t);return null;}
 public static class Breach implements AdvanceableListener {
  final ShipAPI ship;float left=3;Breach(ShipAPI s){ship=s;}
  public void advance(float a){
 try{if(Global.getCombatEngine()==null||Global.getCombatEngine().isPaused())return;left=Math.max(0,left-a);MutableShipStatsAPI st=ship.getMutableStats();if(left>0){st.getEnergyWeaponFluxCostMod().modifyPercent("lh_crow_blackout",10);st.getBallisticWeaponFluxCostMod().modifyPercent("lh_crow_blackout",10);st.getMissileWeaponFluxCostMod().modifyPercent("lh_crow_blackout",10);}else{st.getEnergyWeaponFluxCostMod().unmodify("lh_crow_blackout");st.getBallisticWeaponFluxCostMod().unmodify("lh_crow_blackout");st.getMissileWeaponFluxCostMod().unmodify("lh_crow_blackout");}
 }catch(Throwable lhFail){Safe.fail("CrowsHullmods.advance:19",lhFail);}
}
 }
 public static class State implements AdvanceableListener,DamageDealtModifier {
  final ShipAPI ship;final int index;ShipAPI mark;float markLeft,cooldown,killBonus,protect,daring,oldHP;boolean systemWas;
  State(ShipAPI s){ship=s;index=GroupHullmods.hull(s);oldHP=s.getHitpoints();}
  public void advance(float a){
 try{if(!FiveHullmods.running(ship))return;MutableShipStatsAPI st=ship.getMutableStats();cooldown=Math.max(0,cooldown-a);markLeft=Math.max(0,markLeft-a);killBonus=Math.max(0,killBonus-a);protect=Math.max(0,protect-a);daring=Math.max(0,daring-a);
   if(index==41){
    if(mark!=null&&(!mark.isAlive()||mark.isHulk())){for(ShipAPI ally:pack(ship,2000))state(ally).killBonus=6;cooldown=Math.max(0,cooldown-5);mark=null;markLeft=0;}
    if(markLeft<=0)mark=null;
    ShipAPI target=ship.getShipTarget();if(mark==null&&cooldown<=0&&FiveHullmods.enemy(ship,target)&&FiveHullmods.near(ship,target,1200)){mark=target;markLeft=15;cooldown=20;}
    if(ship.getHitpoints()<oldHP-0.1f){for(ShipAPI ally:pack(ship,1500))if(ally!=ship){state(ally).protect=4;if(ally.getShipAI()!=null&&FiveHullmods.enemy(ship,target)&&FiveHullmods.near(ship,target,1200)&&ally.getAIFlags()!=null)ally.getAIFlags().setFlag(ShipwideAIFlags.AIFlags.BIGGEST_THREAT,2f,target);}}oldHP=ship.getHitpoints();
   }
   int partners=0;ShipAPI target=ship.getShipTarget();if(index>=42&&FiveHullmods.enemy(ship,target)&&FiveHullmods.near(ship,target,1000))for(ShipAPI ally:pack(ship,800))if(GroupHullmods.hull(ally)>=42&&ally.getShipTarget()==target)partners++;
   if(partners>=2){st.getMaxSpeed().modifyPercent("lh_murder_tactics",5);st.getFluxDissipation().modifyPercent("lh_murder_tactics",5);}else{st.getMaxSpeed().unmodify("lh_murder_tactics");st.getFluxDissipation().unmodify("lh_murder_tactics");}
   if(index==44){ShipSystemAPI sys=ship.getSystem();boolean active=sys!=null&&(sys.isActive()||sys.isChargeup());if(active&&!systemWas)daring=3;systemWas=active;}
   speed(st,"lh_protect_gallows",protect,15);speed(st,"lh_daring_approach",daring,15);
   if(killBonus>0)st.getFluxDissipation().modifyPercent("lh_murder_complete",10);else st.getFluxDissipation().unmodify("lh_murder_complete");
   State lead=gallows(ship);if(index>=42&&lead!=null&&lead.mark!=null&&target==lead.mark)st.getAutofireAimAccuracy().modifyPercent("lh_death_warrant",10);else st.getAutofireAimAccuracy().unmodify("lh_death_warrant");
   if(index==45){st.getBeamPDWeaponRangeBonus().modifyPercent("lh_wings_murder",15);st.getNonBeamPDWeaponRangeBonus().modifyPercent("lh_wings_murder",15);}
  
 }catch(Throwable lhFail){Safe.fail("CrowsHullmods.advance:24",lhFail);}
}
  static void speed(MutableShipStatsAPI s,String id,float left,float value){if(left>0)s.getMaxSpeed().modifyPercent(id,value);else s.getMaxSpeed().unmodify(id);}
  public String modifyDamageDealt(Object p,CombatEntityAPI target,DamageAPI d,Vector2f point,boolean shield){String id="lh_crows_damage";d.getModifier().unmodify(id);WeaponAPI weapon=FiveHullmods.weapon(p,ship);if(weapon==null)return null;float bonus=0;
   if(target instanceof ShipAPI){ShipAPI victim=(ShipAPI)target;if(!FiveHullmods.enemy(ship,victim))return null;
    State lead=gallows(ship);if(index>=42&&lead!=null&&lead.mark==victim&&lead.markLeft>0)bonus+=10;
    if(index==42&&!shield&&victim.getHullLevel()<1f&&point!=null&&victim.getArmorGrid()!=null){int[] cell=victim.getArmorGrid().getCellAtLocation(point);float[][] grid=victim.getArmorGrid().getGrid();if(cell!=null&&grid!=null&&cell[0]>=0&&cell[0]<grid.length&&cell[1]>=0&&cell[1]<grid[cell[0]].length&&grid[cell[0]][cell[1]]>0)bonus+=10;}
    if(index==43&&weapon.getType()==WeaponAPI.WeaponType.ENERGY){if(!victim.hasListenerOfClass(Breach.class))victim.addListener(new Breach(victim));for(Breach b:victim.getListeners(Breach.class))b.left=3;}
   }
   if(index==45&&weapon.hasAIHint(WeaponAPI.AIHints.PD)&&(target instanceof MissileAPI||target instanceof ShipAPI&&((ShipAPI)target).isFighter()))bonus+=15;
   if(bonus>0){d.getModifier().modifyPercent(id,bonus);return id;}return null;
  }
 }
}
