package kete.fo;

import java.lang.ref.WeakReference;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.characters.OfficerDataAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.fleets.FleetFactoryV3;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.FleetTypes;
import com.fs.starfarer.api.impl.campaign.ids.MemFlags;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.impl.campaign.procgen.SalvageEntityGenDataSpec;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.SalvageEntity;
import com.fs.starfarer.api.util.Misc;

/** The real game behind {@link FleetCommand.World}. Everything the game does for Fleet Command happens here. */
final class FleetCommandWorld implements FleetCommand.World{
 static final String ID_KEY="$kete_fc_id",DEST_KEY="$kete_fc_dest",DONE_KEY="$kete_fc_done",SCOUTED_KEY="$kete_fc_scouted";
 /** Close enough to count as arrived or as "near the player". */
 static final float ARRIVED=300f,NEAR_PLAYER=600f;
 private static final Map<String,WeakReference<CampaignFleetAPI>> cache=new HashMap<String,WeakReference<CampaignFleetAPI>>();

 public boolean enabled(){
  try{Boolean v=lunalib.lunaSettings.LunaSettings.getBoolean("legendary_hero_hulls","kete_fc_enabled");return v!=null&&v;}catch(Throwable t){return false;}
 }
 public long timestamp(){return Global.getSector().getClock().getTimestamp();}
 public String date(){return Global.getSector().getClock().getDateString();}
 public float days(float seconds){return Global.getSector().getClock().convertToDays(seconds);}
 public float credits(){return Global.getSector().getPlayerFleet().getCargo().getCredits().get();}
 public void charge(float credits){Global.getSector().getPlayerFleet().getCargo().getCredits().subtract(credits);}
 public void refund(float credits){Global.getSector().getPlayerFleet().getCargo().getCredits().add(credits);}
 public List<FleetMemberAPI> playerShips(){return Plugin.members();}
 public FleetMemberAPI flagship(){return Global.getSector().getPlayerFleet().getFlagship();}
 public void tell(String text){try{Global.getSector().getCampaignUI().addMessage(text);}catch(Throwable ignored){}}

