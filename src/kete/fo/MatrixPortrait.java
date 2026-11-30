package kete.fo;

import com.fs.starfarer.api.Global;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.*;
import javax.imageio.ImageIO;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/**
 * Draws an AI personality's portrait inside the opal of a Neural Network Matrix icon (issue #158).
 *
 * <p>The portrait is baked once per portrait and tint into a texture: it is drained of most of its own colour, multiplied by the
 * core's tint, and faded at its own edges so it has no hard cut. It is drawn with a screen blend into a four-corner window that
 * follows the tilt of the opal, and the icon's front overlay (frame and glass glare) is drawn over it by the caller.
 */
public final class MatrixPortrait {
 private MatrixPortrait(){}
 /** The opal's window, as fractions of the icon (x from the left, y from the top): top left, top right, bottom right, bottom left. */
 static final float[] WINDOW={421/1254f,100/1254f+0.03f, 1035/1254f,190/1254f+0.03f, 958/1254f,948/1254f+0.03f, 125/1254f,885/1254f+0.03f};
 /** How much of the portrait's own colour is removed, and how strongly it is blended. */
 static final float MONO=0.75f,STRENGTH=0.95f;
 static final int GRID=8,MAX_TEXTURES=128;

 // ---- pure maths (tested) ------------------------------------------------------------------------
 /** Window corners in screen coordinates (y up) for an icon whose lower left corner is at x,y: tl, tr, br, bl as x,y pairs. */
 public static float[] corners(float x,float y,float w,float h){
  float[] c=new float[8];
  for(int i=0;i<4;i++){c[i*2]=x+WINDOW[i*2]*w;c[i*2+1]=y+(1f-WINDOW[i*2+1])*h;}
  return c;
 }
 static float smooth(float t){t=Math.max(0f,Math.min(1f,t));return t*t*(3f-2f*t);}
 /** Fade of the portrait's own edges: u across from the left, v down from the top, both 0 to 1. */
 public static float fade(float u,float v){return smooth(u/0.14f)*smooth((1f-u)/0.14f)*smooth(v/0.06f)*smooth((1f-v)/0.42f);}
 /** Bakes ARGB portrait pixels into premultiplied RGBA bytes for the screen blend: the drained, tinted colour times its fade. */
 public static byte[] bake(int[] argb,int w,int h,float[] tint){
  byte[] out=new byte[w*h*4];
  for(int j=0;j<h;j++)for(int i=0;i<w;i++){
   int p=argb[j*w+i];float a=((p>>>24)&255)/255f*fade((i+0.5f)/w,(j+0.5f)/h)*STRENGTH;
   float r=((p>>16)&255)/255f,g=((p>>8)&255)/255f,b=(p&255)/255f,gray=(r+g+b)/3f;
   float[] c={(1f-MONO)*r+MONO*gray,(1f-MONO)*g+MONO*gray,(1f-MONO)*b+MONO*gray};
   int o=(j*w+i)*4;
   for(int k=0;k<3;k++)out[o+k]=(byte)Math.round(Math.max(0f,Math.min(1f,c[k]*tint[k]*tint[3]))*a*255f);
   out[o+3]=(byte)255;
  }
  return out;
 }

 // ---- textures and drawing (game only) -----------------------------------------------------------
 static final Map<String,Integer> textures=new HashMap<String,Integer>();
 static final Set<String> failed=new HashSet<String>();
 static boolean reported;

 /** The baked texture for this portrait and tint, made on first use; 0 when it cannot be made. */
 public static int texture(String portrait,float[] tint){
  String key=portrait+"|"+Math.round(tint[0]*255)+","+Math.round(tint[1]*255)+","+Math.round(tint[2]*255)+","+Math.round(tint[3]*100);
  Integer have=textures.get(key);if(have!=null)return have;
  if(failed.contains(key))return 0;
  try{
   BufferedImage img;InputStream in=Global.getSettings().openStream(portrait);try{img=ImageIO.read(in);}finally{in.close();}
   int w=img.getWidth(),h=img.getHeight();int[] argb=img.getRGB(0,0,w,h,null,0,w);
   byte[] data=bake(argb,w,h,tint);
   if(textures.size()>=MAX_TEXTURES){for(int id:textures.values())GL11.glDeleteTextures(id);textures.clear();}
   ByteBuffer buf=BufferUtils.createByteBuffer(data.length);buf.put(data);buf.flip();
   int id=GL11.glGenTextures();GL11.glBindTexture(GL11.GL_TEXTURE_2D,id);
   GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_LINEAR);GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_LINEAR);
   GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_S,GL12.GL_CLAMP_TO_EDGE);GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_T,GL12.GL_CLAMP_TO_EDGE);
   GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA8,w,h,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,buf);
   textures.put(key,id);return id;
  }catch(Throwable t){failed.add(key);fail(t);return 0;}
 }
 /** Logs the first failure only; the matrix then simply shows its plain icon. */
 public static void fail(Throwable t){
  if(reported)return;reported=true;
  try{Global.getLogger(MatrixPortrait.class).warn("Neural Network Matrix portrait could not be drawn; showing the plain icon.",t);}catch(Throwable ignored){}
 }
 /** Draws the baked texture into the opal's window with a screen blend. */
 public static void draw(float x,float y,float w,float h,float alphaMult,int texture){
  float[] c=corners(x,y,w,h);
  GL11.glPushAttrib(GL11.GL_ENABLE_BIT|GL11.GL_COLOR_BUFFER_BIT|GL11.GL_CURRENT_BIT|GL11.GL_TEXTURE_BIT);
  try{
   GL11.glEnable(GL11.GL_TEXTURE_2D);GL11.glBindTexture(GL11.GL_TEXTURE_2D,texture);
   GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_ONE,GL11.GL_ONE_MINUS_SRC_COLOR);
   GL11.glColor4f(alphaMult,alphaMult,alphaMult,1f);
   GL11.glBegin(GL11.GL_QUADS);
   for(int j=0;j<GRID;j++)for(int i=0;i<GRID;i++){
    vertex(c,i/(float)GRID,j/(float)GRID);vertex(c,(i+1)/(float)GRID,j/(float)GRID);
    vertex(c,(i+1)/(float)GRID,(j+1)/(float)GRID);vertex(c,i/(float)GRID,(j+1)/(float)GRID);
   }
   GL11.glEnd();
  }finally{GL11.glPopAttrib();}
 }
 /** One grid vertex: u across, v down, bilinear between the four corners. */
 static void vertex(float[] c,float u,float v){
  float topX=c[0]+(c[2]-c[0])*u,topY=c[1]+(c[3]-c[1])*u,botX=c[6]+(c[4]-c[6])*u,botY=c[7]+(c[5]-c[7])*u;
  GL11.glTexCoord2f(u,v);GL11.glVertex2f(topX+(botX-topX)*v,topY+(botY-topY)*v);
 }
}
