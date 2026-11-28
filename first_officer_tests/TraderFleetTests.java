package kete.fo;

import java.util.*;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.DomDriver;

/** Issues #83 and #88: Trader fleets keep the base stocked, then buy low and sell high. Run from the repository root. */
public class TraderFleetTests extends ExplorerFleetTests{
 static FleetCommand.Place mktA,mktB;
 static FleetTrade.Quote q(String market,String commodity,float buy,float sell,int canBuy,int canSell,float ly){return new FleetTrade.Quote(market,"Market "+market,commodity,buy,sell,canBuy,canSell,ly);}
 static void tprep(){
  prep();mktA=new FleetCommand.Place("mktA","Market mktA");mktB=new FleetCommand.Place("mktB","Market mktB");
  places.add(mktA);places.add(mktB);
 }
 static FleetCommand.Fleet trader(Man... ms){
  ok(FleetCommand.createAutonomous("Haulers",list(ms),ms[0].api,base,FleetCommand.TRADER)==null,"trader fleet created");
  List<FleetCommand.Fleet> all=FleetCommand.fleets();return all.get(all.size()-1);
 }
 /** Brings a trader to the base, rested and restocked, ready to choose a run. */
 static FleetCommand.Fleet ready(Man a1,H[] hOut){
  FleetCommand.Fleet f=trader(a1);H h=live.get(f.id);h.docked=true;h.arrived=true;FleetCommand.advance(1);// docks
  f.restUntil=0;hOut[0]=h;return f;
 }
 public static void main(String[] a)throws Exception{
  rules();flow();stockRun();unsold();safety();shipRuns();creationAndWiring();
  System.out.println("PASS TraderFleetTests ("+checks+" checks)");
 }
 static void rules()throws Exception{
  Map<String,Integer> stored=new HashMap<String,Integer>();stored.put("supplies",100);stored.put("fuel",500);stored.put("heavy_machinery",15);
  Map<String,Integer> lack=FleetTrade.shortages(stored,2);
  ok(lack.size()==2&&lack.get("supplies")==200&&lack.get("heavy_machinery")==15&&!lack.containsKey("fuel"),"shortages are measured against the target for the number of fleets: "+lack);
  ok(!FleetTrade.shortages(stored,1).containsKey("fuel")&&FleetTrade.shortages(stored,1).get("supplies")==50,"a stocked commodity is not short; the rest show how far short");
  ok(FleetTrade.shortages(null,1).size()==3,"an empty base is short of everything");
  Map<String,Float> base=new HashMap<String,Float>();base.put("supplies",100f);base.put("fuel",25f);
  List<FleetTrade.Quote> qs=new ArrayList<FleetTrade.Quote>(Arrays.asList(q("A","supplies",140f,120f,500,0,2),q("B","supplies",110f,90f,500,0,5),q("C","supplies",90f,70f,5,0,1)));
  Map<String,Integer> need=new LinkedHashMap<String,Integer>();need.put("supplies",300);
  FleetTrade.Run r=FleetTrade.chooseStock(need,qs,base,400,100000f);
  ok(r!=null&&r.stock&&"B".equals(r.buyId)&&r.qty==300&&"supplies".equals(r.commodity),"a stock run buys from the cheapest market that has enough to be worth the trip (C has too little)");
  ok(FleetTrade.chooseStock(need,qs,base,400,100f)==null,"a purse that cannot buy a worthwhile amount makes no run");
  ok(FleetTrade.chooseStock(need,qs,base,10,100000f)==null,"no cargo room: no run");
  List<FleetTrade.Quote> dear=new ArrayList<FleetTrade.Quote>(Arrays.asList(q("A","supplies",300f,250f,500,0,2)));
  ok(FleetTrade.chooseStock(need,dear,base,400,100000f)==null,"stock is never bought at a silly price");
  int cap=FleetTrade.chooseStock(need,qs,base,400,5000f).qty;ok(cap==(int)(5000*FleetTrade.MAX_SPEND/110f),"a stock run spends at most "+(int)(FleetTrade.MAX_SPEND*100)+"% of the purse: "+cap);
  List<FleetTrade.Quote> both=new ArrayList<FleetTrade.Quote>(Arrays.asList(q("A","supplies",100f,80f,500,0,1),q("A","fuel",25f,20f,500,0,1)));
  Map<String,Integer> sh=new LinkedHashMap<String,Integer>();sh.put("fuel",40);sh.put("supplies",150);
  ok("supplies".equals(FleetTrade.chooseStock(sh,both,base,400,100000f).commodity),"the commodity furthest below its target goes first");
  // profit
  List<FleetTrade.Quote> pq=new ArrayList<FleetTrade.Quote>(Arrays.asList(q("A","food",20f,15f,300,0,1),q("B","food",30f,28f,0,300,2)));
  FleetTrade.Run p=FleetTrade.chooseProfit(pq,500,100000f);
  ok(p!=null&&!p.stock&&"A".equals(p.buyId)&&"B".equals(p.sellId)&&p.qty==300&&p.profit==300*(28f-20f),"it buys at the cheap market and sells at the dear one: "+(p==null?"none":p.why));
  ok(FleetTrade.chooseProfit(Arrays.asList(q("A","food",20f,15f,300,0,1),q("B","food",30f,21f,0,300,2)),500,100000f)==null,"a margin under "+(int)(FleetTrade.MIN_MARGIN*100)+"% is not worth the trip");
  ok(FleetTrade.chooseProfit(Arrays.asList(q("A","food",20f,15f,300,0,1),q("B","food",30f,40f,0,3,2)),500,100000f)==null,"a market that will take too few units gives no run");
  ok(FleetTrade.chooseProfit(Arrays.asList(q("A","food",20f,15f,300,300,1)),500,100000f)==null,"one market cannot trade with itself");
  ok(FleetTrade.chooseProfit(Arrays.asList(q("A","food",2f,1f,300,0,1),q("B","food",3f,2.6f,0,300,2)),500,100000f)==null,"a small profit is not worth it either");
  FleetTrade.Run best=FleetTrade.chooseProfit(Arrays.asList(q("A","food",20f,15f,300,0,1),q("B","food",30f,28f,0,300,2),q("C","food",30f,34f,0,300,9)),500,100000f);
  ok("B".equals(best.sellId),"the closer buyer wins when the profit is close: "+best.sellId);
  float[] win=FleetTrade.split(1000f,1600f,.5f);ok(win[0]==1300f&&win[1]==300f,"a profit is shared by the cut: the purse gets its cost back and half; the player the rest");
  float[] lose=FleetTrade.split(1000f,700f,.5f);ok(lose[0]==700f&&lose[1]==0f,"a loss falls on the purse alone");
  float[] even=FleetTrade.split(1000f,1000f,.4f);ok(even[0]==1000f&&even[1]==0f,"no profit, no share");
 }
 static void flow()throws Exception{
  tprep();Man a1=add("A");H[] hs=new H[1];
  FleetCommand.Fleet f=ready(a1,hs);H h=hs[0];f.purse=10000;
  ok(FleetCommand.TRADER.equals(f.role)&&f.auto()&&"rest".equals(f.phase),"a trader works from its base like an explorer");
  ok("Active trader fleet: Haulers".equals(new FleetIntel(f.id).getName()),"Intel names it with the trader prefix so traders group together");
  // base stocked, a profit run on offer
  h.storedMap.put("supplies",10000);h.storedMap.put("fuel",10000);h.storedMap.put("heavy_machinery",10000);
  h.quoteList=new ArrayList<FleetTrade.Quote>(Arrays.asList(q("mktA","food",20f,15f,300,0,1),q("mktB","food",30f,28f,0,300,2)));h.buyUnit=20f;h.sellUnit=28f;
  FleetCommand.advance(1);
  ok("trade".equals(f.objType)&&"buy".equals(f.tradeLeg)&&"mktA".equals(f.destId)&&FleetCommand.TRAVELLING.equals(f.status)&&"out".equals(f.phase),"it sets out for the buying market");
  ok(said(f,"to trade")&&said(f,"expected profit"),"the departure says what and why");
  h.arrived=true;float purse0=f.purse,player0=credits;FleetCommand.advance(1);
  ok(h.buys2==1&&"sell".equals(f.tradeLeg)&&"mktB".equals(f.destId)&&f.purse<purse0&&f.tradeCost>0,"it buys, pays from its purse and heads for the selling market");
  float cost=f.tradeCost;int qty=f.tradeQty;
  h.arrived=true;FleetCommand.advance(1);
  float profit=qty*28f-cost,keep=profit*f.cut;
  ok(h.sells2==1&&f.runs==1&&Math.abs(f.tradeProfit-profit)<1f&&Math.abs(f.purse-(purse0-cost+cost+keep))<1f,"it sells, and the purse gets its money back plus its share of the profit");
  ok(Math.abs(credits-(player0+profit-keep))<1f,"the rest of the profit comes to the player");
  ok(FleetCommand.RECALLING.equals(f.status)&&f.objType==null&&said(f,"Sold ")&&said(f,"came to you"),"then it heads home and says how the run went");
  h.arrived=true;FleetCommand.advance(1);ok(f.runs==1&&"rest".equals(f.phase)&&said(f,"trading profit"),"back at base it docks and rests");
  // Intel text
  String text=AiVarietyTests.read("src/kete/fo/FleetCommandIntel.java");ok(text.contains("trading run"),"the fleet page reports trading runs");
  // a loss falls on the purse
  tprep();a1=add("A");f=ready(a1,hs);h=hs[0];f.purse=10000;h.storedMap.put("supplies",10000);h.storedMap.put("fuel",10000);h.storedMap.put("heavy_machinery",10000);
  h.quoteList=new ArrayList<FleetTrade.Quote>(Arrays.asList(q("mktA","food",20f,15f,300,0,1),q("mktB","food",30f,28f,0,300,2)));h.buyUnit=20f;h.sellUnit=10f;
  FleetCommand.advance(1);h.arrived=true;FleetCommand.advance(1);float before=f.purse;float cr=credits;h.arrived=true;FleetCommand.advance(1);
  ok(credits==cr&&f.purse<10000&&said(f,"a loss of"),"if the price fell, the loss comes out of the purse and costs the player nothing");
  // nothing worth doing
  tprep();a1=add("A");f=ready(a1,hs);h=hs[0];f.purse=10000;h.storedMap.put("supplies",10000);h.storedMap.put("fuel",10000);h.storedMap.put("heavy_machinery",10000);
  FleetCommand.advance(1);ok(f.objType==null&&f.noTargets&&said(f,"The base is stocked, and nothing worth trading"),"with nothing to do it waits and says so once");
  int n=f.history.size();FleetCommand.advance(1);ok(f.history.size()==n,"and does not repeat itself");
 }
 static void stockRun()throws Exception{
  tprep();Man a1=add("A");H[] hs=new H[1];
  FleetCommand.Fleet f=ready(a1,hs);H h=hs[0];f.purse=10000;
  h.storedMap.put("supplies",0);h.storedMap.put("fuel",10000);h.storedMap.put("heavy_machinery",10000);
  h.quoteList=new ArrayList<FleetTrade.Quote>(Arrays.asList(q("mktA","supplies",100f,80f,500,0,1),q("mktA","food",20f,15f,300,0,1),q("mktB","food",30f,28f,0,300,2)));h.buyUnit=100f;
  FleetCommand.advance(1);
  ok("trade".equals(f.objType)&&f.tradeStock&&"supplies".equals(f.tradeCommodity)&&"mktA".equals(f.destId),"a short base comes before any profit run");
  ok(said(f,"to stock the base with")&&said(f,"short"),"it says the base is short");
  h.arrived=true;FleetCommand.advance(1);
  ok(h.buys2==1&&f.tradeQty>0&&FleetCommand.RECALLING.equals(f.status)&&f.objType==null,"after buying stock it goes straight home with it");
  int bought=f.tradeQty;float credits0=credits;
  h.arrived=true;FleetCommand.advance(1);
  ok(h.deposited==bought&&"supplies".equals(h.depositedWhat)&&f.delivered==bought&&credits==credits0,"at the base it puts the goods into storage, which costs the player nothing more");
  ok(said(f,"Delivered "+bought+" supplies"),"and says what it delivered");
  ok(f.tradeQty==0&&!f.tradeStock,"the run is cleared");
  // storage that cannot take it all
  tprep();a1=add("A");f=ready(a1,hs);h=hs[0];f.purse=10000;h.storedMap.put("supplies",0);h.storedMap.put("fuel",10000);h.storedMap.put("heavy_machinery",10000);
  h.quoteList=new ArrayList<FleetTrade.Quote>(Arrays.asList(q("mktA","supplies",100f,80f,500,0,1)));h.buyUnit=100f;h.depositCap=10;
  FleetCommand.advance(1);h.arrived=true;FleetCommand.advance(1);h.arrived=true;FleetCommand.advance(1);
  ok(h.deposited==10&&said(f,"could not be stored"),"what cannot be stored is reported and stays aboard");
 }
 static void unsold()throws Exception{
  tprep();Man a1=add("A");H[] hs=new H[1];
  FleetCommand.Fleet f=ready(a1,hs);H h=hs[0];f.purse=10000;h.storedMap.put("supplies",10000);h.storedMap.put("fuel",10000);h.storedMap.put("heavy_machinery",10000);
  h.quoteList=new ArrayList<FleetTrade.Quote>(Arrays.asList(q("mktA","food",20f,15f,300,0,1),q("mktB","food",30f,28f,0,300,2)));h.buyUnit=20f;h.sellUnit=28f;
  FleetCommand.advance(1);h.arrived=true;FleetCommand.advance(1);int qty=f.tradeQty;h.sellCap=qty/2;h.arrived=true;FleetCommand.advance(1);
  ok(f.tradeStock&&f.tradeQty==qty-qty/2&&said(f,"unsold units go to the base"),"units the market would not take go back to the base's storage");
  h.arrived=true;FleetCommand.advance(1);ok(h.deposited==qty-qty/2,"and are delivered when it docks");
  // a sale that fails altogether
  tprep();a1=add("A");f=ready(a1,hs);h=hs[0];f.purse=10000;h.storedMap.put("supplies",10000);h.storedMap.put("fuel",10000);h.storedMap.put("heavy_machinery",10000);
  h.quoteList=new ArrayList<FleetTrade.Quote>(Arrays.asList(q("mktA","food",20f,15f,300,0,1),q("mktB","food",30f,28f,0,300,2)));h.buyUnit=20f;h.sellUnit=28f;
  FleetCommand.advance(1);h.arrived=true;FleetCommand.advance(1);h.sellCap=0;h.arrived=true;FleetCommand.advance(1);
  ok(f.tradeStock&&said(f,"Could not sell"),"if nothing sells, the goods go back to the base's storage instead of being lost");
  // buying fails
  tprep();a1=add("A");f=ready(a1,hs);h=hs[0];f.purse=10000;h.storedMap.put("supplies",10000);h.storedMap.put("fuel",10000);h.storedMap.put("heavy_machinery",10000);
  h.quoteList=new ArrayList<FleetTrade.Quote>(Arrays.asList(q("mktA","food",20f,15f,300,0,1),q("mktB","food",30f,28f,0,300,2)));h.buyUnit=1e9f;
  FleetCommand.advance(1);float p0=f.purse;h.arrived=true;FleetCommand.advance(1);
  ok(f.purse==p0&&said(f,"The run is off")&&FleetCommand.RECALLING.equals(f.status),"if nothing can be bought the run is called off and the fleet goes home");
 }
 static FleetCommand.ShipDrop drop(String credits,Man... ms){FleetCommand.ShipDrop d=new FleetCommand.ShipDrop();for(Man m:ms){d.ids.add(m.id);d.names.add(m.name+" (Hulk-class)");}d.credits=Float.parseFloat(credits);return d;}
 /** Sale Docks: a Trader collects your ships, sells them at the nearest open market and keeps a commission. */
 static void shipRuns()throws Exception{
  // the rules on their own
  List<FleetSaleDock.Dock> ds=Arrays.asList(new FleetSaleDock.Dock("far","Far",2,50000f,6f),new FleetSaleDock.Dock("near","Near",1,9000f,2f),new FleetSaleDock.Dock("empty","Empty",0,0f,0f),new FleetSaleDock.Dock("tie","Tie",3,90000f,2f));
  ok("tie".equals(FleetSaleDock.choose(ds,10f).id),"the nearest dock with ships wins; on a tie, the one holding more");
  ok(FleetSaleDock.choose(ds,1f)==null&&FleetSaleDock.choose(null,10f)==null,"nothing in reach, nothing chosen");
  ok(FleetSaleDock.take(20)==FleetSaleDock.MAX_PER_RUN&&FleetSaleDock.take(3)==3&&FleetSaleDock.take(-1)==0,"a run takes at most "+FleetSaleDock.MAX_PER_RUN+" ships");
  float[] sp=FleetSaleDock.split(100000f,.1f);ok(sp[0]==10000f&&sp[1]==90000f,"the commission goes to the fleet, the rest to you");
  ok(FleetSaleDock.split(1000f,2f)[1]==0f&&FleetSaleDock.split(1000f,-1f)[1]==1000f,"the commission is clamped to 0..100%");
  // the run
  tprep();Man a1=add("A");H[] hs=new H[1];
  FleetCommand.Fleet f=ready(a1,hs);H h=hs[0];f.purse=10000;h.storedMap.put("supplies",10000);h.storedMap.put("fuel",10000);h.storedMap.put("heavy_machinery",10000);
  ok(Boolean.TRUE.equals(docksWanted),"Sale Docks are put up while you have a Trader");
  dockList.add(new FleetSaleDock.Dock("mktA","Market mktA",3,90000f,2f));saleMkt=mktB;
  FleetCommand.advance(1);
  ok(FleetCommand.SHIP_RUN.equals(f.objType)&&"collect".equals(f.tradeLeg)&&"mktA".equals(f.destId)&&FleetCommand.TRAVELLING.equals(f.status),"with ships waiting in a Sale Dock it sets out to collect them");
  ok(said(f,"from the Sale Dock at Market mktA")&&FleetCommand.objective(f).contains("Sale Dock"),"and says where it is going");
  Man s1=new Man("Old Wolf",false),s2=new Man("Tired Hound",false),s3=new Man("Spare Lasher",false);h.members.add(s1.api);h.members.add(s2.api);h.members.add(s3.api);
  h.nextCollect=drop("90000",s1,s2,s3);h.arrived=true;FleetCommand.advance(1);
  ok(h.collects==1&&"mktA".equals(h.collectAt)&&f.saleCargo.size()==3&&f.shipIds.contains(s1.id),"it takes the ships aboard as cargo");
  ok("sell".equals(f.tradeLeg)&&"mktB".equals(f.destId)&&said(f,"On to Market mktB to sell them"),"then heads for the nearest open market");
  ok(FleetCommand.ownShips(f)==1,"ships it carries for sale are not counted as its own (no shopping or swapping them)");
  h.nextSale=drop("100000",s1,s2);float purse0=f.purse;
  h.arrived=true;FleetCommand.advance(1);h.members.remove(s1.api);h.members.remove(s2.api);// the sale itself takes them out of the fleet; a cargo ship already gone before the sale counts as lost and is dropped
  ok("mktB".equals(h.saleAt)&&h.saleCut==.1f&&h.saleAsked.size()==3,"it sells at that market, at the commission set in the mod menu");
  ok(Math.abs(f.purse-(purse0+10000f))<1f&&f.dockShipsSold==2&&f.dockSales==100000f&&f.dockKept==10000f,"the fleet keeps its commission");
  ok(said(f,"Sold 2 of your ships")&&said(f,"90000 came to you")&&said(f,"1 could not be sold"),"the log says what sold, for how much, and what did not");
  ok(f.saleCargo.size()==1&&f.saleCargo.contains(s3.id)&&!f.shipIds.contains(s1.id)&&FleetCommand.RECALLING.equals(f.status)&&f.objType==null,"sold ships leave the fleet and it heads home");
  h.nextReturn=drop("0",s3);h.arrived=true;FleetCommand.advance(1);
  ok("home".equals(h.returnAt)&&h.returnAsked.contains(s3.id)&&f.saleCargo.isEmpty()&&!f.shipIds.contains(s3.id),"at the base the unsold ship goes back into its Sale Dock");
  ok(said(f,"back in the Sale Dock here")&&said(f,"Your ships sold from Sale Docks: 2"),"and the docking report says so");
  ok(AiVarietyTests.read("src/kete/fo/FleetCommandIntel.java").contains("from Sale Docks"),"the fleet page reports Sale Dock sales");
  // a short base still comes first
  tprep();a1=add("A");f=ready(a1,hs);h=hs[0];f.purse=10000;h.storedMap.put("supplies",0);h.storedMap.put("fuel",10000);h.storedMap.put("heavy_machinery",10000);
  h.quoteList=new ArrayList<FleetTrade.Quote>(Arrays.asList(q("mktA","supplies",100f,80f,500,0,1)));h.buyUnit=100f;dockList.add(new FleetSaleDock.Dock("mktA","Market mktA",3,90000f,2f));saleMkt=mktB;
  FleetCommand.advance(1);ok("trade".equals(f.objType)&&f.tradeStock,"keeping the base stocked comes before a ship run");
  // and a ship run comes before a profit run
  tprep();a1=add("A");f=ready(a1,hs);h=hs[0];f.purse=10000;h.storedMap.put("supplies",10000);h.storedMap.put("fuel",10000);h.storedMap.put("heavy_machinery",10000);
  h.quoteList=new ArrayList<FleetTrade.Quote>(Arrays.asList(q("mktA","food",20f,15f,300,0,1),q("mktB","food",30f,28f,0,300,2)));dockList.add(new FleetSaleDock.Dock("mktA","Market mktA",3,90000f,2f));saleMkt=mktB;
  FleetCommand.advance(1);ok(FleetCommand.SHIP_RUN.equals(f.objType),"your ships come before trading for profit");
  // hostile forces at the dock: nothing is collected
  h.threat=new FleetDoctrine.Threat(5f,3);h.arrived=true;FleetCommand.advance(1);
  ok(h.collects==0&&(f.objType==null||FleetCommand.SHIP_RUN.equals(f.objType)),"with hostiles about it collects nothing");
  // an empty dock on arrival, or no market to sell at
  tprep();a1=add("A");f=ready(a1,hs);h=hs[0];f.purse=10000;h.storedMap.put("supplies",10000);h.storedMap.put("fuel",10000);h.storedMap.put("heavy_machinery",10000);
  dockList.add(new FleetSaleDock.Dock("mktA","Market mktA",1,9000f,2f));saleMkt=mktB;FleetCommand.advance(1);h.arrived=true;FleetCommand.advance(1);
  ok(f.objType==null&&FleetCommand.RECALLING.equals(f.status)&&said(f,"Nothing to collect"),"a dock emptied before it arrives calls the run off");
  tprep();a1=add("A");f=ready(a1,hs);h=hs[0];f.purse=10000;h.storedMap.put("supplies",10000);h.storedMap.put("fuel",10000);h.storedMap.put("heavy_machinery",10000);
  dockList.add(new FleetSaleDock.Dock("mktA","Market mktA",1,9000f,2f));saleMkt=null;FleetCommand.advance(1);
  Man s4=new Man("Lonely Kite",false);h.members.add(s4.api);h.nextCollect=drop("9000",s4);h.arrived=true;FleetCommand.advance(1);
  ok(f.saleCargo.contains(s4.id)&&FleetCommand.RECALLING.equals(f.status)&&said(f,"no friendly market with an open market is within reach"),"with nowhere to sell it brings the ships home");
  ok(!FleetCommand.shipRun(f,h),"and starts no new run while it still carries unsold ships");
  // a lost cargo ship is forgotten from the run
  h.members.remove(s4.api);FleetCommand.advance(1);ok(f.saleCargo.isEmpty(),"a ship lost on the way leaves the run's cargo list");
 }
 static void safety()throws Exception{
  tprep();Man a1=add("A");H[] hs=new H[1];
  FleetCommand.Fleet f=ready(a1,hs);H h=hs[0];f.purse=10000;h.storedMap.put("supplies",10000);h.storedMap.put("fuel",10000);h.storedMap.put("heavy_machinery",10000);
  h.quoteList=new ArrayList<FleetTrade.Quote>(Arrays.asList(q("mktA","food",20f,15f,300,0,1),q("mktB","food",30f,28f,0,300,2)));h.buyUnit=20f;h.sellUnit=28f;
  FleetCommand.advance(1);h.arrived=true;FleetCommand.advance(1);
  h.threat=new FleetDoctrine.Threat(5f,3);h.arrived=true;FleetCommand.advance(1);
  ok(FleetCommand.RETREATING.equals(f.status)&&"trade".equals(f.objType)&&h.sells2==0&&said(f,"Retreating"),"with hostile forces near the selling market it falls back, unsold, and keeps the run");
  h.threat=FleetDoctrine.Threat.NONE;h.arrived=true;FleetCommand.advance(1);FleetCommand.advance(1.1f);
  ok(FleetCommand.TRAVELLING.equals(f.status)&&"sell".equals(f.tradeLeg)&&"mktB".equals(f.destId)&&said(f,"Back to the trade run"),"once it is clear it goes back to the leg it was on");
  // a threat found on arrival, before the doctrine has seen it, still stops the sale
  h.arrived=true;h.threat=new FleetDoctrine.Threat(5f,3);
  FleetCommand.Fleet g=f;g.status=FleetCommand.TRAVELLING;FleetCommand.tradeArrive(g,h);
  boolean told2=false;for(FleetCommand.Msg m:g.outbox)if(m.text!=null&&m.text.contains("Hostile forces"))told2=true;
  ok(told2&&g.tradeStock&&g.objType==null&&h.sells2==0,"a threat found on arrival abandons the run and takes the goods home");
 }
 static void creationAndWiring()throws Exception{
  tprep();Man a1=add("A");
  ok(FleetCommand.createAutonomous("x",list(a1),a1.api,base,"pirate")!=null&&FleetCommand.fleets().isEmpty(),"an unknown role is refused");
  tprep();Man b1=add("B");FleetCommand.Fleet f=trader(b1);
  ok(said(f,"Trader fleet formed")&&said(f,"trading profit"),"the log says it is a trader and how the share works");
  XStream x=new XStream(new DomDriver());x.allowTypesByWildcard(new String[]{"kete.fo.**","java.**"});
  f.tradeCommodity="supplies";f.tradeQty=40;f.tradeStock=true;f.runs=3;f.tradeProfit=1234f;f.delivered=77;
  FleetCommand.State back=(FleetCommand.State)x.fromXML(x.toXML(FleetCommand.state()));persistent.put(FleetCommand.KEY,back);
  FleetCommand.Fleet g=FleetCommand.get(f.id);
  ok(FleetCommand.TRADER.equals(g.role)&&"supplies".equals(g.tradeCommodity)&&g.tradeQty==40&&g.tradeStock&&g.runs==3&&g.tradeProfit==1234f&&g.delivered==77,"a trader's run survives saving");
  String dlg=read("src/kete/fo/FleetCommandDialog.java"),world=read("src/kete/fo/FleetCommandWorld.java");
  ok(dlg.contains("role:trader")&&dlg.contains("role:explorer")&&dlg.contains("createAutonomous(name,chosen,commander,p,role)"),"creating a fleet asks which role it has");
  ok(world.contains("Math.max(a,b)*(1f+tariff)")&&world.contains("Math.min(a,b)*(1f-tariff)"),"a market never pays more than it charges, whichever way the game's two prices are read");
  ok(world.contains("c.getExcessQuantity()")&&world.contains("c.getDeficitQuantity()"),"it only buys what a market has to spare and only sells where there is a need");
  ok(world.contains("fleet.getCargo().removeCommodity(commodity,units);store.addCommodity(commodity,units)"),"goods leave the fleet before they are stored: never duplicated");
 }
}
