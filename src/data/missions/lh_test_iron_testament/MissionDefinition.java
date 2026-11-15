package data.missions.lh_test_iron_testament;
import com.fs.starfarer.api.mission.*;
import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin { public void defineMission(MissionDefinitionAPI api){
api.initFleet(FleetSide.PLAYER,"HERO",FleetGoal.ATTACK,false);api.initFleet(FleetSide.ENEMY,"OPFOR",FleetGoal.ATTACK,true);
api.setFleetTagline(FleetSide.PLAYER,"The Court of Ashes");api.setFleetTagline(FleetSide.ENEMY,"Asymmetric opposition");
api.addBriefingItem("Defeat the opposing fleet. Refit is available before starting.");
FleetMemberAPI hero=api.addToFleet(FleetSide.PLAYER,"lh_iron_testament_Standard",FleetMemberType.SHIP,"Iron Testament",true);
legendaryhulls.LegendaryCaptains.assignForMission(hero,12);
api.addToFleet(FleetSide.PLAYER,"hammerhead_Balanced",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.PLAYER,"enforcer_Balanced",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"dominator_Assault",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"eagle_Balanced",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"hammerhead_Balanced",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"enforcer_Balanced",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"lasher_Assault",FleetMemberType.SHIP,false);
legendaryhulls.LegendaryCaptains.setMissionCommander(api,12);api.initMap(-12000,12000,-14000,14000);}}