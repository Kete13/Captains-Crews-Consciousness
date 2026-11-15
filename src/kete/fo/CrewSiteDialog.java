package kete.fo;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;
public class CrewSiteDialog implements InteractionDialogPlugin {
 private InteractionDialogAPI dialog;
 public void init(InteractionDialogAPI d){dialog=d;d.getVisualPanel().showPersonInfo(NamedCrew.create(2).person,true);d.getTextPanel().addPara("Yara Sen: The habitat is empty, but the archive recorder has its own battery. Give me a quiet channel and I can bring it back without waking the damaged grid.");d.getOptionPanel().clearOptions();if(NamedCrew.memo().phase[2]==1&&d.getInteractionTarget()==NamedCrew.memo().yaraSite)d.getOptionPanel().addOption("Help Yara restore the isolated recorder","restore");d.getOptionPanel().addOption("Leave the outpost undisturbed","leave");}
 public void optionSelected(String t,Object id){if("restore".equals(id)&&NamedCrew.memo().phase[2]==1&&dialog.getInteractionTarget()==NamedCrew.memo().yaraSite){NamedCrew.join(2);dialog.getTextPanel().addPara("The recorder returns a complete copy. Yara disconnects it before the station's failing grid can draw on its battery.");dialog.getTextPanel().addPara("Yara Sen: We saved the observations. We did not have to make another ruin to do it. I think I could work with your fleet.");dialog.getOptionPanel().clearOptions();dialog.getOptionPanel().addOption("Welcome Yara aboard","leave");}else dialog.dismiss();}
 public void optionMousedOver(String s,Object d){}public void advance(float a){}public void backFromEngagement(EngagementResultAPI r){}public Object getContext(){return null;}public Map<String,MemoryAPI> getMemoryMap(){return null;}
}
