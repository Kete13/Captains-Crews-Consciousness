package kete.fo;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CargoStackAPI;
import com.fs.starfarer.api.campaign.CargoTransferHandlerAPI;
import com.fs.starfarer.api.campaign.impl.items.BaseSpecialItemPlugin;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;
import org.json.JSONObject;

/** The Neural Network Matrix cargo item (issue #79). Right-click adds its personality to the roster and uses the matrix up. */
public class PersonalityChipPlugin extends BaseSpecialItemPlugin{
 private JSONObject info;
 public void init(CargoStackAPI stack){
  super.init(stack);
  try{info=AiRecovery.parse(stack.getSpecialDataIfSpecial().getData());}catch(Throwable t){info=null;}
 }
 public String getName(){return info==null?"Neural Network Matrix":"Neural Network Matrix: "+info.optString("name","unknown");}
 public boolean hasRightClickAction(){return true;}
 public boolean shouldRemoveOnRightClickAction(){return true;}
 public void performRightClickAction(){
  String error=info==null?"This matrix is unreadable.":AiRecovery.absorb(info.toString());
  if(error!=null)AiSub.tell("AI Personality: "+error);
 }
 public void createTooltip(TooltipMakerAPI t,boolean expanded,CargoTransferHandlerAPI transfer,Object stackSource){
  t.addTitle(getName());
  if(info!=null){
   String portrait=info.optString("portrait","");
   if(!portrait.isEmpty()){try{AiVariety.ensureTexture(portrait);t.addImage(portrait,96,96,6);}catch(RuntimeException unloadable){/* no portrait: text only */}}
   t.addPara("Core type: "+AiSub.coreName(info.optString("core"))+(info.optString("temp").isEmpty()?"":"  |  Temperament: "+info.optString("temp")),6);
  }
  t.addPara("A copy of a defeated AI captain's personality. Right-click to add it to your roster, then invoke it on a compatible core. It carries no core and no subroutines.",Misc.getGrayColor(),6);
 }
}

