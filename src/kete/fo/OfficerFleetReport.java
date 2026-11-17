package kete.fo;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;
/** A last-known-location report, not permanent live tracking of an enemy fleet. */
@SuppressWarnings("this-escape")
public class OfficerFleetReport extends BaseIntelPlugin implements CrewIntelContent {
 public boolean isHidden(){return true;}
 private final SectorEntityToken location;private final String description;
 public OfficerFleetReport(SectorEntityToken location,String description){this.location=location;this.description=description;endAfterDelay(7);}
 public String getName(){return "Command Crew intelligence report";}public String getIcon(){return Global.getSettings().getSkillSpec("sensors").getSpriteName();}
 public SectorEntityToken getMapLocation(SectorMapAPI map){return location;}
 public void createSmallDescription(TooltipMakerAPI text,float w,float h){describeInHub(text,w,h,null);}
 public void describeInHub(TooltipMakerAPI text,float w,float h,CrewButtons buttons){text.addPara(description,0);text.addPara("Last reported position. This report expires after 7 days and does not track subsequent movement.",5);}
}


