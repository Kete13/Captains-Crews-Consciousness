package kete.fo;

import java.awt.Color;
import java.util.*;
import org.lwjgl.opengl.GL11;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.graphics.SpriteAPI;

/**
 * One visual mapping for AI subroutines, shared by Intel, Refit, the Fleet screen and combat (issue #48).
 * Each specialisation has a distinct angular silhouette that no Command Crew department shape shares, so AI
 * marks are never mistaken for human crew. Silhouettes are drawn in code, like the department pips; a
 * specialisation icon sprite ({@code kete_ic_ai_<id>} in the {@code kete_icons} category) is used where one has
 * been registered, and the silhouette otherwise.
 */
public final class AiIcons {
 private AiIcons(){}
 public static final Color ACTIVE=new Color(90,235,255),INACTIVE=new Color(120,135,140);

 /** Unit-radius outlines, in specialisation order: octagon, slant, bracket, wing, hourglass, steps, sweep, bolt. */
 public static float[] shape(AiSub.Spec spec){switch(spec){
  case TACTICAL:return new float[]{-.4f,1,.4f,1,1,.4f,1,-.4f,.4f,-1,-.4f,-1,-1,-.4f,-1,.4f};
  case NAVIGATION:return new float[]{-.4f,1,1,1,.4f,-1,-1,-1};
  case REPAIR:return new float[]{1,1,-1,1,-1,-1,1,-1,1,-.4f,-.3f,-.4f,-.3f,.4f,1,.4f};
  case FIGHTERS:return new float[]{0,1,1,-1,.4f,-.5f,0,-1,-.4f,-.5f,-1,-1};
  case PHASE:return new float[]{-1,1,1,1,0,0,1,-1,-1,-1,0,0};
  case RESOURCE:return new float[]{-1,-1,1,-1,1,-.3f,.55f,-.3f,.55f,.3f,.2f,.3f,.2f,1,-.2f,1,-.2f,.3f,-.55f,.3f,-.55f,-.3f,-1,-.3f};
  case SENSORS:return new float[]{-1,-1,-1,1,-.235f,.848f,.414f,.414f,.848f,-.235f,1,-1};
  default:return new float[]{.2f,1,-.7f,-.1f,-.05f,-.1f,-.2f,-1,.7f,.1f,.05f,.1f};
 }}
 /** Shapes must stay unique, and none may equal a department shape. Used by tests. */
 public static boolean distinct(){Set<String> seen=new HashSet<String>();for(AiSub.Spec s:AiSub.Spec.values())if(!seen.add(Arrays.toString(shape(s))))return false;
  for(Department d:Department.values())if(!seen.add(Arrays.toString(CombatCrewPips.shape(d))))return false;return true;}

 private static final Map<AiSub.Spec,Boolean> hasSprite=new EnumMap<AiSub.Spec,Boolean>(AiSub.Spec.class);
 /** Registered icon sprite for the specialisation, or null so the silhouette is used. Looked up once. */
 public static SpriteAPI sprite(AiSub.Spec spec){
  Boolean known=hasSprite.get(spec);if(known!=null&&!known)return null;
  try{SpriteAPI s=Global.getSettings().getSprite("kete_icons","kete_ic_ai_"+spec.id());boolean real=s!=null&&s.getWidth()>1;hasSprite.put(spec,real);return real?s:null;}catch(Throwable absent){hasSprite.put(spec,false);return null;}
 }

 /** Path of the approved 64x64 specialisation icon, registered as kete_ic_ai_<id>. */
 public static String iconPath(AiSub.Spec spec){return "graphics/notablecrews/icons/ai_"+spec.id()+".png";}
 /** Specialisation glyph: the registered icon tinted to the colour when present, otherwise the outline pip. Textures are left disabled. */
 public static void glyph(AiSub.Spec spec,float cx,float cy,float size,Color color,float alpha){
  SpriteAPI s=sprite(spec);
  if(s!=null){GL11.glEnable(GL11.GL_TEXTURE_2D);s.setSize(size,size);s.setColor(color);s.setAlphaMult(alpha);s.renderAtCenter(cx,cy);GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glEnable(GL11.GL_BLEND);return;}
  pip(spec,cx,cy,size*.5f,color,alpha);
 }

 static void outline(float[] shape,float x,float y,float radius){GL11.glBegin(GL11.GL_LINE_LOOP);for(int i=0;i<shape.length;i+=2)GL11.glVertex2f(x+shape[i]*radius,y+shape[i+1]*radius);GL11.glEnd();}
 static void colour(Color c,float alpha){GL11.glColor4f(c.getRed()/255f,c.getGreen()/255f,c.getBlue()/255f,alpha);}

 /** Outline pip with a dark halo. The caller has disabled textures and enabled blending. */
 public static void pip(AiSub.Spec spec,float x,float y,float radius,Color color,float alpha){
  float[] polygon=shape(spec);GL11.glLineWidth(3f);GL11.glColor4f(0,0,0,.5f*alpha);outline(polygon,x,y,radius);GL11.glLineWidth(1.25f);colour(color,alpha);outline(polygon,x,y,radius);
 }
 /** An empty subroutine slot: a small, dim, hollow square. */
 public static void emptySlot(float x,float y,float radius,Color color,float alpha){
  float[] square={-1,-1,1,-1,1,1,-1,1};GL11.glLineWidth(1f);colour(color,alpha*.45f);outline(square,x,y,radius*.8f);
 }
 /** A row of slots: a pip per developed subroutine, then empty slots up to {@code slots}. Self-contained GL state. */
 public static void row(List<AiSub.Spec> specs,int slots,float x,float y,float radius,float spacing,Color color,float alpha){
  GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
  try{
   GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);
   for(int i=0;i<slots;i++){float cx=x+i*spacing;if(i<specs.size())pip(specs.get(i),cx,y,radius,color,alpha);else emptySlot(cx,y,radius,color,alpha);}
  }finally{GL11.glPopAttrib();}
 }
 /** Portrait sprite scaled into a square, state preserved. A null or unloadable path draws nothing and returns false. */
 public static boolean portrait(String path,float x,float y,float size,float alpha,Color tint){
  SpriteAPI sprite=AiPortraits.sprite(path);if(sprite==null)return false;
  float w=sprite.getWidth(),h=sprite.getHeight(),a=sprite.getAlphaMult(),angle=sprite.getAngle();Color old=sprite.getColor();
  GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
  try{GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);sprite.setSize(size,size);sprite.setAngle(0);sprite.setColor(tint==null?Color.WHITE:tint);sprite.setAlphaMult(alpha);sprite.render(x,y);}
  finally{sprite.setSize(w,h);sprite.setAngle(angle);sprite.setColor(old);sprite.setAlphaMult(a);GL11.glPopAttrib();}
  return true;
 }
}
