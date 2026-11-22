package kete.fo;

import java.util.*;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.DomDriver;

/** Issue 53: officer history keeps the recruitment record and the three most recent other entries. */
public class HistoryRetentionTests extends CrewHubTests {
 static long seq=0;
 /** Writes an entry straight into the saved state with an explicit time, as an old save would hold it. */
 static CrewHistory.Entry put(String id,String kind,long time,boolean dated,String... people){
  CrewHistory.State s=CrewHistory.state();CrewHistory.Entry e=new CrewHistory.Entry();e.id=id;e.kind=kind;e.title=id;e.timestamp=time;e.dated=dated;e.sequence=++seq;e.date=dated?"d"+time:"Earlier record - date not retained";
  for(String p:people){e.participants.add(p);CrewHistory.Profile pr=s.profiles.get(p);if(pr!=null&&!pr.entries.contains(id))pr.entries.add(id);}
  e.lines.add("text "+id);s.entries.put(id,e);return e;
 }
 static Set<String> keys(String person){Set<String> ids=new LinkedHashSet<String>();for(CrewHistory.Entry e:CrewHistory.entries(person,null))ids.add(e.id);return ids;}
 static Set<String> set(String... ids){return new LinkedHashSet<String>(Arrays.asList(ids));}

 static void retention(){
  resetHub();Plugin.Officer a=person("Ann",Role.REPAIRS);Plugin.state().roster.add(a);CrewHistory.recruited(a);String id=CrewHistory.id(a);
  ok(keys(id).size()==1&&CrewHistory.entries(id,"recruitment").size()==1,"a new officer has just the recruitment record");
  for(int i=1;i<=2;i++)put("ev"+i,"event",100+i,true,id);CrewHistory.compact();
  ok(keys(id).equals(set("recruit:"+id,"ev2","ev1")),"fewer than three events: all are kept ("+keys(id)+")");
  for(int i=3;i<=7;i++)put("ev"+i,"event",100+i,true,id);
  CrewHistory.compact();
  Set<String> got=keys(id);
  ok(got.size()==4&&got.contains("recruit:"+id)&&got.contains("ev7")&&got.contains("ev6")&&got.contains("ev5"),"recruitment plus the three most recent events remain: "+got);
  ok(!CrewHistory.state().entries.containsKey("ev1")&&!CrewHistory.state().entries.containsKey("ev4"),"older entries are deleted from the saved data, not just hidden");
  ok(CrewHistory.state().profiles.get(id).entries.size()==4&&CrewHistory.state().profiles.get(id).entries.containsAll(got),"the officer's own list matches the retained entries");
  ok(CrewHistory.entries(id,"recruitment").size()==1,"the recruitment record is never pruned and does not count toward the three");
  Set<String> before=keys(id);int size=CrewHistory.state().entries.size();CrewHistory.compact();CrewHistory.compact();
  ok(keys(id).equals(before)&&CrewHistory.state().entries.size()==size,"compacting again changes nothing");
 }

 static void ordering(){
  resetHub();Plugin.Officer a=person("Bea",Role.HELM);Plugin.state().roster.add(a);CrewHistory.recruited(a);String id=CrewHistory.id(a);
  // Insertion order is the opposite of event order, and undated earlier records are the oldest of all.
  put("newest","event",900,true,id);put("undated1","legacy",0,false,id);put("old","event",100,true,id);put("middle","event",500,true,id);put("undated2","legacy",0,false,id);put("second","event",800,true,id);
  CrewHistory.compact();
  ok(keys(id).equals(set("recruit:"+id,"newest","second","middle")),"retention follows event time, not insertion order: "+keys(id));
  ok(!keys(id).contains("old")&&!keys(id).contains("undated1")&&!keys(id).contains("undated2"),"older and undated records are the ones removed");
  resetHub();Plugin.Officer c=person("Cal",Role.HELM);Plugin.state().roster.add(c);CrewHistory.recruited(c);String cid=CrewHistory.id(c);
  put("u1","legacy",0,false,cid);put("u2","legacy",0,false,cid);put("u3","legacy",0,false,cid);put("u4","legacy",0,false,cid);put("dated","event",50,true,cid);CrewHistory.compact();
  ok(keys(cid).contains("dated")&&keys(cid).size()==4&&!keys(cid).contains("u1"),"a dated event outranks undated records, and the oldest undated one goes first: "+keys(cid));
 }

