package kete.fo;

import java.util.*;

/**
 * The rules a Trader fleet follows, with no game objects so they can be tested directly.
 *
 * A trader first keeps its base's storage stocked with what the fleets based there need (supplies, fuel and heavy
 * machinery). When the base is stocked it looks for the best buy-low, sell-high run between markets in its range.
 * The fleet keeps its agreed share of a run's profit; the rest goes to the player. A loss comes out of the purse.
 */
public final class FleetTrade{
 private FleetTrade(){}
 /** Consecutive stocking runs a trader makes before it must make a profit run (when one is on offer). */
 public static final int MAX_STOCK_STREAK=1;
 public static final String[] STOCK={"supplies","fuel","heavy_machinery"};
 /** Units of each STOCK commodity the base should hold for every fleet that works from it. */
 public static final int[] PER_FLEET={150,200,15};
 /** Smallest worthwhile haul, as units, for a stock run and for a profit run. */
 public static final int MIN_STOCK_UNITS=20,MIN_PROFIT_UNITS=10;
 /** A profit run must clear this margin over the buying price and this profit in credits. */
 public static final float MIN_MARGIN=.15f,MIN_PROFIT=1000f;
 /** The most of its purse a trader puts into one run. */
 public static final float MAX_SPEND=.6f;
 /** A stock run is only bought at a price no more than this multiple of the commodity's base price. */
 public static final float MAX_STOCK_PRICE=1.6f;

 /** What one market will sell and buy one commodity for, and how much of it. */
 public static final class Quote{
  public final String marketId,marketName,commodity;public final float buy,sell,ly;public final int canBuy,canSell;
  /** buy: what the market charges per unit; sell: what it pays per unit; canBuy/canSell: units it can supply or take. */
  public Quote(String marketId,String marketName,String commodity,float buy,float sell,int canBuy,int canSell,float ly){
   this.marketId=marketId;this.marketName=marketName;this.commodity=commodity;this.buy=buy;this.sell=sell;this.canBuy=canBuy;this.canSell=canSell;this.ly=ly;
  }
 }
 /** A chosen job: buy qty of a commodity at one market, then sell it at another or deliver it to the base. */
 public static final class Run{
  public String commodity,buyId,buyName,sellId,sellName,why;public int qty;public float unitBuy,unitSell,profit,score;public boolean stock;
 }
 /** What a purchase or sale came to. */
 public static final class Deal{public int units;public float credits;public Deal(int units,float credits){this.units=units;this.credits=credits;}}

 /** Units short of the target for each STOCK commodity, given what the base holds and how many fleets work from it. Only shortages are listed. */
 public static Map<String,Integer> shortages(Map<String,Integer> stored,int fleets){
  Map<String,Integer> out=new LinkedHashMap<String,Integer>();
  for(int i=0;i<STOCK.length;i++){
   int want=FleetSettings.perFleet(i)*Math.max(1,fleets),have=stored==null||stored.get(STOCK[i])==null?0:stored.get(STOCK[i]);
   if(have<want*(FleetSettings.stockTriggerPct()/100f))out.put(STOCK[i],want-have);// hysteresis: start below the trigger, refill to the target
  }
  return out;
 }

