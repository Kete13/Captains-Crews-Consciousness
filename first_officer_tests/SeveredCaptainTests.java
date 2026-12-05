package kete.fo;
import java.nio.file.*;
import java.util.*;
import legendaryhulls.*;

/** Captain Ilyra Sable: her roster entry, Still Occupied, Sealed Compartments, and joining without a ship of her own. */
public class SeveredCaptainTests extends BridgeCrewTests {
 static final int I=SeveredSkills.INDEX;
 static String read(String p)throws Exception{return new String(Files.readAllBytes(Paths.get(p)),"UTF-8");}
 public static void main(String[] args)throws Exception{init();
  // Still Occupied: pure rule
  ok(SeveredSkills.saveMult(1000f,1000f,200f)==1f,"a hit that does not threaten the ship is untouched");
  ok(SeveredSkills.saveMult(300f,1000f,300f)<1f&&SeveredSkills.saveMult(300f,1000f,0f)==1f,"a hit equal to the remaining hull is reduced; a zero hit is ignored");
  float m=SeveredSkills.saveMult(300f,1000f,600f);ok(Math.abs(300f-600f*m-100f)<0.01f,"a lethal hit leaves exactly 10 percent hull");
  ok(SeveredSkills.saveMult(80f,1000f,500f)==0f,"a ship already below the floor takes no damage from that hit");
  ok(SeveredSkills.saveMult(5f,1000f,5000f)==0f&&SeveredSkills.saveMult(300f,1000f,1e9f)>=0f,"extreme hits are clamped");
  // roster entry
  ok(CaptainRoster.NAMES.length==53&&"Ilyra Sable".equals(CaptainRoster.NAMES[I]),"she is roster index 52");
  ok("lh_sig_still_occupied".equals(CaptainRoster.SKILL_ID[I])&&"Still Occupied".equals(CaptainRoster.SIGNATURE[I]),"signature skill is wired");
  ok(CaptainRoster.SKILLS[I].length>=CaptainRoster.startingLevel(I),"enough starting skills for her starting level");
  ok(CaptainRoster.PERSONALITY.length==53&&CaptainRoster.TITLE.length==53&&CaptainRoster.INTRO.length==53&&CaptainRoster.EFFECT.length==53&&CaptainRoster.DIFFICULTY.length==53&&CaptainRoster.SIGNED_OFF.length==53,"every roster table has her entry");
  ok(!CaptainRoster.SIGNED_OFF[I],"she is not signed off until playtested");
  ok(HeroCampaign.HERO.length==53&&HeroCampaign.NAME.length==53&&HeroCampaign.BASE.length==53,"hero hull tables have her entry");
  ok(HeroCampaign.heroIndex("conv_onslaught_hybrid")==-1&&HeroCampaign.heroIndex("onslaught")==-1&&!HeroCampaign.isHeroHull("conv_onslaught_hybrid"),"no Onslaught is treated as a hero hull");
  ok(Files.exists(Paths.get(LegendaryCaptains.portrait(I))),"her portrait file exists");
  ok(Files.exists(Paths.get("graphics/hullmods/crest_lh_ilyra_sable.png")),"her crest exists");
  // data files
  String skills=read("data/characters/skills/skill_data.csv");
  ok(skills.contains("lh_sig_still_occupied,Still Occupied,")&&skills.contains("npc_only,graphics/hullmods/crest_lh_ilyra_sable.png"),"skill row is npc_only with her crest");
  ok(read("data/characters/skills/lh_sig_still_occupied.skill").contains("legendaryhulls.SeveredSkills$S52"),"skill file points at the effect class");
  String mods=read("data/hullmods/hull_mods.csv");
  ok(mods.contains("lh_sealed_compartments")&&mods.contains("legendaryhulls.SealedCompartments"),"hullmod is registered");
  String plugin=read("src/legendaryhulls/HeroPlugin.java");
  ok(plugin.contains("ExternalHeroes.define(SeveredSkills.KEY,SeveredSkills.INDEX,\"convergence\",true)"),"she is defined at load, for Convergence, without a ship");
  ok(plugin.indexOf("ExternalHeroes.define(")<plugin.indexOf("FiveVariants.install()"),"she is defined before the stock loadouts are installed");
  String five=read("src/legendaryhulls/FiveVariants.java");
  ok(five.contains("ExternalHeroes.isShipless(i))continue;")&&five.contains("if(dest==null)"),"a hero without a stock variant never aborts startup");
  // startup: a game with none of the stock variants (or a hero with no ship) must not abort loading
  com.fs.starfarer.api.Global.setSettings(proxy(com.fs.starfarer.api.SettingsAPI.class,(n,t,a)->n.equals("getAllVariantIds")?new ArrayList<String>():null));
  ExternalHeroes.reset();ExternalHeroes.define(SeveredSkills.KEY,I,"convergence",true);
  boolean survived;try{FiveVariants.install();survived=true;}catch(Throwable e){e.printStackTrace();survived=false;}
  ok(survived,"installing stock loadouts survives a hero with no stock variant (the load crash)");
  init();
  // joining without a ship
  ExternalHeroes.reset();persistent.remove("lh_captains_v1");
  ExternalHeroes.define(SeveredSkills.KEY,I,null,true);
  ok(ExternalHeroes.isShipless(I)&&ExternalHeroes.isExternal(I)&&!CaptainRoster.barEligible(I),"she is external, shipless and never offered at a bar");
  ok(ExternalHeroes.AVAILABLE.equals(CrewApi.heroStatus(SeveredSkills.KEY)),"she needs no registered ship line");
  ok(read("src/legendaryhulls/LegendRecruitment.java").contains("if(ExternalHeroes.isShipless(i))return false;"),"recruiting her grants no ship");
  ExternalHeroes.define("t_other",5,null);ok(ExternalHeroes.NO_SHIPS.equals(CrewApi.heroStatus("t_other")),"other external heroes still need a ship line");
  ExternalHeroes.reset();persistent.remove("lh_captains_v1");
  System.out.println("PASS: "+checks+" severed captain checks");
 }
}
