package kete.fo;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
/** Transient portrait-bearing notification. New updates are not registered as Intel/history. */
public class DossierNotice extends BaseIntelPlugin implements CrewIntelContent {
 public boolean isHidden(){return true;}
 final String who,text;public DossierNotice(String who,String text){this.who=who;this.text=text;endAfterDelay(7);}
 public String getName(){return DossierCrew.def(who).name+" - crew update";}public String getIcon(){return DossierCrew.portrait(who);}
 public void createIntelInfo(TooltipMakerAPI t,ListInfoMode mode){OfficerRow.text(t,getName(),0);OfficerRow.text(t,text,4);}
 public void createSmallDescription(TooltipMakerAPI t,float w,float h){describeInHub(t,w,h,null);}
 public void describeInHub(TooltipMakerAPI t,float w,float h,CrewButtons buttons){TooltipMakerAPI header=t.beginImageWithText(getIcon(),80);OfficerRow.text(header,text,0);t.addImageWithText(5);OfficerRow.text(t,"Manage this specialist through Intel > Command Crew. Accepted commissions are listed under Recruit / promote.",5);}
}

