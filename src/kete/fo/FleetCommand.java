package kete.fo;

import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;

/**
 * Fleet Command, phase 1 (issue #67): persistent autonomous player fleets.
 *
 * <p>A fleet is a real campaign fleet that the game simulates (see {@link FleetCommandWorld}); this class is the registry layered over it.
 * The registry saves only ids, names, numbers and strings in its own versioned persistent-data blob, so existing Command Crew, AI and
 * hero data are untouched whether or not the module is switched on. All game access goes through {@link World}, which tests replace.
 *
 * <p>Rules: ships keep their identity (they move, never copy), each ship is in at most one fleet, the commander is a human officer
 * who captains one of the fleet's ships, the operating budget is a prepaid pool, and an empty pool recalls the fleet.
 */
public final class FleetCommand {
 private FleetCommand(){}
 public static final String KEY="nc_fleet_command_v1";
 public static final int MISSING_LIMIT=3,HISTORY_LIMIT=500;
 /** Statuses are stored as text in saves: never rename them. */
 public static final String HOLDING="holding",TRAVELLING="travelling",RECALLING="recalling",LOST="lost",DISBANDED="disbanded",
  RETREATING="retreating",RESUPPLYING="resupplying";
 public static final float REMIND_DAYS=5f;
 /** One resupply stop may spend at most this share of the remaining budget, and a fleet waits this many days before it will stop again. */
 public static final float RESUPPLY_SHARE=.25f,RESUPPLY_COOLDOWN=10f;
 /** Days of silence before the player concludes a fleet that stopped reporting is lost. */
 public static final float SILENCE_DAYS=10f;
 public static final int ORDER_LIMIT=30;
 /** Autonomous fleets: the one role so far, how long a fleet rests at its base between trips, and how often it looks again when nothing is left to explore. */
 public static final String EXPLORER="explorer",TRADER="trader",PRIVATEER="privateer";
 /** The objective type of a Trader's run to sell your ships from a Sale Dock. */
 public static final String SHIP_RUN="shiprun";
 public static final float REST_DAYS=1f,IDLE_DAYS=10f,AVOID_DAYS=30f,BASE_SPEND=.5f;
 public static final int REQUEST_KEEP=12;

 /** A history line: when it happened and, if it was reported late, when the player received it. */
 public static class Event{public long ts;public String when,text,received;}
 /** A player order on its way to a fleet. deliverDay is -1 while there is no contact. */
 public static class Order{public String id,type,a,b,c,text,status="pending",sentWhen,deliveredWhen;public float amount,sentDay,deliverDay=-1;}
 /** A report on its way from a fleet: an event, or a snapshot of where it is and how it stands. */
 public static class Msg{
  public String kind,text,when,locId,locName,status,objective;public boolean ticker;public long ts;public float day,deliverDay=-1,x,y,budget,rate;public int ships;
 }
 /** What the player last heard about the fleet. Never live information. */
 public static class Known{public boolean any;public float day,x,y,budget,rate;public int ships;public String when,locId,locName,status,objective;}
 public static class Fleet{
  public String id,name,commanderId,commanderShipId,commanderName,commanderPortrait,status=HOLDING,homeId,homeName,destId,destName;
  public List<String> shipIds=new ArrayList<String>();
  public Map<String,String> shipNames=new LinkedHashMap<String,String>(),shipSprites;
  /** Ships that left this fleet other than by rejoining (for the later recovery phase); ids and names only. */
  public Map<String,String> lostShips=new LinkedHashMap<String,String>();
  public float budget,spent,rate,graceDay=-1,lastRemind,nextResupply,lastReheading;public float lastTripNote=-100f;public List<String> salvaged,forSale;public int shipsStored,shipsSold,shipsScrapped,swaps;public float fundedByYou;public List<Float> retreatDays;public Map<String,Integer> legFails;public Map<String,Float> skipLegs;public float lastFullness,nextShopping,spentOnShips,lastShopNote=-100f;public int shipsBought;public boolean lowWarned;public long created;
  public int missing;
  public List<Event> history=new ArrayList<Event>();
  /** The current objective (a sweep). The directed-fleet fields below (standing, huntDays, patrolIndex, dwell, budget, rate, graceDay, lowWarned) are no longer used; they stay so older saves still load. */
  public String objType,objId,objName,standing="hold",carried;public float huntDays;
  /** A Trader's current run: what it is hauling, where it buys and sells, what the goods cost, and whether they are for the base's storage (stock) or for sale. */
  public String tradeCommodity,tradeBuyId,tradeBuyName,tradeSellId,tradeSellName,tradeLeg;public int tradeQty,runs,delivered;public float tradeCost,tradeProfit;public boolean tradeStock;public boolean fuelLimited;public int stockStreak;public float nextGrow;public String bountyName;public float bountyReward,bountyDays;public int bounties;
  public int patrolIndex;public float dwell,clearDays,lastSnap=-100f;public boolean engaged;
  /** A Trader's ship run from a Sale Dock: the ships aboard to sell (not the fleet's own), the dock they came from, the market it sells at, and what it has sold for you. */
  public List<String> saleCargo;public String saleDockId,saleDockName,saleMarketId,saleMarketName;public int dockShipsSold;public float dockSales,dockKept;
  /** Sweep mission: targets still to visit, the one being travelled to, things that need the player, and what was done. */
  public Map<String,String> captains=new HashMap<String,String>();public List<String> queue,requests=new ArrayList<String>(),requestIds=new ArrayList<String>();public String legId;public int swept,shipsTaken;
  public List<Order> orders=new ArrayList<Order>();public List<Msg> outbox=new ArrayList<Msg>();public Known known=new Known();
  /** Link to the player as last assessed: connected, delayed or disconnected, and the one-way delay in days. */
  public String link=FleetComms.CONNECTED;public float delay,lastContact;
  /** The registry knows a fleet is lost at lostDay; the player learns at lostKnownDay (at once in contact, otherwise after a silence). */
  public float lostDay=-1,lostKnownDay=-1;public boolean lostAnnounced,settled;public String lostText;
  /** Autonomous fleets (#83, #88): role is null for a prepaid, directed fleet. phase is "out", "home" or "rest"; purse is the fleet's own money. */
  public String role,baseId,baseName,phase;public float cut=FleetSettings.defaultCut(),purse,restUntil,earned,kept;public int trips;public boolean baseLost,standDown,noTargets;public Map<String,Float> avoid=new HashMap<String,Float>();
  public boolean auto(){return role!=null;}
  public Map<String,ShipInfo> info=new LinkedHashMap<String,ShipInfo>();public String lastLoc,lastLocName;public float lastX,lastY;
  public boolean active(){return !LOST.equals(status)&&!DISBANDED.equals(status);}
  /** What the player may still believe is active: a fleet the registry has lost, but the player has not yet been told about. */
  public boolean shownActive(){return active()||(LOST.equals(status)&&!lostAnnounced);}
 }
 /** What the registry remembers about a ship in a fleet, so a loss can be handled even after a reload. */
 public static class ShipInfo{public String hull,variant,captainId,captainName,name;public boolean prot;}
 /** A protected ship lost by a fleet and left as a persistent derelict. state: wreck, recovered or lost. knownDay is -1 until the player learns of it. */
 public static class Wreck{
  public String id,shipId,shipName,hull,variant,fleetId,fleetName,state="wreck",entityId,locId,locName,how;public float x,y,day=-1,knownDay=-1;public boolean prot;public int spawnTries;
 }
 /** A captain left behind by a lost ship. state: missing, returning, home, aboard, rescued, dead; waiting = no berth in the player's fleet yet. */
 public static class Captain{
  public String id,personId,name,portrait,shipName,fleetId,fleetName,personality,state="missing",circumstance,locId,locName,aboard,homeName;
  public float x,y,day,hideUntil,eta,knownDay=-1,returnedDay=-1;public boolean waiting,prot;
 }
 public static class State{public int version=3,next=1,nextOrder=1,nextWreck=1,nextCaptain=1;public float day;public List<Fleet> fleets=new ArrayList<Fleet>();public List<Wreck> wrecks=new ArrayList<Wreck>();public List<Captain> captains=new ArrayList<Captain>();public List<Poi> pois=new ArrayList<Poi>();public List<Fallen> fallen=new ArrayList<Fallen>();}
 /** What is kept of a lost fleet: its final service record and last log entries, shown under Fallen fleets (see FleetMemorial). */
 public static class Fallen{
  public String id,name,role,commanderName,commanderPortrait,baseName,lostWhen,lostText,lastLocName;public float lostDay,earned,kept,tradeProfit,dockSales,dockKept,fundedByYou;
  public int trips,swept,shipsTaken,bounties,runs,delivered,dockShipsSold,shipsStored,shipsSold,shipsScrapped,shipsLost;public List<String> ships;public List<Event> entries;
 }

/** A place a fleet found and left for the player to decide about. It stays listed until it is dealt with. */
 public static final class Poi{public String entityId,name,why,foundBy;public float day;}
 /** Noted when a fleet flags something for the player; one entry per place. */
 static void notePoi(Fleet f,Outcome o){
  State s=state();if(s==null||o==null||o.requestId==null)return;if(s.pois==null)s.pois=new ArrayList<Poi>();
  for(Poi p:s.pois)if(o.requestId.equals(p.entityId))return;
  Poi p=new Poi();p.entityId=o.requestId;p.why=o.request;p.name=o.request;p.foundBy=f==null?null:f.name;p.day=now();s.pois.add(p);
 }
 /** Places still waiting for the player: those whose target still exists and has not been dealt with. */
 public static List<Poi> pois(){
  State s=state();List<Poi> out=new ArrayList<Poi>();if(s==null||s.pois==null)return out;
  for(Iterator<Poi> it=s.pois.iterator();it.hasNext();){Poi p=it.next();if(world==null||world.poiOpen(p.entityId))out.add(p);else it.remove();}
  return out;
 }
 /** What a visit achieved: done = the target was resolved (and cannot be again); carried = what the fleet now carries. */
 public static final class Outcome{
  public final boolean done;public final String text,carried;public int scrapped;public List<String> decisions=new ArrayList<String>();public String shipId,shipName,request,requestId;public List<String[]> ships=new ArrayList<String[]>();
  public Outcome(boolean done,String text,String carried){this.done=done;this.text=text;this.carried=carried;}
 }
 /** What docking at the base achieved: ok = the haul could be stored; value = what was hauled; keptCredits = the fleet's cut. */
 /** What a trip to a system needs, against what the fleet has: fuel for the round trip and supplies for the journey and the sweep, each with a margin. */
 public static final class Trip{public float ly,fuel,supplies,fuelHave,suppliesHave,fuelCap,days;public boolean enough(){return fuelHave>=fuel&&suppliesHave>=supplies;}}
 /** Fuel and supplies taken to cover a trip: from the base's storage first, then bought from the purse. */
 /** A ship bought for the fleet. */
 public static final class Bought{public String id,name,hull;}
 public static final class ShipDrop{public List<String> ids=new ArrayList<String>(),names=new ArrayList<String>();public float credits;public String where;}
 public static final class Provision{public float spent;public String text="";}
 public static final class Dock{public boolean ok;public float value,keptCredits,fullness;public String stored="",text="";}
 /** A place a fleet can be sent. */
 public static final class Place{
  public final String id,name;public Place(String id,String name){this.id=id;this.name=name;}
 }
 /** Where a fleet is, as a place on the map. */
 public static final class Position{
  public final String locId,locName;public final float x,y;
  public Position(String locId,String locName,float x,float y){this.locId=locId;this.locName=locName;this.x=x;this.y=y;}
 }
 /** The live campaign fleet behind a record. */
 public interface Handle{
  /** The communications link between this fleet and the player right now. */
  FleetComms.Link link();
  /** Hostile strength near the fleet compared with its own. */
  FleetDoctrine.Threat threat();
  FleetDoctrine.Condition condition();
  /** The commander's personality id (vanilla: timid, cautious, steady, aggressive, reckless). */
  String personality();
  /** The nearest friendly place to fall back to. */
  Place fallback();
  /** True when the fleet is docked at a friendly market. */
  boolean docked();
  /** Buys supplies and fuel and repairs at the current market, spending at most this many credits. Returns what it spent. */
  float resupply(float maxCredits);
  /** Engage opportunistically (true) or avoid combat (false). */
  void posture(boolean engage);
  /** Visits a target at the fleet's position: a sweep stop is salvaged if the fleet can, otherwise it is only scouted and left intact. */
  Outcome visit(String kind,String targetId);
  /** As {@link #visit(String,String)} for an autonomous fleet: derelict ships are valued and dealt with by FleetSalvage; held lists the ships it already carries as stock. */
  default Outcome visit(String kind,String targetId,List<String> held){return visit(kind,targetId);}
  /** Surveys the system's planets with what the fleet carries; returns a report line. */
  String survey(String systemId);
  Position position();
  boolean alive();
  List<FleetMemberAPI> members();
  /** True when the fleet has reached the place it was last sent to (or has no assignment left). */
  boolean arrived();
  /** True when the game has left the fleet with no orders at all (its target vanished, or something cleared them), so it drifts. Real fleets only. */
  default boolean idle(){return false;}
  void sendTo(Place place);
  void hold();
  /** Makes sure the named person is the fleet's commander, captaining the flagship, and recorded as an officer. Safe to call often. */
  void ensureCommander(String personId,String shipId);
  /** Puts every recorded human captain (ship id to person id) back on their ship if the game has dropped them. */
  void ensureCaptains(Map<String,String> captains);
  boolean nearPlayer();
  String where();
  /** The campaign entity to mark on the map, or null when there is none. */
  com.fs.starfarer.api.campaign.SectorEntityToken token();
  /** Moves every ship back into the player's fleet and removes the campaign fleet. */
  boolean returnToPlayer();
  /** Moves ships (and the people aboard) from the player's fleet into this one. False if the game would not do it. */
  default boolean addShips(List<FleetMemberAPI> ships){return true;}
  /** At the base: unloads the haul into the base's storage, keeping the given share of its value as credits. Working stock stays aboard. */
  default Dock dock(String baseId,float cut){return new Dock();}
  /** What a sweep of that system would cost this fleet from its base, or null when it cannot be worked out. */
  default Trip plan(String baseId,String systemId){return null;}
  /** How far from its base this fleet can work: about 75% of the round trip its fuel tanks allow. */
  default float rangeLY(){return 12f;}
  /** Ships for sale within reach of the base, fitted and priced. */
  /** The ships of the fleet that could be sold in a swap (never the commander's or a captained ship), valued as the buying rules value them; price is what each would fetch. */
  default List<FleetShopping.Candidate> fleetShips(){return new ArrayList<FleetShopping.Candidate>();}
  default List<FleetShopping.Candidate> offers(String baseId,float maxLY){return new ArrayList<FleetShopping.Candidate>();}
  /** Buys the ship, fits it, crews it and adds it to the fleet. Null if it could not be done. */
  default Bought buyShip(String baseId,String key){return null;}
  /** What the fleet's ships cost to keep supplied for a month, in credits. */
  default float upkeepMonth(){return 0f;}
  /** Moves the named recovered ships from the fleet into the base's storage; returns the ones that went. */
  default ShipDrop unloadShips(String baseId,List<String> memberIds){return new ShipDrop();}
  /** Sells the named ships to a friendly market with an open submarket: the base's own, else the nearest in reach. The player gets (1 - cut) of the price; the returned credits are the whole price. */
  default ShipDrop sellShips(String baseId,List<String> memberIds,float maxLY,float cut){return new ShipDrop();}
  /** Traders: takes up to max ships from the Sale Dock at the market into the fleet, as cargo to sell; credits is what they are worth. */
  default ShipDrop collectShips(String marketId,int max){return new ShipDrop();}
  /** Traders: puts the named ships from the fleet into the Sale Dock at the market (an unsold run); returns the ones that went. */
  default ShipDrop returnShips(String marketId,List<String> memberIds){return new ShipDrop();}
  /** Brings fuel and supplies up to what a trip needs: from the base's storage, then from the purse (at most maxCredits). */
  default Provision provision(String baseId,float fuel,float supplies,float maxCredits){return new Provision();}
  /** Traders: what markets within reach of the base sell and buy, per commodity. */
  default List<FleetTrade.Quote> quotes(String baseId,float maxLY){return new ArrayList<FleetTrade.Quote>();}
  /** Traders: the base prices of the stock commodities, to refuse a stock run bought at a silly price. */
  default Map<String,Float> basePrices(){return new HashMap<String,Float>();}
  /** Traders: how much of each stock commodity the base's storage holds. */
  default Map<String,Integer> stored(String baseId){return new HashMap<String,Integer>();}
  /** Traders: free cargo space aboard, in units. */
  default int cargoRoom(){return 0;}
  /** Traders: fuel the fleet burns per light year, and its tank size. 0 when unknown. */
  default float fuelPerLY(){return 0f;}
  default float fuelCap(){return 0f;}
  /** Traders: buys up to qty at the market for at most maxCredits, into the fleet's cargo. */
  default FleetTrade.Deal buy(String marketId,String commodity,int qty,float maxCredits){return new FleetTrade.Deal(0,0f);}
  /** Traders: sells up to qty of what the fleet carries at the market. */
  default FleetTrade.Deal sell(String marketId,String commodity,int qty){return new FleetTrade.Deal(0,0f);}
  /** Traders: moves up to qty from the fleet's cargo into the base's storage; returns the units that went. */
  default int deposit(String baseId,String commodity,int qty){return 0;}
  /** One line on what the base's storage holds, for the fleet log. */
  /** Privateers: the active bounties within reach of the base, with the strength of each target against this fleet's. */
  default List<FleetBounty.Target> bounties(String baseId,float maxLY){return new ArrayList<FleetBounty.Target>();}
  /** Privateers: sets the fleet after this target (and watches it, to know who killed it). False when the target cannot be chased. */
  default boolean chase(String targetId){return false;}
  /** Privateers: "alive", "won" (the fleet beat the target) or "gone" (it is dead by another hand, or has despawned). */
  default String bountyState(String targetId){return "alive";}
  /** One line on how the hunt is going: where the target is, how far off, and what the fleet is doing about it. Empty when unknown. */
  default String huntStatus(String targetId){return "";}
  default String storageReport(String baseId){return "";}
  /** At the base: takes supplies, fuel and heavy machinery from the base's storage up to what the fleet should keep aboard. Returns a report line, or "". */
  default String restock(String baseId){return "";}
 }
 /** Everything FleetCommand needs from the game. Replaced in tests. */
 public interface World{
  boolean enabled();
  long timestamp();
  /** Days since a timestamp taken from timestamp(). */
  default float daysSince(long ts){return 0f;}
  String date();
  /** Writes a line to the game log, so a fleet that goes missing can be traced afterwards. */
  default void warn(String text){}
  /** True while the place still exists and has not been dealt with. */
  default boolean poiOpen(String entityId){return true;}
  /** Where the place is, in words, for the points of interest list. */
  default String poiWhere(String entityId){return null;}
  /** The sprite the object is drawn with in campaign view (a derelict ship shows its hull), or null when there is none to show. */
  default String poiIcon(String entityId){return null;}
  float days(float seconds);
  float credits();
  void charge(float credits);
  void refund(float credits);
  List<FleetMemberAPI> playerShips();
  FleetMemberAPI flagship();
  Place nearestPlace();
  /** A place by id, or null. */
  Place place(String id);
  /** The place in a system the sweep starts from. */
  Place sweepPlace(String systemId);
  /** Ids of everything worth visiting in the system, known or hidden; the fleet finds hidden things by going there. */
  List<String> sweepTargets(String systemId);
  /** True when a sweep target is too far from the middle of its system to be worth the journey (some mods put stations a million units out), or lies in or near an event horizon, or the run to it does. */
  default boolean tooFar(String targetId){return false;}
  /** Leaves a persistent, discoverable derelict for a lost protected ship at the wreck's position. The live ship is used when known, otherwise its stored variant. Returns the entity id, or null. */
  String spawnWreck(Wreck w,FleetMemberAPI live);
  /** "present", "found" (present and the player has found it) or "gone". */
  String wreckStatus(String entityId);
  /** The person behind a captain id, kept across saves, or null. */
  PersonAPI person(String id);
  void keepPerson(PersonAPI p);
  /** Gives the officer to the player's fleet if there is room. */
  boolean giveOfficer(String personId);
  /** True when the player's fleet is within range of the spot (same location only). */
  boolean playerNear(String locId,float x,float y,float range);
  /** Days a lone captain needs to reach friendly space from the spot. */
  float journeyDays(String locId,float x,float y);
  /** True for ships that must never be lost for good. */
  boolean protectedShip(FleetMemberAPI m);
  /** True when this ship is now in the player's own fleet (a fleet that merged back is not a fleet that was destroyed). */
  default boolean withPlayer(String shipId){return false;}
  /** A map token at the given spot, for the last-known marker. */
  com.fs.starfarer.api.campaign.SectorEntityToken markerAt(String locId,float x,float y);
  /** Takes the ships out of the player's fleet into a new campaign fleet carrying the id. Returns null if that failed. */
  Handle spawn(String fleetId,String name,List<FleetMemberAPI> ships,PersonAPI commander);
  Handle find(String fleetId);
  void tell(String text);
  /** Publishes a message on the campaign screen with the commander's portrait; opens the fleet's Intel entry when clicked. */
  default void announce(String fleetId,String portrait,String text){tell(text);}
  /** Friendly markets with storage the player can use: valid bases for autonomous fleets. */
  default List<Place> bases(){return new ArrayList<Place>();}
  /** The base with this id, or null when it is no longer a valid base (lost, hostile or without storage). */
  default Place base(String id){return null;}
  /** Systems within reach of the base that still have something to explore, nearest the base first. */
  /** Systems with something left to explore, nearest first, within maxLY light years of the base. */
  default List<Place> exploreSystems(String baseId,float maxLY){return new ArrayList<Place>();}
  /** Sale Docks within maxLY of the base that hold ships, with what they hold. */
  default List<FleetSaleDock.Dock> saleDocks(String baseId,float maxLY){return new ArrayList<FleetSaleDock.Dock>();}
  /** The nearest friendly market with an open market within maxLY of the place (the place itself if it has one), to sell ships at; null when none. */
  default Place saleMarket(String fromId,float maxLY){return null;}
  /** Adds a Sale Dock to every market where you can use storage while want is true; removes empty ones while it is false. */
  default void ensureSaleDocks(boolean want){}
  /** Share of a Sale Dock sale the Trader keeps (mod menu). */
  default float saleCommission(){return FleetSaleDock.DEFAULT_COMMISSION_PCT/100f;}
 }
 public static World world=new FleetCommandWorld();
 /** Monthly upkeep in credits of one ship. Replaceable in tests. */
 public static java.util.function.Function<FleetMemberAPI,Float> upkeep=new java.util.function.Function<FleetMemberAPI,Float>(){
  public Float apply(FleetMemberAPI m){
   try{float supplies=m.getStats().getSuppliesPerMonth().getModifiedValue();float price=Global.getSettings().getCommoditySpec("supplies").getBasePrice();return Math.max(0,supplies*price);}
   catch(Throwable t){return 0f;}
  }
 };
 public static boolean enabled(){try{return world.enabled();}catch(Throwable t){return false;}}

