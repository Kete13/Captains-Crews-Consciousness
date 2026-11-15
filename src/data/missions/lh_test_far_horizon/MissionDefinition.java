package data.missions.lh_test_far_horizon;
import com.fs.starfarer.api.mission.*;
import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin {
 public void defineMission(MissionDefinitionAPI api) {
  api.initFleet(FleetSide.PLAYER,"HERO",FleetGoal.ATTACK,false);
  api.initFleet(FleetSide.ENEMY,"OPFOR",FleetGoal.ATTACK,true);
  api.setFleetTagline(FleetSide.PLAYER,"Survey Under Fire");
  api.setFleetTagline(FleetSide.ENEMY,"Eagle, Hound");
  api.addBriefingItem("Defeat the opposing fleet. Refit is available before starting.");
  api.addBriefingItem("Your expedition cruiser and support tender face a military cruiser and flanker. Use endurance and equipment repairs to sustain the fight. The tender is support, not a second combat cruiser.");
  legendaryhulls.LegendaryCaptains.assignForMission(api.addToFleet(FleetSide.PLAYER,"lh_far_horizon_Standard",FleetMemberType.SHIP,"Far Horizon",true),legendaryhulls.HeroCampaign.heroIndex("lh_far_horizon"));
  api.addToFleet(FleetSide.PLAYER,"shepherd_Frontier",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"eagle_Assault",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"hound_Standard",FleetMemberType.SHIP,false);
  legendaryhulls.LegendaryCaptains.setMissionCommander(api,4);
  api.initMap(-9000.0f,9000.0f,-10000.0f,10000.0f);
 }
}
