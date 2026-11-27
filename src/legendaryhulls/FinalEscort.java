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
  s.escortStart=s.objective;SectorEntityToken escape=MissionMarkers.create(sys,21,"Paper Tiger escape rendezvous near "+chosen.getName(),false);escape.setFixedLocation(chosen.getLocation().x+400,chosen.getLocation().y);escape.getMemoryWithoutUpdate().set(LegendRecruitment.ENTITY,21);escape.addTag("lh_captain_objective");Misc.makeImportant(escape,"lh_job_21");
  // Spawn pursuers at the origin before moving the mission marker to its destination.
  LegendRecruitment.spawnEnemy(21);if(s.opposition!=null){s.opposition.clearAssignments();s.opposition.addAssignment(FleetAssignment.INTERCEPT,Global.getSector().getPlayerFleet(),100000,"pursuing Paper Tiger");}
  s.objective=escape;s.records=1;LegendRecruitment.discover(21);return true;
 }
 public static void advance(){
  LegendState s=LegendRecruitment.state(21);
  if(s.escort!=null){/* an escort fleet from an older save: the escort is now narrative, so clear it */LegendRecruitment.remove(s.escort);s.escort=null;}
  if(s.phase!=LegendState.ACTIVE||s.records!=1)return;
  CampaignFleetAPI player=Global.getSector().getPlayerFleet();if(player.getBattle()!=null)return;
  if(s.objective!=null&&close(player,s.objective,1500)){
   if(s.opposition!=null){s.opposition.getMemoryWithoutUpdate().unset(LegendRecruitment.ENEMY);s.opposition.clearAssignments();s.opposition.addAssignment(FleetAssignment.GO_TO_LOCATION_AND_DESPAWN,s.objective.getStarSystem().getStar(),5,"abandoning the pursuit");s.opposition=null;}
   LegendRecruitment.remove(s.escortStart);s.escortStart=null;s.records=2;LegendRecruitment.returned(21);
  }
 }
}
