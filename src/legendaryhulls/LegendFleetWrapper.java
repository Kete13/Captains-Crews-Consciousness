package legendaryhulls;
import kete.fo.Safe;
import java.util.Map;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;
public class LegendFleetWrapper implements InteractionDialogPlugin {
 private final InteractionDialogPlugin original;private final int index;private InteractionDialogAPI dialog;
 public LegendFleetWrapper(InteractionDialogPlugin p,int i){original=p;index=i;}
 public void bind(InteractionDialogAPI d){dialog=d;add();}
 private void add(){if(!dialog.getOptionPanel().hasOption("lh_speak"))dialog.getOptionPanel().addOption("Speak with "+CaptainRoster.NAMES[index],"lh_speak");}
 public void init(InteractionDialogAPI d){bind(d);}
 public void optionSelected(String t,Object data){if(!"lh_speak".equals(data)){original.optionSelected(t,data);return;}
  LegendDialog talk=new LegendDialog(index,false);// Re-initialising the original encounter after the talk replayed it, so the "Speak with" option came back for ever: end the encounter instead.
  talk.setClose(new Runnable(){public void run(){dialog.dismiss();}});dialog.setPlugin(talk);talk.init(dialog);
 }
 public void advance(float a){
 try{original.advance(a);
 }catch(Throwable lhFail){Safe.fail("LegendFleetWrapper.advance:15",lhFail);}
}public void optionMousedOver(String t,Object d){original.optionMousedOver(t,d);}public void backFromEngagement(EngagementResultAPI r){original.backFromEngagement(r);}public Object getContext(){return original.getContext();}public Map<String,MemoryAPI> getMemoryMap(){return original.getMemoryMap();}
}
