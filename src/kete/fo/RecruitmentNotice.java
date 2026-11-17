package kete.fo;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.campaign.comm.CommMessageAPI.MessageClickAction;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
/** Portrait message only. The durable offer lives in promotions, not another standalone Intel entry. */
public class RecruitmentNotice extends BaseIntelPlugin {
 private final String name,role,portrait,story,activity;
 RecruitmentNotice(Plugin.Officer officer){name=officer.person.getNameString();role=officer.role.title;portrait=officer.person.getPortraitSprite();story=officer.story;activity=officer.recruitmentActivity;}
 public String getName(){return "Promotion Recommendation: "+name;}public String getIcon(){return portrait;}
 public void createIntelInfo(TooltipMakerAPI t,ListInfoMode mode){OfficerRow.text(t,getName(),0);OfficerRow.text(t,role+" | "+activity,3);OfficerRow.text(t,story,4);OfficerRow.text(t,"Review in Intel > Command Crew > Officer Roster > Recruit / promote.",4);}
 public void createSmallDescription(TooltipMakerAPI t,float w,float h){createIntelInfo(t,ListInfoMode.IN_DESC);}
 static void send(Plugin.Officer officer){if(Global.getSector().getCampaignUI()==null)return;CrewBoard board=CrewHub.ensure();if(board!=null)board.openRecruitment();Global.getSector().getCampaignUI().addMessage(new RecruitmentNotice(officer),MessageClickAction.INTEL_TAB,board);}
}
