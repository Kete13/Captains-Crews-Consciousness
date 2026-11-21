package kete.fo;

import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.econ.SubmarketAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipHullSpecAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.Stats;
import com.fs.starfarer.api.impl.campaign.ids.Submarkets;
import com.fs.starfarer.api.impl.hullmods.Automated;
import com.fs.starfarer.api.util.Misc;

/**
 * AI Subroutines: the AI-captain counterpart of Command Crew (issue #48).
 *
 * <p>A pairing is one specific AI core (identified by the captain person's id) installed on one
 * specific ship (identified by its fleet-member id). Subroutines belong to that pairing only.
 * Whenever either half changes the whole record is destroyed. Saved data is ids, names, numbers
 * and strings only, kept in its own versioned persistent-data blob so Command Crew saves are
 * untouched.
 */
public class AiSub {
 public static final String KEY="nc_ai_subroutines_v1",NPC_MEMO="$kete_ai_subs_v1";
 public static final int MAX_SUBS=3,MISSING_LIMIT=3;
 /** Fraction of the original Automation penalty removed per subroutine, and its ceiling. */
 public static final float MAX_MITIGATION=.30f;

 /** Fixed, non-levelling specialisations. Ids are stored in saves: never rename them. */
 public enum Spec{
  TACTICAL("Tactical Coordination","better autofire accuracy and weapon turn rate"),
  NAVIGATION("Predictive Navigation","better acceleration and turning"),
  REPAIR("Autonomous Repair","faster combat repairs and EMP resistance"),
  FIGHTERS("Fighter Coordination","faster fighter replacement"),
  PHASE("Phase Synchronisation","cheaper phase cloak upkeep"),
  RESOURCE("Resource Optimisation","lower supply and fuel consumption"),
  SENSORS("Sensor Analysis","stronger sensors"),
  EW("Electronic Warfare","higher ECM rating");
  public final String title,effect;
  Spec(String title,String effect){this.title=title;this.effect=effect;}
  public String id(){return name().toLowerCase(Locale.ROOT);}
  public String key(){return "kete_ai_"+id();}
  public static Spec of(String id){if(id!=null)for(Spec s:values())if(s.id().equals(id))return s;return null;}
 }

 public static class Dev{public int slot;public float left,total;}
 public static class Record{
  public String core,coreType,coreName,ship,shipName;
  public List<String> subs=new ArrayList<String>();
  /** Active service days toward the next proposal; resets when development is authorised. */
  public float service;
  public Dev dev;
  /** True once the offer dialog has been shown, so it never reopens on its own. */
  public boolean offered;
  /** Consecutive checks in which the ship was found nowhere; one missed frame must never destroy a pairing. */
  public int missing;
 }
 public static class State{public int version=1;public List<Record> records=new ArrayList<Record>();}

 // ---- storage -------------------------------------------------------------------------------
 public static State state(){
  if(Global.getSector()==null)return null;
  Map<String,Object> data=Global.getSector().getPersistentData();if(data==null)return null;
  Object value=data.get(KEY);
  if(!(value instanceof State)){value=new State();data.put(KEY,value);}
  State s=(State)value;if(s.records==null)s.records=new ArrayList<Record>();
  for(Record r:s.records){if(r.subs==null)r.subs=new ArrayList<String>();}
  return s;
 }

 // ---- settings (LunaLib with safe defaults) ---------------------------------------------------
 static int setting(String key,int fallback,int min,int max){
  try{Integer v=lunalib.lunaSettings.LunaSettings.getInt("legendary_hero_hulls",key);if(v!=null)return Math.max(min,Math.min(max,v));}catch(Throwable ignored){}
  return fallback;
 }
 public static int eligibleDays(){return setting("kete_ai_eligibleDays",60,1,730);}
 public static int devDays(int slot){return setting("kete_ai_devDays"+(slot+1),slot==0?30:slot==1?60:90,1,730);}
 public static int credits(int slot){return setting("kete_ai_credits"+(slot+1),slot==0?15000:slot==1?30000:60000,0,10000000);}
 public static String coreCost(int slot){return slot>=2?"beta_core":"gamma_core";}
 public static int upkeepPercent(){return setting("kete_ai_upkeepPct",10,0,50);}
 public static int mitigationPercent(){return setting("kete_ai_mitigationPct",10,0,30);}

