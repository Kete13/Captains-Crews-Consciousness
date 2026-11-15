package legendaryhulls;
import java.util.*;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.characters.*;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.fleet.*;
import com.fs.starfarer.api.util.*;
import org.lwjgl.util.vector.Vector2f;
public class RecruitmentTests {
 static class Person extends HeroTests.Mock {
  final Set<String> tags=new HashSet<String>();final Map<String,Float> skills=new HashMap<String,Float>();
  final HeroTests.Mock stats=new HeroTests.Mock(MutableCharacterStatsAPI.class);final Map<String,StatBonus> mods=new HashMap<String,StatBonus>();int level=1;long xp=0;
  Person(){super(PersonAPI.class);final Person self=this;
   put("hasTag",new HeroTests.Call(){public Object run(Object[] a){return tags.contains(a[0]);}});put("addTag",new HeroTests.Call(){public Object run(Object[] a){tags.add((String)a[0]);return null;}});
   put("getStats",stats.proxy);put("setName",new HeroTests.Call(){public Object run(Object[] a){self.put("getName",a[0]);return null;}});put("setPortraitSprite",new HeroTests.Call(){public Object run(Object[] a){self.put("getPortraitSprite",a[0]);return null;}});
   stats.put("getSkillsCopy",new ArrayList<MutableCharacterStatsAPI.SkillLevelAPI>());stats.put("setSkillLevel",new HeroTests.Call(){public Object run(Object[] a){skills.put((String)a[0],(Float)a[1]);return null;}});
   stats.put("getLevel",new HeroTests.Call(){public Object run(Object[] a){return level;}});stats.put("setLevel",new HeroTests.Call(){public Object run(Object[] a){level=(Integer)a[0];return null;}});
   stats.put("getXP",new HeroTests.Call(){public Object run(Object[] a){return xp;}});stats.put("addXP",new HeroTests.Call(){public Object run(Object[] a){xp+=(Long)a[0];return null;}});
   HeroTests.Mock dynamic=new HeroTests.Mock(DynamicStatsAPI.class);stats.put("getDynamic",dynamic.proxy);dynamic.put("getMod",new HeroTests.Call(){public Object run(Object[] a){String id=(String)a[0];if(!mods.containsKey(id))mods.put(id,new StatBonus());return mods.get(id);}});
  }PersonAPI api(){return (PersonAPI)proxy;}
 }
 public static Person person(){return new Person();}
 static void yes(boolean b,String s){HeroTests.yes(b,s);}static void eq(float a,float b,String s){HeroTests.eq(a,b,s);}
 static void environment(){
  HeroTests.Mock settings=new HeroTests.Mock(SettingsAPI.class);settings.put("getInt",new HeroTests.Call(){public Object run(Object[] a){return "officerMaxLevel".equals(a[0])?6:2;}});Global.setSettings((SettingsAPI)settings.proxy);
  HeroTests.Mock factory=new HeroTests.Mock(FactoryAPI.class);factory.put("createPerson",new HeroTests.Call(){public Object run(Object[] a){return person().proxy;}});Global.setFactory((FactoryAPI)factory.proxy);
 }
 public static void run(){environment();
  for(int i=0;i<12;i++){Person p=person();CaptainRoster.initialize(p.api(),i);int elite=0;for(float f:p.skills.values())if(f==2f)elite++;
   yes(p.level==6&&p.skills.size()==6&&elite==3,"Level six, six skills, three elites "+i);yes(CaptainRoster.index(p.api())==i,"Unique identity "+i);
   eq(p.mods.get("officer_max_level_mod").computeEffective(6f),10f,"Individual level ten cap "+i);
   p.level=8;p.xp=9999999L;p.skills.put("extra",1f);CaptainRoster.initialize(p.api(),i);yes(p.level==8&&p.xp==9999999L&&p.skills.containsKey("extra"),"Progression survives reinitialization "+i);
  }
  for(int i:new int[]{2,3,4,5,6,7,9,11}){HeroTests.Stats s=new HeroTests.Stats();CaptainSignature.apply(s.api(),i);CaptainSignature.apply(s.api(),i);
   if(i==2)eq(s.bonuses.get("getBallisticWeaponFluxCostMod").computeEffective(100f),90f,"Ballistic firing flux");
   if(i==3)eq(s.get("getFighterRefitTimeMult"),85f,"Fighter replacement time");if(i==4)eq(s.get("getCombatWeaponRepairTimeMult"),100f/1.2f,"Repair speed");
   if(i==5)eq(s.get("getBallisticProjectileSpeedMult"),115f,"Projectile speed");if(i==6)eq(s.bonuses.get("getSystemCooldownBonus").computeEffective(100f),90f,"System cooldown");
   if(i==7)eq(s.get("getAcceleration"),125f,"Acceleration");if(i==9)eq(s.bonuses.get("getPhaseCloakActivationCostBonus").computeEffective(100f),80f,"Phase activation");if(i==11)eq(s.get("getSuppliesPerMonth"),80f,"Maintenance");
   CaptainSignature.apply(s.api(),-1);eq(s.get("getSuppliesPerMonth"),100f,"Maintenance clears on reassignment");
  }
  HeroTests.Ship ship=new HeroTests.Ship("onslaught",0);CaptainSignature.LastStand stand=new CaptainSignature.LastStand(ship.api());ship.put("getHullLevel",0.29f);stand.advance(1f);eq(ship.s.get("getHullDamageTakenMult"),80f,"Last stand");stand.advance(14f);stand.advance(0.1f);eq(ship.s.get("getHullDamageTakenMult"),100f,"Last stand expires");stand.advance(1f);eq(ship.s.get("getHullDamageTakenMult"),100f,"Last stand cannot retrigger");
  HeroTests.Ship enemy=new HeroTests.Ship("enemy",1);HeroTests.Mock flux=new HeroTests.Mock(FluxTrackerAPI.class);enemy.put("getFluxTracker",flux.proxy);flux.put("isOverloaded",true);
  HeroTests.Mock gun=new HeroTests.Mock(WeaponAPI.class);gun.put("getShip",ship.proxy);HeroTests.Mock shot=new HeroTests.Mock(DamagingProjectileAPI.class);shot.put("getWeapon",gun.proxy);HeroTests.Mock damage=new HeroTests.Mock(DamageAPI.class);MutableStat mult=new MutableStat(100f);damage.put("getModifier",mult);
  CaptainSignature.Hit hit=new CaptainSignature.Hit(ship.api(),1);hit.modifyDamageDealt(shot.proxy,enemy.api(),(DamageAPI)damage.proxy,new Vector2f(),false);eq(mult.getModifiedValue(),115f,"Actual overloaded target hit");flux.put("isOverloaded",false);hit.modifyDamageDealt(shot.proxy,enemy.api(),(DamageAPI)damage.proxy,new Vector2f(),false);eq(mult.getModifiedValue(),100f,"Reusable damage modifier clears");
  hit=new CaptainSignature.Hit(ship.api(),8);enemy.put("getHullLevel",0.2f);hit.modifyDamageDealt(shot.proxy,enemy.api(),(DamageAPI)damage.proxy,new Vector2f(),false);eq(mult.getModifiedValue(),110f,"Execution actual low hull");enemy.put("getHullLevel",0.8f);hit.modifyDamageDealt(shot.proxy,enemy.api(),(DamageAPI)damage.proxy,new Vector2f(),false);eq(mult.getModifiedValue(),100f,"Execution clears on healthy target");
  hit=new CaptainSignature.Hit(ship.api(),10);hit.modifyDamageDealt(shot.proxy,enemy.api(),(DamageAPI)damage.proxy,new Vector2f(),false);eq(mult.getModifiedValue(),110f,"Fighter weapon bonus");
  Person admiral=person();CaptainRoster.initialize(admiral.api(),10);HeroTests.Ship carrier=new HeroTests.Ship("astral",0);carrier.put("getCaptain",admiral.proxy);
  HeroTests.Ship fighter=new HeroTests.Ship("talon",0);CaptainSignature signature=new CaptainSignature();signature.applyEffectsToFighterSpawnedByShip(fighter.api(),carrier.api(),CaptainSignature.MOD);signature.applyEffectsToFighterSpawnedByShip(fighter.api(),carrier.api(),CaptainSignature.MOD);yes(fighter.listeners.size()==1,"Fighter signature callback cannot stack");
  HeroTests.Ship replacement=new HeroTests.Ship("talon",0);signature.applyEffectsToFighterSpawnedByShip(replacement.api(),carrier.api(),CaptainSignature.MOD);yes(replacement.listeners.size()==1,"Replacement fighter inherits signature");
  HeroTests.Ship ordinary=new HeroTests.Ship("heron",0),unrelated=new HeroTests.Ship("talon",0);signature.applyEffectsToFighterSpawnedByShip(unrelated.api(),ordinary.api(),CaptainSignature.MOD);yes(unrelated.listeners.isEmpty(),"Unrelated carrier wings excluded");
  HeroTests.Mock member=new HeroTests.Mock(FleetMemberAPI.class);Person playerIdentity=person();playerIdentity.put("isPlayer",true);member.put("getCaptain",playerIdentity.proxy);final List<Object> assigned=new ArrayList<Object>();member.put("setCaptain",new HeroTests.Call(){public Object run(Object[] a){assigned.add(a[0]);return null;}});
  LegendaryCaptains.assign((FleetMemberAPI)member.proxy,0);yes(assigned.isEmpty(),"Campaign player captain protected");LegendaryCaptains.assignForMission((FleetMemberAPI)member.proxy,0);yes(assigned.size()==1&&CaptainRoster.index((PersonAPI)assigned.get(0))==0,"Mission flagship receives isolated fixed-build captain");
  Person commander=person();HeroTests.Mock mission=new HeroTests.Mock(com.fs.starfarer.api.mission.MissionDefinitionAPI.class);mission.put("getDefaultCommander",commander.proxy);LegendaryCaptains.setMissionCommander((com.fs.starfarer.api.mission.MissionDefinitionAPI)mission.proxy,9);yes(CaptainRoster.index(commander.api())==9,"Mission commander identity and build match");
  recruitTests();questTests();battleTests();
 }
 static void recruitTests(){
  final Map<String,Object> persistent=new HashMap<String,Object>();HeroTests.Mock sector=new HeroTests.Mock(SectorAPI.class);sector.put("getPersistentData",persistent);Global.setSector((SectorAPI)sector.proxy);
  HeroTests.Mock player=new HeroTests.Mock(CampaignFleetAPI.class),data=new HeroTests.Mock(FleetDataAPI.class);player.put("getFleetData",data.proxy);player.put("getFaction",new HeroTests.Mock(FactionAPI.class).put("getId","player").proxy);sector.put("getPlayerFleet",player.proxy);sector.put("getAllLocations",new ArrayList<LocationAPI>());
  final List<OfficerDataAPI> officers=new ArrayList<OfficerDataAPI>();data.put("getOfficersCopy",officers);data.put("addOfficer",new HeroTests.Call(){public Object run(Object[] a){HeroTests.Mock o=new HeroTests.Mock(OfficerDataAPI.class);o.put("getPerson",a[0]);officers.add((OfficerDataAPI)o.proxy);return null;}});
  Person p=person();p.stats.put("getOfficerNumber",new MutableStat(20f));sector.put("getPlayerPerson",p.proxy);
  yes(LegendRecruitment.state(0)==LegendRecruitment.state(0),"Persistent state reused");yes(!LegendRecruitment.recruit(0),"Job required before recruitment");LegendRecruitment.state(0).phase=LegendState.READY;yes(LegendRecruitment.recruit(0),"Ready officer joins normal roster");yes(!LegendRecruitment.recruit(0)&&officers.size()==1,"Duplicate prevented");
  LegendRecruitment.state(7).phase=LegendState.READY;yes(LegendRecruitment.recruit(7),"Esme joins");yes(LegendRecruitment.recruit(8),"Darius still available after Esme");
  p.stats.put("getOfficerNumber",new MutableStat(3f));LegendRecruitment.state(11).phase=LegendState.READY;yes(!LegendRecruitment.recruit(11)&&LegendRecruitment.state(11).phase==LegendState.READY,"Full roster preserves offer");p.stats.put("getOfficerNumber",new MutableStat(4f));yes(LegendRecruitment.recruit(11),"Freed slot permits hire");yes(officers.get(3).getPerson()==LegendRecruitment.state(11).person,"Canonical person transferred");
  LegendRecruitment.state(4).phase=LegendState.ACTIVE;new LegendRecruitment();yes(LegendRecruitment.state(4).phase==LegendState.ACTIVE,"Job persists across script replacement");
 }
 static void questTests(){
  final float[] supplies={10f},machinery={0f};final MutableValue credits=new MutableValue(19000f);HeroTests.Mock cargo=new HeroTests.Mock(CargoAPI.class);cargo.put("getCredits",credits);
  cargo.put("getSupplies",new HeroTests.Call(){public Object run(Object[] a){return supplies[0];}});cargo.put("getCommodityQuantity",new HeroTests.Call(){public Object run(Object[] a){return machinery[0];}});cargo.put("removeSupplies",new HeroTests.Call(){public Object run(Object[] a){supplies[0]-=(Float)a[0];return null;}});cargo.put("removeCommodity",new HeroTests.Call(){public Object run(Object[] a){machinery[0]-=(Float)a[1];return null;}});
  HeroTests.Mock sector=new HeroTests.Mock(SectorAPI.class);sector.put("getPersistentData",new HashMap<String,Object>());Global.setSector((SectorAPI)sector.proxy);HeroTests.Mock player=new HeroTests.Mock(CampaignFleetAPI.class);player.put("getCargo",cargo.proxy);sector.put("getPlayerFleet",player.proxy);
  HeroTests.Mock d=new HeroTests.Mock(InteractionDialogAPI.class);d.put("getTextPanel",new HeroTests.Mock(TextPanelAPI.class).proxy);d.put("getOptionPanel",new HeroTests.Mock(OptionPanelAPI.class).proxy);d.put("getVisualPanel",new HeroTests.Mock(VisualPanelAPI.class).proxy);
  LegendRecruitment.state(4).phase=LegendState.ACTIVE;LegendDialog survey=new LegendDialog(4,true);survey.dialog=(InteractionDialogAPI)d.proxy;survey.optionSelected("","deliver");yes(LegendRecruitment.state(4).phase==LegendState.ACTIVE&&supplies[0]==10f,"Missing supplies cannot progress or charge");
  supplies[0]=50f;machinery[0]=10f;survey.optionSelected("","deliver");yes(LegendRecruitment.state(4).phase==LegendState.RETURN&&supplies[0]==20f&&machinery[0]==0f,"Exact delivery deductions");survey.optionSelected("","deliver");eq(supplies[0],20f,"Repeat delivery cannot charge");
  LegendRecruitment.state(2).phase=LegendState.ACTIVE;LegendDialog ledger=new LegendDialog(2,true);ledger.dialog=(InteractionDialogAPI)d.proxy;ledger.optionSelected("","pay");yes(LegendRecruitment.state(2).phase==LegendState.ACTIVE&&credits.get()==19000f,"Unaffordable settlement is safe");credits.set(30000f);ledger.optionSelected("","pay");yes(LegendRecruitment.state(2).phase==LegendState.RETURN&&credits.get()==10000f,"Settlement costs exact amount");ledger.optionSelected("","pay");eq(credits.get(),10000f,"Settlement once");
  LegendRecruitment.state(10).phase=LegendState.ACTIVE;LegendDialog ark=new LegendDialog(10,true);ark.dialog=(InteractionDialogAPI)d.proxy;supplies[0]=120f;ark.optionSelected("","deliver");yes(LegendRecruitment.state(10).phase==LegendState.RETURN&&supplies[0]==20f,"Evacuation requires port return");
  LegendState route=LegendRecruitment.state(9);route.phase=LegendState.ACTIVE;route.records=2;LegendDialog vale=new LegendDialog(9,true);vale.dialog=(InteractionDialogAPI)d.proxy;vale.optionSelected("","record");yes(route.records==3&&route.phase==LegendState.RETURN,"Third record completes navigation");vale.optionSelected("","record");yes(route.records==3,"Record count idempotent");
  HeroTests.Mock here=new HeroTests.Mock(LocationAPI.class),away=new HeroTests.Mock(LocationAPI.class),port=new HeroTests.Mock(SectorEntityToken.class),market=new HeroTests.Mock(com.fs.starfarer.api.campaign.econ.MarketAPI.class);
  market.put("getFactionId","independent");port.put("getMarket",market.proxy);port.put("getContainingLocation",away.proxy);port.put("getLocation",new Vector2f());player.put("getContainingLocation",here.proxy);player.put("getLocation",new Vector2f());d.put("getInteractionTarget",port.proxy);
  LegendDialog contact=new LegendDialog(4,false);contact.dialog=(InteractionDialogAPI)d.proxy;contact.optionSelected("","refresh");yes(LegendRecruitment.state(4).phase==LegendState.RETURN,"Remote intel call cannot complete safe passage");
  player.put("getContainingLocation",away.proxy);contact.optionSelected("","refresh");yes(LegendRecruitment.state(4).phase==LegendState.READY,"Physically reaching port opens recruitment");
 }
 static void battleTests(){
  HeroTests.Mock sector=new HeroTests.Mock(SectorAPI.class);sector.put("getPersistentData",new HashMap<String,Object>());Global.setSector((SectorAPI)sector.proxy);
  HeroTests.Mock f=new HeroTests.Mock(CampaignFleetAPI.class),data=new HeroTests.Mock(FleetDataAPI.class),mem=new HeroTests.Mock(com.fs.starfarer.api.campaign.rules.MemoryAPI.class);f.put("getFleetData",data.proxy);f.put("getMemoryWithoutUpdate",mem.proxy);mem.put("contains",true);mem.put("getInt",6);
  HeroTests.Mock ship=new HeroTests.Mock(FleetMemberAPI.class);ship.put("getId","claimant");ship.put("getHullSpec",new HeroTests.Mock(ShipHullSpecAPI.class).put("getHullId","enforcer").proxy);data.put("getMembersListCopy",Arrays.asList(ship.proxy));
  HeroTests.Mock loser=new HeroTests.Mock(EngagementResultForFleetAPI.class);loser.put("getDisabled",new ArrayList<Object>());loser.put("getDestroyed",new ArrayList<Object>());HeroTests.Mock result=new HeroTests.Mock(EngagementResultAPI.class);result.put("getLoserResult",loser.proxy);result.put("didPlayerWin",true);HeroTests.Mock battle=new HeroTests.Mock(BattleAPI.class);battle.put("getNonPlayerSideSnapshot",Arrays.asList(f.proxy));result.put("getBattle",battle.proxy);
  LegendRecruitment.state(6).phase=LegendState.ACTIVE;LegendRecruitment mgr=new LegendRecruitment();mgr.reportPlayerEngagement((EngagementResultAPI)result.proxy);yes(LegendRecruitment.state(6).phase==LegendState.ACTIVE,"Retreat does not finish job");loser.put("getDisabled",Arrays.asList(ship.proxy));LegendRecruitment.state(6).intel=new LegendIntel(6);mgr.reportPlayerEngagement((EngagementResultAPI)result.proxy);yes(LegendRecruitment.state(6).phase==LegendState.RETURN,"All opposition disabled completes job");result.put("didPlayerWin",false);LegendRecruitment.state(6).phase=LegendState.ACTIVE;mgr.reportPlayerEngagement((EngagementResultAPI)result.proxy);yes(LegendRecruitment.state(6).phase==LegendState.ACTIVE,"Player loss grants no completion");
 }
}
