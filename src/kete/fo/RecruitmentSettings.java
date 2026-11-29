package kete.fo;
import org.json.JSONObject;
import lunalib.lunaSettings.LunaSettings;
/** One source for live LunaSettings with JSON/default fallbacks. Percent inputs, fractional probabilities. */
public final class RecruitmentSettings {
 static JSONObject config=new JSONObject();
 static final String[] ACTIVITIES={"battle","salvage","survey","exploration"};
 static final double[] CHANCES={30,12.5,12.5,10};
 static final double[][] WEIGHTS={{30,11,13,17,9,20},{8,22,13,16,25,16},{8,16,35,14,15,12},{10,15,35,20,10,10}};
 public static void configure(JSONObject json){config=json==null?new JSONObject():json;}
 static int activity(String activity){for(int i=0;i<ACTIVITIES.length;i++)if(ACTIVITIES[i].equals(activity))return i;return -1;}
 static double read(String key,double fallback,double min,double max){double value=config.optDouble(key,fallback);try{Double setting=LunaSettings.getDouble("legendary_hero_hulls","kete_rec_"+key);if(setting!=null)value=setting;}catch(Throwable ignored){}if(Double.isNaN(value)||Double.isInfinite(value))value=fallback;return Math.max(min,Math.min(max,value));}
 public static double chance(String activity){int i=activity(activity);return i<0?0:Math.min(1,read(activity+"Chance",CHANCES[i],0,100)/100*(i==0?2:.5));}
 public static double weight(String activity,Department department){int i=activity(activity);return i<0?1:read(activity+"_"+department.name(),WEIGHTS[i][department.ordinal()],1,100);}
 public static float cooldown(){return (float)read("cooldownDays",1.5,0,60);}
 public static float revisit(){return (float)read("revisitDays",30,1,365);}
 public static double stationChance(){return read("stationChance",5,0,100)/200;}
 public static double barShare(){return read("barShare",50,0,100)/100;}
 private RecruitmentSettings(){}
}