 // ---- cores ---------------------------------------------------------------------------------
 public static boolean eligibleCore(PersonAPI p){
  if(p==null||!p.isAICore())return false;String id=p.getAICoreId();
  return "gamma_core".equals(id)||"beta_core".equals(id)||"alpha_core".equals(id);
 }
 public static boolean eligibleShip(FleetMemberAPI m){return m!=null&&!m.isFighterWing()&&!m.isStation()&&eligibleCore(m.getCaptain());}
 /** Fixed bonus scale by core grade; the three-slot cap never changes. */
 public static float strength(String coreId){return "alpha_core".equals(coreId)?1.5f:"beta_core".equals(coreId)?1.25f:1f;}
 public static String coreName(String id){return "alpha_core".equals(id)?"Alpha Core":"beta_core".equals(id)?"Beta Core":"gamma_core".equals(id)?"Gamma Core":"AI core";}

 // ---- records and binding -------------------------------------------------------------------
 /** The valid record for this exact ship and core, or null. */
 public static Record find(FleetMemberAPI m){
  State s=state();if(s==null||m==null||!eligibleShip(m))return null;
  for(Record r:s.records)if(m.getId().equals(r.ship)&&m.getCaptain().getId().equals(r.core))return r;
  return null;
 }
 static Record ensure(FleetMemberAPI m){
  Record r=find(m);if(r!=null)return r;State s=state();if(s==null)return null;
  r=new Record();r.core=m.getCaptain().getId();r.coreType=m.getCaptain().getAICoreId();r.coreName=coreName(r.coreType);r.ship=m.getId();r.shipName=m.getShipName();
  s.records.add(r);return r;
 }
 public static int count(FleetMemberAPI m){return subsFor(m).size();}

 /** Storage probe results. Uncertainty must never destroy anything. */
 public static final int IN_STORAGE=0,CORE_GONE=1,NOT_FOUND=2,UNKNOWN=3;
 /** Replaceable in tests. Looks for the ship in any storage and checks that the same core is still installed. */
 public static java.util.function.Function<Record,Integer> storage=new java.util.function.Function<Record,Integer>(){
  public Integer apply(Record r){
   try{
    if(Global.getSector()==null||Global.getSector().getEconomy()==null)return UNKNOWN;
    boolean seen=false;
    for(MarketAPI market:Global.getSector().getEconomy().getMarketsCopy()){
     SubmarketAPI sub=market.getSubmarket(Submarkets.SUBMARKET_STORAGE);if(sub==null||sub.getCargo()==null||sub.getCargo().getMothballedShips()==null)continue;
     for(FleetMemberAPI m:sub.getCargo().getMothballedShips().getMembersListCopy()){
      if(!r.ship.equals(m.getId()))continue;seen=true;
      PersonAPI c=m.getCaptain();if(c!=null&&r.core.equals(c.getId())&&eligibleCore(c))return IN_STORAGE;
     }
    }
    return seen?CORE_GONE:NOT_FOUND;
   }catch(Throwable t){return UNKNOWN;}
  }
 };

 static void tell(String text){
  try{if(Global.getSector()!=null&&Global.getSector().getCampaignUI()!=null)Global.getSector().getCampaignUI().addMessage(text);}catch(Throwable ignored){}
 }

