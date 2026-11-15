package legendaryhulls;
import com.fs.starfarer.api.combat.*;
import org.lwjgl.util.vector.Vector2f;
public class FinalSystemAI implements ShipSystemAIScript {
 private ShipAPI ship;private ShipSystemAPI system;private CombatEngineAPI engine;private float clock;
 public void init(ShipAPI s,ShipSystemAPI sys,ShipwideAIFlags flags,CombatEngineAPI e){ship=s;system=sys;engine=e;}
 public void advance(float a,Vector2f missile,Vector2f collision,ShipAPI target){if(engine==null||engine.isPaused())return;clock+=a;if(clock<0.25f)return;clock=0;if(system.isActive()||system.isChargeup()||system.isChargedown()||system.isCoolingDown()||system.isOutOfAmmo()||ship.getFluxTracker().isOverloadedOrVenting())return;for(ShipAPI e:engine.getShips())if(e.isAlive()&&!e.isHulk()&&e.getOwner()!=ship.getOwner()&&e.getOwner()<=1&&SixAuras.near(ship,e,1000)){ship.useSystem();return;}}
}
