package data.missions.lh_test_ghost_convoy_group;
import com.fs.starfarer.api.mission.*;import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin{public void defineMission(MissionDefinitionAPI api){
api.initFleet(FleetSide.PLAYER,"HERO",FleetGoal.ATTACK,false);api.initFleet(FleetSide.ENEMY,"OPFOR",FleetGoal.ATTACK,true);
api.setFleetTagline(FleetSide.PLAYER,"The Ghost Convoy");api.setFleetTagline(FleetSide.ENEMY,"Asymmetric opposition");
api.addBriefingItem("Defeat the opposing fleet. Refit is available. Keep partners nearby to test group support and call-and-response chatter.");
legendaryhulls.LegendaryCaptains.assignForMission(api.addToFleet(FleetSide.PLAYER,"lh_ghostrunner_Standard",FleetMemberType.SHIP,"Ghostrunner",true),35);
legendaryhulls.LegendaryCaptains.assignForMission(api.addToFleet(FleetSide.PLAYER,"lh_false_manifest_Standard",FleetMemberType.SHIP,"False Manifest",false),36);
legendaryhulls.LegendaryCaptains.assignForMission(api.addToFleet(FleetSide.PLAYER,"lh_needles_eye_Standard",FleetMemberType.SHIP,"Needle's Eye",false),37);
legendaryhulls.LegendaryCaptains.assignForMission(api.addToFleet(FleetSide.PLAYER,"lh_dead_drop_Standard",FleetMemberType.SHIP,"Dead Drop",false),38);
api.addToFleet(FleetSide.ENEMY,"hammerhead_Balanced",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"enforcer_Balanced",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"wolf_Assault",FleetMemberType.SHIP,false);
legendaryhulls.LegendaryCaptains.setMissionCommander(api,35);api.initMap(-10000,10000,-12000,12000);}}