 /** Enforces the binding rules. Removing, replacing or losing either half destroys every subroutine. */
 public static void reconcile(){
  State s=state();if(s==null||s.records.isEmpty()||!Plugin.fleetReady())return;
  Iterator<Record> it=s.records.iterator();
  while(it.hasNext()){
   Record r=it.next();String loss=null;FleetMemberAPI m=Plugin.member(r.ship);
   if(m!=null){r.missing=0;PersonAPI c=m.getCaptain();if(c==null||!eligibleCore(c)||!r.core.equals(c.getId()))loss="its AI core was removed or replaced";}
   else{int where=storage.apply(r);
    if(where==CORE_GONE)loss="its AI core was removed";
    else if(where==NOT_FOUND){if(++r.missing>=MISSING_LIMIT)loss="the ship was lost";}
    else r.missing=0;}
   if(loss==null)continue;
   it.remove();
   int lost=r.subs.size();boolean cancelled=r.dev!=null;
   if(lost>0||cancelled){
    tell("AI Subroutines: "+(r.coreName==null?"AI core":r.coreName)+" on "+(r.shipName==null?"a ship":r.shipName)+" - "+loss+". "+(lost>0?lost+" developed subroutine"+(lost==1?"":"s")+" permanently destroyed.":"")+(cancelled?" Development cancelled; invested resources are forfeited.":""));
   }
   Plugin.Sync.signatures.remove(r.ship);
  }
 }

 // ---- development ---------------------------------------------------------------------------
 public static String authorise(FleetMemberAPI m){
  Record r=find(m);if(r==null)return "No AI core is installed on this ship.";
  if(m.isMothballed())return "Reactivate this ship first.";
  if(r.dev!=null)return "Development is already in progress.";
  if(r.subs.size()>=MAX_SUBS)return "All "+MAX_SUBS+" subroutine slots are filled.";
  if(r.service<eligibleDays())return "Not yet eligible: "+(int)Math.ceil(eligibleDays()-r.service)+" more days of service.";
  CampaignFleetAPI fleet=Global.getSector().getPlayerFleet();if(fleet==null)return "No fleet.";CargoAPI cargo=fleet.getCargo();
  int slot=r.subs.size(),price=credits(slot);String core=coreCost(slot);
  if(cargo.getCredits().get()<price)return "You need "+price+" credits.";
  if(cargo.getCommodityQuantity(core)<1f)return "You need 1 "+coreName(core)+".";
  cargo.getCredits().subtract(price);cargo.removeCommodity(core,1f);
  Dev d=new Dev();d.slot=slot;d.total=d.left=devDays(slot);r.dev=d;r.offered=true;r.service=0;
  tell("AI Subroutines: development authorised for "+m.getShipName()+" ("+r.coreName+"): "+price+" credits and 1 "+coreName(core)+", "+devDays(slot)+" days.");
  return null;
 }
 /** What is still missing to pay for the next subroutine, e.g. "1200 more credits and 1 Beta Core"; null when it can be paid. */
 public static String shortfall(int slot){
  try{
   CampaignFleetAPI fleet=Global.getSector()==null?null:Global.getSector().getPlayerFleet();if(fleet==null||fleet.getCargo()==null)return null;
   CargoAPI cargo=fleet.getCargo();List<String> missing=new ArrayList<String>();
   int price=credits(slot);float have=cargo.getCredits().get();if(have<price)missing.add((int)Math.ceil(price-have)+" more credits");
   String core=coreCost(slot);if(cargo.getCommodityQuantity(core)<1f)missing.add("1 "+coreName(core));
   if(missing.isEmpty())return null;
   StringBuilder sb=new StringBuilder();for(int i=0;i<missing.size();i++){if(i>0)sb.append(" and ");sb.append(missing.get(i));}return sb.toString();
  }catch(Throwable t){return null;}
 }
 public static Record pendingOffer(){
  State s=state();if(s==null)return null;
  for(Record r:s.records){FleetMemberAPI m=Plugin.member(r.ship);if(m!=null&&!m.isMothballed()&&find(m)==r&&r.dev==null&&!r.offered&&r.subs.size()<MAX_SUBS&&r.service>=eligibleDays())return r;}
  return null;
 }

