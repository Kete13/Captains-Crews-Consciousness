package data.missions.lh_test_drowned_choir_group;
import com.fs.starfarer.api.mission.*;import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin{public void defineMission(MissionDefinitionAPI api){
api.initFleet(FleetSide.PLAYER,"HERO",FleetGoal.ATTACK,false);api.initFleet(FleetSide.ENEMY,"OPFOR",FleetGoal.ATTACK,true);
api.setFleetTagline(FleetSide.PLAYER,"The Drowned Choir");api.setFleetTagline(FleetSide.ENEMY,"Asymmetric opposition");
api.addBriefingItem("Defeat the opposing fleet. Refit is available. Keep partners nearby to test group support and call-and-response chatter.");
legendaryhulls.LegendaryCaptains.assignForMission(api.addToFleet(FleetSide.PLAYER,"lh_first_voice_Standard",FleetMemberType.SHIP,"First Voice",true),39);
legendaryhulls.LegendaryCaptains.assignForMission(api.addToFleet(FleetSide.PLAYER,"lh_second_voice_Standard",FleetMemberType.SHIP,"Second Voice",false),40);
api.addToFleet(FleetSide.ENEMY,"brilliant_Standard",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"fulgent_Standard",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"lumen_Standard",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"lumen_Standard",FleetMemberType.SHIP,false);
legendaryhulls.LegendaryCaptains.setMissionCommander(api,39);api.initMap(-10000,10000,-12000,12000);}}