 // ---- places ----------------------------------------------------------------------------------------
 public List<FleetCommand.Place> places(){
  List<FleetCommand.Place> out=new ArrayList<FleetCommand.Place>();
  final CampaignFleetAPI player=Global.getSector().getPlayerFleet();
  List<MarketAPI> markets=new ArrayList<MarketAPI>();
  for(MarketAPI m:Global.getSector().getEconomy().getMarketsCopy()){
   if(m.isHidden()||m.getPrimaryEntity()==null||m.getPrimaryEntity().getContainingLocation()==null||m.getFaction()==null)continue;
   if(m.getFaction().isHostileTo(Factions.PLAYER))continue;
   markets.add(m);
  }
  Collections.sort(markets,new Comparator<MarketAPI>(){public int compare(MarketAPI a,MarketAPI b){return Float.compare(distance(player,a.getPrimaryEntity()),distance(player,b.getPrimaryEntity()));}});
  for(MarketAPI m:markets){
   String system=m.getPrimaryEntity().getContainingLocation().getName();
   out.add(new FleetCommand.Place(m.getId(),m.getName()+(system==null?"":" ("+system+")")));
  }
  return out;
 }
 static FleetCommand.Place placeOf(MarketAPI m){
  String system=m.getPrimaryEntity()==null||m.getPrimaryEntity().getContainingLocation()==null?null:m.getPrimaryEntity().getContainingLocation().getName();
  return new FleetCommand.Place(m.getId(),m.getName()+(system==null?"":" ("+system+")"));
 }
 static boolean friendly(MarketAPI m){
  return m!=null&&!m.isHidden()&&m.getPrimaryEntity()!=null&&m.getPrimaryEntity().getContainingLocation()!=null&&m.getFaction()!=null&&!m.getFaction().isHostileTo(Factions.PLAYER);
 }
 public FleetCommand.Place place(String id){
  if(id==null)return null;MarketAPI m=Global.getSector().getEconomy().getMarket(id);if(m!=null)return friendly(m)?placeOf(m):null;
  SectorEntityToken e=Global.getSector().getEntityById(id);
  return e==null||e.isExpired()||e.getContainingLocation()==null?null:new FleetCommand.Place(id,e.getName()+(e.getContainingLocation().getName()==null?"":" ("+e.getContainingLocation().getName()+")"));
 }
 // ---- mission targets -------------------------------------------------------------------------------
 /** What the mod can do with an entity. Anything else is scouted and left exactly as it was. */
 static boolean recoverable(SectorEntityToken e){
  if(e==null||e.isExpired()||e.getCustomEntityType()==null||!e.hasTag(Tags.SALVAGEABLE))return false;
  if(e.hasTag(Tags.STORY_CRITICAL)||Misc.isStoryCritical(e.getMemoryWithoutUpdate()))return false;
  com.fs.starfarer.api.campaign.rules.MemoryAPI m=e.getMemoryWithoutUpdate();
  if(m.getBoolean(DONE_KEY)||m.getBoolean("$hasDefenders")||m.contains("$defenderFleet")||m.contains(MemFlags.SALVAGE_SPECIAL_DATA)||m.contains(MemFlags.SALVAGE_DEFENDER_OVERRIDE))return false;
  return spec(e)!=null;
 }
 static SalvageEntityGenDataSpec spec(SectorEntityToken e){
  try{return (SalvageEntityGenDataSpec)Global.getSettings().getSpec(SalvageEntityGenDataSpec.class,e.getCustomEntityType(),true);}catch(Throwable t){return null;}
 }
 public List<FleetCommand.Target> targets(){
  final CampaignFleetAPI player=Global.getSector().getPlayerFleet();List<SectorEntityToken> found=new ArrayList<SectorEntityToken>();
  for(LocationAPI loc:Global.getSector().getAllLocations()){
   if(!(loc instanceof StarSystemAPI)||!((StarSystemAPI)loc).isEnteredByPlayer())continue;
   for(SectorEntityToken e:loc.getEntitiesWithTag(Tags.SALVAGEABLE))if(known(e))found.add(e);
   for(SectorEntityToken e:loc.getEntitiesWithTag(Tags.STATION))if(known(e)&&e.getMarket()==null&&!found.contains(e))found.add(e);
  }
  Collections.sort(found,new Comparator<SectorEntityToken>(){public int compare(SectorEntityToken a,SectorEntityToken b){return Float.compare(distance(player,a),distance(player,b));}});
  List<FleetCommand.Target> out=new ArrayList<FleetCommand.Target>();
  for(SectorEntityToken e:found){
   if(e.getMemoryWithoutUpdate().getBoolean(DONE_KEY))continue;
   out.add(new FleetCommand.Target(recoverable(e)?"salvage":"scout",e.getId(),e.getName()+(e.getContainingLocation().getName()==null?"":" ("+e.getContainingLocation().getName()+")")));
  }
  return out;
 }
 /** Only things the player has already found: nothing hidden is ever offered. */
 static boolean known(SectorEntityToken e){return e!=null&&!e.isExpired()&&e.getId()!=null&&!e.isDiscoverable()&&e.getContainingLocation()!=null;}
 public List<FleetCommand.Place> systems(){
  final CampaignFleetAPI player=Global.getSector().getPlayerFleet();Map<String,MarketAPI> first=new LinkedHashMap<String,MarketAPI>();
  for(MarketAPI m:Global.getSector().getEconomy().getMarketsCopy()){
   if(!friendly(m)||m.getStarSystem()==null)continue;
   MarketAPI have=first.get(m.getStarSystem().getId());
   if(have==null||distance(player,m.getPrimaryEntity())<distance(player,have.getPrimaryEntity()))first.put(m.getStarSystem().getId(),m);
  }
  List<MarketAPI> reps=new ArrayList<MarketAPI>(first.values());
  Collections.sort(reps,new Comparator<MarketAPI>(){public int compare(MarketAPI a,MarketAPI b){return Float.compare(distance(player,a.getPrimaryEntity()),distance(player,b.getPrimaryEntity()));}});
  List<FleetCommand.Place> out=new ArrayList<FleetCommand.Place>();
  for(MarketAPI m:reps)out.add(new FleetCommand.Place(m.getStarSystem().getId(),m.getStarSystem().getName()));
  return out;
 }
 public List<FleetCommand.Place> stops(String systemId){
  List<MarketAPI> in=new ArrayList<MarketAPI>();
  for(MarketAPI m:Global.getSector().getEconomy().getMarketsCopy())if(friendly(m)&&m.getStarSystem()!=null&&m.getStarSystem().getId().equals(systemId))in.add(m);
  Collections.sort(in,new Comparator<MarketAPI>(){public int compare(MarketAPI a,MarketAPI b){
   return Float.compare(a.getPrimaryEntity().getLocation().length(),b.getPrimaryEntity().getLocation().length());}});
  List<FleetCommand.Place> out=new ArrayList<FleetCommand.Place>();for(MarketAPI m:in)out.add(placeOf(m));return out;
 }
 static LocationAPI location(String id){
  if(id==null)return null;
  if(Global.getSector().getHyperspace().getId().equals(id))return Global.getSector().getHyperspace();
  return Global.getSector().getStarSystem(id);
 }
 public SectorEntityToken markerAt(String locId,float x,float y){
  LocationAPI loc=location(locId);return loc==null?null:loc.createToken(x,y);
 }
 public FleetCommand.Place nearestPlace(){List<FleetCommand.Place> all=places();return all.isEmpty()?null:all.get(0);}
 /** Distance that puts other star systems far away rather than comparing unrelated coordinates. */
 static float distance(SectorEntityToken a,SectorEntityToken b){
  if(a.getContainingLocation()!=b.getContainingLocation())return 1000000f+Misc.getDistanceLY(a,b)*1000f;
  return Misc.getDistance(a,b);
 }
 static SectorEntityToken entityOf(String marketId){
  if(marketId==null)return null;MarketAPI m=Global.getSector().getEconomy().getMarket(marketId);
  return m!=null?m.getPrimaryEntity():Global.getSector().getEntityById(marketId);
 }

