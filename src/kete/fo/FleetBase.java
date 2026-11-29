package kete.fo;

import java.util.*;

/**
 * Autonomous fleets (issues #83 and #88): the arithmetic of a fleet's cut. Pure, no game access.
 *
 * <p>When an autonomous fleet docks at its base it unloads what it hauled. The fleet keeps a share of the haul's value as credits
 * (its purse, which pays for its own supplies and repairs); everything else goes into the base's storage for the player. The cut is taken in
 * whole units, cheapest first, and never exceeds the agreed share of the haul's value, so rounding always favours the player.
 */
public final class FleetBase{
 private FleetBase(){}
 /** Shares the player may choose from. */
 public static final float[] CUTS={.10f,.25f,.40f,.50f};
 public static final float DEFAULT_CUT=.50f;
 /** One kind of item in a haul: how many, and what one is worth. */
 public static final class Row{
  public final String key;public final float qty,unit;
  public Row(String key,float qty,float unit){this.key=key;this.qty=qty;this.unit=unit;}
 }
 /** How many whole units of one kind the fleet keeps as its cut. */
 public static final class Take{
  public final String key;public final int units;public final float credits;
  Take(String key,int units,float credits){this.key=key;this.units=units;this.credits=credits;}
 }
 public static float value(List<Row> haul){float v=0;if(haul!=null)for(Row r:haul)if(r.qty>0&&r.unit>0)v+=r.qty*r.unit;return v;}
 /** The nearest allowed share to the one asked for (an unknown value falls back to the default). */
 public static float clampCut(float cut){
  for(float c:CUTS)if(Math.abs(c-cut)<1e-4f)return c;
  return FleetSettings.defaultCut();
 }
 /** The next share in the list, wrapping round. */
 public static float nextCut(float cut){
  float c=clampCut(cut);for(int i=0;i<CUTS.length;i++)if(CUTS[i]==c)return CUTS[(i+1)%CUTS.length];return FleetSettings.defaultCut();
 }
 /** The units the fleet keeps: cheapest items first, whole units only, total value never above cut times the haul's value. */
 public static List<Take> cut(List<Row> haul,float cut){
  List<Take> out=new ArrayList<Take>();if(haul==null||cut<=0)return out;
  float target=value(haul)*Math.min(1f,cut),sold=0;
  List<Row> order=new ArrayList<Row>();for(Row r:haul)if(r.qty>=1f&&r.unit>0)order.add(r);
  Collections.sort(order,new Comparator<Row>(){public int compare(Row a,Row b){return Float.compare(a.unit,b.unit);}});
  for(Row r:order){
   int units=(int)Math.min(Math.floor(r.qty),Math.floor((target-sold+1e-3f)/r.unit));
   if(units<=0)continue;
   sold+=units*r.unit;out.add(new Take(r.key,units,units*r.unit));
  }
  return out;
 }
 public static float credits(List<Take> takes){float c=0;for(Take t:takes)c+=t.credits;return c;}
}
