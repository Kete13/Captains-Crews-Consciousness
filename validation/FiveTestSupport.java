package legendaryhulls;
import java.lang.reflect.*;
import java.util.*;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.fleet.*;
import org.lwjgl.util.vector.Vector2f;
import org.json.JSONObject;

/** Exercises the compiled production classes with API proxies; does not emulate the combat engine. */
public class FiveTestSupport {
 static int checks=0;
 interface Call { Object run(Object[] args); }
 static class Mock implements InvocationHandler {
  Map<String,Object> values=new HashMap<String,Object>();
  Object proxy;
  Mock(Class<?> type) { proxy=Proxy.newProxyInstance(type.getClassLoader(),new Class[]{type},this); }
  Mock put(String method,Object value){values.put(method,value);return this;}
  public Object invoke(Object p,Method m,Object[] args) {
   if(m.getName().equals("equals"))return p==args[0];
   if(m.getName().equals("hashCode"))return System.identityHashCode(p);
   if(m.getName().equals("toString"))return "Mock";
   Object value=values.get(m.getName());
   if(value instanceof Call)return ((Call)value).run(args);
   if(value!=null)return value;
   Class<?> type=m.getReturnType();
   if(type==boolean.class)return false;
   if(type==float.class)return 0f;
   if(type==int.class)return 0;
   if(type==long.class)return 0L;
   if(type==double.class)return 0d;
   return null;
  }
 }
 static class Stats extends Mock {
  Map<String,MutableStat> stats=new HashMap<String,MutableStat>();
  Map<String,StatBonus> bonuses=new HashMap<String,StatBonus>();
  Stats(){super(MutableShipStatsAPI.class);}
  public Object invoke(Object p,Method m,Object[] args) {
   if(m.getReturnType()==MutableStat.class) {
    if(!stats.containsKey(m.getName()))stats.put(m.getName(),new MutableStat(100f));
    return stats.get(m.getName());
   }
   if(m.getReturnType()==StatBonus.class) {
    if(!bonuses.containsKey(m.getName()))bonuses.put(m.getName(),new StatBonus());
    return bonuses.get(m.getName());
   }
   return super.invoke(p,m,args);
  }
  MutableShipStatsAPI api(){return (MutableShipStatsAPI)proxy;}
  float get(String name){return stats.get(name).getModifiedValue();}
 }
 static class Ship extends Mock {
  Stats s=new Stats();
  Map<String,Object> data=new HashMap<String,Object>();
  List<Object> listeners=new ArrayList<Object>();
  Mock spec=new Mock(ShipHullSpecAPI.class);
  Ship(String id,int owner){
   super(ShipAPI.class);spec.put("getHullId",id);
   put("getHullSpec",spec.proxy);put("getMutableStats",s.proxy);put("getCustomData",data);
   put("getLocation",new Vector2f());put("getOwner",owner);put("isAlive",true);put("getHullLevel",1f);
   put("getAllWeapons",new ArrayList<WeaponAPI>());
   put("setCustomData",new Call(){public Object run(Object[] a){data.put((String)a[0],a[1]);return null;}});
   put("addListener",new Call(){public Object run(Object[] a){listeners.add(a[0]);return null;}});
   put("hasListenerOfClass",new Call(){public Object run(Object[] a){for(Object l:listeners)if(((Class<?>)a[0]).isInstance(l))return true;return false;}});
  }
  ShipAPI api(){return (ShipAPI)proxy;}
 }
 static void eq(float actual,float expected,String message){checks++;if(Math.abs(actual-expected)>0.001f)throw new AssertionError(message+": "+actual+" expected "+expected);}
 static void yes(boolean b,String msg){checks++;if(!b)throw new AssertionError(msg);}

}
