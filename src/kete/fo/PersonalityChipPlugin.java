package kete.fo;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CargoStackAPI;
import com.fs.starfarer.api.graphics.SpriteAPI;
import org.lwjgl.opengl.GL11;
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
 /** The badge: a square two fifths of the icon wide, in the bottom right corner with a small inset. Returns {x, y, size}. */
 public static float[] badge(float x,float y,float w,float h){
  float size=Math.min(w,h)*2f/5f,inset=Math.max(1f,Math.min(w,h)/40f);
  return new float[]{x+w-size-inset,y+inset,size};
 }
 /** Draws the personality's portrait in the icon's bottom right corner with a thin border. Never throws: an item with no portrait keeps its plain icon. */
 public void render(float x,float y,float w,float h,float alphaMult,float glowMult,SpecialItemRendererAPI renderer){
  super.render(x,y,w,h,alphaMult,glowMult,renderer);
  try{
   String portrait=info==null?"":info.optString("portrait","");
   if(portrait.isEmpty()||!AiVariety.ensureTexture(portrait))return;
   SpriteAPI sprite=Global.getSettings().getSprite(portrait);if(sprite==null)return;
   float[] b=badge(x,y,w,h);
   sprite.setSize(b[2],b[2]);sprite.setAlphaMult(alphaMult);sprite.render(b[0],b[1]);
   GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glColor4f(.78f,.88f,.98f,alphaMult);GL11.glLineWidth(1f);
   GL11.glBegin(GL11.GL_LINE_LOOP);
   GL11.glVertex2f(b[0],b[1]);GL11.glVertex2f(b[0]+b[2],b[1]);GL11.glVertex2f(b[0]+b[2],b[1]+b[2]);GL11.glVertex2f(b[0],b[1]+b[2]);
   GL11.glEnd();GL11.glEnable(GL11.GL_TEXTURE_2D);GL11.glColor4f(1f,1f,1f,1f);
  }catch(Throwable t){/* no portrait badge */}
 }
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

