package kete.fo;

import java.util.*;

/**
 * Sale Docks (pure rules, no game objects). A Sale Dock is a submarket at a market where you can use storage: ships you leave there are
 * collected by one of your Trader fleets within reach of its base, taken to the nearest friendly market with an open market and sold.
 * The Trader keeps a commission (a share of the sale price) in its purse; the rest comes to you.
 */
public final class FleetSaleDock{
 private FleetSaleDock(){}
 /** The submarket id, as in data/campaign/submarkets.csv. */
 public static final String SUBMARKET_ID="kete_sale_dock";
 /** Most ships one Trader takes on one run; the rest wait for the next. */
 public static final int MAX_PER_RUN=8;
 /** Default commission the Trader keeps, in percent. */
 public static final int DEFAULT_COMMISSION_PCT=10;

 /** A Sale Dock with ships waiting: where it is, how many ships and what they are worth, and how far it is from the Trader's base. */
 public static final class Dock{
  public final String id,name;public final int ships;public final float value,ly;
  public Dock(String id,String name,int ships,float value,float ly){this.id=id;this.name=name;this.ships=ships;this.value=value;this.ly=ly;}
 }
 /** The dock a Trader should go to: the nearest within reach that has ships; on a tie, the one holding more value. Null when there is none. */
 public static Dock choose(List<Dock> docks,float maxLY){
  Dock best=null;
  if(docks!=null)for(Dock d:docks){
   if(d==null||d.id==null||d.ships<=0||d.ly>maxLY)continue;
   if(best==null||d.ly<best.ly||(d.ly==best.ly&&d.value>best.value))best=d;
  }
  return best;
 }
 /** How many ships to take from a dock holding this many. */
 public static int take(int docked){return Math.max(0,Math.min(docked,FleetSettings.saleDockPerRun()));}
 /** A sale's price split into {kept by the fleet, paid to you}. Commission is a fraction, clamped to 0..1. */
 public static float[] split(float credits,float commission){
  float c=Math.max(0f,Math.min(1f,commission)),p=Math.max(0f,credits);
  float kept=p*c;return new float[]{kept,p-kept};
 }
}
