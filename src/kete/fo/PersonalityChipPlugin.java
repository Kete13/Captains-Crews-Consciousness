package kete.fo;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CargoStackAPI;
import com.fs.starfarer.api.graphics.SpriteAPI;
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
 /**
  * Draws the personality's portrait inside the opal (issue #158): the portrait, baked in its core's tint, goes into the opal's
  * window, then the icon's front overlay (frame and glass glare) goes over it. Never throws: on any failure, or for an item
  * with no portrait, the plain opal icon stays.
  */
 public void render(float x,float y,float w,float h,float alphaMult,float glowMult,SpecialItemRendererAPI renderer){
  super.render(x,y,w,h,alphaMult,glowMult,renderer);
  try{
   String portrait=info==null?"":info.optString("portrait","");
   if(portrait.isEmpty())return;
   int texture=MatrixPortrait.texture(portrait,MatrixTint.forCore(info.optString("core","")));
   if(texture==0)return;
   // The game draws the icon at its own size, centred in the slot: line up with that, not with the slot.
   float[] box=MatrixPortrait.iconBox(x,y,w,h,iconSize());
   MatrixPortrait.draw(box[0],box[1],box[2],box[3],alphaMult,texture);
   SpriteAPI front=Global.getSettings().getSprite("kete_icons","kete_matrix_front");
   if(front!=null){front.setSize(box[2],box[3]);front.setAlphaMult(alphaMult);front.render(box[0],box[1]);}
  }catch(Throwable t){MatrixPortrait.fail(t);}
 }
 /** The icon's own size in pixels, or null if it cannot be read. */
 static float[] iconSize(){try{SpriteAPI i=Global.getSettings().getSprite("kete_icons","kete_personality_chip");if(i!=null&&i.getWidth()>0&&i.getHeight()>0)return new float[]{i.getWidth(),i.getHeight()};}catch(Throwable t){}return null;}
 public boolean hasRightClickAction(){return true;}
 /** The matrix is used up only when its personality is added; a refused one (a portrait already on the roster) stays in cargo to be sold.
  * The game may ask before or after the click runs, so both are answered: a matrix that would be accepted, or one just absorbed. */
 boolean absorbed;
 public boolean shouldRemoveOnRightClickAction(){return absorbed||(info!=null&&AiRecovery.refusal(info.toString())==null);}
 public void performRightClickAction(){
  String error=info==null?"This matrix is unreadable.":AiRecovery.absorb(info.toString());
  absorbed=error==null;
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

