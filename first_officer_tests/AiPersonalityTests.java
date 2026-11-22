package kete.fo;

import java.util.*;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.FullName;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.characters.PersonalityAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.DomDriver;

/** Issue #62: AI personalities (records, roster, invoke/detach) and the AI Ships tab split. Run from the repository root. */
public class AiPersonalityTests extends AiSubroutineTests {
 static final Map<String,Integer> where=new HashMap<String,Integer>();

 /** An AI core captain with a name, portrait, personality and memory, like the real thing. */
 static class Core{
  String first,last="",portrait,personality;final String coreType;final Map<String,Object> mem=new HashMap<String,Object>();final PersonAPI api;static int n;
  Core(String coreType,String first,String portrait,String personality){this.coreType=coreType;this.first=first;this.portrait=portrait;this.personality=personality;final String id="core"+(n++);
   MemoryAPI m=proxy(MemoryAPI.class,(a,t,x)->{if(a.equals("get"))return mem.get(x[0]);if(a.equals("getString"))return (String)mem.get(x[0]);if(a.equals("contains"))return mem.containsKey(x[0]);if(a.equals("set")){mem.put((String)x[0],x[1]);return null;}if(a.equals("unset")){mem.remove(x[0]);return null;}return null;});
   PersonalityAPI pa=proxy(PersonalityAPI.class,(a,t,x)->a.equals("getId")?this.personality:null);
   api=proxy(PersonAPI.class,(a,t,x)->{if(a.equals("getId"))return id;if(a.equals("isAICore"))return true;if(a.equals("getAICoreId"))return this.coreType;if(a.equals("getMemoryWithoutUpdate"))return m;
    if(a.equals("getNameString"))return (this.first+" "+this.last).trim();if(a.equals("getName"))return new FullName(this.first,this.last,FullName.Gender.ANY);if(a.equals("setName")){FullName f=(FullName)x[0];this.first=f.getFirst();this.last=f.getLast();return null;}
    if(a.equals("getPortraitSprite"))return this.portrait;if(a.equals("setPortraitSprite")){this.portrait=(String)x[0];return null;}if(a.equals("getPersonalityAPI"))return pa;if(a.equals("setPersonality")){this.personality=(String)x[0];return null;}return null;});}
 }
 static Core gamma(String name){return new Core("gamma_core",name,"graphics/portraits/core_generic.png","steady");}
 static Ship ship(String id,Core c){Ship s=new Ship(id,HullSize.CRUISER);s.captain=c==null?person(false):c.api;return s;}
 static void setup()throws Exception{
  AiVarietyTests.setup(false);
  world();AiPersonality.storage=id->where.containsKey(id)?where.get(id):AiSub.NOT_FOUND;where.clear();persistent.remove(AiPersonality.KEY);Core.n=0;
 }
 static AiPersonality.Person make(String coreType,String name,String portrait,String temperament){AiPersonality.Candidate c=new AiPersonality.Candidate();c.name=name;c.portrait=portrait;c.temperament=temperament;return AiPersonality.create(c,coreType);}
 static String gp(int i){return AiVariety.path("gamma",i);}

 static void classification()throws Exception{
  setup();
  Ship human=ship("human",null),ai=ship("ai",gamma("Old"));Ship auto=ship("auto",null);auto.automated=true;
  ok(!AiPersonality.isAiShip(human.api),"human-crewed ship is not an AI ship");
  ok(AiPersonality.isAiShip(ai.api),"AI core captain makes an AI ship");
  ok(AiPersonality.isAiShip(auto.api),"automated hull is an AI ship even without a core");
  ok(!AiPersonality.isAiShip(null),"null is not");
  // Every ship lands in exactly one tab list.
  CrewBoard board=new CrewBoard();
  List<?> humanTab=(List<?>)invoke(board,"ships"),aiTab=(List<?>)invoke(board,"aiShips");
  ok(humanTab.contains(human.api)&&!humanTab.contains(ai.api)&&!humanTab.contains(auto.api),"Fleet & Crew lists only human-crewed ships");
  ok(aiTab.contains(ai.api)&&aiTab.contains(auto.api)&&!aiTab.contains(human.api),"AI Ships lists automated and AI-captained ships");
  for(Object m:humanTab)ok(!aiTab.contains(m),"no ship is in both tabs");
 }
 static Object invoke(Object o,String name)throws Exception{java.lang.reflect.Method m=o.getClass().getDeclaredMethod(name);m.setAccessible(true);return m.invoke(o);}

