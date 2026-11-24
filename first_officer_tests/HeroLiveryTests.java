package legendaryhulls;
import java.lang.reflect.*;import java.util.*;
import com.fs.starfarer.api.*;import com.fs.starfarer.api.campaign.*;import com.fs.starfarer.api.combat.*;
import org.magiclib.paintjobs.MagicPaintjobManager;import org.dark.shaders.util.TextureData;
public class HeroLiveryTests {
 static int checks;static boolean magic=true,graphics=true;static Map<String,Object> data=new HashMap<String,Object>();
 static void check(boolean condition,String message){if(!condition)throw new AssertionError(message);checks++;}
 interface Call{Object call(Method method,Object[] args);}
 @SuppressWarnings("unchecked") static <T>T proxy(Class<T> c,final Call call){return (T)Proxy.newProxyInstance(c.getClassLoader(),new Class[]{c},(p,m,a)->{Object result=call.call(m,a);if(result!=null)return result;if(m.getReturnType()==boolean.class)return false;if(m.getReturnType()==int.class)return 0;if(m.getReturnType()==float.class)return 0f;return null;});}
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
  System.out.println("PASS: "+checks+" hero livery checks");
 }
}
