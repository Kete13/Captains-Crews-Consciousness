package kete.fo;

import com.fs.starfarer.api.BaseModPlugin;
import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.PluginPick;
import com.fs.starfarer.api.campaign.AICoreOfficerPlugin;
import com.fs.starfarer.api.campaign.BaseCampaignPlugin;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CampaignPlugin.PickPriority;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.combat.ShipAIConfig;
import com.fs.starfarer.api.combat.ShipAIPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.AICoreOfficerPluginImpl;
import com.fs.starfarer.api.ui.Alignment;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import java.util.*;
import org.json.JSONObject;

/**
 * AI Officer Portrait Variety, built into Notable Crews (issue #49).
 *
 * <p>Gamma, Beta and Alpha cores each draw a portrait from their own tier of 20; every portrait has a fixed personality, and
 * the combat AI can follow it. This is the standalone mod's behaviour, ported unchanged: the same portrait paths
 * ({@code graphics/portraits/ai_variety/<tier>/<tier>_NN.png}), the same sprite ids ({@code aipv_<tier>_NN}) and the same
 * memory keys, so officers saved with the standalone mod keep their portrait and personality with no migration.
 *
 * <p>If the standalone mod ({@value #STANDALONE}) is enabled alongside Notable Crews, this class does nothing at all and
 * leaves every hook to it, so the two can never double-process an officer.
 */
public final class AiVariety {
 private AiVariety(){}
 public static final String STANDALONE="ai_officer_portrait_variety",MOD="legendary_hero_hulls";
 public static final String PREFIX="graphics/portraits/ai_variety/",CONFIG="data/config/kete_ai_portrait_personalities.json",PLUGIN_ID="kete_ai_portrait_variety";
 public static final String[] TIERS={"gamma","beta","alpha"};
 public static final int PER_TIER=20;
 /** Same keys as the standalone mod, so saved officers carry over. */
 static final String MEMORY_KEY="$aiPortraitVarietyAssigned",VERSION_KEY="$aiPortraitVarietyVersion",TIER_KEY="$aiPortraitVarietyTier",ORIGINAL="$aipvOriginalPersonality",APPLIED="$aipvAppliedPersonality";

 // ---- state (reset on every load) ---------------------------------------------------------------
 static final Map<String,String> personalities=new HashMap<String,String>();
 static final Map<String,String> coreTiers=new LinkedHashMap<String,String>();
 static final Set<String> loaded=new HashSet<String>();
 static boolean master=true,personalityOn=true,combatOn=true,debug=false;
 static boolean standaloneReported;
 static Random rng=new Random();
 /** Replaceable in tests. */
 static java.util.function.Predicate<String> textureLoader=new java.util.function.Predicate<String>(){public boolean test(String path){try{Global.getSettings().loadTexture(path);return true;}catch(Exception ex){Global.getLogger(AiVariety.class).error("[AIPortraitTexture] Could not load "+path,ex);return false;}}};
 static java.util.function.Supplier<Boolean> standalone=new java.util.function.Supplier<Boolean>(){public Boolean get(){try{return Global.getSettings().getModManager().isModEnabled(STANDALONE);}catch(Throwable t){return false;}}};

 // ---- configuration -----------------------------------------------------------------------------
 /** Reads the personality table and tier map. A bad table disables personalities only; portraits still work. */
 public static void load(){
  personalities.clear();coreTiers.clear();coreTiers.put("gamma_core","gamma");coreTiers.put("beta_core","beta");coreTiers.put("alpha_core","alpha");
  try{
   JSONObject config=Global.getSettings().loadJSON(CONFIG,MOD);
   JSONObject portraits=config.getJSONObject("portraits");
   Map<String,String> read=new HashMap<String,String>();
   for(Iterator<?> keys=portraits.keys();keys.hasNext();){String key=(String)keys.next();String value=portraits.getString(key);if(!validPersonality(value))throw new IllegalArgumentException("Invalid personality: "+value);read.put(key,value);}
   for(String tier:TIERS)for(int i=1;i<=PER_TIER;i++)if(!read.containsKey(fileName(tier,i)))throw new IllegalArgumentException("Missing portrait personality: "+tier+" "+i);
   JSONObject tiers=config.optJSONObject("coreTiers");
   if(tiers!=null)for(Iterator<?> keys=tiers.keys();keys.hasNext();){String core=(String)keys.next();String tier=tiers.getString(core);if(!Arrays.asList(TIERS).contains(tier))throw new IllegalArgumentException("Unknown portrait tier: "+tier);coreTiers.put(core,tier);}
   personalities.putAll(read);
  }catch(Exception ex){
   personalities.clear();coreTiers.clear();coreTiers.put("gamma_core","gamma");coreTiers.put("beta_core","beta");coreTiers.put("alpha_core","alpha");
   Global.getLogger(AiVariety.class).error("AI portrait personalities disabled: invalid config",ex);
  }
  readSettings();
 }
 static void readSettings(){master=flag("kete_aipv_enabled",true);personalityOn=flag("kete_aipv_personality",true);combatOn=flag("kete_aipv_combat",true);debug=flag("kete_aipv_debug",false);}
 static boolean flag(String key,boolean fallback){try{Boolean v=lunalib.lunaSettings.LunaSettings.getBoolean(MOD,key);if(v!=null)return v;}catch(Throwable ignored){}return fallback;}
 static boolean validPersonality(String id){return "timid".equals(id)||"cautious".equals(id)||"steady".equals(id)||"aggressive".equals(id)||"reckless".equals(id);}

