package legendaryhulls;

import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.graphics.SpriteAPI;
import com.fs.starfarer.api.util.Misc;

/** Rendezvous markers are not functional campaign objectives or comm relays. */
public final class MissionMarkers {
 public static final String TYPE="lh_mission_marker";
 private MissionMarkers(){}

 public static final String PROBE="lh_marker_probe",LISTENING="lh_marker_listening",DEPOT="lh_marker_depot",CACHE="lh_marker_cache",WRECK="lh_marker_wreck";
 private static final String[] ALL={TYPE,PROBE,LISTENING,DEPOT,CACHE,WRECK};
 private static final java.util.Map<String,String> SPRITE=new java.util.HashMap<String,String>();
 static{SPRITE.put(TYPE,"beacon");SPRITE.put(PROBE,"probe");SPRITE.put(LISTENING,"listening");SPRITE.put(DEPOT,"depot");SPRITE.put(CACHE,"cache");SPRITE.put(WRECK,"wreck");}
 /** Art id (category lh_markers) for one of our marker entity types, or null. */
 public static String artId(String type){String name=SPRITE.get(type);return name==null?null:"lh_marker_"+name;}
 /** Which objective artwork a mission uses. Contacts are always the plain rendezvous beacon; anything not listed is too. */
 public static String typeFor(int index,boolean contact){
  if(contact)return TYPE;
  switch(index){
   case 4:case 9:case 46:case 58:return PROBE;
   case 6:case 13:case 19:case 24:case 29:case 32:case 39:case 54:case 61:return LISTENING;
   case 23:case 48:case 53:case 59:return DEPOT;
   case 2:case 3:case 11:case 14:case 16:case 25:case 28:case 35:case 47:case 57:case 62:return CACHE;
   case 10:case 15:case 17:case 22:case 26:case 55:case 56:case 60:return WRECK;
   default:return TYPE;
  }
 }
 /** Marker artwork is loaded up front so a missing file is logged once instead of showing as a blank objective. */
 public static void preload(){
  for(String type:ALL){SpriteAPI art=Global.getSettings().getSprite("lh_markers",artId(type));Global.getLogger(MissionMarkers.class).info("Marker art "+artId(type)+": "+(art==null?"missing":art.getTextureWidth()+"x"+art.getTextureHeight()));}
  for(String type:ALL)try{Global.getSettings().loadTexture("graphics/markers/lh_marker_"+SPRITE.get(type)+".png");Global.getSettings().loadTexture("graphics/markers/icons/lh_icon_"+SPRITE.get(type)+".png");}catch(java.io.IOException|RuntimeException ex){Global.getLogger(MissionMarkers.class).warn("Missing marker artwork for "+type,ex);}
 }
 /** Saves from before the new artwork: swap our own objective markers still using the plain beacon for the one that fits their mission. */
 public static int migrateArt(){
  int count=0;
  for(LocationAPI location:Global.getSector().getAllLocations())for(SectorEntityToken entity:new ArrayList<SectorEntityToken>(location.getAllEntities())){
   if(!TYPE.equals(entity.getCustomEntityType())||!entity.hasTag("lh_captain_objective")||!entity.getMemoryWithoutUpdate().contains(LegendRecruitment.ENTITY))continue;
   int index=entity.getMemoryWithoutUpdate().getInt(LegendRecruitment.ENTITY);
   if(index<0||index>=CaptainRoster.NAMES.length||TYPE.equals(typeFor(index,false)))continue;
   replace(entity,index);count++;
  }
  return count;
 }
 public static SectorEntityToken create(LocationAPI location,int index,String name,boolean contact){
  SectorEntityToken marker=location.addCustomEntity(null,name,typeFor(index,contact),"neutral");
  marker.getMemoryWithoutUpdate().set(LegendRecruitment.ENTITY,index);
  marker.addTag(contact?"lh_captain_contact":"lh_captain_objective");
  marker.setDiscoverable(contact);
  if(!contact)Misc.makeImportant(marker,"lh_job_"+index);
  return marker;
 }
 /** Retain the old marker until the new one is created and state references updated. */
 static SectorEntityToken replace(SectorEntityToken old,int index){
  LocationAPI location=old.getContainingLocation();
  SectorEntityToken marker=create(location,index,old.getName(),old.hasTag("lh_captain_contact"));
  marker.setFixedLocation(old.getLocation().x,old.getLocation().y);
  marker.setFacing(old.getFacing());marker.setDiscoverable(old.isDiscoverable());
  Object saved=Global.getSector().getPersistentData().get("lh_captains_v1");
  if(saved instanceof Map)for(Object value:((Map<?,?>)saved).values())if(value instanceof LegendState){
   LegendState state=(LegendState)value;
   if(state.objective==old){state.objective=marker;if(state.opposition!=null){state.opposition.clearAssignments();state.opposition.addAssignment(FleetAssignment.DEFEND_LOCATION,marker,100000f,"holding the rendezvous");}}
   if(state.contact==old)state.contact=marker;
   if(state.escortStart==old)state.escortStart=marker;
  }
  if(Global.getSector().getCampaignUI().getCurrentCourseTarget()==old||Global.getSector().getCampaignUI().getUltimateCourseTarget()==old){Global.getSector().getCampaignUI().clearLaidInCourse();Global.getSector().getCampaignUI().layInCourseForNextStep(marker);}
  location.removeEntity(old);
  return marker;
 }
 /** Only our tagged, indexed relays outside star systems; never touch other mods' relays. */
 public static int migrateLegacyHyperspaceRelays(){
  int count=0;
  for(LocationAPI location:Global.getSector().getAllLocations())for(SectorEntityToken entity:new ArrayList<SectorEntityToken>(location.getAllEntities())){
   if(!"comm_relay".equals(entity.getCustomEntityType())||entity.getStarSystem()!=null||
      !(entity.hasTag("lh_captain_objective")||entity.hasTag("lh_captain_contact"))||
      !entity.getMemoryWithoutUpdate().contains(LegendRecruitment.ENTITY))continue;
   int index=entity.getMemoryWithoutUpdate().getInt(LegendRecruitment.ENTITY);
   if(index<0||index>=CaptainRoster.NAMES.length)continue;
   replace(entity,index);count++;
  }
  if(count>0)Global.getLogger(MissionMarkers.class).info("Replaced "+count+" legacy hyperspace mission relays with inert rendezvous markers");
  return count;
 }
}