 /** Called from the Command Crew tick; {@code seconds} is raw campaign time. */
 public static void advance(float seconds){
  if(Global.getSector()==null||Global.getSector().getClock()==null||!Plugin.fleetReady())return;
  reconcile();
  float days=Global.getSector().getClock().convertToDays(seconds);if(days<=0)return;
  for(FleetMemberAPI m:Plugin.members()){
   if(!eligibleShip(m)||m.isMothballed())continue;
   Record r=ensure(m);if(r==null)continue;
   if(r.dev!=null){r.dev.left-=days;if(r.dev.left<=0)complete(r,m);}
   else if(r.subs.size()<MAX_SUBS)r.service+=days;
  }
 }

 static void complete(Record r,FleetMemberAPI m){
  Random random=new Random(Events_rollSeed(r.core+":"+r.ship+":"+r.subs.size()+":"+(Global.getSector()==null?0:Global.getSector().getClock().getTimestamp())));
  Spec pick=pick(profile(m),r.subs,random);
  r.dev=null;r.service=0;r.offered=false;
  if(pick==null){tell("AI Subroutines: development on "+m.getShipName()+" finished but no compatible specialisation remained.");return;}
  r.subs.add(pick.id());
  Plugin.Sync.signatures.remove(r.ship);
  tell("AI Subroutines: "+r.coreName+" on "+m.getShipName()+" developed "+pick.title+" ("+r.subs.size()+"/"+MAX_SUBS+"): "+pick.effect+".");
 }

 // ---- compatibility and weighting -----------------------------------------------------------
 /** The facts weighting needs, read once so weighting itself is pure and testable. */
 public static class Profile{
  public boolean civilian,phase,carrier,surveying,ecm;
  public float speed,armor,fuel,cargo;
  public String personality="",grade="gamma_core";
 }
 public static Profile profile(FleetMemberAPI m){
  Profile p=new Profile();if(m==null)return p;
  try{ShipHullSpecAPI spec=m.getHullSpec();if(spec!=null){p.phase=spec.isPhase();p.armor=spec.getArmorRating();Set<ShipHullSpecAPI.ShipTypeHints> hints=spec.getHints();p.civilian=hints!=null&&hints.contains(ShipHullSpecAPI.ShipTypeHints.CIVILIAN);}}catch(Throwable ignored){}
  try{p.carrier=m.getStats().getNumFighterBays().getModifiedValue()>0;p.speed=m.getStats().getMaxSpeed().getModifiedValue();}catch(Throwable ignored){}
  try{p.fuel=m.getFuelCapacity();p.cargo=m.getCargoCapacity();}catch(Throwable ignored){}
  try{p.surveying=m.getVariant().hasHullMod("surveying_equipment");p.ecm=m.getVariant().hasHullMod("ecm");}catch(Throwable ignored){}
  try{PersonAPI c=m.getCaptain();if(c!=null){p.grade=c.getAICoreId()==null?p.grade:c.getAICoreId();if(c.getPersonalityAPI()!=null&&c.getPersonalityAPI().getId()!=null)p.personality=c.getPersonalityAPI().getId();}}catch(Throwable ignored){}
  return p;
 }
 /** Weight 0 means incompatible. Tactical, Navigation and Repair/Resource always leave three options. */
 public static Map<Spec,Float> weights(Profile p){
  Map<Spec,Float> w=new EnumMap<Spec,Float>(Spec.class);
  boolean bold="aggressive".equals(p.personality)||"reckless".equals(p.personality),careful="cautious".equals(p.personality)||"steady".equals(p.personality)||"timid".equals(p.personality);
  float tactical=p.civilian?0:10f*(bold?1.6f:1f);
  float nav=6f*(p.speed>=120?2f:p.speed>0&&p.speed<60?.5f:1f);
  float repair=6f*(p.armor>=700?1.5f:1f)*(careful?1.5f:1f);
  float fighters=p.carrier?12f:0;
  float phase=p.phase?14f:0;
  float resource=(p.civilian||p.cargo>=200||p.fuel>=200)?(p.civilian?10f:4f):0;
  float sensors=(p.surveying||p.fuel>=200)?10f:0;
  float ew=p.ecm?12f:0;
  w.put(Spec.TACTICAL,tactical);w.put(Spec.NAVIGATION,nav);w.put(Spec.REPAIR,repair);w.put(Spec.FIGHTERS,fighters);
  w.put(Spec.PHASE,phase);w.put(Spec.RESOURCE,resource);w.put(Spec.SENSORS,sensors);w.put(Spec.EW,ew);
  return w;
 }
 /** Weighted pick that never repeats a specialisation already in the pairing. Null if none remain. */
 public static Spec pick(Profile p,List<String> have,Random random){
  Map<Spec,Float> w=weights(p);float total=0;
  for(Spec s:Spec.values())if(!have.contains(s.id()))total+=Math.max(0,w.get(s));
  if(total<=0)return null;
  float roll=random.nextFloat()*total;
  for(Spec s:Spec.values()){if(have.contains(s.id()))continue;float x=Math.max(0,w.get(s));if(x<=0)continue;roll-=x;if(roll<=0)return s;}
  for(Spec s:Spec.values())if(!have.contains(s.id())&&w.get(s)>0)return s;
  return null;
 }

