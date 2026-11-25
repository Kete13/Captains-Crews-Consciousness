package kete.fo;

import java.util.ArrayList;
import java.util.List;

/** Geometry for keeping sweeps clear of hazards such as event horizons: the points to test along a straight run. Pure arithmetic, no game calls. */
public final class FleetHazard {
 private FleetHazard(){}
 /** Distance between test points along a run, in game units. */
 public static final float STEP=400f;
 /** Points from the start to the end of a straight run, both included, at most STEP apart. */
 public static List<float[]> along(float x0,float y0,float x1,float y1){
  List<float[]> out=new ArrayList<float[]>();
  float dx=x1-x0,dy=y1-y0,len=(float)Math.sqrt(dx*dx+dy*dy);
  int n=Math.max(1,(int)Math.ceil(len/STEP));
  for(int i=0;i<=n;i++){float f=(float)i/n;out.add(new float[]{x0+dx*f,y0+dy*f});}
  return out;
 }
}
