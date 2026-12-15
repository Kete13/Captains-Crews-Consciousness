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
import com.fs.starfarer.api.impl.campaign.ids.Commodities;
import com.fs.starfarer.api.impl.campaign.ids.FleetTypes;
import com.fs.starfarer.api.impl.campaign.ids.MemFlags;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.impl.campaign.procgen.SalvageEntityGenDataSpec;
import com.fs.starfarer.api.impl.campaign.DerelictShipEntityPlugin;
import com.fs.starfarer.api.impl.campaign.ids.Entities;
import com.fs.starfarer.api.impl.campaign.procgen.themes.BaseThemeGenerator;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.special.ShipRecoverySpecial;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.SalvageEntity;
import com.fs.starfarer.api.util.Misc;

/** The real game behind {@link FleetCommand.World}. Everything the game does for Fleet Command happens here. */
final class FleetCommandWorld implements FleetCommand.World{
 static final String ID_KEY="$kete_fc_id",DEST_KEY="$kete_fc_dest",DONE_KEY="$kete_fc_done",SCOUTED_KEY="$kete_fc_scouted";
 /** Close enough to count as arrived or as "near the player". */
 static final float ARRIVED=300f,NEAR_PLAYER=600f;
 private static final Map<String,WeakReference<CampaignFleetAPI>> cache=new HashMap<String,WeakReference<CampaignFleetAPI>>();

