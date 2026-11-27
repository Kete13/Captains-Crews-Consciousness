package kete.fo;

import java.util.*;

/**
 * What an autonomous fleet does with a derelict ship it is offered (pure rules, no game objects).
 * s is the ship as it stands, ps three quarters of a pristine one, sif the median value of the ships already in the fleet.
 * <ul>
 * <li>sif above s, and s above ps: recover it and sell it to a market once the trip is done.</li>
 * <li>sif above s, and s below ps: not worth the hold space as a hull, so salvage it the way the game does and leave the hull.</li>
 * <li>sif not above s: the ship is a prize for the fleet's own size, so recover it and keep it in base storage.</li>
 * </ul>
 */
public final class FleetSalvage{
 private FleetSalvage(){}
 public static final String STORE="store",SELL="sell",SCRAP="scrap";
 /** Share of a pristine ship's value that a ship must still be worth to be worth selling rather than stripping. */
 public static final float PRISTINE_SHARE=.75f;

 public static String decide(float s,float pristine,float sif){
  float ps=pristine*PRISTINE_SHARE;
  if(sif<=s)return STORE;
  return s>=ps?SELL:SCRAP;
 }
 /** The fleet log entry saying exactly how a ship was weighed: the numbers, the rules, which rule applied and what was done. */
 public static String describe(String ship,float s,float pristine,float sif,String decision){
  float ps=pristine*PRISTINE_SHARE;
  String verdict=STORE.equals(decision)?"recovered for base storage":SELL.equals(decision)?"recovered to sell":"not recovered, salvaged instead";
  String why=sif<=0f?"there are no other ships in the fleet to compare with, so it is kept"
   :sif<=s?"worth at least the fleet median, so it is a ship worth keeping"
   :s>=ps?"below the fleet median but above 75% of pristine, so worth selling"
   :"below the fleet median and below 75% of pristine, so not worth carrying";
  return "Salvage decision for "+ship+": worth "+Math.round(s)+" now (pristine "+Math.round(pristine)+"); 75% of pristine is "+Math.round(ps)+"; fleet median is "+(sif<=0f?"unknown":String.valueOf(Math.round(sif)))
   +". Rules: worth at least the fleet median means keep it in base storage; otherwise worth at least 75% of pristine means recover it and sell it; otherwise leave the hull and salvage the derelict the way the game does. Here: "+why+" ("+verdict+").";
 }
 /** Median of the values; 0 for none. */
 public static float median(List<Float> values){
  if(values==null||values.isEmpty())return 0f;
  List<Float> v=new ArrayList<Float>(values);Collections.sort(v);int n=v.size();
  return n%2==1?v.get(n/2):(v.get(n/2-1)+v.get(n/2))/2f;
 }
}
