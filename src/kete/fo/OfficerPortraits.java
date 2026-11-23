package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.characters.FullName.Gender;
import com.fs.starfarer.api.util.WeightedRandomPicker;
import java.util.*;
import org.json.*;
/** Full current faction definitions plus enabled portrait-pack overlays, not only save-cached pools. */
public final class OfficerPortraits {
 private OfficerPortraits(){}
 private static final Map<String,Map<Gender,Set<String>>> overlays=new HashMap<String,Map<Gender,Set<String>>>();
 private static final class Flag{String path;Gender gender;Set<String> factions=new HashSet<String>();}
 private static final List<Flag> flagged=new ArrayList<Flag>();
 /** Portraits flagged Command Crew only in data/config/kete_command_crew_portraits.json (merged across mods). */
 private static final String FLAG_FILE="data/config/kete_command_crew_portraits.json";
 /** Reads the flag file from every enabled mod separately, so portrait packs add to the list instead of overwriting each other (merged JSON replaces arrays). */
 private static void loadFlags(){flagged.clear();if(Global.getSettings()==null)return;List<JSONObject> files=new ArrayList<JSONObject>();
  try{for(ModSpecAPI mod:Global.getSettings().getModManager().getEnabledModsCopy())try{JSONObject data=Global.getSettings().loadJSON(FLAG_FILE,mod.getId());if(data!=null)files.add(data);}catch(Exception noFile){}}catch(Throwable t){}
  if(files.isEmpty())try{JSONObject data=Global.getSettings().getMergedJSON(FLAG_FILE);if(data!=null)files.add(data);}catch(Exception ex){}
  Set<String> seen=new HashSet<String>();for(JSONObject data:files){JSONArray list=data.optJSONArray("portraits");if(list==null)continue;
   for(int i=0;i<list.length();i++){JSONObject e=list.optJSONObject(i);if(e==null||e.optString("path","").isEmpty()||!seen.add(e.optString("path")))continue;Flag f=new Flag();f.path=e.optString("path");String g=e.optString("gender","");f.gender=g.equalsIgnoreCase("female")?Gender.FEMALE:g.equalsIgnoreCase("male")?Gender.MALE:null;JSONArray fs=e.optJSONArray("factions");if(fs!=null)for(int k=0;k<fs.length();k++)f.factions.add(fs.optString(k));flagged.add(f);}}
  addBuiltIn(seen);
  Global.getLogger(OfficerPortraits.class).info("Command Crew-only portraits: "+flagged.size()+" flagged from "+files.size()+" file(s)");}
 /** The 67 portraits shipped with the mod are always flagged, even if the flag file cannot be read. */
 private static final int[] SHIPPED_MALE={2,3,5,6,8,12,17,19,21,27,28,30,31,33,34,37,38,40,43,49,50,55,56,58,64,65,67};
 private static void addBuiltIn(Set<String> seen){Set<Integer> male=new HashSet<Integer>();for(int n:SHIPPED_MALE)male.add(n);for(int n=1;n<=67;n++){String path=String.format("graphics/portraits/commandcrew/cc_%03d.png",n);if(!seen.add(path))continue;Flag f=new Flag();f.path=path;f.gender=male.contains(n)?Gender.MALE:Gender.FEMALE;flagged.add(f);}}
 public static boolean isCommandOnly(String path){for(Flag f:flagged)if(f.path.equals(path))return true;return false;}
 /** Removes flagged portraits from live faction pools so vanilla captains and officers never roll them. Safe to repeat on every load; assigned portraits are untouched. */
 public static void restrictRegularPools(){if(flagged.isEmpty()||Global.getSector()==null)return;for(FactionAPI faction:Global.getSector().getAllFactions())for(Gender g:new Gender[]{Gender.MALE,Gender.FEMALE}){WeightedRandomPicker<String> pool=faction.getPortraits(g);if(pool==null)continue;for(Flag f:flagged)if(pool.getItems().contains(f.path))pool.remove(f.path);}}
 public static void reload(){loadFlags();overlays.clear();if(Global.getSettings()==null)return;
  Set<String> files=new LinkedHashSet<String>();
  try{JSONArray known=Global.getSettings().loadJSON("data/config/kete_portrait_sources.json","legendary_hero_hulls").getJSONArray("factionFiles");for(int i=0;i<known.length();i++)files.add(known.getString(i));}catch(Exception ex){Global.getLogger(OfficerPortraits.class).warn("Could not load portrait resource index",ex);}
  try{List<FactionSpecAPI> specs=Global.getSettings().getAllFactionSpecs();if(specs!=null)for(FactionSpecAPI spec:specs)if(spec.getId()!=null)files.add("data/world/factions/"+spec.getId()+".faction");}catch(RuntimeException definitionsNotReady){/* Resource index remains usable during early startup. */}
  for(String path:files)try{
   JSONObject data=Global.getSettings().getMergedJSON(path);if(data==null)continue;JSONObject portraits=data.optJSONObject("portraits");if(portraits==null)continue;String filename=path.substring(path.lastIndexOf('/')+1);String id=data.optString("id",filename.substring(0,filename.length()-8));
   Map<Gender,Set<String>> genders=overlays.get(id);if(genders==null){genders=new EnumMap<Gender,Set<String>>(Gender.class);genders.put(Gender.MALE,new LinkedHashSet<String>());genders.put(Gender.FEMALE,new LinkedHashSet<String>());overlays.put(id,genders);}
   for(Iterator<?> it=portraits.keys();it.hasNext();){String key=(String)it.next();Gender gender=key.endsWith("female")?Gender.FEMALE:key.endsWith("male")?Gender.MALE:null;if(gender==null)continue;JSONArray paths=portraits.optJSONArray(key);if(paths!=null)for(int i=0;i<paths.length();i++)genders.get(gender).add(paths.getString(i));}
  }catch(Exception absentOptionalResource){/* An indexed optional faction mod may be disabled or uninstalled. */}
 }

