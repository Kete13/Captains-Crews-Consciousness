package data.missions.lh_test_murder_of_crows_group;
import com.fs.starfarer.api.mission.*;import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin{public void defineMission(MissionDefinitionAPI api){
api.initFleet(FleetSide.PLAYER,"CROWS",FleetGoal.ATTACK,false);api.initFleet(FleetSide.ENEMY,"CORP",FleetGoal.ATTACK,true);
api.setFleetTagline(FleetSide.PLAYER,"Murder of Crows");api.setFleetTagline(FleetSide.ENEMY,"Corporate termination fleet");
api.addBriefingItem("Break the corporate formation. Mark a target with The Gallows and keep the Wolves together to test Murder Tactics.");
legendaryhulls.LegendaryCaptains.assignForMission(api.addToFleet(FleetSide.PLAYER,"lh_gallows_Standard",FleetMemberType.SHIP,"The Gallows",true),41);
legendaryhulls.LegendaryCaptains.assignForMission(api.addToFleet(FleetSide.PLAYER,"lh_carrion_Standard",FleetMemberType.SHIP,"Carrion",false),42);
legendaryhulls.LegendaryCaptains.assignForMission(api.addToFleet(FleetSide.PLAYER,"lh_raven_Standard",FleetMemberType.SHIP,"Raven",false),43);
legendaryhulls.LegendaryCaptains.assignForMission(api.addToFleet(FleetSide.PLAYER,"lh_jackdaw_Standard",FleetMemberType.SHIP,"Jackdaw",false),44);
legendaryhulls.LegendaryCaptains.assignForMission(api.addToFleet(FleetSide.PLAYER,"lh_magpie_Standard",FleetMemberType.SHIP,"Magpie",false),45);
api.addToFleet(FleetSide.ENEMY,"eagle_Balanced",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"falcon_Attack",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"medusa_Attack",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"hammerhead_Balanced",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"wolf_Assault",FleetMemberType.SHIP,false);
api.addToFleet(FleetSide.ENEMY,"wolf_Assault",FleetMemberType.SHIP,false);
legendaryhulls.LegendaryCaptains.setMissionCommander(api,41);api.initMap(-10000,10000,-12000,12000);}}
