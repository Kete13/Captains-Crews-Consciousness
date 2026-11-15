package data.missions.lh_test_unbroken;
import com.fs.starfarer.api.mission.*;
import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin {
 public void defineMission(MissionDefinitionAPI api) {
  api.initFleet(FleetSide.PLAYER,"HERO",FleetGoal.ATTACK,false);
  api.initFleet(FleetSide.ENEMY,"OPFOR",FleetGoal.ATTACK,true);
  api.setFleetTagline(FleetSide.PLAYER,"The Last Line");
  api.setFleetTagline(FleetSide.ENEMY,"Eradicator, Enforcer, Enforcer, Lasher, Lasher");
  api.addBriefingItem("Defeat the opposing fleet. Refit is available before starting.");
  api.addBriefingItem("A lone battleship faces an assault cruiser and its escort screen. Hold a coherent front and use the damaged-hull bonus rather than letting the smaller attackers surround you.");
  legendaryhulls.LegendaryCaptains.assignForMission(api.addToFleet(FleetSide.PLAYER,"lh_unbroken_Standard",FleetMemberType.SHIP,"The Unbroken",true),legendaryhulls.HeroCampaign.heroIndex("lh_unbroken"));
  api.addToFleet(FleetSide.ENEMY,"eradicator_Assault",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"enforcer_Balanced",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"enforcer_Balanced",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"lasher_Assault",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"lasher_CS",FleetMemberType.SHIP,false);
  legendaryhulls.LegendaryCaptains.setMissionCommander(api,0);
  api.initMap(-9000.0f,9000.0f,-10000.0f,10000.0f);
 }
}
