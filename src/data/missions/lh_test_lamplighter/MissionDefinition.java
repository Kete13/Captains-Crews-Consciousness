package data.missions.lh_test_lamplighter;
import com.fs.starfarer.api.mission.*;
import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin {
 public void defineMission(MissionDefinitionAPI api) {
  api.initFleet(FleetSide.PLAYER,"HERO",FleetGoal.ATTACK,false);
  api.initFleet(FleetSide.ENEMY,"OPFOR",FleetGoal.ATTACK,true);
  api.setFleetTagline(FleetSide.PLAYER,"Bring Them Home");
  api.setFleetTagline(FleetSide.ENEMY,"Mora, Hound, Hound");
  api.addBriefingItem("Defeat the opposing fleet. Refit is available before starting.");
  api.addBriefingItem("A mobile Heron and escort face a tougher assault carrier with raiders. Keep returning strike craft inside the guidance envelope and keep the enemy screen away from your flight decks.");
  legendaryhulls.LegendaryCaptains.assignForMission(api.addToFleet(FleetSide.PLAYER,"lh_lamplighter_Standard",FleetMemberType.SHIP,"Lamplighter",true),legendaryhulls.HeroCampaign.heroIndex("lh_lamplighter"));
  api.addToFleet(FleetSide.PLAYER,"wolf_Assault",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"mora_Assault",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"hound_Standard",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"hound_Standard",FleetMemberType.SHIP,false);
  legendaryhulls.LegendaryCaptains.setMissionCommander(api,3);
  api.initMap(-9000.0f,9000.0f,-10000.0f,10000.0f);
 }
}
