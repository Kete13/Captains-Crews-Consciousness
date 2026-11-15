package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;
import java.util.Map;
public class PromotionDialog implements InteractionDialogPlugin {
 private final Plugin.Officer officer;private InteractionDialogAPI dialog;
 public PromotionDialog(Plugin.Officer o){officer=o;}
 public void init(InteractionDialogAPI d){dialog=d;d.getVisualPanel().showPersonInfo(officer.person,true);d.getTextPanel().addPara(officer.story);d.getTextPanel().addPara("Traits: "+Trait.describe(officer));if(!Affinity.backgroundLine(officer).isEmpty())d.getTextPanel().addPara(Affinity.backgroundLine(officer));if(!Affinity.trainingLine(officer).isEmpty())d.getTextPanel().addPara(Affinity.trainingLine(officer));d.getTextPanel().addPara(officer.role.title+": "+officer.role.bonus+". Salary: "+(int)Plugin.salary+" credits/month.");if(!Affinity.conditionLine(officer).isEmpty())d.getTextPanel().addPara(Affinity.conditionLine(officer));d.getOptionPanel().addOption("Promote to first officer and add to your roster", "accept");d.getOptionPanel().addOption("Review later in Intel > First officers", "later");d.getOptionPanel().addOption("Decline the recommendation", "decline");}
 public void optionSelected(String text,Object id){if("accept".equals(id))Plugin.recruit(officer,Plugin.state().promotions);if("decline".equals(id))Plugin.state().promotions.remove(officer);dialog.dismiss();}
 public void optionMousedOver(String text,Object id){}public void advance(float a){}public void backFromEngagement(EngagementResultAPI r){}public Object getContext(){return null;}public Map<String,MemoryAPI> getMemoryMap(){return null;}
}
