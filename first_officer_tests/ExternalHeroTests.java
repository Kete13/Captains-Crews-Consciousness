package kete.fo;
import java.nio.file.*;
import java.util.*;
import legendaryhulls.*;

/** The notable-captain hand-off in CrewApi version 2. Status and registry are run; the recruit path is checked in source. */
public class ExternalHeroTests extends BridgeCrewTests {
 static final int H=5;
 public static void main(String[] args)throws Exception{init();
  ExternalHeroes.reset();persistent.remove("lh_captains_v1");
  ok(CrewApi.VERSION>=2,"api version is 2 or later");
  ok(ExternalHeroes.UNKNOWN.equals(CrewApi.heroStatus("nobody"))&&!CrewApi.heroAvailable("nobody")&&ExternalHeroes.UNKNOWN.equals(CrewApi.recruitHero("nobody")),"an unknown hero is refused");
  ok(!CrewApi.registerHeroStages("nobody",Arrays.asList("a"),Arrays.asList("a_Hull"),Arrays.asList("A")),"stages for an unknown hero are refused");
  ExternalHeroes.define("t_hero",H,"some_missing_mod");
  ok(ExternalHeroes.MOD_MISSING.equals(CrewApi.heroStatus("t_hero")),"a hero whose mod is not enabled is unavailable");
  ExternalHeroes.define("t_hero",H,null);
  ok(ExternalHeroes.NO_SHIPS.equals(CrewApi.heroStatus("t_hero")),"a hero without a registered ship line is unavailable");
  ok(!CrewApi.registerHeroStages("t_hero",Arrays.asList("a","b"),Arrays.asList("a_Hull"),Arrays.asList("A","B")),"mismatched list lengths are refused");
  ok(!CrewApi.registerHeroStages("t_hero",new ArrayList<String>(),new ArrayList<String>(),new ArrayList<String>()),"an empty ship line is refused");
  ok(!CrewApi.registerHeroStages("t_hero",Arrays.asList("a",null),Arrays.asList("a_Hull","b_Hull"),Arrays.asList("A","B")),"a null entry is refused");
  ok(CrewApi.registerHeroStages("t_hero",Arrays.asList("t_wolf","t_medusa","t_odyssey"),Arrays.asList("t_wolf_Hull","t_medusa_Hull","t_odyssey_Hull"),Arrays.asList("First","Second","Third")),"a valid ship line registers");
  ok(ExternalHeroes.AVAILABLE.equals(CrewApi.heroStatus("t_hero"))&&CrewApi.heroAvailable("t_hero"),"a defined hero with ships is available");
  // ship line is found by the existing upgrade machinery, and its hulls count as hero hulls
  ok(HeroUpgradePlans.next(H,1)!=null&&"t_medusa_Hull".equals(HeroUpgradePlans.next(H,1).variantId),"the first upgrade is stage 2");
  ok(HeroUpgradePlans.next(H,2)!=null&&"Third".equals(HeroUpgradePlans.next(H,2).shipName)&&HeroUpgradePlans.next(H,3)==null,"the line ends where it was registered");
  ok(HeroUpgradePlans.reached(H,3)!=null&&"t_odyssey".equals(HeroUpgradePlans.reached(H,3).hullId)&&HeroUpgradePlans.reached(H,1)==null,"a returning captain gets the stage they left with");
  ok(ExternalHeroes.plan(H,1)!=null&&"First".equals(ExternalHeroes.plan(H,1).shipName),"the starting ship is stage 1");
  ok(HeroCampaign.heroIndex("t_medusa")==H&&HeroCampaign.heroIndex("t_medusa_default_D")==H&&HeroCampaign.isHeroHull("t_odyssey"),"stage hulls are recognised as hero hulls");
  ok(HeroCampaign.heroIndex("t_unrelated")==-1,"other hulls are not");
  ok(!CaptainRoster.barEligible(H),"an external hero is never offered at a bar");
  // states
  LegendRecruitment.state(H).departed=true;ok(ExternalHeroes.DEPARTED.equals(CrewApi.heroStatus("t_hero")),"a departed hero is reported as departed");
  LegendRecruitment.state(H).departed=false;LegendRecruitment.state(H).betrayed=true;ok(ExternalHeroes.BETRAYED.equals(CrewApi.heroStatus("t_hero")),"a hero locked out by the story is reported");
  LegendRecruitment.state(H).betrayed=false;LegendRecruitment.state(H).phase=LegendState.RECRUITED;ok(ExternalHeroes.RECRUITED.equals(CrewApi.heroStatus("t_hero"))&&ExternalHeroes.RECRUITED.equals(CrewApi.recruitHero("t_hero")),"a recruited hero is not recruited twice");
  LegendRecruitment.state(H).phase=LegendState.AVAILABLE;
  ok(ExternalHeroes.isExternal(H)&&!ExternalHeroes.isExternal(6),"only defined indexes are external");
  // wiring (the recruit path needs a running game)
  String rec=new String(Files.readAllBytes(Paths.get("src/legendaryhulls/LegendRecruitment.java")),"UTF-8");
  ok(rec.contains("ExternalHeroes.plan(i,1)"),"the starting ship comes from the registered line");
  String ext=new String(Files.readAllBytes(Paths.get("src/legendaryhulls/ExternalHeroes.java")),"UTF-8");
  ok(ext.contains("LegendRecruitment.recruit(d.index)")&&ext.contains("atHeroLimit()"),"recruiting goes through the normal path and respects the hero limit");
  ExternalHeroes.reset();persistent.remove("lh_captains_v1");
  System.out.println("PASS: "+checks+" external hero api checks");
 }
}