 // ---- storage -----------------------------------------------------------------------------------
 public static State state(){
  if(Global.getSector()==null)return null;
  Map<String,Object> data=Global.getSector().getPersistentData();if(data==null)return null;
  Object value=data.get(KEY);
  if(!(value instanceof State)){value=new State();data.put(KEY,value);}
  return normalise((State)value);
 }
 static State normalise(State s){
  if(s.fleets==null)s.fleets=new ArrayList<Fleet>();
  for(Fleet f:s.fleets){
   if(f.shipIds==null)f.shipIds=new ArrayList<String>();if(f.shipNames==null)f.shipNames=new LinkedHashMap<String,String>();
   if(f.lostShips==null)f.lostShips=new LinkedHashMap<String,String>();if(f.history==null)f.history=new ArrayList<Event>();if(f.status==null)f.status=HOLDING;
   if(f.avoid==null)f.avoid=new HashMap<String,Float>();
   if(f.orders==null)f.orders=new ArrayList<Order>();if(f.outbox==null)f.outbox=new ArrayList<Msg>();if(f.known==null)f.known=new Known();if(f.standing==null)f.standing="hold";if(f.link==null)f.link=FleetComms.CONNECTED;
  }
  if(s.wrecks==null)s.wrecks=new ArrayList<Wreck>();if(s.captains==null)s.captains=new ArrayList<Captain>();
  for(Fleet f:s.fleets)if(f.info==null)f.info=new LinkedHashMap<String,ShipInfo>();
  if(s.version<3)s.version=3;
  return s;
 }
 public static Fleet get(String id){State s=state();if(s==null||id==null)return null;for(Fleet f:s.fleets)if(id.equals(f.id))return f;return null;}
 public static List<Fleet> fleets(){State s=state();return s==null?new ArrayList<Fleet>():new ArrayList<Fleet>(s.fleets);}
 /** True while a ship belongs to an active fleet: other systems must not treat it as lost (AI subroutines, personalities). */
 public static boolean holds(String shipId){
  State s=Global.getSector()==null?null:state();if(s==null||shipId==null)return false;
  for(Fleet f:s.fleets)if(f.active()&&f.shipIds.contains(shipId))return true;
  return false;
 }