 public boolean enabled(){
  try{Boolean v=lunalib.lunaSettings.LunaSettings.getBoolean("legendary_hero_hulls","kete_fc_enabled");return v==null||v;}catch(Throwable t){return true;}
 }
 public void warn(String text){try{Global.getLogger(FleetCommandWorld.class).warn(text);}catch(Throwable ignored){}}
 public long timestamp(){return Global.getSector().getClock().getTimestamp();}
 public String date(){return Global.getSector().getClock().getDateString();}
 public float days(float seconds){return Global.getSector().getClock().convertToDays(seconds);}
 public float credits(){return Global.getSector().getPlayerFleet().getCargo().getCredits().get();}
 public void charge(float credits){Global.getSector().getPlayerFleet().getCargo().getCredits().subtract(credits);}
 public void refund(float credits){Global.getSector().getPlayerFleet().getCargo().getCredits().add(credits);}
 public List<FleetMemberAPI> playerShips(){return Plugin.members();}
 public FleetMemberAPI flagship(){return Global.getSector().getPlayerFleet().getFlagship();}
 public void announce(String fleetId,String portrait,String text){
  try{
   FleetMessage msg=new FleetMessage(text,portrait);
   com.fs.starfarer.api.campaign.comm.IntelInfoPlugin open=null;for(com.fs.starfarer.api.campaign.comm.IntelInfoPlugin i:Global.getSector().getIntelManager().getIntel(FleetIntel.class))if(fleetId!=null&&fleetId.equals(((FleetIntel)i).fleetId)){open=i;break;}
   if(open!=null)Global.getSector().getCampaignUI().addMessage(msg,com.fs.starfarer.api.campaign.comm.CommMessageAPI.MessageClickAction.INTEL_TAB,open);
   else Global.getSector().getCampaignUI().addMessage(msg);
  }catch(Throwable t){tell(text);}
 }
 public float daysSince(long ts){try{return Global.getSector().getClock().getElapsedDaysSince(ts);}catch(Throwable t){return 0f;}}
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
 /** A place the fleet may use as its base: any non-hostile market with storage the player can use, including empty stations that have no colony and are hidden from the economy lists. */
 static boolean baseCandidate(MarketAPI m){
  return m!=null&&m.getPrimaryEntity()!=null&&m.getPrimaryEntity().getContainingLocation()!=null&&m.getFaction()!=null&&!m.getFaction().isHostileTo(Factions.PLAYER);
 }
 public FleetCommand.Place place(String id){
  if(id==null)return null;
  if(id.startsWith("pos:"))return new FleetCommand.Place(id,"a last known position");
  MarketAPI m=marketById(id);if(m!=null)return friendly(m)||validBase(m)?placeOf(m):null;
  SectorEntityToken e=Global.getSector().getEntityById(id);
  return e==null||e.isExpired()||e.getContainingLocation()==null?null:new FleetCommand.Place(id,e.getName()+(e.getContainingLocation().getName()==null?"":" ("+e.getContainingLocation().getName()+")"));
 }
 // ---- mission targets -------------------------------------------------------------------------------
 /** What the mod can do with an entity. Anything else is scouted and left exactly as it was. */
 static boolean recoverable(SectorEntityToken e){
  if(e==null||e.isExpired()||e.getCustomEntityType()==null||!e.hasTag(Tags.SALVAGEABLE))return false;
  if(e.hasTag(Tags.STORY_CRITICAL)||Misc.isStoryCritical(e.getMemoryWithoutUpdate()))return false;
  com.fs.starfarer.api.campaign.rules.MemoryAPI m=e.getMemoryWithoutUpdate();
  if(m.getBoolean(DONE_KEY)||m.getBoolean("$hasDefenders")||m.contains("$defenderFleet")||m.contains(MemFlags.SALVAGE_DEFENDER_OVERRIDE))return false;
  if(m.contains(MemFlags.SALVAGE_SPECIAL_DATA))return !shipData(e).isEmpty();
  return spec(e)!=null||!shipData(e).isEmpty();
 }
 /** The intact ships a derelict holds, when a fleet may simply take them: no other special, no story-point condition. */
 static List<ShipRecoverySpecial.PerShipData> shipData(SectorEntityToken e){
  List<ShipRecoverySpecial.PerShipData> out=new ArrayList<ShipRecoverySpecial.PerShipData>();
  try{
   if(!(e instanceof CustomCampaignEntityAPI)||!(((CustomCampaignEntityAPI)e).getCustomPlugin() instanceof DerelictShipEntityPlugin))return out;
   Object special=e.getMemoryWithoutUpdate().get(MemFlags.SALVAGE_SPECIAL_DATA);
   if(special==null){ShipRecoverySpecial.PerShipData d=((DerelictShipEntityPlugin)((CustomCampaignEntityAPI)e).getCustomPlugin()).getData().ship;if(d!=null&&d.getVariant()!=null)out.add(d);return out;}
   if(!(special instanceof ShipRecoverySpecial.ShipRecoverySpecialData))return out;
   ShipRecoverySpecial.ShipRecoverySpecialData sd=(ShipRecoverySpecial.ShipRecoverySpecialData)special;
   if(Boolean.TRUE.equals(sd.storyPointRecovery)||sd.ships==null)return out;
   for(ShipRecoverySpecial.PerShipData d:sd.ships)if(d!=null&&d.getVariant()!=null)out.add(d);
  }catch(Throwable t){out.clear();}
  return out;
 }
 /** Why a fleet will not work this target alone, in a phrase the player can act on. */
 static String reason(SectorEntityToken e){
  com.fs.starfarer.api.campaign.rules.MemoryAPI m=e.getMemoryWithoutUpdate();
  if(e.hasTag(Tags.STORY_CRITICAL)||Misc.isStoryCritical(m))return "part of a story, best handled by you";
  if(m.getBoolean("$hasDefenders")||m.contains("$defenderFleet")||m.contains(MemFlags.SALVAGE_DEFENDER_OVERRIDE))return "guarded by defenders";
  if(m.contains(MemFlags.SALVAGE_SPECIAL_DATA))return "holds something special that needs your decision";
  if(e.hasTag(Tags.STATION))return "a station, only scouted";
  return "not something a fleet can work alone";
 }
 static SalvageEntityGenDataSpec spec(SectorEntityToken e){
  try{return (SalvageEntityGenDataSpec)Global.getSettings().getSpec(SalvageEntityGenDataSpec.class,e.getCustomEntityType(),true);}catch(Throwable t){return null;}
 }
 // ---- losses, wrecks and captains (phase 4) -----------------------------------------------------------
 static final String PEOPLE_KEY="nc_fleet_people_v1";
 @SuppressWarnings("unchecked")
 static Map<String,PersonAPI> people(){
  Map<String,Object> data=Global.getSector().getPersistentData();Object v=data.get(PEOPLE_KEY);
  if(!(v instanceof Map)){v=new HashMap<String,PersonAPI>();data.put(PEOPLE_KEY,v);}
  return (Map<String,PersonAPI>)v;
 }
 public PersonAPI person(String id){return id==null?null:people().get(id);}
 public void keepPerson(PersonAPI p){if(p!=null&&p.getId()!=null&&!people().containsKey(p.getId()))people().put(p.getId(),p);}
 public boolean giveOfficer(String personId){
  PersonAPI p=person(personId);CampaignFleetAPI player=Global.getSector().getPlayerFleet();if(p==null||player==null)return false;
  if(player.getFleetData().getOfficerData(p)!=null){people().remove(personId);return true;}
  if(Misc.getNumNonMercOfficers(player)>=Misc.getMaxOfficers(player))return false;
  player.getFleetData().addOfficer(p);people().remove(personId);return true;
 }
 public boolean playerNear(String locId,float x,float y,float range){
  CampaignFleetAPI player=Global.getSector().getPlayerFleet();if(player==null||locId==null||player.getContainingLocation()==null)return false;
  if(!locId.equals(player.getContainingLocation().getId()))return false;
  float dx=player.getLocation().x-x,dy=player.getLocation().y-y;return dx*dx+dy*dy<=range*range;
 }
 public float journeyDays(String locId,float x,float y){
  LocationAPI loc=location(locId);if(loc==null)return 30f;
  org.lwjgl.util.vector.Vector2f here=loc instanceof StarSystemAPI?loc.getLocation():new org.lwjgl.util.vector.Vector2f(x,y);
  float best=Float.MAX_VALUE;
  for(MarketAPI m:Global.getSector().getEconomy().getMarketsCopy()){
   if(!friendly(m))continue;LocationAPI ml=m.getPrimaryEntity().getContainingLocation();
   org.lwjgl.util.vector.Vector2f there=ml instanceof StarSystemAPI?ml.getLocation():m.getPrimaryEntity().getLocation();
   best=Math.min(best,Misc.getDistanceLY(here,there));
  }
  return best==Float.MAX_VALUE?30f:Math.min(120f,3f+best*4f);// a lone captain is slow: about four days a light year
 }
 public boolean withPlayer(String shipId){
  try{
   if(shipId==null||Global.getSector().getPlayerFleet()==null)return false;
   for(FleetMemberAPI m:Global.getSector().getPlayerFleet().getFleetData().getMembersListCopy())if(shipId.equals(m.getId()))return true;
  }catch(RuntimeException ignored){}
  return false;
 }
 public boolean protectedShip(FleetMemberAPI m){
  try{
   if(m==null||m.getVariant()==null)return false;
   if(m.getVariant().hasTag(Tags.VARIANT_ALWAYS_RECOVERABLE))return true;
   return heroHull(m)!=null;
  }catch(RuntimeException e){why("ship check failed: "+e);return false;}
 }
 /** The id by which a ship is a legendary hero hull (any of its hull ids, its base hull, its variant, or the built-in Recoverable Frame), or null. Hull ids differ between a ship and its variant for skins and D-mod hulls, so every one is tried. */
 public static String heroHull(FleetMemberAPI m){
  java.util.List<String> ids=new java.util.ArrayList<String>();
  if(m.getHullSpec()!=null){ids.add(m.getHullSpec().getHullId());ids.add(m.getHullSpec().getBaseHullId());}
  if(m.getVariant()!=null){
   if(m.getVariant().getHullSpec()!=null){ids.add(m.getVariant().getHullSpec().getHullId());ids.add(m.getVariant().getHullSpec().getBaseHullId());}
   String v=m.getVariant().getHullVariantId();
   if(v!=null){int cut=v.lastIndexOf('_');while(cut>0){ids.add(v.substring(0,cut));cut=v.lastIndexOf('_',cut-1);}}
  }
  for(String id:ids)if(id!=null&&legendaryhulls.HeroCampaign.isHeroHull(id))return id;
  try{if(m.getVariant()!=null&&m.getVariant().hasHullMod("lh_ship_of_legend"))return "lh_ship_of_legend";}catch(RuntimeException ignored){}
  return null;
 }
 static void why(String reason){try{Global.getLogger(FleetCommandWorld.class).warn("Fleet Command: "+reason);}catch(Throwable ignored){}}
 /** Leaves a persistent, discoverable derelict where the ship was lost: the same pattern the legendary hull wrecks use. */
 public String spawnWreck(FleetCommand.Wreck w,FleetMemberAPI live){
  try{
   LocationAPI loc=location(w.locId);if(loc==null){why("no location with id "+w.locId,w);return null;}
   ShipVariantAPI v=live!=null&&live.getVariant()!=null?live.getVariant().clone():(w.variant==null?null:Global.getSettings().getVariant(w.variant));
   if(v==null){why("no variant for "+w.variant,w);return null;}
   legendaryhulls.ShipOfLegend.protect(v);
   ShipRecoverySpecial.PerShipData ship=new ShipRecoverySpecial.PerShipData(v,ShipRecoverySpecial.ShipCondition.AVERAGE,w.shipName,null,0f);
   ship.nameAlwaysKnown=true;
   DerelictShipEntityPlugin.DerelictShipData params=new DerelictShipEntityPlugin.DerelictShipData(ship,false);
   params.durationDays=Float.MAX_VALUE;
   SectorEntityToken e=BaseThemeGenerator.addSalvageEntity(new Random(w.id.hashCode()),loc,Entities.WRECK,Factions.NEUTRAL,params);
   if(e==null){why("the game returned no entity",w);return null;}
   e.setLocation(w.x,w.y);e.setDiscoverable(true);e.removeTag(Tags.EXPIRES);e.addTag("kete_fc_wreck");
   if(w.hull!=null&&legendaryhulls.HeroCampaign.isHeroHull(w.hull))e.addTag("lh_persistent_hero_wreck");
   ShipRecoverySpecial.ShipRecoverySpecialData special=new ShipRecoverySpecial.ShipRecoverySpecialData("The wreck of "+w.shipName+", lost by "+w.fleetName+", drifts here. Its beacon is still faintly active.");
   special.addShip(ship);special.storyPointRecovery=false;special.notNowOptionExits=true;
   Misc.setSalvageSpecial(e,special);
   return e.getId();
  }catch(RuntimeException ex){why("exception "+ex,w);try{Global.getLogger(FleetCommandWorld.class).warn("Fleet Command: wreck exception",ex);}catch(Throwable ignored){}return null;}
 }
 /** Says in the game log why a wreck could not be placed: this used to fail silently. */
 static void why(String reason,FleetCommand.Wreck w){try{Global.getLogger(FleetCommandWorld.class).warn("Fleet Command: could not place the wreck of "+w.shipName+": "+reason);}catch(Throwable ignored){}}
 public String wreckStatus(String entityId){
  SectorEntityToken e=entityId==null?null:Global.getSector().getEntityById(entityId);
  if(e==null||e.isExpired()||e.getMemoryWithoutUpdate().getBoolean(DONE_KEY)){gone(entityId,e);return "gone";}
  return e.isDiscoverable()?"present":"found";
 }
 /** Only things the player has already found: nothing hidden is ever offered. */
 /** Records in the game log why a target no longer exists, so a vanished derelict can be traced. */
 static String gone(String id,SectorEntityToken e){
  String why=e==null?"no entity with id "+id+" is registered":e.isExpired()?"entity "+id+" has expired":"entity "+id+" was already dealt with";
  try{Global.getLogger(FleetCommandWorld.class).warn("Fleet Command: target gone: "+why);}catch(Throwable ignored){}
  return why;
 }
 static boolean known(SectorEntityToken e){return e!=null&&!e.isExpired()&&e.getId()!=null&&!e.isDiscoverable()&&e.getContainingLocation()!=null;}
 /** Where a sweep starts: the system's jump point nearest the player in hyperspace (where a fleet arriving from outside comes in); any gate, then the star, only if there is none. */
 static SectorEntityToken sweepStart(StarSystemAPI s){
  CampaignFleetAPI player=Global.getSector().getPlayerFleet();SectorEntityToken best=null;float bestD=Float.MAX_VALUE;
  for(Object o:s.getEntities(com.fs.starfarer.api.campaign.JumpPointAPI.class)){
   SectorEntityToken e=(SectorEntityToken)o;if(e.isExpired())continue;
   float d=player==null?0f:Misc.getDistance(player.getLocationInHyperspace(),e.getLocationInHyperspace());
   if(best==null||d<bestD){best=e;bestD=d;}
  }
  if(best!=null)return best;
  for(SectorEntityToken e:s.getEntitiesWithTag(Tags.GATE))if(!e.isExpired())return e;
  return null;
 }
 public FleetCommand.Place sweepPlace(String systemId){
  StarSystemAPI s=systemId==null?null:Global.getSector().getStarSystem(systemId);if(s==null)return null;
  SectorEntityToken start=sweepStart(s);
  if(start!=null&&start.getId()!=null)return new FleetCommand.Place(start.getId(),(start.getName()==null?"the jump point":start.getName())+" ("+s.getName()+")");
  return new FleetCommand.Place("pos:"+s.getId()+":0:0",s.getName());
 }
 /** Everything in a system a fleet could look at, nearest the centre first; hidden things are included because the fleet finds them by going there. */
 public List<String> sweepTargets(String systemId){
  List<String> out=new ArrayList<String>();StarSystemAPI s=systemId==null?null:Global.getSector().getStarSystem(systemId);if(s==null)return out;
  List<SectorEntityToken> found=new ArrayList<SectorEntityToken>();
  for(SectorEntityToken e:s.getEntitiesWithTag(Tags.SALVAGEABLE))if(sweepable(e)&&!tooFar(e.getId()))found.add(e);
  for(SectorEntityToken e:s.getEntitiesWithTag(Tags.STATION))if(sweepable(e)&&!tooFar(e.getId())&&e.getMarket()==null&&!found.contains(e))found.add(e);
  SectorEntityToken start=sweepStart(s);final org.lwjgl.util.vector.Vector2f from=start==null?new org.lwjgl.util.vector.Vector2f(0,0):start.getLocation();
  Collections.sort(found,new Comparator<SectorEntityToken>(){public int compare(SectorEntityToken a,SectorEntityToken b){return Float.compare(org.lwjgl.util.vector.Vector2f.sub(a.getLocation(),from,null).length(),org.lwjgl.util.vector.Vector2f.sub(b.getLocation(),from,null).length());}});
  for(SectorEntityToken e:found)out.add(e.getId());
  return out;
 }
 /** Farthest a sweep will go from the middle of a system. Ordinary systems are well inside this; a few mods put stations over a million units out, a year's flight away. */
 static final float SWEEP_RADIUS=60000f;
 public boolean tooFar(String targetId){
  SectorEntityToken e=targetId==null?null:Global.getSector().getEntityById(targetId);
  return e!=null&&e.getContainingLocation() instanceof StarSystemAPI&&(e.getLocation().length()>SWEEP_RADIUS||nearHorizon(e));
 }
 /** Value (credits) a ship must be worth for an autonomous fleet to recover it whatever your credits (mod menu; default about the dearer destroyers). */
 static float salvageThreshold(){
  try{Integer v=lunalib.lunaSettings.LunaSettings.getInt("legendary_hero_hulls","kete_fc_salvageThreshold");if(v!=null)return Math.max(0,Math.min(10000000,v));}catch(Throwable ignored){}
  return FleetSalvage.DEFAULT_THRESHOLD;
 }
 /** Share of your credits above which a ship is always recovered, as a fraction; 0 turns the rule off. */
 static float salvageFundsShare(){
  try{Integer v=lunalib.lunaSettings.LunaSettings.getInt("legendary_hero_hulls","kete_fc_salvageFundsPct");if(v!=null)return Math.max(0,Math.min(100,v))/100f;}catch(Throwable ignored){}
  return FleetSalvage.DEFAULT_FUNDS_PCT/100f;
 }
 /** How close a sweep may come to a black hole's event horizon, in game units (Luna setting; 0 turns the limit off). */
 static int horizonMargin(){
  try{Integer v=lunalib.lunaSettings.LunaSettings.getInt("legendary_hero_hulls","kete_fc_horizonMargin");if(v!=null)return Math.max(0,Math.min(20000,v));}catch(Throwable ignored){}
  return 2000;
 }
 /** True when the target lies inside, or too close to, an event horizon, or when the straight run to it from the system's entry point does. */
 static boolean nearHorizon(SectorEntityToken e){
  try{
   int margin=horizonMargin();if(margin<=0||!(e.getContainingLocation() instanceof StarSystemAPI))return false;
   StarSystemAPI s=(StarSystemAPI)e.getContainingLocation();
   List<com.fs.starfarer.api.campaign.CampaignTerrainAPI> horizons=new ArrayList<com.fs.starfarer.api.campaign.CampaignTerrainAPI>();
   for(com.fs.starfarer.api.campaign.CampaignTerrainAPI c:s.getTerrainCopy())if(c.getPlugin() instanceof com.fs.starfarer.api.impl.campaign.terrain.EventHorizonPlugin)horizons.add(c);
   if(horizons.isEmpty())return false;
   SectorEntityToken start=sweepStart(s);org.lwjgl.util.vector.Vector2f from=start==null?e.getLocation():start.getLocation();
   for(float[] p:FleetHazard.along(from.x,from.y,e.getLocation().x,e.getLocation().y)){
    org.lwjgl.util.vector.Vector2f pt=new org.lwjgl.util.vector.Vector2f(p[0],p[1]);
    for(com.fs.starfarer.api.campaign.CampaignTerrainAPI c:horizons)if(c.getPlugin().containsPoint(pt,margin))return true;
   }
   return false;
  }catch(Throwable ex){return false;}
 }
 static boolean sweepable(SectorEntityToken e){
  if(e==null||e.isExpired()||e.getId()==null||e.getContainingLocation()==null)return false;
  com.fs.starfarer.api.campaign.rules.MemoryAPI m=e.getMemoryWithoutUpdate();
  if(m.getBoolean(DONE_KEY)||m.getBoolean(SCOUTED_KEY))return false;
  if(e.isDiscoverable()&&(e.hasTag(Tags.STORY_CRITICAL)||Misc.isStoryCritical(m)))return false;// never reveal story secrets
  return true;
 }
 static LocationAPI location(String id){
  if(id==null)return null;
  if(Global.getSector().getHyperspace().getId().equals(id))return Global.getSector().getHyperspace();
  return Global.getSector().getStarSystem(id);
 }
 public SectorEntityToken markerAt(String locId,float x,float y){
  LocationAPI loc=location(locId);return loc==null?null:loc.createToken(x,y);
 }
 // ---- autonomous fleets: bases and exploration (#83, #88) ------------------------------------------------
  /** A base must be a friendly market where the player can use storage: that is where the fleet unloads and restocks. */
 // ---- Sale Docks -------------------------------------------------------------------------------------
 /** The Sale Dock's ships at the market, or null when it has none. */
 static FleetDataAPI saleDockShips(MarketAPI m,boolean create){
  try{
   if(m==null)return null;
   com.fs.starfarer.api.campaign.econ.SubmarketAPI sub=m.getSubmarket(FleetSaleDock.SUBMARKET_ID);if(sub==null||sub.getCargo()==null)return null;
   CargoAPI c=sub.getCargo();if(c.getMothballedShips()==null&&create)c.initMothballedShips(Factions.PLAYER);
   return c.getMothballedShips();
  }catch(Throwable t){return null;}
 }
 public List<FleetSaleDock.Dock> saleDocks(String baseId,float maxLY){
  List<FleetSaleDock.Dock> out=new ArrayList<FleetSaleDock.Dock>();
  try{
   MarketAPI base=baseId==null?null:marketById(baseId);if(base==null||base.getPrimaryEntity()==null)return out;
   for(MarketAPI m:Global.getSector().getEconomy().getMarketsCopy()){
    if(!m.hasSubmarket(FleetSaleDock.SUBMARKET_ID)||!validBase(m))continue;
    if(m!=base&&SystemDanger.avoid(m.getStarSystem(),SystemDanger.Role.TRADER,0f,base.getStarSystem()))continue;
    float ly=m==base?0f:Misc.getDistanceLY(base.getPrimaryEntity(),m.getPrimaryEntity());if(ly>maxLY)continue;
    FleetDataAPI ships=saleDockShips(m,false);if(ships==null)continue;
    int n=0;float value=0f;
    for(FleetMemberAPI mem:ships.getMembersListCopy())if(SaleDockPlugin.sellable(mem)){n++;value+=mem.getBaseSellValue();}
    if(n>0)out.add(new FleetSaleDock.Dock(m.getId(),placeOf(m).name,n,value,ly));
   }
  }catch(Throwable t){}
  return out;
 }
 public FleetCommand.Place saleMarket(String fromId,float maxLY){
  try{
   MarketAPI from=fromId==null?null:marketById(fromId);if(from==null||from.getPrimaryEntity()==null)return null;
   MarketAPI best=null;float bestLY=Float.MAX_VALUE;
   for(MarketAPI m:Global.getSector().getEconomy().getMarketsCopy()){
    if(!friendly(m))continue;
    com.fs.starfarer.api.campaign.econ.SubmarketAPI sub=m.getSubmarket(com.fs.starfarer.api.impl.campaign.ids.Submarkets.SUBMARKET_OPEN);
    if(sub==null||sub.getCargo()==null||sub.getCargo().getMothballedShips()==null)continue;
    float ly=m==from?0f:Misc.getDistanceLY(from.getPrimaryEntity(),m.getPrimaryEntity());
    if(ly>maxLY||ly>=bestLY)continue;bestLY=ly;best=m;
   }
   return best==null?null:placeOf(best);
  }catch(Throwable t){return null;}
 }
 public void ensureSaleDocks(boolean want){
  try{
   for(MarketAPI m:Global.getSector().getEconomy().getMarketsCopy()){
    boolean has=m.hasSubmarket(FleetSaleDock.SUBMARKET_ID);
    if(want&&!has&&validBase(m))m.addSubmarket(FleetSaleDock.SUBMARKET_ID);
    else if(!want&&has){FleetDataAPI ships=saleDockShips(m,false);if(ships==null||ships.getMembersListCopy().isEmpty())m.removeSubmarket(FleetSaleDock.SUBMARKET_ID);}// never remove a dock that still holds ships
   }
  }catch(Throwable t){}
 }
 public float saleCommission(){
  try{Integer v=lunalib.lunaSettings.LunaSettings.getInt("legendary_hero_hulls","kete_fc_saleDockCommissionPct");if(v!=null)return Math.max(0,Math.min(100,v))/100f;}catch(Throwable ignored){}
  return FleetSaleDock.DEFAULT_COMMISSION_PCT/100f;
 }
 static boolean validBase(MarketAPI m){
  try{return baseCandidate(m)&&Misc.playerHasStorageAccess(m)&&Misc.getStorageCargo(m)!=null;}catch(Throwable t){return false;}
 }

