package legendaryhulls;
import kete.fo.Safe;
import java.awt.Color;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.listeners.AdvanceableListener;
import com.fs.starfarer.api.impl.combat.BaseShipSystemScript;
import org.lwjgl.util.vector.Vector2f;
public class SixSystems {
 static ShipAPI ship(MutableShipStatsAPI s){return s.getEntity() instanceof ShipAPI?(ShipAPI)s.getEntity():null;}
 public static class Absolution extends BaseShipSystemScript {
  public void apply(MutableShipStatsAPI s,String id,State state,float level){ShipAPI ship=ship(s);if(ship==null)return;s.getMaxSpeed().modifyFlat(id,200*level);s.getAcceleration().modifyPercent(id,200*level);SixCaptainSkills.resistance(s,id,1f-0.3f*level);ship.giveCommand(ShipCommand.ACCELERATE,null,0);if(!ship.hasListenerOfClass(AfterBurn.class))ship.addListener(new AfterBurn(ship));ship.setCustomData("lh_absolution_burning",true);}
  public void unapply(MutableShipStatsAPI s,String id){s.getMaxSpeed().unmodify(id);s.getAcceleration().unmodify(id);SixCaptainSkills.clear(s,id);ShipAPI ship=ship(s);if(ship!=null&&Boolean.TRUE.equals(ship.getCustomData().get("lh_absolution_burning"))){ship.setCustomData("lh_absolution_burning",false);for(AfterBurn l:ship.getListeners(AfterBurn.class))l.left=8;}}
 }
 public static class AfterBurn implements AdvanceableListener {private final ShipAPI ship;float left;public AfterBurn(ShipAPI s){ship=s;}public void advance(float a){
 try{if(left>0){ship.getMutableStats().getBallisticRoFMult().modifyPercent("lh_after_absolution",20);left=Math.max(0,left-a);}else ship.getMutableStats().getBallisticRoFMult().unmodify("lh_after_absolution");
 }catch(Throwable lhFail){Safe.fail("SixSystems.advance:15",lhFail);}
}}
 public static class Sovereign extends BaseShipSystemScript {
  public void apply(MutableShipStatsAPI s,String id,State state,float level){ShipAPI ship=ship(s);if(ship!=null){ship.setCustomData("lh_sovereign_power",level);SixAuras.install(ship);}}
  public void unapply(MutableShipStatsAPI s,String id){ShipAPI ship=ship(s);if(ship!=null)ship.setCustomData("lh_sovereign_power",0f);}
 }
 public static class Fabrication extends BaseShipSystemScript {
  public void apply(MutableShipStatsAPI s,String id,State state,float level){ShipAPI ship=ship(s);if(ship==null)return;s.getFighterRefitTimeMult().modifyMult(id,1f/(1f+0.5f*level));if(!Boolean.TRUE.equals(ship.getCustomData().get(id+"_started"))){ship.setCustomData(id+"_started",true);for(FighterLaunchBayAPI bay:ship.getLaunchBaysCopy())bay.setCurrRate(Math.min(1f,bay.getCurrRate()+0.25f));}}
  public void unapply(MutableShipStatsAPI s,String id){s.getFighterRefitTimeMult().unmodify(id);ShipAPI ship=ship(s);if(ship!=null)ship.setCustomData(id+"_started",false);}
 }
 public static class Killing extends BaseShipSystemScript {
  public void apply(MutableShipStatsAPI s,String id,State state,float level){ShipAPI ship=ship(s);if(ship==null||Boolean.TRUE.equals(ship.getCustomData().get(id+"_started")))return;ship.setCustomData(id+"_started",true);ShipAPI target=ship.getShipTarget();if(target==null||target.getOwner()==ship.getOwner()||!target.isAlive())return;if(!target.hasListenerOfClass(Window.class))target.addListener(new Window(target));for(Window w:target.getListeners(Window.class))w.sources.put(ship,5f);}
  public void unapply(MutableShipStatsAPI s,String id){ShipAPI ship=ship(s);if(ship!=null)ship.setCustomData(id+"_started",false);}
  public boolean isUsable(ShipSystemAPI sys,ShipAPI ship){return ship!=null&&ship.getShipTarget()!=null&&ship.getShipTarget().isAlive()&&ship.getShipTarget().getOwner()!=ship.getOwner()&&SixAuras.near(ship,ship.getShipTarget(),1200);}
  public String getInfoText(ShipSystemAPI sys,ShipAPI ship){return isUsable(sys,ship)?"KILLING WINDOW":"SELECT ENEMY WITHIN 1200";}
 }
 public static class Window implements AdvanceableListener {
  private final ShipAPI target;final Map<ShipAPI,Float> sources=new HashMap<ShipAPI,Float>();public Window(ShipAPI s){target=s;}
  public void advance(float a){
 try{boolean active=false;for(Iterator<Map.Entry<ShipAPI,Float>>it=sources.entrySet().iterator();it.hasNext();){Map.Entry<ShipAPI,Float> e=it.next();float left=e.getValue()-a;if(left<=0||!e.getKey().isAlive()||e.getKey().isHulk()||e.getKey().getOwner()==target.getOwner()){it.remove();continue;}e.setValue(left);active=true;}String id="lh_killing_window";if(active)SixCaptainSkills.resistance(target.getMutableStats(),id,1.2f);else SixCaptainSkills.clear(target.getMutableStats(),id);
 }catch(Throwable lhFail){Safe.fail("SixSystems.advance:32",lhFail);}
}
 }
 public static class Cascade extends BaseShipSystemScript {
  public void apply(MutableShipStatsAPI s,String id,State state,float level){ShipAPI ship=ship(s);if(ship==null||Global.getCombatEngine()==null||Boolean.TRUE.equals(ship.getCustomData().get(id+"_started")))return;ship.setCustomData(id+"_started",true);Set<ShipAPI> struck=new HashSet<ShipAPI>();CombatEntityAPI from=ship;Vector2f point=ship.getLocation();float range=700;for(int i=0;i<3;i++){ShipAPI best=null;float dist=Float.MAX_VALUE;for(ShipAPI enemy:Global.getCombatEngine().getShips()){if(!enemy.isAlive()||enemy.isHulk()||enemy.isPhased()||enemy.getOwner()==ship.getOwner()||enemy.getOwner()>1||struck.contains(enemy))continue;float d=Vector2f.sub(enemy.getLocation(),point,null).length();if(d<=range&&d<dist){dist=d;best=enemy;}}if(best==null)break;Global.getCombatEngine().spawnEmpArc(ship,point,from,best,DamageType.ENERGY,0f,600f*s.getDynamic().getMod("lh_emp_dealt").computeEffective(1f),10000f,"tachyon_lance_emp_impact",12,new Color(100,180,255),Color.WHITE);struck.add(best);from=best;point=best.getLocation();range=400;}}
  public void unapply(MutableShipStatsAPI s,String id){ShipAPI ship=ship(s);if(ship!=null)ship.setCustomData(id+"_started",false);}
 }
 public static class Barrage extends BaseShipSystemScript {
  public void apply(MutableShipStatsAPI s,String id,State state,float level){s.getMaxSpeed().modifyMult(id,1f-0.5f*level);s.getBallisticRoFMult().modifyPercent(id,25*level);s.getMaxRecoilMult().modifyMult(id,1f-0.3f*level);s.getRecoilPerShotMult().modifyMult(id,1f-0.3f*level);}
  public void unapply(MutableShipStatsAPI s,String id){s.getMaxSpeed().unmodify(id);s.getBallisticRoFMult().unmodify(id);s.getMaxRecoilMult().unmodify(id);s.getRecoilPerShotMult().unmodify(id);}
 }
}
