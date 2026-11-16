package kete.fo;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.graphics.SpriteAPI;
import java.awt.Color;
import java.util.Locale;

/** White-on-transparent glyphs from graphics/notablecrews/icons, tinted at draw time. */
public final class Icons {
 private Icons(){}
 public static SpriteAPI dept(Department d){return get("dept_"+d.name().toLowerCase(Locale.ROOT));}
 public static SpriteAPI role(Role r){return get("role_"+r.name().toLowerCase(Locale.ROOT));}
 private static SpriteAPI get(String name){try{SpriteAPI s=Global.getSettings().getSprite("kete_icons","kete_ic_"+name);return s!=null&&s.getWidth()>1?s:null;}catch(Throwable t){return null;}}
 /** Draw the sprite centred on (cx,cy), size px square, in colour c. */
 public static void draw(SpriteAPI s,float cx,float cy,float size,Color c,float alpha){
  if(s==null)return;s.setSize(size,size);s.setColor(c);s.setAlphaMult(alpha);s.renderAtCenter(cx,cy);
 }
}
