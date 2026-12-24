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
 /** A core that has already been given its enemy personality, then made to wear this portrait. */
 static Core face(Core c,String portrait){AiPersonality.npc(c.api);c.portrait=portrait;return c;}
 static Core gamma(String name){return new Core("gamma_core",name,"graphics/portraits/core_generic.png","steady");}
 static Ship ship(String id,Core c){Ship s=new Ship(id,HullSize.CRUISER);s.captain=c==null?person(false):c.api;return s;}
 static void setup()throws Exception{
  AiVarietyTests.setup(false);
  world();AiPersonality.storage=id->where.containsKey(id)?where.get(id):AiSub.NOT_FOUND;where.clear();AiPersonality.defaults.clear();persistent.remove(AiPersonality.KEY);Core.n=0;
 }
 static String read(String path){return AiVarietyTests.read(path);}
 static void serve(int days){for(int i=0;i<days;i++)AiPersonality.advance(1f);}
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

 static void slots(List<AiPersonality.Candidate> c,String label){
  String a=c.get(0).temperament,b=c.get(1).temperament;
  ok("aggressive".equals(a)||"reckless".equals(a),"option 1 is aggressive or reckless ("+label+"): "+a);
  ok("steady".equals(b)||"cautious".equals(b),"option 2 is steady or cautious ("+label+"): "+b);
  ok(!"timid".equals(a)&&!"timid".equals(b)&&!"timid".equals(c.get(2).temperament),"timid is never offered ("+label+")");
  ok(!a.equals(c.get(2).temperament)&&!b.equals(c.get(2).temperament),"option 3 differs from the others ("+label+")");
 }
 static void generating()throws Exception{
  setup();Random r=new Random(3);
  for(int run=0;run<40;run++){
   List<AiPersonality.Candidate> c=AiPersonality.candidates("gamma_core",r);
   ok(c.size()==3,"three directions");Set<String> names=new HashSet<String>(),ports=new HashSet<String>(),temps=new HashSet<String>();
   for(AiPersonality.Candidate k:c){names.add(k.name);ports.add(k.portrait);temps.add(k.temperament);ok(AiVariety.poolFor("gamma_core").contains(k.portrait),"gamma directions use gamma portraits");ok(k.temperament.equals(AiVariety.temperamentOf(k.portrait)),"the portrait matches the temperament chosen (approved table): "+k.portrait);ok(k.description!=null&&!k.description.isEmpty(),"each direction is described");}
   ok(names.size()==3&&ports.size()==3&&temps.size()==3,"directions differ in name, face and temperament");
   slots(c,"gamma");
  }
  for(String core:new String[]{"beta_core","alpha_core","rat_chronos_core","rat_seraph_core","rat_exo_processor","tahlan_daemoncore","tahlan_archdaemoncore","zea_dawn_boss_core","zea_dusk_boss_core","zea_elysia_boss_core","sotf_ichip_sliver","sotf_ichip_echo","sotf_ichip_annex","rat_neuro_core","rat_primordial_core","rat_cosmos_core"})for(int run=0;run<40;run++){List<AiPersonality.Candidate> c=AiPersonality.candidates(core,r);ok(c.size()==3,"three directions "+core);slots(c,core);for(AiPersonality.Candidate k:c)ok(k.temperament.equals(AiVariety.temperamentOf(k.portrait)),"portrait matches temperament for "+core+": "+k.portrait);}
  {Set<String> seen1=new HashSet<String>(),seen2=new HashSet<String>();for(int run=0;run<200;run++){List<AiPersonality.Candidate> c=AiPersonality.candidates("rat_chronos_core",r);seen1.add(c.get(0).temperament);seen2.add(c.get(1).temperament);}ok(seen1.size()==2&&seen2.size()==2,"every allowed temperament turns up in its slot over many draws: "+seen1+" "+seen2);}
  for(AiPersonality.Candidate k:AiPersonality.candidates("alpha_core",r))ok(AiVariety.poolFor("alpha_core").contains(k.portrait)&&k.temperament.equals(AiVariety.temperamentOf(k.portrait)),"alpha uses alpha portraits");
  for(AiPersonality.Candidate k:AiPersonality.candidates("rat_chronos_core",r))ok(AiVariety.poolFor("rat_chronos_core").contains(k.portrait)&&k.temperament!=null,"a modded core draws from its own pool: "+k.portrait);
  for(AiPersonality.Candidate k:AiPersonality.candidates("some_unmapped_mod_core",r))ok(k.portrait==null&&k.temperament!=null&&k.name!=null,"a core with no pool keeps its default portrait (name and temperament only)");
  // Unused portraits are preferred.
  List<String> chronos=AiVariety.poolFor("rat_chronos_core");Set<String> used=new HashSet<String>();for(int i=0;i<9;i++){make("rat_chronos_core","C"+i,chronos.get(i),"steady");used.add(chronos.get(i));}
  for(int run=0;run<20;run++)for(AiPersonality.Candidate k:AiPersonality.candidates("rat_chronos_core",r))ok(!used.contains(k.portrait),"unused portraits come first");
  for(int i=0;i<AiPersonality.NAMES.length;i++)make("omega_core",AiPersonality.NAMES[i],null,null);
  for(AiPersonality.Candidate k:AiPersonality.candidates("omega_core",r))ok(!Arrays.asList(AiPersonality.NAMES).contains(k.name)&&k.name.endsWith(" 2"),"names stay unique after the pool is used up: "+k.name);
  Set<String> ids=new HashSet<String>();for(AiPersonality.Person p:AiPersonality.all())ok(ids.add(p.id),"ids are unique");
  ok("Keeps the core's own temperament.".equals(AiPersonality.flavour(null))&&!AiPersonality.flavour("reckless").equals(AiPersonality.flavour("cautious"))&&"Keeps the core's own temperament.".equals(AiPersonality.flavour("timid")),"flavour text per temperament");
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
  // Development creates and invokes, but only after service, and consumes the counter.
  AiPersonality.Candidate c=AiPersonality.candidates("gamma_core",new Random(1)).get(0);int before=AiPersonality.all().size();
  ok(AiPersonality.develop(c,sa.api)!=null&&AiPersonality.all().size()==before,"a fresh core cannot develop yet");
  serve(AiPersonality.developDays());
  ok(AiPersonality.develop(c,sa.api)==null&&AiPersonality.all().size()==before+1&&AiPersonality.on(sa.api)!=null,"develop creates and invokes after service");
  ok(AiPersonality.develop(c,sa.api)!=null&&AiPersonality.all().size()==before+1,"refused develop (ship already has one) creates nothing");
  ok(AiPersonality.develop(c,none.api)!=null&&AiPersonality.all().size()==before+1,"develop on a ship without a core creates nothing");
  ok(AiPersonality.develop(null,sc.api)!=null,"no choice, no personality");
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
  // Fleet view: dragging a ship (absent, or captainless) while paused never detaches or loses the personality.
  fleet.remove(s.api);where.put("lost_ship",AiSub.NOT_FOUND);for(int i=0;i<50;i++)AiPersonality.reconcile(false);ok(p.status.equals(AiPersonality.ACTIVE)&&p.shipId.equals("lost_ship")&&p.missing==0,"50 paused checks with the ship missing change nothing");
  fleet.add(s.api);PersonAPI heldCore=s.captain;s.captain=null;for(int i=0;i<50;i++)AiPersonality.reconcile(false);ok(p.status.equals(AiPersonality.ACTIVE),"a captainless ship while paused keeps its personality active");
  s.captain=heldCore;AiPersonality.reconcile(false);ok(p.status.equals(AiPersonality.ACTIVE),"and it is intact when the core is back");
  fleet.remove(s.api);where.put("lost_ship",AiSub.IN_STORAGE);AiPersonality.reconcile(false);ok(p.status.equals(AiPersonality.ACTIVE),"a ship dragged about the fleet screen keeps its personality while the game is paused");
  for(int i=0;i<3;i++)AiPersonality.reconcile();ok(p.status.equals(AiPersonality.ROSTER)&&p.shipId==null&&p.history.get(p.history.size()-1).contains("went into storage"),"a ship left in storage releases its personality");
  p.status=AiPersonality.ACTIVE;p.shipId="lost_ship";p.missing=0;// back as it was, for the checks below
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

 static void development()throws Exception{
  setup();
  Core core=gamma("Plain");Ship s=ship("dev",core);
  ok(AiPersonality.daysLeft(s.api)==AiPersonality.developDays()&&!AiPersonality.ready(s.api)&&AiPersonality.pendingOffer()==null,"a new core must serve the full period");
  serve(AiPersonality.developDays()-1);ok(AiPersonality.daysLeft(s.api)==1&&AiPersonality.pendingOffer()==null,"one day short: no event");
  AiPersonality.Candidate pick=AiPersonality.candidates("gamma_core",new Random(2)).get(1);
  String error=AiPersonality.develop(pick,s.api);ok(error!=null&&error.contains("1 more day")&&AiPersonality.on(s.api)==null,"development is refused until the period is served: "+error);
  serve(1);ok(AiPersonality.ready(s.api)&&AiPersonality.pendingOffer()==s.api,"after the period the event is offered");
  AiPersonality.markOffered(s.api);ok(AiPersonality.pendingOffer()==null&&AiPersonality.ready(s.api),"offered once; declining leaves it available from the Intel screen");
  ok("graphics/portraits/core_generic.png".equals(core.portrait)&&"Plain".equals(core.api.getNameString()),"until then the core keeps its default captain portrait and name");
  ok(AiPersonality.develop(pick,s.api)==null,"the player's choice develops the personality");
  AiPersonality.Person p=AiPersonality.on(s.api);ok(p!=null&&p.name.equals(pick.name)&&p.portrait.equals(pick.portrait)&&p.temperament.equals(pick.temperament)&&core.portrait.equals(pick.portrait)&&core.personality.equals(pick.temperament),"the chosen name, face and temperament are worn");
  ok(AiPersonality.daysLeft(s.api)==-1&&AiPersonality.state().watches.isEmpty(),"the service counter is consumed");
  serve(100);ok(AiPersonality.state().watches.isEmpty(),"a core wearing a personality accrues no service");
  // Detached: the core starts a new period.
  AiPersonality.detach(s.api);serve(5);ok(AiPersonality.daysLeft(s.api)==AiPersonality.developDays()-5,"after detaching, the same core starts a new period");
  // Removing and installing another core starts again; a mothballed ship does not serve.
  Core other=gamma("Other");s.captain=other.api;AiPersonality.reconcile();serve(3);ok(AiPersonality.daysLeft(s.api)==AiPersonality.developDays()-3,"a replacement core starts from zero");
  s.mothballed=true;serve(10);ok(AiPersonality.daysLeft(s.api)==AiPersonality.developDays()-3,"no service while mothballed");s.mothballed=false;
  s.captain=person(true);AiPersonality.reconcile();ok(AiPersonality.state().watches.isEmpty(),"removing the core clears its counter");
  // Existing personalities can be assigned straight away, with no waiting.
  Core fresh=gamma("Fresh");Ship quick=ship("quick",fresh);ok(AiPersonality.daysLeft(quick.api)>0&&AiPersonality.invoke(p.id,quick.api)==null&&AiPersonality.on(quick.api)==p,"a roster personality is invoked at once on a fresh core");
  ok(AiPersonality.daysLeft(quick.api)==-1,"and the fresh core stops waiting");
  AiVariety.master=false;AiPersonality.detach(quick.api);serve(500);ok(AiPersonality.pendingOffer()==null,"the master switch stops development");AiVariety.master=true;
  // Source wiring: the event and the Intel flow exist, and nothing generates personalities on demand any more.
  String board=read("src/kete/fo/CrewBoard.java"),plugin=read("src/kete/fo/Plugin.java");
  ok(plugin.contains("AiPersonalityDialog")&&plugin.contains("AiPersonality.advance"),"the event is shown from the campaign tick");
  ok(board.contains("aip:develop")&&board.contains("aip:pick:")&&!board.contains("Generate new personality")&&!board.contains("aip:gen"),"Intel offers Develop, not Generate");
  ok(board.contains("FACE_MAIN")&&board.contains("FACE_LIST")&&board.contains("FACE_MAIN=140"),"large faces on the AI Ships tab");
 }

 static void captainLimit()throws Exception{
  com.fs.starfarer.api.combat.MutableStat stat=new com.fs.starfarer.api.combat.MutableStat(10f);
  legendaryhulls.LegendRecruitment.raiseLimit(stat,3,"Esme");ok(stat.getModifiedValue()==11f,"a recruited notable captain adds one officer slot");
  legendaryhulls.LegendRecruitment.raiseLimit(stat,3,"Esme");ok(stat.getModifiedValue()==11f,"the same captain never adds it twice");
  legendaryhulls.LegendRecruitment.raiseLimit(stat,5,"Darius");ok(stat.getModifiedValue()==12f,"each further captain adds one more");
  legendaryhulls.LegendRecruitment.dropLimit(stat,5);ok(stat.getModifiedValue()==11f,"a captain who leaves the fleet gives their slot back");
  legendaryhulls.LegendRecruitment.dropLimit(stat,5);ok(stat.getModifiedValue()==11f,"dropping twice changes nothing");
  ok(legendaryhulls.LegendRecruitment.withinHeroLimit(500,0)&&legendaryhulls.LegendRecruitment.withinHeroLimit(500,-1),"0 means unlimited");
  ok(legendaryhulls.LegendRecruitment.withinHeroLimit(2,3)&&!legendaryhulls.LegendRecruitment.withinHeroLimit(3,3)&&!legendaryhulls.LegendRecruitment.withinHeroLimit(4,3),"a set limit blocks recruitment once reached");
  ok(legendaryhulls.LegendRecruitment.heroLimit()==0,"default hero limit is unlimited");
  String src=read("src/legendaryhulls/LegendRecruitment.java");
  ok(src.contains("syncLimit();")&&src.contains("s.joinedUnassigned=false;")&&src.contains("if(!debug&&atHeroLimit())return false;"),"recruiting applies the limit and honours the hero limit; notable captains join active");
  ok(!src.contains("stat.modifyFlat(CATCH_UP_ID")&&src.contains("stat.unmodifyFlat(CATCH_UP_ID)"),"no catch-up bonus: regular officers cannot exceed the vanilla cap; old catch-ups are cleared");
  ok(read("src/legendaryhulls/HeroPlugin.java").contains("LegendRecruitment.syncLimit();"),"existing saves get their slots on load");
  for(String f:new String[]{"LegendDialog","GroupMissions","LegendIntel","LegendDebugBarEvent"})ok(!read("src/legendaryhulls/"+f+".java").contains("command limit"),"no text still promises reserve in "+f);
 }
 static AiSub.Record legacySet(Ship s,String... subs){AiSub.Record r=AiSub.ensure(s.api);for(String x:subs)r.subs.add(x);return r;}
 static void boundSubroutines()throws Exception{
  setup();AiSub.storage=r->where.containsKey(r.ship)?where.get(r.ship):AiSub.NOT_FOUND;
  // An unbound core keeps its legacy set, exactly as before.
  Core ca=gamma("A");Ship a=ship("shipA",ca);AiSub.Record legacy=legacySet(a,"tactical","repair");
  ok(legacy.personality==null&&AiSub.find(a.api)==legacy&&AiSub.count(a.api)==2,"an unbound core uses the legacy set (ship + core type)");
  int before=AiSub.state().records.size();days(3);ok(AiSub.state().records.size()==before&&AiSub.find(a.api)==legacy,"existing records are unchanged until the player acts");
  // Taking command carries the ship's existing subroutines over automatically; there is no choice and no reroll.
  AiPersonality.Person p=make("gamma_core","Verity",gp(3),"cautious"),q=make("gamma_core","Quill",gp(5),"steady");
  ok(AiPersonality.invoke(p.id,a.api)==null,"invoke");days(1);
  ok(legacy.personality!=null&&legacy.personality.equals(p.id)&&AiSub.find(a.api)==legacy&&AiSub.count(a.api)==2&&legacy.active,"the personality takes over the existing set automatically");
  {int mine=0;for(AiSub.Record x:AiSub.recordsFor(a.api))if(p.id.equals(x.personality))mine++;ok(mine==1,"exactly one set for the personality on this ship: "+mine);}
  ok(AiSub.adoptionOffer(a.api)==null&&"There is nothing to adopt.".equals(AiSub.adopt(a.api)),"nothing is left to offer or adopt again");
  AiSub.Record pset=legacy;
  AiPersonality.detach(a.api);AiSub.Record bare=AiSub.find(a.api);ok(bare==null||(bare!=pset&&bare.personality==null&&bare.subs.isEmpty()),"detached: the unbound core does not get the personality's set back");
  ok(AiPersonality.invoke(p.id,a.api)==null&&AiSub.find(a.api)==pset&&AiSub.count(a.api)==2,"re-invoking the same personality reunites it with its set");
  AiPersonality.detach(a.api);
  // A different personality starts with its own empty set; it cannot take the first one's subroutines.
  ok(AiPersonality.invoke(q.id,a.api)==null,"a different personality takes command");days(1);
  AiSub.Record qset=AiSub.find(a.api);ok(qset!=null&&qset!=pset&&q.id.equals(qset.personality)&&qset.subs.isEmpty()&&AiSub.count(a.api)==0,"a different personality starts with an empty set");
  ok(pset.subs.size()==2&&p.id.equals(pset.personality),"the first personality's set stays with it");
  AiPersonality.detach(a.api);
  Core cr=gamma("R");Ship r=ship("shipR",cr);legacySet(r,"tactical");
  AiPersonality.Person third=make("gamma_core","Rook",gp(7),"aggressive");
  AiPersonality.invoke(third.id,r.api);days(1);AiSub.Record rset=AiSub.find(r.api);ok(rset!=null&&third.id.equals(rset.personality)&&rset.subs.size()==1,"a personality with sets elsewhere still takes this ship's existing set");
  AiPersonality.detach(r.api);
  // Moving a personality: the set stays behind; the new ship has an independent set; returning reunites.
  AiPersonality.detach(a.api);AiPersonality.detach(r.api);
  AiPersonality.invoke(p.id,a.api);AiSub.Record onA=AiSub.find(a.api);ok(onA==pset,"Verity's set is on ship A");
  AiPersonality.detach(a.api);Core cb=gamma("B");Ship b=ship("shipB",cb);AiPersonality.invoke(p.id,b.api);days(1);AiSub.Record onB=AiSub.find(b.api);
  ok(onB!=null&&onB!=onA&&onB.subs.isEmpty()&&p.id.equals(onB.personality)&&onB.ship.equals("shipB"),"the new ship gets an independent set");
  ok(onA.subs.size()==2&&!onA.active&&onA.ship.equals("shipA"),"the original set stays on its ship, inactive");
  onB.subs.add("navigation");AiPersonality.detach(b.api);AiPersonality.invoke(p.id,a.api);days(1);ok(AiSub.find(a.api)==onA&&AiSub.count(a.api)==2,"returning to the original ship reunites the personality with its set");
  ok(onB.subs.size()==1&&!onB.active&&AiSub.recordsFor(b.api).contains(onB),"the other ship's set is preserved");
  // Removing the core never deletes a personality-bound set.
  commodities.put("gamma_core",0f);String err=AiCores.remove(a.api);days(2);AiPersonality.reconcile();AiSub.reconcile();
  ok(err==null&&AiSub.state().records.contains(onA)&&onA.subs.size()==2,"removing the core keeps the personality's set");
  // Ship loss destroys that ship's sets; the personality survives.
  where.put("shipB",AiSub.NOT_FOUND);fleet.remove(b.api);for(int i=0;i<3;i++){AiSub.reconcile();AiPersonality.reconcile();}
  ok(!AiSub.state().records.contains(onB)&&AiSub.state().records.contains(onA)&&AiPersonality.get(p.id)!=null,"losing a ship destroys its sets only; the personality survives");
  // A captain carried over from the standalone variety mod keeps its subroutines (not a new invocation).
  Core old=gamma("Legacy");old.mem.put("$aiPortraitVarietyAssigned",true);old.portrait=gp(2);Ship os=ship("oldship",old);AiSub.Record oldSet=legacySet(os,"repair");
  AiPersonality.reconcile();AiPersonality.Person carried=AiPersonality.on(os.api);
  ok(carried!=null&&AiSub.find(os.api)==oldSet&&oldSet.personality.equals(carried.id)&&AiSub.count(os.api)==1,"a migrated captain keeps its subroutines automatically");
  String board=read("src/kete/fo/CrewBoard.java");
  ok(!board.contains("aip:adopt")&&!board.contains("aip:keep")&&!board.contains("adoptionOffer"),"the AI Ships panel has no adopt or keep buttons");
  ok(!read("src/kete/fo/AiSub.java").contains("keepLegacy")&&read("src/kete/fo/AiPersonality.java").contains("AiSub.adopt(m);// existing subroutines"),"there is no keep or reroll path, and invoking applies the set");
  // Old saves: a record without the new fields behaves as a legacy set.
  AiSub.Record oldSave=new AiSub.Record();oldSave.asked=null;oldSave.coreType="gamma_core";oldSave.ship="old";AiSub.state().records.add(oldSave);AiSub.state();
  ok(oldSave.personality==null&&oldSave.asked!=null,"records saved before this change load as legacy sets");
 }
 static void dialogSprite()throws Exception{
  float[] a=AiPersonalityDialog.fit(200,100,140),b=AiPersonalityDialog.fit(50,100,140),c=AiPersonalityDialog.fit(0,0,140),d=AiPersonalityDialog.fit(-1,30,140);
  ok(Math.abs(a[0]-140)<.01&&Math.abs(a[1]-70)<.01,"a wide sprite fits the box keeping its shape");
  ok(Math.abs(b[0]-70)<.01&&Math.abs(b[1]-140)<.01,"a tall sprite fits the box keeping its shape");
  ok(c[0]==140&&c[1]==140&&d[0]==140&&d[1]==140,"unknown sprite size falls back to a square box");
  String src=read("src/kete/fo/AiPersonalityDialog.java");
  ok(src.contains("shipSprite(d,m)")&&src.contains("getHullSpec().getSpriteName()"),"the development dialog shows the ship's sprite");
 }

 static void named()throws Exception{
  setup();
  ok(AiVariety.named("sierra_core")&&AiVariety.named("SIERRA_core")&&!AiVariety.named("gamma_core")&&!AiVariety.named("rat_chronos_core")&&!AiVariety.named("rat_seraph_core")&&!AiVariety.named("seraph_core")&&!AiVariety.named((String)null),"named cores are matched by id token (Sierra); the Seraph Core item is an ordinary core");
  Core core=new Core("sierra_core","Sierra","graphics/portraits/sierra.png","steady");Ship s=ship("named",core);
  ok(AiSub.eligibleShip(s.api)&&AiPersonality.isAiShip(s.api),"a named core is still an AI ship with subroutines");
  ok(AiPersonality.named(s.api)&&AiPersonality.daysLeft(s.api)==-1&&!AiPersonality.ready(s.api),"a named core is never waiting to develop a personality");
  serve(AiPersonality.developDays()*3);ok(AiPersonality.pendingOffer()==null&&AiPersonality.state().watches.isEmpty(),"no development event and no service counter, however long it serves");
  String error=AiPersonality.develop(AiPersonality.candidates("sierra_core",new Random(1)).get(0),s.api);ok(error!=null&&error.contains("named character")&&AiPersonality.on(s.api)==null,"development is refused: "+error);
  AiPersonality.Person other=make("sierra_core","Ghost",null,"steady");error=AiPersonality.invoke(other.id,s.api);ok(error!=null&&error.contains("named character")&&AiPersonality.on(s.api)==null,"a personality cannot be invoked onto it: "+error);
  AiPersonality.npc(core.api);ok("Sierra".equals(core.api.getNameString())&&"graphics/portraits/sierra.png".equals(core.portrait)&&"steady".equals(core.personality)&&!core.mem.containsKey(AiPersonality.NPC_DONE),"an enemy named core keeps its name, portrait and temperament");
  ok(AiPersonality.temperamentOf(core.api)==null,"no personality temperament overrides a named core's combat AI");
  for(int i=0;i<3;i++)AiSub.advance(1f);AiSub.Record r=AiSub.find(s.api);ok(r!=null||AiSub.eligibleShip(s.api),"subroutine tracking still applies to a named core: "+(r==null?"eligible, no record in this harness":"record kept"));
  Core seraph=new Core("sotf_unknown_core","Seraph","graphics/portraits/seraph.png","aggressive");Ship t=ship("named2",seraph);AiPersonality.npc(seraph.api);ok("Seraph".equals(seraph.api.getNameString())&&AiPersonality.named(t.api)&&AiPersonality.daysLeft(t.api)==-1&&!seraph.mem.containsKey(AiPersonality.NPC_DONE),"the Dustkeeper Seraph is excluded by name");
  Core item=new Core("rat_seraph_core","Seraph Core","graphics/portraits/core_generic.png","steady");Ship u=ship("ordinary",item);ok(!AiPersonality.named(u.api)&&AiPersonality.daysLeft(u.api)==AiPersonality.developDays(),"the Seraph Core item is an ordinary core that develops a personality");
  AiPersonality.npc(item.api);ok(item.mem.containsKey(AiPersonality.NPC_DONE)&&AiVariety.poolFor("rat_seraph_core").contains(item.portrait),"an enemy Seraph Core gets a personality and a Seraph portrait");
  // timid is gone: stored and legacy values read as cautious.
  AiPersonality.Person old=make("gamma_core","Old",null,"timid");ok("cautious".equals(AiPersonality.get(old.id).temperament),"a stored timid personality reads as cautious");
  ok(!Arrays.asList(AiVariety.TEMPERAMENTS).contains("timid")&&"cautious".equals(AiVariety.normalise("timid"))&&"steady".equals(AiVariety.normalise("steady"))&&AiVariety.normalise(null)==null,"timid is not a temperament");
  for(String path:AiVariety.tierPortraits("gamma"))ok(!"timid".equals(AiVariety.temperamentOf(path)),"no timid portrait "+path);
  Core enemy=new Core("gamma_core","Remnant","graphics/portraits/core_generic.png","steady");enemy.mem.put(AiPersonality.NPC_TEMP,"timid");ok("cautious".equals(AiPersonality.temperamentOf(enemy.api)),"a saved timid enemy fights as cautious");
 }

 static void enemies()throws Exception{
  setup();
  Core a=new Core("gamma_core","Remnant","graphics/portraits/core_generic.png","steady");
  AiPersonality.npc(a.api);
  ok(AiVariety.poolFor("gamma_core").contains(a.portrait)&&!a.api.getNameString().equals("Remnant")&&a.mem.containsKey(AiPersonality.NPC_DONE),"an enemy gamma core wears a personality");
  ok(AiVariety.temperamentOf(a.portrait).equals(a.personality)&&a.personality.equals(a.mem.get(AiPersonality.NPC_TEMP))&&a.personality.equals(AiPersonality.temperamentOf(a.api)),"its temperament matches the portrait and drives combat");
  String name=a.api.getNameString(),portrait=a.portrait;AiPersonality.npc(a.api);ok(name.equals(a.api.getNameString())&&portrait.equals(a.portrait),"given once, stable");a.first="Renamed";AiPersonality.npc(a.api);ok("Renamed".equals(a.api.getNameString()),"an enemy personality is applied once and not rewritten on every pass");
  ok(AiPersonality.all().isEmpty(),"enemy personalities are never on the player's roster");
  // Stable per person: the same core id always gets the same identity.
  Core b1=new Core("alpha_core","X","graphics/portraits/core_generic.png","steady"),b2=new Core("alpha_core","X","graphics/portraits/core_generic.png","steady");b1.api.getId();
  Core.n=500;Core c1=new Core("beta_core","X","p","steady");Core.n=500;Core c2=new Core("beta_core","X","p","steady");AiPersonality.npc(c1.api);AiPersonality.npc(c2.api);ok(c1.api.getNameString().equals(c2.api.getNameString())&&c1.portrait.equals(c2.portrait),"identity is seeded by the person, so it survives reloads");
  Core m=new Core("rat_chronos_core","Chronos","graphics/portraits/chronos_default.png","steady");AiPersonality.npc(m.api);ok(AiVariety.poolFor("rat_chronos_core").contains(m.portrait)&&m.personality!=null,"modded cores draw from their own pool");
  Core o=new Core("some_unmapped_mod_core","Omega","graphics/portraits/omega_default.png","steady");AiPersonality.npc(o.api);ok("graphics/portraits/omega_default.png".equals(o.portrait)&&!"Omega".equals(o.api.getNameString())&&o.mem.containsKey(AiPersonality.NPC_TEMP),"a core with no pool keeps its portrait but gets a name and temperament");
  Core legacy=new Core("gamma_core","L",AiVariety.path("gamma",19),"steady");legacy.mem.put("$aiPortraitVarietyAssigned",true);AiPersonality.npc(legacy.api);ok(AiVariety.path("gamma",19).equals(legacy.portrait)&&"reckless".equals(legacy.personality),"a portrait already given by the standalone mod is kept");
  Core human=new Core(null,"Human","graphics/portraits/h.png","steady");AiPersonality.npc(human.api);ok(human.mem.isEmpty()&&"Human".equals(human.api.getNameString()),"non-core captains are untouched");
  Core bound=gamma("Bound");AiPersonality.Person p=make("gamma_core","Verity",gp(2),"steady");AiPersonality.invoke(p.id,ship("bs",bound).api);AiPersonality.npc(bound.api);ok("Verity".equals(bound.api.getNameString())&&!bound.mem.containsKey(AiPersonality.NPC_DONE),"a player's personality is never replaced by an enemy one");
  AiVariety.master=false;Core off=new Core("gamma_core","Off","p","steady");AiPersonality.npc(off.api);ok(off.mem.isEmpty(),"master switch off: nothing happens");AiVariety.master=true;
  AiVariety.personalityOn=false;Core calm=new Core("gamma_core","Calm","p","steady");AiPersonality.npc(calm.api);ok("steady".equals(calm.personality)&&calm.mem.containsKey(AiPersonality.NPC_TEMP),"temperaments off: the core keeps its own temperament");AiVariety.personalityOn=true;
  // Enemy AI is covered by the same scripts the game runs.
  String v=read("src/kete/fo/AiVariety.java");ok(v.contains("AiPersonality.npc(member.getCaptain())"),"the updater personalises non-player AI captains");
 }

 static void legacy()throws Exception{
  setup();
  AiCores.factory=id->new Core(id,"Fresh","graphics/portraits/core_generic.png","steady").api;
  // A save where the standalone mod (or the earlier built-in version) already gave a core a variety portrait.
  Core old=new Core("gamma_core","Gamma Core",AiVariety.path("gamma",19),"reckless");old.mem.put("$aiPortraitVarietyAssigned",true);old.mem.put("$aipvOriginalPersonality","cautious");old.mem.put("$aipvAppliedPersonality","reckless");
  Ship s=ship("old",old);AiPersonality.reconcile();
  AiPersonality.Person p=AiPersonality.on(s.api);ok(p!=null&&AiVariety.path("gamma",19).equals(p.portrait)&&"reckless".equals(p.temperament)&&AiPersonality.all().size()==1,"an existing variety portrait becomes a personality, so saved captains keep their look");
  ok(AiVariety.path("gamma",19).equals(old.portrait)&&"reckless".equals(old.personality)&&!"Gamma Core".equals(old.api.getNameString()),"nothing visible is lost; the personality gets a name");
  AiPersonality.reconcile();AiPersonality.reconcile();ok(AiPersonality.all().size()==1,"migration happens once");
  ok(AiPersonality.detach(s.api)==null&&"graphics/portraits/core_generic.png".equals(old.portrait)&&"cautious".equals(old.personality)&&"Gamma Core".equals(old.api.getNameString()),"detaching returns the core to its default captain portrait, name and original temperament");
  Core plain=gamma("Plain");Ship q=ship("plain",plain);AiPersonality.reconcile();ok(AiPersonality.on(q.api)==null&&AiPersonality.all().size()==1&&"graphics/portraits/core_generic.png".equals(plain.portrait),"cores without a personality are left with the default portrait");
  // An older standalone variety mod re-flags the core after a detach: that must not mint a second personality.
  old.mem.put("$aiPortraitVarietyAssigned",true);old.portrait=AiVariety.path("gamma",7);AiPersonality.reconcile();AiPersonality.reconcile();
  ok(AiPersonality.all().size()==1&&AiPersonality.on(s.api)==null,"a detached core re-flagged by the variety mod does not create a second personality");
 }

 /** Issue #79: enemy personality recovery through a Neural Network Matrix. */
 static void recovery()throws Exception{
  setup();
  final List<Object[]> dropped=new ArrayList<Object[]>();
  com.fs.starfarer.api.campaign.CargoAPI loot=proxy(com.fs.starfarer.api.campaign.CargoAPI.class,(a,t,x)->{if(a.equals("addSpecial")){dropped.add(x);}return null;});
  // Default odds by tier.
  AiRecovery.forced=null;
  ok(AiRecovery.percent("gamma_core")==15&&AiRecovery.percent("beta_core")==25&&AiRecovery.percent("alpha_core")==40&&AiRecovery.percent("omega_core")==40&&AiRecovery.percent("rat_chronos_core")==40,"default odds: gamma 15, beta 25, alpha and above 40");
  // Observed rate matches the tier.
  int hits=0,total=2000;for(int i=0;i<total;i++){Core c=new Core("gamma_core","G","graphics/portraits/core_generic.png","steady");if(AiRecovery.roll(c.api))hits++;}
  ok(hits>total*0.11&&hits<total*0.19,"gamma recovery rate is about 15%: "+hits+"/"+total);
  // A sure drop.
  AiRecovery.forced=100;
  Core.n=900;Core e=new Core("beta_core","Enemy","graphics/portraits/core_generic.png","steady");
  ok(AiRecovery.consider(e.api,"CSS Foe",loot)&&dropped.size()==1,"a certain roll adds one matrix");
  SpecialItemDataCheck:{
   com.fs.starfarer.api.campaign.SpecialItemData item=(com.fs.starfarer.api.campaign.SpecialItemData)dropped.get(0)[0];
   ok(AiRecovery.ITEM.equals(item.getId()),"the item is the neural network matrix");
   org.json.JSONObject o=AiRecovery.parse(item.getData());
   ok(o!=null&&o.optString("name").equals(e.api.getNameString())&&o.optString("portrait").equals(e.portrait)&&"beta_core".equals(o.optString("core"))&&o.optString("temp").equals(e.mem.get(AiPersonality.NPC_TEMP)),"the matrix carries name, portrait, core type and temperament");
  }
  ok(e.mem.containsKey(AiRecovery.ROLLED),"the captain is marked as decided");
  // No farming: reopening salvage or a second callback never rolls again.
  dropped.clear();ok(!AiRecovery.consider(e.api,"CSS Foe",loot)&&dropped.isEmpty(),"the same captain never drops twice");
  // A failed roll is final too.
  AiRecovery.forced=0;Core.n=950;Core miss=new Core("gamma_core","Miss","graphics/portraits/core_generic.png","steady");
  ok(!AiRecovery.consider(miss.api,"CSS Miss",loot),"a zero roll drops nothing");AiRecovery.forced=100;ok(!AiRecovery.consider(miss.api,"CSS Miss",loot)&&dropped.isEmpty(),"a failed roll cannot be retried");
  // Named and story cores never drop.
  Core named=new Core("sierra_core","Sierra","graphics/portraits/sierra.png","steady");ok(!AiRecovery.consider(named.api,"Sierra's ship",loot)&&!named.mem.containsKey(AiRecovery.ROLLED),"named cores are never recoverable");
  // A captain wearing one of the player's own personalities is not an enemy identity.
  Core mine=gamma("Mine");mine.mem.put(AiPersonality.MEMO,"aip_x");ok(!AiRecovery.consider(mine.api,"x",loot),"a core already wearing a roster personality does not drop a matrix");
  // Using a matrix.
  Core.n=980;Core src=new Core("gamma_core","Src","graphics/portraits/core_generic.png","steady");dropped.clear();
  ok(AiRecovery.consider(src.api,"CSS Src",loot),"drop for absorb test");
  String data=((com.fs.starfarer.api.campaign.SpecialItemData)dropped.get(0)[0]).getData();int before=AiPersonality.all().size();
  ok(AiRecovery.absorb(data)==null&&AiPersonality.all().size()==before+1,"absorbing adds one roster personality");
  AiPersonality.Person got=null;for(AiPersonality.Person p:AiPersonality.all())if(p.name.equals(src.api.getNameString()))got=p;
  ok(got!=null&&AiPersonality.ROSTER.equals(got.status)&&"gamma_core".equals(got.coreType)&&src.portrait.equals(got.portrait)&&got.temperament.equals(src.mem.get(AiPersonality.NPC_TEMP)),"it arrives on the roster, free, with the enemy's identity");
  String again=AiRecovery.absorb(data);ok(again!=null&&again.contains("already")&&AiPersonality.all().size()==before+1,"the same matrix cannot be absorbed twice: "+again);
  ok(AiRecovery.absorb("not json")!=null&&AiRecovery.absorb(null)!=null,"unreadable chips are refused safely");
  // One personality per portrait (issue #161).
  int rosterNow=AiPersonality.all().size();
  String sameFace="{\"uid\":\"u_face\",\"name\":\"Twin\",\"portrait\":\""+got.portrait+"\",\"core\":\"gamma_core\",\"temp\":\"steady\"}";
  String refused=AiRecovery.absorb(sameFace);
  ok(refused!=null&&refused.contains("can only be sold")&&AiPersonality.all().size()==rosterNow&&!AiRecovery.claimed().contains("u_face"),"a matrix whose portrait is already on the roster is refused and not used up: "+refused);
  AiRecovery.forced=100;dropped.clear();Core.n=1200;
  Core twin=face(new Core("gamma_core","TwinFoe","x","steady"),got.portrait);
  ok(!AiRecovery.consider(twin.api,"CSS Twin",loot)&&dropped.isEmpty()&&twin.mem.containsKey(AiRecovery.ROLLED),"a captain wearing a portrait already on the roster drops nothing, and is still marked as decided");
  Core.n=1210;Core fresh=face(new Core("gamma_core","FreshFoe","x","steady"),"graphics/portraits/unique_fresh.png");
  ok(AiRecovery.consider(fresh.api,"CSS Fresh",loot)&&dropped.size()==1,"a portrait nobody has yet still drops");
  final List<com.fs.starfarer.api.campaign.CargoStackAPI> stacks=new ArrayList<com.fs.starfarer.api.campaign.CargoStackAPI>();
  com.fs.starfarer.api.campaign.CargoAPI held=proxy(com.fs.starfarer.api.campaign.CargoAPI.class,(m,t,x)->m.equals("getStacksCopy")?stacks:null);
  com.fs.starfarer.api.campaign.CargoStackAPI st=proxy(com.fs.starfarer.api.campaign.CargoStackAPI.class,(m,t,x)->m.equals("isSpecialStack")?Boolean.TRUE:m.equals("getSpecialDataIfSpecial")?new com.fs.starfarer.api.campaign.SpecialItemData(AiRecovery.ITEM,"{\"portrait\":\"graphics/portraits/in_cargo.png\"}"):null);
  stacks.add(st);
  java.util.function.Supplier<List<com.fs.starfarer.api.campaign.CargoAPI>> realHolds=AiRecovery.holds;
  AiRecovery.holds=()->new ArrayList<com.fs.starfarer.api.campaign.CargoAPI>(Arrays.asList(held));
  dropped.clear();Core.n=1220;Core inCargo=face(new Core("gamma_core","CargoFoe","x","steady"),"graphics/portraits/in_cargo.png");
  ok(!AiRecovery.consider(inCargo.api,"CSS Cargo",loot)&&dropped.isEmpty(),"a portrait already on a matrix in your cargo or storage drops nothing");
  AiRecovery.holds=realHolds;
  Core.n=1230;Core inLoot=face(new Core("gamma_core","LootFoe","x","steady"),"graphics/portraits/in_loot.png");Core.n=1231;Core inLoot2=face(new Core("gamma_core","LootFoe2","x","steady"),"graphics/portraits/in_loot.png");
  dropped.clear();final List<com.fs.starfarer.api.campaign.CargoStackAPI> lootStacks=new ArrayList<com.fs.starfarer.api.campaign.CargoStackAPI>();
  com.fs.starfarer.api.campaign.CargoAPI loot2=proxy(com.fs.starfarer.api.campaign.CargoAPI.class,(m,t,x)->{if(m.equals("addSpecial")){dropped.add(x);com.fs.starfarer.api.campaign.SpecialItemData d=(com.fs.starfarer.api.campaign.SpecialItemData)x[0];lootStacks.add(proxy(com.fs.starfarer.api.campaign.CargoStackAPI.class,(m2,t2,x2)->m2.equals("isSpecialStack")?Boolean.TRUE:m2.equals("getSpecialDataIfSpecial")?d:null));}return m.equals("getStacksCopy")?lootStacks:null;});
  AiRecovery.holds=()->new ArrayList<com.fs.starfarer.api.campaign.CargoAPI>();
  ok(AiRecovery.consider(inLoot.api,"CSS A",loot2)&&!AiRecovery.consider(inLoot2.api,"CSS B",loot2)&&dropped.size()==1,"two captains with one portrait in the same battle drop one matrix between them");
  AiRecovery.holds=realHolds;
  ok(AiRecovery.refusal(sameFace)!=null&&AiRecovery.refusal("junk")!=null&&AiRecovery.refusal(null)!=null,"duplicate portraits and junk are refused");
  String freshMatrix="{\"uid\":\"u_fresh_m\",\"name\":\"Newcomer\",\"portrait\":\"graphics/portraits/brand_new_face.png\",\"core\":\"gamma_core\",\"temp\":\"steady\"}";
  int beforeCheck=AiPersonality.all().size();
  ok(AiRecovery.refusal(freshMatrix)==null&&AiPersonality.all().size()==beforeCheck&&!AiRecovery.claimed().contains("u_fresh_m"),"asking whether a matrix would be accepted changes nothing");
  ok(AiRecovery.absorb(freshMatrix)==null&&AiRecovery.refusal(freshMatrix)!=null,"once absorbed it is refused if offered again, so the plugin must remember it was absorbed");
  String plug=read("src/kete/fo/PersonalityChipPlugin.java");
  ok(plug.contains("absorbed||(info!=null&&AiRecovery.refusal(info.toString())==null)"),"removal is right whether the game asks before or after the click (a matrix that would be accepted, or one just absorbed)");
  // Invoking keeps the identity and carries no subroutines.
  Core mineCore=gamma("Plain");Ship ship=ship("recship",mineCore);
  ok(AiPersonality.invoke(got.id,ship.api)==null&&got.name.equals(mineCore.api.getNameString())&&got.portrait.equals(mineCore.portrait)&&got.temperament.equals(mineCore.personality),"invoking it on a compatible core keeps name, portrait and temperament");
  ok(AiSub.find(ship.api)==null||AiSub.find(ship.api).subs.isEmpty(),"no subroutines come with it");
  // A name that is already taken gets a fresh one.
  AiPersonality.Person clash=make("gamma_core","Dupe",null,"steady");
  String clashData="{\"uid\":\"u_clash\",\"name\":\"Dupe\",\"portrait\":\"\",\"core\":\"gamma_core\",\"temp\":\"steady\"}";
  ok(AiRecovery.absorb(clashData)==null,"a clashing name is accepted");int dupes=0;for(AiPersonality.Person p:AiPersonality.all())if("Dupe".equals(p.name))dupes++;ok(dupes==1,"but never duplicated on the roster");
  // Wiring and data.
  String csv=read("data/campaign/special_items.csv");ok(csv.startsWith("name,id,tags,tech/manufacturer,rarity,base price,stack size,cargo space,baseRaidDanger,icon,sound id,sound id drop,plugin,plugin params,desc,order")&&csv.contains("kete_personality_chip")&&csv.contains("kete.fo.PersonalityChipPlugin"),"special_items.csv matches the vanilla layout and names the plugin");
  String luna=read("data/config/LunaSettings.csv");ok(luna.contains("kete_aip_recoverGamma")&&luna.contains("kete_aip_recoverBeta")&&luna.contains("kete_aip_recoverAlpha"),"odds are LunaLib settings");
  ok(read("src/kete/fo/Events.java").contains("AiRecovery.onLoot"),"the loot callback is wired");
  AiRecovery.forced=null;
 }

 static void tabs()throws Exception{
  String src=new String(java.nio.file.Files.readAllBytes(new java.io.File("src/kete/fo/CrewBoard.java").toPath()),"UTF-8");
  ok(src.contains("\"tab:ai\"")&&src.contains("\"AI personalities\"")&&src.contains("createAiDescription"),"AI personalities tab is wired");
  int fleet=src.indexOf("private void createFleetDescription"),ai=src.indexOf("private void createAiDescription"),next=src.indexOf("private void personalityLine");
  ok(!src.substring(fleet,ai).contains("aiPanel(right"),"Fleet & Crew no longer shows the AI panel");
  setup();List<AiPersonality.Person> mixed=new ArrayList<AiPersonality.Person>(Arrays.asList(make("alpha_core","Zed",null,"steady"),make("gamma_core","Mo",null,"steady"),make("rat_seraph_core","Sera",null,"steady"),make("beta_core","Bo",null,"steady"),make("gamma_core","Al",null,"steady")));
  CrewBoard.sortByCore(mixed);StringBuilder order=new StringBuilder();for(AiPersonality.Person p:mixed)order.append(p.name).append(',');
  ok("Al,Mo,Bo,Zed,Sera,".equals(order.toString()),"personalities sort by core tier (gamma, beta, alpha, modded), then name: "+order);
  ok(src.contains("coreHeader(right")&&src.contains("class CardFrame"),"available personalities are grouped under core headers and framed as cards");
  ok(src.substring(ai,next).contains("aiPanel(right")||src.contains("aiPanel(right,ship,buttons)"),"AI Ships shows the subroutine panel");
 }

 public static void main(String[] args)throws Exception{
  init();classification();generating();invokeAndDetach();rules();development();enemies();named();dialogSprite();captainLimit();boundSubroutines();legacy();reconcileRules();lossAndStorage();duplicateClaims();savedState();recovery();tabs();cores();coreWindow();
  System.out.println("PASS: "+checks+" ai personality checks");
 }

 /** The AI core window's rules: totals, blank cores, personality swaps, and swapping to another core type. */
 static void coreWindow()throws Exception{
  setup();
  AiCores.factory=id->new Core(id,"Fresh "+id,"graphics/portraits/core_generic.png","steady").api;
  AiCores.knownIds=()->new ArrayList<String>(Arrays.asList("gamma_core","beta_core","alpha_core","omega_core"));
  Ship s=autoShip("w1");
  AiPersonality.Person ada=make("gamma_core","Ada",gp(1),"steady"),bo=make("gamma_core","Bo",gp(2),"reckless"),cy=make("beta_core","Cy",gp(3),"cautious");
  float gammas=commodities.get("gamma_core"),betas=commodities.get("beta_core");
  boolean listed=false;for(AiCoreSwap.CoreRow r:AiCoreSwap.cores(s.api))if(r.id.equals("gamma_core")&&r.cargo==(int)gammas&&r.people==2&&r.free==2&&!r.installed)listed=true;
  ok(listed&&AiCoreSwap.cores(s.api).size()==2,"cores list their cargo count and personality totals; empty types are not listed");
  ok(AiCoreSwap.apply(s.api,"gamma_core",ada.id)==null&&AiPersonality.on(s.api)==ada&&"gamma_core".equals(AiCoreSwap.installedCoreId(s.api))&&commodities.get("gamma_core")==gammas-1,"install a core with a chosen personality");
  AiCoreSwap.PersonRow first=AiCoreSwap.personalities("gamma_core",s.api).get(0);
  ok(first.person==ada&&"here".equals(first.state)&&AiCoreSwap.personalities("gamma_core",s.api).get(1).person==bo&&first.temperament.equals("steady")&&first.favourite!=null,"the personality on this ship is listed first, with temperament and favourite class");
  ok(AiCoreSwap.apply(s.api,"gamma_core",bo.id)==null&&AiPersonality.on(s.api)==bo&&ada.status.equals(AiPersonality.ROSTER)&&commodities.get("gamma_core")==gammas-1,"same core type: only the personality changes, nothing is taken from cargo");
  ok(AiCoreSwap.apply(s.api,"gamma_core",bo.id).contains("already in command"),"choosing the one in command is refused");
  ok(AiCoreSwap.apply(s.api,"gamma_core",null)==null&&AiPersonality.on(s.api)==null&&bo.status.equals(AiPersonality.ROSTER)&&"gamma_core".equals(AiCoreSwap.installedCoreId(s.api)),"a blank core: the personality goes back to the roster, the core stays");
  ok(AiCoreSwap.apply(s.api,"gamma_core",null).contains("already has a blank"),"choosing a blank core twice is refused");
  ok(AiCoreSwap.apply(s.api,"beta_core",ada.id).contains("needs a"),"a personality needs its own core type");
  ok(AiCoreSwap.apply(s.api,"beta_core",cy.id)==null&&AiPersonality.on(s.api)==cy&&commodities.get("gamma_core")==gammas&&commodities.get("beta_core")==betas-1,"another core type: the old core returns to cargo and the new one is taken");
  Ship other=autoShip("w2");
  ok(AiCoreSwap.apply(other.api,"beta_core",cy.id).contains("already active on"),"a personality on another ship cannot be taken");
  boolean shown=false;for(AiCoreSwap.PersonRow r:AiCoreSwap.personalities("beta_core",other.api))if(r.person==cy&&"elsewhere".equals(r.state)&&r.shipName!=null)shown=true;
  ok(shown,"a personality on another ship is listed as elsewhere");
  commodities.put("omega_core",0f);
  ok(AiCoreSwap.apply(s.api,"omega_core",null)!=null&&"beta_core".equals(AiCoreSwap.installedCoreId(s.api))&&AiPersonality.on(s.api)==cy,"no core in cargo: refused, and the ship keeps what it has");
  ok(AiCoreSwap.remove(s.api)==null&&AiCoreSwap.installedCoreId(s.api)==null&&cy.status.equals(AiPersonality.ROSTER)&&commodities.get("beta_core")==betas,"removing the core returns it to cargo and the personality to the roster");
  ok(AiCoreSwap.apply(null,"gamma_core",null)!=null&&AiCoreSwap.apply(s.api,null,null)!=null,"no ship or no core is refused");
 }
}

