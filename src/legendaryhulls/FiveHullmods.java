package legendaryhulls;
import kete.fo.Safe;
import java.util.*;
import org.lwjgl.util.vector.Vector2f;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.combat.listeners.*;
/** Per-ship combat state, bounded repair budget, and non-stacking target effects. */
public class FiveHullmods extends BaseHullMod {
 public boolean isApplicableToShip(ShipAPI s){return false;}
 public String getUnapplicableReason(ShipAPI s){return "Unique to its named notable hull.";}
 public void applyEffectsBeforeShipCreation(HullSize size,MutableShipStatsAPI s,String id){
 try{
  if(id.equals("lh_carrion_harvest")){s.getBallisticAmmoRegenMult().modifyMult(id,1.15f);s.getEnergyAmmoRegenMult().modifyMult(id,1.15f);}
  if(id.equals("lh_ghost_signal")){s.getSensorProfile().modifyMult(id,0.8f);}
 
 }catch(Throwable lhFail){Safe.fail("FiveHullmods.applyEffectsBeforeShipCreation:12",lhFail);}
}
 public void applyEffectsAfterShipCreation(ShipAPI s,String id){
 try{
  if(id.equals("lh_echo_protocol")&&!s.hasListenerOfClass(Echo.class))s.addListener(new Echo(s));
  if(id.equals("lh_executioners_verdict")&&!s.hasListenerOfClass(Verdict.class))s.addListener(new Verdict(s));
  if(id.equals("lh_carrion_harvest")&&!s.hasListenerOfClass(Harvest.class))s.addListener(new Harvest(s));
  if(id.equals("lh_ghost_signal")&&!s.hasListenerOfClass(Ghost.class))s.addListener(new Ghost(s));
  if(id.equals("lh_purifying_flame")&&!s.hasListenerOfClass(Flame.class))s.addListener(new Flame(s));
 
 }catch(Throwable lhFail){Safe.fail("FiveHullmods.applyEffectsAfterShipCreation:16",lhFail);}
}
 static boolean running(ShipAPI s){return Global.getCombatEngine()!=null&&!Global.getCombatEngine().isPaused()&&s.isAlive()&&!s.isHulk();}
 static boolean enemy(ShipAPI s,ShipAPI t){return t!=null&&t!=s&&t.isAlive()&&!t.isHulk()&&!t.isFighter()&&!t.isShuttlePod()&&t.getOwner()>=0&&t.getOwner()!=s.getOwner();}
 static boolean near(ShipAPI a,ShipAPI b,float r){float x=a.getLocation().x-b.getLocation().x,y=a.getLocation().y-b.getLocation().y;return x*x+y*y<=r*r;}
 static WeaponAPI weapon(Object p,ShipAPI source){WeaponAPI w=p instanceof DamagingProjectileAPI?((DamagingProjectileAPI)p).getWeapon():p instanceof BeamAPI?((BeamAPI)p).getWeapon():null;return w!=null&&w.getShip()==source?w:null;}
 public static class Echo implements AdvanceableListener {
  final ShipAPI ship;final Set<ShipAPI> live=new HashSet<ShipAPI>();final Set<ShipAPI> counted=new HashSet<ShipAPI>();float left;
  public Echo(ShipAPI s){ship=s;}
  public void advance(float a){
 try{if(!running(ship))return;left=Math.max(0,left-a);
   for(ShipAPI t:Global.getCombatEngine().getShips())if(!t.isFighter()&&!t.isShuttlePod()&&t.getOwner()!=ship.getOwner()&&t.getOwner()>=0){if(t.isAlive()&&!t.isHulk())live.add(t);else if(live.contains(t)&&counted.add(t)&&near(ship,t,1200))left=8;}
   if(left>0)ship.getMutableStats().getFluxDissipation().modifyPercent("lh_echo_protocol",15);else ship.getMutableStats().getFluxDissipation().unmodify("lh_echo_protocol");
  
 }catch(Throwable lhFail){Safe.fail("FiveHullmods.advance:30",lhFail);}
}
 }
 public static class Verdict implements AdvanceableListener,DamageDealtModifier {
  final ShipAPI ship;ShipAPI selected;float held;
  public Verdict(ShipAPI s){ship=s;}
  public void advance(float a){
 try{if(!running(ship))return;ShipAPI t=ship.getShipTarget();if(!enemy(ship,t)||!near(ship,t,1200)||ship.isPhased()){selected=null;held=0;}else{if(selected!=t)held=0;selected=t;held=Math.min(4,held+a);}if(selected!=null){ship.getMutableStats().getMaxRecoilMult().modifyMult("lh_executioners_verdict",1.15f);ship.getMutableStats().getRecoilPerShotMult().modifyMult("lh_executioners_verdict",1.15f);}else{ship.getMutableStats().getMaxRecoilMult().unmodify("lh_executioners_verdict");ship.getMutableStats().getRecoilPerShotMult().unmodify("lh_executioners_verdict");}
 }catch(Throwable lhFail){Safe.fail("FiveHullmods.advance:38",lhFail);}
}
  public String modifyDamageDealt(Object p,CombatEntityAPI t,DamageAPI d,Vector2f point,boolean shield){String id="lh_executioners_verdict";d.getModifier().unmodify(id);WeaponAPI w=weapon(p,ship);if(w==null||w.getType()!=WeaponAPI.WeaponType.BALLISTIC||t!=selected||!enemy(ship,selected)||!near(ship,selected,1200)||selected!=ship.getShipTarget()||held<=0)return null;d.getModifier().modifyPercent(id,15*held/4);return id;}
 }
 public static class Harvest implements AdvanceableListener,DamageTakenModifier {
  final ShipAPI ship;float quiet=5,repaired;
  public Harvest(ShipAPI s){ship=s;}
  public String modifyDamageTaken(Object p,CombatEntityAPI src,DamageAPI d,Vector2f point,boolean shield){if(d.getDamage()>0)quiet=5;return null;}
  public void advance(float a){
 try{if(!running(ship))return;quiet=Math.max(0,quiet-a);if(quiet>0||ship.isPhased()||repaired>=ship.getMaxHitpoints()*0.1f)return;boolean wreck=false;for(ShipAPI t:Global.getCombatEngine().getShips())if(t!=ship&&t.isHulk()&&!t.isFighter()&&!t.isShuttlePod()&&near(ship,t,900)){wreck=true;break;}if(!wreck)return;float amount=Math.min(ship.getMaxHitpoints()*0.002f*a,Math.min(ship.getMaxHitpoints()*0.1f-repaired,ship.getMaxHitpoints()-ship.getHitpoints()));if(amount>0){ship.setHitpoints(ship.getHitpoints()+amount);repaired+=amount;}
 }catch(Throwable lhFail){Safe.fail("FiveHullmods.advance:45",lhFail);}
}
 }
 public static class Ghost implements AdvanceableListener,DamageDealtModifier {
  final ShipAPI ship;public Ghost(ShipAPI s){ship=s;}
  public void advance(float a){
 try{if(!running(ship))return;ShipAPI t=ship.getShipTarget();if(!enemy(ship,t)||!near(ship,t,800)||ship.isPhased()||ship.getFluxTracker().isOverloaded())return;if(!t.hasListenerOfClass(Interference.class))t.addListener(new Interference(t));for(Interference effect:t.getListeners(Interference.class))effect.sources.add(ship);
 }catch(Throwable lhFail){Safe.fail("FiveHullmods.advance:49",lhFail);}
}
  public String modifyDamageDealt(Object p,CombatEntityAPI t,DamageAPI d,Vector2f point,boolean shield){WeaponAPI w=weapon(p,ship);if(w==null||w.getType()!=WeaponAPI.WeaponType.ENERGY||t==null||point==null)return null;float extra=d.getFluxComponent()*0.2f;if(d.isDps())extra*=d.getDpsDuration();if(extra>0)Global.getCombatEngine().applyDamage("lh_ghost_emp",t,point,0,d.getType(),extra,!shield,false,ship,false);return null;}
 }
 public static class Interference implements AdvanceableListener {
  final ShipAPI target;final Set<ShipAPI> sources=new HashSet<ShipAPI>();public Interference(ShipAPI s){target=s;}
  public void advance(float a){
 try{if(Global.getCombatEngine()==null||Global.getCombatEngine().isPaused())return;boolean active=false;for(Iterator<ShipAPI> it=sources.iterator();it.hasNext();){ShipAPI s=it.next();if(!s.isAlive()||s.isHulk()){it.remove();continue;}if(target.isAlive()&&enemy(s,target)&&s.getShipTarget()==target&&near(s,target,800)&&!s.isPhased()&&!s.getFluxTracker().isOverloaded())active=true;}if(active)target.getMutableStats().getFluxDissipation().modifyMult("lh_ghost_signal",0.9f);else target.getMutableStats().getFluxDissipation().unmodify("lh_ghost_signal");
 }catch(Throwable lhFail){Safe.fail("FiveHullmods.advance:54",lhFail);}
}
 }
 public static class Flame implements AdvanceableListener,DamageDealtModifier {
  final ShipAPI ship;public Flame(ShipAPI s){ship=s;}
  public void advance(float a){
 try{if(!running(ship))return;if(ship.getHullLevel()<0.35f){ship.getMutableStats().getArmorDamageTakenMult().modifyMult("lh_martyrs_resolve",0.85f);ship.getMutableStats().getHullDamageTakenMult().modifyMult("lh_martyrs_resolve",0.85f);}else{ship.getMutableStats().getArmorDamageTakenMult().unmodify("lh_martyrs_resolve");ship.getMutableStats().getHullDamageTakenMult().unmodify("lh_martyrs_resolve");}
 }catch(Throwable lhFail){Safe.fail("FiveHullmods.advance:58",lhFail);}
}
  public String modifyDamageDealt(Object p,CombatEntityAPI target,DamageAPI d,Vector2f point,boolean shield){if(shield||weapon(p,ship)==null||!(target instanceof ShipAPI)||!enemy(ship,(ShipAPI)target))return null;ShipAPI t=(ShipAPI)target;if(!t.hasListenerOfClass(Burn.class))t.addListener(new Burn(t));for(Burn burn:t.getListeners(Burn.class)){burn.left=3;burn.source=ship;burn.offset=new Vector2f(point.x-t.getLocation().x,point.y-t.getLocation().y);}return null;}
 }
 public static class Burn implements AdvanceableListener {
  final ShipAPI target;ShipAPI source;Vector2f offset;float left,tick;
  public Burn(ShipAPI s){target=s;}
  public void advance(float a){
 try{if(!running(target)||left<=0||source==null||offset==null)return;float dt=Math.min(a,left);left=Math.max(0,left-a);if(target.isPhased()){tick=0;return;}tick+=dt;if(tick>=0.2f||left<=0){Vector2f p=new Vector2f(target.getLocation().x+offset.x,target.getLocation().y+offset.y);float damage=15*tick;tick=0;Global.getCombatEngine().applyDamage(target,p,damage,DamageType.HIGH_EXPLOSIVE,0,false,false,source);}
 }catch(Throwable lhFail){Safe.fail("FiveHullmods.advance:64",lhFail);}
}
 }
}
