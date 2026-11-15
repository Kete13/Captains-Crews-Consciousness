package data.missions.lh_test_last_witness;
import com.fs.starfarer.api.mission.*;import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin{public void defineMission(MissionDefinitionAPI api){
api.initFleet(FleetSide.PLAYER,"HERO",FleetGoal.ATTACK,false);api.initFleet(FleetSide.ENEMY,"OPFOR",FleetGoal.ATTACK,true);
api.setFleetTagline(FleetSide.PLAYER,"The Last Witness");api.setFleetTagline(FleetSide.ENEMY,"Asymmetric opposition");
api.addBriefingItem("Defeat the opposing fleet. Refit is available. Campaign objectives are tested separately.");
FleetMemberAPI hero=api.addToFleet(FleetSide.PLAYER,"lh_last_witness_Standard",FleetMemberType.SHIP,"The Last Witness",true);
legendaryhulls.LegendaryCaptains.assignForMission(hero,24);
api.addToFleet(FleetSide.PLAYER,"wolf_Assault",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"fulgent_Standard",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"lumen_Standard",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"scintilla_Standard",FleetMemberType.SHIP,false);
legendaryhulls.LegendaryCaptains.setMissionCommander(api,24);api.initMap(-10000,10000,-12000,12000);}}