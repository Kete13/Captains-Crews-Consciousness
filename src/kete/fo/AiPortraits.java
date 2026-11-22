package kete.fo;

import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.graphics.SpriteAPI;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Portraits for AI subroutines (issue #48). Every subroutine draws from the Gamma AI core portrait pool,
 * whatever grade its parent core is. The portrait is chosen once when the subroutine is created and then
 * stored in the saved record as a sprite path, so it is stable across saves and across core changes.
 *
 * <p>The pool is the gamma core's own portrait plus every portrait listed in
 * {@code data/config/kete_ai_subroutine_portraits.json}: explicit paths, and the portraits of any faction files
 * named there (the AI portrait pack's faction file, where installed). Anything missing is skipped.
 */
public class AiPortraits {
 public static final String CONFIG="data/config/kete_ai_subroutine_portraits.json",MOD="legendary_hero_hulls";
 /** Replaceable in tests. */
 public static java.util.function.Supplier<List<String>> source=new java.util.function.Supplier<List<String>>(){public List<String> get(){return load();}};
 private static List<String> cache;

 public static List<String> pool(){if(cache==null){List<String> loaded=null;try{loaded=source.get();}catch(Throwable ignored){}cache=loaded==null?new ArrayList<String>():loaded;}return cache;}
 /** Forget the pool so a changed mod list is picked up. */
 public static void reset(){cache=null;}

 static List<String> load(){
  LinkedHashSet<String> all=new LinkedHashSet<String>();
  try{if(Global.getSettings()!=null&&Global.getSettings().getCommoditySpec("gamma_core")!=null){String icon=Global.getSettings().getCommoditySpec("gamma_core").getIconName();if(icon!=null&&!icon.isEmpty())all.add(icon);}}catch(Throwable ignored){}
  try{
   JSONObject cfg=Global.getSettings().loadJSON(CONFIG,MOD);
   JSONArray files=cfg.optJSONArray("factionFiles");
   if(files!=null)for(int i=0;i<files.length();i++){
    try{
     JSONObject faction=Global.getSettings().getMergedJSON(files.getString(i));JSONObject portraits=faction==null?null:faction.optJSONObject("portraits");if(portraits==null)continue;
     for(Iterator<?> keys=portraits.keys();keys.hasNext();){JSONArray paths=portraits.optJSONArray((String)keys.next());if(paths!=null)for(int j=0;j<paths.length();j++)all.add(paths.getString(j));}
    }catch(Exception optionalPackNotInstalled){/* skip */}
   }
   JSONArray explicit=cfg.optJSONArray("portraits");if(explicit!=null)for(int i=0;i<explicit.length();i++)all.add(explicit.getString(i));
  }catch(Exception noConfig){/* the gamma portrait alone is still a valid pool */}
  List<String> present=new ArrayList<String>();
  for(String path:all)if(exists(path))present.add(path);
  return present.isEmpty()?new ArrayList<String>(all):present;
 }
 static boolean exists(String path){try{return Global.getSettings().fileExistsInCommon(path);}catch(Throwable t){return true;}}

 /** A random pool entry not already used by this record, or any entry once the pool is exhausted; null for an empty pool. */
 public static String choose(Random random,Collection<String> used){
  List<String> pool=pool();if(pool.isEmpty())return null;
  List<String> fresh=new ArrayList<String>();for(String p:pool)if(used==null||!used.contains(p))fresh.add(p);
  List<String> from=fresh.isEmpty()?pool:fresh;return from.get(random.nextInt(from.size()));
 }
 public static void assign(AiSub.Record r,AiSub.Spec spec,Random random){
  if(r==null||spec==null||r.portraits.containsKey(spec.id()))return;
  String chosen=choose(random,r.portraits.values());if(chosen!=null)r.portraits.put(spec.id(),chosen);
 }
 /**
  * The stored portrait for a specialisation. Sets created before portraits existed are given one on first sight,
  * from a seed derived from the pairing so the result is stable even if the save is reloaded before it is written.
  */
 public static String portrait(AiSub.Record r,String specId){
  if(r==null||specId==null)return null;
  String saved=r.portraits.get(specId);if(saved!=null)return saved;
  AiSub.Spec spec=AiSub.Spec.of(specId);if(spec==null||!r.subs.contains(specId))return null;
  assign(r,spec,new Random(((long)(r.ship+":"+r.coreType+":"+specId).hashCode())*2654435761L));return r.portraits.get(specId);
 }
 /** Sprite for drawing, or null if the file cannot be loaded (mod removed since the portrait was chosen). */
 public static SpriteAPI sprite(String path){try{return path==null||Global.getSettings()==null?null:Global.getSettings().getSprite(path);}catch(Throwable t){return null;}}
}
