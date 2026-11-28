package kete.fo;

import java.util.*;

/**
 * What an autonomous fleet does with a derelict ship it is offered (pure rules, no game objects).
 * s is the ship as it stands (D-mods included), credits the player's credits, large whether the hull is a cruiser or capital.
 * <ul>
 * <li>s is more than fundsShare of the player's credits: recover it and keep it in base storage (a ship that matters to this player).</li>
 * <li>Otherwise, a cruiser or capital, or s at least the threshold: recover it and keep it in base storage.</li>
 * <li>Otherwise: not worth a place in the fleet, so salvage it the way the game does and leave the hull.</li>
 * </ul>
 * Ships recovered under the older rules as "to sell" (SELL) are still sold when the fleet docks, so older saves keep working.
 * To sell a stored ship, put it in a Sale Dock and a Trader fleet will take it to market.
 */
public final class FleetSalvage{
 private FleetSalvage(){}
 public static final String STORE="store",SELL="sell",SCRAP="scrap";
 /** Default value a ship must be worth to be recovered whatever the player's credits: roughly the dearer destroyers and up. */
 public static final int DEFAULT_THRESHOLD=70000;
 /** Default share of the player's credits above which a ship is always recovered, in percent. */
 public static final int DEFAULT_FUNDS_PCT=50;

 /** The decision. fundsShare is a fraction (0.5 = half); 0 turns the credits rule off. threshold 0 recovers everything. */
 public static String decide(float s,float credits,boolean large,float threshold,float fundsShare){
  return reason(s,credits,large,threshold,fundsShare)==null?SCRAP:STORE;
 }
 /** Which rule recovers the ship, in words, or null when none does. */
 static String reason(float s,float credits,boolean large,float threshold,float fundsShare){
  if(fundsShare>0f&&s>0f&&s>credits*fundsShare)return "worth more than "+pct(fundsShare)+" of your credits";
  if(large)return "a cruiser or capital ship";
  if(s>=threshold)return "worth at least the recovery threshold";
  return null;
 }
 static String pct(float share){return Math.round(share*100f)+"%";}
 /** Median of the values; 0 for none. */
 public static float median(List<Float> values){
  if(values==null||values.isEmpty())return 0f;
  List<Float> v=new ArrayList<Float>(values);Collections.sort(v);int n=v.size();
  return n%2==1?v.get(n/2):(v.get(n/2-1)+v.get(n/2))/2f;
 }
}
