package data.missions.lh_test_dead_reckoning;
import com.fs.starfarer.api.mission.*;
import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin {
 public void defineMission(MissionDefinitionAPI api) {
  api.initFleet(FleetSide.PLAYER,"Custom",FleetGoal.ATTACK,false);
  api.initFleet(FleetSide.ENEMY,"RAIDER",FleetGoal.ATTACK,true);
  api.setFleetTagline(FleetSide.PLAYER,"Silent Bearings");
  api.setFleetTagline(FleetSide.ENEMY,"Asymmetric opposition");
  api.addBriefingItem("Use phase cloak to evade overlapping fire and isolate the escorts. Silent Running reduces upkeep and extends peak time.");
  api.addBriefingItem("Defeat the opposing fleet. Refit is available before starting.");
  FleetMemberAPI hero=api.addToFleet(FleetSide.PLAYER,"lh_dead_reckoning_Standard",FleetMemberType.SHIP,true);
  hero.setShipName(legendaryhulls.HeroCampaign.NAME[9]);
  legendaryhulls.LegendaryCaptains.assignForMission(hero,9);
  api.addToFleet(FleetSide.ENEMY,"eagle_Balanced",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"wolf_Assault",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"lasher_Assault",FleetMemberType.SHIP,false);
  legendaryhulls.LegendaryCaptains.setMissionCommander(api,9);
  api.initMap(-8000f,8000f,-10000f,10000f);
 }
}
