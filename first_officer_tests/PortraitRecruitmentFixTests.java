package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.characters.FullName.Gender;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.util.WeightedRandomPicker;
import java.util.*;
import java.nio.file.*;
import org.json.*;
public class PortraitRecruitmentFixTests extends SpecialisationTests {
 static void portraits()throws Exception{
  reset();SettingsAPI original=Global.getSettings();FactionSpecAPI fresh=proxy(FactionSpecAPI.class,(n,t,a)->n.equals("getAllPortraits")?Arrays.asList(a[0]==Gender.FEMALE?"pack_female":"pack_male"):null);FactionAPI h=faction("hegemony");Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->n.equals("getFactionSpec")?fresh:null));
  List<String> male=OfficerPortraits.available(h,Gender.MALE);ok(male.contains("pack_male")&&male.contains("hegemony_male_pack"),"fresh faction definition merged with save-cached portrait picker");ok(!male.contains("pack_female"),"generation keeps gender separation");ok(OfficerPortraits.available(h,null).contains("pack_female"),"manual grid includes both complete gender pools");
  final String root="C:/Program Files (x86)/Fractal Softworks/Starsector/mods/Faction_Captains";ModSpecAPI pack=proxy(ModSpecAPI.class,(n,t,a)->n.equals("getId")?"df_faction_captains":n.equals("getPath")?root:null);ModManagerAPI manager=proxy(ModManagerAPI.class,(n,t,a)->n.equals("getEnabledModsCopy")?Arrays.asList(pack):null);
  Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->{if(n.equals("getModManager"))return manager;if(n.equals("loadJSON")||n.equals("getMergedJSON")){try{return new JSONObject(new String(Files.readAllBytes(Paths.get(n.equals("loadJSON")?"Bridge_Crew":root,(String)a[0])),"UTF-8"));}catch(Exception ex){throw new RuntimeException(ex);}}return null;}));OfficerPortraits.reload();List<String> all=OfficerPortraits.available(h,null);ok(all.stream().anyMatch(path->path.contains("faction_captains/hegemony/")),"actual installed enabled portrait-pack overlays appear in officer grid");ok(all.stream().noneMatch(path->path.contains("faction_captains/pirates/")),"faction-specific portraits do not leak to other factions");
  FactionAPI pirate=faction("pirates");ok(OfficerPortraits.available(pirate,null).stream().anyMatch(path->path.contains("faction_captains/pirates/")),"pirate pack applied to pirate officers");
  JSONObject emptyIndex=new JSONObject("{factionFiles:[]}");Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->n.equals("loadJSON")?emptyIndex:null));OfficerPortraits.reload();ok(OfficerPortraits.available(h,null).stream().noneMatch(path->path.contains("faction_captains/")),"disabled packs are not read from disk");Global.setSettings(original);
 }
 static void ships(){
  reset();Plugin.state().version=3;Plugin.migrate(Plugin.state());Events events=new Events();Ship a=new Ship("a",HullSize.FRIGATE),b=new Ship("b",HullSize.DESTROYER),c=new Ship("c",HullSize.CRUISER);Plugin.promotionChance=1;
  events.attempt("battle:participants","battle",null,Arrays.asList(a.id,b.id));ok(Plugin.state().promotions.size()==2,"each participating ship can independently recommend an officer");ok(Plugin.state().promotions.stream().anyMatch(o->o.story.contains("captain of a "))&&Plugin.state().promotions.stream().anyMatch(o->o.story.contains("captain of b ")),"recommendation retains its own source ship");
  events.attempt("battle:participants","battle",null,Arrays.asList(a.id,b.id,c.id));ok(Plugin.state().promotions.size()==2,"reopening event cannot roll again or include newly added ships");
  b.mothballed=true;events.attempt("survey:new","survey","planet",null);ok(Plugin.state().promotions.size()==4,"non-battle event rolls once per active crewed captained ship");
  for(int i=0;i<12;i++)new Ship("fleet"+i,HullSize.FRIGATE);events.attempt("salvage:large","salvage","wreck",null);ok(Plugin.state().promotions.size()==18,"five-offer cap cannot discard independent successful ship rolls");
  reset();for(int i=0;i<16;i++)new Ship("testship"+i,HullSize.FRIGATE);Plugin.promotionChance=.0625f;Plugin.state().recruitmentSeed=91821;int total=0;for(int i=0;i<2000;i++){Plugin.state().promotions.clear();events.attempt("salvage:distribution"+i,"salvage","wreck",null);total+=Plugin.state().promotions.size();}ok(total>1700&&total<2300,"sixteen ships average roughly one offer per event: "+total+"/2000");
  Map<String,Float> rolls=new HashMap<String,Float>();for(com.fs.starfarer.api.fleet.FleetMemberAPI ship:Plugin.members())rolls.put(ship.getId(),new Random(Events.rollSeed(91821,"event:recruit:"+ship.getId())).nextFloat());Collections.reverse(fleet);for(com.fs.starfarer.api.fleet.FleetMemberAPI ship:Plugin.members())ok(rolls.get(ship.getId()).equals(new Random(Events.rollSeed(91821,"event:recruit:"+ship.getId())).nextFloat()),"ship roll independent of fleet iteration order");
 }
 public static void main(String[] args)throws Exception{init();portraits();ships();System.out.println("PASS: "+checks+" full portrait-pool and per-ship recruitment checks");}
}
