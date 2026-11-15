package data.missions.lh_test_saint_elmo;
import com.fs.starfarer.api.mission.*;import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin{public void defineMission(MissionDefinitionAPI api){
api.initFleet(FleetSide.PLAYER,"HERO",FleetGoal.ATTACK,false);api.initFleet(FleetSide.ENEMY,"OPFOR",FleetGoal.ATTACK,true);
api.setFleetTagline(FleetSide.PLAYER,"Saint Elmo");api.setFleetTagline(FleetSide.ENEMY,"Asymmetric opposition");
api.addBriefingItem("Defeat the opposing fleet. Refit is available before deployment.");
FleetMemberAPI hero=api.addToFleet(FleetSide.PLAYER,"lh_saint_elmo_Standard",FleetMemberType.SHIP,"Saint Elmo",true);
legendaryhulls.LegendaryCaptains.assignForMission(hero,19);
api.addToFleet(FleetSide.PLAYER,"wolf_Assault",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"medusa_Attack",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"wolf_Assault",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"lasher_Assault",FleetMemberType.SHIP,false);
legendaryhulls.LegendaryCaptains.setMissionCommander(api,19);api.initMap(-11000,11000,-13000,13000);}}