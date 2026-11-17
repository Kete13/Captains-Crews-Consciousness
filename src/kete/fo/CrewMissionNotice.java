package kete.fo;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.comm.CommMessageAPI.MessageClickAction;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import legendaryhulls.*;
/** Portrait-bearing update pointing at the existing consolidated mission record. */
public class CrewMissionNotice extends BaseIntelPlugin {
 private final String title,portrait,next;
 CrewMissionNotice(int index){title=CaptainRoster.NAMES[index]+" — "+CaptainRoster.TITLE[index];portrait=LegendaryCaptains.portrait(index);next=LegendRecruitment.instructions(index);}
 public String getName(){return "Mission update: "+title;}public String getIcon(){return portrait;}
 public void createIntelInfo(TooltipMakerAPI t,ListInfoMode mode){OfficerRow.text(t,getName(),0);OfficerRow.text(t,next,5);OfficerRow.text(t,"Open Command Crew > Officer Roster > Recruit / promote for the mission and map button.",5);}
 public void createSmallDescription(TooltipMakerAPI t,float w,float h){createIntelInfo(t,ListInfoMode.IN_DESC);}
 public static void send(int index){if(Global.getSector()==null||Global.getSector().getCampaignUI()==null)return;CrewBoard board=CrewHub.ensure();if(board!=null)board.openReport(LegendRecruitment.state(index).intel);Global.getSector().getCampaignUI().addMessage(new CrewMissionNotice(index),MessageClickAction.INTEL_TAB,board);}
}
