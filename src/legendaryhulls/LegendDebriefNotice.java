package legendaryhulls;

import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;

/** Opens when the last step of a recruitment mission is done: the captain says where to find them. */
public class LegendDebriefNotice implements InteractionDialogPlugin {
 private final int index;private InteractionDialogAPI dialog;
 public LegendDebriefNotice(int i){index=LegendRecruitment.job(i);}
 /** What the captain says about where they can be found (the bar chosen when the mission concluded, or any bar). */
 public static String where(int i){
  String at=LegendRecruitment.where(i);
  return "any port".equals(at)?"Find me at the bar in any port. Ask for the returning hero contact and we can debrief.":"Find me at "+at+". I'll be waiting there to debrief.";
 }
 /** True while a notice is owed for this mission and is still worth showing. */
 public static boolean due(int i){
  LegendState s=LegendRecruitment.state(i);
  return s.debriefPending&&s.phase>=LegendState.RETURN&&!LegendRecruitment.recruited(i);
 }
 /** Shows at most one notice, and only when no battle, dialog, screen or menu is up. */
 public static void advance(CampaignFleetAPI player){
  CampaignUIAPI ui=Global.getSector().getCampaignUI();
  if(player==null||player.getBattle()!=null||ui.isShowingDialog()||ui.getCurrentCoreTab()!=null||ui.isShowingMenu())return;
  for(int i=0;i<CaptainRoster.NAMES.length;i++){
   if(LegendRecruitment.job(i)!=i)continue;
   LegendState s=LegendRecruitment.state(i);if(!s.debriefPending)continue;
   if(!due(i)){s.debriefPending=false;continue;}
   // A captain who was with you at the end needs no bar: open the recruit conversation itself.
   InteractionDialogPlugin plugin=s.presentAtEnd?new LegendDialog(i,false):new LegendDebriefNotice(i);
   if(ui.showInteractionDialog(plugin,player))s.debriefPending=false;
   return;
  }
 }
 public void init(InteractionDialogAPI d){
  dialog=d;d.getVisualPanel().showPersonInfo(LegendRecruitment.person(index),true);
  d.getTextPanel().addPara(CaptainRoster.NAMES[index]+": "+CaptainText.DONE[index]);
  d.getTextPanel().addPara(CaptainRoster.NAMES[index]+": "+where(index));
  d.getOptionPanel().addOption("Continue","continue");
 }
 public void optionSelected(String text,Object value){if("continue".equals(String.valueOf(value)))dialog.dismiss();}
 public void optionMousedOver(String t,Object d){}public void advance(float a){}public void backFromEngagement(EngagementResultAPI r){}
 public Object getContext(){return null;}public Map<String,MemoryAPI> getMemoryMap(){return new HashMap<String,MemoryAPI>();}
}
