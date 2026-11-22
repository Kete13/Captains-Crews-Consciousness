package legendaryhulls;
import com.fs.starfarer.api.combat.*;
import org.lwjgl.util.vector.Vector2f;
/** Explicit activation conditions avoid relying on unrelated native system AI assumptions. */
public class SixSystemAI implements ShipSystemAIScript {
 private ShipAPI ship;private ShipSystemAPI system;private CombatEngineAPI engine;private float clock;
 public void init(ShipAPI s,ShipSystemAPI sys,ShipwideAIFlags flags,CombatEngineAPI e){ship=s;system=sys;engine=e;}
 public void advance(float amount,Vector2f missile,Vector2f collision,ShipAPI target){
  if(engine==null||engine.isPaused()||ship==null||!ship.isAlive())return;clock+=amount;if(clock<0.25f)return;clock=0;
  if(system.isActive()||system.isChargeup()||system.isChargedown()||system.isCoolingDown()||system.isOutOfAmmo()||ship.getFluxTracker().isOverloadedOrVenting()||ship.getFluxLevel()>0.8f)return;
  String hull=ship.getHullSpec().getHullId();boolean enemyNear=false,close=false;ShipAPI nearest=null;float best=Float.MAX_VALUE;
  for(ShipAPI e:engine.getShips())if(e.isAlive()&&!e.isHulk()&&!e.isPhased()&&e.getOwner()!=ship.getOwner()&&e.getOwner()<=1){float d=Vector2f.sub(e.getLocation(),ship.getLocation(),null).length();if(d<best){best=d;nearest=e;}if(d<=1600)enemyNear=true;if(d<=700)close=true;}
  if(hull.equals("lh_saint_elmo")&&close){ship.useSystem();return;}
  if(hull.equals("lh_carrion_saint")){if(enemyNear)for(FighterLaunchBayAPI bay:ship.getLaunchBaysCopy())if(bay.getCurrRate()<0.75f){ship.useSystem();return;}return;}
  if(hull.equals("lh_hollow_crown")){if(enemyNear)ship.useSystem();return;}
  if(hull.equals("lh_iron_testament")){if(enemyNear)ship.useSystem();return;}
  if(nearest==null)return;
  if(hull.equals("lh_last_laugh")){ShipAPI chosen=ship.getShipTarget();if(chosen!=null&&chosen.isAlive()&&chosen.getOwner()!=ship.getOwner()&&SixAuras.near(ship,chosen,1200))ship.useSystem();return;}
  if(hull.equals("lh_undertow")&&best<1400){ship.useSystem();return;}
  if(hull.equals("lh_penitent")&&best>400&&best<1800&&ship.getFluxLevel()<0.65f){float facing=(float)Math.toDegrees(Math.atan2(nearest.getLocation().y-ship.getLocation().y,nearest.getLocation().x-ship.getLocation().x));float delta=Math.abs(((facing-ship.getFacing()+540)%360)-180);if(delta<25)ship.useSystem();}
 }
}
