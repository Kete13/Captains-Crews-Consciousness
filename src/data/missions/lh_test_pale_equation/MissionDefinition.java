package data.missions.lh_test_pale_equation;
import com.fs.starfarer.api.mission.*;
import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin { public void defineMission(MissionDefinitionAPI api){
api.initFleet(FleetSide.PLAYER,"HERO",FleetGoal.ATTACK,false);api.initFleet(FleetSide.ENEMY,"OPFOR",FleetGoal.ATTACK,true);
api.setFleetTagline(FleetSide.PLAYER,"The Silence Between Stars");api.setFleetTagline(FleetSide.ENEMY,"Asymmetric opposition");
api.addBriefingItem("Defeat the opposing fleet. Refit is available before starting.");
FleetMemberAPI hero=api.addToFleet(FleetSide.PLAYER,"lh_pale_equation_Standard",FleetMemberType.SHIP,"Pale Equation",true);
legendaryhulls.LegendaryCaptains.assignForMission(hero,13);
hero.getStatus().setHullFraction(0.5f);hero.getRepairTracker().setCR(0.45f);api.addBriefingItem("Pale Equation begins damaged, at 50% hull and 45% readiness.");
api.addToFleet(FleetSide.PLAYER,"eagle_Balanced",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.PLAYER,"hammerhead_Balanced",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"radiant_Standard",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"brilliant_Standard",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"fulgent_Standard",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"lumen_Standard",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"lumen_Standard",FleetMemberType.SHIP,false);
legendaryhulls.LegendaryCaptains.setMissionCommander(api,13);api.initMap(-12000,12000,-14000,14000);}}