 // ---- fleets ----------------------------------------------------------------------------------------
 public FleetCommand.Handle spawn(String fleetId,String name,List<FleetMemberAPI> ships,PersonAPI commander){
  CampaignFleetAPI player=Global.getSector().getPlayerFleet();LocationAPI where=player.getContainingLocation();if(where==null)return null;
  CampaignFleetAPI fleet=FleetFactoryV3.createEmptyFleet(Factions.PLAYER,FleetTypes.TASK_FORCE,null);
  fleet.setName(name);fleet.setNoFactionInName(true);
  fleet.getMemoryWithoutUpdate().set(ID_KEY,fleetId);
  fleet.getMemoryWithoutUpdate().set(MemFlags.MEMORY_KEY_NO_REP_IMPACT,true);
  fleet.getMemoryWithoutUpdate().set(MemFlags.MEMORY_KEY_FLEET_DO_NOT_GET_SIDETRACKED,true);
  fleet.setNoAutoDespawn(true);
  where.spawnFleet(player,60f,60f,fleet);
  Misc.setFlagWithReason(fleet.getMemoryWithoutUpdate(),MemFlags.FLEET_DO_NOT_IGNORE_PLAYER,"kete_fc",false,-1f);
  move(player,fleet,ships);
  FleetMemberAPI lead=null;for(FleetMemberAPI m:ships)if(m.getCaptain()==commander)lead=m;
  fleet.setCommander(commander);if(lead!=null)fleet.getFleetData().setFlagship(lead);
  fleet.getFleetData().sort();fleet.forceSync();
  cache.put(fleetId,new WeakReference<CampaignFleetAPI>(fleet));
  Handle h=new Handle(fleet);h.hold();return h;
 }
 /** Moves ships and their officers from one fleet to another. Ships and people are moved, never copied. */
 static void move(CampaignFleetAPI from,CampaignFleetAPI to,List<FleetMemberAPI> ships){
  for(FleetMemberAPI m:ships){
   PersonAPI captain=m.getCaptain();OfficerDataAPI data=captain==null||captain.isDefault()||captain.isAICore()?null:from.getFleetData().getOfficerData(captain);
   from.getFleetData().removeFleetMember(m);
   if(data!=null){from.getFleetData().removeOfficer(captain);to.getFleetData().addOfficer(data);}
   to.getFleetData().addFleetMember(m);
   if(captain!=null)m.setCaptain(captain);
  }
 }
 public FleetCommand.Handle find(String fleetId){
  WeakReference<CampaignFleetAPI> ref=cache.get(fleetId);CampaignFleetAPI f=ref==null?null:ref.get();
  if(f!=null&&f.isAlive()&&fleetId.equals(f.getMemoryWithoutUpdate().getString(ID_KEY)))return new Handle(f);
  for(LocationAPI loc:Global.getSector().getAllLocations())
   for(CampaignFleetAPI candidate:loc.getFleets())
    if(fleetId.equals(candidate.getMemoryWithoutUpdate().getString(ID_KEY))){cache.put(fleetId,new WeakReference<CampaignFleetAPI>(candidate));return new Handle(candidate);}
  return null;
 }

