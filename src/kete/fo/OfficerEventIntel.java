package kete.fo;
import java.util.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;
/** Portrait-bearing immediate notification; retained class supports old saved cards. */
public class OfficerEventIntel extends BaseIntelPlugin implements CrewIntelContent {
 public boolean isHidden(){return true;}
 private final String name,role,portrait,message;
 public OfficerEventIntel(Plugin.Officer officer,String message){this.name=officer.person.getNameString();this.role=officer.role.title;this.portrait=officer.person.getPortraitSprite();this.message=message;}
 public String getName(){return name+" - Officer contribution";}
 public String getIcon(){return portrait;}
 public void createIntelInfo(TooltipMakerAPI t,ListInfoMode mode){t.addPara(getName(),0);t.addPara(message,4);}
 public void createSmallDescription(TooltipMakerAPI t,float w,float h){describeInHub(t,w,h,null);}
 public void describeInHub(TooltipMakerAPI t,float w,float h,CrewButtons buttons){TooltipMakerAPI body=t.beginImageWithText(portrait,64);body.addPara(name+" - "+role,0);body.addPara(message,6);t.addImageWithText(5);}
 public Set<String> getIntelTags(SectorMapAPI map){Set<String> tags=new HashSet<String>();tags.add("Fleet log");tags.add("Personal");return tags;}
}

