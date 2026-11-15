package legendaryhulls;
import com.fs.starfarer.api.Global;
/** Explicit debug actions only: never polled or executed while loading a campaign. */
public final class LegendDebugActions {
 public static boolean addMillionCredits(){
  if(Global.getSector()==null||Global.getSector().getPlayerFleet()==null||!LegendSettings.debugMode())return false;
  Global.getSector().getPlayerFleet().getCargo().getCredits().add(1000000f);
  Global.getSector().getCampaignUI().addMessage("Hero Hulls debug: added 1,000,000 credits.");return true;
 }
}