 // ---- who has what --------------------------------------------------------------------------
 static List<Spec> specs(List<String> ids){List<Spec> out=new ArrayList<Spec>();if(ids!=null)for(String id:ids){Spec s=Spec.of(id);if(s!=null&&!out.contains(s)&&out.size()<MAX_SUBS)out.add(s);}return out;}

 /** Player ships use their bound record; NPC AI ships use a stable, generated set. */
 public static List<Spec> subsFor(FleetMemberAPI m){
  if(m==null||!eligibleShip(m))return Collections.emptyList();
  if(Plugin.fleetReady()&&Plugin.member(m.getId())!=null){Record r=find(m);return r==null?Collections.<Spec>emptyList():specs(r.subs);}
  if(NpcCrew.isNpc(m))return npc(m);
  return Collections.emptyList();
 }

 /** Generated at first sight rather than simulating months of development, then stored on the core. */
 static List<Spec> npc(FleetMemberAPI m){
  PersonAPI core=m.getCaptain();if(core==null||core.getMemoryWithoutUpdate()==null)return Collections.emptyList();
  Object saved=core.getMemoryWithoutUpdate().get(NPC_MEMO);
  if(saved instanceof String)return specs(Arrays.asList(((String)saved).split(",")));
  Random random=new Random(Events_rollSeed(m.getId()+":"+core.getId()));
  boolean flagship=false;try{CampaignFleetAPI f=m.getFleetData()==null?null:m.getFleetData().getFleet();flagship=f!=null&&f.getFlagship()==m;}catch(Throwable ignored){}
  int n=npcCount(core.getAICoreId(),flagship,random);
  List<String> chosen=new ArrayList<String>();Profile p=profile(m);
  while(chosen.size()<n){Spec s=pick(p,chosen,random);if(s==null)break;chosen.add(s.id());}
  StringBuilder sb=new StringBuilder();for(String id:chosen){if(sb.length()>0)sb.append(',');sb.append(id);}
  core.getMemoryWithoutUpdate().set(NPC_MEMO,sb.toString());
  return specs(chosen);
 }
 /** Gamma 0-1, beta 1-2, alpha 2-3; flagships take the better of two rolls. */
 public static int npcCount(String coreId,boolean flagship,Random random){
  int lo="alpha_core".equals(coreId)?2:"beta_core".equals(coreId)?1:0;
  int n=lo+random.nextInt(2);
  if(flagship)n=Math.max(n,lo+random.nextInt(2));
  return Math.min(MAX_SUBS,n);
 }