 static void onRecord(){
  resetHub();Plugin.Officer a=person("Dot",Role.SCIENCE);Plugin.state().roster.add(a);CrewHistory.recruited(a);String id=CrewHistory.id(a);
  for(int i=1;i<=6;i++){CrewHistory.record(a,"event","E"+i,"text "+i,"rec:"+i);ok(keys(id).size()<=1+CrewHistory.RETAINED,"never more than recruitment plus three after recording event "+i);}
  Set<String> ids=keys(id);ok(ids.contains("rec:6")&&ids.contains("rec:5")&&ids.contains("rec:4")&&ids.contains("recruit:"+id)&&ids.size()==4,"the newest records are the ones kept: "+ids);
  ok(CrewHistory.state().entries.size()==4,"pruned records are gone from the global store too");
 }

 static void shared(){
  resetHub();Plugin.Officer a=person("Eve",Role.HELM),b=person("Fay",Role.SCIENCE);Plugin.state().roster.add(a);Plugin.state().roster.add(b);CrewHistory.recruited(a);CrewHistory.recruited(b);String x=CrewHistory.id(a),y=CrewHistory.id(b);
  put("shared","event",10,true,x,y);for(int i=1;i<=3;i++)put("a"+i,"event",100+i,true,x);
  CrewHistory.compact();
  ok(!keys(x).contains("shared")&&keys(y).contains("shared"),"an entry one officer no longer keeps stays for the officer who does");
  ok(CrewHistory.state().entries.get("shared").participants.equals(Arrays.asList(y)),"the pruned officer is removed from the shared entry's participants");
  for(int i=1;i<=3;i++)put("b"+i,"event",200+i,true,y);
  CrewHistory.compact();
  ok(!CrewHistory.state().entries.containsKey("shared"),"an entry nobody keeps is deleted");
  put("fleet","legacy",1,false);CrewHistory.compact();
  ok(CrewHistory.state().entries.containsKey("fleet"),"entries not tied to any officer are left alone");
 }

 static void independentState(){
  resetHub();Plugin.Officer a=person("Gus",Role.ENGINEERING);Plugin.state().roster.add(a);CrewHistory.recruited(a);String id=CrewHistory.id(a);a.advancement=2;a.ship="ship_1";
  int roster=Plugin.state().roster.size();String background=a.background,biography=CrewHistory.biography(a);Plugin.Pool pool=new Plugin.Pool();Plugin.state().pools.put("keep",pool);
  for(int i=1;i<=9;i++)put("x"+i,"event",i,true,id);CrewHistory.compact();
  ok(a.advancement==2&&"ship_1".equals(a.ship)&&Plugin.state().roster.size()==roster&&Plugin.state().roster.contains(a),"officer stats, assignment and roster are untouched");
  ok(background.equals(a.background)&&biography.equals(CrewHistory.biography(a))&&Plugin.state().pools.get("keep")==pool,"background, biography and other saved state are untouched");
  ok(CrewHistory.state().profiles.get(id)!=null&&CrewHistory.state().profiles.get(id).joined,"the profile itself is kept");
 }

 static void noRecreation(){
  resetHub();Plugin.Officer a=person("Hal",Role.HELM);Plugin.state().roster.add(a);CrewHistory.recruited(a);String id=CrewHistory.id(a);
  put("named-conversation:0","conversation",1,false,id);put("dossier-conversation:evt","conversation",2,false,id);
  for(int i=1;i<=3;i++)put("n"+i,"event",100+i,true,id);
  CrewHistory.compact();
  CrewHistory.State s=CrewHistory.state();
  ok(!s.entries.containsKey("named-conversation:0")&&!s.entries.containsKey("dossier-conversation:evt"),"old conversation records are pruned");
  ok(s.pruned.contains("named-conversation:0")&&s.pruned.contains("dossier-conversation:evt"),"pruned conversation records are remembered so they are not re-imported");
  ok(CrewHistory.add("named-conversation:0","conversation","again",Arrays.asList(id),Arrays.asList("again"),null,false)==null&&!s.entries.containsKey("named-conversation:0"),"a pruned conversation record is not recreated");
  int count=s.entries.size();CrewHistory.migrate();CrewHistory.migrate();ok(s.entries.size()==count&&CrewHistory.state()==s,"repeated migration (every load) does not bring pruned records back");
  ok(s.pruned.size()==2,"the memory of pruned records stays small: only conversation keys are remembered");
  CrewHistory.add("one-off","event","t",Arrays.asList(id),Arrays.asList("l"),null,true);CrewHistory.compact();
  ok(!s.pruned.contains("n1")&&!s.pruned.contains("ev"),"ordinary entries are never tombstoned");
 }

