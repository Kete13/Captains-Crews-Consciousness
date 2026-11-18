package kete.fo;
import java.util.*;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.graphics.SpriteAPI;

/** Refit mosaics must draw every assigned officer, including the fifth and sixth. */
public class GroupPortraitTests extends BridgeCrewTests {
 public static void main(String[] args){init();
  for(float size:new float[]{40,80,120})for(int count=0;count<=6;count++){
   float[][] cells=GroupPortrait.layout(count,size);ok(cells.length==count,"one cell per officer");
   for(int i=0;i<cells.length;i++){float[] a=cells[i];
    ok(a[0]>=0&&a[1]>=0&&a[2]>0&&a[0]+a[2]<=size+.001f&&a[1]+a[2]<=size+.001f,"portrait remains inside box");
    for(int j=0;j<i;j++){float[] b=cells[j];ok(a[0]+a[2]<=b[0]||b[0]+b[2]<=a[0]||a[1]+a[2]<=b[1]||b[1]+b[2]<=a[1],"portraits do not overlap");}
   }
  }
  List<String> drawn=new ArrayList<String>();
  Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->{if(!n.equals("getSprite"))return null;final String path=(String)a[0];return proxy(SpriteAPI.class,(method,result,values)->{
   if(method.equals("getWidth")||method.equals("getHeight"))return 256f;if(method.equals("getAlphaMult"))return 1f;if(method.equals("getAngle"))return 0f;if(method.equals("getColor"))return java.awt.Color.WHITE;if(method.equals("render"))drawn.add(path);return null;
  });}));
  List<Plugin.Officer> crew=new ArrayList<Plugin.Officer>();for(int count=1;count<=6;count++){
   Plugin.Officer officer=officer(Role.GUNNERY);officer.person.setPortraitSprite("officer_"+count);crew.add(officer);drawn.clear();GroupPortrait.draw(crew,0,0,80,1);
   ok(drawn.size()==count,"draws all assigned officers");for(int i=0;i<count;i++)ok(drawn.get(i).equals("officer_"+(i+1)),"draws actual portraits in roster order");
  }
  System.out.println("PASS: "+checks+" portrait geometry and all-six render checks");
 }
}
