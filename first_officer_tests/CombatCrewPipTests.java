package kete.fo;
import java.util.*;
import java.awt.Color;
import org.lwjgl.util.vector.Vector2f;
import com.fs.starfarer.api.combat.*;

/** Check what is drawn without creating an OpenGL context. */
public class CombatCrewPipTests extends BridgeCrewTests {
 public static void main(String[] args){init();
  Color own=CombatCrewPips.sideColor(0,false),ally=CombatCrewPips.sideColor(0,true),enemy=CombatCrewPips.sideColor(1,false);
  ok(own.getGreen()>own.getRed(),"player pips green");ok(ally.getRed()>ally.getBlue()&&ally.getGreen()>ally.getBlue(),"allied pips yellow");ok(enemy.getRed()>enemy.getGreen(),"enemy pips red");
  List<Plugin.Officer> crew=Arrays.asList(officer(Role.GUNNERY),officer(Role.HELM),officer(Role.REPAIRS),officer(Role.GUNNERY));
  List<Department> departments=CombatCrewPips.departments(crew);
  ok(departments.equals(Arrays.asList(Department.COMMAND,Department.ENGINEERING,Department.NAVIGATION)),"one pip per category in stable order");
  Set<String> shapes=new HashSet<String>();for(Department d:Department.values()){
   float[] shape=CombatCrewPips.shape(d);ok(shape.length>=6&&shape.length%2==0,"closed polygon has coordinate pairs");
   for(float v:shape)ok(Math.abs(v)<=1,"geometry stays in pip bounds");ok(shapes.add(Arrays.toString(shape)),"each category has a unique shape");
  }
  final Map<String,Boolean> flags=new HashMap<String,Boolean>();flags.put("alive",true);flags.put("visible",true);flags.put("hud",true);flags.put("inPlay",true);flags.put("near",true);
  Ship member=new Ship("pips",ShipAPI.HullSize.CRUISER);
  ShipAPI ship=proxy(ShipAPI.class,(n,t,a)->n.equals("getFleetMember")?member.api:n.equals("getLocation")?new Vector2f():n.equals("getOwner")?1:n.equals("isAlive")?flags.get("alive"):n.equals("isHulk")?flags.getOrDefault("hulk",false):n.equals("isFighter")?flags.getOrDefault("fighter",false):n.equals("isStationModule")?flags.getOrDefault("module",false):null);
  FogOfWarAPI fog=proxy(FogOfWarAPI.class,(n,t,a)->n.equals("isVisible")?flags.get("visible"):null);
  CombatEngineAPI engine=proxy(CombatEngineAPI.class,(n,t,a)->n.equals("getFogOfWar")?fog:n.equals("isUIShowingHUD")?flags.get("hud"):n.equals("isUIShowingDialog")?flags.getOrDefault("dialog",false):n.equals("isEntityInPlay")?flags.get("inPlay"):null);
  ViewportAPI viewport=proxy(ViewportAPI.class,(n,t,a)->n.equals("isNearViewport")?flags.get("near"):null);
  ok(CombatCrewPips.visible(engine,ship,viewport),"visible living ship eligible");
  for(String flag:new String[]{"alive","visible","hud","inPlay","near"}){flags.put(flag,false);ok(!CombatCrewPips.visible(engine,ship,viewport),"hide when "+flag+" is false");flags.put(flag,true);}
  for(String flag:new String[]{"hulk","fighter","module","dialog"}){flags.put(flag,true);ok(!CombatCrewPips.visible(engine,ship,viewport),"hide "+flag);flags.put(flag,false);}
  ok(!CombatCrewPips.visible(null,ship,viewport),"no engine safe");ok(!CombatCrewPips.visible(engine,null,viewport),"no ship safe");
  System.out.println("PASS: "+checks+" pip shape, allegiance and visibility checks");
 }
}
