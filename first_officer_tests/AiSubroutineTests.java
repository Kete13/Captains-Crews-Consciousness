package kete.fo;
import java.util.*;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.fleet.*;
import com.fs.starfarer.api.impl.campaign.ids.Stats;
import com.fs.starfarer.api.impl.hullmods.Automated;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.DomDriver;

/** Issue #48: AI Subroutines. Runs without the game, using the installed API's real stat classes. */
public class AiSubroutineTests extends BridgeCrewTests {
 static final List<String> messages=new ArrayList<String>();
 static boolean paused;
 static final Map<String,Float> commodities=new HashMap<String,Float>();
 static final com.fs.starfarer.api.util.MutableValue wallet=new com.fs.starfarer.api.util.MutableValue();
 static float credits(){return wallet.get();}
 static void credits(float v){wallet.set(v);}

 /** An AI core "captain". Distinct id per core, like a real core person. */
 static PersonAPI core(String id,String grade){
  final Map<String,Object> memory=new HashMap<String,Object>();
  final MemoryAPI mem=proxy(MemoryAPI.class,(n,t,a)->{if(n.equals("get"))return memory.get(a[0]);if(n.equals("contains"))return memory.containsKey(a[0]);if(n.equals("set")){memory.put((String)a[0],a[1]);return null;}return null;});
  return proxy(PersonAPI.class,(n,t,a)->{if(n.equals("getId")||n.equals("getNameString"))return id;if(n.equals("isAICore"))return grade!=null;if(n.equals("getAICoreId"))return grade;if(n.equals("getMemoryWithoutUpdate"))return mem;return null;});
 }
 static CargoAPI cargo(){
  return proxy(CargoAPI.class,(n,t,a)->{if(n.equals("getCredits"))return wallet;if(n.equals("getCommodityQuantity"))return commodities.containsKey(a[0])?commodities.get(a[0]):0f;if(n.equals("removeCommodity")){commodities.put((String)a[0],commodities.get(a[0])-((Number)a[1]).floatValue());return null;}return null;});
 }
 /** Sector whose clock treats 1 unit of campaign time as 1 day and whose UI records messages. */
 static void world(){
  messages.clear();commodities.clear();commodities.put("gamma_core",5f);commodities.put("beta_core",5f);credits(1000000);
  FactionAPI faction=proxy(FactionAPI.class,(n,t,a)->n.equals("createRandomPerson")?person(false):null);
  CampaignUIAPI ui=proxy(CampaignUIAPI.class,(n,t,a)->{if(n.equals("addMessage")&&a.length==1&&a[0] instanceof String)messages.add((String)a[0]);return null;});
  FleetDataAPI data=proxy(FleetDataAPI.class,(n,t,a)->n.equals("getMembersListCopy")?new ArrayList<FleetMemberAPI>(fleet):null);
  final CargoAPI cargo=cargo();
  CampaignFleetAPI player=proxy(CampaignFleetAPI.class,(n,t,a)->n.equals("getFleetData")?data:n.equals("getFaction")?faction:n.equals("getCargo")?cargo:n.equals("isPlayerFleet")?true:null);
  CampaignClockAPI clock=proxy(CampaignClockAPI.class,(n,t,a)->{if(n.equals("convertToDays"))return ((Number)a[0]).floatValue();if(n.equals("getTimestamp"))return 1000L;if(n.equals("getMonth"))return 1;return null;});
  Global.setSector(proxy(SectorAPI.class,(n,t,a)->n.equals("getPersistentData")?persistent:n.equals("getPlayerFleet")?player:n.equals("getPlayerFaction")?faction:n.equals("getCampaignUI")?ui:n.equals("getClock")?clock:n.equals("isPaused")?paused:null));
  reset();paused=false;persistent.remove(AiSub.KEY);AiSub.storage=r->AiSub.UNKNOWN;
 }
 static Ship aiShip(String shipId,PersonAPI core){Ship s=new Ship(shipId,HullSize.CRUISER);s.captain=core;return s;}
 static void days(int n){for(int i=0;i<n;i++)AiSub.advance(1f);}
 static AiSub.Profile open(){AiSub.Profile p=new AiSub.Profile();p.carrier=true;p.phase=true;p.ecm=true;p.surveying=true;p.fuel=500;p.cargo=500;p.speed=130;p.armor=800;return p;}
 static boolean told(String fragment){for(String m:messages)if(m.contains(fragment))return true;return false;}

 public static void main(String[] args){
  init();eligibility();serviceAndDevelopment();generation();affordability();bindingAndLoss();storageRules();persistence();effects();npc();integration();
  System.out.println("PASS: "+checks+" AI subroutine eligibility, development, binding, storage, save, effect, NPC and integration checks");
 }

