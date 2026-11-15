package data.missions.lh_test_kings_ransom;
import com.fs.starfarer.api.mission.*;
import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin {
 public void defineMission(MissionDefinitionAPI api) {
  api.initFleet(FleetSide.PLAYER,"Custom",FleetGoal.ATTACK,false);
  api.initFleet(FleetSide.ENEMY,"RAIDER",FleetGoal.ATTACK,true);
  api.setFleetTagline(FleetSide.PLAYER,"Royal Passage");
  api.setFleetTagline(FleetSide.ENEMY,"Asymmetric opposition");
  api.addBriefingItem("Keep the freighter out of the fighting while its escorts clear the raiders. Royal Charter is a campaign logistics bonus, not a combat advantage.");
  api.addBriefingItem("Defeat the opposing fleet. Refit is available before starting.");
  FleetMemberAPI hero=api.addToFleet(FleetSide.PLAYER,"lh_kings_ransom_Standard",FleetMemberType.SHIP,true);
  hero.setShipName(legendaryhulls.HeroCampaign.NAME[11]);
  legendaryhulls.LegendaryCaptains.assignForMission(hero,11);
  api.addToFleet(FleetSide.PLAYER,"eagle_Balanced",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.PLAYER,"hammerhead_Balanced",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"enforcer_Assault",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"hound_Standard",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"hound_Standard",FleetMemberType.SHIP,false);
  legendaryhulls.LegendaryCaptains.setMissionCommander(api,11);
  api.initMap(-8000f,8000f,-10000f,10000f);
 }
}
