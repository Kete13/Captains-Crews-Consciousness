package kete.fo;

import java.awt.Color;
import java.util.*;
import org.lwjgl.opengl.GL11;
import com.fs.starfarer.api.combat.*;

/** Small screen-sized department marks; colour denotes allegiance, never specialisation. */
public final class CombatCrewPips {
 static final float SIZE=8f,SPACING=12f;
 private CombatCrewPips(){}
 static Color sideColor(int owner,boolean ally){
  return owner==0?(ally?new Color(255,225,70):new Color(115,255,65)):new Color(255,75,75);
 }
 static boolean visible(CombatEngineAPI engine,ShipAPI ship,ViewportAPI view){
  if(engine==null||ship==null||view==null||!engine.isUIShowingHUD()||engine.isUIShowingDialog()||!engine.isEntityInPlay(ship)||!ship.isAlive()||ship.isHulk()||ship.isFighter()||ship.isStationModule()||ship.getFleetMember()==null||ship.getOwner()<0||ship.getOwner()>1)return false;
  FogOfWarAPI fog=engine.getFogOfWar(0);
  return fog!=null&&fog.isVisible(ship)&&view.isNearViewport(ship.getLocation(),ship.getCollisionRadius()+50);
 }
 static List<Department> departments(List<Plugin.Officer> crew){
  EnumSet<Department> result=EnumSet.noneOf(Department.class);
  for(Plugin.Officer officer:crew)if(officer!=null&&officer.role!=null)result.add(Department.of(officer.role));
  return new ArrayList<Department>(result);
 }
 /** Unit-radius outlines, in department order: triangle, square, diamond, chevron, hexagon, cross. */
 static float[] shape(Department department){switch(department){
  case COMMAND:return new float[]{0,1,-1,-1,1,-1};
  case ENGINEERING:return new float[]{-1,-1,1,-1,1,1,-1,1};
  case SCIENCE:return new float[]{0,1,1,0,0,-1,-1,0};
  case NAVIGATION:return new float[]{0,1,1,-1,0,-.25f,-1,-1};
  case OPERATIONS:return new float[]{-.5f,1,.5f,1,1,0,.5f,-1,-.5f,-1,-1,0};
  default:return new float[]{-.35f,1,.35f,1,.35f,.35f,1,.35f,1,-.35f,.35f,-.35f,.35f,-1,-.35f,-1,-.35f,-.35f,-1,-.35f,-1,.35f,-.35f,.35f};
 }}
 static void outline(float[] shape,float x,float y,float radius){
  GL11.glBegin(GL11.GL_LINE_LOOP);for(int i=0;i<shape.length;i+=2)GL11.glVertex2f(x+shape[i]*radius,y+shape[i+1]*radius);GL11.glEnd();
 }
 static void draw(CombatEngineAPI engine,ShipAPI ship,ViewportAPI view,List<Plugin.Officer> crew){
  List<Department> marks=departments(crew);if(marks.isEmpty())return;
  float x=view.convertWorldXtoScreenX(ship.getLocation().x)-(marks.size()-1)*SPACING/2f;
  float y=view.convertWorldYtoScreenY(ship.getLocation().y)+view.convertWorldHeightToScreenHeight(ship.getCollisionRadius())+12;
  Color color=sideColor(ship.getOwner(),ship.isAlly());
  GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
  try{
   GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);
   for(Department department:marks){float[] polygon=shape(department);
    GL11.glLineWidth(3f);GL11.glColor4f(0,0,0,.85f);outline(polygon,x,y,SIZE/2);
    GL11.glLineWidth(1.25f);GL11.glColor4f(color.getRed()/255f,color.getGreen()/255f,color.getBlue()/255f,.95f);outline(polygon,x,y,SIZE/2);
    x+=SPACING;
   }
  }finally{GL11.glPopAttrib();}
 }
}