 static void eligibility(){
  world();
  ok(AiSub.eligibleCore(core("c1","gamma_core"))&&AiSub.eligibleCore(core("c2","beta_core"))&&AiSub.eligibleCore(core("c3","alpha_core")),"gamma, beta and alpha cores are eligible");
  ok(!AiSub.eligibleCore(core("c4","omega_core"))&&!AiSub.eligibleCore(core("c5",null))&&!AiSub.eligibleCore(null),"other cores, humans and null are not");
  ok(AiSub.strength("alpha_core")>AiSub.strength("beta_core")&&AiSub.strength("beta_core")>AiSub.strength("gamma_core"),"core grade scales bonus strength");
  Ship human=new Ship("human",HullSize.CRUISER);ok(!AiSub.eligibleShip(human.api)&&AiSub.subsFor(human.api).isEmpty(),"human-captained ship has no subroutines");
 }

 static void serviceAndDevelopment(){
  world();PersonAPI c=core("core_a","gamma_core");Ship s=aiShip("ship_a",c);
  days(59);AiSub.Record r=AiSub.find(s.api);ok(r!=null&&r.service==59f,"service accrues per active day");
  ok(AiSub.pendingOffer()==null&&AiSub.authorise(s.api).startsWith("Not yet eligible"),"not eligible before 60 days");
  days(1);ok(AiSub.pendingOffer()==r,"offer appears at 60 days of service");
  float creditsBefore=credits();ok(AiSub.authorise(s.api)==null,"authorisation succeeds");
  close(credits(),creditsBefore-15000,"first subroutine charges 15,000 credits up front");close(commodities.get("gamma_core"),4,"first subroutine consumes one gamma core");
  ok(r.dev!=null&&r.dev.total==30&&r.service==0&&AiSub.pendingOffer()==null,"development started: 30 days, service reset, no repeat offer");
  ok(AiSub.authorise(s.api).contains("already in progress"),"cannot authorise twice");
  days(29);ok(r.subs.isEmpty()&&r.dev!=null,"not finished at 29 days");
  days(1);ok(r.subs.size()==1&&r.dev==null&&told("developed"),"development completes at 30 days and installs a subroutine");
  ok(AiSub.Spec.of(r.subs.get(0))!=null,"installed subroutine is a known specialisation");
  days(60);ok(AiSub.pendingOffer()==r,"second offer after another 60 days of service");
  creditsBefore=credits();ok(AiSub.authorise(s.api)==null&&r.dev.total==60,"second development takes 60 days");close(credits(),creditsBefore-30000,"second charges 30,000 credits");
  days(60);ok(r.subs.size()==2&&new HashSet<String>(r.subs).size()==2,"second subroutine is a different specialisation");
  days(60);commodities.put("beta_core",0f);ok(AiSub.authorise(s.api).contains("Beta Core"),"third subroutine needs a beta core");
  commodities.put("beta_core",2f);creditsBefore=credits();ok(AiSub.authorise(s.api)==null&&r.dev.total==90,"third development takes 90 days");
  close(credits(),creditsBefore-60000,"third charges 60,000 credits");close(commodities.get("beta_core"),1,"third consumes one beta core");
  days(90);ok(r.subs.size()==3&&new HashSet<String>(r.subs).size()==3,"three unique subroutines");
  days(200);ok(r.subs.size()==3&&AiSub.pendingOffer()==null&&AiSub.authorise(s.api).contains("slots are filled"),"never more than three slots and no further offers");
  // Insufficient resources change nothing.
  world();Ship poor=aiShip("poor",core("poor_core","gamma_core"));days(60);credits(100);float cores=commodities.get("gamma_core");
  ok(AiSub.authorise(poor.api).contains("credits")&&credits()==100&&commodities.get("gamma_core")==cores&&AiSub.find(poor.api).dev==null,"insufficient credits charge nothing and start nothing");
  credits(1000000);commodities.put("gamma_core",0f);ok(AiSub.authorise(poor.api).contains("Gamma Core")&&credits()==1000000,"missing core charges nothing");
  // Mothballed ships neither accrue service nor progress.
  world();Ship parked=aiShip("parked",core("parked_core","gamma_core"));days(10);parked.mothballed=true;days(100);ok(AiSub.find(parked.api).service==10f,"mothballed ships accrue no service");
 }

