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
import com.fs.starfarer.api.util.Misc;

/** The real game behind {@link FleetCommand.World}. Everything the game does for Fleet Command happens here. */
final class FleetCommandWorld implements FleetCommand.World{
 static final String ID_KEY="$kete_fc_id",DEST_KEY="$kete_fc_dest";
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
 public FleetCommand.Place nearestPlace(){List<FleetCommand.Place> all=places();return all.isEmpty()?null:all.get(0);}
 /** Distance that puts other star systems far away rather than comparing unrelated coordinates. */
 static float distance(SectorEntityToken a,SectorEntityToken b){
  if(a.getContainingLocation()!=b.getContainingLocation())return 1000000f+Misc.getDistanceLY(a,b)*1000f;
  return Misc.getDistance(a,b);
 }
 static SectorEntityToken entityOf(String marketId){
  if(marketId==null)return null;MarketAPI m=Global.getSector().getEconomy().getMarket(marketId);return m==null?null:m.getPrimaryEntity();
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
   fleet.clearAssignments();fleet.despawn();
   cache.remove(fleet.getMemoryWithoutUpdate().getString(ID_KEY));
   return true;
  }
 }
}
