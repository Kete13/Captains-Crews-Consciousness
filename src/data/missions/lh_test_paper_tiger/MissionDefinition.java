package data.missions.lh_test_paper_tiger;
import com.fs.starfarer.api.mission.*;import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin{public void defineMission(MissionDefinitionAPI api){
api.initFleet(FleetSide.PLAYER,"HERO",FleetGoal.ESCAPE,false);api.initFleet(FleetSide.ENEMY,"OPFOR",FleetGoal.ATTACK,true);
api.setFleetTagline(FleetSide.PLAYER,"Paper Tiger");api.setFleetTagline(FleetSide.ENEMY,"Asymmetric opposition");
api.addBriefingItem("Escape with Paper Tiger; destroying the pursuers is optional.");
FleetMemberAPI hero=api.addToFleet(FleetSide.PLAYER,"lh_paper_tiger_Standard",FleetMemberType.SHIP,"Paper Tiger",true);
legendaryhulls.LegendaryCaptains.assignForMission(hero,21);
api.defeatOnShipLoss("Paper Tiger");
api.addToFleet(FleetSide.PLAYER,"wolf_Assault",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"hammerhead_Balanced",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"enforcer_Balanced",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"lasher_Assault",FleetMemberType.SHIP,false);
legendaryhulls.LegendaryCaptains.setMissionCommander(api,21);api.initMap(-10000,10000,-12000,12000);}}