 static void generation(){
  Random random=new Random(48);AiSub.Profile all=open();
  for(int trial=0;trial<500;trial++){List<String> have=new ArrayList<String>();for(int i=0;i<3;i++){AiSub.Spec p=AiSub.pick(all,have,random);ok(p!=null&&!have.contains(p.id()),"pick never repeats a specialisation");have.add(p.id());}}
  AiSub.Profile plain=new AiSub.Profile();plain.speed=90;
  int bad=0;for(int i=0;i<3000;i++){AiSub.Spec p=AiSub.pick(plain,new ArrayList<String>(),random);if(p==AiSub.Spec.FIGHTERS||p==AiSub.Spec.PHASE||p==AiSub.Spec.EW||p==AiSub.Spec.SENSORS||p==AiSub.Spec.RESOURCE)bad++;}
  ok(bad==0,"incompatible specialisations are never chosen (no bays, not phase, no ECM, not survey or logistics)");
  AiSub.Profile civ=new AiSub.Profile();civ.civilian=true;civ.cargo=300;for(int i=0;i<2000;i++)ok(AiSub.pick(civ,new ArrayList<String>(),random)!=AiSub.Spec.TACTICAL,"civilian hulls never get Tactical Coordination");
  Map<AiSub.Spec,Float> w=AiSub.weights(open());ok(w.size()==AiSub.Spec.values().length,"every specialisation is weighted");
  AiSub.Profile bold=new AiSub.Profile();bold.personality="aggressive";bold.speed=90;AiSub.Profile shy=new AiSub.Profile();shy.personality="cautious";shy.speed=90;
  int boldTactical=0,shyTactical=0;for(int i=0;i<6000;i++){if(AiSub.pick(bold,new ArrayList<String>(),random)==AiSub.Spec.TACTICAL)boldTactical++;if(AiSub.pick(shy,new ArrayList<String>(),random)==AiSub.Spec.TACTICAL)shyTactical++;}
  ok(boldTactical>shyTactical*1.3,"aggressive cores favour Tactical Coordination over cautious ones ("+boldTactical+" vs "+shyTactical+")");
  AiSub.Profile fast=new AiSub.Profile();fast.speed=140;AiSub.Profile slow=new AiSub.Profile();slow.speed=40;
  ok(AiSub.weights(fast).get(AiSub.Spec.NAVIGATION)>AiSub.weights(slow).get(AiSub.Spec.NAVIGATION),"fast ships favour Predictive Navigation");
  AiSub.Profile phase=new AiSub.Profile();phase.phase=true;ok(AiSub.weights(phase).get(AiSub.Spec.PHASE)>0&&AiSub.weights(plain).get(AiSub.Spec.PHASE)==0,"Phase Synchronisation is phase ships only");
  // With nothing left, pick returns null instead of repeating.
  List<String> every=new ArrayList<String>();for(AiSub.Spec s:AiSub.Spec.values())every.add(s.id());ok(AiSub.pick(open(),every,random)==null,"no specialisation remains once all are used");
 }

 /** Records what an offer dialog shows, which options it adds and which of them it disables. */
 static class Screen{
  final List<String> paras=new ArrayList<String>(),options=new ArrayList<String>();final Set<Object> disabled=new HashSet<Object>();final Map<Object,String> tips=new HashMap<Object,String>();
  InteractionDialogAPI api;
  Screen(){
   TextPanelAPI text=proxy(TextPanelAPI.class,(n,t,a)->{if(n.equals("addPara")&&a.length>0&&a[0] instanceof String)paras.add((String)a[0]);return null;});
   OptionPanelAPI opts=proxy(OptionPanelAPI.class,(n,t,a)->{if(n.equals("addOption"))options.add(String.valueOf(a[1]));if(n.equals("setEnabled")&&!((Boolean)a[1]))disabled.add(a[0]);if(n.equals("setTooltip"))tips.put(a[0],(String)a[1]);if(n.equals("clearOptions"))options.clear();return null;});
   VisualPanelAPI visual=proxy(VisualPanelAPI.class,(n,t,a)->null);
   api=proxy(InteractionDialogAPI.class,(n,t,a)->n.equals("getTextPanel")?text:n.equals("getOptionPanel")?opts:n.equals("getVisualPanel")?visual:null);
  }
  boolean said(String f){for(String p:paras)if(p.contains(f))return true;return false;}
 }
 static void affordability(){
  world();ok(AiSub.shortfall(0)==null&&AiSub.shortfall(2)==null,"nothing is missing when credits and cores cover the cost");
  credits(14000);String s=AiSub.shortfall(0);ok(s!=null&&s.equals("1000 more credits"),"credits shortfall is the exact amount still needed: "+s);
  credits(1000000);commodities.put("gamma_core",0f);s=AiSub.shortfall(0);ok("1 Gamma Core".equals(s),"missing gamma core is named: "+s);
  credits(10000);s=AiSub.shortfall(1);ok("20000 more credits and 1 Gamma Core".equals(s),"both shortfalls are listed together: "+s);
  credits(1000000);commodities.put("gamma_core",5f);commodities.put("beta_core",0f);ok(AiSub.shortfall(0)==null&&"1 Beta Core".equals(AiSub.shortfall(2)),"the third subroutine needs a beta core, gamma cores do not cover it");
  // The dialog tells you what is missing and will not let you click.
  world();Ship ship=aiShip("offer_ship",core("offer_core","gamma_core"));days(60);credits(5000);
  Screen poor=new Screen();new AiOfferDialog("offer_ship").init(poor.api);
  ok(poor.said("cannot afford")&&poor.said("10000 more credits"),"unaffordable offer states the exact shortfall");
  ok(poor.options.contains("authorise")&&poor.disabled.contains("authorise")&&poor.tips.get("authorise").contains("10000 more credits"),"unaffordable offer disables Authorise and explains why on hover");
  ok(poor.options.contains("close")&&!poor.disabled.contains("close"),"Not now stays available");
  ok(poor.said("15000 credits")&&poor.said("bound to this core and this ship"),"cost, duration and the binding warning are still shown");
  credits(1000000);Screen rich=new Screen();new AiOfferDialog("offer_ship").init(rich.api);
  ok(rich.options.contains("authorise")&&rich.disabled.isEmpty()&&!rich.said("cannot afford"),"affordable offer is unchanged and enabled");
  // Forcing the choice anyway still refuses safely.
  credits(5000);float cores=commodities.get("gamma_core");AiSub.Record r=AiSub.find(ship.api);ok(AiSub.authorise(ship.api)!=null&&r.dev==null&&credits()==5000&&commodities.get("gamma_core")==cores,"a forced click while short charges nothing and starts nothing");
  // The Crew Board description says so too, and drops the line once you can pay.
  String all=String.join("\n",AiSub.describe(ship.api));ok(all.contains("Cannot afford yet: still need 10000 more credits."),"panel description shows the shortfall");
  credits(1000000);ok(!String.join("\n",AiSub.describe(ship.api)).contains("Cannot afford"),"shortfall line disappears once affordable");
 }

