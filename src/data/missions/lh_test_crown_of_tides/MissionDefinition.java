package data.missions.lh_test_crown_of_tides;
import com.fs.starfarer.api.mission.*;
import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin {
 public void defineMission(MissionDefinitionAPI api) {
  api.initFleet(FleetSide.PLAYER,"HERO",FleetGoal.ATTACK,false);
  api.initFleet(FleetSide.ENEMY,"OPFOR",FleetGoal.ATTACK,true);
  api.setFleetTagline(FleetSide.PLAYER,"Between Two Batteries");
  api.setFleetTagline(FleetSide.ENEMY,"Dominator, Enforcer, Lasher, Lasher");
  api.addBriefingItem("Defeat the opposing fleet. Refit is available before starting.");
  api.addBriefingItem("A fast broadside capital with a destroyer escort faces an armoured cruiser group. Use your handling advantage to manage angles against the Dominator while your escort screens the smaller ships.");
  legendaryhulls.LegendaryCaptains.assignForMission(api.addToFleet(FleetSide.PLAYER,"lh_crown_of_tides_Standard",FleetMemberType.SHIP,"Crown of Tides",true),legendaryhulls.HeroCampaign.heroIndex("lh_crown_of_tides"));
  api.addToFleet(FleetSide.PLAYER,"hammerhead_Balanced",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"dominator_Assault",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"enforcer_Balanced",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"lasher_Assault",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"lasher_CS",FleetMemberType.SHIP,false);
  legendaryhulls.LegendaryCaptains.setMissionCommander(api,5);
  api.initMap(-10000.0f,10000.0f,-11000.0f,11000.0f);
 }
}
