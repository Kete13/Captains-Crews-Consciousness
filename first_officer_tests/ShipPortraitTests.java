package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.combat.*;
import java.util.*;
public class ShipPortraitTests extends BridgeCrewTests {
 static class Draw extends Portraits {int draws;protected void draw(String path,float x,float y,float size,float alpha){draws++;}}
 static void scene(){reset();
  CombatEngineAPI engine=proxy(CombatEngineAPI.class,(n,t,a)->{throw new AssertionError("Rendering touched combat UI: "+n);});
  Draw renderer=new Draw();renderer.init(engine);renderer.renderInUICoords(null);
  ok(renderer.draws==0,"command crew render no portraits or statuses in combat");
  Global.setCombatEngine(null);renderer.renderInUICoords(null);
  ok(renderer.draws==0,"render callback is safe without an active engine");

 }
 public static void main(String[] args){init();scene();System.out.println("PASS: "+checks+" disabled combat portrait checks");}
}