 static void bindingAndLoss(){
  // Replacing the core destroys everything, and returning the original does not restore it.
  world();PersonAPI original=core("orig","beta_core");Ship s=aiShip("ship_b",original);days(1);AiSub.Record r=AiSub.find(s.api);r.subs.addAll(Arrays.asList("tactical","repair"));
  ok(AiSub.count(s.api)==2,"two subroutines installed for the pairing");
  s.captain=core("replacement","beta_core");AiSub.reconcile();
  ok(AiSub.state().records.isEmpty()&&AiSub.count(s.api)==0,"replacing the core destroys all subroutines immediately");ok(told("permanently destroyed"),"loss is announced");
  s.captain=original;AiSub.reconcile();ok(AiSub.count(s.api)==0&&AiSub.find(s.api)==null,"returning the same core does not restore them");
  // Removing the core to a human captain.
  world();PersonAPI c2=core("c_remove","gamma_core");Ship t=aiShip("ship_c",c2);days(1);AiSub.find(t.api).subs.add("navigation");t.captain=person(false);AiSub.reconcile();
  ok(AiSub.state().records.isEmpty(),"removing the core destroys its subroutines");
  // Transfer to another ship never carries subroutines.
  world();PersonAPI mover=core("mover","alpha_core");Ship from=aiShip("from",mover);Ship to=aiShip("to",core("other","gamma_core"));days(1);AiSub.find(from.api).subs.addAll(Arrays.asList("tactical","navigation","repair"));
  from.captain=person(false);to.captain=mover;AiSub.reconcile();ok(AiSub.count(to.api)==0&&AiSub.count(from.api)==0,"transferring a core to another ship never transfers subroutines");
  ok(AiSub.find(to.api)==null||AiSub.find(to.api).subs.isEmpty(),"the destination starts with an empty record");
  // Ship destruction, even though the core survives elsewhere.
  world();PersonAPI survivor=core("survivor","beta_core");Ship doomed=aiShip("doomed",survivor);days(1);AiSub.find(doomed.api).subs.add("repair");
  fleet.remove(doomed.api);AiSub.storage=x->AiSub.NOT_FOUND;
  AiSub.reconcile();AiSub.reconcile();ok(AiSub.state().records.size()==1,"a ship missing for two checks keeps its subroutines (no single-frame loss)");
  AiSub.reconcile();ok(AiSub.state().records.isEmpty()&&told("ship was lost"),"destroying the ship destroys its subroutines");
  Ship rescued=aiShip("rescued_elsewhere",survivor);rescued.captain=survivor;AiSub.reconcile();ok(AiSub.count(rescued.api)==0,"recovering the core onto another ship gives it nothing");
  // A glitchy frame that recovers must reset the counter.
  world();Ship flicker=aiShip("flicker",core("flicker_core","gamma_core"));days(1);AiSub.find(flicker.api).subs.add("tactical");fleet.remove(flicker.api);AiSub.storage=x->AiSub.NOT_FOUND;AiSub.reconcile();AiSub.reconcile();
  fleet.add(flicker.api);AiSub.reconcile();ok(AiSub.find(flicker.api).missing==0,"reappearing resets the missing-ship counter");fleet.remove(flicker.api);AiSub.reconcile();AiSub.reconcile();ok(AiSub.state().records.size()==1,"counter restarted after reappearing");
  // In-progress development is cancelled with no refund.
  world();Ship busy=aiShip("busy",core("busy_core","gamma_core"));days(60);float before=credits();AiSub.authorise(busy.api);float spent=credits();ok(spent<before,"development was paid for");
  busy.captain=person(false);AiSub.reconcile();ok(AiSub.state().records.isEmpty()&&credits()==spent&&told("forfeited"),"removing the core cancels development and refunds nothing");
 }

