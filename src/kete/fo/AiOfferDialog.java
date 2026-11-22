package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import java.util.Map;
/** Offer to develop the next AI subroutine. Declining leaves it available from Intel > Command Crew. */
public class AiOfferDialog implements InteractionDialogPlugin {
 private final String shipId;private InteractionDialogAPI dialog;
 public AiOfferDialog(String shipId){this.shipId=shipId;}
 public void init(InteractionDialogAPI d){
  dialog=d;FleetMemberAPI m=Plugin.member(shipId);AiSub.Record r=AiSub.find(m);
  if(m==null||r==null){d.getTextPanel().addPara("This AI core is no longer bound to a ship in your fleet.");d.getOptionPanel().addOption("Close","close");return;}
  d.getVisualPanel().showPersonInfo(m.getCaptain(),true);
  int slot=r.subs.size();
  d.getTextPanel().addPara(r.coreName+" on "+m.getShipName()+" has served long enough to develop a new subroutine ("+(slot+1)+" of "+AiSub.MAX_SUBS+").");
  d.getTextPanel().addPara("Cost: "+AiSub.credits(slot)+" credits and 1 "+AiSub.coreName(AiSub.coreCost(slot))+", paid now. Duration: "+AiSub.devDays(slot)+" days. The specialisation is chosen when development completes.");
  d.getTextPanel().addPara("Subroutines belong to this ship and this core type. Removing the core deactivates them and pauses any development; reinstalling a core of the same type reactivates them. Losing the ship destroys them.");
  String lack=AiSub.shortfall(slot);
  if(lack!=null)d.getTextPanel().addPara("You cannot afford this yet. Still needed: "+lack+". You can authorise it later from Intel > Command Crew once you have the resources.",com.fs.starfarer.api.util.Misc.getNegativeHighlightColor());
  d.getOptionPanel().addOption("Authorise development","authorise");
  if(lack!=null){d.getOptionPanel().setEnabled("authorise",false);d.getOptionPanel().setTooltip("authorise","Still needed: "+lack+".");}
  d.getOptionPanel().addOption("Not now","close");
 }
 public void optionSelected(String text,Object id){
  if("authorise".equals(id)){String error=AiSub.authorise(Plugin.member(shipId));if(error!=null){dialog.getTextPanel().addPara(error);dialog.getOptionPanel().clearOptions();dialog.getOptionPanel().addOption("Close","close");Plugin.sync(true);return;}Plugin.sync(true);}
  dialog.dismiss();
 }
 public void optionMousedOver(String text,Object id){}public void advance(float a){}public void backFromEngagement(EngagementResultAPI r){}public Object getContext(){return null;}public Map<String,MemoryAPI> getMemoryMap(){return null;}
}
