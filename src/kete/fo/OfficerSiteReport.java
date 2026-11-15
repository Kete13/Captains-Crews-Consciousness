package kete.fo;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;
/** Coordinates reveal a destination without claiming its exploration rewards. */
public class OfficerSiteReport extends BaseIntelPlugin {
 private final SectorEntityToken target;private final String description;
 public OfficerSiteReport(SectorEntityToken target,String description){this.target=target;this.description=description;}
 public String getName(){return "Intercepted transmission: "+target.getName();}
 public String getIcon(){return Global.getSettings().getSkillSpec("sensors").getSpriteName();}
 public SectorEntityToken getMapLocation(SectorMapAPI map){return target;}
 public void createSmallDescription(TooltipMakerAPI text,float w,float h){text.addPara(description,0);text.addPara("Coordinates only: travel to the site to investigate it.",5);}
 public void advance(float amount){super.advance(amount);if(!target.isDiscoverable())endAfterDelay(3);}
}
