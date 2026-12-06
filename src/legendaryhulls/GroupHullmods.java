package legendaryhulls;
import kete.fo.Safe;
import java.util.*;
import org.lwjgl.util.vector.Vector2f;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.combat.listeners.*;
/** Per-ship state. Shared effects are named, non-stacking and re-evaluated when partners leave. */
public class GroupHullmods extends BaseHullMod {
 public boolean isApplicableToShip(ShipAPI s){return false;}
 public String getUnapplicableReason(ShipAPI s){return "Built into its named group hull.";}
 public void applyEffectsBeforeShipCreation(HullSize size,MutableShipStatsAPI s,String id){
 try{if(id.equals("lh_group_false_manifest"))s.getCargoMod().modifyPercent(id,30);
 }catch(Throwable lhFail){Safe.fail("GroupHullmods.applyEffectsBeforeShipCreation:12",lhFail);}
}
 public void applyEffectsAfterShipCreation(ShipAPI s,String id){
 try{attach(s);
 }catch(Throwable lhFail){Safe.fail("GroupHullmods.applyEffectsAfterShipCreation:13",lhFail);}
}
 public static void attach(ShipAPI s){if(!s.hasListenerOfClass(State.class))s.addListener(new State(s));}
 static int hull(ShipAPI s){return HeroCampaign.heroIndex(s.getHullSpec().getHullId());}
 static boolean near(ShipAPI a,ShipAPI b,float r){return FiveHullmods.near(a,b,r);}
 static List<ShipAPI> allies(ShipAPI s,float range){List<ShipAPI> out=new ArrayList<ShipAPI>();for(ShipAPI t:Global.getCombatEngine().getShips())if(t.isAlive()&&!t.isHulk()&&!t.isFighter()&&!t.isShuttlePod()&&t.getOwner()==s.getOwner()&&near(s,t,range))out.add(t);return out;}
 static ShipAPI partner(ShipAPI s,int index,float range){for(ShipAPI t:allies(s,range))if(hull(t)==index)return t;return null;}
 static int ledgerCount(ShipAPI s){int n=0;Set<Integer> unique=new HashSet<Integer>();for(ShipAPI t:allies(s,1200)){int i=hull(t);if(i>=29&&i<=31&&unique.add(i))n++;}return n;}
 static ShipAPI mark(ShipAPI s){ShipAPI fury=partner(s,29,1200);if(fury!=null&&FiveHullmods.enemy(fury,fury.getShipTarget())&&near(fury,fury.getShipTarget(),1200))return fury.getShipTarget();return null;}
 static Buff buff(ShipAPI s){if(!s.hasListenerOfClass(Buff.class))s.addListener(new Buff(s));return s.getListeners(Buff.class).get(0);}
 static void damage(MutableShipStatsAPI s,String id,float percent){s.getBallisticWeaponDamageMult().modifyPercent(id,percent);s.getEnergyWeaponDamageMult().modifyPercent(id,percent);s.getMissileWeaponDamageMult().modifyPercent(id,percent);}
 static void clearDamage(MutableShipStatsAPI s,String id){s.getBallisticWeaponDamageMult().unmodify(id);s.getEnergyWeaponDamageMult().unmodify(id);s.getMissileWeaponDamageMult().unmodify(id);}
 static void flux(MutableShipStatsAPI s,String id,boolean active){if(active){s.getBallisticWeaponFluxCostMod().modifyMult(id,0.9f);s.getEnergyWeaponFluxCostMod().modifyMult(id,0.9f);s.getMissileWeaponFluxCostMod().modifyMult(id,0.9f);}else{s.getBallisticWeaponFluxCostMod().unmodify(id);s.getEnergyWeaponFluxCostMod().unmodify(id);s.getMissileWeaponFluxCostMod().unmodify(id);}}
 public static class Buff implements AdvanceableListener {
  final ShipAPI ship;float guardian,slip,resonance,link,breach;
  Buff(ShipAPI s){ship=s;}
  public void advance(float a){
 try{if(Global.getCombatEngine()==null||Global.getCombatEngine().isPaused())return;MutableShipStatsAPI st=ship.getMutableStats();
   if(guardian>0)SixCaptainSkills.resistance(st,"lh_group_guardian",0.85f);else SixCaptainSkills.clear(st,"lh_group_guardian");
   if(slip>0){st.getMaxSpeed().modifyPercent("lh_group_slip",10);st.getAcceleration().modifyPercent("lh_group_slip",20);st.getDeceleration().modifyPercent("lh_group_slip",20);st.getMaxTurnRate().modifyPercent("lh_group_slip",20);st.getTurnAcceleration().modifyPercent("lh_group_slip",20);}else{st.getMaxSpeed().unmodify("lh_group_slip");st.getAcceleration().unmodify("lh_group_slip");st.getDeceleration().unmodify("lh_group_slip");st.getMaxTurnRate().unmodify("lh_group_slip");st.getTurnAcceleration().unmodify("lh_group_slip");}
   if(resonance>0)st.getFluxDissipation().modifyPercent("lh_group_resonance",15);else st.getFluxDissipation().unmodify("lh_group_resonance");flux(st,"lh_group_link",link>0);
   for(String id:new String[]{"lh_group_breach"}){if(breach>0){st.getBallisticWeaponFluxCostMod().modifyMult(id,1.1f);st.getEnergyWeaponFluxCostMod().modifyMult(id,1.1f);st.getMissileWeaponFluxCostMod().modifyMult(id,1.1f);}else{st.getBallisticWeaponFluxCostMod().unmodify(id);st.getEnergyWeaponFluxCostMod().unmodify(id);st.getMissileWeaponFluxCostMod().unmodify(id);}}
   guardian=Math.max(0,guardian-a);slip=Math.max(0,slip-a);resonance=Math.max(0,resonance-a);link=Math.max(0,link-a);breach=Math.max(0,breach-a);
  
 }catch(Throwable lhFail){Safe.fail("GroupHullmods.advance:28",lhFail);}
}
 }
 public static class Takeover implements DamageDealtModifier {
  final ShipAPI ship;Takeover(ShipAPI s){ship=s;}
  public String modifyDamageDealt(Object p,CombatEntityAPI target,DamageAPI d,Vector2f point,boolean shield){String id="lh_group_takeover";d.getModifier().unmodify(id);if(FiveHullmods.weapon(p,ship)==null||target!=mark(ship))return null;if(ledgerCount(ship)>=2)d.getModifier().modifyPercent(id,5);float emp=d.getFluxComponent()*0.25f;if(d.isDps())emp*=d.getDpsDuration();if(emp>0&&point!=null)Global.getCombatEngine().applyDamage("lh_group_takeover_emp",target,point,0,d.getType(),emp,!shield,false,ship,false);return id;}
 }
 public static class ArmourAura implements AdvanceableListener {
  final ShipAPI ship;ArmourAura(ShipAPI s){ship=s;}
  public void advance(float a){
 try{if(Global.getCombatEngine()==null||Global.getCombatEngine().isPaused())return;if(partner(ship,32,900)!=null)ship.getMutableStats().getArmorDamageTakenMult().modifyMult("lh_group_line",0.92f);else ship.getMutableStats().getArmorDamageTakenMult().unmodify("lh_group_line");
 }catch(Throwable lhFail){Safe.fail("GroupHullmods.advance:42",lhFail);}
}
 }
 public static class FighterCounter implements AdvanceableListener {final ShipAPI ship;float left;FighterCounter(ShipAPI s){ship=s;}public void advance(float a){
 try{if(Global.getCombatEngine()==null||Global.getCombatEngine().isPaused())return;if(left>0)damage(ship.getMutableStats(),"lh_counterstrike",10);else clearDamage(ship.getMutableStats(),"lh_counterstrike");left=Math.max(0,left-a);
 }catch(Throwable lhFail){Safe.fail("GroupHullmods.advance:44",lhFail);}
}}
 public static class State implements AdvanceableListener {
  final ShipAPI ship;final int index;boolean was,escaped;float pulse,counter,escape,oldFlux;Map<ShipAPI,Float> hp=new HashMap<ShipAPI,Float>();
  State(ShipAPI s){ship=s;index=hull(s);oldFlux=s.getCurrFlux();}
  public void advance(float a){
 try{if(!FiveHullmods.running(ship))return;ShipSystemAPI sys=ship.getSystem();boolean active=sys!=null&&(sys.isActive()||sys.isChargeup());boolean fired=active&&!was;was=active;MutableShipStatsAPI st=ship.getMutableStats();
   if(index==30&&fired){ShipAPI t=ship.getShipTarget();if(FiveHullmods.enemy(ship,t)&&near(ship,t,900))buff(t).breach=4;}
   if(index==31){ShipAPI t=ship.getShipTarget();if(FiveHullmods.enemy(ship,t)&&near(ship,t,800)){st.getMaxSpeed().modifyPercent("lh_collection_due",15);damage(st,"lh_collection_due",t==mark(ship)?15:10);}else{st.getMaxSpeed().unmodify("lh_collection_due");clearDamage(st,"lh_collection_due");}}
   if(index==33&&fired){ShipAPI target=null;float best=Float.MAX_VALUE;for(ShipAPI t:allies(ship,600))if(t!=ship){float x=t.getLocation().x-ship.getLocation().x,y=t.getLocation().y-ship.getLocation().y,d=x*x+y*y;if(d<best){target=t;best=d;}}if(target!=null)buff(target).guardian=4;}
   if(index==35&&fired)for(ShipAPI t:allies(ship,900))buff(t).slip=4;
   if(index==37){if(!escaped&&ship.getHullLevel()<0.3f){escaped=true;escape=5;}if(escape>0){st.getMaxSpeed().modifyPercent("lh_impossible_escape",50);SixCaptainSkills.resistance(st,"lh_impossible_escape",0.75f);}else{st.getMaxSpeed().unmodify("lh_impossible_escape");SixCaptainSkills.clear(st,"lh_impossible_escape");}escape=Math.max(0,escape-a);}
   if(index==39||index==40){ShipAPI other=partner(ship,index==39?40:39,1200);if(other!=null){st.getFluxCapacity().modifyPercent("lh_choir_pair",5);if(fired){Buff b=buff(other);b.link=4;if(index==39)b.resonance=6;}if(index==40){Object data=other.getCustomData().get("lh_choir_flux_falling");boolean falling=Boolean.TRUE.equals(data)||other.getFluxTracker().isVenting();if(falling){damage(st,"lh_feedback",10);st.getBallisticRoFMult().modifyPercent("lh_feedback",10);st.getEnergyRoFMult().modifyPercent("lh_feedback",10);}else clearFeedback(st);}}else{st.getFluxCapacity().unmodify("lh_choir_pair");clearFeedback(st);}ship.setCustomData("lh_choir_flux_falling",ship.getCurrFlux()<oldFlux-0.1f);oldFlux=ship.getCurrFlux();}
   counter=Math.max(0,counter-a);pulse+=a;if(pulse<0.25f)return;pulse=0;
   for(ShipAPI t:allies(ship,1200)){if(index==29&&!t.hasListenerOfClass(Takeover.class))t.addListener(new Takeover(t));if(index==32&&near(ship,t,900)&&!t.hasListenerOfClass(ArmourAura.class))t.addListener(new ArmourAura(t));if(index==34&&near(ship,t,900)){Float previous=hp.put(t,t.getHitpoints());if(previous!=null&&t.getHitpoints()<previous-0.1f)counter=6;}}
   if(index==34&&ship.getAllWings()!=null)for(FighterWingAPI wing:ship.getAllWings())for(ShipAPI fighter:wing.getWingMembers()){if(!fighter.hasListenerOfClass(FighterCounter.class))fighter.addListener(new FighterCounter(fighter));for(FighterCounter effect:fighter.getListeners(FighterCounter.class))if(counter>0)effect.left=counter;}
  
 }catch(Throwable lhFail){Safe.fail("GroupHullmods.advance:48",lhFail);}
}
  void clearFeedback(MutableShipStatsAPI s){clearDamage(s,"lh_feedback");s.getBallisticRoFMult().unmodify("lh_feedback");s.getEnergyRoFMult().unmodify("lh_feedback");}
 }
}
