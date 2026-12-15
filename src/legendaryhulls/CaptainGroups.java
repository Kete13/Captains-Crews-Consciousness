package legendaryhulls;

import java.util.*;
import org.json.JSONArray;
import org.json.JSONObject;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.characters.OfficerDataAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;

/**
 * Captain groups (The Unclaimed, The Last Word, The Quiet Hours). Members are recruited separately. Whenever a
 * new member becomes "together" with the group, a conversation fires; the first one founds the group and unlocks
 * its team paintjobs. Definitions are data: data/config/ccc_captain_groups.json. Members whose index is not in the
 * roster yet are ignored, so a group with fewer than two real members does nothing.
 */
public final class CaptainGroups {
 static final String MOD="legendary_hero_hulls",CONFIG="data/config/ccc_captain_groups.json",KEY="lh_captain_groups_v1";
 static final String PAINTJOBS="data/config/paintjobs/magic_paintjobs.csv";
 /** Weight multiplier for the bar offer of a captain whose group-mate is already recruited. */
 public static final float ODDS_BOOST=3f;
 private static final long CHECK_MILLIS=2000L;
 private static long lastCheck;
 private CaptainGroups(){}

 public static final class Group{public String id,name,prefix,founding;public int[] members=new int[0];public String[] role=new String[0],line=new String[0];}
 public static final class State{public boolean founded;public Set<Integer> joined=new HashSet<Integer>();}
 /** A conversation that is owed: who joins, and whether this is the founding. */
 static final class Pending{final Group group;final List<Integer> who;final boolean founding;Pending(Group g,List<Integer> w,boolean f){group=g;who=w;founding=f;}}

 private static List<Group> groups;

 static List<Group> groups(){
  if(groups!=null)return groups;
  List<Group> list=new ArrayList<Group>();
  try{
   JSONArray all=Global.getSettings().loadJSON(CONFIG,MOD).getJSONArray("groups");
   for(int n=0;n<all.length();n++){
    JSONObject o=all.getJSONObject(n);Group g=new Group();
    g.id=o.getString("id");g.name=o.getString("name");g.prefix=o.optString("paintjobPrefix","");g.founding=o.optString("founding","");
    JSONArray ms=o.getJSONArray("members");List<Integer> idx=new ArrayList<Integer>();List<String> roles=new ArrayList<String>(),lines=new ArrayList<String>();
    for(int k=0;k<ms.length();k++){
     JSONObject m=ms.getJSONObject(k);int i=m.getInt("index");
     if(i<0||i>=CaptainRoster.NAMES.length)continue;
     idx.add(i);roles.add(m.optString("role",""));lines.add(m.optString("line",""));
    }
    g.members=new int[idx.size()];g.role=new String[idx.size()];g.line=new String[idx.size()];
    for(int k=0;k<idx.size();k++){g.members[k]=idx.get(k);g.role[k]=roles.get(k);g.line[k]=lines.get(k);}
    list.add(g);
   }
  }catch(Exception ex){Global.getLogger(CaptainGroups.class).warn("Could not read "+CONFIG,ex);}
  groups=list;return groups;
 }

 public static Group groupOf(int i){for(Group g:groups())for(int m:g.members)if(m==i)return g;return null;}
 static int slot(Group g,int i){for(int k=0;k<g.members.length;k++)if(g.members[k]==i)return k;return -1;}

 @SuppressWarnings("unchecked")
 static State state(Group g){
  Map<String,State> all=(Map<String,State>)Global.getSector().getPersistentData().get(KEY);
  if(all==null){all=new HashMap<String,State>();Global.getSector().getPersistentData().put(KEY,all);}
  State s=all.get(g.id);if(s==null){s=new State();all.put(g.id,s);}
  return s;
 }

 /**
  * Where a recruited captain is for the purpose of "together": the player's party (fleet or unassigned roster),
  * a Fleet Command autonomous fleet, or nowhere (not recruited, merged, departed or away on an upgrade).
  */
 static String place(int i){
  if(i<0||i>=CaptainRoster.NAMES.length||!LegendRecruitment.recruited(i)||NinthThroneCaptains.merged(i))return null;
  LegendState s=LegendRecruitment.state(i);if(s.departed||HeroUpgrades.away(i))return null;
  try{
   PersonAPI p=s.person;kete.fo.FleetCommand.State st=kete.fo.FleetCommand.state();
   if(p!=null&&p.getId()!=null&&st!=null)for(kete.fo.FleetCommand.Fleet f:st.fleets)
    if(f.active()&&(p.getId().equals(f.commanderId)||(f.captains!=null&&f.captains.containsValue(p.getId()))))return "fleet:"+f.id;
  }catch(RuntimeException|LinkageError ignored){}
  return "party";
 }

 static Map<String,List<Integer>> clusters(Group g){
  Map<String,List<Integer>> out=new LinkedHashMap<String,List<Integer>>();
  for(int m:g.members){String at=place(m);if(at==null)continue;List<Integer> l=out.get(at);if(l==null){l=new ArrayList<Integer>();out.put(at,l);}l.add(m);}
  return out;
 }