 // ---- eligibility ---------------------------------------------------------------------------------
 /** A commander is a human officer: not the player, not an AI core, and captaining the given ship. */
 public static boolean eligibleCommander(FleetMemberAPI ship){
  if(ship==null||ship.isFighterWing()||ship.isStation())return false;
  PersonAPI c=ship.getCaptain();
  return c!=null&&!c.isAICore()&&!c.isPlayer()&&c.getId()!=null&&!c.isDefault();
 }
 /** Ships that can be sent: not the flagship, not fighter wings, not already in a fleet. */
 public static List<FleetMemberAPI> available(){
  List<FleetMemberAPI> out=new ArrayList<FleetMemberAPI>();FleetMemberAPI flag=world.flagship();
  for(FleetMemberAPI m:world.playerShips()){
   if(m.isFighterWing()||m.isStation()||m==flag||holds(m.getId()))continue;
   out.add(m);
  }
  return out;
 }
 /** Captains among the given ships who may command. */
 public static List<FleetMemberAPI> commanders(List<FleetMemberAPI> ships){
  List<FleetMemberAPI> out=new ArrayList<FleetMemberAPI>();for(FleetMemberAPI m:ships)if(eligibleCommander(m))out.add(m);return out;
 }
 // ---- creation ------------------------------------------------------------------------------------
 /** The rules every fleet shares: the ships, and a human commander among them. */
 static String checkShips(List<FleetMemberAPI> ships,FleetMemberAPI commanderShip){
  if(!enabled())return "Fleet Command is switched off in the mod settings.";
  if(ships==null||ships.isEmpty())return "Choose at least one ship.";
  Set<String> seen=new HashSet<String>();FleetMemberAPI flag=world.flagship();
  for(FleetMemberAPI m:ships){
   if(m.isFighterWing()||m.isStation())return m.getShipName()+" cannot join a fleet.";
   if(m==flag)return "The flagship cannot be sent away.";
   if(!seen.add(m.getId()))return m.getShipName()+" was chosen twice.";
   if(holds(m.getId()))return m.getShipName()+" is already in a fleet.";
   if(!world.playerShips().contains(m))return m.getShipName()+" is not in your fleet.";
  }
  if(commanderShip==null||!ships.contains(commanderShip)||!eligibleCommander(commanderShip))return "A commander is required: a human officer who captains one of the chosen ships.";
  return null;
 }
 /** Returns an error text, or null when these ships, commander and base would make a valid autonomous fleet. */
 public static String checkAutonomous(List<FleetMemberAPI> ships,FleetMemberAPI commanderShip,Place base){
  String e=checkShips(ships,commanderShip);if(e!=null)return e;
  if(base==null||world.base(base.id)==null)return "Choose a base: a friendly market where you can use storage.";
  return null;
 }
 /** Creates an autonomous Explorer fleet that works out of a base and keeps a share of what it finds. No prepaid budget. */
 public static String createAutonomous(String name,List<FleetMemberAPI> ships,FleetMemberAPI commanderShip,Place base){return createAutonomous(name,ships,commanderShip,base,EXPLORER);}
 /** As above for a chosen role: Explorer or Trader. */
 public static String createAutonomous(String name,List<FleetMemberAPI> ships,FleetMemberAPI commanderShip,Place base,String role){
  if(!EXPLORER.equals(role)&&!TRADER.equals(role)&&!PRIVATEER.equals(role))return "Unknown fleet role.";
  String error=checkAutonomous(ships,commanderShip,base);if(error!=null)return error;
  State s=state();if(s==null)return "No campaign is loaded.";
  Fleet f=new Fleet();f.id="fc"+s.next;
  PersonAPI commander=commanderShip.getCaptain();
  f.name=name==null||name.trim().isEmpty()?"Fleet "+s.next:name.trim();
  for(FleetMemberAPI m:ships){PersonAPI c=m.getCaptain();if(c!=null&&!c.isDefault()&&!c.isAICore()&&!c.isPlayer()&&c.getId()!=null)f.captains.put(m.getId(),c.getId());}
  f.commanderId=commander.getId();f.commanderShipId=commanderShip.getId();f.commanderName=commander.getNameString();try{f.commanderPortrait=commander.getPortraitSprite();}catch(RuntimeException ignored){}f.created=world.timestamp();
  for(FleetMemberAPI m:ships){f.shipIds.add(m.getId());f.shipNames.put(m.getId(),m.getShipName());}
  Place home=world.nearestPlace();if(home!=null){f.homeId=home.id;f.homeName=home.name;}
  {Place b=world.base(base.id);f.role=role;f.baseId=b.id;f.baseName=b.name;f.homeId=b.id;f.homeName=b.name;f.standing="home";f.cut=FleetSettings.defaultCut();f.phase="home";}
  // Register first so the ships count as held while they move; undo cleanly if the game refuses.
  s.next++;s.fleets.add(f);
  Handle h;try{h=world.spawn(f.id,f.name,new ArrayList<FleetMemberAPI>(ships),commander);}catch(RuntimeException e){h=null;}
  if(h==null){s.fleets.remove(f);return "The fleet could not be created.";}
  h.ensureCommander(f.commanderId,f.commanderShipId);h.ensureCaptains(f.captains);
  FleetCommandIntel.sync();
  startRecall(f,h,"Setting out.");
  f.known.any=true;f.known.day=now();f.known.when=world.date();f.known.status=f.status;f.known.budget=f.purse;f.known.ships=ships.size();
  log(f,roleName(f.role)+" fleet formed with "+ships.size()+" ship"+(ships.size()==1?"":"s")+" under "+f.commanderName+". Base: "+f.baseName+". It pays its own way and keeps "+Math.round(f.cut*100)+"% of "+(TRADER.equals(f.role)?"its trading profit; the rest comes to you. It keeps the base stocked first.":PRIVATEER.equals(f.role)?"the bounties it collects; the rest comes to you. It only takes targets it expects to beat.":"what it finds; the rest is stored at the base.")+" Send it to the base, or let it set out from where it is.");
  return null;
 }

 // ---- communications ------------------------------------------------------------------------------
 static float now(){State s=state();return s==null?0f:s.day;}
 /** Player-side note: something the player did or can see for themselves. Not delayed. */
 static void log(Fleet f,String text){
  Event e=new Event();e.ts=world.timestamp();e.when=world.date();e.text=text;f.history.add(e);
  while(f.history.size()>FleetSettings.historyLimit())f.history.remove(0);
 }
 static void note(Fleet f,String text){log(f,text);}
/** At the base: clears routine log entries older than the "log keep days" setting, so a long-lived fleet does not bloat the save. */
 static void clearOldLog(Fleet f){
  if(f.history==null||f.history.isEmpty())return;
  int before=f.history.size();
  for(java.util.Iterator<Event> it=f.history.iterator();it.hasNext();){Event e=it.next();if(FleetLogRules.expired(e.text,world.daysSince(e.ts)))it.remove();}
  int cleared=before-f.history.size();
  if(cleared>0)world.warn("Fleet Command: cleared "+cleared+" routine log entries older than "+(int)FleetSettings.logKeepDays()+" days from "+f.name+".");
 }
 /** Drops the records of fleets that are over (disbanded, or lost and announced), so they stop taking space in the save. */
 static void pruneFleets(){
  State s=state();if(s==null)return;
  for(java.util.Iterator<Fleet> it=s.fleets.iterator();it.hasNext();){Fleet f=it.next();if(!f.shownActive()&&(DISBANDED.equals(f.status)||f.lostAnnounced)){if(LOST.equals(f.status))FleetMemorial.record(f);it.remove();}}
 }
 static float lastPrune=-10f;
 /** Gives ships from your fleet to one of your fleets that is next to you. A returned captain goes back aboard their own ship. */
 public static String transfer(String fleetId,List<FleetMemberAPI> ships){
  Fleet f=get(fleetId);if(f==null||!f.active()||!f.auto())return "That fleet cannot take ships.";
  if(!canReabsorb(f))return "The fleet must be next to your fleet to take ships.";
  if(ships==null||ships.isEmpty())return "No ships chosen.";
  List<FleetMemberAPI> open=available();
  for(FleetMemberAPI m:ships)if(!open.contains(m))return m.getShipName()+" cannot be sent: it is the flagship, a wing, or already in a fleet.";
  if(ownShips(f)+ships.size()>FleetSettings.maxShips())return "The fleet can have at most "+FleetSettings.maxShips()+" ships; it has "+ownShips(f)+".";
  Handle h=world.find(f.id);if(h==null||!h.alive())return "The fleet cannot be reached.";
  List<String> reunited=new ArrayList<String>();
  for(FleetMemberAPI m:ships){
   PersonAPI c=m.getCaptain();
   if(c!=null&&!c.isDefault()&&!c.isAICore()&&!c.isPlayer())continue;
   String pid=FleetRecovery.returnedCaptainFor(f.id,m.getShipName());if(pid==null)continue;
   PersonAPI p=world.person(pid);if(p==null)continue;
   boolean busy=false;for(FleetMemberAPI o:world.playerShips())if(o!=m&&o.getCaptain()==p)busy=true;
   if(busy)continue;
   m.setCaptain(p);reunited.add(p.getNameString()+" with "+m.getShipName());
  }
  List<FleetMemberAPI> moving=new ArrayList<FleetMemberAPI>(ships);
  if(!h.addShips(moving))return "The ships could not be transferred.";
  StringBuilder names=new StringBuilder();
  for(FleetMemberAPI m:moving){
   PersonAPI c=m.getCaptain();if(c!=null&&!c.isDefault()&&!c.isAICore()&&!c.isPlayer()&&c.getId()!=null)f.captains.put(m.getId(),c.getId());
   f.shipIds.add(m.getId());f.shipNames.put(m.getId(),m.getShipName());names.append(names.length()==0?"":", ").append(m.getShipName());
  }
  h.ensureCaptains(f.captains);
  log(f,"Took on "+moving.size()+" ship"+(moving.size()==1?"":"s")+" from you: "+names+"."+(reunited.isEmpty()?"":" Back aboard: "+reunited.toString().replace("[","").replace("]","")+"."));
  return null;
 }
 static float due(Fleet f){return f.link.equals(FleetComms.DISCONNECTED)?-1f:now()+(f.link.equals(FleetComms.CONNECTED)?0f:f.delay);}
 /** A fleet-side event. It reaches the player only through the link: at once, after the delay, or when contact returns. */
 static void report(Fleet f,String text){report(f,text,false);}
 /** A report that is also published on the campaign screen with the commander's portrait: a fleet back at its base, or an emergency. Everything else goes to the fleet log only. */
 static void alert(Fleet f,String text){report(f,text,true);}
 static boolean tickerNext;
 static void report(Fleet f,String text,boolean ticker){
  ticker|=tickerNext;tickerNext=false;
  Msg m=new Msg();m.kind="event";m.ticker=ticker;m.text=text;m.ts=world.timestamp();m.when=world.date();m.day=now();m.deliverDay=due(f);f.outbox.add(m);
 }
 static void snapshot(Fleet f,Handle h){
  Msg m=new Msg();m.kind="snap";m.ts=world.timestamp();m.when=world.date();m.day=now();m.deliverDay=due(f);
  Position p=h.position();if(p!=null){m.locId=p.locId;m.locName=p.locName;m.x=p.x;m.y=p.y;}
  m.status=f.status;m.objective=objective(f);m.budget=f.purse;m.rate=0f;m.ships=f.shipIds.size();f.outbox.add(m);f.lastSnap=now();
 }
 /** Reads the link, notes transitions and releases held messages and orders when contact returns. */
 public static void refreshLink(Fleet f,Handle h){
  FleetComms.Link l=h.link();String was=f.link;f.link=l.state;f.delay=l.delay;
  if(!l.disconnected())f.lastContact=now();
  if(FleetComms.DISCONNECTED.equals(was)&&!l.disconnected()){
   note(f,"Contact restored. Held reports and orders are now moving.");
   float at=now()+l.delay;
   for(Msg m:f.outbox)if(m.deliverDay<0)m.deliverDay=at;
   for(Order o:f.orders)if("pending".equals(o.status)&&o.deliverDay<0)o.deliverDay=at;
  }else if(!FleetComms.DISCONNECTED.equals(was)&&l.disconnected()){
   note(f,"Out of contact. The commander continues on the last orders.");
  }
 }
 static void deliverMessages(Fleet f){
  float t=now();
  for(Msg m:new ArrayList<Msg>(f.outbox)){
   if(m.deliverDay<0||m.deliverDay>t+1e-4f)continue;
   f.outbox.remove(m);
   if("snap".equals(m.kind)){
    if(f.known.any&&m.day<f.known.day)continue;
    Known k=f.known;k.any=true;k.day=m.day;k.when=m.when;k.x=m.x;k.y=m.y;k.locId=m.locId;k.locName=m.locName;k.status=m.status;k.objective=m.objective;k.budget=m.budget;k.rate=m.rate;k.ships=m.ships;
    continue;
   }
   Event e=new Event();e.ts=m.ts;e.when=m.when;e.text=m.text;
   if(t-m.day>1e-3f)e.received=world.date();
   f.history.add(e);while(f.history.size()>FleetSettings.historyLimit())f.history.remove(0);
   if(m.ticker)world.announce(f.id,f.commanderPortrait,"Fleet Command: "+f.name+" - "+m.text);
  }
 }
 /** What the fleet is doing, as text. */
 public static String objective(Fleet f){
  if("sweep".equals(f.objType))return "sweep "+(f.objName==null?"?":f.objName);
  if("trade".equals(f.objType))return (f.tradeStock?"stock the base with ":"trade ")+(f.tradeCommodity==null?"goods":f.tradeCommodity.replace('_',' '));
  if("bounty".equals(f.objType))return "hunt "+(f.bountyName==null?"a bounty target":f.bountyName);
  if(SHIP_RUN.equals(f.objType))return "sell your ships from the Sale Dock at "+(f.saleDockName==null?"?":f.saleDockName);
  return null;
 }
 /** Pending orders, oldest first. */
 public static List<Order> pending(Fleet f){List<Order> out=new ArrayList<Order>();for(Order o:f.orders)if("pending".equals(o.status))out.add(o);return out;}

