package kete.fo;

import java.util.*;

/**
 * What an autonomous fleet does with a derelict ship it is offered (pure rules, no game objects).
 * s is the ship as it stands, ps three quarters of a pristine one, sif the median value of the ships already in the fleet.
 * <ul>
 * <li>sif above s, and s above ps: recover it and sell it to a market once the trip is done.</li>
 * <li>sif above s, and s below ps: not worth the hold space as a hull, so salvage it for parts.</li>
 * <li>sif not above s: the ship is a prize for the fleet's own size, so recover it and keep it in base storage.</li>
 * </ul>
 */
public final class FleetSalvage{
 private FleetSalvage(){}
 public static final String STORE="store",SELL="sell",SCRAP="scrap";
 /** Share of a pristine ship's value that a ship must still be worth to be worth selling rather than stripping. */
 public static final float PRISTINE_SHARE=.75f;
 /** Share of a scrapped ship's value that comes back as supplies. */
 public static final float SCRAP_YIELD=.3f;

 public static String decide(float s,float pristine,float sif){
  float ps=pristine*PRISTINE_SHARE;
  if(sif<=s)return STORE;
  return s>=ps?SELL:SCRAP;
 }
 /** Median of the values; 0 for none. */
 public static float median(List<Float> values){
  if(values==null||values.isEmpty())return 0f;
  List<Float> v=new ArrayList<Float>(values);Collections.sort(v);int n=v.size();
  return n%2==1?v.get(n/2):(v.get(n/2-1)+v.get(n/2))/2f;
 }
}
