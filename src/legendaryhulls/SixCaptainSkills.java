package legendaryhulls;
import kete.fo.Safe;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.listeners.*;
import org.lwjgl.util.vector.Vector2f;
public class SixCaptainSkills {
 public static class Venn extends CaptainSkills.Sig{protected int idx(){return 15;}protected void mod(MutableShipStatsAPI s,String id){s.getWeaponMalfunctionChance().modifyMult(id,0.75f);}protected void unmod(MutableShipStatsAPI s,String id){s.getWeaponMalfunctionChance().unmodify(id);}protected void onShip(ShipAPI s){if(!s.hasListenerOfClass(Survival.class))s.addListener(new Survival(s));}}
 public static class Corven extends CaptainSkills.Sig{protected int idx(){return 16;}protected void mod(MutableShipStatsAPI s,String id){s.getCRLossPerSecondPercent().modifyMult(id,0.9f);}protected void unmod(MutableShipStatsAPI s,String id){s.getCRLossPerSecondPercent().unmodify(id);}protected void onShip(ShipAPI s){SixAuras.install(s);}}
 public static class Sol extends CaptainSkills.Sig{protected int idx(){return 17;}protected void mod(MutableShipStatsAPI s,String id){s.getFighterRefitTimeMult().modifyMult(id,1f/1.15f);s.getCRPerDeploymentPercent().modifyMult(id,0.9f);}protected void unmod(MutableShipStatsAPI s,String id){s.getFighterRefitTimeMult().unmodify(id);s.getCRPerDeploymentPercent().unmodify(id);}}
 public static class Rask extends CaptainSkills.Sig{protected int idx(){return 18;}protected void onShip(ShipAPI s){if(!s.hasListenerOfClass(PhaseTiming.class))s.addListener(new PhaseTiming(s));}}
 public static class Finch extends CaptainSkills.Sig{protected int idx(){return 19;}protected void mod(MutableShipStatsAPI s,String id){s.getDynamic().getMod("lh_emp_dealt").modifyPercent(id,20);}protected void unmod(MutableShipStatsAPI s,String id){s.getDynamic().getMod("lh_emp_dealt").unmodify(id);}protected void onShip(ShipAPI s){emp(s);if(!s.hasListenerOfClass(Disrupt.class))s.addListener(new Disrupt(s));}}
 public static class Korr extends CaptainSkills.Sig{protected int idx(){return 20;}protected void mod(MutableShipStatsAPI s,String id){s.getBallisticWeaponFluxCostMod().modifyMult(id,0.9f);}protected void unmod(MutableShipStatsAPI s,String id){s.getBallisticWeaponFluxCostMod().unmodify(id);}protected void onShip(ShipAPI s){if(!s.hasListenerOfClass(ArmourHit.class))s.addListener(new ArmourHit(s));}}
 static void resistance(MutableShipStatsAPI s,String id,float mult){s.getHullDamageTakenMult().modifyMult(id,mult);s.getArmorDamageTakenMult().modifyMult(id,mult);s.getShieldDamageTakenMult().modifyMult(id,mult);}
 static void clear(MutableShipStatsAPI s,String id){s.getHullDamageTakenMult().unmodify(id);s.getArmorDamageTakenMult().unmodify(id);s.getShieldDamageTakenMult().unmodify(id);}
 static WeaponAPI weapon(Object p){return p instanceof DamagingProjectileAPI?((DamagingProjectileAPI)p).getWeapon():p instanceof BeamAPI?((BeamAPI)p).getWeapon():null;}
 public static class Survival implements AdvanceableListener {private final ShipAPI s;private float left;private boolean used;public Survival(ShipAPI ship){s=ship;}public void advance(float a){
 try{if(!used&&s.getHullLevel()<0.3f){used=true;left=12;}if(left>0){resistance(s.getMutableStats(),"lh_never_again",0.75f);left=Math.max(0,left-a);}else clear(s.getMutableStats(),"lh_never_again");
 }catch(Throwable lhFail){Safe.fail("SixCaptainSkills.advance:15",lhFail);}
}}
 public static class PhaseTiming implements AdvanceableListener,DamageDealtModifier {
  private final ShipAPI ship;private boolean was,ready;private float cooldown,left;
  public PhaseTiming(ShipAPI s){ship=s;was=s.isPhased();}
  public void advance(float a){
 try{cooldown=Math.max(0,cooldown-a);boolean phase=ship.isPhased();if(was&&!phase){left=3;if(cooldown<=0)ready=true;}was=phase;if(left>0&&!phase){resistance(ship.getMutableStats(),"lh_clean_escape",0.8f);left=Math.max(0,left-a);}else{clear(ship.getMutableStats(),"lh_clean_escape");if(phase)ready=false;}
 }catch(Throwable lhFail){Safe.fail("SixCaptainSkills.advance:19",lhFail);}
}
  public String modifyDamageDealt(Object p,CombatEntityAPI t,DamageAPI d,Vector2f point,boolean shield){String id="lh_perfect_timing";d.getModifier().unmodify(id);WeaponAPI w=weapon(p);if(!ready||ship.isPhased()||w==null||w.getShip()!=ship||!(t instanceof ShipAPI)||((ShipAPI)t).getOwner()==ship.getOwner())return null;ready=false;cooldown=10;d.getModifier().modifyPercent(id,15);return id;}
 }
 public static class Disrupt implements DamageDealtModifier {private final ShipAPI ship;public Disrupt(ShipAPI s){ship=s;}public String modifyDamageDealt(Object p,CombatEntityAPI t,DamageAPI d,Vector2f point,boolean shield){WeaponAPI w=weapon(p);if(w==null||w.getShip()!=ship||w.getType()!=WeaponAPI.WeaponType.ENERGY||!(t instanceof ShipAPI))return null;ShipAPI enemy=(ShipAPI)t;if(enemy.getOwner()==ship.getOwner()||!enemy.getFluxTracker().isOverloaded())return null;if(!enemy.hasListenerOfClass(Disruption.class))enemy.addListener(new Disruption(enemy));for(Disruption l:enemy.getListeners(Disruption.class))l.left=3;return null;}}
 public static class Disruption implements AdvanceableListener {private final ShipAPI ship;float left=3;public Disruption(ShipAPI s){ship=s;}public void advance(float a){
 try{String id="lh_system_disruption";if(left>0&&ship.getFluxTracker().isOverloaded()){ship.getMutableStats().getWeaponMalfunctionChance().modifyFlat(id,0.02f);ship.getMutableStats().getEngineMalfunctionChance().modifyFlat(id,0.02f);}else{ship.getMutableStats().getWeaponMalfunctionChance().unmodify(id);ship.getMutableStats().getEngineMalfunctionChance().unmodify(id);}left=Math.max(0,left-a);
 }catch(Throwable lhFail){Safe.fail("SixCaptainSkills.advance:23",lhFail);}
}}
 public static class ArmourHit implements DamageDealtModifier {private final ShipAPI ship;public ArmourHit(ShipAPI s){ship=s;}public String modifyDamageDealt(Object p,CombatEntityAPI t,DamageAPI d,Vector2f point,boolean shield){String id="lh_weak_point";d.getModifier().unmodify(id);WeaponAPI w=weapon(p);if(shield||w==null||w.getShip()!=ship||!(t instanceof ShipAPI))return null;ShipAPI s=(ShipAPI)t;if(s.getOwner()==ship.getOwner()||s.getArmorGrid()==null)return null;int[] cell=s.getArmorGrid().getCellAtLocation(point);float[][] grid=s.getArmorGrid().getGrid();if(cell==null||grid==null||cell[0]<0||cell[0]>=grid.length||cell[1]<0||cell[1]>=grid[cell[0]].length||grid[cell[0]][cell[1]]<=0)return null;d.getModifier().modifyPercent(id,10);return id;}}

 public static void emp(ShipAPI s){if(!s.hasListenerOfClass(Emp.class))s.addListener(new Emp(s));}
 public static class Emp implements DamageDealtModifier {
  private final ShipAPI ship;public Emp(ShipAPI s){ship=s;}
  public String modifyDamageDealt(Object p,CombatEntityAPI target,DamageAPI d,Vector2f point,boolean shield){WeaponAPI w=weapon(p);if(w==null||w.getShip()!=ship||target==null||point==null||com.fs.starfarer.api.Global.getCombatEngine()==null)return null;float extra=d.getFluxComponent()*(ship.getMutableStats().getDynamic().getMod("lh_emp_dealt").computeEffective(1f)-1f);if(d.isDps())extra*=d.getDpsDuration();if(extra>0)com.fs.starfarer.api.Global.getCombatEngine().applyDamage("lh_six_emp",target,point,0,d.getType(),extra,!shield,false,ship,false);return null;}
 }
}