 // ---- abandoned stations --------------------------------------------------------------------------
 /** Abandoned stations (e.g. a derelict terraforming platform) carry a market with free storage that is never registered with the economy, so getMarketsCopy()/getMarket(id) cannot see it. */
 private static final Map<String,MarketAPI> ABANDONED=new HashMap<String,MarketAPI>();
 private static long abandonedBuilt=-100000L;
 private static void scanAbandoned(){
  abandonedBuilt=System.currentTimeMillis();ABANDONED.clear();
  try{
   for(StarSystemAPI sys:Global.getSector().getStarSystems())for(SectorEntityToken e:sys.getAllEntities()){
    MarketAPI m=e.getMarket();
    if(m!=null&&m.getId()!=null&&e.getMemoryWithoutUpdate().getBoolean("$abandonedStation"))ABANDONED.put(m.getId(),m);
   }
  }catch(Throwable ignored){}
 }
 /** The market with this id: from the economy, else an abandoned station's. */
 static MarketAPI marketById(String id){
  if(id==null)return null;
  MarketAPI m=Global.getSector().getEconomy().getMarket(id);if(m!=null)return m;
  m=ABANDONED.get(id);
  if(m==null&&System.currentTimeMillis()-abandonedBuilt>5000L){scanAbandoned();m=ABANDONED.get(id);}
  return m;
 }
 /** Every abandoned station market in the sector (freshly scanned). */
 static List<MarketAPI> abandonedMarkets(){scanAbandoned();return new ArrayList<MarketAPI>(ABANDONED.values());}
 public List<FleetCommand.Place> bases(){
  List<FleetCommand.Place> out=new ArrayList<FleetCommand.Place>();
  final CampaignFleetAPI player=Global.getSector().getPlayerFleet();List<MarketAPI> ok=new ArrayList<MarketAPI>();
  for(MarketAPI m:Global.getSector().getEconomy().getMarketsCopy())if(validBase(m))ok.add(m);
  for(MarketAPI m:abandonedMarkets())if(!ok.contains(m)&&validBase(m))ok.add(m);// abandoned stations are not in the economy list
  Collections.sort(ok,new Comparator<MarketAPI>(){public int compare(MarketAPI a,MarketAPI b){return Float.compare(distance(player,a.getPrimaryEntity()),distance(player,b.getPrimaryEntity()));}});
  for(MarketAPI m:ok)out.add(placeOf(m));return out;
 }
 public FleetCommand.Place base(String id){
  if(id==null)return null;MarketAPI m=marketById(id);
  return validBase(m)?placeOf(m):null;
 }
 /** True when the system has a neutron star (alone or in a binary or trinary) or pulsar beams. */
 static boolean hasNeutronStar(StarSystemAPI s){
  try{
   for(com.fs.starfarer.api.campaign.PlanetAPI star:new com.fs.starfarer.api.campaign.PlanetAPI[]{s.getStar(),s.getSecondary(),s.getTertiary()})
    if(star!=null&&com.fs.starfarer.api.impl.campaign.ids.StarTypes.NEUTRON_STAR.equals(star.getTypeId()))return true;
   for(com.fs.starfarer.api.campaign.CampaignTerrainAPI c:s.getTerrainCopy())if(c.getPlugin() instanceof com.fs.starfarer.api.impl.campaign.terrain.PulsarBeamTerrainPlugin)return true;
  }catch(Throwable e){}
  return false;
 }
 /** How far from the base (light years) an explorer will go. */
 public List<FleetCommand.Place> exploreSystems(String baseId,float maxLY){
  List<FleetCommand.Place> out=new ArrayList<FleetCommand.Place>();
  MarketAPI m=baseId==null?null:marketById(baseId);if(m==null||m.getPrimaryEntity()==null)return out;
  final SectorEntityToken from=m.getPrimaryEntity();List<StarSystemAPI> near=new ArrayList<StarSystemAPI>();
  for(StarSystemAPI s:Global.getSector().getStarSystems()){
   if(s.getId()==null||s.hasTag(Tags.THEME_HIDDEN)||s.getHyperspaceAnchor()==null)continue;
   if(Misc.getDistanceLY(from,s.getHyperspaceAnchor())>maxLY)continue;
   if(hasNeutronStar(s))continue;// pulsar beams: autonomous fleets keep out of neutron star systems altogether
   if(SystemDanger.avoid(s,SystemDanger.Role.EXPLORER,0f,m.getStarSystem()))continue;// warning beacons, high danger, hostile-held
   if(sweepTargets(s.getId()).isEmpty())continue;
   near.add(s);
  }
  Collections.sort(near,new Comparator<StarSystemAPI>(){public int compare(StarSystemAPI a,StarSystemAPI b){return Float.compare(Misc.getDistanceLY(from,a.getHyperspaceAnchor()),Misc.getDistanceLY(from,b.getHyperspaceAnchor()));}});
  for(StarSystemAPI s:near)out.add(new FleetCommand.Place(s.getId(),s.getName()));
  return out;
 }
 public FleetCommand.Place nearestPlace(){List<FleetCommand.Place> all=places();return all.isEmpty()?null:all.get(0);}
 /** Distance that puts other star systems far away rather than comparing unrelated coordinates. */
 static float distance(SectorEntityToken a,SectorEntityToken b){
  if(a.getContainingLocation()!=b.getContainingLocation())return 1000000f+Misc.getDistanceLY(a,b)*1000f;
  return Misc.getDistance(a,b);
 }
  public boolean poiOpen(String id){
   SectorEntityToken e=id==null?null:Global.getSector().getEntityById(id);
   return e!=null&&!e.isExpired()&&!e.getMemoryWithoutUpdate().getBoolean(DONE_KEY);
  }
  public String poiIcon(String id){
   try{
    SectorEntityToken e=id==null?null:Global.getSector().getEntityById(id);if(e==null)return null;
    Object plugin=e.getCustomPlugin();
    if(plugin instanceof DerelictShipEntityPlugin){// a derelict is drawn as the ship's own hull; the variant is often held only by its id, so ask for it
     DerelictShipEntityPlugin d=(DerelictShipEntityPlugin)plugin;
     ShipRecoverySpecial.PerShipData ship=d.getData()==null?null:d.getData().ship;
     com.fs.starfarer.api.combat.ShipVariantAPI v=ship==null?null:ship.getVariant();
     if(v==null){List<ShipRecoverySpecial.PerShipData> held=shipData(e);if(!held.isEmpty())v=held.get(0).getVariant();}
     if(v!=null&&v.getHullSpec()!=null){String hull=v.getHullSpec().getSpriteName();if(hull!=null&&!hull.isEmpty())return hull;}
    }
    if(e.getCustomEntitySpec()!=null){String sp=e.getCustomEntitySpec().getSpriteName();if(sp!=null&&!sp.isEmpty())return sp;}
   }catch(Throwable ignored){}
   return null;
  }
  public String poiWhere(String id){
   SectorEntityToken e=id==null?null:Global.getSector().getEntityById(id);if(e==null)return null;
   return (e.getName()==null?"A derelict":e.getName())+" in "+(e.getContainingLocation()==null||e.getContainingLocation().getName()==null?"deep space":e.getContainingLocation().getName());
  }
  /** The fleet's ships as game objects, in the fleet's order, found wherever they are now (the live fleet, else your fleet); null when none can be found. */
  static List<FleetMemberAPI> membersOf(FleetCommand.Fleet f){
   try{
    List<FleetMemberAPI> pool=new ArrayList<FleetMemberAPI>();
    FleetCommand.Handle h=FleetCommand.world.find(f.id);
    if(h instanceof Handle&&h.alive())pool.addAll(((Handle)h).fleet.getFleetData().getMembersListCopy());
    else if(Global.getSector().getPlayerFleet()!=null)pool.addAll(Global.getSector().getPlayerFleet().getFleetData().getMembersListCopy());
    List<FleetMemberAPI> out=new ArrayList<FleetMemberAPI>();
    for(String id:f.shipIds)for(FleetMemberAPI m:pool)if(id.equals(m.getId())){out.add(m);break;}
    if(f.shipSprites==null)f.shipSprites=new LinkedHashMap<String,String>();
    for(FleetMemberAPI m:out)try{f.shipSprites.put(m.getId(),m.getHullSpec().getSpriteName());}catch(Throwable ignored){}
    return out.isEmpty()?null:out;
   }catch(Throwable t){return null;}
  }
 static SectorEntityToken entityOf(String marketId){
  if(marketId==null)return null;
  if(marketId.startsWith("pos:")){
   String[] p=marketId.split(":");if(p.length<4)return null;LocationAPI loc=location(p[1]);
   try{return loc==null?null:loc.createToken(Float.parseFloat(p[2]),Float.parseFloat(p[3]));}catch(NumberFormatException e){return null;}
  }
  MarketAPI m=marketById(marketId);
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
  FleetMemberAPI lead=null;for(FleetMemberAPI m:ships)if(m.getCaptain()==commander)lead=m;
  for(FleetMemberAPI m:ships){PersonAPI c=m.getCaptain();if(c!=null&&!c.isDefault()&&!c.isAICore()&&!c.isPlayer())keepPerson(c);}
  keepPerson(commander);// our own copy, in case the game drops the officer when the ship changes fleet
  move(player,fleet,ships);provision(player,fleet);
  if(lead!=null)fleet.getFleetData().setFlagship(lead);fleet.setCommander(commander);if(lead!=null)lead.setCaptain(commander);
  fleet.getFleetData().sort();fleet.forceSync();
  new Handle(fleet).ensureCommander(commander==null?null:commander.getId(),lead==null?null:lead.getId());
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
   if(captain!=null&&!captain.isDefault()&&!captain.isAICore()&&!captain.isPlayer()){
    // Whatever the officer's record was, the destination must hold one, or the captain is dropped when the fleet next syncs.
    if(to.getFleetData().getOfficerData(captain)==null)to.getFleetData().addOfficer(captain);
    captain.setFleet(to);
   }
   if(captain!=null)m.setCaptain(captain);
  }
  to.getFleetData().setSyncNeeded();from.getFleetData().setSyncNeeded();
 }
 public FleetCommand.Handle find(String fleetId){
  WeakReference<CampaignFleetAPI> ref=cache.get(fleetId);CampaignFleetAPI f=ref==null?null:ref.get();
  if(f!=null&&f.isAlive()&&fleetId.equals(f.getMemoryWithoutUpdate().getString(ID_KEY)))return new Handle(f);
  for(LocationAPI loc:Global.getSector().getAllLocations())
   for(CampaignFleetAPI candidate:loc.getFleets())
    if(fleetId.equals(candidate.getMemoryWithoutUpdate().getString(ID_KEY))){cache.put(fleetId,new WeakReference<CampaignFleetAPI>(candidate));return new Handle(candidate);}
  return null;
 }

 /** What a fleet should keep aboard: about a month of its supply upkeep (never more than 70% of its capacity), and a quarter of its fuel tanks. */
 static float supplyTarget(CampaignFleetAPI fleet){
  float monthly=0;for(FleetMemberAPI m:fleet.getFleetData().getMembersListCopy()){try{monthly+=m.getStats().getSuppliesPerMonth().getModifiedValue();}catch(RuntimeException ignored){}}
  return Math.max(1f,Math.min(fleet.getCargo().getMaxCapacity()*.7f,monthly));
 }
 static float fuelTarget(CampaignFleetAPI fleet){return Math.max(1f,fleet.getCargo().getMaxFuel()*.25f);}
 /** A new fleet is provisioned from the player's own cargo, up to what it should keep aboard. Nothing is created from nothing. */
 static void provision(CampaignFleetAPI from,CampaignFleetAPI to){
  float supplies=Math.min(from.getCargo().getSupplies(),supplyTarget(to)),fuel=Math.min(from.getCargo().getFuel(),fuelTarget(to));
  if(supplies>0){from.getCargo().removeSupplies(supplies);to.getCargo().addSupplies(supplies);}
  if(fuel>0){from.getCargo().removeFuel(fuel);to.getCargo().addFuel(fuel);}
  // Crew and machinery for the salvage work: a fleet cannot work a wreck without them.
  float crew=0;for(FleetMemberAPI m:to.getFleetData().getMembersListCopy())crew+=m.getMinCrew();
  int people=(int)Math.min(crew,from.getCargo().getCrew());if(people>0){from.getCargo().removeCrew(people);to.getCargo().addCrew(people);}
  float tools=Math.min(20f,from.getCargo().getCommodityQuantity(Commodities.HEAVY_MACHINERY));
  if(tools>0){from.getCargo().removeCommodity(Commodities.HEAVY_MACHINERY,tools);to.getCargo().addCommodity(Commodities.HEAVY_MACHINERY,tools);}
  if(supplies>0||fuel>0)Global.getSector().getCampaignUI().addMessage("Fleet Command: "+to.getName()+" was provisioned from your cargo with "+(int)supplies+" supplies and "+(int)fuel+" fuel.");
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
   for(CampaignFleetAPI other:Misc.getNearbyFleets(fleet,FleetSettings.threatRange())){
    if(other==fleet||other.isPlayerFleet()||!other.isHostileTo(fleet)||other.getBattle()!=null&&other.getBattle().isPlayerInvolved())continue;
    hostile+=other.getFleetPoints();n++;
   }
   return new FleetDoctrine.Threat(hostile/mine,n);
  }
  public FleetDoctrine.Condition condition(){
   List<FleetMemberAPI> ms=working();if(ms.isEmpty())return FleetDoctrine.Condition.FINE;
   float hull=0,cr=0;for(FleetMemberAPI m:ms){hull+=m.getStatus().getHullFraction();cr+=m.getRepairTracker().getCR();}
   CargoAPI cargo=fleet.getCargo();
   float supplies=cargo.getSupplies()/supplyTarget(fleet),fuel=cargo.getFuel()/fuelTarget(fleet);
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
    if((friendly(m)||validBase(m))&&m.getPrimaryEntity().getContainingLocation()==fleet.getContainingLocation()&&Misc.getDistance(fleet,m.getPrimaryEntity())<ARRIVED+m.getPrimaryEntity().getRadius())return m;
   return null;
  }
  public boolean docked(){return dockedMarket()!=null;}
  public float resupply(float maxCredits){
   if(dockedMarket()==null||maxCredits<=0)return 0f;
   CargoAPI cargo=fleet.getCargo();
   float supplyPrice=Global.getSettings().getCommoditySpec("supplies").getBasePrice()*1.3f,fuelPrice=Global.getSettings().getCommoditySpec("fuel").getBasePrice()*1.3f;
   float wantSupplies=Math.max(0,supplyTarget(fleet)-cargo.getSupplies()),wantFuel=Math.max(0,fuelTarget(fleet)-cargo.getFuel());
   float repair=0;for(FleetMemberAPI m:working())repair+=(1f-m.getStatus().getHullFraction())*m.getBaseValue()*.1f+(m.getRepairTracker().getMaxCR()-m.getRepairTracker().getCR())*m.getBaseValue()*.05f;
   float total=wantSupplies*supplyPrice+wantFuel*fuelPrice+repair;if(total<=0)return 0f;
   float share=Math.min(1f,maxCredits/total);
   cargo.addSupplies(wantSupplies*share);cargo.addFuel(wantFuel*share);
   for(FleetMemberAPI m:working()){
    m.getStatus().repairFraction(share);
    float max=m.getRepairTracker().getMaxCR(),cr=m.getRepairTracker().getCR();m.getRepairTracker().setCR(cr+(max-cr)*share);
   }
   return total*share;
  }
  /** Visits a target once. Recovery only for plain salvage entities the fleet can work; everything else is only scouted. */
  public FleetCommand.Outcome visit(String kind,String targetId){return visit(kind,targetId,null);}
  public FleetCommand.Outcome visit(String kind,String targetId,List<String> held){
   SectorEntityToken e=Global.getSector().getEntityById(targetId);
   if(e==null||e.isExpired()){String why=gone(targetId,e);return new FleetCommand.Outcome(false,"The target is gone ("+why+").",null);}
   String name=e.getName();com.fs.starfarer.api.campaign.rules.MemoryAPI m=e.getMemoryWithoutUpdate();
   if(m.getBoolean(DONE_KEY))return new FleetCommand.Outcome(false,name+" has already been dealt with; nothing left to do.",null);
   if(e.isDiscoverable()){e.setDiscoverable(false);Global.getSector().getCampaignUI().addMessage("Fleet Command: "+fleet.getName()+" found "+name+" in "+(e.getContainingLocation().getName()==null?"deep space":e.getContainingLocation().getName())+".");}
   if("sweep".equals(kind)&&!recoverable(e)){
    m.set(SCOUTED_KEY,true);
    FleetCommand.Outcome o=new FleetCommand.Outcome(false,"Scouted "+name+".",null);o.request=name+" in "+(e.getContainingLocation().getName()==null?"deep space":e.getContainingLocation().getName())+" ("+reason(e)+")";o.requestId=e.getId();return o;
   }
   List<ShipRecoverySpecial.PerShipData> hulls=recoverable(e)?shipData(e):new ArrayList<ShipRecoverySpecial.PerShipData>();
   if(!hulls.isEmpty())return recoverShips(e,hulls,held);
   if(!"salvage".equals(kind)&&!"sweep".equals(kind)||!recoverable(e)){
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
  /** The game's own salvage of a derelict (the same drop table and requirements as the Salvage option), or null with why[0] set when the fleet cannot do it. */
  private CargoAPI gameSalvage(SectorEntityToken e,String[] why){
   try{
    Map<String,Integer> need;try{need=SalvageEntity.computeRequiredToSalvage(e);}catch(Throwable t){need=null;}
    if(need!=null)for(Map.Entry<String,Integer> r:need.entrySet())
     if(fleet.getCargo().getCommodityQuantity(r.getKey())<r.getValue()){why[0]="salvaging it needs "+r.getValue()+" "+r.getKey().replace('_',' ')+" and the fleet has too little";return null;}
    SalvageEntityGenDataSpec spec=spec(e);if(spec==null){why[0]="there is nothing in it to salvage";return null;}
    com.fs.starfarer.api.campaign.rules.MemoryAPI m=e.getMemoryWithoutUpdate();
    long seed=m.contains(MemFlags.SALVAGE_SEED)?m.getLong(MemFlags.SALVAGE_SEED):e.getName().hashCode()*31L+e.getId().hashCode();
    return SalvageEntity.generateSalvage(new Random(seed),1f,1f,1f,spec.getDropValue(),spec.getDropRandom());
   }catch(Throwable t){why[0]="it could not be salvaged";return null;}
  }
  /** Cruisers and capitals are always worth recovering, whatever a mod prices them at. */
  static boolean isLarge(FleetMemberAPI m){
   try{com.fs.starfarer.api.combat.ShipAPI.HullSize hs=m.getHullSpec().getHullSize();return hs==com.fs.starfarer.api.combat.ShipAPI.HullSize.CRUISER||hs==com.fs.starfarer.api.combat.ShipAPI.HullSize.CAPITAL_SHIP;}catch(Throwable t){return false;}
  }
  /** Takes the intact ships of a derelict into the fleet, once. Condition decides how many D-mods they come with. */
  private FleetCommand.Outcome recoverShips(SectorEntityToken e,List<ShipRecoverySpecial.PerShipData> hulls,List<String> held){
   e.getMemoryWithoutUpdate().set(DONE_KEY,true);// flagged first: the ships can only ever be taken once
   FleetCommand.Outcome o=new FleetCommand.Outcome(true,"",null);StringBuilder names=new StringBuilder(),scrap=new StringBuilder();List<String> decisions=new ArrayList<String>();int n=0,gone=0;
   // An autonomous fleet weighs each ship by its value against your credits, its size and the recovery threshold (held != null).
   float credits=0f;try{credits=Global.getSector().getPlayerFleet().getCargo().getCredits().get();}catch(Throwable ignored){}
   float threshold=salvageThreshold(),share=salvageFundsShare();
   for(ShipRecoverySpecial.PerShipData d:hulls){
    ShipVariantAPI v=d.getVariant();if(v==null)continue;
    FleetMemberAPI member=Global.getFactory().createFleetMember(FleetMemberType.SHIP,v.clone());
    if(d.shipName!=null)member.setShipName(d.shipName);
    int dmods=d.condition==null?2:d.condition==ShipRecoverySpecial.ShipCondition.PRISTINE?0:d.condition==ShipRecoverySpecial.ShipCondition.GOOD?1:d.condition==ShipRecoverySpecial.ShipCondition.AVERAGE?2:d.condition==ShipRecoverySpecial.ShipCondition.BATTERED?3:4;
    if(d.addDmods||dmods>0)try{com.fs.starfarer.api.impl.campaign.DModManager.addDMods(member,true,dmods,new Random(e.getId().hashCode()+n+gone));member.updateStats();}catch(Throwable ignored){}
    boolean large=isLarge(member);
    String what=held==null?FleetSalvage.STORE:FleetSalvage.decide(member.getBaseValue(),credits,large,threshold,share);
    if(FleetSalvage.SCRAP.equals(what)){
     // Not worth a place in the hold: the hull stays, and the derelict is salvaged the way the game does it.
     gone++;scrap.append(scrap.length()==0?"":", ").append(member.getShipName()).append(" (").append(member.getHullSpec().getHullNameWithDashClass()).append(")");
     continue;
    }
    member.getRepairTracker().setCR(0.3f);
    fleet.getFleetData().addFleetMember(member);
    o.ships.add(held==null?new String[]{member.getId(),member.getShipName()}:new String[]{member.getId(),member.getShipName(),what});
    names.append(n++==0?"":", ").append(member.getShipName()).append(" (").append(member.getHullSpec().getHullNameWithDashClass()).append(")").append(held==null?"":FleetSalvage.SELL.equals(what)?" to sell":" to keep");
   }
   String got=null,why[]=new String[1];
   if(gone>0){CargoAPI loot=gameSalvage(e,why);if(loot!=null){got=describe(loot);fleet.getCargo().addAll(loot);}
    decisions.add("Salvage of "+e.getName()+" (the game's own salvage, used for ships not worth carrying): "+(got!=null?"taken aboard: "+got+".":"not done because "+why[0]+"."));}
   if(n==0&&gone>0&&got==null){// nothing recovered and the game salvage was out of reach: leave the derelict as it was
    e.getMemoryWithoutUpdate().unset(DONE_KEY);e.getMemoryWithoutUpdate().set(SCOUTED_KEY,true);
    FleetCommand.Outcome left=new FleetCommand.Outcome(false,"Scouted "+e.getName()+". Not worth recovering as a hull, and "+why[0]+", so it was left as it was.",null);left.decisions.addAll(decisions);
    left.request=e.getName()+" in "+(e.getContainingLocation()==null||e.getContainingLocation().getName()==null?"deep space":e.getContainingLocation().getName())+" ("+why[0]+")";left.requestId=e.getId();
    return left;
   }
   if(!e.hasTag(Tags.SALVAGE_ENTITY_NO_REMOVE))Misc.fadeAndExpire(e);
   String text=n+gone==0?"The derelict had nothing left to take.":(n>0?"Recovered "+names+" from "+e.getName()+", in poor repair.":"")+(gone>0?(n>0?" ":"")+"Salvaged "+scrap+" instead of recovering it, not worth carrying as a hull"+(got!=null?": "+got+".":" ("+why[0]+").").toString():"")+"";
   FleetCommand.Outcome r=new FleetCommand.Outcome(true,text,got);r.decisions.addAll(decisions);r.scrapped=gone;r.ships.addAll(o.ships);return r;
  }
  static String describe(CargoAPI loot){
   int stacks=0;StringBuilder sb=new StringBuilder();
   for(CargoStackAPI s:loot.getStacksCopy()){stacks++;if(sb.length()<80)sb.append(sb.length()==0?"":", ").append((int)s.getSize()).append(" ").append(s.getDisplayName());}
   return stacks==0?"nothing of value":sb.toString()+(stacks>4?" and more":"");
  }
  static final float SURVEY_SUPPLIES=5f,SURVEY_MACHINERY=2f;
  /** Surveys unsurveyed planets with the fleet's own supplies and heavy machinery (the mod's rule: 5 supplies and 2 heavy machinery each). */
  public String survey(String systemId){
   StarSystemAPI s=systemId==null?null:Global.getSector().getStarSystem(systemId);if(s==null)return "";
   int done=0,left=0;
   for(PlanetAPI p:s.getPlanets()){
    if(p.isStar()||p.getMarket()==null||p.getMarket().getSurveyLevel()==com.fs.starfarer.api.campaign.econ.MarketAPI.SurveyLevel.FULL)continue;
    CargoAPI c=fleet.getCargo();
    if(c.getSupplies()<SURVEY_SUPPLIES||c.getCommodityQuantity(Commodities.HEAVY_MACHINERY)<SURVEY_MACHINERY){left++;continue;}
    c.removeSupplies(SURVEY_SUPPLIES);c.removeCommodity(Commodities.HEAVY_MACHINERY,SURVEY_MACHINERY);
    p.getMarket().setSurveyLevel(com.fs.starfarer.api.campaign.econ.MarketAPI.SurveyLevel.FULL);done++;
   }
   return done==0&&left==0?"Nothing left to survey.":"Surveyed "+done+" planet"+(done==1?"":"s")+(left>0?"; "+left+" more need supplies and heavy machinery the fleet no longer has":"")+".";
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
   if(dest==null)return true;
   if(dest.getContainingLocation()!=fleet.getContainingLocation())return false;
   if(Misc.getDistance(fleet,dest)<ARRIVED+dest.getRadius())return true;
   // the game has finished the "go to" part and is now orbiting the destination: it has arrived, however close it came
   try{com.fs.starfarer.api.campaign.ai.FleetAssignmentDataAPI cur=fleet.getAI()==null?null:fleet.getAI().getCurrentAssignment();
    return cur!=null&&cur.getAssignment()==FleetAssignment.ORBIT_PASSIVE&&cur.getTarget()==dest&&Misc.getDistance(fleet,dest)<ARRIVED*4f+dest.getRadius();}catch(Throwable t){return false;}
  }
  public boolean idle(){
   try{return fleet.getAI()!=null&&fleet.getAI().getCurrentAssignment()==null&&!fleet.isInHyperspaceTransition();}catch(Throwable t){return false;}
  }
  /** Drops the hunting state: the fleet no longer forces aggression or remembers how it was chasing. */
  void endHunt(){
   try{String id=fleet.getMemoryWithoutUpdate().getString(TARGET_KEY);CampaignFleetAPI t=id==null?null:fleetById(id);if(t!=null)Misc.setFlagWithReason(t.getMemoryWithoutUpdate(),MemFlags.MEMORY_KEY_MAKE_HOSTILE,"kete_fc_hunt",false,-1f);}catch(Throwable ignored){}
   fleet.getMemoryWithoutUpdate().unset(TARGET_KEY);fleet.getMemoryWithoutUpdate().unset(HUNT_KEY);Misc.setFlagWithReason(fleet.getMemoryWithoutUpdate(),MemFlags.MEMORY_KEY_MAKE_AGGRESSIVE,"kete_fc_hunt",false,-1f);}
  public void sendTo(FleetCommand.Place place){
   SectorEntityToken dest=entityOf(place.id);if(dest==null){hold();return;}
   fleet.getMemoryWithoutUpdate().set(DEST_KEY,place.id);endHunt();
   fleet.clearAssignments();
   fleet.addAssignment(FleetAssignment.GO_TO_LOCATION,dest,1000f,"travelling to "+place.name);
   fleet.addAssignment(FleetAssignment.ORBIT_PASSIVE,dest,1000000f,"waiting at "+place.name);
  }
  /** The commander is whoever the player chose, aboard the ship they were chosen on. If the game has dropped them (officer records are easily lost when ships change fleet), they are put back from our own copy of the person. */
  public void ensureCommander(String personId,String shipId){
   if(personId==null)return;
   FleetMemberAPI lead=null;
   for(FleetMemberAPI m:fleet.getFleetData().getMembersListCopy())if(shipId!=null&&shipId.equals(m.getId()))lead=m;
   PersonAPI person=lead!=null&&lead.getCaptain()!=null&&personId.equals(lead.getCaptain().getId())?lead.getCaptain():people().get(personId);
   if(person==null){
    for(OfficerDataAPI d:fleet.getFleetData().getOfficersCopy())if(d.getPerson()!=null&&personId.equals(d.getPerson().getId()))person=d.getPerson();
    if(person!=null&&fleet.getCommander()!=person)fleet.setCommander(person);
    return;
   }
   if(lead==null){if(fleet.getCommander()!=person)fleet.setCommander(person);return;}
   boolean aboard=lead.getCaptain()!=null&&personId.equals(lead.getCaptain().getId());
   if(aboard&&fleet.getCommander()==person&&fleet.getFlagship()==lead&&(person.isAICore()||fleet.getFleetData().getOfficerData(person)!=null))return;
   try{if(!aboard)Global.getLogger(FleetCommandWorld.class).warn("Fleet Command: "+person.getNameString()+" was missing from "+lead.getShipName()+" in "+fleet.getName()+"; putting them back");}catch(Throwable ignored){}
   if(!person.isAICore()&&fleet.getFleetData().getOfficerData(person)==null)fleet.getFleetData().addOfficer(person);
   person.setFleet(fleet);
   lead.setCaptain(person);
   if(fleet.getFlagship()!=lead)fleet.getFleetData().setFlagship(lead);
   fleet.setCommander(person);
   fleet.getFleetData().setSyncNeeded();
  }
  public void ensureCaptains(Map<String,String> captains){
   if(captains==null||captains.isEmpty())return;
   for(FleetMemberAPI m:fleet.getFleetData().getMembersListCopy()){
    String personId=captains.get(m.getId());if(personId==null)continue;
    PersonAPI now=m.getCaptain();if(now!=null&&personId.equals(now.getId())&&fleet.getFleetData().getOfficerData(now)!=null)continue;
    PersonAPI person=now!=null&&personId.equals(now.getId())?now:people().get(personId);if(person==null)continue;
    try{Global.getLogger(FleetCommandWorld.class).warn("Fleet Command: captain "+person.getNameString()+" was missing from "+m.getShipName()+" in "+fleet.getName()+"; putting them back");}catch(Throwable ignored){}
    if(fleet.getFleetData().getOfficerData(person)==null)fleet.getFleetData().addOfficer(person);
    person.setFleet(fleet);m.setCaptain(person);fleet.getFleetData().setSyncNeeded();
   }
  }
  public void hold(){
   fleet.getMemoryWithoutUpdate().unset(DEST_KEY);endHunt();fleet.clearAssignments();
   SectorEntityToken anchor=fleet.getContainingLocation().createToken(fleet.getLocation().x,fleet.getLocation().y);
   fleet.addAssignment(FleetAssignment.ORBIT_PASSIVE,anchor,1000000f,"holding position");
  }
  public boolean nearPlayer(){
   CampaignFleetAPI player=Global.getSector().getPlayerFleet();
   return player!=null&&player.getContainingLocation()==fleet.getContainingLocation()&&Misc.getDistance(player,fleet)<NEAR_PLAYER;
  }
  public String where(){return fleet.getContainingLocation()==null?"unknown":fleet.getContainingLocation().getName();}
  public SectorEntityToken token(){return fleet;}
  /** Working stock a fleet keeps aboard whatever it hauls: supplies and fuel up to their targets, and machinery for salvage and surveys. */
  static float keep(String commodityId,CampaignFleetAPI fleet){
   if(Commodities.SUPPLIES.equals(commodityId))return supplyTarget(fleet);
   if(Commodities.FUEL.equals(commodityId))return fuelTarget(fleet);
   if(Commodities.HEAVY_MACHINERY.equals(commodityId))return 20f;
   return 0f;
  }
  public FleetCommand.Dock dock(String baseId,float cut){
   FleetCommand.Dock d=new FleetCommand.Dock();
   MarketAPI m=baseId==null?null:marketById(baseId);
   CargoAPI store=null;try{store=m==null?null:Misc.getStorageCargo(m);}catch(Throwable ignored){}
   if(store==null){d.text="The base has no storage the fleet can use, so it keeps carrying the haul.";return d;}
   CargoAPI cargo=fleet.getCargo();d.fullness=cargo.getMaxCapacity()<=0f?0f:cargo.getSpaceUsed()/cargo.getMaxCapacity();List<CargoStackAPI> stacks=new ArrayList<CargoStackAPI>();List<Float> amounts=new ArrayList<Float>();List<FleetBase.Row> rows=new ArrayList<FleetBase.Row>();
   for(CargoStackAPI st:cargo.getStacksCopy()){
    if(st==null||st.isNull()||st.isCrewStack()||st.isMarineStack())continue;
    float qty=st.getSize();
    if(st.isCommodityStack()||st.isFuelStack())qty=Math.max(0f,qty-keep(st.isFuelStack()?Commodities.FUEL:st.getCommodityId(),fleet));
    if(qty<=0f)continue;
    rows.add(new FleetBase.Row(String.valueOf(stacks.size()),qty,st.getBaseValuePerUnit()));stacks.add(st);amounts.add(qty);
   }
   d.ok=true;d.value=FleetBase.value(rows);
   Map<String,Integer> kept=new HashMap<String,Integer>();
   for(FleetBase.Take t:FleetBase.cut(rows,cut))kept.put(t.key,t.units);
   float credits=0;StringBuilder what=new StringBuilder();int kinds=0;
   for(int i=0;i<stacks.size();i++){
    CargoStackAPI st=stacks.get(i);Integer k=kept.get(String.valueOf(i));float qty=amounts.get(i);int keepUnits=k==null?0:k;
    credits+=keepUnits*(float)st.getBaseValuePerUnit();
    float toStore=qty-keepUnits;
    cargo.removeItems(st.getType(),st.getData(),qty);
    if(toStore>0){store.addItems(st.getType(),st.getData(),toStore);if(kinds++<4)what.append(what.length()==0?"":", ").append((int)toStore).append(" ").append(st.getDisplayName());}
   }
   if(kinds>4)what.append(" and more");
   d.keptCredits=credits;d.stored=what.toString();
   return d;
  }
  /** Days a sweep is assumed to take once the fleet is there, for working out how many supplies a trip needs. */
  static final float SWEEP_DAYS=10f,TRIP_MARGIN=1.25f;
  /** The fleet's monthly upkeep in credits: the supplies its ships use in a month at the going price. */
  public float upkeepMonth(){
   try{return fleet.getLogistics().getTotalSuppliesPerDay()*30f*Global.getSettings().getCommoditySpec("supplies").getBasePrice()*1.3f;}catch(Throwable e){return 0f;}
  }
  /** The hull's standard fit: its stock "_Standard" variant if it has one, otherwise the cheapest fitted stock variant. Null if there is none. */
  static com.fs.starfarer.api.combat.ShipVariantAPI standardVariant(String hullId){
   try{
    com.fs.starfarer.api.combat.ShipVariantAPI std=Global.getSettings().doesVariantExist(hullId+"_Standard")?Global.getSettings().getVariant(hullId+"_Standard"):null;
    if(std!=null&&!std.isEmptyHullVariant())return std;
    com.fs.starfarer.api.combat.ShipVariantAPI best=null;float bestV=Float.MAX_VALUE;
    List<String> ids=Global.getSettings().getHullIdToVariantListMap().getList(hullId);
    if(ids!=null)for(String id:ids){
     com.fs.starfarer.api.combat.ShipVariantAPI v=Global.getSettings().getVariant(id);
     if(v==null||v.isEmptyHullVariant()||v.isGoalVariant()||!v.isStockVariant())continue;
     float val=Global.getFactory().createFleetMember(FleetMemberType.SHIP,v).getBaseBuyValue();
     if(val<bestV){bestV=val;best=v;}
    }
    return best;
   }catch(Throwable e){return null;}
  }
  public List<FleetShopping.Candidate> offers(String baseId,float maxLY){
   List<FleetShopping.Candidate> out=new ArrayList<FleetShopping.Candidate>();
   try{
    MarketAPI base=baseId==null?null:marketById(baseId);if(base==null||base.getPrimaryEntity()==null)return out;
    float supplyPrice=Global.getSettings().getCommoditySpec("supplies").getBasePrice()*1.3f,crewPrice=Global.getSettings().getCommoditySpec("crew").getBasePrice()*1.3f;
    for(MarketAPI m:Global.getSector().getEconomy().getMarketsCopy()){
     if(!friendly(m)||Misc.getDistanceLY(base.getPrimaryEntity(),m.getPrimaryEntity())>maxLY)continue;
     if(SystemDanger.avoid(m.getStarSystem(),SystemDanger.Role.TRADER,0f,base.getStarSystem()))continue;
     com.fs.starfarer.api.campaign.econ.SubmarketAPI sub=m.getSubmarket(com.fs.starfarer.api.impl.campaign.ids.Submarkets.SUBMARKET_OPEN);
     if(sub==null||sub.getCargo()==null||sub.getCargo().getMothballedShips()==null)continue;
     for(FleetMemberAPI stock:sub.getCargo().getMothballedShips().getMembersListCopy()){
      if(out.size()>=60)return out;
      com.fs.starfarer.api.combat.ShipVariantAPI v=standardVariant(stock.getHullId());if(v==null)continue;
      FleetMemberAPI fresh=Global.getFactory().createFleetMember(FleetMemberType.SHIP,v);
      float upkeep=fresh.getStats().getSuppliesPerMonth().getModifiedValue()*supplyPrice;
      out.add(new FleetShopping.Candidate(m.getId()+"|"+stock.getId(),fresh.getHullSpec().getHullName()+" ("+m.getName()+")",fresh.getFuelCapacity(),fresh.getCargoCapacity(),fresh.getFleetPointCost(),!fresh.isCivilian(),fresh.getBaseBuyValue(),(float)Math.ceil(fresh.getMinCrew())*crewPrice,upkeep));
     }
    }
   }catch(Throwable e){}
   return out;
  }
  public List<FleetShopping.Candidate> fleetShips(){
   List<FleetShopping.Candidate> out=new ArrayList<FleetShopping.Candidate>();
   try{
    float supplyPrice=Global.getSettings().getCommoditySpec("supplies").getBasePrice()*1.3f;
    for(FleetMemberAPI m:fleet.getFleetData().getMembersListCopy()){
     if(m.isFighterWing()||(m.getCaptain()!=null&&!m.getCaptain().isDefault()))continue;
     out.add(new FleetShopping.Candidate(m.getId(),m.getShipName()+" ("+m.getHullSpec().getHullName()+"-class)",m.getFuelCapacity(),m.getCargoCapacity(),m.getFleetPointCost(),!m.isCivilian(),m.getBaseSellValue(),0f,m.getStats().getSuppliesPerMonth().getModifiedValue()*supplyPrice));
    }
   }catch(Throwable e){}
   return out;
  }
  public FleetCommand.Bought buyShip(String baseId,String key){
   try{
    String[] parts=key==null?null:key.split("\\|");if(parts==null||parts.length<2)return null;
    MarketAPI m=marketById(parts[0]);if(m==null)return null;
    com.fs.starfarer.api.campaign.econ.SubmarketAPI sub=m.getSubmarket(com.fs.starfarer.api.impl.campaign.ids.Submarkets.SUBMARKET_OPEN);if(sub==null||sub.getCargo()==null||sub.getCargo().getMothballedShips()==null)return null;
    FleetMemberAPI stock=null;for(FleetMemberAPI s:sub.getCargo().getMothballedShips().getMembersListCopy())if(parts[1].equals(s.getId())){stock=s;break;}
    if(stock==null)return null;
    com.fs.starfarer.api.combat.ShipVariantAPI v=standardVariant(stock.getHullId());if(v==null)return null;
    sub.getCargo().getMothballedShips().removeFleetMember(stock);
    FleetMemberAPI fresh=Global.getFactory().createFleetMember(FleetMemberType.SHIP,v);
    fresh.setShipName(fleet.getFleetData().pickShipName(fresh,new java.util.Random()));
    fleet.getFleetData().addFleetMember(fresh);
    fresh.getRepairTracker().setCR(fresh.getRepairTracker().getMaxCR());
    fleet.getCargo().addCrew((int)Math.ceil(fresh.getMinCrew()));
    fleet.getFleetData().setSyncNeeded();
    FleetCommand.Bought b=new FleetCommand.Bought();b.id=fresh.getId();b.name=fresh.getShipName();b.hull=fresh.getHullSpec().getHullName()+"-class";
    return b;
   }catch(Throwable e){return null;}
  }
  public float rangeLY(){
   try{float per=fleet.getLogistics().getFuelCostPerLightYear(),cap=fleet.getCargo().getMaxFuel();
    if(per<=0f||cap<=0f)return 0f;
    return cap/per/2f*.75f;}catch(Throwable e){return 12f;}
  }
  /** Ships aboard as Sale Dock cargo: they are left out of the fleet's condition and repairs, so a run never turns back or spends its purse over ships it is selling. */
  static final String CARGO_SHIPS_KEY="$kete_fc_cargo_ships";
  Set<String> cargoShips(){
   Set<String> out=new HashSet<String>();
   try{String v=fleet.getMemoryWithoutUpdate().getString(CARGO_SHIPS_KEY);if(v!=null)for(String id:v.split(","))if(!id.isEmpty())out.add(id);}catch(Throwable ignored){}
   return out;
  }
  void cargoShips(Set<String> ids){
   try{if(ids.isEmpty())fleet.getMemoryWithoutUpdate().unset(CARGO_SHIPS_KEY);else{StringBuilder sb=new StringBuilder();for(String id:ids)sb.append(sb.length()==0?"":",").append(id);fleet.getMemoryWithoutUpdate().set(CARGO_SHIPS_KEY,sb.toString());}}catch(Throwable ignored){}
  }
  /** The fleet's own ships: everything but Sale Dock cargo. */
  List<FleetMemberAPI> working(){
   Set<String> cargo=cargoShips();if(cargo.isEmpty())return members();
   List<FleetMemberAPI> out=new ArrayList<FleetMemberAPI>();for(FleetMemberAPI m:members())if(!cargo.contains(m.getId()))out.add(m);return out;
  }
  public FleetCommand.ShipDrop collectShips(String marketId,int max){
   FleetCommand.ShipDrop out=new FleetCommand.ShipDrop();
   try{
    MarketAPI m=marketId==null?null:marketById(marketId);
    FleetDataAPI dock=saleDockShips(m,false);if(dock==null)return out;
    FleetDataAPI data=fleet.getFleetData();Set<String> cargo=cargoShips();
    for(FleetMemberAPI mem:dock.getMembersListCopy()){
     if(out.ids.size()>=FleetSaleDock.take(max))break;
     if(!SaleDockPlugin.sellable(mem))continue;
     dock.removeFleetMember(mem);mem.getRepairTracker().setMothballed(true);data.addFleetMember(mem);
     cargo.add(mem.getId());out.ids.add(mem.getId());out.names.add(mem.getShipName()+" ("+mem.getHullSpec().getHullName()+"-class)");out.credits+=mem.getBaseSellValue();
    }
    cargoShips(cargo);data.setSyncNeeded();
   }catch(Throwable e){}
   return out;
  }
  public FleetCommand.ShipDrop returnShips(String marketId,List<String> ids){
   FleetCommand.ShipDrop out=new FleetCommand.ShipDrop();
   try{
    MarketAPI m=marketId==null?null:marketById(marketId);
    if(m!=null&&!m.hasSubmarket(FleetSaleDock.SUBMARKET_ID)&&validBase(m))m.addSubmarket(FleetSaleDock.SUBMARKET_ID);
    FleetDataAPI dock=saleDockShips(m,true);if(dock==null)return out;
    FleetDataAPI data=fleet.getFleetData();Set<String> cargo=cargoShips();
    for(FleetMemberAPI mem:data.getMembersListCopy()){
     if(!ids.contains(mem.getId())||data.getMembersListCopy().size()<=1)continue;
     data.removeFleetMember(mem);mem.getRepairTracker().setMothballed(true);dock.addFleetMember(mem);
     cargo.remove(mem.getId());out.ids.add(mem.getId());out.names.add(mem.getShipName()+" ("+mem.getHullSpec().getHullName()+"-class)");
    }
    cargoShips(cargo);data.setSyncNeeded();
   }catch(Throwable e){}
   return out;
  }
  public FleetCommand.ShipDrop unloadShips(String baseId,List<String> ids){
   FleetCommand.ShipDrop out=new FleetCommand.ShipDrop();
   try{
    MarketAPI m=baseId==null?null:marketById(baseId);
    CargoAPI store=null;try{store=m==null?null:Misc.getStorageCargo(m);}catch(Throwable ignored){}
    if(store==null)return out;
    FleetDataAPI data=fleet.getFleetData();FleetDataAPI mb=store.getMothballedShips();
    if(mb==null){store.initMothballedShips(Factions.PLAYER);mb=store.getMothballedShips();}
    if(mb==null)return out;
    for(FleetMemberAPI mem:data.getMembersListCopy()){
     if(!ids.contains(mem.getId())||data.getMembersListCopy().size()<=1)continue;
     if(mem.getCaptain()!=null&&!mem.getCaptain().isDefault())continue;// never strip a ship that has someone in command
     data.removeFleetMember(mem);mem.getRepairTracker().setMothballed(true);mb.addFleetMember(mem);
     out.ids.add(mem.getId());out.names.add(mem.getShipName()+" ("+mem.getHullSpec().getHullName()+"-class)");
    }
    {Set<String> c=cargoShips();if(c.removeAll(out.ids))cargoShips(c);}
    data.setSyncNeeded();
   }catch(Throwable e){}
   return out;
  }
  public FleetCommand.ShipDrop sellShips(String baseId,List<String> ids,float maxLY,float cut){
   FleetCommand.ShipDrop out=new FleetCommand.ShipDrop();
   try{
    MarketAPI base=baseId==null?null:marketById(baseId);if(base==null||base.getPrimaryEntity()==null)return out;
    // The base's own market if it has an open submarket for ships, otherwise the nearest friendly one within reach.
    MarketAPI where=null;com.fs.starfarer.api.campaign.econ.SubmarketAPI open=null;float best=Float.MAX_VALUE;
    for(MarketAPI m:Global.getSector().getEconomy().getMarketsCopy()){
     if(!friendly(m))continue;
     com.fs.starfarer.api.campaign.econ.SubmarketAPI sub=m.getSubmarket(com.fs.starfarer.api.impl.campaign.ids.Submarkets.SUBMARKET_OPEN);
     if(sub==null||sub.getCargo()==null||sub.getCargo().getMothballedShips()==null)continue;
     float ly=m==base?0f:Misc.getDistanceLY(base.getPrimaryEntity(),m.getPrimaryEntity());
     if(ly>maxLY||ly>=best)continue;best=ly;where=m;open=sub;
    }
    if(where==null)return out;
    FleetDataAPI data=fleet.getFleetData();FleetDataAPI stock=open.getCargo().getMothballedShips();
    for(FleetMemberAPI mem:data.getMembersListCopy()){
     if(!ids.contains(mem.getId())||data.getMembersListCopy().size()<=1)continue;
     if(mem.getCaptain()!=null&&!mem.getCaptain().isDefault())continue;
     float price=mem.getBaseSellValue();
     data.removeFleetMember(mem);mem.getRepairTracker().setMothballed(true);stock.addFleetMember(mem);
     out.credits+=price;out.ids.add(mem.getId());out.names.add(mem.getShipName()+" ("+mem.getHullSpec().getHullName()+"-class)");
    }
    {Set<String> c=cargoShips();if(c.removeAll(out.ids))cargoShips(c);}
    if(out.credits>0f&&cut<1f)Global.getSector().getPlayerFleet().getCargo().getCredits().add(out.credits*(1f-cut));
    out.where=where.getName();
    data.setSyncNeeded();
   }catch(Throwable e){}
   return out;
  }
  public FleetCommand.Trip plan(String baseId,String systemId){
   try{
    MarketAPI m=baseId==null?null:marketById(baseId);StarSystemAPI s=systemId==null?null:Global.getSector().getStarSystem(systemId);
    if(m==null||m.getPrimaryEntity()==null||s==null||s.getHyperspaceAnchor()==null)return null;
    FleetCommand.Trip t=new FleetCommand.Trip();
    t.ly=Misc.getDistanceLY(m.getPrimaryEntity(),s.getHyperspaceAnchor());
    com.fs.starfarer.api.fleet.FleetLogisticsAPI log=fleet.getLogistics();
    t.fuel=(float)Math.ceil(t.ly*2f*log.getFuelCostPerLightYear()*FleetSettings.tripMargin());
    float speed=Math.max(10f,fleet.getTravelSpeed()),secondsPerDay=Math.max(1f,Global.getSector().getClock().getSecondsPerDay());
    t.days=Math.min(120f,t.ly*2f*Misc.getUnitsPerLightYear()/speed/secondsPerDay+FleetSettings.sweepDays());
    t.supplies=(float)Math.ceil(t.days*log.getTotalSuppliesPerDay()*FleetSettings.tripMargin());
    t.fuelHave=fleet.getCargo().getFuel();t.suppliesHave=fleet.getCargo().getSupplies();t.fuelCap=fleet.getCargo().getMaxFuel();
    return t;
   }catch(Throwable e){return null;}
  }
  public FleetCommand.Provision provision(String baseId,float fuelWant,float suppliesWant,float maxCredits){
   FleetCommand.Provision out=new FleetCommand.Provision();
   try{
    MarketAPI m=baseId==null?null:marketById(baseId);
    CargoAPI store=null;try{store=m==null?null:Misc.getStorageCargo(m);}catch(Throwable ignored){}
    CargoAPI cargo=fleet.getCargo();
    float needF=Math.max(0f,Math.min(fuelWant,cargo.getMaxFuel())-cargo.getFuel()),needS=Math.max(0f,suppliesWant-cargo.getSupplies());
    float fromF=store==null?0f:Math.min(needF,store.getFuel()),fromS=store==null?0f:Math.min(needS,store.getSupplies());
    if(fromF>0){store.removeFuel(fromF);cargo.addFuel(fromF);}
    if(fromS>0){store.removeSupplies(fromS);cargo.addSupplies(fromS);}
    float remF=needF-fromF,remS=needS-fromS,bought=0f,boughtF=0f,boughtS=0f;
    if((remF>0||remS>0)&&dockedMarket()!=null&&maxCredits>0){
     float sp=Global.getSettings().getCommoditySpec("supplies").getBasePrice()*1.3f,fp=Global.getSettings().getCommoditySpec("fuel").getBasePrice()*1.3f;
     float cost=remF*fp+remS*sp;float share=cost<=0f?0f:Math.min(1f,maxCredits/cost);
     boughtF=remF*share;boughtS=remS*share;bought=cost*share;
     if(boughtF>0)cargo.addFuel(boughtF);if(boughtS>0)cargo.addSupplies(boughtS);
    }
    out.spent=bought;
    StringBuilder sb=new StringBuilder();
    if(fromF>0||fromS>0)sb.append("took "+(int)fromF+" fuel and "+(int)fromS+" supplies from the base's storage");
    if(bought>0){if(sb.length()>0)sb.append("; ");sb.append("bought "+(int)boughtF+" fuel and "+(int)boughtS+" supplies for "+(int)bought+" credits");}
    out.text=sb.length()==0?"":sb+".";
   }catch(Throwable e){}
   return out;
  }
  public String storageReport(String baseId){
   try{
    MarketAPI m=baseId==null?null:marketById(baseId);
    CargoAPI store=null;try{store=m==null?null:Misc.getStorageCargo(m);}catch(Throwable ignored){}
    if(store==null)return "no storage can be reached.";
    float other=0f;for(CargoStackAPI st:store.getStacksCopy()){if(st.isNull())continue;if(st.isCommodityStack()){String id=st.getCommodityId();if(Commodities.SUPPLIES.equals(id)||Commodities.FUEL.equals(id)||Commodities.HEAVY_MACHINERY.equals(id))continue;}other+=st.getBaseValuePerUnit()*st.getSize();}
    return (int)store.getSupplies()+" supplies, "+(int)store.getFuel()+" fuel, "+(int)store.getCommodityQuantity(Commodities.HEAVY_MACHINERY)+" heavy machinery; other goods worth about "+(int)other+" credits.";
   }catch(Throwable e){return "unavailable.";}
  }
  // ---- bounties (the Privateer role) ---------------------------------------------------------------
  static final String WON_KEY="$kete_fc_bountyWon";
  /** Watches a bounty target for the battle that kills it. It holds only ids, so it is safe in a save. */
  public static final class BountyWatch implements com.fs.starfarer.api.campaign.listeners.FleetEventListener{
   final String ours;boolean reported;public BountyWatch(String ours){this.ours=ours;}
   public void reportFleetDespawnedToListener(CampaignFleetAPI fleet,CampaignEventListener.FleetDespawnReason reason,Object param){}
   public void reportBattleOccurred(CampaignFleetAPI target,CampaignFleetAPI primaryWinner,BattleAPI battle){
 try{
    if(reported)return;
    try{
     FleetCommand.Handle h=FleetCommand.world==null?null:FleetCommand.world.find(ours);
     if(!(h instanceof Handle))return;CampaignFleetAPI mine=((Handle)h).fleet;
     if(battle==null||!battle.isInvolved(mine)||!battle.isInvolved(target))return;
     if(primaryWinner!=null&&battle.onSameSide(mine,primaryWinner)&&!battle.onSameSide(target,primaryWinner)){
      mine.getMemoryWithoutUpdate().set(WON_KEY,target.getId());
      // The engine may be iterating this live listener list. Stay attached but inert.
      reported=true;
     }
    }catch(Throwable ignored){}
   
 }catch(Throwable lhFail){Safe.fail("FleetCommandWorld.reportBattleOccurred:1018",lhFail);}
}
  }
  static CampaignFleetAPI fleetById(String id){
   if(id==null)return null;
   for(LocationAPI loc:Global.getSector().getAllLocations())for(CampaignFleetAPI c:loc.getFleets())if(id.equals(c.getId()))return c;
   return null;
  }
  public List<FleetBounty.Target> bounties(String baseId,float maxLY){
   List<FleetBounty.Target> out=new ArrayList<FleetBounty.Target>();
   try{
    MarketAPI base=baseId==null?null:marketById(baseId);if(base==null||base.getPrimaryEntity()==null)return out;
    float mine=Math.max(1f,fleet.getFleetPoints());
    for(com.fs.starfarer.api.campaign.comm.IntelInfoPlugin i:Global.getSector().getIntelManager().getIntel(com.fs.starfarer.api.impl.campaign.intel.PersonBountyIntel.class)){
     com.fs.starfarer.api.impl.campaign.intel.PersonBountyIntel b=(com.fs.starfarer.api.impl.campaign.intel.PersonBountyIntel)i;
     if(b.isEnded()||b.isEnding())continue;
     CampaignFleetAPI t=b.getFleet();if(t==null||!t.isAlive()||t.isDespawning()||t.getContainingLocation()==null)continue;
     float ly=Misc.getDistanceLY(base.getPrimaryEntity(),t);if(ly>maxLY)continue;
     if(t.getContainingLocation() instanceof StarSystemAPI&&SystemDanger.avoid((StarSystemAPI)t.getContainingLocation(),SystemDanger.Role.PRIVATEER,fleet.getFleetPoints(),base.getStarSystem()))continue;
     String who=b.getPerson()==null?"a wanted captain":b.getPerson().getNameString();
     try{if(b.getFlagship()!=null)who+=" ("+b.getFlagship().getHullSpec().getHullNameWithDashClass()+")";}catch(Throwable ignored){}
     out.add(new FleetBounty.Target(t.getId(),who,b.getFaction()==null?null:b.getFaction().getDisplayName(),b.getBountyCredits(),t.getFleetPoints()/mine,ly));
    }
    // System bounties: a market pays per hostile ship destroyed in its system. The game pays only the player, so the privateer works out the same sum and pays itself.
    for(com.fs.starfarer.api.campaign.comm.IntelInfoPlugin i:Global.getSector().getIntelManager().getIntel(com.fs.starfarer.api.impl.campaign.intel.SystemBountyIntel.class)){
     com.fs.starfarer.api.impl.campaign.intel.SystemBountyIntel b=(com.fs.starfarer.api.impl.campaign.intel.SystemBountyIntel)i;
     if(b.isEnded()||b.isEnding()||b.getLocation()==null||b.getMarket()==null||b.getMarket().getFaction()==null)continue;
     if(!FleetBounty.enoughTime(b.getDuration()-b.getElapsedDays()))continue;
     org.lwjgl.util.vector.Vector2f at=b.getLocation().getLocation();if(at==null)continue;
     float ly=Misc.getDistanceLY(base.getPrimaryEntity().getLocationInHyperspace(),at);
     if(ly>maxLY)continue;
     if(b.getLocation() instanceof StarSystemAPI&&SystemDanger.avoid((StarSystemAPI)b.getLocation(),SystemDanger.Role.PRIVATEER,fleet.getFleetPoints(),base.getStarSystem()))continue;
     com.fs.starfarer.api.campaign.FactionAPI payer=b.getMarket().getFaction(),indep=Global.getSector().getFaction("independent");
     List<FleetBounty.Target> here=new ArrayList<FleetBounty.Target>();
     for(CampaignFleetAPI t:b.getLocation().getFleets()){
      if(t==null||!t.isAlive()||t.isDespawning()||t.isPlayerFleet()||t==fleet||t.getBattle()!=null||t.getFaction()==null||t.getFleetPoints()<=0)continue;
      if(t.getMemoryWithoutUpdate().contains(ID_KEY))continue;// another Fleet Command fleet
      if(t.getFaction().getCustomBoolean("noBountyForDefeating"))continue;
      boolean enemy=payer.isHostileTo(t.getFaction());
      if(b.isCommerceMode()){enemy=enemy||(indep!=null&&indep.isHostileTo(t.getFaction()));if(Misc.isTrader(t)||"independent".equals(t.getFaction().getId()))enemy=false;}
      if(!enemy)continue;
      List<FleetMemberAPI> ms=t.getFleetData().getMembersListCopy();float[] sizes=new float[ms.size()];
      for(int k=0;k<sizes.length;k++)sizes[k]=Misc.getSizeNum(ms.get(k).getHullSpec().getHullSize());
      float reward=FleetBounty.systemReward(b.getBaseBounty(),sizes);if(reward<=0f)continue;
      String where=b.getLocation().getName()==null?"a system":b.getLocation().getName();
      here.add(new FleetBounty.Target(t.getId(),t.getName()+" ("+t.getFaction().getDisplayName()+", system bounty at "+where+" paid by "+payer.getDisplayName()+")",t.getFaction().getDisplayName(),reward,t.getFleetPoints()/mine,ly));
     }
     out.addAll(FleetBounty.topPerSystem(here));
    }
   }catch(Throwable t){try{Global.getLogger(FleetCommandWorld.class).warn("Fleet Command: could not list bounties: "+t);}catch(Throwable ignored){}}
   return out;
  }
  static final String HUNT_KEY="$kete_fc_hunt",TARGET_KEY="$kete_fc_hunt_target",AIM_X="$kete_fc_aimX",AIM_Y="$kete_fc_aimY";
  /** Inside this (in units) the fleet gives an intercept order; beyond it it steers for the target's position. A target that has moved this far from the aim point gets a new aim. */
  static final float CLOSE_RANGE=3500f,AIM_DRIFT=1500f;
  /**
   * Keeps the fleet after the target. In the target's own location it intercepts; from anywhere else it first travels to the target's system (or to the target
   * itself in hyperspace), because an intercept order does not take a fleet to another system. Called every tick, it only gives new orders when the target has
   * changed location or the game has run out of orders for the fleet.
   */
  public boolean chase(String targetId){
   CampaignFleetAPI t=fleetById(targetId);if(t==null||!t.isAlive()||t.isDespawning()||t.getContainingLocation()==null)return false;
   try{
    com.fs.starfarer.api.campaign.rules.MemoryAPI m=fleet.getMemoryWithoutUpdate();
    boolean same=t.getContainingLocation()==fleet.getContainingLocation();
    // An intercept order only works on a target the fleet can see, and a bounty fleet sits hidden beyond sensor range. So the fleet steers for where the target is
    // (re-aimed as it moves) and switches to an intercept once it is close enough to see it.
    boolean close=same&&Misc.getDistance(fleet,t)<CLOSE_RANGE;
    String mode=!same?"travel:"+t.getContainingLocation().getId():close?"intercept":"approach";
    boolean stale=false;
    if("approach".equals(mode))stale=!m.contains(AIM_X)||Misc.getDistance(new org.lwjgl.util.vector.Vector2f(m.getFloat(AIM_X),m.getFloat(AIM_Y)),t.getLocation())>AIM_DRIFT;
    if(mode.equals(m.getString(HUNT_KEY))&&!idle()&&!stale)return true;
    m.unset(DEST_KEY);m.unset(WON_KEY);m.set(HUNT_KEY,mode);
    boolean watched=false;String me=m.getString(ID_KEY);for(Object l:t.getEventListeners())if(l instanceof BountyWatch&&((BountyWatch)l).ours.equals(me))watched=true;
    if(!watched)t.addEventListener(new BountyWatch(me));
    Misc.setFlagWithReason(m,MemFlags.MEMORY_KEY_MAKE_AGGRESSIVE,"kete_fc_hunt",true,-1f);
    // A bounty target need not be hostile to the player's faction (it is only wanted), and fleets of unfriendly-but-not-hostile factions never fight. Make the target
    // fair game for this hunt: flagged hostile while it is hunted, for at most 20 days, and cleared when the hunt ends.
    m.set(TARGET_KEY,targetId);
    if(same&&!t.isHostileTo(fleet))Misc.setFlagWithReason(t.getMemoryWithoutUpdate(),MemFlags.MEMORY_KEY_MAKE_HOSTILE,"kete_fc_hunt",true,20f);
    fleet.clearAssignments();
    if(close)fleet.addAssignment(FleetAssignment.INTERCEPT,t,30f,"hunting "+t.getName());
    else if(same){
     SectorEntityToken aim=t.getContainingLocation().createToken(t.getLocation().x,t.getLocation().y);
     m.set(AIM_X,t.getLocation().x);m.set(AIM_Y,t.getLocation().y);
     fleet.addAssignment(FleetAssignment.GO_TO_LOCATION,aim,10f,"closing in on "+t.getName());
    }else{
     SectorEntityToken dest=t.getContainingLocation() instanceof StarSystemAPI?((StarSystemAPI)t.getContainingLocation()).getCenter():t;
     fleet.addAssignment(FleetAssignment.GO_TO_LOCATION,dest,100f,"travelling to where "+t.getName()+" was last seen");
    }
    return true;
   }catch(Throwable e){return false;}
  }
  public String huntStatus(String targetId){
   try{
    CampaignFleetAPI t=fleetById(targetId);if(t==null)return "";
    boolean same=t.getContainingLocation()==fleet.getContainingLocation();
    String where=t.getContainingLocation()==null?"somewhere unknown":t.getContainingLocation().getName();
    String ai="";try{com.fs.starfarer.api.campaign.ai.FleetAssignmentDataAPI cur=fleet.getAI()==null?null:fleet.getAI().getCurrentAssignment();ai=cur==null?"no orders from the game":String.valueOf(cur.getAssignment()).toLowerCase().replace('_',' ');}catch(Throwable ignored){}
    return "the target is in "+where+(same?", "+Math.round(Misc.getDistance(fleet,t))+" units away":", not the system the fleet is in ("+(fleet.getContainingLocation()==null?"?":fleet.getContainingLocation().getName())+")")+"; the fleet is "+(same?(Misc.getDistance(fleet,t)<CLOSE_RANGE?"intercepting it":"steering for where it is"):"travelling to its system")+" (game order: "+ai+")"+(same?"; the target ("+(t.getFaction()==null?"?":t.getFaction().getDisplayName())+") is "+(t.isHostileTo(fleet)?"hostile":"not hostile")+" to the fleet and "+(t.getVisibilityLevelTo(fleet)==com.fs.starfarer.api.campaign.SectorEntityToken.VisibilityLevel.NONE?"not visible":"visible")+" to it":"")+".";
   }catch(Throwable e){return "";}
  }
  public String bountyState(String targetId){
   if(targetId!=null&&targetId.equals(fleet.getMemoryWithoutUpdate().getString(WON_KEY))){fleet.getMemoryWithoutUpdate().unset(WON_KEY);return "won";}
   CampaignFleetAPI t=fleetById(targetId);
   return t==null||!t.isAlive()||t.isDespawning()?"gone":"alive";
  }
  // ---- trading (the Trader role) ----------------------------------------------------------------------
  /** The commodities a trader deals in: real goods, not crew, marines or meta entries. */
  static List<String> tradeGoods(){
   List<String> out=new ArrayList<String>();
   try{for(com.fs.starfarer.api.campaign.econ.CommoditySpecAPI c:Global.getSettings().getAllCommoditySpecs())if(c!=null&&!c.isMeta()&&!c.isNonEcon()&&!c.isPersonnel()&&c.getBasePrice()>0)out.add(c.getId());}catch(Throwable ignored){}
   return out;
  }
  /** Unit prices at a market as [what it charges, what it pays]. The two readings of the game's supply and demand prices are sorted so the dearer one is the buying price: a market never pays more than it charges. Tariff is taken off what it pays and added to what it charges. */
  static float[] unitPrices(MarketAPI m,String commodity){
   float a=m.getSupplyPrice(commodity,1,false),b=m.getDemandPrice(commodity,1,true);
   float tariff=0f;try{com.fs.starfarer.api.campaign.econ.SubmarketAPI open=m.getSubmarket(com.fs.starfarer.api.impl.campaign.ids.Submarkets.SUBMARKET_OPEN);if(open!=null)tariff=Math.max(0f,open.getTariff());}catch(Throwable ignored){}
   return new float[]{Math.max(a,b)*(1f+tariff),Math.min(a,b)*(1f-tariff)};
  }
  public List<FleetTrade.Quote> quotes(String baseId,float maxLY){
   List<FleetTrade.Quote> out=new ArrayList<FleetTrade.Quote>();
   try{
    MarketAPI base=baseId==null?null:marketById(baseId);if(base==null||base.getPrimaryEntity()==null)return out;
    List<String> goods=tradeGoods();
    for(MarketAPI m:Global.getSector().getEconomy().getMarketsCopy()){
     if(!friendly(m)||m.getPrimaryEntity()==null||!m.hasSubmarket(com.fs.starfarer.api.impl.campaign.ids.Submarkets.SUBMARKET_OPEN))continue;
     if(m.getStarSystem()!=null&&hasNeutronStar(m.getStarSystem()))continue;
     if(SystemDanger.avoid(m.getStarSystem(),SystemDanger.Role.TRADER,0f,base.getStarSystem()))continue;
     float ly=Misc.getDistanceLY(base.getPrimaryEntity(),m.getPrimaryEntity());if(ly>maxLY)continue;
     for(String id:goods){
      com.fs.starfarer.api.campaign.econ.CommodityOnMarketAPI c=m.getCommodityData(id);if(c==null||m.isIllegal(id))continue;
      float[] p=unitPrices(m,id);if(p[0]<=0)continue;
      int canBuy=Math.max(0,c.getExcessQuantity()),canSell=Math.max(0,c.getDeficitQuantity());
      if(canBuy<=0&&canSell<=0)continue;
      out.add(new FleetTrade.Quote(m.getId(),m.getName(),id,p[0],p[1],canBuy,canSell,ly));
     }
    }
   }catch(Throwable e){}
   return out;
  }
  public Map<String,Float> basePrices(){
   Map<String,Float> out=new HashMap<String,Float>();
   try{for(String id:FleetTrade.STOCK)out.put(id,Global.getSettings().getCommoditySpec(id).getBasePrice());}catch(Throwable ignored){}
   return out;
  }
  public Map<String,Integer> stored(String baseId){
   Map<String,Integer> out=new HashMap<String,Integer>();
   try{
    MarketAPI m=baseId==null?null:marketById(baseId);
    CargoAPI store=m==null?null:Misc.getStorageCargo(m);
    if(store!=null)for(String id:FleetTrade.STOCK)out.put(id,(int)store.getCommodityQuantity(id));
   }catch(Throwable ignored){}
   return out;
  }
  public float fuelPerLY(){try{return fleet.getLogistics().getFuelCostPerLightYear();}catch(Throwable e){return 0f;}}
  public float fuelCap(){try{return fleet.getCargo().getMaxFuel();}catch(Throwable e){return 0f;}}
  public int cargoRoom(){try{return Math.max(0,(int)fleet.getCargo().getSpaceLeft());}catch(Throwable e){return 0;}}
  public FleetTrade.Deal buy(String marketId,String commodity,int qty,float maxCredits){
   try{
    MarketAPI m=marketById(marketId);if(m==null||qty<=0)return new FleetTrade.Deal(0,0f);
    float unit=unitPrices(m,commodity)[0];if(unit<=0)return new FleetTrade.Deal(0,0f);
    int units=Math.min(Math.min(qty,(int)(maxCredits/unit)),cargoRoom());if(units<=0)return new FleetTrade.Deal(0,0f);
    fleet.getCargo().addCommodity(commodity,units);
    return new FleetTrade.Deal(units,units*unit);
   }catch(Throwable e){return new FleetTrade.Deal(0,0f);}
  }
  public FleetTrade.Deal sell(String marketId,String commodity,int qty){
   try{
    MarketAPI m=marketById(marketId);if(m==null||qty<=0)return new FleetTrade.Deal(0,0f);
    int units=Math.min(qty,(int)fleet.getCargo().getCommodityQuantity(commodity));if(units<=0)return new FleetTrade.Deal(0,0f);
    float unit=unitPrices(m,commodity)[1];if(unit<=0)return new FleetTrade.Deal(0,0f);
    fleet.getCargo().removeCommodity(commodity,units);
    return new FleetTrade.Deal(units,units*unit);
   }catch(Throwable e){return new FleetTrade.Deal(0,0f);}
  }
  public int deposit(String baseId,String commodity,int qty){
   try{
    MarketAPI m=baseId==null?null:marketById(baseId);
    CargoAPI store=m==null?null:Misc.getStorageCargo(m);if(store==null)return 0;
    int units=Math.min(qty,(int)fleet.getCargo().getCommodityQuantity(commodity));if(units<=0)return 0;
    fleet.getCargo().removeCommodity(commodity,units);store.addCommodity(commodity,units);
    return units;
   }catch(Throwable e){return 0;}
  }
  public String restock(String baseId){
   MarketAPI m=baseId==null?null:marketById(baseId);
   CargoAPI store=null;try{store=m==null?null:Misc.getStorageCargo(m);}catch(Throwable ignored){}
   if(store==null)return "";
   CargoAPI cargo=fleet.getCargo();
   float supplies=Math.min(Math.max(0f,supplyTarget(fleet)-cargo.getSupplies()),store.getSupplies()),fuel=Math.min(Math.max(0f,fuelTarget(fleet)-cargo.getFuel()),store.getFuel());
   float tools=Math.min(Math.max(0f,20f-cargo.getCommodityQuantity(Commodities.HEAVY_MACHINERY)),store.getCommodityQuantity(Commodities.HEAVY_MACHINERY));
   if(supplies>0){store.removeSupplies(supplies);cargo.addSupplies(supplies);}
   if(fuel>0){store.removeFuel(fuel);cargo.addFuel(fuel);}
   if(tools>0){store.removeCommodity(Commodities.HEAVY_MACHINERY,tools);cargo.addCommodity(Commodities.HEAVY_MACHINERY,tools);}
   if(supplies<=0&&fuel<=0&&tools<=0)return "";
   return "Took "+(int)supplies+" supplies, "+(int)fuel+" fuel and "+(int)tools+" heavy machinery from the base's storage.";
  }
  public boolean addShips(List<FleetMemberAPI> ships){
   try{
    CampaignFleetAPI player=Global.getSector().getPlayerFleet();
    for(FleetMemberAPI m:ships){PersonAPI c=m.getCaptain();if(c!=null&&!c.isDefault()&&!c.isAICore()&&!c.isPlayer())FleetCommand.world.keepPerson(c);}
    move(player,fleet,ships);fleet.getFleetData().sort();fleet.forceSync();
    return true;
   }catch(Throwable t){return false;}
  }
  public boolean returnToPlayer(){
   CampaignFleetAPI player=Global.getSector().getPlayerFleet();
   List<FleetMemberAPI> ships=new ArrayList<FleetMemberAPI>(members());
   move(fleet,player,ships);
   // Let go of the commander before the fleet despawns, so nothing that happens to the fleet can reach the people now in yours.
   try{fleet.setCommander(Global.getFactory().createPerson());}catch(Throwable ignored){}
   for(FleetMemberAPI m:ships){PersonAPI c=m.getCaptain();if(c!=null&&!c.isDefault()&&!c.isAICore()&&!c.isPlayer()&&player.getFleetData().getOfficerData(c)==null)player.getFleetData().addOfficer(c);}
   try{for(FleetMemberAPI m:ships){PersonAPI c=m.getCaptain();Global.getLogger(FleetCommandWorld.class).info("Fleet Command rejoin: "+m.getShipName()+" captain="+(c==null?"none":c.getNameString()+" officerRecord="+(player.getFleetData().getOfficerData(c)!=null)+" aiCore="+c.isAICore()+" default="+c.isDefault()+" player="+c.isPlayer()+" id="+c.getId()));}}catch(Throwable ignored){}
   player.getCargo().addAll(fleet.getCargo());fleet.getCargo().clear();
   fleet.clearAssignments();fleet.despawn();
   cache.remove(fleet.getMemoryWithoutUpdate().getString(ID_KEY));
   return true;
  }
 }
}

