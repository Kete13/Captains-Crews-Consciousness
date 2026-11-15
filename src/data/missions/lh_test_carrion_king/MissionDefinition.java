package data.missions.lh_test_carrion_king;
import com.fs.starfarer.api.mission.*;import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin{public void defineMission(MissionDefinitionAPI api){
api.initFleet(FleetSide.PLAYER,"HERO",FleetGoal.ATTACK,false);api.initFleet(FleetSide.ENEMY,"OPFOR",FleetGoal.ATTACK,true);
api.setFleetTagline(FleetSide.PLAYER,"The Carrion King");api.setFleetTagline(FleetSide.ENEMY,"Asymmetric opposition");
api.addBriefingItem("Defeat the opposing fleet. Refit is available. Campaign objectives are tested separately.");
FleetMemberAPI hero=api.addToFleet(FleetSide.PLAYER,"lh_carrion_king_Standard",FleetMemberType.SHIP,"The Carrion King",true);
legendaryhulls.LegendaryCaptains.assignForMission(hero,26);
api.addToFleet(FleetSide.PLAYER,"lasher_Assault",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"enforcer_Balanced",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"lasher_Assault",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"lasher_Assault",FleetMemberType.SHIP,false);
legendaryhulls.LegendaryCaptains.setMissionCommander(api,26);api.initMap(-10000,10000,-12000,12000);}}