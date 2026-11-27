package kete.fo;

import java.lang.reflect.*;
import java.util.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.listeners.FleetEventListener;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;

/** Exercise live-list dispatch: removing a listener inside the callback invalidates the iterator. */
public class BountyListenerTests {
 interface Call {Object run(String name,Object[] args);}
 static int checks;
 static void ok(boolean value,String why){checks++;if(!value)throw new AssertionError(why);}
 static <T>T proxy(Class<T> type,Call call){return type.cast(Proxy.newProxyInstance(type.getClassLoader(),new Class[]{type},(p,m,a)->{
  if(m.getName().equals("equals"))return p==a[0];if(m.getName().equals("hashCode"))return System.identityHashCode(p);
  Object out=call.run(m.getName(),a);if(out!=null||!m.getReturnType().isPrimitive())return out;
  if(m.getReturnType()==boolean.class)return false;if(m.getReturnType()==float.class)return 0f;if(m.getReturnType()==long.class)return 0L;return 0;
 }));}
 public static void main(String[] args){
  FleetCommand.World before=FleetCommand.world;
  try{
   Map<String,Object> values=new HashMap<String,Object>();int[] writes={0},tail={0};
   MemoryAPI memory=proxy(MemoryAPI.class,(n,a)->{if(n.equals("set")){writes[0]++;values.put((String)a[0],a[1]);}return null;});
   CampaignFleetAPI mine=proxy(CampaignFleetAPI.class,(n,a)->n.equals("getMemoryWithoutUpdate")?memory:null);
   List<FleetEventListener> listeners=new ArrayList<FleetEventListener>();
   CampaignFleetAPI target=proxy(CampaignFleetAPI.class,(n,a)->{if(n.equals("removeEventListener"))listeners.remove(a[0]);return n.equals("getId")?"bounty-target":null;});
   FleetCommand.Handle handle=new FleetCommandWorld.Handle(mine);
   FleetCommand.world=proxy(FleetCommand.World.class,(n,a)->n.equals("find")?handle:null);
   boolean[] involved={true};
   BattleAPI battle=proxy(BattleAPI.class,(n,a)->n.equals("isInvolved")?involved[0]:n.equals("onSameSide")?a[0]==a[1]:null);
   FleetCommandWorld.Handle.BountyWatch watch=new FleetCommandWorld.Handle.BountyWatch("ours");
   listeners.add(watch);listeners.add(proxy(FleetEventListener.class,(n,a)->{tail[0]++;return null;}));
   // A third listener ensures ArrayList.next checks for modifications after a removal.
   listeners.add(proxy(FleetEventListener.class,(n,a)->{tail[0]++;return null;}));
   watch.reportBattleOccurred(target,mine,null);ok(writes[0]==0,"null battle ignored");
   involved[0]=false;watch.reportBattleOccurred(target,mine,battle);ok(writes[0]==0,"unrelated battle ignored");
   involved[0]=true;watch.reportBattleOccurred(target,target,battle);ok(writes[0]==0,"target victory not credited");
   watch.reportBattleOccurred(target,null,battle);ok(writes[0]==0,"no winner not credited");
   for(FleetEventListener listener:listeners)listener.reportBattleOccurred(target,mine,battle);
   ok(tail[0]==2,"remaining listeners receive battle notification");
   ok(listeners.size()==3,"callback preserves live listener list");
   ok("bounty-target".equals(values.get(FleetCommandWorld.Handle.WON_KEY)),"winning fleet receives target credit");
   values.clear();watch.reportBattleOccurred(target,mine,battle);
   ok(writes[0]==1&&values.isEmpty(),"repeat callback cannot restore consumed victory");
   System.out.println("PASS: "+checks+" bounty listener checks");
  }finally{FleetCommand.world=before;}
 }
}