 static void generating()throws Exception{
  setup();Random r=new Random(3);
  List<AiPersonality.Candidate> c=AiPersonality.candidates("gamma_core",r);
  ok(c.size()==3,"three candidates");Set<String> names=new HashSet<String>(),ports=new HashSet<String>();
  for(AiPersonality.Candidate k:c){names.add(k.name);ports.add(k.portrait);ok(k.portrait.startsWith(AiVariety.PREFIX+"gamma/"),"gamma candidates use gamma portraits");ok(k.temperament!=null&&k.temperament.equals(AiVariety.personalities.get(k.portrait.substring(k.portrait.lastIndexOf('/')+1))),"temperament comes from the approved portrait table");}
  ok(names.size()==3&&ports.size()==3,"candidates are distinct");
  for(AiPersonality.Candidate k:AiPersonality.candidates("alpha_core",r))ok(k.portrait.startsWith(AiVariety.PREFIX+"alpha/"),"alpha uses alpha portraits");
  for(AiPersonality.Candidate k:AiPersonality.candidates("seraph_core",r))ok(k.portrait==null&&k.temperament==null&&k.name!=null,"modded core type: a name only, own portrait and temperament kept");
  // Unused portraits and names come first, names never repeat while any remain.
  Set<String> used=new HashSet<String>();for(int i=1;i<=17;i++){AiPersonality.Person p=make("gamma_core","N"+i,gp(i),"steady");used.add(p.portrait);}
  for(AiPersonality.Candidate k:AiPersonality.candidates("gamma_core",r))ok(!used.contains(k.portrait),"unused portraits are offered while they remain");
  for(int i=0;i<NAMES_COUNT();i++)make("seraph_core",AiPersonality.NAMES[i],null,null);
  for(AiPersonality.Candidate k:AiPersonality.candidates("seraph_core",r))ok(!Arrays.asList(AiPersonality.NAMES).contains(k.name)&&k.name.endsWith(" 2"),"names stay unique after the pool is used up: "+k.name);
  Set<String> ids=new HashSet<String>();for(AiPersonality.Person p:AiPersonality.all())ok(ids.add(p.id),"ids are unique");
 }
 static int NAMES_COUNT(){return AiPersonality.NAMES.length;}

 static void invokeAndDetach()throws Exception{
  setup();
  Core core=gamma("Plain");Ship s=ship("ship_a",core);float credits=credits();Map<String,Float> cargo=new HashMap<String,Float>(commodities);
  AiPersonality.Person p=make("gamma_core","Verity",gp(19),"reckless");
  ok(AiPersonality.invoke(p.id,s.api)==null,"invoke succeeds");
  ok("Verity".equals(core.api.getNameString())&&gp(19).equals(core.portrait)&&"reckless".equals(core.personality),"core captain wears the personality: name, portrait, temperament");
  ok(AiPersonality.on(s.api)==p&&p.status.equals(AiPersonality.ACTIVE)&&"ship_a".equals(p.shipId),"record is active on the ship");
  ok(credits()==credits&&commodities.equals(cargo),"nothing is bought, consumed or added to cargo (no inventory item)");
  ok(AiPersonality.invoke(p.id,s.api)!=null,"a ship with a personality cannot take another");
  ok(AiPersonality.detach(s.api)==null&&"Plain".equals(core.api.getNameString())&&"graphics/portraits/core_generic.png".equals(core.portrait)&&"steady".equals(core.personality),"detach restores the core's own name, portrait and temperament");
  ok(p.status.equals(AiPersonality.ROSTER)&&p.shipId==null&&AiPersonality.get(p.id)==p&&AiPersonality.on(s.api)==null,"detach returns it to the roster; nothing deleted");
  ok(core.mem.isEmpty(),"no personality memory is left on the core");
  ok(AiPersonality.detach(s.api)!=null,"detaching a ship without one is refused");
  ok(AiPersonality.invoke(p.id,s.api)==null&&"Verity".equals(core.api.getNameString()),"the same personality can be invoked again");
  ok(told("Verity")&&told("returned to the roster"),"player is told");
 }

