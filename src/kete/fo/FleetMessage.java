package kete.fo;

import java.util.*;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;

/** A one-off message for the campaign screen's message list, shown with the fleet commander's portrait. It is never added to the Intel list. */
public class FleetMessage extends BaseIntelPlugin{
 private final String text,portrait;
 FleetMessage(String text,String portrait){this.text=text;this.portrait=portrait;}
 public String getName(){return "Fleet Command";}
 public String getIcon(){return portrait!=null&&!portrait.isEmpty()?portrait:FleetCommandIntel.defaultIcon();}
 public boolean isHidden(){return false;}
 public boolean hasSmallDescription(){return false;}
 public boolean hasLargeDescription(){return false;}
 public boolean autoAddCampaignMessage(){return false;}
 public void createIntelInfo(TooltipMakerAPI info,ListInfoMode mode){info.addPara(text,Misc.getTextColor(),0f);}
}
