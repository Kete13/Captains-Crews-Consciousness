package data.missions.lh_test_red_ledger;
import com.fs.starfarer.api.mission.*;
import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin {
 public void defineMission(MissionDefinitionAPI api) {
  api.initFleet(FleetSide.PLAYER,"HERO",FleetGoal.ATTACK,false);
  api.initFleet(FleetSide.ENEMY,"OPFOR",FleetGoal.ATTACK,true);
  api.setFleetTagline(FleetSide.PLAYER,"Collecting the Debt");
  api.setFleetTagline(FleetSide.ENEMY,"Enforcer, Hound");
  api.addBriefingItem("Defeat the opposing fleet. Refit is available before starting.");
  api.addBriefingItem("An armoured Enforcer provides a durable opponent while a Hound attempts to distract you. Build a firing solution quickly; switching targets or losing range now lets progress fade instead of deleting it. Full bonus: 3 seconds. Full fade: 8 seconds.");
  legendaryhulls.LegendaryCaptains.assignForMission(api.addToFleet(FleetSide.PLAYER,"lh_red_ledger_Standard",FleetMemberType.SHIP,"Red Ledger",true),legendaryhulls.HeroCampaign.heroIndex("lh_red_ledger"));
  api.addToFleet(FleetSide.ENEMY,"enforcer_Balanced",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"hound_Standard",FleetMemberType.SHIP,false);
  legendaryhulls.LegendaryCaptains.setMissionCommander(api,2);
  api.initMap(-7000.0f,7000.0f,-8000.0f,8000.0f);
 }
}