 // ---- orders --------------------------------------------------------------------------------------
 static boolean orderable(Fleet f){return f!=null&&f.shownActive();}
 static String gate(Fleet f){
  if(!orderable(f))return "That fleet cannot take orders.";
  if(!enabled())return "Fleet Command is switched off in the mod settings.";
  return null;
 }
 /** Queues an order. It reaches the fleet at once when connected, after the delay when delayed, and only when contact returns otherwise. */
 static String issue(Fleet f,String type,String a,String b,String text,float amount){return issue(f,type,a,b,null,text,amount);}
 static String issue(Fleet f,String type,String a,String b,String c,String text,float amount){
  Handle h=world.find(f.id);if(h!=null&&h.alive())refreshLink(f,h);
  State s=state();
  Order o=new Order();o.id="o"+s.nextOrder++;o.type=type;o.a=a;o.b=b;o.c=c;o.text=text;o.amount=amount;o.sentDay=now();o.sentWhen=world.date();o.deliverDay=due(f);
  f.orders.add(o);
  int done=0;for(int i=f.orders.size()-1;i>=0;i--)if(!"pending".equals(f.orders.get(i).status)&&++done>ORDER_LIMIT)f.orders.remove(i);
  log(f,"Order sent: "+text+(o.deliverDay<0?" (no contact; it waits)":o.deliverDay>now()+1e-4f?" (arrives in "+String.format("%.1f",o.deliverDay-now())+" days)":"."));
  if(h!=null&&h.alive())deliverOrders(f,h);
  return null;
 }
 static void deliverOrders(Fleet f,Handle h){
  float t=now();
  for(Order o:new ArrayList<Order>(f.orders)){
   if(!"pending".equals(o.status)||o.deliverDay<0||o.deliverDay>t+1e-4f)continue;
   o.status="delivered";o.deliveredWhen=world.date();execute(f,h,o);
  }
 }
 static void execute(Fleet f,Handle h,Order o){
  f.missing=0;
  if("recall".equals(o.type)){
   f.objType=null;f.objId=null;f.objName=null;f.standDown=true;startRecall(f,h,"Recall received. It will unload at the base and stand down.");
  }else if("base".equals(o.type)){
   Place b=world.base(o.a);
   if(b==null){report(f,"Order not carried out: "+o.b+" is not a valid base.");return;}
   f.baseId=b.id;f.baseName=b.name;f.homeId=b.id;f.homeName=b.name;f.baseLost=false;f.objType=null;f.objId=null;f.objName=null;f.queue=null;f.legId=null;
   startRecall(f,h,"New base: "+b.name+".");
  }else if("cut".equals(o.type)){
   f.cut=FleetBase.clampCut(o.amount);report(f,"New terms: the fleet keeps "+Math.round(f.cut*100)+"% of "+(TRADER.equals(f.role)?"its trading profit.":PRIVATEER.equals(f.role)?"the bounties it collects.":"what it finds."));
  }else if("standdown".equals(o.type)){
   f.standDown="1".equals(o.a);f.noTargets=false;if(!f.standDown&&f.restUntil>now())f.restUntil=now();
   report(f,f.standDown?"Standing down at the base. It will not set out until told to resume.":"Resuming exploration.");
  }
 }
 /** Starts a sweep of a system: false when it cannot be swept. */
 static boolean beginSweep(Fleet f,Handle h,String systemId,String systemName){
  Place p=world.sweepPlace(systemId);if(p==null)return false;
  f.objType="sweep";f.objId=systemId;f.objName=systemName;f.queue=null;f.legId=null;f.swept=0;f.shipsTaken=0;
  if(f.requests!=null){// an explorer keeps what it has flagged for the player until they deal with it
   while(f.requests.size()>REQUEST_KEEP){f.requests.remove(0);if(f.requestIds!=null&&!f.requestIds.isEmpty())f.requestIds.remove(0);}
  }else{f.requests=new ArrayList<String>();f.requestIds=new ArrayList<String>();}
  head(f,h,p,TRAVELLING);
  return true;
 }
 static void head(Fleet f,Handle h,Place p,String status){h.sendTo(p);f.status=status;f.destId=p.id;f.destName=p.name;}
 static void startRecall(Fleet f,Handle h,String why){
  Place place=null;if(f.homeId!=null)place=world.place(f.homeId);if(place==null)place=world.nearestPlace();
  if(place==null){h.hold();f.status=HOLDING;f.destId=null;f.destName=null;report(f,why+" No destination was available, so it holds position.");return;}
  h.sendTo(place);f.status=RECALLING;f.destId=place.id;f.destName=place.name;f.missing=0;if(f.auto())f.phase="home";report(f,why+" Returning to "+place.name+".");
 }
 /** Autonomous fleets: moves the base. The fleet goes there, unloads and carries on from it. */
 public static String setBase(String fleetId,Place place){
  Fleet f=get(fleetId);String e=gate(f);if(e!=null)return e;
  if(!f.auto())return "Only autonomous fleets have a base.";
  if(place==null||world.base(place.id)==null)return "Choose a friendly market where you can use storage.";
  return issue(f,"base",place.id,place.name,"move base to "+place.name,0f);
 }
 /** Autonomous fleets: the share of what it finds that the fleet keeps. */
 public static String setCut(String fleetId,float cut){
  Fleet f=get(fleetId);String e=gate(f);if(e!=null)return e;
  if(!f.auto())return "Only autonomous fleets keep a share.";
  float c=FleetBase.clampCut(cut);return issue(f,"cut",null,null,"keep "+Math.round(c*100)+"% of "+(TRADER.equals(f.role)?"profit":PRIVATEER.equals(f.role)?"bounties":"earnings"),c);
 }
 /** Autonomous fleets: stand down at the base (true) or resume exploring (false). */
 public static String standDown(String fleetId,boolean down){
  Fleet f=get(fleetId);String e=gate(f);if(e!=null)return e;
  if(!f.auto())return "Only autonomous fleets stand down.";
  return issue(f,"standdown",down?"1":"0",null,down?"stand down at the base":"resume exploring",0f);
 }
 /** Recalls the fleet to its home place to wait for the player. Not applied until the order is delivered. */
 public static String recall(String fleetId,Place place){
  Fleet f=get(fleetId);String e=gate(f);if(e!=null)return e;
  return issue(f,"recall",null,null,"recall",0f);
 }
 /** True when the fleet can rejoin the player right now. */
 public static boolean canRejoin(Fleet f){
  if(f==null||!f.active()||!enabled())return false;Handle h=world.find(f.id);
  return h!=null&&h.alive()&&h.nearPlayer()&&HOLDING.equals(f.status);
 }
 /** True when the fleet is beside the player, whatever it is doing: the player may take it back at once. */
 public static boolean canReabsorb(Fleet f){
  if(f==null||!f.active()||!enabled())return false;Handle h=world.find(f.id);
  return h!=null&&h.alive()&&h.nearPlayer();
 }
 /** Takes a fleet back whatever it is doing, cancelling its objective. Needs it beside the player. */
 public static String reabsorb(String fleetId){
  Fleet f=get(fleetId);if(f==null||!f.active())return "That fleet cannot rejoin.";
  if(!canReabsorb(f))return "The fleet must be next to your fleet to be reabsorbed.";
  return takeBack(f);
 }
 /** Returns the ships to the player's fleet and refunds what is left of the budget. */
 public static String rejoin(String fleetId){
  Fleet f=get(fleetId);if(f==null||!f.active())return "That fleet cannot rejoin.";
  if(!canRejoin(f))return "The fleet must be holding position near you to rejoin.";
  return takeBack(f);
 }
 private static String takeBack(Fleet f){
  Handle h=world.find(f.id);
  if(f.captains!=null)h.ensureCaptains(f.captains);
  if(f.commanderId!=null)h.ensureCommander(f.commanderId,f.commanderShipId);// the commander goes back to you with their ship
  if(!h.returnToPlayer())return "The ships could not rejoin your fleet.";
  float left=Math.max(0,f.purse);if(left>0)world.refund(left);f.purse=0;String carriedWas=f.carried;
  for(Order o:f.orders)if("pending".equals(o.status))o.status="void";
  f.carried=null;f.status=DISBANDED;f.budget=0;f.destId=null;f.destName=null;f.objType=null;f.outbox.clear();
  FleetCommandIntel.sync();
  log(f,"Rejoined your fleet. "+(int)left+" credits from the fleet's purse were returned."+(carriedWas==null||carriedWas.isEmpty()?"":" Recovered cargo delivered: "+carriedWas+"."));
  return null;
 }

 // ---- simulation ----------------------------------------------------------------------------------
 static boolean intelChecked;
 /** Called from the Command Crew tick with raw campaign seconds. */
 public static void advance(float seconds){
  if(!enabled())return;
  if(now()-lastPrune>=1f||now()<lastPrune){lastPrune=now();pruneFleets();try{world.ensureSaleDocks(anyTrader());}catch(Throwable ignored){}}
  if(!intelChecked){intelChecked=true;try{FleetCommandIntel.ensure();}catch(Throwable ignored){}}// the setting may have been switched on after loading
  float days=world.days(seconds);if(days<=0)return;
  State s=state();if(s==null)return;
  s.day+=days;
  for(Fleet f:new ArrayList<Fleet>(s.fleets)){
   if(f.active())tick(f,days);
   if(LOST.equals(f.status)&&!f.settled)settleLost(f);
   if(LOST.equals(f.status)&&!f.lostAnnounced&&f.lostKnownDay>=0&&s.day+1e-4f>=f.lostKnownDay){
    f.lostAnnounced=true;deliverMessages(f);
    for(Order o:f.orders)if("pending".equals(o.status))o.status="void";
    Event e=new Event();e.ts=world.timestamp();e.when=world.date();e.text=f.lostText==null?"Contact lost.":f.lostText;
    e.received=world.date();f.history.add(e);world.announce(f.id,f.commanderPortrait,"Fleet Command: "+f.name+" - "+e.text);
    FleetMemorial.record(f);
   }
  }
  FleetRecovery.advance();
  FleetCommandIntel.sync();
 }
 /** How long after a fleet was lost its remaining ships are still worked out (older losses are only marked as settled). */
 static final float SETTLE_DAYS=60f;
 /**
  * A fleet that vanishes whole (every ship destroyed in one fight, so the game fleet is simply gone) never reported its
  * remaining ships one by one. They are lost with it: each gets the usual loss rules (a wreck for a protected ship, a
  * missing captain who may be found or come home), so a hero ship is not simply forgotten and its captain is not left
  * unaccounted for (which made them leave your service). Done once; also catches fleets lost before this was done.
  */
 static void settleLost(Fleet f){
  f.settled=true;
  if(f.shipIds==null||f.shipIds.isEmpty())return;
  if(f.lostDay>=0&&now()-f.lostDay>SETTLE_DAYS){world.warn("Fleet Command: "+f.name+" was lost long ago ("+(int)(now()-f.lostDay)+" days); its "+f.shipIds.size()+" remaining ship(s) are not worked out.");return;}
  StringBuilder said=new StringBuilder();int n=0;
  for(String id:new ArrayList<String>(f.shipIds)){
   if(world.withPlayer(id))continue;
   String name=f.shipNames==null?null:f.shipNames.get(id);
   f.shipIds.remove(id);if(f.saleCargo!=null)f.saleCargo.remove(id);f.lostShips.put(id,name==null?"a ship":name);
   String note=FleetRecovery.shipLost(f,id,name);n++;
   if(!note.isEmpty())said.append(" ").append(name==null?"A ship":name).append(": ").append(note);
  }
  world.warn("Fleet Command: "+f.name+" was lost with "+n+" ship(s) still aboard; each is treated as lost where the fleet was last seen.");
  note(f,"Lost with the fleet: "+n+" ship"+(n==1?"":"s")+"."+said);
 }
 static void markLost(Fleet f,String why){
  world.warn("Fleet Command: LOST "+f.name+" (id "+f.id+"): "+why+" Last seen "+(f.lastLocName==null?"unknown":f.lastLocName)+" at "+(int)f.lastX+","+(int)f.lastY+"; was "+f.status+(f.objType==null?"":" ("+f.objType+" "+f.objName+")")+"; ships left "+f.shipIds.size()+", lost "+f.lostShips.size()+".");
  f.status=LOST;f.lostDay=now();f.lostText=why;
  f.lostKnownDay=FleetComms.CONNECTED.equals(f.link)?now():FleetComms.DELAYED.equals(f.link)?now()+f.delay:Math.max(now(),f.lastContact+FleetSettings.silenceDays());
 }
 static void tick(Fleet f,float days){
  Handle h=world.find(f.id);
  if(h!=null&&h.alive()&&f.commanderId!=null)h.ensureCommander(f.commanderId,f.commanderShipId);
  if(h!=null&&h.alive()&&f.captains!=null)h.ensureCaptains(f.captains);
  if(h==null||!h.alive()){
   // One missed lookup must never end a fleet: only repeated misses do.
   f.missing++;world.warn("Fleet Command: "+f.name+" (id "+f.id+") "+(h==null?"was not found in any location":"is no longer alive/despawning")+" (miss "+f.missing+" of "+FleetSettings.missingLimit()+"); last seen "+(f.lastLocName==null?"unknown":f.lastLocName)+", status "+f.status+".");
   if(f.missing>=FleetSettings.missingLimit())markLost(f,"Contact lost. The fleet can no longer be found.");
   return;
  }
  f.missing=0;
  refreshLink(f,h);
  FleetRecovery.observe(f,h);
  // Ships that are gone from the fleet are recorded, never silently forgotten.
  Set<String> present=new HashSet<String>();for(FleetMemberAPI m:h.members())present.add(m.getId());
  for(String id:new ArrayList<String>(f.shipIds)){
   if(present.contains(id))continue;
   f.shipIds.remove(id);if(f.saleCargo!=null)f.saleCargo.remove(id);String name=f.shipNames.get(id);f.lostShips.put(id,name==null?"a ship":name);
   world.warn("Fleet Command: "+f.name+" lost ship "+(name==null?id:name)+" near "+(f.lastLocName==null?"unknown":f.lastLocName)+" (status "+f.status+").");
   String note=FleetRecovery.shipLost(f,id,name);
   alert(f,(name==null?"A ship":name)+" was lost."+(note.isEmpty()?"":" "+note));
  }
  if(f.shipIds.isEmpty()){markLost(f,"No ships remain. The fleet is lost.");return;}
  deliverOrders(f,h);
  doctrine(f,h,days);
  progress(f,h,days);
  bountyTick(f,h,days);
  autoTick(f,h);
  if(f.lastSnap<0||now()-f.lastSnap>=1f)snapshot(f,h);
  deliverMessages(f);
 }

