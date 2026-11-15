package data.missions.lh_test_penitent;
import com.fs.starfarer.api.mission.*;import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin{public void defineMission(MissionDefinitionAPI api){
api.initFleet(FleetSide.PLAYER,"HERO",FleetGoal.ATTACK,false);api.initFleet(FleetSide.ENEMY,"OPFOR",FleetGoal.ATTACK,true);
api.setFleetTagline(FleetSide.PLAYER,"Penitent");api.setFleetTagline(FleetSide.ENEMY,"Asymmetric opposition");
api.addBriefingItem("Defeat the opposing fleet. Refit is available before deployment.");
FleetMemberAPI hero=api.addToFleet(FleetSide.PLAYER,"lh_penitent_Standard",FleetMemberType.SHIP,"Penitent",true);
legendaryhulls.LegendaryCaptains.assignForMission(hero,15);
hero.getRepairTracker().setCR(0.5f);api.addBriefingItem("Penitent begins at 50% combat readiness.");
api.addToFleet(FleetSide.PLAYER,"eagle_Balanced",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.PLAYER,"hammerhead_Balanced",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"onslaught_Standard",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"eagle_Balanced",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"enforcer_Balanced",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"lasher_Assault",FleetMemberType.SHIP,false);
legendaryhulls.LegendaryCaptains.setMissionCommander(api,15);api.initMap(-11000,11000,-13000,13000);}}