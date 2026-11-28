package kete.fo;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import legendaryhulls.CaptainRoster;
/** Pair-specific active service; legacy histories are converted once without losing progress. */
public final class Familiarity {
 public static final float MIN=.5f,MAX=3f,STEP=.5f,DAYS_PER_TIER=50f;
 private static final int LINEAR_MODEL=1;
 public static FleetMemberAPI member(Plugin.Officer officer){FleetMemberAPI m=officer==null?null:Plugin.member(officer.ship);return m!=null?m:officer==null?null:NpcCrew.member(officer.ship);}
 public static float curve(float days){return Math.min(MAX,MIN+Math.max(0,days)*STEP/FleetSettings.familiarityDays());}
 public static float daysFor(float multiplier){return (Math.max(MIN,Math.min(MAX,multiplier))-MIN)*FleetSettings.familiarityDays()/STEP;}
 private static float legacyProgress(float days){return (float)(MIN+(MAX-MIN)*(1-Math.exp(-Math.max(0,days)/120f)));}

 public static String captainKey(PersonAPI captain){return captain==null||captain.isDefault()||captain.isAICore()?null:captain.getId();}
 public static Map<String,Float> history(Plugin.Officer o){if(o.serviceDays==null)o.serviceDays=new HashMap<String,Float>();if(o.familiarityModel<LINEAR_MODEL){for(Map.Entry<String,Float> entry:o.serviceDays.entrySet()){Float old=entry.getValue();entry.setValue(old==null?0f:daysFor(legacyProgress(old)));}o.familiarityModel=LINEAR_MODEL;}return o.serviceDays;}
 public static boolean established(Plugin.Officer o,FleetMemberAPI member){int i=NamedCrew.index(o);return i>=0&&NamedCrew.CAPTAIN[i]>=0&&member!=null&&CaptainRoster.index(member.getCaptain())==NamedCrew.CAPTAIN[i];}
 public static float days(Plugin.Officer o,FleetMemberAPI member){String id=member==null?null:captainKey(member.getCaptain());if(o==null||id==null)return 0;Float value=history(o).get(id);return value==null?0:Math.max(0,value);}
 public static float progressFactor(Plugin.Officer o,FleetMemberAPI member){FleetMemberAPI npc=NpcCrew.original(member);if(npc!=null)member=npc;if(established(o,member))return MAX;return curve(days(o,member));}
 /** Round down: no part of a new tier applies before its threshold is reached. */
 public static float tier(float familiarity){return Math.max(MIN,Math.min(MAX,(float)Math.floor(familiarity/STEP)*STEP));}
 public static float factor(Plugin.Officer o,FleetMemberAPI member){return tier(progressFactor(o,member));}
 private static String nextTier(Plugin.Officer o,FleetMemberAPI member){float raw=progressFactor(o,member),current=tier(raw);if(current>=MAX)return "maximum";int percent=Math.max(0,Math.min(99,(int)Math.floor((raw-current)/STEP*100)));return String.format(Locale.ROOT,"next x%.2f (%d%%)",current+STEP,percent);}
 public static String shortDescription(Plugin.Officer o,FleetMemberAPI member){return established(o,member)?"Familiarity: x3.00 | established crew":String.format(Locale.ROOT,"Familiarity: x%.2f | %s",factor(o,member),nextTier(o,member));}

 public static void addDays(Plugin.Officer o,PersonAPI captain,float days){String id=captainKey(captain);if(o==null||id==null||days<=0||Float.isNaN(days)||Float.isInfinite(days))return;Map<String,Float> map=history(o);Float old=map.get(id);map.put(id,Math.min(daysFor(MAX),(old==null?0:old)+days));}
 public static void advance(float amount){if(Global.getSector()==null||Plugin.state()==null||Global.getSector().getClock()==null)return;CaptainCrew.reconcile();float days=Global.getSector().getClock().convertToDays(amount);if(days<=0)return;for(FleetMemberAPI member:Plugin.members())for(Plugin.Officer officer:Plugin.active(member))addDays(officer,member.getCaptain(),days);}
 public static String description(Plugin.Officer o,FleetMemberAPI member){if(member==null||captainKey(member.getCaptain())==null)return "Captain familiarity: x0.50 for a new pairing. Active service unlocks talent multipliers in 0.5 steps, up to x3; past pairings are remembered.";String value=String.format(Locale.ROOT,"%.2f",factor(o,member));return "Captain familiarity: x"+value+" with "+member.getCaptain().getNameString()+". "+(established(o,member)?"Established crew partnership.":"Benefits increase by 0.5 every 50 active service days; "+nextTier(o,member)+".")+" Applies to ordinary ship-role talent only; signatures, traits and fleet support are unchanged.";}
}
