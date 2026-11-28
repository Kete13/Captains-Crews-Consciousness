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
 /** A fleet with fewer ships than this tries to grow even when nothing is lacking, buying for the role's first need it can afford. */
 public static final int SMALL_FLEET=10;
 /** One ship for sale, fully fitted, priced in credits. */
 public static final class Candidate{
  public String key,name;public float fuel,cargo,power,price,crewCost,upkeepMonth;public boolean combat;
  public Candidate(String key,String name,float fuel,float cargo,float power,boolean combat,float price,float crewCost,float upkeepMonth){this.key=key;this.name=name;this.fuel=fuel;this.cargo=cargo;this.power=power;this.combat=combat;this.price=price;this.crewCost=crewCost;this.upkeepMonth=upkeepMonth;}
  public float total(){return price+crewCost;}
 }
 /** What each role weighs first when more than one shortage applies: range (1), cargo (2), power (3). Explorer 1,2,3; trader 2,3,1; privateer 3,1,2. Any other role uses the explorer's order. */
 public static int[] priority(String role){
  if("trader".equals(role))return new int[]{CARGO,POWER,RANGE};
  if("privateer".equals(role))return new int[]{POWER,RANGE,CARGO};
  return new int[]{RANGE,CARGO,POWER};
 }
 /** Whether the fleet is short of that thing: out of targets is a lack of range, a hold that came home nearly full a lack of cargo room, repeated retreats a lack of strength. */
 static boolean short_(int what,boolean outOfTargets,float cargoFullness,int recentRetreats){
  return what==RANGE?outOfTargets:what==CARGO?cargoFullness>=FleetSettings.cargoFull():what==POWER&&recentRetreats>=FleetSettings.frequentRetreats();
 }
 /** What the fleet most needs, taking the shortages that apply in the role's order of priority. */
 public static int need(String role,boolean outOfTargets,float cargoFullness,int recentRetreats){
  for(int what:priority(role))if(short_(what,outOfTargets,cargoFullness,recentRetreats))return what;
  return NONE;
 }
 /** The explorer's order: out of targets means range, a full hold cargo, frequent retreats power. */
 public static int need(boolean outOfTargets,float cargoFullness,int recentRetreats){return need("explorer",outOfTargets,cargoFullness,recentRetreats);}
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
/** A fleet this size stops buying and starts swapping: selling a ship to buy a better one. */
 public static final int MAX_SHIPS=30;
 /** A replacement must do at least this much more for the need than the ship it replaces. */
 public static final float MIN_GAIN=1.25f;
 /** A ship to sell and the ship to buy in its place. */
 public static final class Swap{public Candidate buy,sell;}
 /**
  * The best swap, or null when none is a real improvement: the new ship must do at least MIN_GAIN times as much for the need as the old, must not lose
  * more than half of what the old ship gave in the other two things, and must be affordable once the old ship is sold (with a month's upkeep for the change still in hand).
  * An owned ship's price is what it would sell for and its crew cost is zero.
  */
 public static Swap chooseSwap(int need,List<Candidate> offers,List<Candidate> owned,float purse,float fleetUpkeepMonth){
  if(offers==null||owned==null||need==NONE)return null;
  Swap best=null;float bestGain=0f,bestNet=0f;
  for(Candidate o:owned){
   if(o==null)continue;float old=score(need,o);
   for(Candidate c:offers){
    if(c==null)continue;float now=score(need,c);
    if(now<=0f||now<old*FleetSettings.minGain()||now<=old)continue;
    if(!keeps(c,o,need))continue;
    float net=c.total()-o.price;
    if(purse-net<Math.max(0f,fleetUpkeepMonth+c.upkeepMonth-o.upkeepMonth))continue;
    float gain=now-old;
    if(best==null||gain>bestGain||(gain==bestGain&&net<bestNet)){best=new Swap();best.buy=c;best.sell=o;bestGain=gain;bestNet=net;}
   }
  }
  return best;
 }
 /** True when the new ship keeps at least half of what the old gave in the things other than the need. */
 static boolean keeps(Candidate now,Candidate old,int need){
  if(need!=RANGE&&now.fuel<old.fuel*.5f)return false;
  if(need!=CARGO&&now.cargo<old.cargo*.5f)return false;
  if(need!=POWER&&old.combat&&(!now.combat||now.power<old.power*.5f))return false;
  return true;
 }
 public static String needName(int need){return need==RANGE?"range (fuel capacity)":need==CARGO?"cargo capacity":need==POWER?"military power":"nothing";}
}
