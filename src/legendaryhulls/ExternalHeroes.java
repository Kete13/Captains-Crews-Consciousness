package legendaryhulls;

import com.fs.starfarer.api.Global;
import java.util.*;

/**
 * Notable captains that another mod hands to the player, such as the severed captain from Convergence. They are not offered at
 * bars; the other mod calls {@code kete.fo.CrewApi.recruitHero(key)} when its own story says so. A hero here is a captain
 * with a fixed roster index (defined by this mod) and a ship line whose hulls the other mod supplies, because those hulls only
 * exist when that mod is installed. Everything here is in memory and registered at application load, like CrewApi tags.
 */
public final class ExternalHeroes {
 private ExternalHeroes(){}
 /** Results of {@link #status} and {@link #recruit}. */
 public static final String UNKNOWN="UNKNOWN",MOD_MISSING="MOD_MISSING",NO_SHIPS="NO_SHIPS",RECRUITED="RECRUITED",DEPARTED="DEPARTED",
  BETRAYED="BETRAYED",LIMIT="LIMIT",AVAILABLE="AVAILABLE",FAILED="FAILED";

 static final class Def {String key,requiredMod;int index;boolean shipless;List<HeroUpgradePlans.Plan> stages=new ArrayList<HeroUpgradePlans.Plan>();}
 private static final Map<String,Def> byKey=new HashMap<String,Def>();
 private static final Map<Integer,Def> byIndex=new HashMap<Integer,Def>();

 /** Declares a hero this mod defines (roster index) that another mod supplies. Called by this mod at load. */
 public static void define(String key,int index,String requiredMod){define(key,index,requiredMod,false);}
 /**
  * As {@link #define(String,int,String)}, but a hero with no ship line of her own: she joins as an officer only, and the
  * calling mod's own ship is the one she serves on. She needs no registered stages.
  */
 public static void define(String key,int index,String requiredMod,boolean shipless){
  Def d=new Def();d.key=key;d.index=index;d.requiredMod=requiredMod;d.shipless=shipless;
  Def old=byKey.get(key);if(old!=null)d.stages=old.stages;
  byKey.put(key,d);byIndex.put(index,d);
 }
 /**
  * The ship line, supplied by the other mod: element 0 is the starting ship (stage 1), then each upgrade stage in order.
  * Hull, variant and name per stage. Ignored for a key this mod does not define; stages already registered are replaced.
  */
 public static boolean registerStages(String key,List<String> hullIds,List<String> variantIds,List<String> shipNames){
  Def d=byKey.get(key);if(d==null||hullIds==null||variantIds==null||shipNames==null)return false;
  int n=hullIds.size();if(n<1||variantIds.size()!=n||shipNames.size()!=n)return false;
  List<HeroUpgradePlans.Plan> plans=new ArrayList<HeroUpgradePlans.Plan>();
  for(int i=0;i<n;i++){String h=hullIds.get(i),v=variantIds.get(i),s=shipNames.get(i);if(h==null||v==null||s==null)return false;
   plans.add(new HeroUpgradePlans.Plan(d.index,i+1,null,h,v,s));}
  d.stages=plans;return true;
 }
 public static boolean isExternal(int index){return byIndex.containsKey(index);}
 /** An external hero who has no ship of her own to grant. */
 public static boolean isShipless(int index){Def d=byIndex.get(index);return d!=null&&d.shipless;}
 /** The index for a key, or -1. */
 public static int index(String key){Def d=byKey.get(key);return d==null?-1:d.index;}
 /** The plan for a stage (1 is the starting ship), or null. */
 public static HeroUpgradePlans.Plan plan(int index,int stage){Def d=byIndex.get(index);if(d!=null)for(HeroUpgradePlans.Plan p:d.stages)if(p.stage==stage)return p;return null;}
 /** The hero index whose stage hull this is, or -1. Stage hulls match exactly, with or without the damaged suffix. */
 public static int heroIndex(String hull){
  if(hull==null)return -1;if(hull.endsWith("_default_D"))hull=hull.substring(0,hull.length()-10);
  for(Def d:byKey.values())for(HeroUpgradePlans.Plan p:d.stages)if(hull.equals(p.hullId)||hull.equals(p.variantId))return d.index;
  return -1;
 }
 static boolean modEnabled(String mod){
  if(mod==null)return true;
  try{return Global.getSettings().getModManager().isModEnabled(mod);}catch(Throwable t){return false;}
 }
 /** Where this hero stands for the other mod: AVAILABLE only when {@link #recruit} would go ahead. */
 public static String status(String key){
  Def d=byKey.get(key);if(d==null)return UNKNOWN;
  if(!modEnabled(d.requiredMod))return MOD_MISSING;
  if(d.stages.isEmpty()&&!d.shipless)return NO_SHIPS;
  LegendState s=LegendRecruitment.state(d.index);
  if(s.betrayed)return BETRAYED;
  if(LegendRecruitment.recruited(d.index))return RECRUITED;
  if(s.departed)return DEPARTED;
  if(LegendRecruitment.atHeroLimit())return LIMIT;
  return AVAILABLE;
 }
 /** Recruits the hero if {@link #status} is AVAILABLE. Returns RECRUITED on success, otherwise the reason. */
 public static String recruit(String key){
  String status=status(key);if(!AVAILABLE.equals(status))return status;
  Def d=byKey.get(key);
  LegendState lead=LegendRecruitment.state(LegendRecruitment.job(d.index));if(lead.phase<LegendState.READY)lead.phase=LegendState.READY;
  LegendState own=LegendRecruitment.state(d.index);if(own.phase<LegendState.READY)own.phase=LegendState.READY;own.known=true;own.archiveResolved=true;
  return LegendRecruitment.recruit(d.index)?RECRUITED:FAILED;
 }
 /** For tests. */
 public static void reset(){byKey.clear();byIndex.clear();}
}