 static void storageRules(){
  world();Ship s=aiShip("stored",core("stored_core","gamma_core"));days(1);AiSub.find(s.api).subs.add("repair");fleet.remove(s.api);
  AiSub.storage=x->AiSub.IN_STORAGE;for(int i=0;i<10;i++)AiSub.reconcile();ok(AiSub.state().records.size()==1,"storage with the original core installed preserves subroutines");
  AiSub.storage=x->AiSub.UNKNOWN;for(int i=0;i<10;i++)AiSub.reconcile();ok(AiSub.state().records.size()==1,"an unreadable storage state never destroys anything");
  AiSub.storage=x->AiSub.CORE_GONE;AiSub.reconcile();ok(AiSub.state().records.isEmpty(),"stored ship whose core was removed loses its subroutines");
  // The ship returns from storage with the same core: still bound.
  world();PersonAPI c=core("round_trip","beta_core");Ship t=aiShip("round_trip_ship",c);days(1);AiSub.find(t.api).subs.addAll(Arrays.asList("tactical","repair"));fleet.remove(t.api);AiSub.storage=x->AiSub.IN_STORAGE;AiSub.reconcile();fleet.add(t.api);AiSub.reconcile();
  ok(AiSub.count(t.api)==2,"ship returning from storage with the same core keeps its subroutines");
  // Default storage probe with no economy must be uncertain, not destructive.
 }

 static void persistence(){
  world();PersonAPI c=core("persist_core","beta_core");Ship s=aiShip("persist_ship",c);days(60);AiSub.authorise(s.api);days(10);AiSub.Record r=AiSub.find(s.api);
  XStream x=new XStream(new DomDriver());x.allowTypesByWildcard(new String[]{"kete.fo.**","java.util.**","java.lang.**"});
  String xml=x.toXML(AiSub.state());ok(!xml.contains("proxy")&&!xml.contains("FleetMember")&&!xml.contains("PersonAPI"),"saved state holds only ids, names and numbers");
  AiSub.State copy=(AiSub.State)x.fromXML(xml);persistent.put(AiSub.KEY,copy);
  AiSub.Record b=AiSub.find(s.api);ok(b!=null&&b!=r&&"persist_core".equals(b.core)&&"persist_ship".equals(b.ship),"exact core-ship binding survives save and load");
  ok(b.dev!=null&&b.dev.slot==0&&Math.abs(b.dev.left-20)<.001f,"in-progress development survives save and load");
  days(20);ok(AiSub.find(s.api).subs.size()==1,"development completes after load");
  AiSub.State done=(AiSub.State)x.fromXML(x.toXML(AiSub.state()));persistent.put(AiSub.KEY,done);ok(AiSub.count(s.api)==1,"installed subroutine survives a second round trip");
  // Different core on the same ship id after load stays unbound.
  s.captain=core("someone_else","beta_core");ok(AiSub.find(s.api)==null&&AiSub.count(s.api)==0,"a different core is never bound to the saved record");
  // Missing or partial state from an old or damaged save is repaired, not fatal.
  persistent.remove(AiSub.KEY);ok(AiSub.state()!=null&&AiSub.state().records.isEmpty(),"saves without the blob load with empty state");
  AiSub.State partial=new AiSub.State();partial.records=null;AiSub.Record loose=new AiSub.Record();loose.subs=null;persistent.put(AiSub.KEY,partial);ok(AiSub.state().records!=null,"null record list is repaired");
  AiSub.State withLoose=new AiSub.State();withLoose.records.add(loose);persistent.put(AiSub.KEY,withLoose);ok(AiSub.state().records.get(0).subs!=null,"null subroutine list is repaired");
  ok(AiSub.specs(Arrays.asList("tactical","bogus","tactical","repair","navigation","sensors")).size()==3,"unknown ids are skipped, duplicates dropped, cap of three enforced on load");
  // Command Crew's own state is untouched by this feature.
  persistent.put(Plugin.KEY,new Plugin.State());Plugin.State before=Plugin.state();AiSub.state();ok(Plugin.state()==before&&!persistent.containsKey("kete_ai_state"),"Command Crew state is untouched");
 }