 public static String fileName(String tier,int index){return tier+"_"+(index<10?"0":"")+index+".png";}
 public static String path(String tier,int index){return PREFIX+tier+"/"+fileName(tier,index);}
 /** All 20 portrait paths of a tier, in order. Other Notable Crews features use this as the Gamma pool. */
 public static List<String> tierPortraits(String tier){List<String> out=new ArrayList<String>();if(Arrays.asList(TIERS).contains(tier))for(int i=1;i<=PER_TIER;i++)out.add(path(tier,i));return out;}
 public static String tier(String coreId){return coreId==null?null:coreTiers.get(coreId);}
 public static boolean supported(String coreId){return tier(coreId)!=null;}
 /** True when this class is handling portraits (not switched off, and the standalone mod is not already doing it). */
 public static boolean active(){return master&&!standalone.get();}

 // ---- personality -------------------------------------------------------------------------------
 public static String personalityFor(PersonAPI person){
  if(person==null||!supported(person.getAICoreId()))return null;
  String prefix=PREFIX+tier(person.getAICoreId())+"/";String portrait=person.getPortraitSprite();
  if(portrait==null||!portrait.startsWith(prefix))return null;
  return personalities.get(portrait.substring(prefix.length()));
 }
 static String currentPersonality(PersonAPI person){return person.getPersonalityAPI()==null?null:person.getPersonalityAPI().getId();}
 public static void applyPersonality(PersonAPI person){
  if(person==null)return;
  String mapped=personalityFor(person);
  if(personalityOn&&mapped!=null){
   if(!person.getMemoryWithoutUpdate().contains(ORIGINAL))person.getMemoryWithoutUpdate().set(ORIGINAL,currentPersonality(person));
   if(!mapped.equals(currentPersonality(person)))person.setPersonality(mapped);
   person.getMemoryWithoutUpdate().set(APPLIED,mapped);
  }else if(person.getMemoryWithoutUpdate().contains(ORIGINAL)){
   // Restore only if the active value is still ours.
   String lastApplied=person.getMemoryWithoutUpdate().getString(APPLIED);
   if(lastApplied!=null&&lastApplied.equals(currentPersonality(person)))person.setPersonality(person.getMemoryWithoutUpdate().getString(ORIGINAL));
   person.getMemoryWithoutUpdate().unset(ORIGINAL);person.getMemoryWithoutUpdate().unset(APPLIED);
  }
 }

 // ---- portraits ---------------------------------------------------------------------------------
 static boolean isTierPortrait(String portrait,String tier){if(portrait==null)return false;for(int i=1;i<=PER_TIER;i++)if(path(tier,i).equals(portrait))return true;return false;}
 static boolean ensureTexture(String portrait){if(loaded.contains(portrait))return true;if(textureLoader.test(portrait)){loaded.add(portrait);return true;}return false;}
 static void preload(){for(String tier:TIERS)for(int i=1;i<=PER_TIER;i++)ensureTexture(path(tier,i));}
 /** Gives a supported core officer a portrait from its tier (once; an existing tier portrait is kept) and its linked personality. */
 public static void assign(PersonAPI person){
  if(person==null||!master)return;
  String tier=tier(person.getAICoreId());if(tier==null)return;
  String portrait=person.getPortraitSprite();
  // A saved assignment still needs its texture loaded in THIS game session.
  if(isTierPortrait(portrait,tier)){if(!ensureTexture(portrait))return;person.setPortraitSprite(portrait);applyPersonality(person);return;}
  portrait=path(tier,1+rng.nextInt(PER_TIER));
  if(!ensureTexture(portrait))return;
  person.setPortraitSprite(portrait);
  person.getMemoryWithoutUpdate().set(MEMORY_KEY,true);person.getMemoryWithoutUpdate().set(VERSION_KEY,5);person.getMemoryWithoutUpdate().set(TIER_KEY,tier);
  applyPersonality(person);
 }

