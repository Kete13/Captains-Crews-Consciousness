package data.missions.lh_test_afterimage;
import com.fs.starfarer.api.mission.*;
import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin {
 public void defineMission(MissionDefinitionAPI api) {
  api.initFleet(FleetSide.PLAYER,"HERO",FleetGoal.ATTACK,false);
  api.initFleet(FleetSide.ENEMY,"OPFOR",FleetGoal.ATTACK,true);
  api.setFleetTagline(FleetSide.PLAYER,"A Fraction Ahead");
  api.setFleetTagline(FleetSide.ENEMY,"Lasher, Lasher, Wolf");
  api.addBriefingItem("Defeat the opposing fleet. Refit is available before starting.");
  api.addBriefingItem("One experimental destroyer faces three frigates with different weapons. Skim between firing lanes and take short energy volleys during the three-second Phase Echo window. Avoid being caught between all three opponents.");
  legendaryhulls.LegendaryCaptains.assignForMission(api.addToFleet(FleetSide.PLAYER,"lh_afterimage_Standard",FleetMemberType.SHIP,"Afterimage",true),legendaryhulls.HeroCampaign.heroIndex("lh_afterimage"));
  api.addToFleet(FleetSide.ENEMY,"lasher_Assault",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"lasher_CS",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"wolf_Assault",FleetMemberType.SHIP,false);
  legendaryhulls.LegendaryCaptains.setMissionCommander(api,6);
  api.initMap(-7000.0f,7000.0f,-8000.0f,8000.0f);
 }
}
