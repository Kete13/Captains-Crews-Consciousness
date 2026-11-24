package legendaryhulls;
import java.lang.reflect.*;import java.util.*;
import com.fs.starfarer.api.*;import com.fs.starfarer.api.campaign.*;import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.fleet.FleetMemberAPI;import com.fs.starfarer.api.campaign.econ.*;
import org.magiclib.paintjobs.MagicPaintjobManager;import org.dark.shaders.util.TextureData;
public class HeroLiveryTests {
 static int checks;static boolean magic=true,graphics=true;static Map<String,Object> data=new HashMap<String,Object>();
 static void check(boolean condition,String message){if(!condition)throw new AssertionError(message);checks++;}
 interface Call{Object call(Method method,Object[] args);}
 @SuppressWarnings("unchecked") static <T>T proxy(Class<T> c,final Call call){return (T)Proxy.newProxyInstance(c.getClassLoader(),new Class[]{c},(p,m,a)->{Object result=call.call(m,a);if(result!=null)return result;if(m.getReturnType()==boolean.class)return false;if(m.getReturnType()==int.class)return 0;if(m.getReturnType()==float.class)return 0f;return null;});}
 static FleetMemberAPI ship(String hull){
  ShipHullSpecAPI spec=proxy(ShipHullSpecAPI.class,(m,a)->m.getName().equals("getHullId")?hull:null);
  ShipVariantAPI variant=proxy(ShipVariantAPI.class,(m,a)->m.getName().equals("getTags")?new HashSet<String>():null);
  return proxy(FleetMemberAPI.class,(m,a)->m.getName().equals("getHullSpec")?spec:m.getName().equals("getVariant")?variant:null);
 }
 static void ownershipDoesNotUnlock(){
  FleetDataAPI active=proxy(FleetDataAPI.class,(m,a)->m.getName().equals("getMembersListCopy")?Arrays.asList(ship("lh_red_ledger"),ship("conquest")):null);
  FleetDataAPI stored=proxy(FleetDataAPI.class,(m,a)->m.getName().equals("getMembersListCopy")?Arrays.asList(ship("lh_far_horizon"),ship("lh_red_ledger")):null);
  CargoAPI cargo=proxy(CargoAPI.class,(m,a)->m.getName().equals("getMothballedShips")?stored:null);
  SubmarketAPI storage=proxy(SubmarketAPI.class,(m,a)->m.getName().equals("getSpecId")?"storage":m.getName().equals("getCargo")?cargo:null);
  FleetDataAPI sale=proxy(FleetDataAPI.class,(m,a)->m.getName().equals("getMembersListCopy")?Arrays.asList(ship("lh_crown_of_tides")):null);
  CargoAPI saleCargo=proxy(CargoAPI.class,(m,a)->m.getName().equals("getMothballedShips")?sale:null);
  SubmarketAPI marketSale=proxy(SubmarketAPI.class,(m,a)->m.getName().equals("getSpecId")?"open_market":m.getName().equals("getCargo")?saleCargo:null);
  MarketAPI market=proxy(MarketAPI.class,(m,a)->m.getName().equals("getSubmarketsCopy")?Arrays.asList(storage,marketSale):null);
  EconomyAPI economy=proxy(EconomyAPI.class,(m,a)->m.getName().equals("getMarketsCopy")?Arrays.asList(market):null);
  CampaignFleetAPI fleet=proxy(CampaignFleetAPI.class,(m,a)->m.getName().equals("getFleetData")?active:null);
  Global.setSector(proxy(SectorAPI.class,(m,a)->m.getName().equals("getPersistentData")?data:m.getName().equals("getPlayerFleet")?fleet:m.getName().equals("getEconomy")?economy:null));
  int before=MagicPaintjobManager.calls;
  HeroLiveries.syncUnlocks();check(MagicPaintjobManager.calls==before,"ownership alone does not unlock periodically");
  magic=false;HeroLiveries.onGameLoad();check(MagicPaintjobManager.calls==before,"disabled library causes no unlock");
  magic=true;HeroLiveries.onGameLoad();
  check(!MagicPaintjobManager.unlocked.contains(HeroLiveries.paintjobId(2)),"fleet ownership alone no longer unlocks on load");
  check(!MagicPaintjobManager.unlocked.contains(HeroLiveries.paintjobId(4)),"storage ownership alone no longer unlocks on load");
  check(!MagicPaintjobManager.unlocked.contains(HeroLiveries.paintjobId(5)),"ordinary base hull and market stock do not unlock hero livery");
  check(MagicPaintjobManager.calls==before,"unrecruited owned copies do not grant new unlocks");
  check(!LegendRecruitment.recruited(2)&&!LegendRecruitment.state(2).shipGranted,"ownership checks do not alter recruitment or ship rewards");
  MagicPaintjobManager.unlocked.add(HeroLiveries.paintjobId(2));MagicPaintjobManager.unlocked.add(HeroLiveries.paintjobId(4));
  HeroLiveries.onGameLoad();check(MagicPaintjobManager.unlocked.contains(HeroLiveries.paintjobId(2))&&MagicPaintjobManager.unlocked.contains(HeroLiveries.paintjobId(4)),"previously earned ownership-migration unlocks remain unlocked");
  check(MagicPaintjobManager.calls==before,"reload does not repeat removed migration");
 }
 static void restrictedLoader(boolean withoutLibraries)throws Exception {
  final int[] rejected={0};
  java.net.URL url=java.nio.file.Paths.get(System.getProperty("hero.runtime.jar","jars/HeroHulls.jar")).toUri().toURL();
  try(java.net.URLClassLoader loader=new java.net.URLClassLoader(new java.net.URL[]{url},HeroLiveryTests.class.getClassLoader()) {
   protected synchronized Class<?> loadClass(String name,boolean resolve)throws ClassNotFoundException {
    if(name.startsWith("java.lang.reflect.")||name.startsWith("jdk.internal.reflect.")){rejected[0]++;throw new SecurityException("Reflection forbidden to scripts");}
    if(withoutLibraries&&(name.startsWith("org.magiclib.")||name.startsWith("org.dark.shaders."))){rejected[0]++;throw new ClassNotFoundException(name);}
    if(name.equals("legendaryhulls.HeroLiveries")||name.startsWith("legendaryhulls.HeroLiveries$")){
     Class<?> c=findLoadedClass(name);if(c==null)c=findClass(name);if(resolve)resolveClass(c);return c;
    }
    return super.loadClass(name,resolve);
   }
  }) {
   boolean reflectionBlocked=false;
   try{loader.loadClass("java.lang.reflect.Method");}catch(SecurityException expected){reflectionBlocked=true;}
   check(reflectionBlocked,"test loader enforces the reported reflection restriction");rejected[0]=0;
   magic=!withoutLibraries;graphics=!withoutLibraries;
   if(!withoutLibraries){MagicPaintjobManager.unlocked.clear();MagicPaintjobManager.calls=0;TextureData.loaded=null;}
   Class<?> type=loader.loadClass("legendaryhulls.HeroLiveries");
   type.getMethod("loadLighting").invoke(null);type.getMethod("onGameLoad").invoke(null);
   check(rejected[0]==0,withoutLibraries?"disabled integrations do not resolve absent libraries":"script-loaded integration does not resolve reflection");
   if(!withoutLibraries){check(MagicPaintjobManager.calls==3,"restricted loader executes normal recruitment unlocks only");check(TextureData.loaded!=null,"restricted loader registers lighting");}
  }
 }
 public static void main(String[] args)throws Exception{
  for(boolean r:new boolean[]{false,true})for(boolean g:new boolean[]{false,true})for(boolean o:new boolean[]{false,true})check(HeroLiveries.earned(r,g,o)==(r&&(g||o)),"recruitment and ship both required");
  Object manager=proxy(SettingsAPI.class.getMethod("getModManager").getReturnType(),(m,a)->m.getName().equals("isModEnabled")?("MagicLib".equals(a[0])?magic:graphics):null);
  Global.setSettings(proxy(SettingsAPI.class,(m,a)->m.getName().equals("getModManager")?manager:null));
  Global.setSector(proxy(SectorAPI.class,(m,a)->m.getName().equals("getPersistentData")?data:null));
  LegendRecruitment.state(0).phase=LegendState.RECRUITED;LegendRecruitment.state(0).shipGranted=true;
  LegendRecruitment.state(32).phase=LegendState.RECRUITED;LegendRecruitment.state(32).shipGranted=true;
  LegendRecruitment.state(33).phase=LegendState.READY;LegendRecruitment.state(33).shipGranted=true;
  magic=false;HeroLiveries.onGameLoad();check(MagicPaintjobManager.calls==0,"optional MagicLib absence");
  magic=true;HeroLiveries.syncUnlocks();check(MagicPaintjobManager.calls==2,"existing recruits backfilled separately");
  check(!MagicPaintjobManager.unlocked.contains(HeroLiveries.paintjobId(33)),"group partner still locked");
  HeroLiveries.syncUnlocks();HeroLiveries.onGameLoad();check(MagicPaintjobManager.calls==2,"idempotent across ticks and reload");
  LegendRecruitment.state(33).phase=LegendState.RECRUITED;HeroLiveries.syncUnlocks();check(MagicPaintjobManager.calls==3,"partner unlocks at own recruitment");
  graphics=false;HeroLiveries.loadLighting();check(TextureData.loaded==null,"optional GraphicsLib absence");graphics=true;HeroLiveries.loadLighting();check("data/lights/ccc_hero_texture_data.csv".equals(TextureData.loaded),"maps registered when available");
  Set<String> tags=new HashSet<String>();tags.add("ML_paintjob-ccc_unbroken_character");Set<String> mods=new HashSet<String>();mods.add("ML_skinSwap");
  ShipVariantAPI variant=proxy(ShipVariantAPI.class,(m,a)->{if(m.getName().equals("getTags"))return tags;if(m.getName().equals("removeTag"))tags.remove(a[0]);if(m.getName().equals("removePermaMod"))mods.remove(a[0]);return null;});
  HeroLiveries.clearObsoletePaintjob(variant);check(tags.isEmpty()&&mods.isEmpty(),"obsolete saved redesign tag removed");
  tags.add("ML_paintjob-thirdparty_custom");mods.add("ML_skinSwap");HeroLiveries.clearObsoletePaintjob(variant);check(tags.contains("ML_paintjob-thirdparty_custom")&&mods.contains("ML_skinSwap"),"other paintjobs preserved");
  ownershipDoesNotUnlock();
  restrictedLoader(false);restrictedLoader(true);
  System.out.println("PASS: "+checks+" hero livery checks");
 }
}
