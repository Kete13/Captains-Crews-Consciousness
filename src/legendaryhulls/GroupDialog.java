package legendaryhulls;

import java.util.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;
import com.fs.starfarer.api.characters.PersonAPI;

/** The "shall we work together" conversation: the founding of a captain group, or a new member joining it. */
final class GroupDialog implements InteractionDialogPlugin {
 private final CaptainGroups.Pending pending;private InteractionDialogAPI dialog;
 GroupDialog(CaptainGroups.Pending p){pending=p;}
 public void init(InteractionDialogAPI d){
  dialog=d;CaptainGroups.Group g=pending.group;
  int first=pending.who.get(0);PersonAPI face=LegendRecruitment.person(first);
  d.getVisualPanel().showPersonInfo(face,true);
  StringBuilder names=new StringBuilder();
  for(int n=0;n<pending.who.size();n++){if(n>0)names.append(n==pending.who.size()-1?" and ":", ");names.append(CaptainRoster.NAMES[pending.who.get(n)]);}
  if(pending.founding){
   d.getTextPanel().addPara(names+" meet face to face for the first time since you recruited them. "+g.founding);
  }else{
   d.getTextPanel().addPara(names+" meets the rest of "+g.name+".");
  }
  for(int who:pending.who){int k=CaptainGroups.slot(g,who);if(k>=0&&g.line[k].length()>0)d.getTextPanel().addPara(CaptainRoster.NAMES[who]+": \""+g.line[k]+"\"");}
  d.getTextPanel().addPara(pending.founding?names+" now fly as "+g.name+". Team colours for their ships are available as paintjobs.":names+" now flies with "+g.name+". Team colours are available for their ships too.");
  String more=CaptainGroups.associates(first);
  if(pending.founding&&more!=null)d.getTextPanel().addPara(more);
  d.getOptionPanel().addOption("Continue","continue");
 }
 public void optionSelected(String text,Object value){if("continue".equals(String.valueOf(value)))dialog.dismiss();}
 public void optionMousedOver(String t,Object d){}public void advance(float a){}public void backFromEngagement(EngagementResultAPI r){}
 public Object getContext(){return null;}public Map<String,MemoryAPI> getMemoryMap(){return new HashMap<String,MemoryAPI>();}
}