 static void saveAndLoad(){
  resetHub();Plugin.Officer a=person("Ida",Role.REPAIRS);Plugin.state().roster.add(a);CrewHistory.recruited(a);String id=CrewHistory.id(a);
  for(int i=1;i<=8;i++)put("s"+i,"event",i,true,id);put("named-conversation:1","conversation",0,false,id);CrewHistory.compact();
  XStream x=new XStream(new DomDriver());x.allowTypesByWildcard(new String[]{"kete.fo.**","java.util.**","java.lang.**"});
  String xml=x.toXML(CrewHistory.state());CrewHistory.State copy=(CrewHistory.State)x.fromXML(xml);persistent.put(CrewHistory.KEY,copy);
  ok(keys(id).size()==4&&copy.pruned.contains("named-conversation:1"),"the trimmed history and the pruned memory survive save and load");
  CrewHistory.compact();ok(keys(id).size()==4,"compacting after load changes nothing");
  // A save written before this change has no pruned set at all.
  copy.pruned=null;for(int i=20;i<=24;i++)put("o"+i,"event",i,true,id);
  CrewHistory.compact();ok(keys(id).size()==4&&CrewHistory.state().pruned!=null,"an older save with no pruned set loads and compacts safely");
  CrewHistory.State old=CrewHistory.state();old.pruned=null;CrewHistory.record(a,"event","New","new text","rec:new");ok(keys(id).size()==4&&keys(id).contains("rec:new"),"recording works on an older save too");
 }

 static void loadMigration(){
  resetHub();Plugin.Officer a=person("Jo",Role.HELM);Plugin.state().roster.add(a);CrewHistory.recruited(a);String id=CrewHistory.id(a);
  for(int i=1;i<=30;i++)put("old"+i,"event",i,true,id);
  ok(keys(id).size()==31,"a long saved history exists before loading");
  CrewHistory.state().profiles.get(id).entries.add("ghost-from-old-save");
  CrewHistory.migrate();
  ok(!CrewHistory.state().profiles.get(id).entries.contains("ghost-from-old-save"),"stale references to entries that no longer exist are cleaned up");
  ok(keys(id).equals(set("recruit:"+id,"old30","old29","old28")),"the load-time migration compacts an existing long history: "+keys(id));
  int n=CrewHistory.state().entries.size();CrewHistory.migrate();ok(CrewHistory.state().entries.size()==n,"migrating again changes nothing");
 }

 static void displayText(){
  try{String view=new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("src/kete/fo/CrewRosterView.java")),"UTF-8");
   ok(!view.contains("\"Recorded battles: \"")&&view.contains("Battles in recent history"),"the profile no longer claims a full battle count, only the retained ones");
   ok(view.contains("three most recent events"),"the empty diary message explains the retention rule");
  }catch(Exception e){ok(false,"read CrewRosterView");}
 }

 static void bigSave(){
  resetHub();List<Plugin.Officer> officers=new ArrayList<Plugin.Officer>();for(int o=0;o<6;o++){Plugin.Officer p=person("Big"+o,Role.values()[o%Role.values().length]);Plugin.state().roster.add(p);CrewHistory.recruited(p);officers.add(p);}
  for(int i=0;i<400;i++)put("bulk"+i,i%7==0?"battle":"event",i,true,CrewHistory.id(officers.get(i%6)),CrewHistory.id(officers.get((i+1)%6)));
  CrewHistory.compact();
  boolean ok=true;for(Plugin.Officer o:officers)if(keys(CrewHistory.id(o)).size()>1+CrewHistory.RETAINED)ok=false;
  ok(ok,"a long saved history is compacted on load to recruitment plus three per officer");
  ok(CrewHistory.state().entries.size()<=6*(1+CrewHistory.RETAINED),"total stored history is bounded by officers x four: "+CrewHistory.state().entries.size());
  for(Plugin.Officer o:officers){CrewHistory.Profile p=CrewHistory.state().profiles.get(CrewHistory.id(o));ok(CrewHistory.state().entries.keySet().containsAll(p.entries),"no dangling references in "+o.person.getNameString()+"'s list");}
 }

 public static void main(String[] args){try{setup();retention();ordering();onRecord();shared();independentState();noRecreation();saveAndLoad();loadMigration();displayText();bigSave();System.out.println("PASS: "+checks+" officer history retention checks");}catch(Exception e){throw new RuntimeException(e);}}
}