 static void rules()throws Exception{
  setup();
  Core a=gamma("A"),b=gamma("B"),beta=new Core("beta_core","Beta","graphics/portraits/core_generic.png","steady");Ship sa=ship("sa",a),sb=ship("sb",b),sc=ship("sc",beta),none=ship("none",null);
  AiPersonality.Person p=make("gamma_core","Verity",gp(5),"steady");
  ok(AiPersonality.invoke(p.id,sa.api)==null,"invoked on ship a");
  String err=AiPersonality.invoke(p.id,sb.api);ok(err!=null&&err.contains("Already active on sa")&&"B".equals(b.api.getNameString()),"one ship at a time, and the message says where: "+err);
  ok(AiPersonality.invoke(p.id,sc.api)!=null&&AiPersonality.detach(sa.api)==null,"detach first");
  err=AiPersonality.invoke(p.id,sc.api);ok(err!=null&&err.contains("Gamma Core")&&"Beta".equals(beta.api.getNameString()),"compatibility is by core type: "+err);
  ok(AiPersonality.invoke(p.id,none.api)!=null,"a ship without an AI core cannot take a personality");
  ok(AiPersonality.invoke("nope",sa.api)!=null,"unknown id refused");
  ok(AiPersonality.invoke(p.id,sb.api)==null&&p.shipId.equals("sb"),"after detaching, another gamma ship can take it");
  ok(AiPersonality.compatible("gamma_core").contains(p)&&AiPersonality.compatible("beta_core").isEmpty()&&AiPersonality.compatible(null).isEmpty(),"roster lists personalities by core type");
  // Generate creates and invokes; a failed invoke leaves no stray record.
  AiPersonality.Candidate c=AiPersonality.candidates("gamma_core",new Random(1)).get(0);int before=AiPersonality.all().size();
  ok(AiPersonality.generate(c,sa.api)==null&&AiPersonality.all().size()==before+1&&AiPersonality.on(sa.api)!=null,"generate creates and invokes");
  ok(AiPersonality.generate(c,sa.api)!=null&&AiPersonality.all().size()==before+1,"refused generate (ship already has one) creates nothing");
  ok(AiPersonality.generate(c,none.api)!=null&&AiPersonality.all().size()==before+1,"generate on a ship without a core creates nothing");
  ok(AiPersonality.generate(null,sc.api)!=null,"no choice, no personality");
 }

