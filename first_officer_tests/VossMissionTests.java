package kete.fo;
import java.io.File;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.ui.*;
import legendaryhulls.*;
import org.json.*;
/** Elian Voss (index 46): roster alignment, data files, signature skill and the stage rules of Where the Compass Breaks. */
public class VossMissionTests extends CrewHubTests {
 static final int V=46;
 static String read(String p)throws Exception{return new String(Files.readAllBytes(Paths.get(p)),"UTF-8");}
 static void roster()throws Exception{
  int n=CaptainRoster.NAMES.length;ok(n==47,"47 captains");
  for(Class<?> c:new Class<?>[]{CaptainRoster.class,CaptainText.class,HeroCampaign.class,CaptainChatter.class,LegendaryCaptains.class})
   for(Field f:c.getDeclaredFields()){if(!Modifier.isStatic(f.getModifiers())||!f.getType().isArray())continue;f.setAccessible(true);Object a=f.get(null);int len=Array.getLength(a);
    if(len>=45&&!f.getName().equals("SIGNED_OFF_UNUSED"))ok(len==n,c.getSimpleName()+"."+f.getName()+" has an entry per captain: "+len);}
  ok("Elian Voss".equals(CaptainRoster.NAMES[V])&&"steady".equals(CaptainRoster.PERSONALITY[V]),"name and Steady personality");
  ok("lh_last_meridian".equals(HeroCampaign.HERO[V])&&"apogee".equals(HeroCampaign.BASE[V])&&"The Last Meridian".equals(HeroCampaign.NAME[V]),"hero hull is the unique Apogee");
  ok(HeroCampaign.heroIndex("lh_last_meridian")==V&&HeroCampaign.heroIndex("lh_last_meridian_default_D")==V,"hull id maps back to Voss");
  ok(!CaptainRoster.signedOff(V),"not signed off before playtest");ok(CaptainRoster.barEligible(V)&&LegendRecruitment.job(V)==V,"a solo job she leads");
  ok(CaptainRoster.startingLevel(V)==5&&CaptainRoster.startingSkills(V).length==5,"moderate-to-high build: level 5");
  ok(CaptainRoster.SKILLS[V].length==6,"six listed skills");
  ok(new File(LegendaryCaptains.portrait(V)).isFile(),"portrait file exists: "+LegendaryCaptains.portrait(V));
  ok(CaptainText.offer(V).contains("Last Meridian"),"ready-to-recruit text names the ship");
 }
 static void data()throws Exception{
  JSONObject settings=new JSONObject(read("data/config/settings.json")).getJSONObject("graphics").getJSONObject("characters");
  ok("graphics/portraits/legendaryhulls/elian_voss.png".equals(settings.optString("lh_portrait_elian_voss")),"portrait registered");
  JSONObject skin=new JSONObject(read("data/hulls/skins/lh_last_meridian.skin"));String built=skin.getJSONArray("builtInMods").toString();
  ok(built.contains("lh_survey_crest")&&built.contains("lh_ship_of_legend")&&"apogee".equals(skin.getString("baseHullId")),"skin keeps the Apogee base and gains the crest and recovery guarantee");
  ok(new File("graphics/ships/legendaryhulls/lh_last_meridian.png").isFile()&&new File("graphics/hullmods/crest_lh_last_meridian.png").isFile(),"ship sprite and crest icon exist");
  ok(new File("data/variants/lh_last_meridian_Standard.variant").isFile(),"Standard variant used for the reward and guest ship");
  String skills=read("data/characters/skills/skill_data.csv"),mods=read("data/hullmods/hull_mods.csv");
  ok(skills.contains("\nlh_sig_dead_reckoning,Dead Reckoning,20046,")&&skills.contains("npc_only"),"signature skill row, hidden from level-up");
  ok(mods.contains(",lh_survey_crest,")&&mods.contains("legendaryhulls.NewLegends"),"crest hullmod row");
  String skillFile=read("data/characters/skills/lh_sig_dead_reckoning.skill");ok(skillFile.contains("legendaryhulls.SurveySkills$Voss")&&skillFile.contains("lh_sig_dead_reckoning"),"skill file points at the Voss class");
  ok(CaptainRoster.SKILL_ID[V].equals("lh_sig_dead_reckoning"),"roster names the same skill");
  ok(read("data/strings/descriptions.csv").contains("lh_last_meridian,SHIP"),"ship description present");
  Set<String> ids=new HashSet<String>();for(String s:CaptainRoster.SKILL_ID)ok(ids.add(s),"unique signature skill id "+s);
 }
 static LegendState fresh(int phase,int records){persistent.remove("lh_captains_v1");LegendState s=LegendRecruitment.state(V);s.phase=phase;s.records=records;return s;}
 static InteractionDialogAPI dialog(List<String> text,List<String> options){
  TextPanelAPI t=proxy(TextPanelAPI.class,(n,ty,a)->{if(n.equals("addPara"))text.add(String.valueOf(a[0]));return null;});
  OptionPanelAPI o=proxy(OptionPanelAPI.class,(n,ty,a)->{if(n.equals("addOption"))options.add(String.valueOf(a[1]));return null;});
  return proxy(InteractionDialogAPI.class,(n,ty,a)->n.equals("getTextPanel")?t:n.equals("getOptionPanel")?o:null);
 }
 static void stages()throws Exception{
  resetHub();
  String[] expectOption={"voss_records","voss_trust","voss_shuttle","voss_beacon","fight","voss_finish"};
  for(int stage=0;stage<=5;stage++){
   LegendState s=fresh(LegendState.ACTIVE,stage);List<String> text=new ArrayList<String>(),options=new ArrayList<String>();
   ok(VossMission.show(V,s,dialog(text,options)),"stage "+stage+" is handled");
   ok(options.contains(expectOption[stage])&&options.contains("leave"),"stage "+stage+" offers its one action and Leave: "+options);
   ok(!VossMission.instructions(V,s).isEmpty(),"stage "+stage+" has instructions");
   for(int other=0;other<6;other++)if(other!=stage&&other!=4)ok(!options.contains(expectOption[other]),"stage "+stage+" does not offer stage "+other+"'s action");
  }
  ok(VossMission.instructions(V,fresh(LegendState.ACTIVE,3)).contains("automated fleet")&&VossMission.instructions(V,fresh(LegendState.ACTIVE,4)).contains("retreat does not count"),"battle stages explain the fight and that a retreat does not count");
  ok(!VossMission.show(0,fresh(LegendState.ACTIVE,0),dialog(new ArrayList<String>(),new ArrayList<String>())),"other captains are untouched");
  // Actions are ignored unless the commission is active, at the matching stage, and not fighting.
  List<String> text=new ArrayList<String>(),options=new ArrayList<String>();InteractionDialogAPI d=dialog(text,options);
  LegendState s=fresh(LegendState.AVAILABLE,0);ok(!VossMission.act("voss_records",V,s,d)&&s.records==0,"nothing happens before the job is accepted");
  s=fresh(LegendState.ACTIVE,2);VossMission.act("voss_finish",V,s,d);ok(s.records==2,"a later stage's action cannot skip ahead");
  VossMission.act("voss_records",V,s,d);ok(s.records==2,"an earlier stage's action cannot repeat");
  ok(!VossMission.act("five_log",V,s,d)&&!VossMission.act("voss_finish",0,s,d),"other prefixes and other captains are not handled");
  // No reachable system: stages that move the marker refuse and stay put, so a retry is possible.
  s=fresh(LegendState.ACTIVE,0);VossMission.act("voss_records",V,s,d);ok(s.records==0,"probe records: no new site available leaves stage 0");
  // Retreats and repeats: only stage 4 advances, once, and never twice.
  s=fresh(LegendState.ACTIVE,3);ok(VossMission.won(V)&&s.records==3,"a stray victory callback before the fight changes nothing");
  s=fresh(LegendState.ACTIVE,4);int msgs=0;
  SectorAPI original=Global.getSector();
  Global.setSector(proxy(SectorAPI.class,(n,t,a)->n.equals("getCampaignUI")?proxy(CampaignUIAPI.class,(nn,tt,aa)->null):DossierRecruitmentTests.invoke(original,n,t,a)));
  try{ok(VossMission.won(V)&&s.records==5,"winning the defence moves to the return stage");VossMission.won(V);ok(s.records==5,"a second victory callback does not repeat it");}
  finally{Global.setSector(original);}
  ok(!VossMission.won(0)&&VossMission.is(V)&&!VossMission.is(45),"only Voss's job is claimed");
  ok(LegendRecruitment.guestJob(V),"the Last Meridian fights beside the player");
  for(int r=0;r<6;r++)ok(VossMission.siteName(r)!=null&&!VossMission.siteName(r).isEmpty(),"site name for stage "+r);
 }
 public static void main(String[] args){try{setup();roster();data();stages();persistent.remove("lh_captains_v1");System.out.println("PASS: "+checks+" Elian Voss checks");}catch(Exception e){throw new RuntimeException(e);}}
}
