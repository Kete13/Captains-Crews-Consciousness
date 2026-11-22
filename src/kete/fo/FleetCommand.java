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
 public static final String HOLDING="holding",TRAVELLING="travelling",RECALLING="recalling",LOST="lost",DISBANDED="disbanded";

 public static class Event{public long ts;public String when,text;}
 public static class Fleet{
  public String id,name,commanderId,commanderName,commanderPortrait,status=HOLDING,homeId,homeName,destId,destName;
  public List<String> shipIds=new ArrayList<String>();
  public Map<String,String> shipNames=new LinkedHashMap<String,String>();
  /** Ships that left this fleet other than by rejoining (for the later recovery phase); ids and names only. */
  public Map<String,String> lostShips=new LinkedHashMap<String,String>();
  public float budget,spent;public long created;
  public int missing;
  public List<Event> history=new ArrayList<Event>();
  public boolean active(){return !LOST.equals(status)&&!DISBANDED.equals(status);}
 }
 public static class State{public int version=1,next=1;public List<Fleet> fleets=new ArrayList<Fleet>();}

 /** A place a fleet can be sent. */
 public static final class Place{
  public final String id,name;public Place(String id,String name){this.id=id;this.name=name;}
 }
 /** The live campaign fleet behind a record. */
 public interface Handle{
  boolean alive();
  List<FleetMemberAPI> members();
  /** True when the fleet has reached the place it was last sent to (or has no assignment left). */
  boolean arrived();
  void sendTo(Place place);
  void hold();
  boolean nearPlayer();
  String where();
  /** The campaign entity to mark on the map, or null when there is none. */
  com.fs.starfarer.api.campaign.SectorEntityToken token();
  /** Moves every ship back into the player's fleet and removes the campaign fleet. */
  boolean returnToPlayer();
 }
 /** Everything FleetCommand needs from the game. Replaced in tests. */
 public interface World{
  boolean enabled();
  long timestamp();
  String date();
  float days(float seconds);
  float credits();
  void charge(float credits);
  void refund(float credits);
  List<FleetMemberAPI> playerShips();
  FleetMemberAPI flagship();
  List<Place> places();
  Place nearestPlace();
  /** Takes the ships out of the player's fleet into a new campaign fleet carrying the id. Returns null if that failed. */
  Handle spawn(String fleetId,String name,List<FleetMemberAPI> ships,PersonAPI commander);
  Handle find(String fleetId);
  void tell(String text);
 }
 public static World world=new FleetCommandWorld();
 /** Monthly upkeep in credits of one ship. Replaceable in tests. */
 public static java.util.function.Function<FleetMemberAPI,Float> upkeep=new java.util.function.Function<FleetMemberAPI,Float>(){
  public Float apply(FleetMemberAPI m){
   try{float supplies=m.getStats().getSuppliesPerMonth().getModifiedValue();float price=Global.getSettings().getCommoditySpec("supplies").getBasePrice();return Math.max(0,supplies*price);}
   catch(Throwable t){return 0f;}
  }
 };
 /** Minimum prepaid budget; LunaLib setting with a safe default. */
 public static int minBudget(){return AiSub.setting("kete_fc_minBudget",10000,0,10000000);}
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
  }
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

 static void log(Fleet f,String text){
  Event e=new Event();e.ts=world.timestamp();e.when=world.date();e.text=text;f.history.add(e);
  while(f.history.size()>HISTORY_LIMIT)f.history.remove(0);
 }
 static void announce(Fleet f,String text){log(f,text);world.tell("Fleet Command: "+f.name+" - "+text);}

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
 /** Daily running cost of a set of ships. */
 public static float dailyCost(Collection<FleetMemberAPI> ships){
  float monthly=0;for(FleetMemberAPI m:ships){Float v=upkeep.apply(m);monthly+=v==null?0:v;}return monthly/30f;
 }

 // ---- creation ------------------------------------------------------------------------------------
 /** Returns an error text, or null when these ships, commander and budget would make a valid fleet. */
 public static String check(List<FleetMemberAPI> ships,FleetMemberAPI commanderShip,float budget){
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
  if(budget<minBudget())return "The operating budget must be at least "+minBudget()+" credits.";
  if(budget>world.credits())return "You cannot afford that budget.";
  return null;
 }
 /** Creates a fleet. Returns an error text, or null on success. */
 public static String create(String name,List<FleetMemberAPI> ships,FleetMemberAPI commanderShip,float budget){
  String error=check(ships,commanderShip,budget);if(error!=null)return error;
  State s=state();if(s==null)return "No campaign is loaded.";
  Fleet f=new Fleet();f.id="fc"+s.next;
  PersonAPI commander=commanderShip.getCaptain();
  f.name=name==null||name.trim().isEmpty()?"Fleet "+s.next:name.trim();
  f.commanderId=commander.getId();f.commanderName=commander.getNameString();try{f.commanderPortrait=commander.getPortraitSprite();}catch(RuntimeException ignored){}f.budget=budget;f.created=world.timestamp();
  for(FleetMemberAPI m:ships){f.shipIds.add(m.getId());f.shipNames.put(m.getId(),m.getShipName());}
  Place home=world.nearestPlace();if(home!=null){f.homeId=home.id;f.homeName=home.name;}
  // Register first so the ships count as held while they move; undo cleanly if the game refuses.
  s.next++;s.fleets.add(f);
  Handle h;try{h=world.spawn(f.id,f.name,new ArrayList<FleetMemberAPI>(ships),commander);}catch(RuntimeException e){h=null;}
  if(h==null){s.fleets.remove(f);return "The fleet could not be created.";}
  world.charge(budget);
  FleetCommandIntel.sync();
  log(f,"Fleet formed with "+ships.size()+" ship"+(ships.size()==1?"":"s")+" under "+f.commanderName+". Operating budget "+(int)budget+" credits.");
  return null;
 }

 // ---- orders --------------------------------------------------------------------------------------
 static boolean orderable(Fleet f){return f!=null&&f.active();}
 /** Sends the fleet to a place and holds it there. */
 public static String sendTo(String fleetId,Place place){
  Fleet f=get(fleetId);if(!orderable(f))return "That fleet cannot take orders.";
  if(!enabled())return "Fleet Command is switched off in the mod settings.";
  if(place==null)return "Choose a destination.";
  Handle h=world.find(f.id);if(h==null||!h.alive())return "The fleet cannot be reached.";
  h.sendTo(place);f.status=TRAVELLING;f.destId=place.id;f.destName=place.name;f.missing=0;
  log(f,"Ordered to "+place.name+".");return null;
 }
 /** Recalls the fleet to its home place (or the given one) to wait for the player. */
 public static String recall(String fleetId,Place place){
  Fleet f=get(fleetId);if(!orderable(f))return "That fleet cannot take orders.";
  if(!enabled())return "Fleet Command is switched off in the mod settings.";
  Handle h=world.find(f.id);if(h==null||!h.alive())return "The fleet cannot be reached.";
  if(place==null&&f.homeId!=null)for(Place p:world.places())if(f.homeId.equals(p.id))place=p;
  if(place==null)place=world.nearestPlace();
  if(place==null){h.hold();f.status=HOLDING;f.destId=null;f.destName=null;log(f,"Recalled; no destination was available, so it holds position.");return null;}
  h.sendTo(place);f.status=RECALLING;f.destId=place.id;f.destName=place.name;f.missing=0;
  log(f,"Recalled to "+place.name+".");return null;
 }
 public static String fund(String fleetId,float amount){
  Fleet f=get(fleetId);if(!orderable(f))return "That fleet cannot be funded.";
  if(amount<=0)return "Choose an amount.";if(amount>world.credits())return "You cannot afford that.";
  world.charge(amount);f.budget+=amount;log(f,"Budget increased by "+(int)amount+" credits to "+(int)f.budget+".");return null;
 }
 /** True when the fleet can rejoin the player right now. */
 public static boolean canRejoin(Fleet f){
  if(!orderable(f)||!enabled())return false;Handle h=world.find(f.id);
  return h!=null&&h.alive()&&h.nearPlayer()&&!TRAVELLING.equals(f.status)&&!RECALLING.equals(f.status);
 }
 /** Returns the ships to the player's fleet and refunds what is left of the budget. */
 public static String rejoin(String fleetId){
  Fleet f=get(fleetId);if(!orderable(f))return "That fleet cannot rejoin.";
  if(!canRejoin(f))return "The fleet must be holding position near you to rejoin.";
  Handle h=world.find(f.id);
  if(!h.returnToPlayer())return "The ships could not rejoin your fleet.";
  float left=Math.max(0,f.budget);if(left>0)world.refund(left);
  f.status=DISBANDED;f.budget=0;f.destId=null;f.destName=null;
  FleetCommandIntel.sync();
  log(f,"Rejoined your fleet. "+(int)left+" credits of the budget were returned.");
  world.tell("Fleet Command: "+f.name+" rejoined your fleet.");return null;
 }

 // ---- simulation ----------------------------------------------------------------------------------
 static boolean intelChecked;
 /** Called from the Command Crew tick with raw campaign seconds. */
 public static void advance(float seconds){
  if(!enabled())return;
  if(!intelChecked){intelChecked=true;try{FleetCommandIntel.ensure();}catch(Throwable ignored){}}// the setting may have been switched on after loading
  float days=world.days(seconds);if(days<=0)return;
  State s=state();if(s==null)return;
  for(Fleet f:new ArrayList<Fleet>(s.fleets))if(f.active())tick(f,days);
  FleetCommandIntel.sync();
 }
 static void tick(Fleet f,float days){
  Handle h=world.find(f.id);
  if(h==null||!h.alive()){
   // One missed lookup must never end a fleet: only repeated misses do.
   if(++f.missing>=MISSING_LIMIT){f.status=LOST;announce(f,"Contact lost. The fleet can no longer be found.");}
   return;
  }
  f.missing=0;
  // Ships that are gone from the fleet are recorded, never silently forgotten.
  Set<String> present=new HashSet<String>();for(FleetMemberAPI m:h.members())present.add(m.getId());
  for(String id:new ArrayList<String>(f.shipIds)){
   if(present.contains(id))continue;
   f.shipIds.remove(id);String name=f.shipNames.get(id);f.lostShips.put(id,name==null?"a ship":name);
   announce(f,(name==null?"A ship":name)+" was lost.");
  }
  if(f.shipIds.isEmpty()){f.status=LOST;announce(f,"No ships remain. The fleet is lost.");return;}
  // Budget.
  // The budget never goes below zero; the journey home after it is spent is not charged.
  float cost=Math.min(f.budget,dailyCost(h.members())*days);f.budget-=cost;f.spent+=cost;
  if(f.budget<=0&&!RECALLING.equals(f.status)){f.budget=0;announce(f,"The operating budget is spent. Recalling.");recall(f.id,null);}
  // Arrival.
  if((TRAVELLING.equals(f.status)||RECALLING.equals(f.status))&&h.arrived()){
   String at=f.destName==null?h.where():f.destName;
   f.status=HOLDING;f.destId=null;f.destName=null;h.hold();announce(f,"Arrived at "+at+".");
  }
 }

 /** Called on every load: re-links nothing in the save, but reports fleets that need attention and removes nothing. */
 public static void onLoad(){
  State s=state();if(s==null||!enabled())return;
  for(Fleet f:s.fleets)if(f.active())f.missing=0;
 }
 /** Forgets that the Intel page was checked, so a newly loaded campaign checks again. */
 static void reset(){intelChecked=false;}
}
