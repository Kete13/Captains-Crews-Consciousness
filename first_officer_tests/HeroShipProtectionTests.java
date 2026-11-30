package kete.fo;

import com.fs.starfarer.api.combat.ShipHullSpecAPI;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import java.lang.reflect.Proxy;
import java.util.*;

/** A lost hero ship must be recognised however the game reports its hull: Fleet Command gives only such ships a wreck. */
public class HeroShipProtectionTests {
 static int checks;
 static void ok(boolean v,String why){checks++;if(!v)throw new AssertionError(why);}
 @SuppressWarnings("unchecked")
 static <T> T proxy(Class<T> c,java.util.function.BiFunction<String,Object[],Object> h){return (T)Proxy.newProxyInstance(c.getClassLoader(),new Class<?>[]{c},(p,m,a)->{Object r=h.apply(m.getName(),a);if(r==null&&m.getReturnType()==boolean.class)return false;return r;});}
 static ShipHullSpecAPI spec(String hull,String base){return proxy(ShipHullSpecAPI.class,(m,a)->m.equals("getHullId")?hull:m.equals("getBaseHullId")?base:null);}
 static FleetMemberAPI member(ShipHullSpecAPI memberSpec,ShipHullSpecAPI variantSpec,String variantId,boolean mod){
  ShipVariantAPI v=proxy(ShipVariantAPI.class,(m,a)->m.equals("getHullSpec")?variantSpec:m.equals("getHullVariantId")?variantId:m.equals("hasHullMod")?(Object)(mod&&"lh_ship_of_legend".equals(a[0])):null);
  return proxy(FleetMemberAPI.class,(m,a)->m.equals("getHullSpec")?memberSpec:m.equals("getVariant")?v:null);
 }
 public static void main(String[] x){
  ok("lh_undertow_ii".equals(FleetCommandWorld.heroHull(member(spec("lh_undertow_ii","ccc_undertow_ii_frame"),spec("lh_undertow_ii","ccc_undertow_ii_frame"),"lh_undertow_ii_Hull",false))),"the upgraded Undertow II is a hero hull by its hull id");
  ok(FleetCommandWorld.heroHull(member(spec("ccc_undertow_ii_frame",null),spec("ccc_undertow_ii_frame",null),"lh_undertow_ii_Hull",false))!=null,"still recognised by its variant id when both hull ids are the frame");
  ok(FleetCommandWorld.heroHull(member(spec("odd_skin","lh_undertow_ii"),spec("odd_skin","lh_undertow_ii"),"custom_variant",false))!=null,"recognised by its base hull");
  ok(FleetCommandWorld.heroHull(member(spec("odd","odd"),spec("odd","odd"),"odd_variant",true))!=null,"recognised by the built-in Recoverable Frame");
  ok(FleetCommandWorld.heroHull(member(spec("dominator","dominator"),spec("dominator","dominator"),"dominator_Assault",false))==null,"an ordinary Dominator is not a hero hull");
  ok(FleetCommandWorld.heroHull(member(spec("lh_undertow_ii_default_D","lh_undertow_ii"),spec("lh_undertow_ii","lh_undertow_ii"),"lh_undertow_ii_Hull",false))!=null,"a D-mod hull of a hero ship is recognised");
  ok(FleetCommandWorld.heroHull(member(null,null,null,false))==null,"missing data is not a hero hull and does not throw");
  System.out.println("PASS: "+checks+" hero ship protection checks");
 }
}
