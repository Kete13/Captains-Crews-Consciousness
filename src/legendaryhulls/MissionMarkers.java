package legendaryhulls;

import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.util.Misc;

/** Rendezvous markers are not functional campaign objectives or comm relays. */
public final class MissionMarkers {
 public static final String TYPE="lh_mission_marker";
 private MissionMarkers(){}
 public static SectorEntityToken create(LocationAPI location,int index,String name,boolean contact){
  SectorEntityToken marker=location.addCustomEntity(null,name,TYPE,"neutral");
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
