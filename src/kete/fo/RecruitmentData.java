package kete.fo;
import java.util.*;
import com.fs.starfarer.api.Global;
/** Additive persistent state. No transient renderers or engine UI objects. */
public final class RecruitmentData {
 public static final String KEY="kete_activity_recruitment_v1";
 public static class Counter {public long callbacks,claimed,duplicates,cooldown,noShips,rolls,offers;public long[] departments=new long[Department.values().length];}
 public static class Visit {public long timestamp,sequence;public boolean bar;public List<Plugin.Officer> people=new ArrayList<Plugin.Officer>();}
 public static class State {public boolean used,migrated;public long lastSuccess;public Map<String,Counter> counters=new LinkedHashMap<String,Counter>();public Map<String,Visit> visits=new LinkedHashMap<String,Visit>();public long qualifyingVisits,stationOffers,battleEngagements,battleFinished,battleRejected;}
 public static State state(){if(Global.getSector()==null)return null;Object old=Global.getSector().getPersistentData().get(KEY);if(!(old instanceof State)){old=new State();Global.getSector().getPersistentData().put(KEY,old);}return (State)old;}
 public static Counter counter(String activity){State state=state();Counter count=state.counters.get(activity);if(count==null){count=new Counter();state.counters.put(activity,count);}return count;}
 private RecruitmentData(){}
}