 static Ship autoShip(String id,PersonAPI core,boolean penalty){
  Ship s=aiShip(id,core);s.automated=true;final boolean pen=penalty;
  s.hull=proxy(ShipHullSpecAPI.class,(n,t,a)->{if(n.equals("getHullSize"))return HullSize.CRUISER;if(n.equals("hasTag"))return pen?"auto_penalty".equals(a[0]):"no_auto_penalty".equals(a[0]);return null;});
  return s;
 }
 static void effects(){
  world();Ship s=autoShip("auto",core("auto_core","gamma_core"),true);days(1);AiSub.Record r=AiSub.find(s.api);r.subs.addAll(Arrays.asList("tactical","navigation","repair"));
  s.api.updateStats();MutableShipStatsAPI st=s.stats.api;
  close(st.getSuppliesPerMonth().getModifiedValue(),130,"three subroutines add 30 percent supply upkeep on an automated hull");
  close(st.getMaxCombatReadiness().getModifiedValue()-100,.3f*Automated.MAX_CR_PENALTY,"Automation penalty reduced by 30 percent of its original amount");
  s.api.updateStats();s.api.updateStats();close(st.getSuppliesPerMonth().getModifiedValue(),130,"reapplying never stacks upkeep");close(st.getMaxCombatReadiness().getModifiedValue()-100,.3f*Automated.MAX_CR_PENALTY,"reapplying never stacks the mitigation");
  r.subs.remove(2);r.subs.remove(1);s.api.updateStats();close(st.getSuppliesPerMonth().getModifiedValue(),110,"one subroutine adds 10 percent upkeep");close(st.getMaxCombatReadiness().getModifiedValue()-100,.1f*Automated.MAX_CR_PENALTY,"one subroutine reduces the penalty by 10 percent");
  close(AiSub.mitigation(9),.3f,"mitigation is capped at 30 percent");close(AiSub.upkeep(9),30,"upkeep is capped at three subroutines");close(AiSub.mitigation(0),0,"no subroutines, no mitigation");
  float saved=Automated.MAX_CR_PENALTY;try{Automated.MAX_CR_PENALTY=-1f;r.subs.addAll(Arrays.asList("navigation","repair"));s.api.updateStats();ok(st.getMaxCombatReadiness().getModifiedValue()-100>=0-1e-6f&&st.getMaxCombatReadiness().getModifiedValue()-100<=1e-6f,"a bad penalty value can never turn the mitigation into an inverted effect");}finally{Automated.MAX_CR_PENALTY=saved;}
  r.subs.clear();r.subs.addAll(Arrays.asList("tactical","navigation","repair"));
  // Automated hull with no penalty gets upkeep but no mitigation.
  world();Ship noPen=autoShip("nopen",core("nopen_core","gamma_core"),false);days(1);AiSub.find(noPen.api).subs.addAll(Arrays.asList("tactical","navigation"));noPen.api.updateStats();
  close(noPen.stats.api.getMaxCombatReadiness().getModifiedValue(),100,"no Automation penalty means nothing to mitigate");close(noPen.stats.api.getSuppliesPerMonth().getModifiedValue(),120,"upkeep still applies on an automated hull");
  // Ordinary hull: specialisation bonus only, upkeep and mitigation are automated-only.
  world();Ship plain=aiShip("plain",core("plain_core","gamma_core"));days(1);AiSub.find(plain.api).subs.addAll(Arrays.asList("tactical","navigation"));plain.api.updateStats();
  close(plain.stats.api.getSuppliesPerMonth().getModifiedValue(),100,"no upkeep on a non-automated hull");close(plain.stats.api.getMaxCombatReadiness().getModifiedValue(),100,"no mitigation on a non-automated hull");
  close(plain.stats.api.getAutofireAimAccuracy().getModifiedValue(),100.15f,"Tactical Coordination improves autofire accuracy");close(plain.stats.api.getAcceleration().getModifiedValue(),110,"Predictive Navigation improves acceleration");
  // Bonus scales with core grade but never with development.
  world();Ship alpha=aiShip("alpha",core("alpha_c","alpha_core"));days(1);AiSub.find(alpha.api).subs.add("tactical");alpha.api.updateStats();close(alpha.stats.api.getAutofireAimAccuracy().getModifiedValue(),100.225f,"alpha cores strengthen fixed bonuses");
  // Every specialisation applies and clears fully.
  for(AiSub.Spec sp:AiSub.Spec.values()){world();Ship one=aiShip("one_"+sp.id(),core("one_c_"+sp.id(),"gamma_core"));days(1);AiSub.find(one.api).subs.add(sp.id());one.api.updateStats();
   boolean changed=false;MutableShipStatsAPI o=one.stats.api;changed|=o.getAutofireAimAccuracy().getModifiedValue()!=100||o.getAcceleration().getModifiedValue()!=100||o.getCombatEngineRepairTimeMult().getModifiedValue()!=100||o.getFighterRefitTimeMult().getModifiedValue()!=100||o.getPhaseCloakUpkeepCostBonus().computeEffective(100)!=100||o.getSuppliesPerMonth().getModifiedValue()!=100||o.getSensorStrength().getModifiedValue()!=100||o.getDynamic().getMod(Stats.ELECTRONIC_WARFARE_FLAT).computeEffective(0)!=0;
   ok(changed,sp.title+" changes a stat");AiSub.clear(o);
   ok(o.getAutofireAimAccuracy().getModifiedValue()==100&&o.getAcceleration().getModifiedValue()==100&&o.getCombatEngineRepairTimeMult().getModifiedValue()==100&&o.getFighterRefitTimeMult().getModifiedValue()==100&&o.getPhaseCloakUpkeepCostBonus().computeEffective(100)==100&&o.getSuppliesPerMonth().getModifiedValue()==100&&o.getSensorStrength().getModifiedValue()==100&&o.getDynamic().getMod(Stats.ELECTRONIC_WARFARE_FLAT).computeEffective(0)==0,sp.title+" clears fully");}
  world();Ship ew=aiShip("ew",core("ew_c","gamma_core"));days(1);AiSub.find(ew.api).subs.add("ew");ew.api.updateStats();close(ew.stats.api.getDynamic().getMod(Stats.ELECTRONIC_WARFARE_FLAT).computeEffective(0),5,"Electronic Warfare adds ECM rating");
  // Display and warning text.
  world();Ship d=autoShip("describe",core("describe_c","beta_core"),true);days(1);AiSub.find(d.api).subs.addAll(Arrays.asList("tactical","repair"));
  String all=String.join("\n",AiSub.describe(d.api));ok(all.contains("2/3")&&all.contains("Tactical Coordination")&&all.contains("(empty)")&&all.contains("permanently destroy its 2 developed subroutines. This action cannot be undone."),"description shows slots, bonuses and the exact removal warning");
  ok(all.contains("Supply upkeep +20%")&&all.contains("reduced by 20%"),"description shows upkeep and Automation effects");
  ok(AiSub.describe(new Ship("hum",HullSize.CRUISER).api).isEmpty(),"no description for a human-captained ship");
 }