 /** The fleet's money as the player may know it: live when in contact, otherwise from the last report. */
 public static String fundsText(Fleet f){
  boolean up=FleetComms.CONNECTED.equals(f.link)||!f.known.any;float purse=up?f.purse:f.known.budget;
  return "own purse "+(int)purse+" credits, keeps "+Math.round(f.cut*100)+"% of "+(TRADER.equals(f.role)?"profit":PRIVATEER.equals(f.role)?"bounties":"earnings")+(up?"":" at last report");
 }
 /** Risk, retreat and resupply. The same rules apply whatever the link state: being cut off never raises the risk taken. */
 static void doctrine(Fleet f,Handle h,float days){
  if(RECALLING.equals(f.status))return;
  String p=h.personality();FleetDoctrine.Threat t=h.threat();FleetDoctrine.Condition c=h.condition();
  FleetDoctrine.Decision d=FleetDoctrine.decide(p,t.ratio,c);
  boolean threatened=t.ratio>FleetDoctrine.retreatRatio(p)||t.ratio>=FleetSettings.hardRatio();
  if(RETREATING.equals(f.status)){
   if(t.ratio<FleetDoctrine.resumeRatio(p))f.clearDays+=days;else f.clearDays=0;
   if(f.clearDays>=1f){
    f.clearDays=0;
    if(c.hull<FleetDoctrine.softHull(p)||d.action==FleetDoctrine.RESUPPLY)beginResupply(f,h,new FleetDoctrine.Decision(FleetDoctrine.RESUPPLY,false,false,c.hull<FleetDoctrine.softHull(p)?"hulls are down to "+Math.round(c.hull*100)+"%.":d.reason));
    else resume(f,h,"The threat has passed. Resuming.");
   }
   return;
  }
  if(RESUPPLYING.equals(f.status)){
   if(threatened&&d.action==FleetDoctrine.RETREAT){beginRetreat(f,h,d);return;}
   if(h.docked()){
    float spent=h.resupply(f.purse*FleetSettings.resupplyShare());f.purse=Math.max(0,f.purse-spent);f.spent+=spent;f.nextResupply=now()+FleetSettings.resupplyCooldown();
    if(spent>0)report(f,"Resupplied and repaired for "+(int)spent+" credits.");
    FleetDoctrine.Condition after=h.condition();
    boolean full=FleetDoctrine.restocked(p,after)&&after.hull>=FleetDoctrine.softHull(p);
    resume(f,h,full?"Resupply complete. Resuming.":"Resupplied as far as the budget allows. Resuming.");
   }
   return;
  }
  h.posture(d.engage||("bounty".equals(f.objType)&&d.action==FleetDoctrine.CONTINUE));// a hunt means to fight a target it has already judged beatable
  if(d.action==FleetDoctrine.RETREAT)beginRetreat(f,h,d);
  else if(d.action==FleetDoctrine.RESUPPLY&&now()>=f.nextResupply)beginResupply(f,h,d);
 }
 static void beginRetreat(Fleet f,Handle h,FleetDoctrine.Decision d){
  Place fb=h.fallback();f.clearDays=0;
  if(f.auto()){if(f.retreatDays==null)f.retreatDays=new ArrayList<Float>();f.retreatDays.add(now());}
  legFailed(f,"it had to fall back on the way");
  if(f.auto()&&"bounty".equals(f.objType)){// a privateer gives up a hunt that turned dangerous
   alert(f,"Abandoning the hunt for "+f.bountyName+": "+d.reason);
   f.objType=null;f.objId=null;f.objName=null;
  }
  if(f.auto()&&"sweep".equals(f.objType)){// an explorer gives up a dangerous system rather than returning to it
   if(f.avoid==null)f.avoid=new HashMap<String,Float>();f.avoid.put(f.objId,now()+FleetSettings.avoidDays());
   alert(f,"Abandoning the sweep of "+f.objName+"; it will keep away for "+(int)FleetSettings.avoidDays()+" days.");
   f.objType=null;f.objId=null;f.objName=null;f.queue=null;f.legId=null;
  }
  if(fb==null){h.posture(false);h.hold();f.status=RETREATING;alert(f,(d.override?"Survival override: ":"Retreating: ")+d.reason+" No fallback was available, so it holds and avoids combat.");return;}
  head(f,h,fb,RETREATING);h.posture(false);
  alert(f,(d.override?"Survival override: ":"Retreating: ")+d.reason+" Falling back to "+fb.name+".");
 }
 /** A target the fleet has had to turn back from this many times is out of reach for a fleet of this size (a corona draining its readiness faster than it can cross, say): it is left alone rather than tried again and again. */
 static final int LEG_FAIL_LIMIT=2;static final float SKIP_DAYS=180f;
 static boolean skipped(Fleet f,String legId){Float until=f.skipLegs==null||legId==null?null:f.skipLegs.get(legId);return until!=null&&until>now();}
 static void legFailed(Fleet f,String why){
  if(!f.auto()||!"sweep".equals(f.objType)||f.legId==null)return;
  if(f.legFails==null)f.legFails=new HashMap<String,Integer>();
  Integer n=f.legFails.get(f.legId);n=n==null?1:n+1;f.legFails.put(f.legId,n);
  if(n>=FleetSettings.legFailLimit()){
   if(f.skipLegs==null)f.skipLegs=new HashMap<String,Float>();f.skipLegs.put(f.legId,now()+FleetSettings.skipDays());
   f.legId=null;
   report(f,"Giving up on a target it has had to turn back from "+n+" times ("+why+"). It looks out of reach for a fleet this size, so it will leave it alone for "+(int)FleetSettings.skipDays()+" days.");
  }
 }
 static void beginResupply(Fleet f,Handle h,FleetDoctrine.Decision d){
  legFailed(f,"it had to resupply on the way");
  Place fb=h.fallback();f.clearDays=0;
  if(fb==null)return;
  head(f,h,fb,RESUPPLYING);h.posture(false);report(f,"Resupplying: "+d.reason+" Heading to "+fb.name+".");
 }
 static void resume(Fleet f,Handle h,String text){
  h.posture(true);
  if("sweep".equals(f.objType)){Place p=f.legId!=null?world.place(f.legId):null;if(p==null)p=world.sweepPlace(f.objId);if(p!=null){head(f,h,p,TRAVELLING);report(f,text+" Back to the sweep of "+f.objName+".");return;}}
  if("bounty".equals(f.objType)){if("alive".equals(h.bountyState(f.objId))&&h.chase(f.objId)){f.status=TRAVELLING;f.destId=null;f.destName=null;report(f,text+" Back to the hunt for "+f.bountyName+".");return;}f.objType=null;f.objId=null;f.objName=null;}
  if("trade".equals(f.objType)){Place p=world.place("sell".equals(f.tradeLeg)?f.tradeSellId:f.tradeBuyId);if(p!=null){head(f,h,p,TRAVELLING);report(f,text+" Back to the trade run.");return;}}
  if(SHIP_RUN.equals(f.objType)){Place p=world.place("sell".equals(f.tradeLeg)?f.saleMarketId:f.saleDockId);if(p!=null){head(f,h,p,TRAVELLING);report(f,text+" Back to the ship run.");return;}}
  f.status=HOLDING;f.destId=null;f.destName=null;h.hold();report(f,text+" Holding position.");
 }
 /** Adds what a visit brought: cargo noted for the report, and any ships taken into the fleet. */
 static void absorb(Fleet f,Outcome o){
  if(o==null)return;
  for(String d:o.decisions)log(f,d);
  if(o.carried!=null&&!o.carried.isEmpty())f.carried=(f.carried==null||f.carried.isEmpty()?"":f.carried+"; ")+o.carried;
  f.shipsScrapped+=o.scrapped;
  for(String[] s:o.ships){f.shipIds.add(s[0]);f.shipNames.put(s[0],s[1]);f.shipsTaken++;if(f.auto()){
   if(s.length>2&&FleetSalvage.SELL.equals(s[2])){if(f.forSale==null)f.forSale=new ArrayList<String>();f.forSale.add(s[0]);}
   else{if(f.salvaged==null)f.salvaged=new ArrayList<String>();f.salvaged.add(s[0]);}}}
 }
 /** One leg of a sweep ended: deal with the place the fleet has reached, then head for the next, or survey and finish. */
 static void sweepArrive(Fleet f,Handle h){
  if(f.requests==null)f.requests=new ArrayList<String>();
  if(f.queue==null){f.queue=new ArrayList<String>(world.sweepTargets(f.objId));f.swept=0;}
  if(h.threat().ratio>FleetDoctrine.retreatRatio(h.personality())){if(f.auto()){if(f.avoid==null)f.avoid=new HashMap<String,Float>();f.avoid.put(f.objId,now()+FleetSettings.avoidDays());}tickerNext=true;sweepEnd(f,h,"Withdrew from "+f.objName+": hostile forces are too close."+(f.auto()?" It will keep away for "+(int)FleetSettings.avoidDays()+" days.":""));return;}
  if(f.legId!=null){
   Outcome o=h.visit("sweep",f.legId);if(f.legFails!=null)f.legFails.remove(f.legId);f.legId=null;f.swept++;
   if(o!=null){absorb(f,o);report(f,o.text);if(o.request!=null){f.requests.add(o.request);if(f.requestIds==null)f.requestIds=new ArrayList<String>();while(f.requestIds.size()<f.requests.size()-1)f.requestIds.add(null);f.requestIds.add(o.requestId);report(f,"Needs you: "+o.request);notePoi(f,o);}}
  }
  while(!f.queue.isEmpty()){
   String next=f.queue.remove(0);if(skipped(f,next))continue;Place p=world.place(next);
   if(p!=null){f.legId=next;head(f,h,p,TRAVELLING);return;}
  }
  String survey=h.survey(f.objId);
  sweepEnd(f,h,"Sweep of "+f.objName+" complete. "+survey);
 }
 private static void sweepEnd(Fleet f,Handle h,String lead){
  int n=f.requests.size();
  String tail=" Visited "+f.swept+" place"+(f.swept==1?"":"s")+", took "+f.shipsTaken+" ship"+(f.shipsTaken==1?"":"s")+"."+(n==0?"":" "+n+" need"+(n==1?"s":"")+" your decision: "+join(f.requests)+".");
  f.queue=null;f.legId=null;finish(f,h,lead+tail);
 }
 static String join(List<String> parts){StringBuilder sb=new StringBuilder();for(String p:parts){if(sb.length()>0)sb.append("; ");sb.append(p);}return sb.toString();}
 /** An objective is complete: clear it; the fleet then heads home. */
 static void finish(Fleet f,Handle h,String text){
  f.objType=null;f.objId=null;f.objName=null;report(f,text);
  startRecall(f,h,"Trip complete.");
 }
 /** Stops the fleet for good reason: in hyperspace it heads for the nearest safe place instead, because nobody should idle out there. */
 static void settle(Fleet f,Handle h,String why){
  Position p=h.position();
  if(p!=null&&"hyperspace".equals(p.locId)){startRecall(f,h,why+" It will not wait in hyperspace.");return;}
  f.status=HOLDING;f.destId=null;f.destName=null;h.hold();report(f,why+(p==null?"":" Holding position at "+p.locName+"."));
 }
 /** Moves the objective along: arrivals and sweep legs. */
 static void progress(Fleet f,Handle h,float days){
  if("bounty".equals(f.objType))return;// a hunt has no place to arrive at: bountyTick follows the target
  if(TRAVELLING.equals(f.status)&&"sweep".equals(f.objType)&&f.legId!=null&&(world.tooFar(f.legId)||skipped(f,f.legId))){
   report(f,"Skipping a target that is too far from the middle of "+f.objName+", or too close to its event horizon, to be worth reaching on a sweep.");
   f.legId=null;sweepArrive(f,h);return;
  }
  if(f.destId!=null&&h.idle()&&!h.arrived()&&(TRAVELLING.equals(f.status)||RECALLING.equals(f.status)||RETREATING.equals(f.status)||RESUPPLYING.equals(f.status))){
   Place again=world.place(f.destId);// the game dropped its orders (a target it was heading for vanished, say): set the course again rather than let it drift
   if(again!=null){h.sendTo(again);if(now()-f.lastReheading>=1f){f.lastReheading=now();report(f,"Lost its heading; setting course for "+(f.destName==null?again.name:f.destName)+" again.");}}
  }
  if(RETREATING.equals(f.status)||RESUPPLYING.equals(f.status)){
   if(f.destId!=null&&h.arrived()){h.hold();f.destId=null;}return;
  }
  if((TRAVELLING.equals(f.status)||RECALLING.equals(f.status))&&h.arrived()){
   String at=f.destName==null?h.where():f.destName;boolean recalled=RECALLING.equals(f.status);String arrivedId=f.destId;
   f.status=HOLDING;f.destId=null;f.destName=null;h.hold();
   if(recalled&&f.auto()&&arrivedId!=null&&arrivedId.equals(f.baseId))f.phase="dock";
   if(!recalled&&"sweep".equals(f.objType)){sweepArrive(f,h);return;}
   if(!recalled&&"trade".equals(f.objType)){tradeArrive(f,h);return;}
   if(!recalled&&SHIP_RUN.equals(f.objType)){shipRunArrive(f,h);return;}
   report(f,"Arrived at "+at+".",f.homeName!=null&&f.homeName.equals(at));
  }
 }