 // ---- effects -------------------------------------------------------------------------------
 static final String AUTOMATION="kete_ai_automation",UPKEEP="kete_ai_upkeep";
 /** Total fraction of the Automation penalty removed for n subroutines. Never exceeds the cap. */
 public static float mitigation(int n){return Math.max(0,Math.min(MAX_MITIGATION,mitigationPercent()/100f*n));}
 public static float upkeep(int n){return Math.max(0,upkeepPercent()*Math.min(MAX_SUBS,n));}

 /** Mirrors the vanilla Automated hullmod's own test for when the max-CR penalty is applied. */
 static boolean penaltyApplies(MutableShipStatsAPI s,boolean inPlayerFleet){
  try{return inPlayerFleet?(!Automated.isAutomatedNoPenalty(s)||Automated.isAutomatedPenalty(s)):Automated.isAutomatedPenalty(s);}catch(Throwable t){return false;}
 }

 public static void clear(MutableShipStatsAPI s){
  for(Spec sp:Spec.values()){
   String k=sp.key();
   s.getAutofireAimAccuracy().unmodify(k);s.getWeaponTurnRateBonus().unmodify(k);
   s.getAcceleration().unmodify(k);s.getDeceleration().unmodify(k);s.getTurnAcceleration().unmodify(k);s.getMaxTurnRate().unmodify(k);
   s.getCombatEngineRepairTimeMult().unmodify(k);s.getCombatWeaponRepairTimeMult().unmodify(k);s.getRepairRatePercentPerDay().unmodify(k);s.getEmpDamageTakenMult().unmodify(k);
   s.getFighterRefitTimeMult().unmodify(k);s.getPhaseCloakUpkeepCostBonus().unmodify(k);
   s.getSuppliesPerMonth().unmodify(k);s.getFuelUseMod().unmodify(k);s.getSensorStrength().unmodify(k);
   s.getDynamic().getMod(Stats.ELECTRONIC_WARFARE_FLAT).unmodify(k);
  }
  s.getSuppliesPerMonth().unmodify(UPKEEP);s.getMaxCombatReadiness().unmodify(AUTOMATION);
 }

 public static void apply(MutableShipStatsAPI s,ShipAPI.HullSize size){
  FleetMemberAPI m=s.getFleetMember();if(m==null)return;
  List<Spec> subs=subsFor(m);if(subs.isEmpty())return;
  float k=strength(m.getCaptain().getAICoreId());
  for(Spec sp:subs)effect(s,sp,k);
  // Upkeep and Automation mitigation exist only where Automation does. The underlying Automation
  // score and the vanilla penalty are never altered: a separate, capped, positive offset is added.
  if(Misc.isAutomated(s)){
   s.getSuppliesPerMonth().modifyPercent(UPKEEP,upkeep(subs.size()),"AI Subroutines upkeep");
   boolean mine=Plugin.fleetReady()&&Plugin.member(m.getId())!=null;
   if(penaltyApplies(s,mine))s.getMaxCombatReadiness().modifyFlat(AUTOMATION,mitigation(subs.size())*Math.max(0,Automated.MAX_CR_PENALTY),"AI Subroutines: Automation penalty reduced");
  }
 }