 private static void addSpec(Set<String> paths,FactionSpecAPI spec,Gender gender){if(spec==null)return;List<String> all=spec.getAllPortraits(gender);if(all!=null)paths.addAll(all);}
 public static List<String> available(FactionAPI faction,Gender gender){LinkedHashSet<String> paths=new LinkedHashSet<String>();if(faction==null)return new ArrayList<String>();for(Gender g:new Gender[]{Gender.MALE,Gender.FEMALE})if(gender==null||gender==g){
  WeightedRandomPicker<String> pool=faction.getPortraits(g);if(pool!=null)paths.addAll(pool.getItems());addSpec(paths,faction.getFactionSpec(),g);
  if(Global.getSettings()!=null&&faction.getId()!=null)try{addSpec(paths,Global.getSettings().getFactionSpec(faction.getId()),g);}catch(RuntimeException dynamicFaction){/* A script-created faction may have no global definition. */}
  Map<Gender,Set<String>> extra=overlays.get(faction.getId());if(extra!=null&&extra.get(g)!=null)paths.addAll(extra.get(g));
  for(Flag f:flagged){boolean eligible=(f.gender==null||f.gender==g)&&(f.factions.isEmpty()||f.factions.contains(faction.getId()));if(eligible)paths.add(f.path);else if(f.gender==null||f.gender==g)paths.remove(f.path);}
 }return new ArrayList<String>(paths);}
 /** Everything the manual picker offers: the officer's faction pool plus the player's own pool (where portrait packs such as Modded Portrait Variety put the portraits meant for player selection) plus Command Crew-only portraits. */
 public static List<String> pickerPool(FactionAPI faction){LinkedHashSet<String> all=new LinkedHashSet<String>(available(faction,null));try{if(Global.getSector()!=null)all.addAll(available(Global.getSector().getPlayerFaction(),null));}catch(RuntimeException ignored){}
  List<String> crew=new ArrayList<String>(),captain=new ArrayList<String>();for(String path:all)(isCommandOnly(path)?crew:captain).add(path);String mode=mode();
  if(MODE_CREW.equals(mode)&&!crew.isEmpty())return crew;if(MODE_CAPTAIN.equals(mode)&&!captain.isEmpty())return captain;crew.addAll(captain);return crew;}
 public static final String MODE_CREW="Crew portraits only",MODE_BOTH="Crew and captain portraits",MODE_CAPTAIN="Captain portraits only";
 static String modeOverride;
 /** Mod menu setting kete_portraitMode: which portrait sets newly generated Command Crew draw from. */
 public static String mode(){if(modeOverride!=null)return modeOverride;try{String v=lunalib.lunaSettings.LunaSettings.getString("legendary_hero_hulls","kete_portraitMode");if(MODE_CREW.equals(v)||MODE_CAPTAIN.equals(v))return v;}catch(Throwable ignored){}return MODE_BOTH;}
 /** Portraits a newly generated crew member may receive under the current setting. The manual picker keeps using available(). */
 public static List<String> generationPool(FactionAPI faction,Gender gender){List<String> all=available(faction,gender),crew=new ArrayList<String>(),captain=new ArrayList<String>();for(String path:all)(isCommandOnly(path)?crew:captain).add(path);String mode=mode();
  if(MODE_CREW.equals(mode)&&!crew.isEmpty())return crew;if(MODE_CAPTAIN.equals(mode)&&!captain.isEmpty())return captain;return all;}
 public static void select(Plugin.Officer o,FactionAPI faction,Random random){List<String> portraits=generationPool(faction,o.person.getGender());if(portraits.isEmpty())portraits=generationPool(faction,null);if(!portraits.isEmpty()){String path=portraits.get(random.nextInt(portraits.size()));if(isCommandOnly(path))try{Global.getSettings().loadTexture(path);}catch(Throwable ignored){}o.person.setPortraitSprite(path);}}
}
