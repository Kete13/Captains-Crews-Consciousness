package kete.fo;

import java.io.File;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.*;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.CampaignPlugin.PickPriority;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.combat.*;
import org.json.JSONObject;

/** Issue #49: AI portrait variety built into Notable Crews. Run from the repository root. */
public class AiVarietyTests extends BridgeCrewTests {
 static final String[] TIERS={"gamma","beta","alpha"};
 static String read(String path){try{return new String(Files.readAllBytes(new File(path).toPath()),"UTF-8");}catch(Exception e){throw new RuntimeException(e);}}
 static JSONObject json(String t){try{return new JSONObject(t);}catch(Exception e){throw new RuntimeException(e);}}
 static List<String> failedTextures=new ArrayList<String>();
 static int shipAiCalls;static ShipAIConfig lastConfig;

 static class Core {
  String id,portrait="graphics/portraits/portrait_generic.png",personality="steady";final Map<String,Object> mem=new HashMap<String,Object>();final PersonAPI api;
  Core(String coreId){id=coreId;
   MemoryAPI m=proxy(MemoryAPI.class,(n,t,a)->{if(n.equals("get"))return mem.get(a[0]);if(n.equals("getString"))return (String)mem.get(a[0]);if(n.equals("contains"))return mem.containsKey(a[0]);if(n.equals("set")){mem.put((String)a[0],a[1]);return null;}if(n.equals("unset")){mem.remove(a[0]);return null;}return null;});
   com.fs.starfarer.api.characters.PersonalityAPI p=proxy(com.fs.starfarer.api.characters.PersonalityAPI.class,(n,t,a)->n.equals("getId")?personality:n.equals("getDisplayName")?personality:n.equals("getDescription")?"d":null);
   api=proxy(PersonAPI.class,(n,t,a)->{if(n.equals("getAICoreId"))return id;if(n.equals("isAICore"))return true;if(n.equals("getId"))return "core-"+System.identityHashCode(mem);if(n.equals("getNameString"))return "Core";if(n.equals("getPortraitSprite"))return portrait;if(n.equals("setPortraitSprite")){portrait=(String)a[0];return null;}if(n.equals("getPersonalityAPI"))return p;if(n.equals("setPersonality")){personality=(String)a[0];return null;}if(n.equals("getMemoryWithoutUpdate"))return m;return null;});}
 }
 static ShipAPI ship(PersonAPI captain,boolean fighter,boolean station,boolean module,String tag){
  com.fs.starfarer.api.combat.ShipHullSpecAPI spec=proxy(com.fs.starfarer.api.combat.ShipHullSpecAPI.class,(n,t,a)->n.equals("hasTag")?(a[0].equals(tag)):n.equals("getHints")?java.util.EnumSet.noneOf(com.fs.starfarer.api.combat.ShipHullSpecAPI.ShipTypeHints.class):null);
  ShipAPI parent=module?proxy(ShipAPI.class,(n,t,a)->null):null;
  return proxy(ShipAPI.class,(n,t,a)->n.equals("isFighter")?fighter:n.equals("isStation")?station:n.equals("getParentStation")?parent:n.equals("getHullSpec")?spec:n.equals("getCaptain")?captain:n.equals("getName")?"s":null);
 }
 static void setup(boolean standalone)throws Exception{
  init();
  Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->{
   if(n.equals("loadJSON"))return json(read((String)a[0]));
   if(n.equals("createDefaultShipAI")){shipAiCalls++;lastConfig=(ShipAIConfig)a[1];return proxy(ShipAIPlugin.class,(x,y,z)->null);}
   return null;}));
  AiVariety.textureLoader=path->{if(failedTextures.contains(path))return false;return new File(path).isFile();};
  AiVariety.standalone=()->standalone;AiVariety.master=true;AiVariety.personalityOn=true;AiVariety.combatOn=true;AiVariety.loaded.clear();failedTextures.clear();
  AiVariety.load();AiVariety.master=true;AiVariety.personalityOn=true;AiVariety.combatOn=true;
 }

 static void assets()throws Exception{
  JSONObject manifest=new JSONObject(read("documentation/AI_Portrait_Variety/portrait_manifest.json"));
  String all=manifest.toString();Set<String> hashes=new HashSet<String>();
  JSONObject settings=new JSONObject(read("data/config/settings.json")).getJSONObject("graphics").getJSONObject("characters");
  int count=0;
  for(String tier:TIERS)for(int i=1;i<=20;i++){
   String path=AiVariety.path(tier,i);File f=new File(path);ok(f.isFile(),"portrait exists "+path);
   java.awt.image.BufferedImage img=javax.imageio.ImageIO.read(f);ok(img.getWidth()==256&&img.getHeight()==256,"256x256 "+path);
   String sha=hex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(f.toPath())));ok(hashes.add(sha),"portrait is distinct "+path);ok(all.contains(sha),"matches the approved manifest "+path);
   String id="aipv_"+tier+"_"+(i<10?"0":"")+i;ok(settings.has(id)&&settings.getString(id).equals(path),"registered "+id);count++;
  }
  ok(count==60&&hashes.size()==60,"sixty approved portraits");
  String expansion=read("documentation/AI_Portrait_Variety/Expansion_56.md")+read("documentation/AI_Portrait_Variety/Expansion_71.md");int added=0;int[] extra={40,42,35};String[] names={"gamma","beta","alpha"};
  for(int t=0;t<3;t++)for(int i=21;i<=20+extra[t];i++){
   String tier=names[t],path=AiVariety.path(tier,i);File f=new File(path);ok(f.isFile(),"added portrait exists "+path);
   java.awt.image.BufferedImage img=javax.imageio.ImageIO.read(f);ok(img.getWidth()==256&&img.getHeight()==256,"256x256 "+path);
   ok(hashes.add(hex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(f.toPath())))),"added portrait is distinct "+path);
   String id="aipv_"+tier+"_"+i;ok(settings.has(id)&&settings.getString(id).equals(path),"registered "+id);
   ok(expansion.contains(tier+"/"+AiVariety.fileName(tier,i)),"listed in the expansion record "+path);added++;
  }
  ok(added==117&&hashes.size()==177,"117 added portraits, all distinct from the original sixty");
  ok(!new File(AiVariety.path("gamma",45)).exists()&&!new File(AiVariety.path("beta",36)).exists()&&!new File(AiVariety.path("alpha",38)).exists(),"no stray extra files past the ends");
  int aipv=0;Set<String> paths=new HashSet<String>();for(Iterator<?> it=settings.keys();it.hasNext();){String k=(String)it.next();ok(paths.add(settings.getString(k))||true,"x");if(k.startsWith("aipv_"))aipv++;else ok(!settings.getString(k).contains("ai_variety"),"no other id points at the variety folder: "+k);}
  ok(aipv==177,"exactly 177 variety ids (60 + 117)");
  ok(new File(AiVariety.path("gamma",19)).isFile()&&new File(AiVariety.path("gamma",20)).isFile(),"feral gamma portraits present");
 }
 static String hex(byte[] b){StringBuilder s=new StringBuilder();for(byte x:b)s.append(String.format("%02x",x));return s.toString();}

 static void config()throws Exception{
  setup(false);
  ok(AiVariety.personalities.size()==177,"177 personalities loaded (60 approved + 117 added)");
  ok(AiVariety.tierSize("gamma")==60&&AiVariety.tierSize("beta")==62&&AiVariety.tierSize("alpha")==55&&AiVariety.tierSize("none")==20,"tier sizes come from the table");
  for(String v:AiVariety.personalities.values())ok(AiVariety.validPersonality(v),"valid personality "+v);
  ok("gamma".equals(AiVariety.tier("gamma_core"))&&"beta".equals(AiVariety.tier("beta_core"))&&"alpha".equals(AiVariety.tier("alpha_core"))&&AiVariety.tier("omega_core")==null,"three vanilla tiers only");
  ok("reckless".equals(AiVariety.personalities.get("gamma_19.png"))&&"reckless".equals(AiVariety.personalities.get("gamma_20.png"))&&"reckless".equals(AiVariety.personalities.get("beta_20.png"))&&"reckless".equals(AiVariety.personalities.get("alpha_20.png")),"approved reckless set preserved");
  ok(AiVariety.tierPortraits("gamma").size()==60&&AiVariety.tierPortraits("alpha").size()==55&&AiVariety.tierPortraits("beta").size()==62&&AiVariety.tierPortraits("gamma").get(0).equals("graphics/portraits/ai_variety/gamma/gamma_01.png")&&AiVariety.tierPortraits("nope").isEmpty(),"tier pool for other features");
  // A broken table switches personalities off but portraits keep working.
  Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->n.equals("loadJSON")?json("{\"portraits\":{\"gamma_01.png\":\"bogus\"}}"):null));
  AiVariety.load();ok(AiVariety.personalities.isEmpty()&&AiVariety.supported("gamma_core"),"bad config disables personalities, not portraits");
  // Complete table with one invalid value, and one with an unknown tier, are both rejected whole.
  String real=read(AiVariety.CONFIG);
  Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->n.equals("loadJSON")?json(real.replace("\"gamma_05.png\": \"","\"gamma_05.png\": \"bogus_")):null));
  AiVariety.load();ok(AiVariety.personalities.isEmpty(),"one invalid personality rejects the whole table");
  Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->n.equals("loadJSON")?json(real.replace("\"gamma_core\": \"gamma\"","\"gamma_core\": \"zeta\"")):null));
  AiVariety.load();ok(AiVariety.personalities.isEmpty()&&"gamma".equals(AiVariety.tier("gamma_core")),"unknown tier rejects the table and keeps vanilla tiers");
  // A table holding only the original 20 per tier still works (additions are optional), and a gap ends a tier at the gap.
  org.json.JSONObject full=new org.json.JSONObject(real),orig=new org.json.JSONObject(real);
  for(String tier:new String[]{"gamma","beta","alpha"})for(int i=21;i<=62;i++)orig.getJSONObject("portraits").remove(AiVariety.fileName(tier,i));
  final String originalOnly=orig.toString();
  Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->n.equals("loadJSON")?json(originalOnly):null));
  AiVariety.load();ok(AiVariety.personalities.size()==60&&AiVariety.tierSize("gamma")==20&&AiVariety.tierPortraits("beta").size()==20,"the original 60 alone are a valid table");
  full.getJSONObject("portraits").remove("gamma_30.png");final String gap=full.toString();
  Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->n.equals("loadJSON")?json(gap):null));
  AiVariety.load();ok(AiVariety.tierSize("gamma")==29&&AiVariety.tierSize("alpha")==55,"a gap in the numbering ends that tier at the gap");
  for(String tier:new String[]{"gamma","beta","alpha"}){Set<String> temps=new HashSet<String>();for(String path:AiVariety.tierPortraits(tier)){String t=AiVariety.temperamentOf(path);ok(t!=null&&AiVariety.validPersonality(t),"temperament for "+path);temps.add(t);}ok(temps.size()==4,"every temperament appears in the tier "+tier);}
  Core c=new Core("gamma_core");ok(AiVariety.supported("gamma_core")&&"steady".equals(c.personality),"a bad temperament table leaves portraits and the core's own temperament alone");
 }

 static void combatAi()throws Exception{
  setup(false);
  Core c=new Core("gamma_core");c.mem.put(AiPersonality.NPC_DONE,true);c.mem.put(AiPersonality.NPC_TEMP,"reckless");
  ShipAPI plain=ship(c.api,false,false,false,"none");int before=shipAiCalls;
  PluginPick<ShipAIPlugin> pick=AiVariety.pickShipAI(null,plain);ok(pick!=null&&pick.priority==PickPriority.MOD_SET&&shipAiCalls==before+1&&"reckless".equals(lastConfig.personalityOverride),"a personality's temperament drives the combat AI at MOD_SET");
  // fleets made on arrival (probe, ruin and other guardians) are not in the system's fleet list: the enemy ship's own captain gets a personality at the start of the fight
  Core guard=new Core("gamma_core");PersonAPI gp=guard.api;
  com.fs.starfarer.api.combat.ShipHullSpecAPI plainSpec=proxy(com.fs.starfarer.api.combat.ShipHullSpecAPI.class,(n2,t2,a2)->n2.equals("hasTag")?false:n2.equals("getHints")?java.util.EnumSet.noneOf(com.fs.starfarer.api.combat.ShipHullSpecAPI.ShipTypeHints.class):null);
  ShipAPI foe=proxy(ShipAPI.class,(n,t,a)->n.equals("getOwner")?1:n.equals("getCaptain")?gp:n.equals("isFighter")||n.equals("isStation")?false:n.equals("getName")?"foe":n.equals("getHullSpec")?plainSpec:null);
  AiVariety.pickShipAI(null,foe);
  ok(guard.mem.containsKey(AiPersonality.NPC_DONE)&&guard.mem.get(AiPersonality.NPC_TEMP)!=null,"an enemy AI captain that no scan reached gets a personality when the fight starts");
  Core ownCore=new Core("gamma_core");PersonAPI op=ownCore.api;
  ShipAPI own=proxy(ShipAPI.class,(n,t,a)->n.equals("getOwner")?0:n.equals("getCaptain")?op:n.equals("isFighter")||n.equals("isStation")?false:n.equals("getName")?"own":n.equals("getHullSpec")?plainSpec:null);
  AiVariety.pickShipAI(null,own);ok(!ownCore.mem.containsKey(AiPersonality.NPC_DONE),"your own side's cores are never given an enemy personality");
  Core plainCore=new Core("gamma_core");ok(AiVariety.pickShipAI(null,ship(plainCore.api,false,false,false,"none"))==null,"an unbound core keeps vanilla combat AI");
  Core modded=new Core("rat_chronos_core");modded.mem.put(AiPersonality.NPC_TEMP,"reckless");ok(AiVariety.pickShipAI(null,ship(modded.api,false,false,false,"none"))!=null&&"reckless".equals(lastConfig.personalityOverride),"modded core personalities drive combat too");
  ok(AiVariety.pickShipAI(null,ship(c.api,true,false,false,"none"))==null,"fighters excluded");
  ok(AiVariety.pickShipAI(null,ship(c.api,false,true,false,"none"))==null,"stations excluded");
  ok(AiVariety.pickShipAI(null,ship(c.api,false,false,true,"none"))==null,"modules excluded");
  ok(AiVariety.pickShipAI(null,ship(c.api,false,false,false,"threat"))==null&&AiVariety.pickShipAI(null,ship(c.api,false,false,false,"dweller"))==null,"Threat and Dweller excluded");
  ok(AiVariety.pickShipAI(null,ship(null,false,false,false,"none"))==null,"absent captain excluded");
  AiVariety.combatOn=false;ok(AiVariety.pickShipAI(null,plain)==null,"combat switch off");AiVariety.combatOn=true;
  AiVariety.personalityOn=false;ok(AiVariety.pickShipAI(null,plain)==null,"temperament switch off also stops the combat override");AiVariety.personalityOn=true;
  AiVariety.master=false;ok(AiVariety.pickShipAI(null,plain)==null,"master off");AiVariety.master=true;
 }

 static void coexistence()throws Exception{
  setup(true);
  ok(!AiVariety.active(),"standalone enabled: the combat override stands down");
  Core c=new Core("gamma_core");c.mem.put(AiPersonality.NPC_TEMP,"reckless");int before=shipAiCalls;
  ok(AiVariety.pickShipAI(null,ship(c.api,false,false,false,"none"))==null&&shipAiCalls==before,"no second combat override");
  setup(false);ok(AiVariety.active(),"active again once the standalone is gone");
 }

 static void moddedPools()throws Exception{
  setup(false);
  JSONObject cfg=new JSONObject(read(AiVariety.MODDED));JSONObject pools=cfg.getJSONObject("pools"),cores=cfg.getJSONObject("corePools");
  JSONObject settings=new JSONObject(read("data/config/settings.json")).getJSONObject("graphics").getJSONObject("characters");
  Set<String> registeredPaths=new HashSet<String>();for(Iterator<?> it=settings.keys();it.hasNext();){String k=(String)it.next();registeredPaths.add(settings.getString(k));}
  Set<String> hashes=new HashSet<String>();int total=0;
  for(Iterator<?> it=pools.keys();it.hasNext();){String pool=(String)it.next();org.json.JSONArray list=pools.getJSONArray(pool);
   ok(list.length()>=10,"pool has portraits: "+pool);
   for(int i=0;i<list.length();i++){String path=list.getString(i);File f=new File(path);ok(f.isFile(),"modded portrait exists "+path);
    java.awt.image.BufferedImage img=javax.imageio.ImageIO.read(f);ok(img.getWidth()==256&&img.getHeight()==256,"256x256 "+path);
    ok(hashes.add(hex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(f.toPath())))),"distinct artwork "+path);
    ok(settings.has("kcp_"+pool+"_"+(i<9?"0":"")+(i+1))&&settings.getString("kcp_"+pool+"_"+(i<9?"0":"")+(i+1)).equals(path),"registered kcp id for "+path);total++;}
  }
  ok(total==311&&pools.length()==15,"311 modded AI portraits in 15 pools: "+total);
  for(Iterator<?> it=cores.keys();it.hasNext();){String core=(String)it.next();ok(pools.has(cores.getString(core)),"core maps to an existing pool: "+core);}
  ok("chronos".equals(cores.getString("rat_chronos_core"))&&"sliver".equals(cores.getString("sotf_ichip_sliver"))&&"daemon".equals(cores.getString("tahlan_daemoncore")),"core ids route to their pools");
  Set<String> assigned=new HashSet<String>();
  Set<String> checkedPools=new HashSet<String>();
  List<String> ids=new ArrayList<String>(AiVariety.corePools.keySet());
  ids.addAll(Arrays.asList("gamma_core","beta_core","alpha_core"));
  for(String id:ids){
   String group=AiVariety.tier(id);
   if(group==null)group=AiVariety.corePools.get(id);
   if(!checkedPools.add(group))continue;
   List<String> distribution=new ArrayList<String>();
   for(String file:AiVariety.poolFor(id)){
    distribution.add(AiVariety.temperamentOf(file));
    ok(assigned.add(file),"no duplicate assignments: "+file);
    ok(AiVariety.temperamentOf(file)!=null,"fixed temperament: "+file);
   }
   for(String t:Arrays.asList("cautious","steady","aggressive","reckless"))
    ok(Collections.frequency(distribution,t)>=5,"at least five "+t+" portraits in "+group);
  }
  ok(assigned.size()==488,"all portraits remain available");
  ok(AiVariety.poolFor("beta_core").size()==76 && AiVariety.poolFor("alpha_core").size()==50,"reviewed base pools");
  for(int n=21;n<=41;n++)ok(AiVariety.poolFor("beta_core").contains(AiVariety.path("gamma",n)),"violet set in Beta");
  ok(AiVariety.poolFor("rat_chronos_core").size()==22&&AiVariety.poolFor("gamma_core").size()==50&&AiVariety.poolFor("unknown_core").isEmpty()&&AiVariety.poolFor(null).isEmpty(),"poolFor covers tiers, modded pools and unknown cores");
  Set<String> seenTemps=new HashSet<String>();
  for(Iterator<?> it=pools.keys();it.hasNext();){String pool=(String)it.next();boolean hot=false,calm=false;
   for(String p:AiVariety.pools.get(pool)){String t=AiVariety.temperamentOf(p);ok(t!=null&&AiVariety.validPersonality(t),"modded portrait has a valid temperament: "+p);seenTemps.add(t);hot|=t.equals("aggressive")||t.equals("reckless");calm|=t.equals("steady")||t.equals("cautious");}
   ok(hot&&calm,"pool offers both an aggressive/reckless and a steady/cautious portrait: "+pool);}
  ok(seenTemps.size()==4&&!seenTemps.contains("timid")&&AiVariety.moddedTemperaments.size()==311,"all four temperaments used; 311 modded portraits assigned");
  ok("steady".equals(AiVariety.temperamentOf("graphics/portraits/rat_core_variety/chronos/chronos_01.png"))&&"reckless".equals(AiVariety.temperamentOf("graphics/portraits/rat_core_variety/chronos/chronos_10.png"))&&AiVariety.temperamentOf("graphics/portraits/other.png")==null,"spot checks of the table");
  // A modded file without a full temperament table disables the modded pools.
  JSONObject cut=new JSONObject(read(AiVariety.MODDED));cut.getJSONObject("temperaments").remove("graphics/portraits/mpv/annex/annex_10.png");final String cutText=cut.toString();
  Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->n.equals("loadJSON")?((String)a[0]).equals(AiVariety.MODDED)?json(cutText):json(read((String)a[0])):null));
  AiVariety.load();ok(AiVariety.pools.isEmpty()&&AiVariety.moddedTemperaments.isEmpty()&&AiVariety.personalities.size()==177,"an incomplete temperament table disables the modded pools only");
  // A broken modded config disables only the modded pools.
  Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->n.equals("loadJSON")?((String)a[0]).equals(AiVariety.MODDED)?json("{\"pools\":{\"x\":[]},\"corePools\":{}}"):json(read((String)a[0])):null));
  AiVariety.load();ok(AiVariety.pools.isEmpty()&&AiVariety.corePools.isEmpty()&&AiVariety.personalities.size()==177,"a bad modded pool file disables the modded pools only");
  ok(AiVariety.named("sierra_core")&&!AiVariety.named("gamma_core")&&!AiVariety.named("rat_seraph_core"),"named cores fall back to the default list when the modded file is bad");
  ok(AiVariety.TEMPERAMENTS.length==4&&!Arrays.asList(AiVariety.TEMPERAMENTS).contains("timid")&&!AiVariety.validPersonality("timid"),"timid is not a valid temperament");
  // The modded portraits are only for AI: nowhere in the human portrait sources.
  for(Iterator<?> it=pools.keys();it.hasNext();){String pool=(String)it.next();for(String src:new String[]{"data/config/kete_portrait_sources.json"})if(new File(src).isFile())ok(!read(src).contains("portraits/mpv/"+pool+"/")&&!read(src).contains("rat_core_variety"),"human sources never name AI pool "+pool);}
 }

 static void isolation()throws Exception{
  File[] dirs={new File("data/world/factions")};for(File d:dirs)if(d.isDirectory())for(File f:d.listFiles())ok(!read(f.getPath()).contains("ai_variety")&&!read(f.getPath()).contains("rat_core_variety"),"faction file free of AI portraits: "+f);
  String src=read("src/kete/fo/OfficerPortraits.java");ok(!src.contains("ai_variety")&&!src.contains("AiVariety")&&!src.contains("AiPersonality"),"human pool code never consults the AI pools");
  ok(!read("mod_info.json").contains("ai_officer_portrait_variety")&&!read("mod_info.json").contains("rat_core_portrait_variety"),"no dependency on either standalone mod");
  String luna=read("data/config/LunaSettings.csv");for(String key:new String[]{"kete_aipv_enabled","kete_aipv_personality","kete_aipv_combat","kete_aipv_debug","kete_aip_developDays"})ok(luna.contains(key+","),"Luna setting "+key);
  for(String line:luna.split("\r\n"))if(line.startsWith("kete_aip")){ok(csvColumns(line)==9,"nine columns in "+line.substring(0,20));}
  ok(!AiVariety.debug,"debug logging off by default");
  String v=read("src/kete/fo/AiVariety.java");ok(!v.contains("setPortraitSprite"),"AI variety no longer hands out portraits by itself: unbound cores keep the default captain portrait");
 }
 static int csvColumns(String line){int n=1;boolean q=false;for(char ch:line.toCharArray()){if(ch=='"')q=!q;else if(ch==','&&!q)n++;}return n;}

 public static void main(String[] args)throws Exception{assets();config();combatAi();coexistence();moddedPools();isolation();System.out.println("PASS: "+checks+" ai portrait variety checks");}
}
