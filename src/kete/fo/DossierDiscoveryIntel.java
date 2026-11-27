package kete.fo;
import java.util.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;
/** Coordinates to an existing site, not a fabricated hyperspace comm relay. */
public class DossierDiscoveryIntel extends BaseIntelPlugin implements CrewIntelContent {
 public boolean isHidden(){return true;}
 final String who;final SectorEntityToken target;public DossierDiscoveryIntel(String who,SectorEntityToken target){this.who=who;this.target=target;}
 public String getName(){return DossierCrew.def(who).name+" - discovery coordinates";}public String getIcon(){return DossierCrew.portrait(who);}public SectorEntityToken getMapLocation(SectorMapAPI map){return target==null||target.isExpired()?null:target;}
 public Set<String> getIntelTags(SectorMapAPI map){Set<String> tags=super.getIntelTags(map);tags.add("Exploration");return tags;}
 public void createSmallDescription(TooltipMakerAPI t,float w,float h){describeInHub(t,w,h,null);}
 public void describeReport(TooltipMakerAPI t,float w,float h){t.beginImageWithText(getIcon(),64);OfficerRow.text(t,DossierCrew.def(who).name+" decoded coordinates to a distant site.",0);t.addImageWithText(5);OfficerRow.text(t,target==null||target.isExpired()?"This site has been recovered or is no longer present.":target.getName()+" in "+(target.getStarSystem()==null?"hyperspace":target.getStarSystem().getName())+". Travel there to investigate; its contents have not been recovered remotely.",5);}
 public void describeInHub(TooltipMakerAPI t,float w,float h,CrewButtons buttons){describeReport(t,w,h);if(getMapLocation(null)!=null)CrewButtons.add(buttons,t,"Show discovery on map","map",w-10,24,5);}
 public boolean doesButtonHaveConfirmDialog(Object id){return false;}public void buttonPressConfirmed(Object id,IntelUIAPI ui){if("map".equals(id)&&getMapLocation(null)!=null)ui.showOnMap(target);}
}

