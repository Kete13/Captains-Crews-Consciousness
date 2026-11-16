package kete.fo;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
/** Portrait-bearing notification; the durable mission/journal retains full details. */
public class DossierNotice extends BaseIntelPlugin {
 final String who,text;public DossierNotice(String who,String text){this.who=who;this.text=text;endAfterDelay(7);}
 public String getName(){return DossierCrew.def(who).name+" - crew update";}public String getIcon(){return DossierCrew.portrait(who);}
 public void createSmallDescription(TooltipMakerAPI t,float w,float h){t.beginImageWithText(getIcon(),80);OfficerRow.text(t,text,0);t.addImageWithText(5);OfficerRow.text(t,"Manage this specialist through Intel > Command Crew. Recruitment missions and personal conversations follow in later parts of issue #11.",5);}
}
