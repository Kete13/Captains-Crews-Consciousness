package data.missions.lh_test_undertow;
import com.fs.starfarer.api.mission.*;import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin{public void defineMission(MissionDefinitionAPI api){
api.initFleet(FleetSide.PLAYER,"HERO",FleetGoal.ATTACK,false);api.initFleet(FleetSide.ENEMY,"OPFOR",FleetGoal.ATTACK,true);
api.setFleetTagline(FleetSide.PLAYER,"Undertow");api.setFleetTagline(FleetSide.ENEMY,"Asymmetric opposition");
api.addBriefingItem("Defeat the opposing fleet. Refit is available before deployment.");
FleetMemberAPI hero=api.addToFleet(FleetSide.PLAYER,"lh_undertow_Standard",FleetMemberType.SHIP,"Undertow",true);
legendaryhulls.LegendaryCaptains.assignForMission(hero,20);
api.addToFleet(FleetSide.PLAYER,"wolf_Assault",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"hammerhead_Balanced",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"enforcer_Balanced",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"lasher_Assault",FleetMemberType.SHIP,false);
legendaryhulls.LegendaryCaptains.setMissionCommander(api,20);api.initMap(-11000,11000,-13000,13000);}}