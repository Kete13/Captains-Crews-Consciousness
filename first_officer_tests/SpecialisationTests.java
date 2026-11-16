package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.characters.*;
import com.fs.starfarer.api.characters.FullName.Gender;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.impl.campaign.ids.Stats;
import com.fs.starfarer.api.util.WeightedRandomPicker;
import java.util.*;
import java.nio.file.*;
import org.json.JSONObject;

public class SpecialisationTests extends RefitIntegrationTests {
 static ShipHullSpecAPI hull(String id,String base,HullSize size){return proxy(ShipHullSpecAPI.class,(n,t,a)->{if(n.equals("getHullId"))return id;if(n.equals("getBaseHullId"))return base;if(n.equals("getHullSize"))return size;if(n.equals("getBuiltInMods"))return Collections.emptyList();return null;});}
 static void roles(){
  ok(Role.recruitable().size()==30&&!Role.recruitable().contains(Role.PURSUIT),"30 distinct recruitable roles, pursuit retired");Set<String> names=new HashSet<String>();for(Role r:Role.recruitable())ok(names.add(r.title),"unique role title: "+r.title);
  StatsMock s=new StatsMock();s.api.getAutofireAimAccuracy().setBaseValue(0);s.api.getWeaponMalfunctionChance().setBaseValue(.2f);s.api.getEngineMalfunctionChance().setBaseValue(.4f);
  for(Role r:Role.recruitable())r.apply(s.api,HullSize.CRUISER);
  close(s.api.getProjectileSpeedMult().getModifiedValue(),105,"projectile velocity bonus");close(s.api.getMissileAmmoBonus().computeEffective(100),105,"missile magazine bonus");close(s.api.getAutofireAimAccuracy().getModifiedValue(),.05f,"autofire works from zero base");close(s.api.getWeaponMalfunctionChance().getModifiedValue(),.18f,"weapon malfunction reduction");close(s.api.getEngineMalfunctionChance().getModifiedValue(),.36f,"engine malfunction reduction");close(s.api.getShieldDamageTakenMult().getModifiedValue(),97,"shield reduction");close(s.api.getCombatWeaponRepairTimeMult().getModifiedValue(),95,"weapon repair time");close(s.api.getCombatEngineRepairTimeMult().getModifiedValue(),95,"engine repair time");close(s.api.getPeakCRDuration().computeEffective(100),105,"peak-performance duration");close(s.api.getDynamic().getMod(Stats.ELECTRONIC_WARFARE_FLAT).computeEffective(0),1,"ECM contribution");close(s.api.getSensorStrength().getModifiedValue(),105,"sensor strength");close(s.api.getCargoMod().computeEffective(100),105,"cargo capacity");
  s.api.getSensorStrength().modifyPercent("other_mod",20);Role.clear(s.api);close(s.api.getSensorStrength().getModifiedValue(),120,"cleanup preserves unrelated modifier");close(s.api.getAutofireAimAccuracy().getModifiedValue(),0,"autofire cleanup");close(s.api.getCargoMod().computeEffective(100),100,"cargo cleanup");close(s.api.getDynamic().getMod(Stats.ELECTRONIC_WARFARE_FLAT).computeEffective(0),0,"ECM cleanup");close(s.api.getShieldDamageTakenMult().getModifiedValue(),100,"shield cleanup");
 }
 static void affinity(){
  reset();Plugin.Officer o=officer(Role.DAMAGE_CONTROL);o.background="hegemony";o.affinity="faction:hegemony";
  ok(Affinity.matchesHull("hegemony",hull("onslaught_xiv",null,HullSize.CAPITAL_SHIP)),"configured Hegemony hull matches");
  ok(Affinity.matchesHull("hegemony",hull("modded_onslaught_skin","onslaught",HullSize.CAPITAL_SHIP)),"unmapped skin inherits base family");
  ok(!Affinity.matchesHull("tritachyon",hull("wolf_hegemony","wolf",HullSize.FRIGATE)),"explicit faction skin overrides base family");
  ok(!Affinity.matchesHull("his_voice",hull("hv_messenger",null,HullSize.FRIGATE)),"His Voice profile remains inactive when faction is absent");
  ok(!Affinity.matchesHull("hegemony",hull("unknown_mod_ship",null,HullSize.CRUISER)),"unknown mod hull never inferred from fleet owner");
  Ship ship=new Ship("affinity_ship",HullSize.CAPITAL_SHIP);ship.hull=hull("onslaught",null,HullSize.CAPITAL_SHIP);o.ship=ship.id;
  close(Affinity.factor(o,ship.api),1.1f,"matching affinity adds ten percent of original bonus");o.advancement=2;close(Affinity.factor(o,ship.api),1.3f,"advancement and one affinity add without multiplication");Plugin.sync(true);close(ship.stats.api.getArmorBonus().computeEffective(100),103.9f,"affinity reaches actual ship stats");ok(Affinity.conditionLine(o).contains("ACTIVE"),"matching active ship is explicitly labelled active");ok(Affinity.description(o).contains("Normal: +3.6% armour")&&Affinity.description(o).contains("Matching hull: +3.9% armour"),"benefit details show actual normal and affinity values");
  o.affinity="escort";ok(!Affinity.matches(o,ship.api),"capital does not get escort bonus");ship.size=HullSize.DESTROYER;ship.hull=hull("enforcer",null,HullSize.DESTROYER);ok(Affinity.matches(o,ship.api),"destroyer gets escort bonus");o.affinity="heavy";ok(!Affinity.matches(o,ship.api),"destroyer excluded from heavy affinity");
  o.affinity="carrier";ship.stats.api.getNumFighterBays().setBaseValue(0);ok(!Affinity.matches(o,ship.api),"no-bay hull cannot trigger carrier affinity");ship.stats.api.getNumFighterBays().setBaseValue(1);ok(Affinity.matches(o,ship.api),"converted carrier can trigger affinity");
  o.affinity="expedition";ship.hull=hull("apogee",null,HullSize.CRUISER);ok(Affinity.matches(o,ship.api),"expedition hull matches");
  ok(Affinity.description(o).contains("Expedition specialist"),"training shown in officer details");
 }
 static FactionAPI faction(String id){final FactionAPI[] faction={null};WeightedRandomPicker<String> male=new WeightedRandomPicker<String>(),female=new WeightedRandomPicker<String>();male.add(id+"_male");male.add(id+"_male_pack");female.add(id+"_female");
  faction[0]=proxy(FactionAPI.class,(n,t,a)->{if(n.equals("getId"))return id;if(n.equals("getPortraits"))return a[0]==Gender.FEMALE?female:male;if(n.equals("createRandomPerson")){PersonAPI p=person(false);String[] portrait={"wrong_faction"};return proxy(PersonAPI.class,(name,type,args)->{if(name.equals("getGender"))return Gender.FEMALE;if(name.equals("getFaction"))return faction[0];if(name.equals("getId")||name.equals("getNameString"))return p.getId();if(name.equals("getStats"))return p.getStats();if(name.equals("getPortraitSprite"))return portrait[0];if(name.equals("setPortraitSprite")){portrait[0]=(String)args[0];return null;}return null;});}return null;});return faction[0];
 }
 static void recruitmentPortraits(){
  reset();FactionAPI hegemony=faction("hegemony"),tri=faction("tritachyon");Random random=new Random(192);
  int specialists=0;for(int i=0;i<100;i++){Plugin.Officer o=Plugin.generate(i%2==0?hegemony:tri,random,"market:test");String id=i%2==0?"hegemony":"tritachyon";ok(o.background.equals(id)&&o.person.getPortraitSprite().equals(id+"_female"),"recruit preserves faction background and uses its female portrait pool");ok(o.role!=Role.PURSUIT,"retired role never generated");if(o.affinity!=null)specialists++;}
  ok(specialists>20&&specialists<80,"optional specialisations occur alongside generalists");ok(OfficerPortraits.available(hegemony,null).contains("hegemony_male_pack"),"portrait-pack additions remain available");ok(!OfficerPortraits.available(hegemony,null).contains("tritachyon_female"),"portrait chooser excludes other factions");
  Plugin.Officer o=Plugin.generate(hegemony,new Random(1),"contact:test");ok(o.person.getFaction()==hegemony,"recruiting faction remains attached to officer");
 }
 static void migration(){
  reset();Plugin.State s=Plugin.state();s.version=2;Plugin.Officer helm=officer(Role.HELM),pursuit=officer(Role.PURSUIT),logistics=officer(Role.QUARTERMASTER);helm.ship=pursuit.ship="ship";pursuit.advancement=2;String portrait=pursuit.person.getPortraitSprite();Plugin.migrate(s);
  ok(pursuit.role==Role.HELM&&pursuit.ship==null&&helm.ship.equals("ship"),"merged duplicate moved to reserve without deletion");ok(pursuit.advancement==2&&pursuit.person.getPortraitSprite().equals(portrait),"migration preserves advancement and chosen portrait");ok(logistics.role==Role.QUARTERMASTER&&logistics.role.title.equals("Logistics officer"),"existing maintenance specialist keeps its bonus after rename");String affinity=pursuit.affinity;Plugin.migrate(s);ok(Objects.equals(affinity,pursuit.affinity),"migration does not reroll affinity on reload");
 }
 static void fighters(){
  reset();Ship carrier=new Ship("carrier",HullSize.CRUISER);Plugin.Officer hangar=officer(Role.HANGAR);hangar.ship=carrier.id;hangar.advancement=2;hangar.affinity="carrier";carrier.stats.api.getNumFighterBays().setBaseValue(1);StatsMock fighterStats=new StatsMock();ShipAPI fighter=proxy(ShipAPI.class,(n,t,a)->n.equals("getMutableStats")?fighterStats.api:null);ShipAPI ship=proxy(ShipAPI.class,(n,t,a)->n.equals("getFleetMember")?carrier.api:n.equals("getMutableStats")?carrier.stats.api:null);
  Link link=new Link();link.applyEffectsToFighterSpawnedByShip(fighter,ship,Plugin.MOD);link.applyEffectsToFighterSpawnedByShip(fighter,ship,Plugin.MOD);close(fighterStats.api.getHullBonus().computeEffective(100),107.7f,"hangar bonus includes local advancement/affinity and strongest fleet support without stacking");close(fighterStats.api.getBallisticWeaponDamageMult().getModifiedValue(),100,"hangar chief does not duplicate flight officer damage");
  Plugin.Officer candidate=officer(Role.HANGAR);carrier.stats.api.getNumFighterBays().setBaseValue(0);candidate.ship=null;hangar.ship=null;ok(Plugin.validateAssignment(candidate,carrier.api)!=null,"hangar chief requires fighter bays in Intel");Edited edit=new Edited(HullSize.CRUISER);ok(RefitAssignments.validate(candidate,carrier.api,edit.api)!=null,"hangar chief requires fighter bays in refit");
 }
 public static void main(String[] args)throws Exception {init();Affinity.configure(new JSONObject(new String(Files.readAllBytes(Paths.get(args.length>0?args[0]:"Bridge_Crew/data/config/kete_senior_affinities.json")),"UTF-8")));roles();affinity();recruitmentPortraits();migration();fighters();System.out.println("PASS: "+checks+" role, affinity, migration and faction-portrait checks");}
}
