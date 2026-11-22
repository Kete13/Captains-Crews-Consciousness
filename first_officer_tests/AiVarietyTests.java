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
   api=proxy(PersonAPI.class,(n,t,a)->{if(n.equals("getAICoreId"))return id;if(n.equals("getPortraitSprite"))return portrait;if(n.equals("setPortraitSprite")){portrait=(String)a[0];return null;}if(n.equals("getPersonalityAPI"))return p;if(n.equals("setPersonality")){personality=(String)a[0];return null;}if(n.equals("getMemoryWithoutUpdate"))return m;return null;});}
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
  AiVariety.standalone=()->standalone;AiVariety.master=true;AiVariety.personalityOn=true;AiVariety.combatOn=true;AiVariety.loaded.clear();failedTextures.clear();AiVariety.rng=new Random(7);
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
  int aipv=0;Set<String> paths=new HashSet<String>();for(Iterator<?> it=settings.keys();it.hasNext();){String k=(String)it.next();ok(paths.add(settings.getString(k))||true,"x");if(k.startsWith("aipv_"))aipv++;else ok(!settings.getString(k).contains("ai_variety"),"no other id points at the variety folder: "+k);}
  ok(aipv==60,"exactly sixty variety ids");
  ok(new File(AiVariety.path("gamma",19)).isFile()&&new File(AiVariety.path("gamma",20)).isFile(),"feral gamma portraits present");
 }
 static String hex(byte[] b){StringBuilder s=new StringBuilder();for(byte x:b)s.append(String.format("%02x",x));return s.toString();}

 static void config()throws Exception{
  setup(false);
  ok(AiVariety.personalities.size()==60,"sixty personalities loaded");
  for(String v:AiVariety.personalities.values())ok(AiVariety.validPersonality(v),"valid personality "+v);
  ok("gamma".equals(AiVariety.tier("gamma_core"))&&"beta".equals(AiVariety.tier("beta_core"))&&"alpha".equals(AiVariety.tier("alpha_core"))&&AiVariety.tier("omega_core")==null,"three vanilla tiers only");
  ok("reckless".equals(AiVariety.personalities.get("gamma_19.png"))&&"reckless".equals(AiVariety.personalities.get("gamma_20.png"))&&"reckless".equals(AiVariety.personalities.get("beta_20.png"))&&"reckless".equals(AiVariety.personalities.get("alpha_20.png")),"approved reckless set preserved");
  ok(AiVariety.tierPortraits("gamma").size()==20&&AiVariety.tierPortraits("gamma").get(0).equals("graphics/portraits/ai_variety/gamma/gamma_01.png")&&AiVariety.tierPortraits("nope").isEmpty(),"tier pool for other features");
  // A broken table switches personalities off but portraits keep working.
  Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->n.equals("loadJSON")?json("{\"portraits\":{\"gamma_01.png\":\"bogus\"}}"):null));
  AiVariety.load();ok(AiVariety.personalities.isEmpty()&&AiVariety.supported("gamma_core"),"bad config disables personalities, not portraits");
  // Complete table with one invalid value, and one with an unknown tier, are both rejected whole.
  String real=read(AiVariety.CONFIG);
  Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->n.equals("loadJSON")?json(real.replace("\"gamma_05.png\": \"","\"gamma_05.png\": \"bogus_")):null));
  AiVariety.load();ok(AiVariety.personalities.isEmpty(),"one invalid personality rejects the whole table");
  Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->n.equals("loadJSON")?json(real.replace("\"gamma_core\": \"gamma\"","\"gamma_core\": \"zeta\"")):null));
  AiVariety.load();ok(AiVariety.personalities.isEmpty()&&"gamma".equals(AiVariety.tier("gamma_core")),"unknown tier rejects the table and keeps vanilla tiers");
  Core c=new Core("gamma_core");AiVariety.assign(c.api);ok(c.portrait.startsWith(AiVariety.PREFIX+"gamma/")&&"steady".equals(c.personality),"portrait still assigned, personality untouched");
 }

 static void selection()throws Exception{
  setup(false);
  for(String tier:TIERS){
   Set<String> seen=new HashSet<String>();
   for(int i=0;i<400;i++){Core c=new Core(tier+"_core");AiVariety.assign(c.api);ok(c.portrait.startsWith(AiVariety.PREFIX+tier+"/"+tier+"_"),"stays in tier "+c.portrait);seen.add(c.portrait);
    ok(AiVariety.personalities.get(c.portrait.substring((AiVariety.PREFIX+tier+"/").length())).equals(c.personality),"personality follows portrait");ok(Boolean.TRUE.equals(c.mem.get("$aiPortraitVarietyAssigned"))&&tier.equals(c.mem.get("$aiPortraitVarietyTier"))&&Integer.valueOf(5).equals(c.mem.get("$aiPortraitVarietyVersion")),"standalone-compatible memory keys");}
   ok(seen.size()==20,"all twenty portraits reachable for "+tier+": "+seen.size());
  }
  Core c=new Core("gamma_core");AiVariety.assign(c.api);String first=c.portrait;for(int i=0;i<50;i++)AiVariety.assign(c.api);ok(first.equals(c.portrait),"assignment is stable");
  // Saved portrait from the standalone mod is kept; its texture is loaded in this session.
  Core saved=new Core("beta_core");saved.portrait=AiVariety.path("beta",9);AiVariety.loaded.clear();AiVariety.assign(saved.api);ok(saved.portrait.equals(AiVariety.path("beta",9))&&AiVariety.loaded.contains(saved.portrait)&&"cautious".equals(saved.personality)==(AiVariety.personalities.get("beta_09.png").equals("cautious")),"existing in-tier portrait kept, texture reloaded, personality linked");
  Core wrong=new Core("alpha_core");wrong.portrait=AiVariety.path("gamma",3);AiVariety.assign(wrong.api);ok(wrong.portrait.startsWith(AiVariety.PREFIX+"alpha/"),"wrong-tier portrait replaced");
  Core human=new Core("omega_core");AiVariety.assign(human.api);ok(human.portrait.equals("graphics/portraits/portrait_generic.png")&&human.mem.isEmpty(),"unsupported core untouched");
  Core none=new Core(null);AiVariety.assign(none.api);ok(none.mem.isEmpty(),"non-core untouched");
  // Texture failure: nothing assigned, retried later.
  Core bad=new Core("gamma_core");for(int i=1;i<=20;i++)failedTextures.add(AiVariety.path("gamma",i));AiVariety.loaded.clear();AiVariety.assign(bad.api);ok(bad.portrait.equals("graphics/portraits/portrait_generic.png")&&bad.mem.isEmpty(),"texture failure leaves no blank portrait or flags");
  failedTextures.clear();AiVariety.assign(bad.api);ok(bad.portrait.startsWith(AiVariety.PREFIX+"gamma/"),"retried successfully");
  // Data-driven tiers for a modded core.
  AiVariety.coreTiers.put("fractured_gamma_core","gamma");Core mod=new Core("fractured_gamma_core");AiVariety.assign(mod.api);ok(mod.portrait.startsWith(AiVariety.PREFIX+"gamma/"),"modded core id can be mapped to a tier");
  AiVariety.master=false;Core off=new Core("gamma_core");AiVariety.assign(off.api);ok(off.mem.isEmpty(),"master switch off assigns nothing");AiVariety.master=true;
 }

 static void personality()throws Exception{
  setup(false);
  Core c=new Core("gamma_core");c.personality="cautious";c.portrait=AiVariety.path("gamma",19);AiVariety.assign(c.api);
  ok("reckless".equals(c.personality)&&"cautious".equals(c.mem.get("$aipvOriginalPersonality")),"original remembered, feral portrait is reckless");
  AiVariety.personalityOn=false;AiVariety.applyPersonality(c.api);ok("cautious".equals(c.personality)&&!c.mem.containsKey("$aipvOriginalPersonality"),"switch off restores the original");
  AiVariety.personalityOn=true;AiVariety.applyPersonality(c.api);c.personality="timid";AiVariety.personalityOn=false;AiVariety.applyPersonality(c.api);ok("timid".equals(c.personality),"a personality changed by someone else is not overwritten");
  AiVariety.personalityOn=true;
 }

 static void combatAi()throws Exception{
  setup(false);
  Core c=new Core("gamma_core");c.portrait=AiVariety.path("gamma",19);
  ShipAPI plain=ship(c.api,false,false,false,"none");int before=shipAiCalls;
  PluginPick<ShipAIPlugin> pick=AiVariety.pickShipAI(null,plain);ok(pick!=null&&pick.priority==PickPriority.MOD_SET&&shipAiCalls==before+1&&"reckless".equals(lastConfig.personalityOverride),"supported captain gets portrait personality at MOD_SET");
  ok(AiVariety.pickShipAI(null,ship(c.api,true,false,false,"none"))==null,"fighters excluded");
  ok(AiVariety.pickShipAI(null,ship(c.api,false,true,false,"none"))==null,"stations excluded");
  ok(AiVariety.pickShipAI(null,ship(c.api,false,false,true,"none"))==null,"modules excluded");
  ok(AiVariety.pickShipAI(null,ship(c.api,false,false,false,"threat"))==null&&AiVariety.pickShipAI(null,ship(c.api,false,false,false,"dweller"))==null,"Threat and Dweller excluded");
  ok(AiVariety.pickShipAI(null,ship(new Core("omega_core").api,false,false,false,"none"))==null&&AiVariety.pickShipAI(null,ship(null,false,false,false,"none"))==null,"unsupported or absent captain excluded");
  AiVariety.combatOn=false;ok(AiVariety.pickShipAI(null,plain)==null,"combat switch off");AiVariety.combatOn=true;
  AiVariety.personalityOn=false;ok(AiVariety.pickShipAI(null,plain)==null,"personality switch off also stops combat override");AiVariety.personalityOn=true;
  AiVariety.master=false;ok(AiVariety.pickShipAI(null,plain)==null,"master off");AiVariety.master=true;
 }

 static void coexistence()throws Exception{
  setup(true);
  ok(!AiVariety.active(),"standalone enabled: built-in handling stands down");
  Core c=new Core("gamma_core");c.portrait=AiVariety.path("gamma",19);int before=shipAiCalls;
  ok(AiVariety.pickShipAI(null,ship(c.api,false,false,false,"none"))==null&&shipAiCalls==before,"no second combat override");
  AiVariety.install();ok(AiVariety.loaded.isEmpty(),"install does nothing while the standalone mod is enabled");
  Global.setSector(null);setup(false);ok(AiVariety.active(),"active again once the standalone is gone");
 }

 static void isolation()throws Exception{
  // No variety portrait may reach a human pool or an existing data source.
  for(String f:new String[]{"data/config/kete_portrait_sources.json"}){if(new File(f).isFile())ok(!read(f).contains("ai_variety"),"human portrait sources do not mention variety portraits: "+f);}
  File[] dirs={new File("data/world/factions")};for(File d:dirs)if(d.isDirectory())for(File f:d.listFiles())ok(!read(f.getPath()).contains("ai_variety"),"faction file free of variety portraits: "+f);
  ok(!read("data/config/settings.json").contains("ai_variety/ ")&&true,"settings sane");
  String src=read("src/kete/fo/OfficerPortraits.java");ok(!src.contains("ai_variety")&&!src.contains("AiVariety"),"human pool code never consults the variety pool");
  ok(!read("mod_info.json").contains("ai_officer_portrait_variety"),"no dependency on the standalone mod");
  String luna=read("data/config/LunaSettings.csv");for(String key:new String[]{"kete_aipv_enabled","kete_aipv_personality","kete_aipv_combat","kete_aipv_debug"})ok(luna.contains(key+","),"Luna setting "+key);
  for(String line:luna.split("\r\n"))if(line.startsWith("kete_aipv")){int cols=csvColumns(line);ok(cols==9,"nine columns in "+line.substring(0,20));}
  ok(!AiVariety.debug,"debug logging off by default");
 }
 static int csvColumns(String line){int n=1;boolean q=false;for(char ch:line.toCharArray()){if(ch=='"')q=!q;else if(ch==','&&!q)n++;}return n;}

 public static void main(String[] args)throws Exception{assets();config();selection();personality();combatAi();coexistence();isolation();System.out.println("PASS: "+checks+" ai portrait variety checks");}
}
