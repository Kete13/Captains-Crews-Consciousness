package legendaryhulls;
import java.util.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;
/** Player advances one speaker at a time; interruption never marks an unread scene completed. */
public class ConversationDialog implements InteractionDialogPlugin {
 final int arc,scene;int line;boolean finished;InteractionDialogAPI dialog;
 public ConversationDialog(int a,int s){arc=a;scene=s;}
 public void init(InteractionDialogAPI d){dialog=d;show();}
 void say(String encoded){int who=CaptainConversations.speaker(encoded);dialog.getVisualPanel().showPersonInfo(LegendRecruitment.person(who),true);dialog.getTextPanel().addPara(CaptainConversations.display(encoded));}
 void show(){dialog.getOptionPanel().clearOptions();if(!CaptainConversations.get().available(arc)||CaptainConversations.get().completed[arc]!=scene){dialog.dismiss();return;}
  String[] lines=ConversationText.lines(arc,scene);
  if(line<lines.length){say(lines[line]);dialog.getOptionPanel().addOption("Continue","next");}
  else for(int c=0;c<2;c++)dialog.getOptionPanel().addOption(ConversationText.CHOICES[arc][scene][c],"choice_"+c);
  dialog.getOptionPanel().addOption("Continue this conversation later","leave");
 }
 public void optionSelected(String text,Object data){if("leave".equals(data)||"close".equals(data)){dialog.dismiss();return;}if(finished)return;
  if(!CaptainConversations.get().available(arc)||CaptainConversations.get().completed[arc]!=scene){dialog.dismiss();return;}
  if("next".equals(data)&&line<ConversationText.lines(arc,scene).length){line++;show();return;}
  if(line!=ConversationText.lines(arc,scene).length)return;
  int choice="choice_0".equals(data)?0:"choice_1".equals(data)?1:-1;if(choice<0)return;
  if(CaptainConversations.get().complete(arc,scene,choice)){say(ConversationText.ANSWERS[arc][scene][choice]);finished=true;dialog.getOptionPanel().clearOptions();dialog.getOptionPanel().addOption("Return to intel","close");}
 }
 public void optionMousedOver(String s,Object d){}public void advance(float a){}public void backFromEngagement(EngagementResultAPI r){}public Object getContext(){return null;}public Map<String,MemoryAPI> getMemoryMap(){return null;}
}
