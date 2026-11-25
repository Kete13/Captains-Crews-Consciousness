package kete.fo;

import java.util.List;

/** The Explorer's ship-buying rules: what it is short of, which ship fixes that best, and whether it can afford the ship and keep the bigger fleet running. Pure arithmetic, no game calls. */
public final class FleetShopping {
 private FleetShopping(){}
 public static final int NONE=0,RANGE=1,CARGO=2,POWER=3;
 /** At or above this share of its cargo space filled when docking, a fleet counts as short of room. */
 public static final float FULL=.9f;
 /** This many retreats within RETREAT_DAYS count as running from threats often. */
 public static final int FREQUENT_RETREATS=2;public static final float RETREAT_DAYS=60f;
 /** One ship for sale, fully fitted, priced in credits. */
 public static final class Candidate{
  public String key,name;public float fuel,cargo,power,price,crewCost,upkeepMonth;public boolean combat;
  public Candidate(String key,String name,float fuel,float cargo,float power,boolean combat,float price,float crewCost,float upkeepMonth){this.key=key;this.name=name;this.fuel=fuel;this.cargo=cargo;this.power=power;this.combat=combat;this.price=price;this.crewCost=crewCost;this.upkeepMonth=upkeepMonth;}
  public float total(){return price+crewCost;}
 }
 /** What the fleet most needs. Out of targets: range (fuel capacity). Short of room: cargo capacity. Often running from threats: military power. In that order. */
 public static int need(boolean outOfTargets,float cargoFullness,int recentRetreats){
  if(outOfTargets)return RANGE;
  if(cargoFullness>=FULL)return CARGO;
  if(recentRetreats>=FREQUENT_RETREATS)return POWER;
  return NONE;
 }
 /** How much a ship does for the need; zero means it does nothing for it. */
 public static float score(int need,Candidate c){
  switch(need){
   case RANGE:return c.fuel;
   case CARGO:return c.cargo;
   case POWER:return c.combat?c.power:0f;
   default:return 0f;
  }
 }
 /** The best ship for the need that the purse covers with the fitting and crew included, and with a month of upkeep for the enlarged fleet still in hand. Null if none. */
 public static Candidate choose(int need,List<Candidate> list,float purse,float fleetUpkeepMonth){
  Candidate best=null;float bestScore=0f;
  if(list==null)return null;
  for(Candidate c:list){
   if(c==null)continue;float s=score(need,c);if(s<=0f)continue;
   if(purse-c.total()<fleetUpkeepMonth+c.upkeepMonth)continue;
   if(best==null||s>bestScore||(s==bestScore&&c.total()<best.total())){best=c;bestScore=s;}
  }
  return best;
 }
 public static String needName(int need){return need==RANGE?"range (fuel capacity)":need==CARGO?"cargo capacity":need==POWER?"military power":"nothing";}
}
