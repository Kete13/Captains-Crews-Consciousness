package data.missions.lh_test_widows_wake;
import com.fs.starfarer.api.mission.*;
import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin {
 public void defineMission(MissionDefinitionAPI api) {
  api.initFleet(FleetSide.PLAYER,"HERO",FleetGoal.ATTACK,false);
  api.initFleet(FleetSide.ENEMY,"OPFOR",FleetGoal.ATTACK,true);
  api.setFleetTagline(FleetSide.PLAYER,"Convoy Interdict");
  api.setFleetTagline(FleetSide.ENEMY,"Vigilance, Hound");
  api.addBriefingItem("Defeat the opposing fleet. Refit is available before starting.");
  api.addBriefingItem("Your Omen and light escort face a missile frigate and fast raider. Protect the escort, suppress incoming missiles, and exploit an overloaded enemy.");
  legendaryhulls.LegendaryCaptains.assignForMission(api.addToFleet(FleetSide.PLAYER,"lh_widows_wake_Standard",FleetMemberType.SHIP,"Widow's Wake",true),legendaryhulls.HeroCampaign.heroIndex("lh_widows_wake"));
  api.addToFleet(FleetSide.PLAYER,"kite_Standard",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"vigilance_FS",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"hound_Standard",FleetMemberType.SHIP,false);
  legendaryhulls.LegendaryCaptains.setMissionCommander(api,1);
  api.initMap(-6000.0f,6000.0f,-7000.0f,7000.0f);
 }
}
