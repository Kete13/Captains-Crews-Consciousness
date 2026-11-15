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
 public static void reload(){overlays.clear();if(Global.getSettings()==null)return;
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
 }return new ArrayList<String>(paths);}
 public static void select(Plugin.Officer o,FactionAPI faction,Random random){List<String> portraits=available(faction,o.person.getGender());if(portraits.isEmpty())portraits=available(faction,null);if(!portraits.isEmpty())o.person.setPortraitSprite(portraits.get(random.nextInt(portraits.size())));}
}
