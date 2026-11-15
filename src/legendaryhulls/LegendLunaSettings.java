package legendaryhulls;
import com.fs.starfarer.api.Global;
import lunalib.lunaSettings.LunaSettings;
import lunalib.lunaSettings.LunaSettingsListener;
/** Loaded only when LunaLib is enabled. */
public class LegendLunaSettings implements LunaSettingsListener {
 public static final String CREDITS="lh_addMillionCredits";
 private Boolean lastCreditValue;
 public LegendLunaSettings(){this(LunaSettings.getBoolean(LegendSettings.MOD,CREDITS));}
 LegendLunaSettings(Boolean initial){lastCreditValue=initial;}
 /** Called only by an explicit settings save. Loading settings never grants money. */
 public boolean creditAction(Boolean value){
  Boolean previous=lastCreditValue;lastCreditValue=value;
  if(previous==null||value==null||previous.equals(value))return false;
  return LegendDebugActions.addMillionCredits();
 }
 public static Integer value(){return LunaSettings.getInt(LegendSettings.MOD,LegendSettings.FIELD);}
 public static Boolean debugValue(){return LunaSettings.getBoolean(LegendSettings.MOD,LegendSettings.DEBUG);}
 public static void install(){if(!LunaSettings.hasSettingsListenerOfClass(LegendLunaSettings.class))LunaSettings.addSettingsListener(new LegendLunaSettings());}
 public void settingsChanged(String modId){if(LegendSettings.MOD.equals(modId)&&Global.getSector()!=null){LegendBarEvent.refresh();LegendDebugBarEvent.refresh();}if(LegendSettings.MOD.equals(modId))creditAction(LunaSettings.getBoolean(LegendSettings.MOD,CREDITS));}
}
