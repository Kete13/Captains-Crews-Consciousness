package kete.fo;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.graphics.SpriteAPI;
import java.awt.Color;
import java.util.List;
/** Refit mosaic of the actual assigned portraits, up to all six Command Crew. */
public final class GroupPortrait {
 private GroupPortrait(){}
 public static float[][] layout(int count,float size){
  int n=Math.max(0,Math.min(6,count));float[][] cells=new float[n][3];if(n==1){cells[0]=new float[]{0,0,size};return cells;}
  if(n>4){
   float gap=2,tile=(size-2*gap)/3,gridHeight=2*tile+gap;
   for(int i=0;i<n;i++){int row=i/3,column=i%3,inRow=Math.min(3,n-row*3);float rowWidth=inRow*tile+(inRow-1)*gap;
    cells[i]=new float[]{(size-rowWidth)/2+column*(tile+gap),(size-gridHeight)/2+(1-row)*(tile+gap),tile};
   }
   return cells;
  }
  float gap=2,tile=(size-gap)/2;
  for(int i=0;i<n;i++){float x=(i%2)*(tile+gap),y=(i<2?tile+gap:0);if(n==2)y=(size-tile)/2;if(n==3&&i==2)x=(size-tile)/2;cells[i]=new float[]{x,y,tile};}return cells;
 }
 public static void draw(List<Plugin.Officer> officers,float x,float y,float size,float alpha){
  float[][] cells=layout(officers.size(),size);for(int i=0;i<cells.length;i++)drawSprite(officers.get(i).person.getPortraitSprite(),x+cells[i][0],y+cells[i][1],cells[i][2],alpha);
 }
 public static void drawSprite(String path,float x,float y,float size,float alpha){
  SpriteAPI sprite=Global.getSettings().getSprite(path);float width=sprite.getWidth(),height=sprite.getHeight(),oldAlpha=sprite.getAlphaMult(),angle=sprite.getAngle();Color color=sprite.getColor();try{sprite.setSize(size,size);sprite.setColor(Color.WHITE);sprite.setAngle(0);sprite.setAlphaMult(alpha);sprite.render(x,y);}finally{sprite.setSize(width,height);sprite.setColor(color);sprite.setAngle(angle);sprite.setAlphaMult(oldAlpha);}
 }
}
