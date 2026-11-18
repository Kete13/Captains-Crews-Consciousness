package kete.fo;
import java.util.*;
import org.json.*;
import org.lwjgl.input.Keyboard;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;

/** Resumable on-site conversation; stale callbacks cannot finish a newer objective. */
public class DossierQuestDialog implements InteractionDialogPlugin {
 final String who;InteractionDialogAPI dialog;SectorEntityToken site;int stage;String message="";
 public DossierQuestDialog(String who){this.who=who;}
 public void init(InteractionDialogAPI dialog){this.dialog=dialog;site=dialog.getInteractionTarget();stage=DossierCrew.record(who).questStage;show();}
 boolean current(){DossierCrew.Record r=DossierCrew.record(who);return r.quest!=null&&r.site==site&&site!=null&&!site.isExpired()&&r.questStage==stage;}
 void show(){dialog.getOptionPanel().clearOptions();if(!message.isEmpty())dialog.getTextPanel().addPara(message);if(current()){DossierCrew.Record r=DossierCrew.record(who);JSONObject step=DossierQuests.step(who);JSONArray lines=step.optJSONArray("lines");if(r.questLine<lines.length()){String line=lines.optString(r.questLine);com.fs.starfarer.api.characters.PersonAPI speaker=DossierStoryDialog.speaker(who,line);dialog.getVisualPanel().showPersonInfo(speaker,true);dialog.getTextPanel().addPara(line);dialog.getOptionPanel().addOption("Continue","next");}else{dialog.getTextPanel().addPara(step.optString("objective"));dialog.getOptionPanel().addOption("Complete this objective - "+step.optInt("supplies",0)+" supplies","complete");}}else dialog.getTextPanel().addPara("This objective has moved or is complete. Check its personal expedition entry in Command Crew.");dialog.getOptionPanel().addOption("Leave / continue later","leave");dialog.getOptionPanel().setShortcut("leave",Keyboard.KEY_ESCAPE,false,false,false,true);}
 public void optionSelected(String label,Object value){String id=String.valueOf(value);if(id.equals("leave")){dialog.dismiss();return;}if(!current()){show();return;}if(id.equals("next")){DossierCrew.Record r=DossierCrew.record(who);JSONArray lines=DossierQuests.step(who).optJSONArray("lines");if(r.questLine<lines.length())r.questLine++;}else if(id.equals("complete")){message=DossierQuests.complete(who,site)?"Objective completed; your diary and mission coordinates have been updated.":"The objective cannot be completed yet. Check supplies and finish the conversation. No resources were spent.";}show();}
 public void optionMousedOver(String s,Object o){}public void advance(float a){}public void backFromEngagement(EngagementResultAPI r){}public Object getContext(){return null;}public Map<String,MemoryAPI> getMemoryMap(){return null;}
}