 // ---- autonomous fleets (#83, #88) ------------------------------------------------------------------
 /**
  * The Explorer routine. Go to the base, unload the haul into its storage (the fleet keeps its cut as credits), take what it needs from the
  * base's storage, buy the rest from its purse, rest a day, then set out to sweep the nearest system within reach that still has something
  * to explore. A fleet that withdrew from a system keeps away from it for a while. The player can stand it down, move its base or recall it.
  */
 static void autoTick(Fleet f,Handle h){
  Place base=world.base(f.baseId);
  if(base==null){
   if(!f.baseLost){
    f.baseLost=true;f.objType=null;f.objId=null;f.objName=null;f.queue=null;f.legId=null;
    tickerNext=true;settle(f,h,"The base "+f.baseName+" is no longer available to you (lost, closed or hostile), so the fleet has stopped working. Give it a new base.");
   }
   return;
  }
  if(f.baseLost){f.baseLost=false;report(f,"The base "+f.baseName+" is available again.");}
  if(f.objType!=null||!HOLDING.equals(f.status))return;// on a trip or a mission you gave it, or still moving, falling back or resupplying
  if("out".equals(f.phase)){startRecall(f,h,"The trip is over.");return;}// nothing left of the trip (it fell back, or the target went): go home
  if("dock".equals(f.phase)){dockAtBase(f,h);return;}
  if(!"rest".equals(f.phase))return;
  if(f.standDown||now()<f.restUntil)return;
  if(!FleetDoctrine.restocked(h.personality(),h.condition())){
   String drew=h.restock(f.baseId);if(drew!=null&&!drew.isEmpty())report(f,drew);
   if(!FleetDoctrine.restocked(h.personality(),h.condition())&&now()-f.lastRemind>=FleetSettings.remindDays()){
    f.lastRemind=now();report(f,"Waiting at "+f.baseName+" for supplies, fuel or repairs. Stock the base's storage with supplies and fuel, or let it earn a little more.");
   }
   if(!FleetDoctrine.restocked(h.personality(),h.condition()))return;
  }
  shop(f,h,TRADER.equals(f.role)&&f.fuelLimited);// a trader whose tanks are too small to stock the base counts as short of range (fuel capacity), though its range alone may be fine
  if(TRADER.equals(f.role)){traderTick(f,h);return;}
  if(PRIVATEER.equals(f.role)){privateerTick(f,h);return;}
  List<Place> systems=world.exploreSystems(f.baseId,h.rangeLY());Place pick=null;
  if(systems!=null)for(Place p:systems){Float until=f.avoid==null?null:f.avoid.get(p.id);if(until==null||until<=now()){pick=p;break;}}
  String plan="";
  if(pick!=null){// can it get there, do the work and get back? Nearest first: if the nearest cannot be afforded, nothing farther can
   Trip tr=h.plan(f.baseId,pick.id);
   if(tr!=null&&!tr.enough()&&tr.fuel<=tr.fuelCap){
    Provision pv=h.provision(f.baseId,tr.fuel,tr.supplies,f.purse*FleetSettings.baseSpend());
    if(pv!=null){f.purse=Math.max(0,f.purse-pv.spent);f.spent+=pv.spent;if(pv.text!=null&&!pv.text.isEmpty())report(f,"Preparing for "+pick.name+": "+pv.text);}
    tr=h.plan(f.baseId,pick.id);
   }
   if(tr!=null){
    plan=" Trip plan: "+Math.round(tr.ly*10f)/10f+" LY away; fuel needed about "+(int)Math.ceil(tr.fuel)+" (aboard "+(int)tr.fuelHave+"), supplies about "+(int)Math.ceil(tr.supplies)+" (aboard "+(int)tr.suppliesHave+"); purse "+(int)f.purse+" credits.";
    if(tr.fuel>tr.fuelCap){
     if(now()-f.lastTripNote>=FleetSettings.remindDays()){f.lastTripNote=now();report(f,pick.name+" is too far for this fleet's fuel tanks (it would need about "+(int)Math.ceil(tr.fuel)+" fuel for the round trip, the tanks hold "+(int)tr.fuelCap+"). It will not go."+plan);}
     f.restUntil=now()+FleetSettings.idleDays();return;
    }
    if(!tr.enough()){
     if(now()-f.lastTripNote>=FleetSettings.remindDays()){f.lastTripNote=now();report(f,"Not setting out for "+pick.name+": it does not have enough "+(tr.fuelHave<tr.fuel?"fuel":"supplies")+" for the trip and back."+plan+" Base storage: "+h.storageReport(f.baseId)+" Stock the base's storage with fuel and supplies, or let the purse grow.");}
     f.restUntil=now()+1f;return;
    }
   }
  }
  if(pick==null){
   shop(f,h,true);
   if(!f.noTargets){f.noTargets=true;report(f,"Nothing left to explore within reach of "+f.baseName+" that is safe to visit. It waits at the base and looks again every "+(int)FleetSettings.idleDays()+" days.");}
   f.restUntil=now()+FleetSettings.idleDays();return;
  }
  f.noTargets=false;
  if(beginSweep(f,h,pick.id,pick.name)){f.phase="out";report(f,"Setting out from "+f.baseName+" to explore "+pick.name+"."+plan);}
  else f.restUntil=now()+FleetSettings.idleDays();
 }

