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
  final MemoryAPI mem=proxy(MemoryAPI.class,(n,t,a)->{if(n.equals("get"))return memory.get(a[0]);if(n.equals("contains"))return memory.containsKey(a[0]);if(n.equals("set")){memory.put((String)a[0],a[1]);return null;}if(n.equals("getString")){Object v=memory.get(a[0]);return v==null?null:String.valueOf(v);}if(n.equals("getFloat")){Object v=memory.get(a[0]);return v==null?0f:((Number)v).floatValue();}if(n.equals("unset")){memory.remove(a[0]);return null;}return null;});
  return proxy(PersonAPI.class,(n,t,a)->{if(n.equals("getId")||n.equals("getNameString"))return id;if(n.equals("isAICore"))return grade!=null;if(n.equals("getAICoreId"))return grade;if(n.equals("getMemoryWithoutUpdate"))return mem;return null;});
 }
 static CargoAPI cargo(){
  return proxy(CargoAPI.class,(n,t,a)->{if(n.equals("getCredits"))return wallet;if(n.equals("getCommodityQuantity"))return commodities.containsKey(a[0])?commodities.get(a[0]):0f;if(n.equals("addCommodity")){commodities.put((String)a[0],(commodities.containsKey(a[0])?commodities.get(a[0]):0f)+((Number)a[1]).floatValue());return null;}if(n.equals("removeCommodity")){commodities.put((String)a[0],commodities.get(a[0])-((Number)a[1]).floatValue());return null;}return null;});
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
  reset();paused=false;persistent.remove(AiSub.KEY);AiSub.storage=r->AiSub.UNKNOWN;AiPortraits.source=()->Arrays.asList("p/a.png","p/b.png","p/c.png");AiPortraits.reset();
 }
 static Ship aiShip(String shipId,PersonAPI core){Ship s=new Ship(shipId,HullSize.CRUISER);s.captain=core;if(core!=null&&AiPersonality.state()!=null){AiPersonality.Watch w=new AiPersonality.Watch();w.person=core.getId();w.offered=true;AiPersonality.state().watches.add(w);}return s;}
 static Ship freshShip(String shipId,PersonAPI core){Ship s=new Ship(shipId,HullSize.CRUISER);s.captain=core;return s;}
 static void days(int n){for(int i=0;i<n;i++)AiSub.advance(1f);}
 static AiSub.Profile open(){AiSub.Profile p=new AiSub.Profile();p.carrier=true;p.phase=true;p.ecm=true;p.surveying=true;p.fuel=500;p.cargo=500;p.speed=130;p.armor=800;return p;}
 static boolean told(String fragment){for(String m:messages)if(m.contains(fragment))return true;return false;}

 public static void main(String[] args)throws Exception{
  init();eligibility();serviceAndDevelopment();generation();affordability();slotStates();portraits();iconAssets();surfaces();bindingAndLoss();storageRules();persistence();effects();npc();integration();csvRows();personalityFirst();
  System.out.println("PASS: "+checks+" AI subroutine eligibility, development, binding, storage, save, effect, NPC and integration checks");
 }


 static void eligibility(){
  world();
  ok(AiSub.eligibleCore(core("c1","gamma_core"))&&AiSub.eligibleCore(core("c2","beta_core"))&&AiSub.eligibleCore(core("c3","alpha_core")),"gamma, beta and alpha cores are eligible");
  ok(AiSub.eligibleCore(core("c4","omega_core"))&&AiSub.eligibleCore(core("c4b","seraph_core")),"other AI core types are eligible, keyed by their internal id");
  ok(AiSub.eligibleCore(core("c4c","sierra_core"))&&AiSub.eligibleCore(core("c4d","rat_seraph_core")),"named cores (Sierra) and the Seraph Core still develop subroutines");
  ok(!AiSub.eligibleCore(core("c5",null))&&!AiSub.eligibleCore(core("c6",""))&&!AiSub.eligibleCore(null),"humans, empty ids and null are not");
  ok(AiSub.strength("alpha_core")>AiSub.strength("beta_core")&&AiSub.strength("beta_core")>AiSub.strength("gamma_core"),"core grade scales bonus strength");
  ok(AiSub.strength("omega_core")>AiSub.strength("alpha_core")&&AiSub.strength("seraph_core")==AiSub.strength("gamma_core")&&AiSub.strength(null)==1f,"omega is stronger than alpha; other modded and unknown cores use the base strength");
  ok("Gamma Core".equals(AiSub.coreName("gamma_core"))&&"Omega Core".equals(AiSub.coreName("omega_core"))&&"Seraph Core".equals(AiSub.coreName("seraph_core"))&&"AI core".equals(AiSub.coreName(null)),"core names come from the stable type id");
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
  ok(poor.said("15000 credits")&&poor.said("belong to this ship and this core type")&&poor.said("deactivates them and pauses any development")&&!poor.said("destroys them. Removing"),"cost, duration and the deactivation explanation are still shown");
  credits(1000000);Screen rich=new Screen();new AiOfferDialog("offer_ship").init(rich.api);
  ok(rich.options.contains("authorise")&&rich.disabled.isEmpty()&&!rich.said("cannot afford"),"affordable offer is unchanged and enabled");
  // Forcing the choice anyway still refuses safely.
  credits(5000);float cores=commodities.get("gamma_core");AiSub.Record r=AiSub.find(ship.api);ok(AiSub.authorise(ship.api)!=null&&r.dev==null&&credits()==5000&&commodities.get("gamma_core")==cores,"a forced click while short charges nothing and starts nothing");
  // The Crew Board description says so too, and drops the line once you can pay.
  String all=String.join("\n",AiSub.describe(ship.api));ok(all.contains("Cannot afford yet: still need 10000 more credits."),"panel description shows the shortfall");
  credits(1000000);ok(!String.join("\n",AiSub.describe(ship.api)).contains("Cannot afford"),"shortfall line disappears once affordable");
 }


 /** Issue #52: the slot states and the single reason behind a disabled Begin button. */
 static void slotStates(){
  world();Ship s=aiShip("slot_ship",core("slot_core","gamma_core"));credits(1000000);commodities.put("gamma_core",5f);
  days(1);List<AiSub.Slot> sl=AiSub.slots(s.api);
  ok(sl.size()==3&&sl.get(0).state.equals(AiSub.AVAILABLE)&&sl.get(1).state.equals(AiSub.LOCKED)&&sl.get(2).state.equals(AiSub.LOCKED),"fresh core: slot 1 available, 2 and 3 locked");
  ok(sl.get(0).detail.contains("15000 credits")&&sl.get(1).detail.contains("slot 1"),"available shows cost, locked says what opens it");
  ok(AiSub.initiationBlock(s.api).startsWith("Not yet eligible"),"too early: block explains days left");
  days(59);ok(AiSub.initiationBlock(s.api)==null,"eligible and affordable: no block");
  credits(10);ok(AiSub.initiationBlock(s.api).contains("credits")&&AiSub.find(s.api).dev==null,"short of credits: block says so, nothing changes");
  credits(1000000);ok(AiSub.authorise(s.api)==null,"authorise still works through the shared rule");
  sl=AiSub.slots(s.api);ok(sl.get(0).state.equals(AiSub.DEVELOPING)&&sl.get(0).detail.contains("30 of 30")&&sl.get(1).state.equals(AiSub.LOCKED),"developing slot shows days; later slots stay locked");
  ok(AiSub.initiationBlock(s.api).contains("already in progress"),"block while developing");
  days(30);sl=AiSub.slots(s.api);ok(sl.get(0).state.equals(AiSub.DEVELOPED)&&sl.get(1).state.equals(AiSub.AVAILABLE),"finished slot developed, next available");
  AiSub.Record r=AiSub.find(s.api);r.subs.add("tactical");r.subs.add("repair");ok(AiSub.initiationBlock(s.api).contains("slots are filled")&&AiSub.slots(s.api).get(2).state.equals(AiSub.DEVELOPED),"full ship: block says all filled");
 }

 static void portraits(){
  world();Random random=new Random(5);
  AiSub.Record r=new AiSub.Record();r.coreType="alpha_core";r.ship="portrait_ship";
  AiPortraits.assign(r,AiSub.Spec.TACTICAL,random);AiPortraits.assign(r,AiSub.Spec.REPAIR,random);AiPortraits.assign(r,AiSub.Spec.EW,random);
  ok(r.portraits.size()==3&&new HashSet<String>(r.portraits.values()).size()==3,"each subroutine gets a different portrait while the pool allows");
  ok(AiPortraits.pool().containsAll(r.portraits.values()),"portraits come only from the Gamma pool, even for an alpha core");
  String first=r.portraits.get("tactical");AiPortraits.assign(r,AiSub.Spec.TACTICAL,new Random(99));ok(first.equals(r.portraits.get("tactical")),"an assigned portrait is never rerolled");
  AiPortraits.source=()->Arrays.asList("only/one.png");AiPortraits.reset();AiSub.Record small=new AiSub.Record();for(AiSub.Spec sp:new AiSub.Spec[]{AiSub.Spec.TACTICAL,AiSub.Spec.REPAIR,AiSub.Spec.EW})AiPortraits.assign(small,sp,random);
  ok(small.portraits.size()==3&&new HashSet<String>(small.portraits.values()).size()==1,"a one-portrait pool is reused rather than failing");
  AiPortraits.source=()->new ArrayList<String>();AiPortraits.reset();AiSub.Record none=new AiSub.Record();AiPortraits.assign(none,AiSub.Spec.TACTICAL,random);ok(none.portraits.isEmpty()&&AiPortraits.choose(random,null)==null,"an empty pool assigns nothing and does not fail");
  AiPortraits.source=()->{throw new IllegalStateException("broken mod data");};AiPortraits.reset();ok(AiPortraits.pool().isEmpty(),"a failing pool source degrades to an empty pool");
  AiPortraits.source=()->Arrays.asList("p/a.png","p/b.png","p/c.png");AiPortraits.reset();
  // Sets created before portraits existed get a stable one on first sight.
  AiSub.Record legacy=new AiSub.Record();legacy.ship="legacy_ship";legacy.coreType="gamma_core";legacy.subs.add("tactical");
  String a=AiPortraits.portrait(legacy,"tactical");ok(a!=null&&a.equals(AiPortraits.portrait(legacy,"tactical"))&&legacy.portraits.get("tactical").equals(a),"a legacy subroutine is given a portrait once and keeps it");
  AiSub.Record twin=new AiSub.Record();twin.ship="legacy_ship";twin.coreType="gamma_core";twin.subs.add("tactical");ok(a.equals(AiPortraits.portrait(twin,"tactical")),"the legacy choice is deterministic, so a reload before saving agrees");
  ok(AiPortraits.portrait(legacy,"repair")==null&&AiPortraits.portrait(null,"tactical")==null&&AiPortraits.portrait(legacy,null)==null,"no portrait for a subroutine the pairing does not have");
  ok(AiPortraits.load()!=null,"loading the real pool never fails without the game");
  // End to end: development completion assigns a portrait that is saved on the record.
  world();Ship s=aiShip("pship",core("pcore","gamma_core"));days(60);AiSub.authorise(s.api);days(30);AiSub.Record done=AiSub.find(s.api);
  ok(done.subs.size()==1&&done.portraits.size()==1&&AiPortraits.pool().contains(done.portraits.get(done.subs.get(0))),"a completed development stores its portrait on the record");
 }

 /** What each screen decides to show, independent of drawing. */
 static void iconAssets()throws Exception{
  String settings=new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("data/config/settings.json")),"UTF-8");
  for(AiSub.Spec spec:AiSub.Spec.values()){
   java.io.File f=new java.io.File(AiIcons.iconPath(spec));
   ok(f.isFile(),spec.id()+" icon file exists");
   javax.imageio.ImageIO.setUseCache(false);java.awt.image.BufferedImage img=javax.imageio.ImageIO.read(f);
   ok(img!=null&&img.getWidth()==64&&img.getHeight()==64&&img.getColorModel().hasAlpha(),spec.id()+" icon is 64x64 with transparency");
   ok(settings.contains("\"kete_ic_ai_"+spec.id()+"\": \""+AiIcons.iconPath(spec)+"\""),spec.id()+" icon is registered in settings.json under kete_icons");
  }
 }
 static void csvRows(){
  String csv="";try{csv=new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("data/config/LunaSettings.csv")),"UTF-8");}catch(Exception e){}
  int bad=0;for(String line:csv.split("\r?\n")){if(line.isEmpty())continue;int cols=1;boolean q=false;for(char ch:line.toCharArray()){if(ch=='"')q=!q;else if(ch==','&&!q)cols++;}if(cols!=9)bad++;}
  ok(bad==0,"every LunaSettings row has exactly 9 columns (unquoted commas would break the file)");
  ok(!csv.contains("selftest"),"no self-test setting remains");
 }
 static void surfaces(){
  ok(AiIcons.distinct(),"the eight AI silhouettes are unique and none matches a Command Crew department shape");
  for(AiSub.Spec sp:AiSub.Spec.values()){float[] shape=AiIcons.shape(sp);ok(shape.length>=6&&shape.length%2==0,sp.title+" silhouette is a closed polygon");for(float v:shape)ok(v>=-1.0001f&&v<=1.0001f,sp.title+" silhouette stays inside the unit radius");}
  // A human-captained ship with nothing preserved shows no AI mark anywhere.
  world();Ship human=new Ship("plain_human",HullSize.CRUISER);ok(AiSub.view(human.api)==null&&!AiSub.hasSets(human.api),"a human-captained ship has no AI view");
  // An AI-captained ship always has a view, even before its first subroutine.
  Ship fresh=aiShip("view_ai",core("view_core","gamma_core"));AiSub.View none=AiSub.view(fresh.api);ok(none!=null&&none.active&&none.specs.isEmpty(),"a new AI-captained ship shows three empty slots");
  days(1);AiSub.Record r=AiSub.find(fresh.api);r.subs.addAll(Arrays.asList("tactical","repair"));AiPortraits.assign(r,AiSub.Spec.TACTICAL,new Random(1));AiPortraits.assign(r,AiSub.Spec.REPAIR,new Random(2));
  AiSub.View v=AiSub.view(fresh.api);ok(v.active&&v.specs.size()==2&&v.portraits.size()==2&&v.portraits.get(0)!=null&&v.portraits.get(0).equals(r.portraits.get("tactical"))&&v.record==r,"an active view lists specialisations with their stored portraits in order");
  // With the core removed the preserved set is still shown, marked inactive.
  fresh.captain=person(false);AiSub.reconcile();AiSub.View off=AiSub.view(fresh.api);ok(off!=null&&!off.active&&off.specs.size()==2&&off.portraits.get(1).equals(r.portraits.get("repair")),"a preserved set is shown as inactive with the same portraits");
  ok(AiSub.view(fresh.api).record==r,"the inactive view points at the preserved record");
  // The best of several preserved sets is the one shown when no core is installed.
  AiSub.Record other=new AiSub.Record();other.ship=fresh.api.getId();other.coreType="alpha_core";other.coreName="Alpha Core";other.subs.add("navigation");AiSub.state().records.add(other);ok(AiSub.view(fresh.api).record==r,"with several inactive sets the fullest is shown");
  // The refit screen must never strip the link hullmod from a ship that needs it for AI subroutines.
  world();Ship ai=aiShip("refit_ai",core("refit_core","gamma_core"));days(1);AiSub.find(ai.api).subs.add("tactical");ai.mods.add(Plugin.MOD);
  RefitAssignments.align(ai.api,ai.variant);ok(ai.variant.hasHullMod(Plugin.MOD),"refit alignment keeps the link hullmod on an AI ship with subroutines");
  Ship bare=aiShip("refit_bare",core("bare_core","gamma_core"));days(1);bare.mods.add(Plugin.MOD);RefitAssignments.align(bare.api,bare.variant);ok(!bare.variant.hasHullMod(Plugin.MOD),"and still removes it where nothing needs it");
  // Combat reads the active subroutines once per ship, for player and NPC ships alike.
  world();Ship fighter=aiShip("combat_ai",core("combat_core","beta_core"));days(1);AiSub.find(fighter.api).subs.addAll(Arrays.asList("navigation","tactical"));
  ShipAPI combatShip=proxy(ShipAPI.class,(n,t,a)->n.equals("getFleetMemberId")?"combat_ai":n.equals("getFleetMember")?fighter.api:null);
  Portraits plugin=new Portraits();List<AiSub.Spec> seen=plugin.ai(combatShip);ok(seen.size()==2&&seen.get(0)==AiSub.Spec.NAVIGATION&&seen.get(1)==AiSub.Spec.TACTICAL,"combat pips use the ship's active subroutines in order");
  AiSub.find(fighter.api).subs.add("repair");ok(plugin.ai(combatShip).size()==2,"combat reads the set once per battle, so a mid-battle change cannot flicker");
  Plugin.Sync.signatures.clear();fighter.captain=person(false);ok(new Portraits().ai(combatShip).isEmpty(),"a ship with no AI core has no combat AI pips even if a set is preserved");
 }

 static void bindingAndLoss(){
  // Replacing the core with another of the same type keeps the set active: core items are interchangeable.
  world();PersonAPI original=core("orig","beta_core");Ship s=aiShip("ship_b",original);days(1);AiSub.Record r=AiSub.find(s.api);r.subs.addAll(Arrays.asList("tactical","repair"));
  ok(AiSub.count(s.api)==2,"two subroutines installed for the pairing");
  s.captain=core("replacement","beta_core");AiSub.reconcile();
  ok(AiSub.state().records.size()==1&&AiSub.count(s.api)==2&&AiSub.find(s.api)==r,"swapping in a different core of the same type keeps the set active");ok(!told("inactive"),"no deactivation message for a same-type swap");
  // Removing the core deactivates and preserves.
  s.captain=person(false);AiSub.reconcile();
  ok(AiSub.state().records.size()==1&&r.subs.size()==2&&!r.active,"removing the core deactivates the set but keeps it");ok(AiSub.count(s.api)==0&&AiSub.find(s.api)==null,"inactive subroutines grant nothing");
  ok(told("inactive but preserved")&&told("Reinstall a Beta Core"),"removal is announced as inactive and preserved, with how to restore it");ok(!told("destroyed"),"no irreversible-loss wording");
  ok(AiSub.hasSets(s.api),"the ship still reports a preserved set");
  String shown=String.join("\n",AiSub.describe(s.api));ok(shown.contains("Inactive: Beta Core set (2/3): Tactical Coordination, Autonomous Repair")&&shown.contains("Preserved; reinstall a Beta Core to reactivate."),"panel shows the inactive set and how to reactivate it");
  s.api.updateStats();close(s.stats.api.getAutofireAimAccuracy().getModifiedValue(),100,"an inactive set applies no bonuses");
  // A different core type does not wake it and gets its own record.
  s.captain=core("alpha_one","alpha_core");days(1);ok(AiSub.count(s.api)==0&&AiSub.state().records.size()==2&&r.subs.size()==2&&!r.active,"a different core type starts its own empty set and leaves the beta set alone");
  // Reinstalling any core of the original type reactivates the same set.
  s.captain=core("beta_again","beta_core");AiSub.reconcile();ok(AiSub.find(s.api)==r&&AiSub.count(s.api)==2&&r.active&&told("reactivated"),"reinstalling any core of that type reactivates the set");
  ok(AiSub.find(s.api).portraits==r.portraits,"reactivation keeps the same subroutine identity");
  // Separate sets per core type on one ship; only the installed type is active.
  world();Ship multi=aiShip("multi",core("m_beta","beta_core"));days(1);AiSub.find(multi.api).subs.addAll(Arrays.asList("tactical","repair","navigation"));
  multi.captain=core("m_gamma","gamma_core");days(1);AiSub.find(multi.api).subs.add("repair");
  ok(AiSub.state().records.size()==2&&AiSub.count(multi.api)==1,"each core type keeps its own set and only the installed type is active");
  multi.captain=core("m_beta2","beta_core");AiSub.reconcile();ok(AiSub.count(multi.api)==3,"switching back activates the beta set with its three");
  multi.captain=core("m_gamma2","gamma_core");AiSub.reconcile();ok(AiSub.count(multi.api)==1&&AiSub.state().records.size()==2,"switching again leaves both sets intact");
  // A core moved to another ship never carries subroutines with it, and the old ship keeps its own.
  world();PersonAPI mover=core("mover","alpha_core");Ship from=aiShip("from",mover);Ship to=aiShip("to",core("other","gamma_core"));days(1);AiSub.find(from.api).subs.addAll(Arrays.asList("tactical","navigation","repair"));
  from.captain=person(false);to.captain=mover;days(1);AiSub.reconcile();
  ok(AiSub.count(to.api)==0,"transferring a core to another ship never transfers subroutines");ok(AiSub.find(to.api)!=null&&AiSub.find(to.api).subs.isEmpty()&&AiSub.find(to.api).ship.equals("to"),"the destination starts with its own empty record");
  ok(AiSub.recordsFor(from.api).size()==1&&AiSub.recordsFor(from.api).get(0).subs.size()==3,"the original ship keeps its three, inactive");
  // Ship destruction destroys everything, even if the core survives elsewhere, and a single missing frame is tolerated.
  world();PersonAPI survivor=core("survivor","beta_core");Ship doomed=aiShip("doomed",survivor);days(1);AiSub.find(doomed.api).subs.add("repair");
  fleet.remove(doomed.api);AiSub.storage=x->AiSub.NOT_FOUND;
  AiSub.reconcile();AiSub.reconcile();ok(AiSub.state().records.size()==1,"a ship missing for two checks keeps its subroutines (no single-frame loss)");
  AiSub.reconcile();ok(AiSub.state().records.isEmpty()&&told("ship was lost"),"destroying the ship destroys its subroutines");
  Ship rescued=aiShip("rescued_elsewhere",survivor);AiSub.reconcile();ok(AiSub.count(rescued.api)==0,"recovering the core onto another ship gives it nothing");
  // Fleet view: a ship picked up and held while the game is paused is absent for many paused checks and must lose nothing.
  world();Ship away=aiShip("away",core("away_core","gamma_core"));days(1);AiSub.find(away.api).subs.addAll(Arrays.asList("tactical","repair"));fleet.remove(away.api);
  FleetCommand.Fleet fc=new FleetCommand.Fleet();fc.id="fcA";fc.shipIds.add(away.id);FleetCommand.state().fleets.add(fc);
  ok(AiSub.subsFor(away.api).size()==2,"subroutines stay active on a ship away in a Fleet Command fleet");
  fleet.add(away.api);fc.shipIds.clear();ok(AiSub.subsFor(away.api).size()==2,"the same two subroutines are there when the ship returns");
  fleet.remove(away.api);FleetCommand.state().fleets.remove(fc);
  world();Ship held=aiShip("held",core("held_core","gamma_core"));days(1);AiSub.find(held.api).subs.addAll(Arrays.asList("tactical","repair"));fleet.remove(held.api);AiSub.storage=x->AiSub.NOT_FOUND;
  for(int i=0;i<50;i++)AiSub.reconcile(false);ok(AiSub.state().records.size()==1&&AiSub.find(held.api)!=null&&AiSub.find(held.api).subs.size()==2&&AiSub.find(held.api).missing==0,"a ship held in the fleet view for 50 paused checks keeps its subroutines");
  fleet.add(held.api);AiSub.reconcile(false);ok(AiSub.count(held.api)==2,"and has them when it is put back");
  fleet.remove(held.api);for(int i=0;i<3;i++)AiSub.reconcile();ok(AiSub.state().records.isEmpty(),"while real elapsed time still judges a ship that is truly gone");
  // A glitchy frame that recovers must reset the counter.
  world();Ship flicker=aiShip("flicker",core("flicker_core","gamma_core"));days(1);AiSub.find(flicker.api).subs.add("tactical");fleet.remove(flicker.api);AiSub.storage=x->AiSub.NOT_FOUND;AiSub.reconcile();AiSub.reconcile();
  fleet.add(flicker.api);AiSub.reconcile();ok(AiSub.find(flicker.api).missing==0,"reappearing resets the missing-ship counter");fleet.remove(flicker.api);AiSub.reconcile();AiSub.reconcile();ok(AiSub.state().records.size()==1,"counter restarted after reappearing");
  // A destroyed ship's inactive sets are destroyed too.
  world();Ship bare=aiShip("bare",core("bare_core","gamma_core"));days(1);AiSub.find(bare.api).subs.add("repair");bare.captain=person(false);AiSub.reconcile();fleet.remove(bare.api);AiSub.storage=x->AiSub.NOT_FOUND;for(int i=0;i<3;i++)AiSub.reconcile();
  ok(AiSub.state().records.isEmpty(),"a lost ship takes its inactive sets with it");
  // Development pauses when the core is removed and resumes when the type returns; nothing is refunded or forfeited.
  world();Ship busy=aiShip("busy",core("busy_core","gamma_core"));days(60);AiSub.Record b=AiSub.find(busy.api);float before=credits();AiSub.authorise(busy.api);float spent=credits();ok(spent<before,"development was paid for");
  days(10);ok(Math.abs(b.dev.left-20)<.001f,"ten days progressed");
  busy.captain=person(false);AiSub.reconcile();ok(b.dev!=null&&!b.active&&told("development paused with 20 of 30 days remaining"),"removing the core pauses development and says how much remains");
  days(100);ok(Math.abs(b.dev.left-20)<.001f&&b.subs.isEmpty(),"a paused development does not progress and does not finish");ok(credits()==spent,"nothing is refunded or charged again");
  ok(String.join("\n",AiSub.describe(busy.api)).contains("Development paused with 20 of 30 days remaining."),"the panel shows the paused development");
  busy.captain=core("busy_beta","beta_core");AiSub.reconcile();days(100);ok(Math.abs(b.dev.left-20)<.001f&&!b.active,"a different core type does not advance the paused development of the preserved set");
  busy.captain=person(false);AiSub.reconcile();
  busy.captain=core("busy_core_2","gamma_core");AiSub.reconcile();ok(told("development resumes with 20 days remaining"),"reinstalling announces that development resumes");
  days(19);ok(b.subs.isEmpty(),"not finished yet");days(1);ok(b.subs.size()==1&&b.dev==null&&told("developed"),"development finishes after the remaining time");
  // A mothballed or inactive ship never accrues service for an inactive set.
  world();Ship idle=aiShip("idle",core("idle_core","gamma_core"));days(5);AiSub.Record ir=AiSub.find(idle.api);idle.captain=person(false);days(100);ok(ir.service==5f,"an inactive set accrues no service days");
 }


 static void storageRules(){
  world();Ship s=aiShip("stored",core("stored_core","gamma_core"));days(1);AiSub.find(s.api).subs.add("repair");fleet.remove(s.api);
  AiSub.storage=x->AiSub.IN_STORAGE;for(int i=0;i<10;i++)AiSub.reconcile();ok(AiSub.state().records.size()==1&&AiSub.state().records.get(0).subs.size()==1,"a stored ship keeps its set");
  AiSub.storage=x->AiSub.UNKNOWN;for(int i=0;i<10;i++)AiSub.reconcile();ok(AiSub.state().records.size()==1,"an unreadable storage state never destroys anything");
  // Stripped of its core while in storage: everything is preserved.
  world();PersonAPI c=core("round_trip","beta_core");Ship t=aiShip("round_trip_ship",c);days(1);AiSub.find(t.api).subs.addAll(Arrays.asList("tactical","repair"));
  t.captain=person(false);fleet.remove(t.api);AiSub.storage=x->AiSub.IN_STORAGE;for(int i=0;i<5;i++)AiSub.reconcile();ok(AiSub.state().records.size()==1&&AiSub.state().records.get(0).subs.size()==2,"storage preserves sets even with no core installed");
  fleet.add(t.api);AiSub.reconcile();ok(AiSub.count(t.api)==0&&AiSub.hasSets(t.api),"taken out with no core: still inactive and preserved");
  t.captain=core("fresh_beta","beta_core");AiSub.reconcile();ok(AiSub.count(t.api)==2,"a new core of the same type reactivates the set after storage");
  // A different core type taken out of storage never wakes another type's set.
  t.captain=core("fresh_alpha","alpha_core");AiSub.reconcile();ok(AiSub.count(t.api)==0&&AiSub.state().records.get(0).subs.size()==2,"a different type leaves the stored set untouched");
  // Not found anywhere for long enough is a lost ship.
  world();Ship gone=aiShip("sold",core("sold_core","gamma_core"));days(1);AiSub.find(gone.api).subs.add("repair");fleet.remove(gone.api);AiSub.storage=x->AiSub.NOT_FOUND;for(int i=0;i<3;i++)AiSub.reconcile();
  ok(AiSub.state().records.isEmpty(),"a ship found nowhere (sold, lost) loses its sets, so nothing can be duplicated");
  Ship bought=aiShip("sold",core("sold_core","gamma_core"));ok(AiSub.count(bought.api)==0,"buying a ship back with the same id starts with no subroutines");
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
  s.captain=core("someone_else","beta_core");ok(AiSub.find(s.api)!=null&&AiSub.count(s.api)==1,"after load, any core of the saved type picks the set back up");
  s.captain=core("someone_alpha","alpha_core");ok(AiSub.count(s.api)==0&&AiSub.state().records.size()==1&&AiSub.state().records.get(0).subs.size()==1,"a different core type does not use the saved set and does not destroy it");s.captain=core("persist_core","beta_core");
  ok(AiSub.state().records.get(0).portraits.equals(((AiSub.State)x.fromXML(x.toXML(AiSub.state()))).records.get(0).portraits)&&AiSub.state().records.get(0).portraits.size()==1,"subroutine portraits survive save and load unchanged");
  AiSub.Record old=new AiSub.Record();old.core="old_person";old.coreType="beta_core";old.coreName="Beta Core";old.ship="persist_ship";old.shipName="x";old.subs.add("repair");old.portraits=null;AiSub.State legacy=new AiSub.State();legacy.records.add(old);persistent.put(AiSub.KEY,legacy);
  ok(AiSub.state().records.get(0).portraits!=null&&AiSub.find(s.api)==old,"a record saved before portraits existed loads, keyed by ship and core type");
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
  close(st.getMaxCombatReadiness().getModifiedValue(),100,"the Automation CR penalty is left exactly as the game computes it");
  s.api.updateStats();s.api.updateStats();close(st.getSuppliesPerMonth().getModifiedValue(),130,"reapplying never stacks upkeep");
  r.subs.remove(2);r.subs.remove(1);s.api.updateStats();close(st.getSuppliesPerMonth().getModifiedValue(),110,"one subroutine adds 10 percent upkeep");
  close(AiSub.mitigation(9),.3f,"mitigation is capped at 30 percent");close(AiSub.upkeep(9),30,"upkeep is capped at three subroutines");close(AiSub.mitigation(0),0,"no subroutines, no mitigation");
  // Fleet automated ship points: the captain's multiplier is lowered, never stacked, and restored.
  world();Ship pts=autoShip("pts",core("pts_core","gamma_core"),true);days(1);AiSub.Record pr=AiSub.find(pts.api);com.fs.starfarer.api.campaign.rules.MemoryAPI pm=pts.captain.getMemoryWithoutUpdate();
  pm.set(AiSub.POINTS_MULT,.5f);pr.subs.addAll(Arrays.asList("tactical","navigation","repair"));AiSub.syncAutomationPoints();
  close(pm.getFloat(AiSub.POINTS_MULT),.35f,"three subroutines cut the core's 0.5 points multiplier by 30 percent");AiSub.syncAutomationPoints();AiSub.syncAutomationPoints();close(pm.getFloat(AiSub.POINTS_MULT),.35f,"syncing again never stacks");
  pr.subs.remove(2);AiSub.syncAutomationPoints();close(pm.getFloat(AiSub.POINTS_MULT),.4f,"one fewer subroutine gives back its share (two left: 20 percent)");
  pr.subs.clear();AiSub.syncAutomationPoints();close(pm.getFloat(AiSub.POINTS_MULT),.5f,"no subroutines restores the original multiplier");ok(!pm.contains(AiSub.POINTS_ORIG),"nothing is left behind once restored");
  // The core's flat points are scaled too, and restored.
  world();Ship fv=autoShip("flatval",core("fv_core","gamma_core"),true);days(1);AiSub.find(fv.api).subs.addAll(Arrays.asList("tactical","navigation"));com.fs.starfarer.api.campaign.rules.MemoryAPI fm=fv.captain.getMemoryWithoutUpdate();fm.set(AiSub.POINTS_MULT,2f);fm.set(AiSub.POINTS_VALUE,10f);AiSub.syncAutomationPoints();
  close(fm.getFloat(AiSub.POINTS_MULT),1.6f,"flat-value core: multiplier scaled by 20 percent");close(fm.getFloat(AiSub.POINTS_VALUE),8f,"flat-value core: flat points scaled by 20 percent");
  AiSub.syncAutomationPoints();close(fm.getFloat(AiSub.POINTS_VALUE),8f,"flat points never stack");AiSub.find(fv.api).subs.clear();AiSub.syncAutomationPoints();close(fm.getFloat(AiSub.POINTS_MULT),2f,"multiplier restored");close(fm.getFloat(AiSub.POINTS_VALUE),10f,"flat points restored");
  // A core with no multiplier at all counts as 1.
  world();Ship nm=autoShip("nomult",core("nm_core","gamma_core"),true);days(1);AiSub.find(nm.api).subs.addAll(Arrays.asList("tactical"));AiSub.syncAutomationPoints();
  com.fs.starfarer.api.campaign.rules.MemoryAPI nmm=nm.captain.getMemoryWithoutUpdate();close(nmm.getFloat(AiSub.POINTS_MULT),.9f,"a missing multiplier is treated as 1");AiSub.find(nm.api).subs.clear();AiSub.syncAutomationPoints();ok(!nmm.contains(AiSub.POINTS_MULT),"and is removed again when restored");
  // Not automated: no effect.
  world();Ship hum=aiShip("plainpts",core("plainpts_core","gamma_core"));days(1);AiSub.find(hum.api).subs.addAll(Arrays.asList("tactical"));AiSub.syncAutomationPoints();ok(!hum.captain.getMemoryWithoutUpdate().contains(AiSub.POINTS_MULT),"a non-automated hull's points are untouched");
  r.subs.clear();r.subs.addAll(Arrays.asList("tactical","navigation","repair"));
  // Automated hull with no penalty still gets upkeep.
  world();Ship noPen=autoShip("nopen",core("nopen_core","gamma_core"),false);days(1);AiSub.find(noPen.api).subs.addAll(Arrays.asList("tactical","navigation"));noPen.api.updateStats();
  close(noPen.stats.api.getMaxCombatReadiness().getModifiedValue(),100,"CR is never touched");close(noPen.stats.api.getSuppliesPerMonth().getModifiedValue(),120,"upkeep still applies on an automated hull");
  // Ordinary hull: specialisation bonus only, upkeep and mitigation are automated-only.
  world();Ship plain=aiShip("plain",core("plain_core","gamma_core"));days(1);AiSub.find(plain.api).subs.addAll(Arrays.asList("tactical","navigation"));plain.api.updateStats();
  close(plain.stats.api.getSuppliesPerMonth().getModifiedValue(),100,"no upkeep on a non-automated hull");close(plain.stats.api.getMaxCombatReadiness().getModifiedValue(),100,"no mitigation on a non-automated hull");
  close(plain.stats.api.getAutofireAimAccuracy().getModifiedValue(),100.15f,"Tactical Coordination improves autofire accuracy");close(plain.stats.api.getAcceleration().getModifiedValue(),110,"Predictive Navigation improves acceleration");
  // Bonus scales with core grade but never with development.
  world();Ship alpha=aiShip("alpha",core("alpha_c","alpha_core"));days(1);AiSub.find(alpha.api).subs.add("tactical");alpha.api.updateStats();close(alpha.stats.api.getAutofireAimAccuracy().getModifiedValue(),100.225f,"alpha cores strengthen fixed bonuses");
  Ship omega=aiShip("omega",core("omega_c","omega_core"));days(1);AiSub.find(omega.api).subs.add("tactical");omega.api.updateStats();close(omega.stats.api.getAutofireAimAccuracy().getModifiedValue(),100.2625f,"omega cores strengthen fixed bonuses more than alpha");
  Ship seraph=aiShip("seraph",core("seraph_c","seraph_core"));days(1);AiSub.find(seraph.api).subs.add("tactical");seraph.api.updateStats();close(seraph.stats.api.getAutofireAimAccuracy().getModifiedValue(),100.15f,"a modded core such as Seraph gets the base strength");
  // Every effect stays sane at the strongest grade: no multiplier reaches zero or goes negative.
  for(AiSub.Spec spec:AiSub.Spec.values()){Ship all=aiShip("omega_"+spec.id(),core("omega_"+spec.id(),"omega_core"));days(1);AiSub.find(all.api).subs.add(spec.id());all.api.updateStats();ok(all.stats.api.getSuppliesPerMonth().getModifiedValue()>0&&all.stats.api.getEmpDamageTakenMult().getModifiedValue()>0&&all.stats.api.getCombatEngineRepairTimeMult().getModifiedValue()>0&&all.stats.api.getFighterRefitTimeMult().getModifiedValue()>0&&all.stats.api.getPhaseCloakUpkeepCostBonus().computeEffective(1f)>0,"omega "+spec.id()+" leaves every multiplier positive");}
  // Every specialisation applies and clears fully.
  for(AiSub.Spec sp:AiSub.Spec.values()){world();Ship one=aiShip("one_"+sp.id(),core("one_c_"+sp.id(),"gamma_core"));days(1);AiSub.find(one.api).subs.add(sp.id());one.api.updateStats();
   boolean changed=false;MutableShipStatsAPI o=one.stats.api;changed|=o.getAutofireAimAccuracy().getModifiedValue()!=100||o.getAcceleration().getModifiedValue()!=100||o.getCombatEngineRepairTimeMult().getModifiedValue()!=100||o.getFighterRefitTimeMult().getModifiedValue()!=100||o.getPhaseCloakUpkeepCostBonus().computeEffective(100)!=100||o.getSuppliesPerMonth().getModifiedValue()!=100||o.getSensorStrength().getModifiedValue()!=100||o.getDynamic().getMod(Stats.ELECTRONIC_WARFARE_FLAT).computeEffective(0)!=0;
   ok(changed,sp.title+" changes a stat");AiSub.clear(o);
   ok(o.getAutofireAimAccuracy().getModifiedValue()==100&&o.getAcceleration().getModifiedValue()==100&&o.getCombatEngineRepairTimeMult().getModifiedValue()==100&&o.getFighterRefitTimeMult().getModifiedValue()==100&&o.getPhaseCloakUpkeepCostBonus().computeEffective(100)==100&&o.getSuppliesPerMonth().getModifiedValue()==100&&o.getSensorStrength().getModifiedValue()==100&&o.getDynamic().getMod(Stats.ELECTRONIC_WARFARE_FLAT).computeEffective(0)==0,sp.title+" clears fully");}
  world();Ship ew=aiShip("ew",core("ew_c","gamma_core"));days(1);AiSub.find(ew.api).subs.add("ew");ew.api.updateStats();close(ew.stats.api.getDynamic().getMod(Stats.ELECTRONIC_WARFARE_FLAT).computeEffective(0),5,"Electronic Warfare adds ECM rating");
  // Display and warning text.
  world();Ship d=autoShip("describe",core("describe_c","beta_core"),true);days(1);AiSub.find(d.api).subs.addAll(Arrays.asList("tactical","repair"));
  String all=String.join("\n",AiSub.describe(d.api));ok(all.contains("2/3")&&all.contains("Tactical Coordination")&&all.contains("(empty)")&&all.contains("Removing this core deactivates these subroutines and pauses development.")&&!all.contains("permanently")&&!all.contains("cannot be undone"),"description shows slots, bonuses and the deactivation notice, with no irreversible-loss warning");
  ok(all.contains("Supply upkeep +20%")&&all.contains("20% fewer automated ship points"),"description shows upkeep and Automation effects");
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
  {int min=9,max=-1;for(int i=0;i<3000;i++){int n=AiSub.npcCount("omega_core",i%2==0,random);min=Math.min(min,n);max=Math.max(max,n);}ok(min==2&&max==3,"other core types such as omega are generated with the top tier range (saw "+min+"-"+max+")");}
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
  // Fleet and Refit screens pause campaign time; a core swapped there must still be noticed at once.
  world();Ship screen=aiShip("screen",core("screen_c","gamma_core"));days(1);AiSub.Record sr=AiSub.find(screen.api);sr.subs.add("tactical");paused=true;Plugin.Sync sync=new Plugin.Sync();
  sync.advance(1f);ok(AiSub.count(screen.api)==1,"a paused frame with an unchanged core keeps subroutines");
  screen.captain=person(false);for(int i=0;i<10;i++)sync.advance(0f);ok(!sr.active&&sr.subs.size()==1&&told("inactive but preserved"),"a core removed on a paused screen is deactivated at once and preserved");
  screen.captain=core("screen_back","gamma_core");for(int i=0;i<10;i++)sync.advance(0f);ok(sr.active&&AiSub.count(screen.api)==1,"putting a core of that type back on a paused screen reactivates the set");paused=false;
  Global.setSector(null);AiSub.advance(1f);AiSub.reconcile();ok(AiSub.state()==null,"no sector, no failure");init();
 }

 /** A core with no personality yet: the personality comes first, and subroutine service only counts once it has taken command. */
 static void personalityFirst(){
  world();Ship fresh=freshShip("fresh",core("fresh_core","gamma_core"));
  days(100);AiSub.Record r=AiSub.find(fresh.api);
  ok(r!=null&&r.service==0f&&AiSub.pendingOffer()==null,"before a personality, subroutine service does not count");
  ok(AiSub.initiationBlock(fresh.api).contains("personality comes first"),"development says the personality comes first");
  for(int i=0;i<29;i++)AiPersonality.advance(1f);
  ok(AiPersonality.pendingOffer()==null,"personality not ready at 29 days");
  AiPersonality.advance(1f);ok(AiPersonality.pendingOffer()==fresh.api,"personality offered after 30 days");
  AiPersonality.markOffered(fresh.api);
  days(59);ok(AiSub.find(fresh.api).service==59f&&AiSub.pendingOffer()==null,"once the personality offer is shown, subroutine service counts");
  days(1);ok(AiSub.pendingOffer()==AiSub.find(fresh.api),"subroutine offer comes a set time after the personality");
  // Detaching a personality starts the core over: personality first, then subroutines.
  world();Ship ship=freshShip("again",core("again_core","gamma_core"));
  AiPersonality.Candidate c=new AiPersonality.Candidate();c.name="Tester";c.portrait="p/a.png";c.temperament="steady";
  AiPersonality.Person p=AiPersonality.create(c,"gamma_core");
  ok(AiPersonality.invoke(p.id,ship.api)==null,"personality invoked");
  days(100);ok(AiSub.find(ship.api).service>=100f,"with a personality on board, subroutine service counts");
  ok(AiPersonality.detach(ship.api)==null,"personality detached, core left in");
  days(5);AiSub.Record after=AiSub.find(ship.api);
  ok(after.service==0f&&AiSub.pendingOffer()==null,"after detaching, subroutine service is back to zero");
  for(int i=0;i<29;i++)AiPersonality.advance(1f);
  ok(AiPersonality.pendingOffer()==null,"personality timer restarted after detaching");
  AiPersonality.advance(1f);ok(AiPersonality.pendingOffer()==ship.api,"a new personality is offered 30 days after detaching");
 }
}