 /**
  * The best stock run: the shortest-supplied commodity first (largest shortfall against its target), bought from the
  * cheapest market that has enough to be worth the trip. Null when nothing is short or nothing sensible is on offer.
  */
 public static Run chooseStock(Map<String,Integer> short_,List<Quote> quotes,Map<String,Float> basePrice,int room,float purse){return chooseStock(short_,quotes,basePrice,room,purse,0f,0f);}
 /**
  * As above, aware of the fleet's own fuel. A fuel run is bought into the fleet's tanks, so it is capped by the tank size, and the
  * fuel burnt on the way back comes out of it: a run is only worth making when at least half of what it brings home reaches the
  * base (and that is at least the smallest worthwhile haul). Otherwise a small-tanked trader makes run after run that the trip
  * itself eats, and the base never fills. fuelPerLY or fuelCap of 0 means unknown: no fuel check.
  */
 public static Run chooseStock(Map<String,Integer> short_,List<Quote> quotes,Map<String,Float> basePrice,int room,float purse,float fuelPerLY,float fuelCap){
  if(short_==null||short_.isEmpty())return null;
  // most pressing first: the biggest shortfall relative to the per-fleet target
  List<String> order=new ArrayList<String>(short_.keySet());
  final Map<String,Integer> s=short_;
  Collections.sort(order,new Comparator<String>(){public int compare(String a,String b){return Float.compare(urgency(b,s.get(b)),urgency(a,s.get(a)));}});
  for(String c:order){
   Quote best=null;
   for(Quote q:quotes){
    if(!q.commodity.equals(c)||q.canBuy<FleetSettings.minStockUnits()||q.buy<=0)continue;
    Float base=basePrice==null?null:basePrice.get(c);
    if(base!=null&&base>0&&q.buy>base*FleetSettings.maxStockPrice())continue;
    if(fuelPerLY>0f&&fuelCap>0f&&"fuel".equals(c)&&!fuelRunWorthwhile(stockQty(short_.get(c),room,q,purse,fuelCap),q.ly*fuelPerLY))continue;
    if(best==null||q.buy<best.buy||(q.buy==best.buy&&q.ly<best.ly))best=q;
   }
   if(best==null)continue;
   int qty=stockQty(short_.get(c),room,best,purse,"fuel".equals(c)&&fuelCap>0f?fuelCap:Float.MAX_VALUE);
   if(qty<FleetSettings.minStockUnits())continue;
   Run r=new Run();r.stock=true;r.commodity=c;r.buyId=best.marketId;r.buyName=best.marketName;r.qty=qty;r.unitBuy=best.buy;
   r.why="the base is "+short_.get(c)+" "+c.replace('_',' ')+" short";
   return r;
  }
  return null;
 }
 /** Units a stock run would buy: the shortfall, limited by cargo room, what the market has, the purse and (fuel) the tanks. */
 static int stockQty(int shortBy,int room,Quote q,float purse,float cap){
  return Math.min(Math.min(Math.min(shortBy,room),Math.min(q.canBuy,(int)(purse*FleetSettings.maxSpend()/q.buy))),(int)Math.min(cap,Integer.MAX_VALUE));
 }
 /** A fuel run pays only when the fuel burnt coming home leaves at least the smallest haul, and no more than half of what was bought is spent. */
 static boolean fuelRunWorthwhile(int qty,float burnBack){
  return qty-burnBack>=FleetSettings.minStockUnits()&&qty>=2f*burnBack;
 }
 static float urgency(String commodity,int shortBy){
  for(int i=0;i<STOCK.length;i++)if(STOCK[i].equals(commodity))return shortBy/(float)FleetSettings.perFleet(i);
  return 0f;
 }

 /** The most profitable buy-low, sell-high run on offer, or null when none clears the margin and the profit floor. */
 public static Run chooseProfit(List<Quote> quotes,int room,float purse){
  Run best=null;
  for(Quote b:quotes){
   if(b.canBuy<FleetSettings.minProfitUnits()||b.buy<=0)continue;
   for(Quote s:quotes){
    if(s==b||!s.commodity.equals(b.commodity)||s.marketId.equals(b.marketId)||s.canSell<FleetSettings.minProfitUnits())continue;
    float margin=(s.sell-b.buy)/b.buy;
    if(margin<FleetSettings.minMargin())continue;
    int qty=Math.min(Math.min(room,b.canBuy),Math.min(s.canSell,(int)(purse*FleetSettings.maxSpend()/b.buy)));
    if(qty<FleetSettings.minProfitUnits())continue;
    float profit=qty*(s.sell-b.buy);
    if(profit<FleetSettings.minProfit())continue;
    // nearer runs win when the profit is close: profit per light year of travelling, with a floor so a short hop is not infinitely good
    float score=profit/(2f+b.ly+s.ly);
    if(best==null||score>best.score){
     Run r=new Run();r.stock=false;r.commodity=b.commodity;r.buyId=b.marketId;r.buyName=b.marketName;r.sellId=s.marketId;r.sellName=s.marketName;
     r.qty=qty;r.unitBuy=b.buy;r.unitSell=s.sell;r.profit=profit;r.score=score;r.why="buy at "+b.marketName+" for "+Math.round(b.buy)+", sell at "+s.marketName+" for "+Math.round(s.sell);
     best=r;
    }
   }
  }
  return best;
 }
 /** How a sale is shared: [0] goes back into the purse (the money spent, plus the fleet's share of any profit), [1] goes to the player. A loss falls on the purse. */
 public static float[] split(float cost,float revenue,float cut){
  float profit=revenue-cost;
  if(profit<=0)return new float[]{Math.max(0,revenue),0f};
  float keep=profit*cut;
  return new float[]{cost+keep,profit-keep};
 }
}
