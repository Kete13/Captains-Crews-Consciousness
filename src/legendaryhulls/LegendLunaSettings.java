package legendaryhulls;
import com.fs.starfarer.api.Global;
import lunalib.lunaSettings.LunaSettings;
import lunalib.lunaSettings.LunaSettingsListener;
/** Loaded only when LunaLib is enabled. */
public class LegendLunaSettings implements LunaSettingsListener {
 public static Integer value(){return LunaSettings.getInt(LegendSettings.MOD,LegendSettings.FIELD);}
 public static Boolean debugValue(){return LunaSettings.getBoolean(LegendSettings.MOD,LegendSettings.DEBUG);}
 public static void install(){if(!LunaSettings.hasSettingsListenerOfClass(LegendLunaSettings.class))LunaSettings.addSettingsListener(new LegendLunaSettings());}
 public void settingsChanged(String modId){if(LegendSettings.MOD.equals(modId)&&Global.getSector()!=null){LegendBarEvent.refresh();LegendDebugBarEvent.refresh();}}
}