 // ---- combat AI ---------------------------------------------------------------------------------
 /** Called from {@code HeroPlugin.pickShipAI}. Special ships (fighters, stations, modules, Threat, Dwellers) are left alone. */
 public static PluginPick<ShipAIPlugin> pickShipAI(FleetMemberAPI member,ShipAPI ship){
  if(!active()||!personalityOn||!combatOn||ship==null||ship.isFighter())return null;
  if(ship.isStation()||ship.getParentStation()!=null||ship.getHullSpec().hasTag("threat")||ship.getHullSpec().hasTag("dweller"))return null;
  PersonAPI captain=ship.getCaptain();
  if(captain==null||!supported(captain.getAICoreId()))return null;
  assign(captain);
  String personality=personalityFor(captain);if(personality==null)return null;
  ShipAIConfig config=new ShipAIConfig(ship);config.personalityOverride=personality;
  if(debug)Global.getLogger(AiVariety.class).info("[AIPortraitPersonality] "+ship.getName()+" | "+captain.getPortraitSprite()+" -> "+personality);
  return new PluginPick<ShipAIPlugin>(Global.getSettings().createDefaultShipAI(ship,config),PickPriority.MOD_SET);
 }

 // ---- hooks -------------------------------------------------------------------------------------
 /** Called from {@code HeroPlugin.onGameLoad}. */
 public static void install(){
  readSettings();
  if(!master)return;
  if(standalone.get()){
   if(!standaloneReported){standaloneReported=true;Global.getLogger(AiVariety.class).info("[AIPortraitVariety] The standalone AI Officer Portrait Variety mod is enabled, so its portrait handling is used. Disable it to use the copy built into Notable Crews.");}
   return;
  }
  loaded.clear();preload();
  if(Global.getSector()==null)return;
  Global.getSector().unregisterPlugin(PLUGIN_ID);Global.getSector().registerPlugin(new Campaign());
  Global.getSector().removeTransientScriptsOfClass(Updater.class);Global.getSector().addTransientScript(new Updater());
  CampaignFleetAPI fleet=Global.getSector().getPlayerFleet();
  if(fleet!=null&&fleet.getFleetData()!=null)for(FleetMemberAPI member:fleet.getFleetData().getMembersListCopy())assign(member.getCaptain());
 }

 /** Catches officers made by other mods without replacing their skills. */
 public static class Updater implements EveryFrameScript {
  private float elapsed;
  public boolean isDone(){return false;}
  public boolean runWhilePaused(){return false;}
  public void advance(float amount){
   elapsed+=amount;if(elapsed<1f)return;elapsed=0f;
   CampaignFleetAPI player=Global.getSector().getPlayerFleet();
   if(player!=null)update(player);
   if(Global.getSector().getCurrentLocation()!=null)for(CampaignFleetAPI fleet:Global.getSector().getCurrentLocation().getFleets())if(fleet!=player)update(fleet);
  }
  private void update(CampaignFleetAPI fleet){for(FleetMemberAPI member:fleet.getFleetData().getMembersListCopy())assign(member.getCaptain());}
 }
 public static class Campaign extends BaseCampaignPlugin {
  public String getId(){return PLUGIN_ID;}
  public boolean isTransient(){return true;}
  public PluginPick<AICoreOfficerPlugin> pickAICoreOfficerPlugin(String commodityId){
   if(!active()||!supported(commodityId))return null;
   return new PluginPick<AICoreOfficerPlugin>(new Officers(),PickPriority.MOD_GENERAL);
  }
 }
 public static class Officers implements AICoreOfficerPlugin {
  private final AICoreOfficerPlugin vanilla=new AICoreOfficerPluginImpl();
  public PersonAPI createPerson(String aiCoreId,String factionId,Random random){PersonAPI person=vanilla.createPerson(aiCoreId,factionId,random);assign(person);return person;}
  public void createPersonalitySection(PersonAPI person,TooltipMakerAPI tooltip){
   applyPersonality(person);
   if(!personalityOn||personalityFor(person)==null){vanilla.createPersonalitySection(person,tooltip);return;}
   tooltip.addSectionHeading("Personality: "+person.getPersonalityAPI().getDisplayName(),person.getFaction().getBaseUIColor(),person.getFaction().getDarkUIColor(),Alignment.MID,20f);
   tooltip.addPara(person.getPersonalityAPI().getDescription(),10f);
   tooltip.addPara("This core's behavioural profile is linked to its portrait.",10f);
  }
 }
}
