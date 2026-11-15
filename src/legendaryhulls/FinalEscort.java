package legendaryhulls;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.fleet.*;
import com.fs.starfarer.api.impl.campaign.fleets.FleetFactoryV3;
import com.fs.starfarer.api.util.Misc;
/** Escort success is positional; no kill count, timer or mutation of a native jump point. */
public class FinalEscort {
 public static boolean close(SectorEntityToken a,SectorEntityToken b,float range){if(a==null||b==null||a.getContainingLocation()!=b.getContainingLocation())return false;float x=a.getLocation().x-b.getLocation().x,y=a.getLocation().y-b.getLocation().y;return x*x+y*y<=range*range;}
 public static boolean begin(){
  LegendState s=LegendRecruitment.state(21);if(s.phase!=LegendState.ACTIVE||s.records!=0||s.objective==null)return false;StarSystemAPI sys=s.objective.getStarSystem();if(sys==null||sys.getJumpPoints().isEmpty())return false;
  SectorEntityToken chosen=null;float best=-1;for(SectorEntityToken p:sys.getJumpPoints()){float x=p.getLocation().x-s.objective.getLocation().x,y=p.getLocation().y-s.objective.getLocation().y;float distance=x*x+y*y;if(distance>best){best=distance;chosen=p;}}
  if(chosen==null)return false;
  s.escortStart=s.objective;SectorEntityToken escape=sys.addCustomEntity(null,"Paper Tiger escape rendezvous near "+chosen.getName(),"comm_relay","neutral");escape.setFixedLocation(chosen.getLocation().x+400,chosen.getLocation().y);escape.getMemoryWithoutUpdate().set(LegendRecruitment.ENTITY,21);escape.addTag("lh_captain_objective");Misc.makeImportant(escape,"lh_job_21");
  CampaignFleetAPI escort=FleetFactoryV3.createEmptyFleet("independent","Paper Tiger escort",null);FleetMemberAPI ship=Global.getFactory().createFleetMember(FleetMemberType.SHIP,"lh_paper_tiger_Standard");ShipOfLegend.protect(ship.getVariant());ship.setShipName("Paper Tiger");ship.setCaptain(LegendRecruitment.person(21));ship.getRepairTracker().setCR(0.7f);ship.getCrewComposition().setCrew(ship.getMaxCrew());escort.getFleetData().addFleetMember(ship);escort.getMemoryWithoutUpdate().set("$lh_checked_v1",true);escort.getMemoryWithoutUpdate().set("$ignoreOtherFleets",true);sys.addEntity(escort);escort.setLocation(s.escortStart.getLocation().x+100,s.escortStart.getLocation().y);escort.addAssignment(FleetAssignment.FOLLOW,Global.getSector().getPlayerFleet(),100000,"following your escape route");s.escort=escort;
  // Spawn pursuers at the origin before moving the mission marker to its destination.
  LegendRecruitment.spawnEnemy(21);if(s.opposition!=null){s.opposition.clearAssignments();s.opposition.addAssignment(FleetAssignment.INTERCEPT,Global.getSector().getPlayerFleet(),100000,"pursuing Paper Tiger's escort");}
  s.objective=escape;s.records=1;LegendRecruitment.discover(21);return true;
 }
 public static void advance(){
  LegendState s=LegendRecruitment.state(21);if(s.phase!=LegendState.ACTIVE||s.records!=1)return;
  if(s.escort==null||s.escort.getContainingLocation()==null||s.escort.getFleetData().getMembersListCopy().isEmpty()){
   LegendRecruitment.remove(s.opposition);s.opposition=null;LegendRecruitment.remove(s.objective);s.objective=s.escortStart;s.escortStart=null;s.escort=null;s.records=0;Global.getSector().getCampaignUI().addMessage("Paper Tiger's escort was lost. The commission has not completed; return to the distress relay to retry.");return;
  }
  CampaignFleetAPI player=Global.getSector().getPlayerFleet();if(player.getBattle()!=null||s.escort.getBattle()!=null)return;
  if(close(player,s.objective,1000)&&close(s.escort,s.objective,1000)){
   s.escort.getFleetData().getMembersListCopy().get(0).setCaptain(null);LegendRecruitment.remove(s.escort);s.escort=null;
   if(s.opposition!=null){s.opposition.getMemoryWithoutUpdate().unset(LegendRecruitment.ENEMY);s.opposition.clearAssignments();s.opposition.addAssignment(FleetAssignment.GO_TO_LOCATION_AND_DESPAWN,s.objective.getStarSystem().getStar(),5,"abandoning the pursuit");s.opposition=null;}
   LegendRecruitment.remove(s.escortStart);s.escortStart=null;s.records=2;LegendRecruitment.returned(21);
  }
 }
}
