package kete.fo;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
/** Portrait-bearing notification; the durable mission/journal retains full details. */
public class DossierNotice extends BaseIntelPlugin implements CrewIntelContent {
 public boolean isHidden(){return true;}
 final String who,text;public DossierNotice(String who,String text){this.who=who;this.text=text;endAfterDelay(7);}
 public String getName(){return DossierCrew.def(who).name+" - crew update";}public String getIcon(){return DossierCrew.portrait(who);}
 public void createSmallDescription(TooltipMakerAPI t,float w,float h){describeInHub(t,w,h,null);}
 public void describeInHub(TooltipMakerAPI t,float w,float h,CrewButtons buttons){TooltipMakerAPI header=t.beginImageWithText(getIcon(),80);OfficerRow.text(header,text,0);t.addImageWithText(5);OfficerRow.text(t,"Manage this specialist through Intel > Command Crew. Accepted commissions are listed under Officer Roster > Recruit / promote.",5);}
}
