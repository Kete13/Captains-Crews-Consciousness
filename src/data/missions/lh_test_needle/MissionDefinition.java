package data.missions.lh_test_needle;
import com.fs.starfarer.api.mission.*;import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin{public void defineMission(MissionDefinitionAPI api){
api.initFleet(FleetSide.PLAYER,"HERO",FleetGoal.ATTACK,false);api.initFleet(FleetSide.ENEMY,"OPFOR",FleetGoal.ATTACK,true);
api.setFleetTagline(FleetSide.PLAYER,"Needle");api.setFleetTagline(FleetSide.ENEMY,"Asymmetric opposition");
api.addBriefingItem("Defeat the opposing fleet. Refit is available.");
FleetMemberAPI hero=api.addToFleet(FleetSide.PLAYER,"lh_needle_Standard",FleetMemberType.SHIP,"Needle",true);
legendaryhulls.LegendaryCaptains.assignForMission(hero,22);
api.addToFleet(FleetSide.PLAYER,"wolf_Assault",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"fulgent_Standard",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"lumen_Standard",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"lumen_Standard",FleetMemberType.SHIP,false);
legendaryhulls.LegendaryCaptains.setMissionCommander(api,22);api.initMap(-10000,10000,-12000,12000);}}