 /** "Explorer" or "Trader", for messages and Intel. */
 public static String roleName(String role){return TRADER.equals(role)?"Trader":PRIVATEER.equals(role)?"Privateer":"Explorer";}
 // ---- the Trader routine ----------------------------------------------------------------------------
 /** How many active fleets work from this base: the stock target scales with it. */
 static int fleetsAt(String baseId){int n=0;for(Fleet g:fleets())if(g.active()&&baseId!=null&&baseId.equals(g.baseId))n++;return Math.max(1,n);}
 /**
  * At the base, rested and restocked: keep the base stocked with supplies, fuel and machinery first; once it is, take the best
  * buy-low, sell-high run on offer. A run is one buying market, then (for a profit run) one selling market, then home.
  */
 static void traderTick(Fleet f,Handle h){
  List<FleetTrade.Quote> quotes=h.quotes(f.baseId,h.rangeLY());
  int room=h.cargoRoom();
  Map<String,Integer> lack=FleetTrade.shortages(h.stored(f.baseId),fleetsAt(f.baseId));
  FleetTrade.Run run=FleetTrade.chooseStock(lack,quotes,h.basePrices(),room,f.purse,h.fuelPerLY(),h.fuelCap());
  // The base is short of fuel and a market sells it, yet no fuel run is worthwhile for these tanks: the fleet is short of fuel capacity.
  boolean wasLimited=f.fuelLimited;
  f.fuelLimited=false;
  if(lack.containsKey("fuel")&&h.fuelPerLY()>0f&&h.fuelCap()>0f){
   Map<String,Integer> fuelOnly=new LinkedHashMap<String,Integer>();fuelOnly.put("fuel",lack.get("fuel"));
   f.fuelLimited=FleetTrade.chooseStock(fuelOnly,quotes,h.basePrices(),room,f.purse,h.fuelPerLY(),h.fuelCap())==null&&FleetTrade.chooseStock(fuelOnly,quotes,h.basePrices(),room,f.purse)!=null;
   if(f.fuelLimited&&!wasLimited)report(f,"Its fuel tanks are too small to stock the base with fuel: the trip home would burn most of a haul. It will look for a ship with more fuel capacity.");
  }
  if(run!=null&&f.stockStreak>=FleetTrade.MAX_STOCK_STREAK){ // after a stocking run, trade for profit before stocking again (the purse needs to earn what stocking spends)
   FleetTrade.Run earn=FleetTrade.chooseProfit(quotes,room,f.purse);
   if(earn!=null)run=earn;
  }
  if(run==null&&shipRun(f,h)){f.stockStreak=0;return;}// keeping the base stocked comes first, then your ships in Sale Docks, then trading for profit
  // a fuel shortage no worthwhile run can fill (small tanks: the trip eats the haul) must not stop the fleet trading for profit
  boolean onlyFuelShort=lack.size()==1&&lack.containsKey("fuel")&&h.fuelPerLY()>0f;
  if(run==null&&(lack.isEmpty()||onlyFuelShort))run=FleetTrade.chooseProfit(quotes,room,f.purse);
  if(run==null){
   if(!f.noTargets){f.noTargets=true;report(f,(lack.isEmpty()?"The base is stocked, and nothing worth trading is on offer within reach of "+f.baseName+".":"The base is short of "+join(new ArrayList<String>(lack.keySet()))+", but nothing affordable or worth buying is on offer within reach.")+" It waits at the base and looks again every "+(int)FleetSettings.idleDays()+" days.");}
   grow(f,h);// nothing to trade: spend on ships in the trader's priority order (cargo, power, range)
   f.restUntil=now()+FleetSettings.idleDays();return;
  }
  f.noTargets=false;f.stockStreak=run.stock?f.stockStreak+1:0;
  Place buy=world.place(run.buyId);
  if(buy==null){f.restUntil=now()+1f;return;}
  f.objType="trade";f.objId=run.buyId;f.objName=run.commodity;f.tradeCommodity=run.commodity;f.tradeBuyId=run.buyId;f.tradeBuyName=run.buyName;f.tradeSellId=run.sellId;f.tradeSellName=run.sellName;
  f.tradeQty=run.qty;f.tradeCost=0;f.tradeStock=run.stock;f.tradeLeg="buy";f.phase="out";
  head(f,h,buy,TRAVELLING);
  report(f,"Setting out from "+f.baseName+": "+(run.stock?"to stock the base with ":"to trade ")+run.qty+" "+run.commodity.replace('_',' ')+" ("+run.why+"; about "+Math.round(run.unitBuy)+" credits each"+(run.stock?"":", expected profit about "+(int)run.profit)+").");
 }
 /** The fleet has reached the market of its current leg. */
 static void tradeArrive(Fleet f,Handle h){
  if(h.threat().ratio>FleetDoctrine.retreatRatio(h.personality())){f.tradeStock="sell".equals(f.tradeLeg)&&f.tradeQty>0;tickerNext=true;report(f,"Hostile forces at "+("sell".equals(f.tradeLeg)?f.tradeSellName:f.tradeBuyName)+": the run is abandoned"+(f.tradeStock?" and the goods go back to the base":"")+".");endTrade(f,h,"Withdrawing.");return;}
  if("buy".equals(f.tradeLeg)){
   FleetTrade.Deal d=h.buy(f.tradeBuyId,f.tradeCommodity,f.tradeQty,f.purse);
   if(d==null||d.units<=0){report(f,"Could not buy any "+f.tradeCommodity.replace('_',' ')+" at "+f.tradeBuyName+" (not enough for sale, no room or not enough in the purse). The run is off.");endTrade(f,h,"Back to base.");return;}
   f.purse=Math.max(0,f.purse-d.credits);f.tradeQty=d.units;f.tradeCost=d.credits;
   if(f.tradeStock||f.tradeSellId==null){report(f,"Bought "+d.units+" "+f.tradeCommodity.replace('_',' ')+" at "+f.tradeBuyName+" for "+(int)d.credits+" credits, to stock the base.");endTrade(f,h,"Taking it to the base.");return;}
   Place sell=world.place(f.tradeSellId);
   if(sell==null){report(f,"Bought "+d.units+" "+f.tradeCommodity.replace('_',' ')+" for "+(int)d.credits+" credits, but "+f.tradeSellName+" can no longer be reached. Taking it to the base instead.");f.tradeStock=true;endTrade(f,h,"Back to base.");return;}
   f.tradeLeg="sell";f.objId=f.tradeSellId;
   head(f,h,sell,TRAVELLING);
   report(f,"Bought "+d.units+" "+f.tradeCommodity.replace('_',' ')+" at "+f.tradeBuyName+" for "+(int)d.credits+" credits. On to "+f.tradeSellName+" to sell it.");
   return;
  }
  // the selling leg
  FleetTrade.Deal d=h.sell(f.tradeSellId,f.tradeCommodity,f.tradeQty);
  if(d==null||d.units<=0){f.tradeStock=true;report(f,"Could not sell the "+f.tradeCommodity.replace('_',' ')+" at "+f.tradeSellName+"; it will take it back to the base's storage.");endTrade(f,h,"Back to base.");return;}
  float basis=f.tradeCost*d.units/Math.max(1,f.tradeQty);
  float[] share=FleetTrade.split(basis,d.credits,f.cut);
  f.purse+=share[0];if(share[1]>0)world.refund(share[1]);
  float profit=d.credits-basis;f.tradeProfit+=profit;f.earned+=Math.max(0,profit);f.kept+=Math.max(0,profit)*f.cut;f.runs++;
  int left=f.tradeQty-d.units;f.tradeQty=left;f.tradeCost=Math.max(0,f.tradeCost-basis);f.tradeStock=left>0;
  report(f,"Sold "+d.units+" "+f.tradeCommodity.replace('_',' ')+" at "+f.tradeSellName+" for "+(int)d.credits+" credits (cost "+(int)basis+"): "+(profit>=0?"profit "+(int)profit+", the fleet kept "+(int)(Math.max(0,profit)*f.cut)+" and "+(int)share[1]+" came to you.":"a loss of "+(int)-profit+", taken from its purse.")+(left>0?" "+left+" unsold units go to the base's storage.":""));
  endTrade(f,h,"The run is done.");
 }
 /** Ends the run and heads for the base; what is still aboard is delivered when it docks. */
 static void endTrade(Fleet f,Handle h,String why){
  f.objType=null;f.objId=null;f.objName=null;f.tradeLeg=null;
  startRecall(f,h,why);
 }
 // ---- Sale Dock ship runs ------------------------------------------------------------------------------
 static boolean anyTrader(){for(Fleet g:fleets())if(g.active()&&TRADER.equals(g.role))return true;return false;}
 /** Sets out for the nearest Sale Dock within reach that holds ships, if there is one. False when there is nothing to collect. */
 static boolean shipRun(Fleet f,Handle h){
  if(cargoShips(f)>0)return false;// still carrying ships from a run that did not sell: they go back to the dock when it docks
  float range=h.rangeLY();
  FleetSaleDock.Dock d=FleetSaleDock.choose(world.saleDocks(f.baseId,range),range);
  if(d==null)return false;
  Place p=world.place(d.id);if(p==null)return false;
  f.objType=SHIP_RUN;f.objId=d.id;f.objName=d.name;f.saleDockId=d.id;f.saleDockName=d.name;f.saleMarketId=null;f.saleMarketName=null;f.tradeLeg="collect";f.phase="out";f.noTargets=false;
  head(f,h,p,TRAVELLING);
  report(f,"Setting out from "+f.baseName+" to collect "+d.ships+" ship"+(d.ships==1?"":"s")+" (about "+(int)d.value+" credits) from the Sale Dock at "+d.name+(d.ships>FleetSettings.saleDockPerRun()?"; it takes "+FleetSettings.saleDockPerRun()+" a run":"")+".");
  return true;
 }
 /** The fleet has reached the Sale Dock (collect) or the market it sells at (sell). */
 static void shipRunArrive(Fleet f,Handle h){
  boolean selling="sell".equals(f.tradeLeg);
  if(h.threat().ratio>FleetDoctrine.retreatRatio(h.personality())){tickerNext=true;report(f,"Hostile forces at "+(selling?f.saleMarketName:f.saleDockName)+": the ship run is abandoned"+(cargoShips(f)>0?" and the ships aboard go back to the Sale Dock at the base":"")+".");endShipRun(f,h,"Withdrawing.");return;}
  if(!selling){
   ShipDrop got=h.collectShips(f.saleDockId,FleetSettings.saleDockPerRun());
   if(got==null||got.ids.isEmpty()){report(f,"Nothing to collect at the Sale Dock of "+f.saleDockName+": it was emptied, or what is there cannot be sold by a fleet. The run is off.");endShipRun(f,h,"Back to base.");return;}
   if(f.saleCargo==null)f.saleCargo=new ArrayList<String>();
   for(int i=0;i<got.ids.size();i++){String id=got.ids.get(i);f.saleCargo.add(id);f.shipIds.add(id);f.shipNames.put(id,i<got.names.size()?got.names.get(i):"a ship");}
   String what=got.ids.size()+" ship"+(got.ids.size()==1?"":"s")+" (about "+(int)got.credits+" credits): "+join(got.names);
   Place m=world.saleMarket(f.saleDockId,h.rangeLY());
   if(m==null){report(f,"Collected "+what+" from the Sale Dock at "+f.saleDockName+", but no friendly market with an open market is within reach to sell them. Taking them to the base's Sale Dock.");endShipRun(f,h,"Back to base.");return;}
   f.saleMarketId=m.id;f.saleMarketName=m.name;f.tradeLeg="sell";f.objId=m.id;
   head(f,h,m,TRAVELLING);
   report(f,"Collected "+what+" from the Sale Dock at "+f.saleDockName+". On to "+m.name+" to sell them.");
   return;
  }
  float commission=world.saleCommission();
  ShipDrop sd=h.sellShips(f.saleMarketId,new ArrayList<String>(f.saleCargo),0f,commission);
  if(sd==null||sd.ids.isEmpty()){report(f,"Could not sell your ships at "+f.saleMarketName+"; they go back to the Sale Dock at the base.");endShipRun(f,h,"Back to base.");return;}
  for(String id:sd.ids){f.shipIds.remove(id);f.shipNames.remove(id);f.saleCargo.remove(id);}
  float[] share=FleetSaleDock.split(sd.credits,commission);// sellShips has already paid you share[1]
  f.purse+=share[0];f.dockKept+=share[0];f.dockSales+=sd.credits;f.dockShipsSold+=sd.ids.size();
  int left=cargoShips(f);
  report(f,"Sold "+sd.ids.size()+" of your ship"+(sd.ids.size()==1?"":"s")+" at "+(sd.where==null?f.saleMarketName:sd.where)+" for "+(int)sd.credits+" credits: "+join(sd.names)+". The fleet kept "+(int)share[0]+" ("+Math.round(commission*100)+"% commission) and "+(int)share[1]+" came to you."+(left>0?" "+left+" could not be sold and go back to the Sale Dock at the base.":""));
  endShipRun(f,h,"The run is done.");
 }
 static void endShipRun(Fleet f,Handle h,String why){
  f.objType=null;f.objId=null;f.objName=null;f.tradeLeg=null;f.saleMarketId=null;f.saleMarketName=null;
  startRecall(f,h,why);
 }
 /** At the base: ships from a run that did not sell go into the base's Sale Dock for the next run, else into its storage. Returns a report line. */
 static String unloadSaleCargo(Fleet f,Handle h){
  ShipDrop back=h.returnShips(f.baseId,new ArrayList<String>(f.saleCargo));
  List<String> names=new ArrayList<String>();int toDock=0,toStore=0;
  if(back!=null)for(int i=0;i<back.ids.size();i++){String id=back.ids.get(i);f.shipIds.remove(id);f.shipNames.remove(id);f.saleCargo.remove(id);toDock++;}
  if(back!=null)names.addAll(back.names);
  if(!f.saleCargo.isEmpty()){
   ShipDrop st=h.unloadShips(f.baseId,new ArrayList<String>(f.saleCargo));
   if(st!=null)for(String id:st.ids){f.shipIds.remove(id);f.shipNames.remove(id);f.saleCargo.remove(id);toStore++;}
  }
  String out=(toDock>0?"Put "+toDock+" unsold ship"+(toDock==1?"":"s")+" back in the Sale Dock here: "+join(names)+".":"")+(toStore>0?(toDock>0?" ":"")+"Put "+toStore+" unsold ship"+(toStore==1?"":"s")+" into storage here.":"");
  if(!f.saleCargo.isEmpty())out+=(out.isEmpty()?"":" ")+f.saleCargo.size()+" unsold ship"+(f.saleCargo.size()==1?"":"s")+" could not be put ashore and stay aboard.";
  return out;
 }
 /** A Trader at the base: delivers any stock it carries into the base's storage, then restocks itself and rests. */
 static void dockTrader(Fleet f,Handle h){
  StringBuilder sb=new StringBuilder("Docked at "+f.baseName+".");f.trips++;
  {int room=h.cargoRoom(),carried=Math.max(0,f.tradeQty);f.lastFullness=carried+room>0?carried/(float)(carried+room):0f;}
  if(f.tradeStock&&f.tradeQty>0&&f.tradeCommodity!=null){
   int n=h.deposit(f.baseId,f.tradeCommodity,f.tradeQty);
   if(n>0){sb.append(" Delivered "+n+" "+f.tradeCommodity.replace('_',' ')+" into the base's storage.");f.delivered+=n;}
   if(n<f.tradeQty)sb.append(" "+(f.tradeQty-n)+" could not be stored and stay aboard.");
  }
  f.tradeStock=false;f.tradeQty=0;f.tradeCost=0;f.tradeCommodity=null;
  if(cargoShips(f)>0)sb.append(" "+unloadSaleCargo(f,h));
  if(f.dockShipsSold>0)sb.append(" Your ships sold from Sale Docks: "+f.dockShipsSold+" for "+(int)f.dockSales+" credits (commission kept "+(int)f.dockKept+").");
  String drew=h.restock(f.baseId);if(drew!=null&&!drew.isEmpty())sb.append(" "+drew);
  if(f.purse>0&&h.docked()){float spent=h.resupply(f.purse*FleetSettings.baseSpend());if(spent>0){f.purse=Math.max(0,f.purse-spent);f.spent+=spent;sb.append(" Bought supplies and repairs for "+(int)spent+" credits from its purse.");}}
  sb.append(" Purse: "+(int)f.purse+" credits (trading profit "+(int)f.tradeProfit+" over "+f.runs+" run"+(f.runs==1?"":"s")+", kept "+(int)f.kept+", spent "+(int)f.spent+"). Base storage: "+h.storageReport(f.baseId));
  f.phase="rest";f.restUntil=now()+FleetSettings.restDays();f.lastRemind=now();
  if(f.standDown)sb.append(" Standing down: it will wait here until you tell it to resume.");
  alert(f,sb.toString());
 }

