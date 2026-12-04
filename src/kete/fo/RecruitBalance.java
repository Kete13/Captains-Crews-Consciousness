package kete.fo;

import java.util.*;

/**
 * Pulls recruitment rolls toward the departments the player is thin in. Command crew come in six departments; a roster that is
 * mostly one department (say ten Command officers and one Medical and Personnel) makes the thin departments more likely to
 * turn up, and the crowded one less likely. With fewer than {@link #MIN_CREW} hired crew nothing changes, and a strength of 0
 * (the LunaLib setting) switches it off. Pure maths here; the settings and the roster are read at the edges.
 */
public final class RecruitBalance {
 private RecruitBalance(){}
 /** Crew needed before the roster counts as skewed (a small roster is not balanced yet). */
 public static final int MIN_CREW=6;
 /** Weight limits, in either direction, however skewed the roster is. */
 public static final double MAX_BOOST=4.0,MIN_FACTOR=0.25;

 /** The weight multiplier for a department holding this many of the roster's crew, at a strength from 0 to 1. */
 public static double factor(int inDepartment,int total,double strength){
  if(total<MIN_CREW||strength<=0)return 1.0;
  double expected=total/(double)Department.values().length,ratio=inDepartment/expected;
  double raw=Math.max(MIN_FACTOR,Math.min(MAX_BOOST,1.0/(0.25+0.75*ratio)));
  return 1.0+(raw-1.0)*Math.min(1.0,strength);
 }
 /** Multipliers for every department from the roster's roles. All 1.0 when the roster is small or the strength is 0. */
 public static Map<Department,Double> multipliers(List<Role> roles,double strength){
  Map<Department,Double> out=new EnumMap<Department,Double>(Department.class);
  Map<Department,Integer> count=new EnumMap<Department,Integer>(Department.class);
  int total=0;if(roles!=null)for(Role r:roles)if(r!=null){Department d=Department.of(r);Integer c=count.get(d);count.put(d,c==null?1:c+1);total++;}
  for(Department d:Department.values()){Integer c=count.get(d);out.put(d,factor(c==null?0:c,total,strength));}
  return out;
 }
 /** True when every multiplier is 1.0, so the legacy roll (and its seeded results) is kept exactly. */
 public static boolean neutral(Map<Department,Double> m){for(double v:m.values())if(Math.abs(v-1.0)>1e-9)return false;return true;}
 /** Strength from the LunaLib setting, as 0 to 1 (percent / 100); default 100 percent. */
 public static double strength(){return RecruitmentSettings.read("balance",100,0,100)/100.0;}
 /** Multipliers for the player's own hired crew right now. */
 public static Map<Department,Double> current(){
  List<Role> roles=new ArrayList<Role>();
  try{Plugin.State s=Plugin.state();if(s!=null&&s.roster!=null)for(Plugin.Officer o:s.roster)if(o!=null&&o.role!=null)roles.add(o.role);}catch(Throwable ignored){}
  return multipliers(roles,strength());
 }
}
