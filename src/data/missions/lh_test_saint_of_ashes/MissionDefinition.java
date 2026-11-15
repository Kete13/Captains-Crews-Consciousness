package data.missions.lh_test_saint_of_ashes;
import com.fs.starfarer.api.mission.*;import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin{public void defineMission(MissionDefinitionAPI api){
api.initFleet(FleetSide.PLAYER,"HERO",FleetGoal.ATTACK,false);api.initFleet(FleetSide.ENEMY,"OPFOR",FleetGoal.ATTACK,true);
api.setFleetTagline(FleetSide.PLAYER,"Saint of Ashes");api.setFleetTagline(FleetSide.ENEMY,"Asymmetric opposition");
api.addBriefingItem("Defeat the opposing fleet. Refit is available. Campaign objectives are tested separately.");
FleetMemberAPI hero=api.addToFleet(FleetSide.PLAYER,"lh_saint_of_ashes_Standard",FleetMemberType.SHIP,"Saint of Ashes",true);
legendaryhulls.LegendaryCaptains.assignForMission(hero,28);
api.addToFleet(FleetSide.PLAYER,"wolf_Assault",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"enforcer_Balanced",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"lasher_Assault",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"lasher_Assault",FleetMemberType.SHIP,false);
legendaryhulls.LegendaryCaptains.setMissionCommander(api,28);api.initMap(-10000,10000,-12000,12000);}}