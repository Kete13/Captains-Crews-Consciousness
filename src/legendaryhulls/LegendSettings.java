package legendaryhulls;
import com.fs.starfarer.api.Global;
/** Denominator of the bar-offer probability; no reflection or persistent chance cache. */
public class LegendSettings {
 public static final String MOD="legendary_hero_hulls",FIELD="lh_barsPerMission",DEBUG="lh_debugMode";
 public static int clamp(int value){return Math.max(1,Math.min(1000,value));}
 public static boolean lunaEnabled(){return Global.getSettings()!=null&&Global.getSettings().getModManager()!=null&&Global.getSettings().getModManager().isModEnabled("lunalib");}
 public static int barsPerMission(){
  if(lunaEnabled()){try{Integer value=LegendLunaSettings.value();if(value!=null)return clamp(value);}catch(RuntimeException ex){Global.getLogger(LegendSettings.class).warn("Could not read LunaLib mission frequency; using config fallback",ex);}catch(LinkageError ex){Global.getLogger(LegendSettings.class).warn("LunaLib mission frequency unavailable; using config fallback",ex);}}
  try{return clamp(Global.getSettings().getMergedJSONForMod("data/config/hero_hulls.json",MOD).optInt("barMissionEveryBars",8));}catch(Exception ex){return 8;}
 }
 public static boolean debugMode(){
  if(lunaEnabled()){try{Boolean value=LegendLunaSettings.debugValue();if(value!=null)return value;}catch(RuntimeException ex){}catch(LinkageError ex){}}
  try{return Global.getSettings().getMergedJSONForMod("data/config/hero_hulls.json",MOD).optBoolean("debugMode",false);}catch(Exception ex){return false;}
 }
 public static void install(){if(lunaEnabled()){try{LegendLunaSettings.install();}catch(RuntimeException ex){Global.getLogger(LegendSettings.class).warn("Could not install LunaLib frequency listener",ex);}catch(LinkageError ex){Global.getLogger(LegendSettings.class).warn("LunaLib settings listener unavailable",ex);}}}
}