 /** A fleet member in another fleet, with enough surface to be generated and linked. */
 static FleetMemberAPI npcMember(String id,String grade,final CampaignFleetAPI[] owner,final List<FleetMemberAPI> members,final boolean[] linked){
  PersonAPI core=core("npc_core_"+id,grade);StatsMock stats=new StatsMock();final ShipVariantAPI[] variant={null};final Set<String> mods=new HashSet<String>();
  ShipHullSpecAPI hull=proxy(ShipHullSpecAPI.class,(n,t,a)->n.equals("getHullSize")?HullSize.CRUISER:null);
  variant[0]=proxy(ShipVariantAPI.class,(n,t,a)->{if(n.equals("clone"))return variant[0];if(n.equals("getHullSpec"))return hull;if(n.equals("hasHullMod"))return mods.contains(a[0]);if(n.equals("addPermaMod")){mods.add((String)a[0]);return null;}return null;});
  FleetDataAPI data=proxy(FleetDataAPI.class,(n,t,a)->n.equals("getFleet")?owner[0]:n.equals("getMembersListCopy")?new ArrayList<FleetMemberAPI>(members):null);
  FleetMemberAPI m=proxy(FleetMemberAPI.class,(n,t,a)->{if(n.equals("getId")||n.equals("getShipName"))return id;if(n.equals("getCaptain"))return core;if(n.equals("getHullSpec"))return hull;if(n.equals("getVariant"))return variant[0];if(n.equals("getStats"))return stats.api;if(n.equals("getFleetData"))return data;if(n.equals("setVariant"))return null;if(n.equals("updateStats")){linked[0]=true;return null;}return null;});
  stats.member=m;return m;
 }
 static void npc(){
  world();Random random=new Random(7);
  int[] lo={0,1,2},hi={1,2,3};String[] grades={"gamma_core","beta_core","alpha_core"};
  for(int g=0;g<3;g++){int min=9,max=-1;for(int i=0;i<5000;i++){int n=AiSub.npcCount(grades[g],i%2==0,random);min=Math.min(min,n);max=Math.max(max,n);}ok(min==lo[g]&&max==hi[g],grades[g]+" NPC cores carry "+lo[g]+"-"+hi[g]+" subroutines (saw "+min+"-"+max+")");}
  int flagTotal=0,plainTotal=0;for(int i=0;i<20000;i++){flagTotal+=AiSub.npcCount("beta_core",true,random);plainTotal+=AiSub.npcCount("beta_core",false,random);}ok(flagTotal>plainTotal,"flagships are weighted toward more subroutines");
  final CampaignFleetAPI[] owner={null};final List<FleetMemberAPI> members=new ArrayList<FleetMemberAPI>();final boolean[] linked={false};
  owner[0]=proxy(CampaignFleetAPI.class,(n,t,a)->n.equals("getId")?"npc_ai_fleet":n.equals("isInflated")?true:n.equals("getFleetData")?proxy(FleetDataAPI.class,(n2,t2,a2)->n2.equals("getMembersListCopy")?new ArrayList<FleetMemberAPI>(members):null):n.equals("getFlagship")&&!members.isEmpty()?members.get(0):null);
  for(int i=0;i<60;i++)members.add(npcMember("npc_ai_"+i,grades[i%3],owner,members,linked));
  for(FleetMemberAPI m:members){
   List<AiSub.Spec> subs=AiSub.subsFor(m);String grade=m.getCaptain().getAICoreId();int idx="gamma_core".equals(grade)?0:"beta_core".equals(grade)?1:2;
   ok(subs.size()>=lo[idx]&&subs.size()<=hi[idx]&&new HashSet<AiSub.Spec>(subs).size()==subs.size()&&subs.size()<=AiSub.MAX_SUBS,"generated NPC set respects the grade range, uniqueness and cap");
   AiSub.Profile p=AiSub.profile(m);for(AiSub.Spec sp:subs)ok(AiSub.weights(p).get(sp)>0,"generated NPC subroutines are compatible with the ship");
   ok(AiSub.subsFor(m).equals(subs),"generated NPC set is stable across calls");
  }
  // Applying uses the same effect code, including the same automated-only upkeep rule.
  FleetMemberAPI one=members.get(2);int count=AiSub.subsFor(one).size();
  // NPC decoration links ships that have subroutines and nobody else.
  NpcCrew.decorate(owner[0]);
  ok(linked[0],"decorating an NPC fleet links AI ships that carry subroutines");
  ok(count>=2,"alpha NPC core carries at least two subroutines");
  // Player-owned ships never take the NPC path.
  world();Ship mine=aiShip("mine",core("mine_c","alpha_core"));ok(AiSub.subsFor(mine.api).isEmpty(),"a player ship gets subroutines only through its own record");
 }