 static void effect(MutableShipStatsAPI s,Spec sp,float k){
  String key=sp.key(),name="AI Subroutine: "+sp.title;
  switch(sp){
   case TACTICAL:s.getAutofireAimAccuracy().modifyFlat(key,.15f*k,name);s.getWeaponTurnRateBonus().modifyPercent(key,10f*k,name);break;
   case NAVIGATION:s.getAcceleration().modifyPercent(key,10f*k,name);s.getDeceleration().modifyPercent(key,10f*k,name);s.getTurnAcceleration().modifyPercent(key,10f*k,name);s.getMaxTurnRate().modifyPercent(key,10f*k,name);break;
   case REPAIR:s.getCombatEngineRepairTimeMult().modifyMult(key,1f-.15f*k,name);s.getCombatWeaponRepairTimeMult().modifyMult(key,1f-.15f*k,name);s.getRepairRatePercentPerDay().modifyPercent(key,10f*k,name);s.getEmpDamageTakenMult().modifyMult(key,1f-.08f*k,name);break;
   case FIGHTERS:s.getFighterRefitTimeMult().modifyMult(key,1f-.15f*k,name);break;
   case PHASE:s.getPhaseCloakUpkeepCostBonus().modifyMult(key,1f-.10f*k,name);break;
   case RESOURCE:s.getSuppliesPerMonth().modifyMult(key,1f-.08f*k,name);s.getFuelUseMod().modifyMult(key,1f-.08f*k,name);break;
   case SENSORS:s.getSensorStrength().modifyPercent(key,15f*k,name);break;
   case EW:s.getDynamic().getMod(Stats.ELECTRONIC_WARFARE_FLAT).modifyFlat(key,5f*k,name);break;
  }
 }

 /** Part of the per-ship sync signature so a change re-applies stats. */
 public static String signature(FleetMemberAPI m){
  StringBuilder sb=new StringBuilder();for(Spec s:subsFor(m))sb.append(s.id()).append(',');
  Record r=find(m);if(r!=null&&r.dev!=null)sb.append("dev");
  return sb.toString();
 }

 // ---- display -------------------------------------------------------------------------------
 public static final String REMOVAL_WARNING="Removing this AI core will permanently destroy its %d developed subroutines. This action cannot be undone.";
 public static List<String> describe(FleetMemberAPI m){
  List<String> out=new ArrayList<String>();Record r=find(m);if(r==null)return out;
  out.add(r.coreName+" ("+r.subs.size()+"/"+MAX_SUBS+" subroutines) - bound to this ship");
  for(int i=0;i<MAX_SUBS;i++){
   if(i<r.subs.size()){Spec sp=Spec.of(r.subs.get(i));out.add((i+1)+". "+(sp==null?r.subs.get(i):sp.title+": "+sp.effect));}
   else out.add((i+1)+". (empty)");
  }
  boolean auto=Misc.isAutomated(m.getVariant());
  if(!r.subs.isEmpty()){
   if(auto)out.add("Supply upkeep +"+(int)upkeep(r.subs.size())+"%; Automation penalty reduced by "+(int)Math.round(mitigation(r.subs.size())*100)+"%.");
   else out.add("Upkeep and Automation effects apply only to automated hulls.");
  }
  if(r.dev!=null)out.add("Developing slot "+(r.dev.slot+1)+": "+(int)Math.ceil(r.dev.left)+" of "+(int)r.dev.total+" days remaining.");
  else if(r.subs.size()>=MAX_SUBS)out.add("All subroutine slots filled.");
  else if(r.service>=eligibleDays()){out.add("Eligible: "+credits(r.subs.size())+" credits + 1 "+coreName(coreCost(r.subs.size()))+", "+devDays(r.subs.size())+" days.");String lack=shortfall(r.subs.size());if(lack!=null)out.add("Cannot afford yet: still need "+lack+".");}
  else out.add("Eligible in "+(int)Math.ceil(eligibleDays()-r.service)+" days of service.");
  if(!r.subs.isEmpty()||r.dev!=null)out.add(String.format(REMOVAL_WARNING,r.subs.size())+(r.dev!=null?" Ongoing development would be cancelled without refund.":""));
  return out;
 }

 // seeds (kept local so tests need no engine)
 static long Events_rollSeed(String text){return 4817201L*31+text.hashCode();}
}
