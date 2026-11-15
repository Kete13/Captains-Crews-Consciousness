package data.missions.lh_test_the_ark;
import com.fs.starfarer.api.mission.*;
import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin {
 public void defineMission(MissionDefinitionAPI api) {
  api.initFleet(FleetSide.PLAYER,"Custom",FleetGoal.ATTACK,false);
  api.initFleet(FleetSide.ENEMY,"RAIDER",FleetGoal.ATTACK,true);
  api.setFleetTagline(FleetSide.PLAYER,"Sanctuary");
  api.setFleetTagline(FleetSide.ENEMY,"Asymmetric opposition");
  api.addBriefingItem("Protect the carrier while its reinforced wings wear down a heavier gun line. Sanctuary Hangars improves fighter hull and armour.");
  api.addBriefingItem("Defeat the opposing fleet. Refit is available before starting.");
  FleetMemberAPI hero=api.addToFleet(FleetSide.PLAYER,"lh_the_ark_Standard",FleetMemberType.SHIP,true);
  hero.setShipName(legendaryhulls.HeroCampaign.NAME[10]);
  legendaryhulls.LegendaryCaptains.assignForMission(hero,10);
  api.addToFleet(FleetSide.PLAYER,"wolf_Assault",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.PLAYER,"wolf_Assault",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"dominator_Assault",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"eagle_Balanced",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"hammerhead_Balanced",FleetMemberType.SHIP,false);
  legendaryhulls.LegendaryCaptains.setMissionCommander(api,10);
  api.initMap(-8000f,8000f,-10000f,10000f);
 }
}