 static void reconcileRules()throws Exception{
  setup();
  Core core=gamma("Old");Ship s=ship("ship",core);AiPersonality.Person p=make("gamma_core","Verity",gp(3),"cautious");AiPersonality.invoke(p.id,s.api);
  AiPersonality.reconcile();ok(AiPersonality.on(s.api)==p&&"Verity".equals(core.api.getNameString()),"reconcile keeps a healthy personality");
  core.first="Tampered";AiPersonality.reconcile();ok("Verity".equals(core.api.getNameString()),"overlay is reapplied if something else changes the name");
  // Core replaced by a fresh core person (removed and reinstalled): detached, not lost.
  Core fresh=gamma("Fresh");s.captain=fresh.api;messages.clear();AiPersonality.reconcile();
  ok(p.status.equals(AiPersonality.ROSTER)&&p.shipId==null&&AiPersonality.get(p.id)!=null&&"Fresh".equals(fresh.api.getNameString()),"replacing the core detaches the personality without losing it");ok(told("detached"),"player is told");
  ok(AiPersonality.invoke(p.id,s.api)==null&&"Verity".equals(fresh.api.getNameString()),"reinstalled hardware permits re-invocation");
  // Core type changed.
  Core beta=new Core("beta_core","BetaCore","graphics/portraits/core_generic.png","steady");s.captain=beta.api;AiPersonality.reconcile();
  ok(p.status.equals(AiPersonality.ROSTER)&&"BetaCore".equals(beta.api.getNameString())&&beta.mem.isEmpty(),"a different core type detaches and is left untouched");
  // Core removed entirely.
  AiPersonality.invoke(p.id,ship("x",null).api);s.captain=gamma("G2").api;
  Core g=gamma("G3");s.captain=g.api;AiPersonality.invoke(p.id,s.api);s.captain=person(false);AiPersonality.reconcile();
  ok(p.status.equals(AiPersonality.ROSTER)&&AiPersonality.get(p.id)!=null,"core removed entirely: detached");
 }

 static void lossAndStorage()throws Exception{
  setup();
  Core core=gamma("Old");Ship s=ship("lost_ship",core);AiPersonality.Person p=make("gamma_core","Verity",gp(3),"cautious");AiPersonality.invoke(p.id,s.api);
  fleet.remove(s.api);where.put("lost_ship",AiSub.NOT_FOUND);
  AiPersonality.reconcile();AiPersonality.reconcile();ok(p.status.equals(AiPersonality.ACTIVE)&&p.missing==2,"two bad checks change nothing");
  fleet.add(s.api);AiPersonality.reconcile();ok(p.missing==0&&p.status.equals(AiPersonality.ACTIVE),"ship reappearing resets the count");
  fleet.remove(s.api);where.put("lost_ship",AiSub.IN_STORAGE);for(int i=0;i<10;i++)AiPersonality.reconcile();ok(p.status.equals(AiPersonality.ACTIVE)&&p.shipId.equals("lost_ship"),"a stored ship keeps its personality");
  where.put("lost_ship",AiSub.UNKNOWN);for(int i=0;i<10;i++)AiPersonality.reconcile();ok(p.status.equals(AiPersonality.ACTIVE),"an unknown storage answer never changes anything");
  where.put("lost_ship",AiSub.NOT_FOUND);messages.clear();for(int i=0;i<3;i++)AiPersonality.reconcile();
  ok(p.status.equals(AiPersonality.ROSTER)&&p.shipId==null&&AiPersonality.get(p.id)==p,"after three missing checks the ship is lost and the personality survives on the roster");ok(told("survived the loss"),"player is told");
  // Subroutines are untouched by any of this (that is a separate change).
  setup();Core c2=gamma("Two");Ship s2=ship("s2",c2);AiSub.Record rec=AiSub.find(s2.api);days(5);rec=AiSub.find(s2.api);int sets=AiSub.state().records.size();float service=rec.service;String type=rec.coreType;
  AiPersonality.Person q=make("gamma_core","Q",gp(2),"steady");AiPersonality.invoke(q.id,s2.api);AiPersonality.reconcile();AiPersonality.detach(s2.api);
  ok(AiSub.state().records.size()==sets&&rec.service==service&&type.equals(rec.coreType)&&AiSub.find(s2.api)==rec,"Subroutine records are unchanged by invoking and detaching");
 }