 /** The next conversation owed, or null. Pure apart from reading campaign state. */
 static Pending next(){
  for(Group g:groups()){
   State s=state(g);Map<String,List<Integer>> places=clusters(g);
   if(!s.founded){for(List<Integer> l:places.values())if(l.size()>=2)return new Pending(g,new ArrayList<Integer>(l),true);continue;}
   for(List<Integer> l:places.values()){
    boolean anchored=false;for(int m:l)if(s.joined.contains(m))anchored=true;
    if(!anchored)continue;
    for(int m:l)if(!s.joined.contains(m))return new Pending(g,Collections.singletonList(m),false);
   }
  }
  return null;
 }

 /** Records the conversation as done and unlocks the team paintjobs. */
 static void apply(Pending p){
  State s=state(p.group);s.founded=true;s.joined.addAll(p.who);
  unlock(p.group,s);
 }

 static void unlock(Group g,State s){
  if(g.prefix.length()==0)return;
  if(!Global.getSettings().getModManager().isModEnabled("MagicLib"))return;
  try{
   JSONArray rows=Global.getSettings().loadCSV(PAINTJOBS,MOD);
   for(int n=0;n<rows.length();n++){String id=rows.getJSONObject(n).optString("id","");if(id.startsWith(g.prefix))HeroLiveries.unlock(id);}
   unlockIndividual(g);
  }catch(Exception|LinkageError ex){Global.getLogger(CaptainGroups.class).warn("Could not unlock team paintjobs for "+g.id+"; will retry",ex);}
 }

 /** Unlocking the team colours also unlocks every member's individual colours (the starting livery and each upgrade stage). */
 private static void unlockIndividual(Group g){
  for(int member:g.members){
   if(member<0||member>=HeroCampaign.HERO.length||NinthThroneShips.isShip(HeroCampaign.HERO[member]))continue;
   HeroLiveries.unlock(HeroLiveries.paintjobId(member));
   for(HeroUpgradePlans.Plan plan:HeroUpgradePlans.ALL)if(plan.captain==member&&!NinthThroneShips.isShip(plan.hullId))HeroLiveries.unlock(HeroLiveries.upgradePaintjobId(plan));
  }
 }

 /** Re-applies paintjob unlocks for founded groups on load, so later-added team paintjobs and a late-installed library are covered. */
 public static void sync(){
  for(Group g:groups()){State s=state(g);if(s.founded)unlock(g,s);}
 }

 /** Bar-offer weight multiplier: more likely while another member of the group is already recruited. */
 public static float oddsBoost(int i){
  Group g=groupOf(i);if(g==null||LegendRecruitment.recruited(i))return 1f;
  for(int m:g.members)if(m!=i&&LegendRecruitment.recruited(m)&&!LegendRecruitment.state(m).departed)return ODDS_BOOST;
  return 1f;
 }

 /** Groups whose members start at this roster index (the Quiet Hours onward) only hint at their teammates; they are never named before they are met. */
 private static final int FIRST_HINT_ONLY=53;

 /** "Known associates" text: names and roles only, recruited or not. Null for captains outside a group. */
 public static String associates(int i){
  Group g=groupOf(i);if(g==null||g.members.length<2)return null;
  StringBuilder b=new StringBuilder();
  boolean hintsOnly=g.members[0]>=FIRST_HINT_ONLY;
  for(int k=0;k<g.members.length;k++){
   int m=g.members[k];if(m==i)continue;
   if(b.length()>0)b.append("; ");
   if(hintsOnly){ // newer groups: hint at who they run with, never name them
    String role=g.role[k].length()>0?g.role[k]:"another captain";
    b.append(LegendRecruitment.recruited(m)?"a "+role+" already in your fleet":"a "+role+" you have not met yet");
   }else{
    b.append(CaptainRoster.NAMES[m]);if(g.role[k].length()>0)b.append(", ").append(g.role[k]);
    b.append(LegendRecruitment.recruited(m)?" (recruited)":" (not yet found)");
   }
  }
  return hintsOnly?"Rumoured to run with others from "+g.name+": "+b+".":"Known associates in "+g.name+": "+b+".";
 }

 /** Shows at most one conversation, and only when nothing else is up. Cheap: checks every couple of seconds. */
 public static void advance(CampaignFleetAPI player){
  long now=System.currentTimeMillis();if(now-lastCheck<CHECK_MILLIS)return;lastCheck=now;
  CampaignUIAPI ui=Global.getSector().getCampaignUI();
  if(player==null||player.getBattle()!=null||ui.isShowingDialog()||ui.getCurrentCoreTab()!=null||ui.isShowingMenu())return;
  Pending p=next();if(p==null)return;
  if(ui.showInteractionDialog(new GroupDialog(p),player))apply(p);
 }
}
