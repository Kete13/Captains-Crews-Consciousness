package legendaryhulls;
import java.lang.reflect.*;
import java.util.*;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.impl.campaign.intel.bar.*;
import org.json.JSONObject;
public class FrequencyTests {
 static int checks;interface Call{Object get(Object[] args);}
 static class Mock implements InvocationHandler{
  Map<String,Object> values=new HashMap<String,Object>();Object proxy;
  Mock(Class<?> type){proxy=Proxy.newProxyInstance(type.getClassLoader(),new Class[]{type},this);}
  Mock put(String key,Object value){values.put(key,value);return this;}
  public Object invoke(Object p,Method m,Object[] a){if(m.getName().equals("equals"))return p==a[0];if(m.getName().equals("hashCode"))return System.identityHashCode(p);Object v=values.get(m.getName());if(v instanceof Call)return ((Call)v).get(a);if(v!=null)return v;Class<?> t=m.getReturnType();if(t==boolean.class)return false;if(t==int.class)return 0;if(t==long.class)return 0L;if(t==float.class)return 0f;if(t==double.class)return 0d;return null;}
 }
 static class Memory extends Mock{
  final Map<String,Object> map=new HashMap<String,Object>();float lastExpiry=-1;
  Memory(){super(MemoryAPI.class);put("get",new Call(){public Object get(Object[] a){return map.get(a[0]);}});put("set",new Call(){public Object get(Object[] a){map.put((String)a[0],a[1]);if(a.length==3)lastExpiry=(Float)a[2];return null;}});put("getExpire",7f);}
 }
 static void yes(boolean value,String why){checks++;if(!value)throw new AssertionError(why);}
 public static void main(String[] args)throws Exception{
  JSONObject config=new JSONObject().put("barMissionEveryBars",8);Mock settings=new Mock(SettingsAPI.class);settings.put("getMergedJSONForMod",config);Global.setSettings((SettingsAPI)settings.proxy);
  Mock sector=new Mock(SectorAPI.class),clock=new Mock(CampaignClockAPI.class);Memory global=new Memory();clock.put("getCycle",206).put("getMonth",11);sector.put("getPersistentData",new HashMap<String,Object>()).put("getMemoryWithoutUpdate",global.proxy).put("getClock",clock.proxy);Global.setSector((SectorAPI)sector.proxy);
  yes(LegendSettings.barsPerMission()==8,"default denominator 8");yes(Math.abs(LegendBarEvent.chance()-0.125f)<0.000001f,"default is 12.5 percent");yes(LegendSettings.clamp(0)==1&&LegendSettings.clamp(9999)==1000,"valid integer bounds");
  int passed=0;for(int i=0;i<100000;i++)if(LegendBarEvent.passesRoll("test-market-"+i,2483,8))passed++;yes(passed>11500&&passed<13500,"simulated frequency is near 1 in 8: "+passed);
  for(int i=0;i<100;i++)yes(LegendBarEvent.passesRoll("test-market-"+i,2483,1),"one in one includes every market");
  long bucket=LegendBarEvent.bucket();String chosen=null;for(int i=0;i<10000;i++){String id="sample-"+i;if(LegendBarEvent.passesRoll(id,bucket,8)&&!LegendBarEvent.passesRoll(id,bucket,16)){chosen=id;break;}}yes(chosen!=null,"test market straddles settings threshold");
  Memory mem=new Memory();mem.map.put(LegendBarEvent.CACHE,new ArrayList<String>(Arrays.asList("unrelated",LegendReturnBarEvent.ID,"LegendBarEvent")));Mock market=new Mock(MarketAPI.class);market.put("getId",chosen).put("getMemoryWithoutUpdate",mem.proxy);LegendBarEvent event=new LegendBarEvent();yes(event.shouldShowAtMarket((MarketAPI)market.proxy),"actual offer appears at frequency eight");yes(event.isAlwaysShow()&&!event.shouldRemoveEvent(),"successful roll bypasses second lottery and timeout");
  LegendBarEvent.ensureMarket((MarketAPI)market.proxy);List<?> ids=(List<?>)mem.map.get(LegendBarEvent.CACHE);yes(ids.contains(LegendBarEvent.ID),"existing bar cache gets eligible offer");yes(ids.contains(LegendReturnBarEvent.ID)&&ids.contains("unrelated"),"followups and other events preserved");yes(!ids.contains("LegendBarEvent"),"legacy cached offer id migrated");yes(mem.lastExpiry==7f,"cache expiry preserved");
  config.put("barMissionEveryBars",16);yes(!event.shouldShowAtMarket((MarketAPI)market.proxy),"live setting changes probability without a static cache");LegendBarEvent.ensureMarket((MarketAPI)market.proxy);yes(!((List<?>)mem.map.get(LegendBarEvent.CACHE)).contains(LegendBarEvent.ID),"cache refreshed when offer no longer qualifies");
  config.put("barMissionEveryBars",8);yes(event.shouldShowAtMarket((MarketAPI)market.proxy),"restoring eight restores deterministic roll");mem.map.put(LegendBarEvent.TAKEN,bucket);yes(!event.shouldShowAtMarket((MarketAPI)market.proxy),"acceptance prevents another offer same bar and month");clock.put("getMonth",12);yes(!Objects.equals(mem.map.get(LegendBarEvent.TAKEN),LegendBarEvent.bucket()),"acceptance lock expires in next month");
  yes(LegendRecruitment.state(2).phase==LegendState.AVAILABLE,"frequency checks do not complete or accept Mateo's mission");int signoffs=0;for(boolean b:CaptainRoster.SIGNED_OFF)if(b)signoffs++;yes(signoffs==11,"Basilio signed off; other playtest flags retained");
  System.out.println("PASS: "+checks+" assertions; "+passed+"/100000 seeded bars passed at default 8.");
 }
}