 static void duplicateClaims()throws Exception{
  setup();
  Core a=gamma("A"),b=gamma("B");Ship sa=ship("sa",a),sb=ship("sb",b);AiPersonality.Person p=make("gamma_core","Verity",gp(3),"cautious");AiPersonality.invoke(p.id,sa.api);
  // Another captain carries the same id (for example a copied officer): the owner keeps it, the copy is cleaned.
  b.mem.put(AiPersonality.MEMO,p.id);b.first="Impostor";AiPersonality.reconcile();
  ok(!b.mem.containsKey(AiPersonality.MEMO)&&AiPersonality.on(sa.api)==p&&"Verity".equals(a.api.getNameString()),"only one ship can hold a personality");
  // An id with no record is cleared.
  b.mem.put(AiPersonality.MEMO,"aip_999");AiPersonality.reconcile();ok(!b.mem.containsKey(AiPersonality.MEMO),"orphaned personality id is cleared");
  ok(AiPersonality.on(sb.api)==null,"nothing active on ship b");
 }

 static void savedState()throws Exception{
  setup();
  Core core=gamma("Old");Ship s=ship("s",core);AiPersonality.Person p=make("gamma_core","Verity",gp(3),"cautious");AiPersonality.invoke(p.id,s.api);make("beta_core","Spare",null,null);
  XStream x=new XStream(new DomDriver());x.allowTypesByWildcard(new String[]{"kete.fo.**","java.util.**","java.lang.**"});
  AiPersonality.State back=(AiPersonality.State)x.fromXML(x.toXML(AiPersonality.state()));
  ok(back.people.size()==2&&back.next==3&&"Verity".equals(back.people.get(0).name)&&AiPersonality.ACTIVE.equals(back.people.get(0).status)&&"s".equals(back.people.get(0).shipId),"save round trip keeps roster, ids and assignments");
  persistent.put(AiPersonality.KEY,back);ok(AiPersonality.get(p.id).name.equals("Verity")&&AiPersonality.on(s.api)!=null,"a reloaded record is still the authority");
  AiPersonality.State old=new AiPersonality.State();old.people=null;persistent.put(AiPersonality.KEY,old);ok(AiPersonality.state().people!=null,"damaged state is repaired");
  for(int i=0;i<30;i++)AiPersonality.note(p,"e"+i);ok(p.history.size()==20&&p.history.get(19).equals("e29"),"history is capped at 20");
 }

