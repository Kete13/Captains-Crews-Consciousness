package kete.fo;

import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.PluginPick;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CampaignPlugin.PickPriority;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.combat.ShipAIConfig;
import com.fs.starfarer.api.combat.ShipAIPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import java.util.*;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * AI portrait pools and personality temperaments (issue #49, reworked for #62).
 *
 * <p>The approved Gamma/Beta/Alpha portraits and their fixed temperaments (the AI Officer Portrait Variety pack) and the modded
 * AI core pools (Chronos, Cosmos, Seraph, Primordial, Neuro, Exo, Daemon, Archdaemon, Zea cores, Sliver, Echo, Annex, from the
 * Modded Portrait Variety pack) live here. Cores no longer receive a portrait on arrival: an unbound core keeps the default
 * captain portrait. Portraits are only worn by personalities (see {@link AiPersonality}); enemy AI captains get one on sight.
 *
 * <p>Portrait paths and sprite ids match the standalone packs, so installing one beside Notable Crews is harmless. If the
 * standalone AI Officer Portrait Variety mod is enabled, the combat override stands down so it is never applied twice.
 */
public final class AiVariety {
 private AiVariety(){}
 public static final String STANDALONE="ai_officer_portrait_variety",MOD="legendary_hero_hulls";
 public static final String PREFIX="graphics/portraits/ai_variety/",CONFIG="data/config/kete_ai_portrait_personalities.json",MODDED="data/config/kete_ai_core_portraits.json";
 public static final String[] TIERS={"gamma","beta","alpha"};
 public static final String[] TEMPERAMENTS={"cautious","steady","aggressive","reckless"};
 /** Timid was removed: older saves and tables that still say timid read as cautious. */
 public static String normalise(String temperament){return "timid".equals(temperament)?"cautious":temperament;}
 /** The original pack had this many portraits per tier; later additions continue the numbering, so a tier may hold more. */
 public static final int PER_TIER=20;

 // ---- state (reset on every load) ---------------------------------------------------------------
 static final Map<String,String> personalities=new HashMap<String,String>();
 static final Map<String,String> coreTiers=new LinkedHashMap<String,String>();
 static final Map<String,String> corePools=new LinkedHashMap<String,String>();
 static final Map<String,List<String>> pools=new LinkedHashMap<String,List<String>>();
 static final Map<String,String> moddedTemperaments=new HashMap<String,String>();
 static final Map<String,Integer> tierSizes=new HashMap<String,Integer>();
 static final Set<String> namedIds=new HashSet<String>(),namedTokens=new HashSet<String>(),namedNames=new HashSet<String>();
 static final Set<String> loaded=new HashSet<String>();
 static boolean master=true,personalityOn=true,combatOn=true,debug=false;
 static boolean standaloneReported;
 /** Replaceable in tests. */
 static java.util.function.Predicate<String> textureLoader=new java.util.function.Predicate<String>(){public boolean test(String path){try{Global.getSettings().loadTexture(path);return true;}catch(Exception ex){Global.getLogger(AiVariety.class).error("[AIPortraitTexture] Could not load "+path,ex);return false;}}};
 static java.util.function.Supplier<Boolean> standalone=new java.util.function.Supplier<Boolean>(){public Boolean get(){try{return Global.getSettings().getModManager().isModEnabled(STANDALONE);}catch(Throwable t){return false;}}};

 // ---- configuration -----------------------------------------------------------------------------
 static void defaults(){personalities.clear();coreTiers.clear();corePools.clear();pools.clear();moddedTemperaments.clear();tierSizes.clear();namedIds.clear();namedTokens.clear();namedNames.clear();namedTokens.add("sierra");namedNames.add("sierra");namedNames.add("seraph");namedNames.add("sierra-nought-bravo");namedNames.add("ardent-annex-seraph");coreTiers.put("gamma_core","gamma");coreTiers.put("beta_core","beta");coreTiers.put("alpha_core","alpha");}
 /**
  * Reads the temperament table, tier map and the modded pools. A bad temperament table disables temperaments only; a bad modded
  * pool file disables only the modded pools. Portraits and everything else keep working.
  */
 public static void load(){
  defaults();
  try{
   JSONObject config=Global.getSettings().loadJSON(CONFIG,MOD);
   JSONObject portraits=config.getJSONObject("portraits");
   Map<String,String> read=new HashMap<String,String>();
   for(Iterator<?> keys=portraits.keys();keys.hasNext();){String key=(String)keys.next();String value=portraits.getString(key);if(!validPersonality(value))throw new IllegalArgumentException("Invalid personality: "+value);read.put(key,value);}
   for(String tier:TIERS)for(int i=1;i<=PER_TIER;i++)if(!read.containsKey(fileName(tier,i)))throw new IllegalArgumentException("Missing portrait personality: "+tier+" "+i);
   JSONObject tiers=config.optJSONObject("coreTiers");
   Map<String,String> readTiers=new LinkedHashMap<String,String>();
   if(tiers!=null)for(Iterator<?> keys=tiers.keys();keys.hasNext();){String core=(String)keys.next();String tier=tiers.getString(core);if(!Arrays.asList(TIERS).contains(tier))throw new IllegalArgumentException("Unknown portrait tier: "+tier);readTiers.put(core,tier);}
   Map<String,Integer> sizes=new HashMap<String,Integer>();
   for(String tier:TIERS){int n=PER_TIER;while(read.containsKey(fileName(tier,n+1)))n++;sizes.put(tier,n);}
   personalities.putAll(read);coreTiers.putAll(readTiers);tierSizes.putAll(sizes);
  }catch(Exception ex){
   personalities.clear();coreTiers.clear();tierSizes.clear();coreTiers.put("gamma_core","gamma");coreTiers.put("beta_core","beta");coreTiers.put("alpha_core","alpha");
   Global.getLogger(AiVariety.class).error("AI portrait temperaments disabled: invalid config",ex);
  }
  try{
   JSONObject config=Global.getSettings().loadJSON(MODDED,MOD);
   JSONObject p=config.getJSONObject("pools");Map<String,List<String>> readPools=new LinkedHashMap<String,List<String>>();
   for(Iterator<?> keys=p.keys();keys.hasNext();){String pool=(String)keys.next();JSONArray list=p.getJSONArray(pool);List<String> paths=new ArrayList<String>();for(int i=0;i<list.length();i++)paths.add(list.getString(i));if(paths.isEmpty())throw new IllegalArgumentException("Empty pool: "+pool);readPools.put(pool,paths);}
   JSONObject c=config.getJSONObject("corePools");Map<String,String> readCores=new LinkedHashMap<String,String>();
   for(Iterator<?> keys=c.keys();keys.hasNext();){String core=(String)keys.next();String pool=c.getString(core);if(!readPools.containsKey(pool))throw new IllegalArgumentException("Unknown pool: "+pool);readCores.put(core,pool);}
   JSONObject t=config.getJSONObject("temperaments");Map<String,String> readTemps=new HashMap<String,String>();
   for(Iterator<?> keys=t.keys();keys.hasNext();){String path=(String)keys.next();String value=t.getString(path);if(!validPersonality(value))throw new IllegalArgumentException("Invalid personality: "+value);readTemps.put(path,value);}
   for(List<String> list:readPools.values())for(String path:list)if(!readTemps.containsKey(path))throw new IllegalArgumentException("Missing temperament: "+path);
   pools.putAll(readPools);corePools.putAll(readCores);moddedTemperaments.putAll(readTemps);
  }catch(Exception ex){pools.clear();corePools.clear();moddedTemperaments.clear();Global.getLogger(AiVariety.class).error("Modded AI core portraits disabled: invalid config",ex);}
  try{
   JSONObject config=Global.getSettings().loadJSON(MODDED,MOD);
   Set<String> ids=new HashSet<String>(),tokens=new HashSet<String>(),names=new HashSet<String>();
   JSONArray a=config.optJSONArray("namedCoreIds");if(a!=null)for(int i=0;i<a.length();i++)ids.add(a.getString(i));
   JSONArray b=config.optJSONArray("namedCoreTokens");if(b!=null)for(int i=0;i<b.length();i++)tokens.add(b.getString(i).toLowerCase());
   JSONArray n=config.optJSONArray("namedCoreNames");if(n!=null)for(int i=0;i<n.length();i++)names.add(n.getString(i).toLowerCase());
   if(b!=null||a!=null||n!=null){namedIds.clear();namedTokens.clear();namedNames.clear();namedIds.addAll(ids);namedTokens.addAll(tokens);namedNames.addAll(names);}
  }catch(Exception ex){Global.getLogger(AiVariety.class).error("Named AI cores list unreadable, using the default (Sierra, Seraph)",ex);}
  readSettings();
 }
 static void readSettings(){master=flag("kete_aipv_enabled",true);personalityOn=flag("kete_aipv_personality",true);combatOn=flag("kete_aipv_combat",true);debug=flag("kete_aipv_debug",false);}
 static boolean flag(String key,boolean fallback){try{Boolean v=lunalib.lunaSettings.LunaSettings.getBoolean(MOD,key);if(v!=null)return v;}catch(Throwable ignored){}return fallback;}
 static boolean validPersonality(String id){for(String t:TEMPERAMENTS)if(t.equals(id))return true;return false;}

 public static String fileName(String tier,int index){return tier+"_"+(index<10?"0":"")+index+".png";}
 public static String path(String tier,int index){return PREFIX+tier+"/"+fileName(tier,index);}
 /** Size of a tier: the original 20 plus every contiguous addition listed in the temperament table. */
 public static int tierSize(String tier){Integer n=tierSizes.get(tier);return n==null?PER_TIER:n;}
 /** Every portrait path of a vanilla tier, in order. */
 public static List<String> tierPortraits(String tier){List<String> out=new ArrayList<String>();if(Arrays.asList(TIERS).contains(tier))for(int i=1;i<=tierSize(tier);i++)out.add(path(tier,i));return out;}
 public static String tier(String coreId){return coreId==null?null:coreTiers.get(coreId);}
 /**
  * Named characters (for example Sierra and Seraph) are people in their own right: they keep their own name, portrait and
  * temperament and never develop a personality. Subroutines are unaffected. Matched by core id or by a token inside the id.
  */
 public static boolean named(String coreId){
  if(coreId==null)return false;String id=coreId.toLowerCase();
  if(namedIds.contains(coreId))return true;
  for(String token:namedTokens)if(!token.isEmpty()&&id.contains(token))return true;
  return false;
 }
 /** As {@link #named(String)}, and also true when the captain is called exactly one of the configured names (Seraph, Sierra). */
 public static boolean named(PersonAPI person){
  if(person==null)return false;if(named(person.getAICoreId()))return true;
  String name=person.getNameString();return name!=null&&namedNames.contains(name.trim().toLowerCase());
 }
 public static boolean supported(String coreId){return tier(coreId)!=null;}
 /** Apply art-direction changes only to new draws. Keep the original file IDs for
  * saved captains, matrix drops, temperament lookups and livery unlocks. */
 public static List<String> poolFor(String coreId){
  String key=tier(coreId);
  if(key==null && coreId!=null)key=corePools.get(coreId);
  List<String> result=sourcePortraits(key);
  if(result.isEmpty())return result;
  movePortraits(result,key,"gamma","beta","graphics/portraits/ai_variety/gamma/gamma_",9,13,15,21,22,23,24,25,26,27,28,29,30,31,32,33,34,35,36,37,38,39,40,41);
  movePortraits(result,key,"beta","gamma","graphics/portraits/ai_variety/beta/beta_",2,9,10,11,14,15,20,33,34,35);
  movePortraits(result,key,"beta","alpha","graphics/portraits/ai_variety/beta/beta_",13,30);
  movePortraits(result,key,"beta","neuro","graphics/portraits/ai_variety/beta/beta_",18);
  movePortraits(result,key,"alpha","neuro","graphics/portraits/ai_variety/alpha/alpha_",2);
  movePortraits(result,key,"alpha","beta","graphics/portraits/ai_variety/alpha/alpha_",11,13,15);
  movePortraits(result,key,"alpha","seraph","graphics/portraits/ai_variety/alpha/alpha_",20);
  movePortraits(result,key,"alpha","gamma","graphics/portraits/ai_variety/alpha/alpha_",35,36,37);
  movePortraits(result,key,"chronos","exo","graphics/portraits/rat_core_variety/chronos/chronos_",5);
  movePortraits(result,key,"chronos","primordial","graphics/portraits/rat_core_variety/chronos/chronos_",10);
  movePortraits(result,key,"cosmos","exo","graphics/portraits/rat_core_variety/cosmos/cosmos_",5);
  movePortraits(result,key,"cosmos","chronos","graphics/portraits/rat_core_variety/cosmos/cosmos_",6);
  movePortraits(result,key,"neuro","gamma","graphics/portraits/rat_core_variety/neuro/neuro_",5);
  movePortraits(result,key,"neuro","chronos","graphics/portraits/rat_core_variety/neuro/neuro_",6);
  movePortraits(result,key,"neuro","alpha","graphics/portraits/rat_core_variety/neuro/neuro_",9);
  movePortraits(result,key,"exo","neuro","graphics/portraits/rat_core_variety/exo/exo_",6);
  return result;
 }

 private static List<String> sourcePortraits(String key){
  if(key==null)return new ArrayList<String>();
  if(Arrays.asList(TIERS).contains(key))return tierPortraits(key);
  List<String> source=pools.get(key);
  return source==null?new ArrayList<String>():new ArrayList<String>(source);
 }

 private static void movePortraits(List<String> result,String key,String from,String to,String prefix,int... ids){
  if(!key.equals(from) && !key.equals(to))return;
  // If a pool was disabled or removed, keep its counterparts intact.
  List<String> other=sourcePortraits(key.equals(from)?to:from);
  if(other.isEmpty())return;
  for(int id:ids){
   String file=prefix+(id<10?"0":"")+id+".png";
   if(key.equals(from))result.remove(file);
   else if(other.contains(file) && !result.contains(file))result.add(file);
  }
 }
 /** The fixed temperament of a tier or modded portrait, or null for any other portrait. */
 public static String temperamentOf(String portraitPath){
  if(portraitPath==null)return null;
  if(!portraitPath.startsWith(PREFIX))return moddedTemperaments.get(portraitPath);
  return personalities.get(portraitPath.substring(portraitPath.lastIndexOf('/')+1));
 }
 /** True when this class is running the combat override (not switched off, and the standalone mod is not already doing it). */
 public static boolean active(){return master&&!standalone.get();}

 // ---- textures ----------------------------------------------------------------------------------
 static boolean ensureTexture(String portrait){if(loaded.contains(portrait))return true;if(textureLoader.test(portrait)){loaded.add(portrait);return true;}return false;}
 /** Loads every portrait up front so no saved portrait can come back blank after loading a game. */
 static void preload(){
  for(String tier:TIERS)for(String path:tierPortraits(tier))ensureTexture(path);
  for(List<String> list:pools.values())for(String path:list)ensureTexture(path);
 }

 // ---- combat AI ---------------------------------------------------------------------------------
 /** Called from {@code HeroPlugin.pickShipAI}. Special ships (fighters, stations, modules, Threat, Dwellers) are left alone. */
 public static PluginPick<ShipAIPlugin> pickShipAI(FleetMemberAPI member,ShipAPI ship){
  giveEnemyPersonality(ship);
  if(!active()||!personalityOn||!combatOn||ship==null||ship.isFighter())return null;
  if(ship.isStation()||ship.getParentStation()!=null||ship.getHullSpec().hasTag("threat")||ship.getHullSpec().hasTag("dweller"))return null;
  PersonAPI captain=ship.getCaptain();
  String temperament=AiPersonality.temperamentOf(captain);if(temperament==null)return null;
  ShipAIConfig config=new ShipAIConfig(ship);config.personalityOverride=temperament;
  if(debug)Global.getLogger(AiVariety.class).info("[AIPortraitPersonality] "+ship.getName()+" | "+captain.getNameString()+" -> "+temperament);
  return new PluginPick<ShipAIPlugin>(Global.getSettings().createDefaultShipAI(ship,config),PickPriority.MOD_SET);
 }

 /**
  * Enemy ships in a fight get a personality for their AI captain if they have none yet. Guardian fleets of probes, ruins and other points
  * of interest are made when you arrive and never sit in the system's fleet list, so the once-a-second scan in {@link Updater} cannot see them.
  */
 static void giveEnemyPersonality(ShipAPI ship){
  try{
   if(!master||ship==null||ship.isFighter()||ship.getOwner()!=1)return;
   PersonAPI captain=ship.getCaptain();if(captain==null||!AiSub.eligibleCore(captain))return;
   AiPersonality.npc(captain);
  }catch(Throwable ex){if(!npcFailed){npcFailed=true;Global.getLogger(AiVariety.class).warn("Could not give an enemy AI captain a personality",ex);}}
 }

 // ---- hooks -------------------------------------------------------------------------------------
 /** Called from {@code HeroPlugin.onGameLoad}. */
 public static void install(){
  readSettings();
  loaded.clear();preload();
  if(Global.getSector()==null)return;
  Global.getSector().unregisterPlugin("kete_ai_portrait_variety");
  Global.getSector().removeTransientScriptsOfClass(Updater.class);Global.getSector().addTransientScript(new Updater());
  if(standalone.get()&&!standaloneReported){standaloneReported=true;Global.getLogger(AiVariety.class).info("[AIPortraitVariety] The standalone AI Officer Portrait Variety mod is enabled: its combat override is used. Disable it to use the personalities built into Notable Crews.");}
 }

 /** Gives enemy and other non-player AI captains in the current location a personality, once each. */
 static boolean npcFailed;
 public static class Updater implements EveryFrameScript {
  private float elapsed;
  public boolean isDone(){return false;}
  public boolean runWhilePaused(){return false;}
  public void advance(float amount){
 try{
   elapsed+=amount;if(elapsed<1f)return;elapsed=0f;
   if(!master||Global.getSector().getCurrentLocation()==null)return;
   CampaignFleetAPI player=Global.getSector().getPlayerFleet();
   for(CampaignFleetAPI fleet:Global.getSector().getCurrentLocation().getFleets()){
    if(fleet==player||fleet.getFleetData()==null)continue;
    for(FleetMemberAPI member:fleet.getFleetData().getMembersListCopy())try{AiPersonality.npc(member.getCaptain());}catch(RuntimeException ex){if(!npcFailed){npcFailed=true;Global.getLogger(AiVariety.class).warn("Could not give an enemy AI captain a personality",ex);}}
   }
  
 }catch(Throwable lhFail){Safe.fail("AiVariety.advance:192",lhFail);}
}
 }
}