 // ---- the Privateer routine -------------------------------------------------------------------------
 /**
  * At the base, rested and restocked: list the active bounties in reach, take the best one the fleet expects to win (FleetBounty) and chase it.
  * Every choice is written to the fleet log with the reason for each candidate.
  */
 /** Bounty targets no other Privateer is already hunting: two fleets never go after the same named target. */
 static List<FleetBounty.Target> unclaimed(Fleet self,List<FleetBounty.Target> ts){
  if(ts==null)return ts;
  Set<String> taken=new HashSet<String>();
  for(Fleet o:fleets())if(o!=self&&"bounty".equals(o.objType)&&o.objId!=null)taken.add(o.objId);
  List<FleetBounty.Target> out=new ArrayList<FleetBounty.Target>();
  for(FleetBounty.Target t:ts)if(!taken.contains(t.id))out.add(t);
  return out;
 }
 static void privateerTick(Fleet f,Handle h){
  float limit=FleetBounty.limit(FleetDoctrine.retreatRatio(h.personality())),range=h.rangeLY();
  List<FleetBounty.Target> ts=unclaimed(f,h.bounties(f.baseId,range*FleetBounty.LOOK_FACTOR));
  FleetBounty.Target t=FleetBounty.choose(ts,limit,range);
  if(t==null){
   int need=FleetBounty.shortfall(ts,limit,range);
   if(!f.noTargets){
    f.noTargets=true;log(f,FleetBounty.describe(ts,limit,range,null));
    report(f,"No bounty worth taking is within its means at "+f.baseName+(need==FleetShopping.POWER?": the ones worth having are too strong for it":need==FleetShopping.RANGE?": the ones worth having are beyond its range":"")+". "+(need==FleetShopping.NONE?"It waits at the base and looks again every "+(int)FleetSettings.idleDays()+" days.":"It will try to buy "+FleetShopping.needName(need)+" and looks again every "+(int)FleetSettings.idleDays()+" days."));
   }
   shopFor(f,h,need);// a bounty it cannot reach or beat is a reason to buy range or power
   f.restUntil=now()+FleetSettings.idleDays();return;
  }
  f.noTargets=false;
  log(f,FleetBounty.describe(ts,limit,range,t));
  if(!h.chase(t.id)){f.restUntil=now()+1f;return;}
  f.objType="bounty";f.objId=t.id;f.objName=t.name;f.bountyName=t.name;f.bountyReward=t.reward;f.bountyDays=0;f.phase="out";f.status=TRAVELLING;f.destId=null;f.destName=null;
  report(f,"Setting out from "+f.baseName+" to hunt "+t.name+" for a bounty of "+(int)t.reward+" credits (its strength is "+Math.round(t.ratio*100)+"% of the fleet's).");
 }
 /** Follows the hunt: pays out a win, drops a target someone else got, gives up on one it cannot catch. */
 static void bountyTick(Fleet f,Handle h,float days){
  if(!"bounty".equals(f.objType)||!TRAVELLING.equals(f.status))return;
  String st=h.bountyState(f.objId);
  if("won".equals(st)){
   float[] share=FleetTrade.split(0f,f.bountyReward,f.cut);
   f.purse+=share[0];if(share[1]>0)world.refund(share[1]);
   f.earned+=f.bountyReward;f.kept+=share[0];f.bounties++;
   String who=f.bountyName;f.objType=null;f.objId=null;f.objName=null;
   tickerNext=true;
   report(f,"Bounty collected: "+who+" is beaten. The reward was "+(int)f.bountyReward+" credits; the fleet kept "+(int)share[0]+" ("+Math.round(f.cut*100)+"%) and "+(int)share[1]+" came to you.");
   // the battle leaves derelicts and debris in the system: sweep it like an explorer would, then go home
   Position at=h.position();
   if(at!=null&&at.locId!=null&&!"hyperspace".equals(at.locId)&&!world.sweepTargets(at.locId).isEmpty()&&beginSweep(f,h,at.locId,at.locName)){
    f.phase="out";report(f,"Going through what the fight left in "+at.locName+" before heading home.");return;
   }
   startRecall(f,h,"The hunt is over.");return;
  }
  if("gone".equals(st)){
   String who=f.bountyName;f.objType=null;f.objId=null;f.objName=null;
   report(f,who+" is gone: someone else got there first, or it left the sector. No bounty was collected.");
   startRecall(f,h,"The hunt is off.");return;
  }
  float before=f.bountyDays;f.bountyDays+=days;
  if((int)(f.bountyDays/4f)>(int)(before/4f)||before==0f){String hs=h.huntStatus(f.objId);if(hs!=null&&!hs.isEmpty())log(f,"Hunt for "+f.bountyName+", day "+(int)f.bountyDays+": "+hs);}
  if(f.bountyDays>=FleetSettings.maxChaseDays()){
   String who=f.bountyName;f.objType=null;f.objId=null;f.objName=null;
   report(f,"Giving up the hunt for "+who+" after "+(int)FleetSettings.maxChaseDays()+" days without catching it.");
   startRecall(f,h,"The hunt is off.");return;
  }
  if(!h.chase(f.objId)){f.objType=null;f.objId=null;f.objName=null;report(f,"Lost track of "+f.bountyName+".");startRecall(f,h,"The hunt is off.");}
 }
 /** After a mission: is the fleet short of range, room or strength, and can the purse buy a ship that fixes it? */
 static final float SHOP_DAYS=5f;
 static void shop(Fleet f,Handle h,boolean outOfTargets){
  if(now()<f.nextShopping)return;
  int recent=0;
  if(f.retreatDays!=null){for(java.util.Iterator<Float> it=f.retreatDays.iterator();it.hasNext();){if(now()-it.next()>FleetSettings.retreatDays())it.remove();else recent++;}}
  int need=TRADER.equals(f.role)&&outOfTargets?FleetShopping.RANGE:FleetShopping.need(f.role,outOfTargets,f.lastFullness,recent);// a trader is only 'out of targets' when its tanks are too small, so fuel capacity comes first
  if(need==FleetShopping.NONE){
   int own=ownShips(f);
   if(own<FleetSettings.smallFleet())grow(f,h);// a small fleet buys for whichever need comes first for its role; a bigger one buys only for a real shortage
  }else shopFor(f,h,need);
 }
 /** Ships in the fleet that are its own, not salvage it is carrying or ships waiting to be sold. */
 static int ownShips(Fleet f){return f.shipIds.size()-(f.salvaged==null?0:f.salvaged.size())-(f.forSale==null?0:f.forSale.size())-cargoShips(f);}
 /** Ships aboard from a Sale Dock, waiting to be sold. */
 static int cargoShips(Fleet f){return f.saleCargo==null?0:f.saleCargo.size();}
 /**
  * Buys for the first need, in the role's priority order, that a ship on offer can answer within the purse. Used by a small fleet that is lacking nothing in
  * particular, and by a trader with nothing to trade. Says nothing when nothing is affordable.
  */
 static void grow(Fleet f,Handle h){grow(f,h,FleetShopping.priority(f.role));}
 static void grow(Fleet f,Handle h,int[] needs){
  if(now()<f.nextShopping||now()<f.nextGrow)return;
  f.nextGrow=now()+FleetSettings.shopDays();
  List<FleetShopping.Candidate> offers=h.offers(f.baseId,h.rangeLY());
  for(int need:needs){
   if(FleetShopping.choose(need,offers,f.purse,h.upkeepMonth())!=null){shopFor(f,h,need);return;}
  }
 }
 /** Buys (or swaps for) the ship that best answers the need, if the purse allows. */
 static void shopFor(Fleet f,Handle h,int need){
  if(need==FleetShopping.NONE||now()<f.nextShopping)return;
  f.nextShopping=now()+FleetSettings.shopDays();
  List<FleetShopping.Candidate> offers=h.offers(f.baseId,h.rangeLY());
  int held=(f.salvaged==null?0:f.salvaged.size())+(f.forSale==null?0:f.forSale.size())+cargoShips(f);
  if(f.shipIds.size()-held>=FleetSettings.maxShips()){swap(f,h,need,offers);return;}
  FleetShopping.Candidate c=FleetShopping.choose(need,offers,f.purse,h.upkeepMonth());
  if(c==null){
   if(now()-f.lastShopNote>=20f){f.lastShopNote=now();report(f,"Would like more "+FleetShopping.needName(need)+", but no ship for sale within reach is one it can afford ("+(offers==null?0:offers.size())+" looked at; purse "+(int)f.purse+" credits, and it keeps a month's upkeep of about "+(int)h.upkeepMonth()+" in hand).");}
   return;
  }
  Bought b=h.buyShip(f.baseId,c.key);
  if(b==null){report(f,"Tried to buy "+c.name+" but the sale fell through.");return;}
  f.purse=Math.max(0f,f.purse-c.total());f.spent+=c.total();f.spentOnShips+=c.total();f.shipsBought++;
  f.shipIds.add(b.id);f.shipNames.put(b.id,b.name);
  f.retreatDays=null;f.lastFullness=0f;
  report(f,"Bought "+b.name+" ("+b.hull+") for more "+FleetShopping.needName(need)+": "+(int)c.price+" credits for the hull and its standard fit, "+(int)c.crewCost+" to crew it. Purse now "+(int)f.purse+" credits.");
 }
/** A full fleet does not grow: it sells a ship and buys a better one in its place, only when that is a real improvement it can afford. */
 static void swap(Fleet f,Handle h,int need,List<FleetShopping.Candidate> offers){
  List<FleetShopping.Candidate> owned=new ArrayList<FleetShopping.Candidate>();
  List<FleetShopping.Candidate> mine=h.fleetShips();
  if(mine!=null)for(FleetShopping.Candidate c:mine)if(c!=null&&!(f.salvaged!=null&&f.salvaged.contains(c.key))&&!(f.forSale!=null&&f.forSale.contains(c.key))&&!(f.saleCargo!=null&&f.saleCargo.contains(c.key)))owned.add(c);
  FleetShopping.Swap s=FleetShopping.chooseSwap(need,offers,owned,f.purse,h.upkeepMonth());
  if(s==null){
   if(now()-f.lastShopNote>=20f){f.lastShopNote=now();report(f,"The fleet is at "+FleetSettings.maxShips()+" ships and wants more "+FleetShopping.needName(need)+", but no ship for sale would be a worthwhile swap it can afford.");}
   return;
  }
  ShipDrop sd=h.sellShips(f.baseId,new ArrayList<String>(Arrays.asList(s.sell.key)),h.rangeLY(),1f);
  if(sd==null||sd.ids.isEmpty()){report(f,"Meant to sell "+s.sell.name+" for something better, but could not sell it.");return;}
  for(String id:sd.ids){f.shipIds.remove(id);f.shipNames.remove(id);}
  f.purse+=sd.credits;f.earned+=sd.credits;f.kept+=sd.credits;f.shipsSold++;
  Bought b=h.buyShip(f.baseId,s.buy.key);
  if(b==null){report(f,"Sold "+s.sell.name+" for "+(int)sd.credits+" credits to make room for "+s.buy.name+", but the purchase fell through. The credits are in the purse.");return;}
  f.purse=Math.max(0f,f.purse-s.buy.total());f.spent+=s.buy.total();f.spentOnShips+=s.buy.total();f.shipsBought++;f.swaps++;
  f.shipIds.add(b.id);f.shipNames.put(b.id,b.name);
  f.retreatDays=null;f.lastFullness=0f;
  report(f,"Swapped "+s.sell.name+" (sold for "+(int)sd.credits+" credits) for "+b.name+" ("+b.hull+"), better for "+FleetShopping.needName(need)+": "+(int)s.buy.price+" credits for the hull and its standard fit, "+(int)s.buy.crewCost+" to crew it. Purse now "+(int)f.purse+" credits.");
 }
 /** Gives an explorer fleet money from your credits, straight into its purse, wherever it is. */
 public static String fundPurse(String fleetId,float amount){
  Fleet f=get(fleetId);if(!orderable(f)||!f.auto())return "That fleet cannot be funded.";
  if(!enabled())return "Fleet Command is switched off in the mod settings.";
  if(amount<=0)return "Choose an amount.";if(amount>world.credits())return "You cannot afford that.";
  world.charge(amount);f.purse+=amount;f.fundedByYou+=amount;report(f,"You added "+(int)amount+" credits to the purse. Purse now "+(int)f.purse+" credits.");return null;
 }
 /** At the base: unload, take the fleet's cut, restock from storage, buy the rest from the purse, then rest. */
 static void dockAtBase(Fleet f,Handle h){
  clearOldLog(f);
  if(TRADER.equals(f.role)){dockTrader(f,h);return;}
  Dock d=h.dock(f.baseId,f.cut);if(d==null)d=new Dock();
  StringBuilder sb=new StringBuilder("Docked at "+f.baseName+".");
  if(d.ok){
   f.trips++;f.carried=null;f.lastFullness=d.fullness;
   if(d.value>0){
    f.purse+=d.keptCredits;f.earned+=d.value;f.kept+=d.keptCredits;
    sb.append(" Unloaded a haul worth about "+(int)d.value+" credits"+(d.stored==null||d.stored.isEmpty()?"":": "+d.stored)+". The fleet kept "+(int)d.keptCredits+" credits as its share ("+Math.round(f.cut*100)+"%); the rest is in storage at the base.");
   }else sb.append(" Nothing to unload.");
  }else sb.append(" "+(d.text==null||d.text.isEmpty()?"The haul could not be stored, so the fleet keeps carrying it.":d.text));
  if(d.ok&&f.salvaged!=null&&!f.salvaged.isEmpty()){// ships it recovered go into the base's storage, not along on the next trip
   ShipDrop sd=h.unloadShips(f.baseId,new ArrayList<String>(f.salvaged));
   if(sd!=null&&!sd.ids.isEmpty()){
    for(String id:sd.ids){f.shipIds.remove(id);f.salvaged.remove(id);}
    f.shipsStored+=sd.ids.size();
    sb.append(" Put "+sd.ids.size()+" recovered ship"+(sd.ids.size()==1?"":"s")+" into storage at the base: "+join(sd.names)+".");
   }
  }
  if(d.ok&&f.forSale!=null&&!f.forSale.isEmpty()){// ships worth selling rather than keeping go to a market
   ShipDrop sd=h.sellShips(f.baseId,new ArrayList<String>(f.forSale),h.rangeLY(),f.cut);
   if(sd!=null&&!sd.ids.isEmpty()){
    for(String id:sd.ids){f.shipIds.remove(id);f.forSale.remove(id);}
    float mine=sd.credits*f.cut;f.purse+=mine;f.earned+=sd.credits;f.kept+=mine;f.shipsSold+=sd.ids.size();
    sb.append(" Sold "+sd.ids.size()+" recovered ship"+(sd.ids.size()==1?"":"s")+(sd.where==null?"":" at "+sd.where)+" for "+(int)sd.credits+" credits: "+join(sd.names)+". The fleet kept "+(int)mine+" credits.");
   }else sb.append(" It could not sell "+f.forSale.size()+" recovered ship"+(f.forSale.size()==1?"":"s")+" yet, so it keeps them aboard.");
  }
  String drew=h.restock(f.baseId);if(drew!=null&&!drew.isEmpty())sb.append(" "+drew);
  if(f.purse>0&&h.docked()){float spent=h.resupply(f.purse*FleetSettings.baseSpend());if(spent>0){f.purse=Math.max(0,f.purse-spent);f.spent+=spent;sb.append(" Bought supplies and repairs for "+(int)spent+" credits from its purse.");}}
  if(PRIVATEER.equals(f.role))sb.append(" "+f.bounties+" bount"+(f.bounties==1?"y":"ies")+" collected so far.");
  sb.append(" Purse: "+(int)f.purse+" credits (earned "+(int)f.earned+" in all, kept "+(int)f.kept+", spent "+(int)f.spent+"). Base storage: "+h.storageReport(f.baseId));
  f.phase="rest";f.restUntil=now()+FleetSettings.restDays();f.lastRemind=now();
  if(f.standDown)sb.append(" Standing down: it will wait here until you tell it to resume.");
  alert(f,sb.toString());
 }
 /** Called on every load: re-links nothing in the save, but reports fleets that need attention and removes nothing. */
 public static void onLoad(){
  State s=state();if(s==null||!enabled())return;
  for(Fleet f:s.fleets)if(f.active())f.missing=0;
 }
 /** Forgets that the Intel page was checked, so a newly loaded campaign checks again. */
 static void reset(){intelChecked=false;FleetRecovery.reset();}
}