 static Ship autoShip(String id){Ship s=new Ship(id,HullSize.CRUISER);s.automated=true;s.captain=person(true);return s;}
 static void cores()throws Exception{
  setup();
  AiCores.factory=id->new Core(id,"Fresh "+id,"graphics/portraits/core_generic.png","steady").api;
  AiCores.knownIds=()->new ArrayList<String>(Arrays.asList("gamma_core","beta_core","alpha_core","omega_core","seraph_core"));
  ok(AiCores.available().size()==2&&AiCores.count("gamma_core")==5&&AiCores.count("omega_core")==0,"cargo cores are listed with counts, empty types are not");
  commodities.put("seraph_core",2f);ok(AiCores.available().size()==3&&"Seraph Core".equals(AiCores.available().get(2).name),"modded core types in cargo are listed");
  Ship s=autoShip("auto1");
  ok(AiCores.install(s.api,"gamma_core")==null,"install on an automated ship succeeds");
  ok(AiSub.eligibleShip(s.api)&&"gamma_core".equals(s.captain.getAICoreId())&&commodities.get("gamma_core")==4f,"the core becomes captain and one is taken from cargo");ok(told("installed"),"player is told");
  float gammas=commodities.get("gamma_core");
  ok(AiCores.install(s.api,"beta_core").contains("Remove the installed")&&commodities.get("beta_core")==5f&&commodities.get("gamma_core")==gammas,"a ship with a core must have it removed first; nothing consumed");
  Ship human=new Ship("human",HullSize.CRUISER);human.captain=person(true);
  ok(AiCores.install(human.api,"gamma_core")!=null&&commodities.get("gamma_core")==gammas,"human-crewed ships cannot take a core");
  Ship officer=autoShip("officer");officer.captain=person(false);
  ok(AiCores.install(officer.api,"gamma_core").contains("officer")&&officer.captain.getAICoreId()==null,"an officer is never replaced by a core");
  Ship other=autoShip("other");
  commodities.put("junk",4f);ok(AiCores.install(other.api,"junk").contains("not an AI core")&&AiCores.install(other.api,"not_a_core")!=null&&AiCores.install(null,"gamma_core")!=null,"non-cores and no ship are refused");
  ok(AiCores.install(other.api,"omega_core").contains("no Omega Core")&&AiCores.install(other.api,"gamma_core")==null,"a core you do not have is refused; one you have works");
  commodities.put("beta_core",0f);ok(AiCores.install(autoShip("o2").api,"beta_core")!=null,"zero in cargo refused");
  AiCores.factory=id->{throw new RuntimeException("boom");};float before=commodities.get("gamma_core");
  ok(AiCores.install(other.api,"gamma_core")!=null&&commodities.get("gamma_core")==before,"a failing factory consumes nothing");
  AiCores.factory=id->person(false);ok(AiCores.install(autoShip("o3").api,"gamma_core")!=null&&commodities.get("gamma_core")==before,"a captain that is not a core is rejected, nothing consumed");
  AiCores.factory=id->new Core(id,"Fresh","graphics/portraits/core_generic.png","steady").api;
  // Remove: returns the core, detaches the personality, keeps subroutines.
  AiPersonality.Person p=make("gamma_core","Verity",gp(4),"steady");days(3);int sets=AiSub.state().records.size();
  ok(AiPersonality.invoke(p.id,s.api)==null&&"Verity".equals(s.captain.getNameString()),"personality invoked on the installed core");
  float stock=commodities.get("gamma_core");
  ok(AiCores.remove(s.api)==null&&commodities.get("gamma_core")==stock+1,"removing returns the core to cargo");
  ok(s.captain==null&&!AiSub.eligibleShip(s.api)&&p.status.equals(AiPersonality.ROSTER)&&AiPersonality.get(p.id)==p,"the ship has no captain and the personality is back on the roster");
  ok(AiSub.state().records.size()==sets,"subroutine records are preserved when the core is removed");
  ok(AiCores.remove(s.api)!=null&&AiCores.remove(null)!=null,"nothing to remove is refused");
  commodities.put("alpha_core",1f);ok(AiCores.install(s.api,"alpha_core")==null&&"alpha_core".equals(s.captain.getAICoreId()),"a different core type can then be installed");
  Ship cargoLess=autoShip("nocargo");persistent.remove("x");
  String src=new String(java.nio.file.Files.readAllBytes(new java.io.File("src/kete/fo/CrewBoard.java").toPath()),"UTF-8");
  ok(src.contains("aic:install:")&&src.contains("aic:remove")&&src.contains("Invoked personalities")&&src.contains("Available personalities")&&src.contains("AI cores in cargo"),"Intel screen shows core install/remove and both personality lists");
 }

 static void tabs()throws Exception{
  String src=new String(java.nio.file.Files.readAllBytes(new java.io.File("src/kete/fo/CrewBoard.java").toPath()),"UTF-8");
  ok(src.contains("\"tab:ai\"")&&src.contains("\"AI Ships\"")&&src.contains("createAiDescription"),"AI Ships tab is wired");
  int fleet=src.indexOf("private void createFleetDescription"),ai=src.indexOf("private void createAiDescription"),next=src.indexOf("private void personalityLine");
  ok(!src.substring(fleet,ai).contains("aiPanel(right"),"Fleet & Crew no longer shows the AI panel");
  ok(src.substring(ai,next).contains("aiPanel(right")||src.contains("aiPanel(right,ship,buttons)"),"AI Ships shows the subroutine panel");
 }

 public static void main(String[] args)throws Exception{
  init();classification();generating();invokeAndDetach();rules();reconcileRules();lossAndStorage();duplicateClaims();savedState();tabs();cores();
  System.out.println("PASS: "+checks+" ai personality checks");
 }
}
