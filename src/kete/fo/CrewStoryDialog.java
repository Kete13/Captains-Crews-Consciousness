package kete.fo;
import java.util.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import legendaryhulls.LegendRecruitment;
public class CrewStoryDialog implements InteractionDialogPlugin {
 public static final String[] TITLE={"The names behind the doors","Tools that can answer","What the silence means","The last transport","The other column"};
 // Alternating Command Crew and captain/player. Each exchange is authored, not random chatter.
 public static final String[][] LINES={
 {"Nadia Serrat: You still count the Wolves before you answer the fleet channel.","Corvin Rook: It is a habit.","Nadia Serrat: Mine is counting people. The pressure doors have names written inside them now.","Corvin Rook: I thought those were maintenance marks.","Nadia Serrat: They are. A door that sticks is a problem. A door with three people behind it is a priority.","Corvin Rook: Send me the list. We will make time before the next departure."},
 {"Oren Tal: ECHO asked whether a maintenance drone minds being switched off.","Dr. Selene Arct: What did you tell them?","Oren Tal: That this drone has no evidence of a continuing experience. And that I would change my answer if we found some.","Dr. Selene Arct: They are learning to ask for a distinction instead of assuming it.","Oren Tal: So am I. Nobody gets called a tool merely because I know how their interface works.","Dr. Selene Arct: I would like that included in the next diagnostic protocol."},
 {"Yara Sen: The archive contains eleven years of observations. Its final conclusion is three words: we do not know.","You: Does that make the expedition a failure?","Yara Sen: Only if the point was to sound certain. We ruled out nineteen explanations that would have sent the next crew into danger.","You: What comes next?","Yara Sen: A better question. A working receiver. And somebody willing to wait for an answer."},
 {"Bram Holt: I found the repair tag from the last transport. You signed it before we knew the drives would hold.","Admiral Roland Harker: Somebody had to take responsibility.","Bram Holt: You took responsibility for letting us try. Do not take credit for the people who made it work.","Admiral Roland Harker: Is that how it sounded?","Bram Holt: Sometimes. They need a commander who remembers their work, not another order with his name at the bottom.","Admiral Roland Harker: Then bring me their names. I will start there."},
 {"Celia Voss: My old employer kept a column for losses. Fuel, food, wages. People disappeared into the same total.","You: You kept different books?","Celia Voss: I added a second column. Who needed what, and whether they received it.","You: That sounds harder to balance.","Celia Voss: It is. But when it does not balance, I know which question to ask. The credits can wait until somebody has eaten."}
 };
 final int who;int line;InteractionDialogAPI dialog;private Runnable closed;public CrewStoryDialog(int i){who=i;}
 public void setClose(Runnable action){closed=action;}
 static PersonAPI speaker(int i,int line){if(line%2==0)return NamedCrew.officer(i).person;return NamedCrew.CAPTAIN[i]<0?com.fs.starfarer.api.Global.getSector().getPlayerPerson():LegendRecruitment.person(NamedCrew.CAPTAIN[i]);}
 public static void transcript(TooltipMakerAPI t,int i){for(int n=0;n<LINES[i].length;n++){TooltipMakerAPI line=t.beginImageWithText(speaker(i,n).getPortraitSprite(),36);OfficerRow.text(line,LINES[i][n],0);t.addImageWithText(4);}}
 public void init(InteractionDialogAPI d){dialog=d;show();}
 void show(){dialog.getOptionPanel().clearOptions();if(line<LINES[who].length){dialog.getVisualPanel().showPersonInfo(speaker(who,line),true);dialog.getTextPanel().addPara(LINES[who][line]);dialog.getOptionPanel().addOption("Continue","next");dialog.getOptionPanel().addOption("Continue later","leave");}else{NamedCrew.memo().read[who]=true;CrewHistory.conversation(who,true);dialog.getTextPanel().addPara("Conversation recorded in Command Crew > Officer Roster > Service Diary.");dialog.getOptionPanel().addOption("Return to intel","leave");}}
 public void optionSelected(String t,Object id){if("next".equals(id)&&NamedCrew.storyReady(who)){line++;show();}else{dialog.dismiss();if(closed!=null)closed.run();}}
 public void optionMousedOver(String s,Object d){}public void advance(float a){}public void backFromEngagement(EngagementResultAPI r){}public Object getContext(){return null;}public Map<String,MemoryAPI> getMemoryMap(){return null;}
}