 static final class Handle implements FleetCommand.Handle{
  final CampaignFleetAPI fleet;Handle(CampaignFleetAPI fleet){this.fleet=fleet;}
  static final float THREAT_RANGE=2500f;
  public FleetComms.Link link(){
   CampaignFleetAPI player=Global.getSector().getPlayerFleet();if(player==null||fleet.getContainingLocation()==null)return new FleetComms.Link(FleetComms.DISCONNECTED,0f);
   boolean relay=false;
   for(SectorEntityToken e:fleet.getContainingLocation().getEntitiesWithTag(Tags.COMM_RELAY))
    if(e.getFaction()!=null&&!e.getFaction().isHostileTo(Factions.PLAYER)){relay=true;break;}
   return FleetComms.classify(nearPlayer(),relay,Misc.getDistanceLY(player,fleet));
  }
  public FleetDoctrine.Threat threat(){
   float mine=Math.max(1f,fleet.getFleetPoints()),hostile=0;int n=0;
   for(CampaignFleetAPI other:Misc.getNearbyFleets(fleet,THREAT_RANGE)){
    if(other==fleet||other.isPlayerFleet()||!other.isHostileTo(fleet)||other.getBattle()!=null&&other.getBattle().isPlayerInvolved())continue;
    hostile+=other.getFleetPoints();n++;
   }
   return new FleetDoctrine.Threat(hostile/mine,n);
  }
  public FleetDoctrine.Condition condition(){
   List<FleetMemberAPI> ms=members();if(ms.isEmpty())return FleetDoctrine.Condition.FINE;
   float hull=0,cr=0;for(FleetMemberAPI m:ms){hull+=m.getStatus().getHullFraction();cr+=m.getRepairTracker().getCR();}
   CargoAPI cargo=fleet.getCargo();
   float supplies=cargo.getMaxCapacity()<=0?1f:cargo.getSupplies()/cargo.getMaxCapacity(),fuel=cargo.getMaxFuel()<=0?1f:cargo.getFuel()/cargo.getMaxFuel();
   return new FleetDoctrine.Condition(hull/ms.size(),cr/ms.size(),supplies,fuel);
  }
  public String personality(){
   PersonAPI c=fleet.getCommander();
   try{return c==null||c.getPersonalityAPI()==null?"steady":c.getPersonalityAPI().getId();}catch(RuntimeException e){return "steady";}
  }
  public FleetCommand.Place fallback(){
   MarketAPI best=null;float bestD=Float.MAX_VALUE;
   for(MarketAPI m:Global.getSector().getEconomy().getMarketsCopy()){
    if(!friendly(m))continue;float d=distance(fleet,m.getPrimaryEntity());if(d<bestD){bestD=d;best=m;}
   }
   return best==null?null:placeOf(best);
  }
  private MarketAPI dockedMarket(){
   for(MarketAPI m:Global.getSector().getEconomy().getMarketsCopy())
    if(friendly(m)&&m.getPrimaryEntity().getContainingLocation()==fleet.getContainingLocation()&&Misc.getDistance(fleet,m.getPrimaryEntity())<ARRIVED+m.getPrimaryEntity().getRadius())return m;
   return null;
  }
  public boolean docked(){return dockedMarket()!=null;}
  public float resupply(float maxCredits){
   if(dockedMarket()==null||maxCredits<=0)return 0f;
   CargoAPI cargo=fleet.getCargo();
   float supplyPrice=Global.getSettings().getCommoditySpec("supplies").getBasePrice()*1.3f,fuelPrice=Global.getSettings().getCommoditySpec("fuel").getBasePrice()*1.3f;
   float wantSupplies=Math.max(0,cargo.getMaxCapacity()*.7f-cargo.getSupplies()),wantFuel=Math.max(0,cargo.getMaxFuel()-cargo.getFuel());
   float repair=0;for(FleetMemberAPI m:members())repair+=(1f-m.getStatus().getHullFraction())*m.getBaseValue()*.1f+(m.getRepairTracker().getMaxCR()-m.getRepairTracker().getCR())*m.getBaseValue()*.05f;
   float total=wantSupplies*supplyPrice+wantFuel*fuelPrice+repair;if(total<=0)return 0f;
   float share=Math.min(1f,maxCredits/total);
   cargo.addSupplies(wantSupplies*share);cargo.addFuel(wantFuel*share);
   for(FleetMemberAPI m:members()){
    m.getStatus().repairFraction(share);
    float max=m.getRepairTracker().getMaxCR(),cr=m.getRepairTracker().getCR();m.getRepairTracker().setCR(cr+(max-cr)*share);
   }
   return total*share;
  }
  public void seek(boolean on){
   Misc.setFlagWithReason(fleet.getMemoryWithoutUpdate(),MemFlags.MEMORY_KEY_MAKE_AGGRESSIVE,"kete_fc",on,-1f);
  }
  /** Visits a target once. Recovery only for plain salvage entities the fleet can work; everything else is only scouted. */
  public FleetCommand.Outcome visit(String kind,String targetId){
   SectorEntityToken e=Global.getSector().getEntityById(targetId);
   if(e==null||e.isExpired())return new FleetCommand.Outcome(false,"The target is gone.",null);
   String name=e.getName();com.fs.starfarer.api.campaign.rules.MemoryAPI m=e.getMemoryWithoutUpdate();
   if(m.getBoolean(DONE_KEY))return new FleetCommand.Outcome(false,name+" has already been dealt with; nothing left to do.",null);
   if(!"salvage".equals(kind)||!recoverable(e)){
    m.set(SCOUTED_KEY,true);
    return new FleetCommand.Outcome(false,"Scouted "+name+". "+("salvage".equals(kind)?"It cannot be recovered by a fleet on its own, so it was left as it was.":"It was left as it was."),null);
   }
   Map<String,Integer> need;try{need=SalvageEntity.computeRequiredToSalvage(e);}catch(Throwable t){need=null;}
   if(need!=null)for(Map.Entry<String,Integer> r:need.entrySet())
    if(fleet.getCargo().getCommodityQuantity(r.getKey())<r.getValue())
     return new FleetCommand.Outcome(false,"Scouted "+name+". Salvaging it needs "+r.getValue()+" "+r.getKey().replace('_',' ')+" and the fleet has too little, so it was left as it was.",null);
   SalvageEntityGenDataSpec spec=spec(e);
   long seed=m.contains(MemFlags.SALVAGE_SEED)?m.getLong(MemFlags.SALVAGE_SEED):name.hashCode()*31L+e.getId().hashCode();
   CargoAPI loot=SalvageEntity.generateSalvage(new Random(seed),1f,1f,1f,spec.getDropValue(),spec.getDropRandom());
   // Mark first: whatever happens next, this target can never pay out twice.
   m.set(DONE_KEY,true);
   String what=describe(loot);fleet.getCargo().addAll(loot);
   if(!e.hasTag(Tags.SALVAGE_ENTITY_NO_REMOVE))Misc.fadeAndExpire(e);
   return new FleetCommand.Outcome(true,"Salvaged "+name+": "+what+". The fleet carries it until it rejoins you.",what);
  }
  static String describe(CargoAPI loot){
   int stacks=0;StringBuilder sb=new StringBuilder();
   for(CargoStackAPI s:loot.getStacksCopy()){stacks++;if(sb.length()<80)sb.append(sb.length()==0?"":", ").append((int)s.getSize()).append(" ").append(s.getDisplayName());}
   return stacks==0?"nothing of value":sb.toString()+(stacks>4?" and more":"");
  }
  public void posture(boolean engage){
   Misc.setFlagWithReason(fleet.getMemoryWithoutUpdate(),MemFlags.MEMORY_KEY_MAKE_NON_AGGRESSIVE,"kete_fc",!engage,-1f);
  }
  public FleetCommand.Position position(){
   LocationAPI loc=fleet.getContainingLocation();if(loc==null)return null;
   return new FleetCommand.Position(loc instanceof StarSystemAPI?((StarSystemAPI)loc).getId():loc.getId(),loc.getName(),fleet.getLocation().x,fleet.getLocation().y);
  }
  public boolean alive(){return fleet.isAlive()&&!fleet.isDespawning()&&fleet.getContainingLocation()!=null&&!fleet.getFleetData().getMembersListCopy().isEmpty();}
  public List<FleetMemberAPI> members(){return fleet.getFleetData().getMembersListCopy();}
  public boolean arrived(){
   SectorEntityToken dest=entityOf(fleet.getMemoryWithoutUpdate().getString(DEST_KEY));
   return dest==null||(dest.getContainingLocation()==fleet.getContainingLocation()&&Misc.getDistance(fleet,dest)<ARRIVED+dest.getRadius());
  }
  public void sendTo(FleetCommand.Place place){
   SectorEntityToken dest=entityOf(place.id);if(dest==null){hold();return;}
   fleet.getMemoryWithoutUpdate().set(DEST_KEY,place.id);
   fleet.clearAssignments();
   fleet.addAssignment(FleetAssignment.GO_TO_LOCATION,dest,1000f,"travelling to "+place.name);
   fleet.addAssignment(FleetAssignment.ORBIT_PASSIVE,dest,1000000f,"waiting at "+place.name);
  }
  public void hold(){
   fleet.getMemoryWithoutUpdate().unset(DEST_KEY);fleet.clearAssignments();
   SectorEntityToken anchor=fleet.getContainingLocation().createToken(fleet.getLocation().x,fleet.getLocation().y);
   fleet.addAssignment(FleetAssignment.ORBIT_PASSIVE,anchor,1000000f,"holding position");
  }
  public boolean nearPlayer(){
   CampaignFleetAPI player=Global.getSector().getPlayerFleet();
   return player!=null&&player.getContainingLocation()==fleet.getContainingLocation()&&Misc.getDistance(player,fleet)<NEAR_PLAYER;
  }
  public String where(){return fleet.getContainingLocation()==null?"unknown":fleet.getContainingLocation().getName();}
  public SectorEntityToken token(){return fleet;}
  public boolean returnToPlayer(){
   CampaignFleetAPI player=Global.getSector().getPlayerFleet();
   List<FleetMemberAPI> ships=new ArrayList<FleetMemberAPI>(members());
   move(fleet,player,ships);
   player.getCargo().addAll(fleet.getCargo());fleet.getCargo().clear();
   fleet.clearAssignments();fleet.despawn();
   cache.remove(fleet.getMemoryWithoutUpdate().getString(ID_KEY));
   return true;
  }
 }
}
