package data.missions.lh_test_broken_chain;
import com.fs.starfarer.api.mission.*;
import com.fs.starfarer.api.fleet.*;
public class MissionDefinition implements MissionDefinitionPlugin {
 public void defineMission(MissionDefinitionAPI api) {
  api.initFleet(FleetSide.PLAYER,"HERO",FleetGoal.ATTACK,false);
  api.initFleet(FleetSide.ENEMY,"OPFOR",FleetGoal.ATTACK,true);
  api.setFleetTagline(FleetSide.PLAYER,"The Broken Chain");
  api.setFleetTagline(FleetSide.ENEMY,"Enforcer, Lasher, Kite");
  api.addBriefingItem("Defeat the opposing fleet. Refit is available before starting.");
  api.addBriefingItem("The two hunters face an armoured destroyer with a mixed frigate screen. Bloodhound pressures shields; Headsman punishes exposed armour. Keep them within 1200 units for +10 percent flux dissipation, and separate them to verify that the bonus ends.");
  legendaryhulls.LegendaryCaptains.assignForMission(api.addToFleet(FleetSide.PLAYER,"lh_bloodhound_Standard",FleetMemberType.SHIP,"Bloodhound",true),legendaryhulls.HeroCampaign.heroIndex("lh_bloodhound"));
  legendaryhulls.LegendaryCaptains.assignForMission(api.addToFleet(FleetSide.PLAYER,"lh_headsman_Standard",FleetMemberType.SHIP,"Headsman",false),legendaryhulls.HeroCampaign.heroIndex("lh_headsman"));
  api.addToFleet(FleetSide.ENEMY,"enforcer_Balanced",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"lasher_Assault",FleetMemberType.SHIP,false);
  api.addToFleet(FleetSide.ENEMY,"kite_Standard",FleetMemberType.SHIP,false);
  legendaryhulls.LegendaryCaptains.setMissionCommander(api,7);
  api.initMap(-8000.0f,8000.0f,-9000.0f,9000.0f);
 }
}
