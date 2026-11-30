package kete.fo;

import com.fs.starfarer.api.Global;
import java.awt.Color;
import java.util.*;
import java.util.function.Function;
import org.json.JSONObject;

/**
 * The colour of the portrait shown inside a Neural Network Matrix (issue #158): colour means core type.
 *
 * <p>Lookup order for a core id: (1) the three base game cores use handwritten colours, which the player can change in the
 * LunaLib options and which are never sampled; (2) any other core gets a colour sampled once from its own commodity icon,
 * adjusted so it reads as a tint, and stored in the common data folder (shared by every save) so it is never worked out again;
 * (3) a core with no usable colour, or with automatic tints switched off, gets a white tint. A stored entry marked
 * {@code locked} is never overwritten, so a hand-edited colour stays; an unlocked entry is redone if the core's icon changes.
 *
 * <p>A tint is {r, g, b, gain}: colour multipliers (the largest is 1) and a brightness gain.
 */
public final class MatrixTint {
 private MatrixTint(){}
 public static final String MOD="legendary_hero_hulls",STORE="kete_matrix_core_colours.json",AUTO="kete_matrix_autoTint";
 /** The saturation and brightness a sampled colour is raised to, and the saturation below which it has no usable hue. */
 public static final float MIN_SAT=0.55f,MIN_VAL=0.75f,GREY_SAT=0.15f,MAX_GAIN=1.8f;
 static final long TTL=3000;

 /** Base game cores: LunaLib field id and the handwritten default colour. */
 static final Map<String,String[]> BASE=new LinkedHashMap<String,String[]>();
 static{
  BASE.put("gamma_core",new String[]{"kete_matrix_tintGamma","#FF4036"});
  BASE.put("beta_core",new String[]{"kete_matrix_tintBeta","#80C7FF"});
  BASE.put("alpha_core",new String[]{"kete_matrix_tintAlpha","#FFE03B"});
 }

 // ---- seams (replaced in tests) ------------------------------------------------------------------
 static Function<String,Color> settingColor=new Function<String,Color>(){public Color apply(String field){try{return lunalib.lunaSettings.LunaSettings.getColor(MOD,field);}catch(Throwable t){return null;}}};
 static Function<String,Boolean> settingFlag=new Function<String,Boolean>(){public Boolean apply(String field){try{return lunalib.lunaSettings.LunaSettings.getBoolean(MOD,field);}catch(Throwable t){return null;}}};
 static Function<String,String> iconOf=new Function<String,String>(){public String apply(String coreId){try{return Global.getSettings().getCommoditySpec(coreId).getIconName();}catch(Throwable t){return null;}}};
 static Function<String,Color> sampler=new Function<String,Color>(){public Color apply(String icon){try{AiVariety.ensureTexture(icon);return Global.getSettings().getSprite(icon).getAverageBrightColor();}catch(Throwable t){return null;}}};
 static java.util.function.Supplier<JSONObject> storeReader=new java.util.function.Supplier<JSONObject>(){public JSONObject get(){try{if(Global.getSettings().fileExistsInCommon(STORE))return Global.getSettings().readJSONFromCommon(STORE,false);}catch(Throwable t){}return null;}};
 static java.util.function.Consumer<JSONObject> storeWriter=new java.util.function.Consumer<JSONObject>(){public void accept(JSONObject o){try{Global.getSettings().writeJSONToCommon(STORE,o,false);}catch(Throwable t){}}};
 static java.util.function.LongSupplier clock=new java.util.function.LongSupplier(){public long getAsLong(){return System.currentTimeMillis();}};

 // ---- state --------------------------------------------------------------------------------------
 static JSONObject store;
 static final Map<String,float[]> cache=new HashMap<String,float[]>();
 static final Map<String,Long> cachedAt=new HashMap<String,Long>();
 public static void reset(){store=null;cache.clear();cachedAt.clear();}

 // ---- the colour rules (pure) --------------------------------------------------------------------
 /** Raises a sampled colour to the saturation and brightness floors, keeping its hue; null when it is too grey to have a hue. */
 public static Color adjust(Color sampled){
  if(sampled==null)return null;
  float[] hsb=Color.RGBtoHSB(sampled.getRed(),sampled.getGreen(),sampled.getBlue(),null);
  if(hsb[1]<GREY_SAT)return null;
  return Color.getHSBColor(hsb[0],Math.max(hsb[1],MIN_SAT),Math.min(1f,Math.max(hsb[2],MIN_VAL)));
 }
 /** Colour multipliers with the largest channel at 1. Black becomes white. */
 public static float[] multipliers(Color c){
  float r=c.getRed()/255f,g=c.getGreen()/255f,b=c.getBlue()/255f,m=Math.max(r,Math.max(g,b));
  return m<=0f?new float[]{1f,1f,1f}:new float[]{r/m,g/m,b/m};
 }
 /** Pale colours need more brightness to stay visible against the stone: 1.35 at saturation 0.6 and above, rising to a cap. */
 public static float gain(float[] t){
  float max=Math.max(t[0],Math.max(t[1],t[2])),min=Math.min(t[0],Math.min(t[1],t[2])),sat=max<=0f?0f:(max-min)/max;
  return Math.min(MAX_GAIN,1.35f+Math.max(0f,0.6f-sat)*2.5f);
 }
 public static float[] tint(Color c){float[] m=multipliers(c);return new float[]{m[0],m[1],m[2],gain(m)};}
 public static float[] white(){return tint(Color.WHITE);}
 public static String hex(Color c){return String.format("#%02X%02X%02X",c.getRed(),c.getGreen(),c.getBlue());}
 static Color parse(String hex){try{return Color.decode(hex);}catch(Throwable t){return null;}}

 // ---- lookup -------------------------------------------------------------------------------------
 /** The tint for a core id. Cached for a few seconds so changes in the options show up without a restart. */
 public static float[] forCore(String coreId){
  if(coreId==null||coreId.isEmpty())return white();
  long now=clock.getAsLong();Long at=cachedAt.get(coreId);
  if(at!=null&&now-at<TTL){float[] c=cache.get(coreId);if(c!=null)return c;}
  float[] t=compute(coreId);cache.put(coreId,t);cachedAt.put(coreId,now);return t;
 }
 static float[] compute(String coreId){
  String[] base=BASE.get(coreId);
  if(base!=null){Color c=settingColor.apply(base[0]);if(c==null)c=parse(base[1]);return tint(c);}
  Boolean auto=settingFlag.apply(AUTO);
  if(auto!=null&&!auto)return white();
  Color c=sampledColour(coreId);
  return c==null?white():tint(c);
 }
 /** The stored or freshly sampled colour of a modded core; null means white. */
 static Color sampledColour(String coreId){
  if(store==null){JSONObject s=storeReader.get();store=s==null?new JSONObject():s;}
  String icon=iconOf.apply(coreId);
  JSONObject e=store.optJSONObject(coreId);
  if(e!=null){
   Color stored=parse(e.optString("color",""));
   if(stored!=null&&(e.optBoolean("locked",false)||(icon!=null&&icon.equals(e.optString("icon",null)))))return stored;
  }
  if(icon==null)return null;            // not a known commodity yet: decide nothing, store nothing
  Color adjusted=adjust(sampler.apply(icon)),result=adjusted==null?Color.WHITE:adjusted;
  try{
   JSONObject n=new JSONObject();n.put("color",hex(result));n.put("icon",icon);n.put("locked",false);
   store.put(coreId,n);storeWriter.accept(store);
  }catch(Throwable ignored){}
  return result;
 }
}