 static void integration(){
  world();Ship s=aiShip("integrated",core("int_c","gamma_core"));days(1);AiSub.find(s.api).subs.add("tactical");
  Plugin.sync(true);ok(s.variant.hasHullMod(Plugin.MOD),"a ship with subroutines receives the Command Crew link hullmod");
  Ship none=aiShip("no_subs",core("no_subs_c","gamma_core"));Plugin.sync(true);ok(!none.variant.hasHullMod(Plugin.MOD),"an AI ship without subroutines is not touched");
  close(s.stats.api.getAutofireAimAccuracy().getModifiedValue(),100.15f,"sync applies the bound subroutine");
  AiSub.find(s.api).subs.add("navigation");Plugin.sync(false);close(s.stats.api.getAcceleration().getModifiedValue(),110,"a new subroutine re-applies stats through the sync signature");
  // Command Crew behaviour for AI ships is unchanged.
  ok(!Plugin.captain(s.api)&&Plugin.active(s.api).isEmpty(),"AI-captained ships still take no human Command Crew");
  // Offer dialog flow is gated and one-shot.
  world();Ship o=aiShip("offer",core("offer_c","gamma_core"));days(60);AiSub.Record r=AiSub.pendingOffer();ok(r!=null,"offer pending");r.offered=true;ok(AiSub.pendingOffer()==null,"an offer already shown is not repeated");
  // Sync tick drives development and offers; paused frames only reconcile.
  // Fleet and Refit screens pause campaign time; a core swapped there must still be caught.
  world();Ship screen=aiShip("screen",core("screen_c","gamma_core"));days(1);AiSub.find(screen.api).subs.add("tactical");paused=true;Plugin.Sync sync=new Plugin.Sync();
  sync.advance(1f);ok(AiSub.count(screen.api)==1,"a paused frame with an unchanged core keeps subroutines");
  screen.captain=core("screen_swap","gamma_core");for(int i=0;i<10;i++)sync.advance(0f);ok(AiSub.state().records.isEmpty(),"a core swapped on a paused screen is caught without waiting for time to pass");
  screen.captain=core("screen_c","gamma_core");for(int i=0;i<10;i++)sync.advance(0f);ok(AiSub.count(screen.api)==0,"swapping back while paused does not restore subroutines");paused=false;
  Global.setSector(null);AiSub.advance(1f);AiSub.reconcile();ok(AiSub.state()==null,"no sector, no failure");init();
 }
}
