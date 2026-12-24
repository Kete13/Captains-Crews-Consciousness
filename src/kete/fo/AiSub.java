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
  /** {@code coreType} (stable internal id such as gamma_core) is the binding key with {@code ship}; {@code core} is legacy and unused. */
  public String core,coreType,coreName,ship,shipName;
  public List<String> subs=new ArrayList<String>();
  /** Subroutine specialisation id to its persistent portrait sprite path, assigned once and kept across saves. */
  public Map<String,String> portraits=new LinkedHashMap<String,String>();
  /** Whether a core of this type was installed last time we looked; used only to announce changes once. */
  public boolean active;
  /** Active service days toward the next proposal; resets when development is authorised. */
  public float service;
  public Dev dev;
  /** True once the offer dialog has been shown, so it never reopens on its own. */
  public boolean offered;
  /** Consecutive checks in which the ship was found nowhere; one missed frame must never destroy a pairing. */
  public int missing;
  /** Personality id this set belongs to (with {@code ship} and {@code coreType}); null is the legacy set of an unbound core (#48). */
  public String personality;
  /** Unused since adoption became automatic; kept so older saves still load. */
  public List<String> asked=new ArrayList<String>();
 }
 public static class State{public int version=1;public List<Record> records=new ArrayList<Record>();}

 // ---- storage -------------------------------------------------------------------------------
 public static State state(){
  if(Global.getSector()==null)return null;
  Map<String,Object> data=Global.getSector().getPersistentData();if(data==null)return null;
  Object value=data.get(KEY);
  if(!(value instanceof State)){value=new State();data.put(KEY,value);}
  State s=(State)value;if(s.records==null)s.records=new ArrayList<Record>();
  for(Record r:s.records){if(r.subs==null)r.subs=new ArrayList<String>();if(r.portraits==null)r.portraits=new LinkedHashMap<String,String>();if(r.asked==null)r.asked=new ArrayList<String>();}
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
  return p!=null&&p.isAICore()&&p.getAICoreId()!=null&&!p.getAICoreId().isEmpty();
 }
 public static boolean eligibleShip(FleetMemberAPI m){return m!=null&&!m.isFighterWing()&&!m.isStation()&&eligibleCore(m.getCaptain());}
 /** Fixed bonus scale by core grade (gamma 1.0, beta 1.25, alpha 1.5, omega 1.75; other modded cores such as Seraph 1.0); the three-slot cap never changes. */
 public static float strength(String coreId){return "omega_core".equals(coreId)?1.75f:"alpha_core".equals(coreId)?1.5f:"beta_core".equals(coreId)?1.25f:1f;}
 public static String coreName(String id){
  if("alpha_core".equals(id))return "Alpha Core";if("beta_core".equals(id))return "Beta Core";if("gamma_core".equals(id))return "Gamma Core";if(id==null)return "AI core";
  try{if(Global.getSettings()!=null&&Global.getSettings().getCommoditySpec(id)!=null)return Global.getSettings().getCommoditySpec(id).getName();}catch(Throwable ignored){}
  StringBuilder sb=new StringBuilder();for(String part:id.split("_")){if(part.isEmpty())continue;if(sb.length()>0)sb.append(' ');sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));}
  return sb.length()==0?"AI core":sb.toString();
 }

 // ---- records and binding -------------------------------------------------------------------
 /** Id of the personality currently on this ship's core, or null for an unbound core. */
 static String personalityOf(FleetMemberAPI m){AiPersonality.Person p=AiPersonality.on(m);return p==null?null:p.id;}
 static boolean same(String a,String b){return a==null?b==null:a.equals(b);}
 /**
  * The record of the installed core: with a personality it is that personality's set on this ship, otherwise the legacy set of the
  * core type (the only record that can be active), or null.
  */
 public static Record find(FleetMemberAPI m){
  State s=state();if(s==null||m==null||!eligibleShip(m))return null;
  String type=m.getCaptain().getAICoreId(),who=personalityOf(m);
  for(Record r:s.records)if(m.getId().equals(r.ship)&&type.equals(r.coreType)&&same(r.personality,who))return r;
  return null;
 }
 /** Display name of a set's owner: the personality, or the core type for a legacy set. */
 public static String owner(Record r){
  if(r.personality!=null){AiPersonality.Person p=AiPersonality.get(r.personality);if(p!=null)return p.name;}
  return r.coreName;
 }
 /** Every record kept for this ship, active or not: one per core type that has ever been developed on it. */
 public static List<Record> recordsFor(FleetMemberAPI m){
  List<Record> out=new ArrayList<Record>();State s=state();if(s==null||m==null)return out;
  for(Record r:s.records)if(m.getId().equals(r.ship))out.add(r);return out;
 }
 /** True when this ship holds any developed subroutines or paused development, installed core or not. */
 public static boolean hasSets(FleetMemberAPI m){for(Record r:recordsFor(m))if(!r.subs.isEmpty()||r.dev!=null)return true;return false;}
 static Record ensure(FleetMemberAPI m){
  Record r=find(m);if(r!=null)return r;State s=state();if(s==null)return null;
  r=new Record();r.core=m.getCaptain().getId();r.coreType=m.getCaptain().getAICoreId();r.coreName=coreName(r.coreType);r.personality=personalityOf(m);r.ship=m.getId();r.shipName=m.getShipName();r.active=true;
  s.records.add(r);return r;
 }
 public static int count(FleetMemberAPI m){return subsFor(m).size();}

 /** Storage probe results. Uncertainty must never destroy anything. */
 public static final int IN_STORAGE=0,NOT_FOUND=2,UNKNOWN=3;
 /** Replaceable in tests. Looks for the ship in any storage; what is installed on it is irrelevant, sets are preserved. */
 /** The ship with this id as it sits in a market's storage, or null (also null when it is not stored, or away in a Fleet Command fleet). */
 public static FleetMemberAPI stored(String shipId){
  try{
   if(shipId==null||Global.getSector()==null||Global.getSector().getEconomy()==null)return null;
   for(MarketAPI market:Global.getSector().getEconomy().getMarketsCopy()){
    SubmarketAPI sub=market.getSubmarket(Submarkets.SUBMARKET_STORAGE);if(sub==null||sub.getCargo()==null||sub.getCargo().getMothballedShips()==null)continue;
    for(FleetMemberAPI m:sub.getCargo().getMothballedShips().getMembersListCopy())if(shipId.equals(m.getId()))return m;
   }
  }catch(Throwable t){}
  return null;
 }
 public static java.util.function.Function<Record,Integer> storage=new java.util.function.Function<Record,Integer>(){
  public Integer apply(Record r){
   try{
    if(FleetCommand.holds(r.ship))return IN_STORAGE;// away in a Fleet Command fleet: not lost
    if(Global.getSector()==null||Global.getSector().getEconomy()==null)return UNKNOWN;
    for(MarketAPI market:Global.getSector().getEconomy().getMarketsCopy()){
     SubmarketAPI sub=market.getSubmarket(Submarkets.SUBMARKET_STORAGE);if(sub==null||sub.getCargo()==null||sub.getCargo().getMothballedShips()==null)continue;
     for(FleetMemberAPI m:sub.getCargo().getMothballedShips().getMembersListCopy()){
      if(r.ship.equals(m.getId()))return IN_STORAGE;
     }
    }
    return NOT_FOUND;
   }catch(Throwable t){return UNKNOWN;}
  }
 };

 static void tell(String text){
  try{if(Global.getSector()!=null&&Global.getSector().getCampaignUI()!=null)Global.getSector().getCampaignUI().addMessage(text);}catch(Throwable ignored){}
 }

 /**
  * Enforces the binding rules. Losing the ship destroys its sets. Removing or replacing a core only
  * deactivates the set for that core type and pauses development; nothing is deleted.
  */
 public static void reconcile(){reconcile(true);}
 /**
  * @param settled false while the game is paused (fleet, refit and other core screens). A ship picked up and being moved in the
  *   fleet view is briefly absent or captainless there, so nothing is judged lost on a paused observation: only campaign time
  *   passing with the ship still gone counts toward losing a set.
  */
 public static void reconcile(boolean settled){
  State s=state();if(s==null||s.records.isEmpty()||!Plugin.fleetReady())return;
  Iterator<Record> it=s.records.iterator();
  while(it.hasNext()){
   Record r=it.next();FleetMemberAPI m=Plugin.member(r.ship);
   if(m!=null){r.missing=0;transition(r,m);continue;}
   int where=storage.apply(r);
   if(where==NOT_FOUND){
    if(!settled)continue;
    if(++r.missing<MISSING_LIMIT)continue;
    it.remove();
    if(!r.subs.isEmpty()||r.dev!=null)tell("AI Subroutines: "+owner(r)+" set on "+(r.shipName==null?"a ship":r.shipName)+" - the ship was lost. "+r.subs.size()+" developed subroutine"+(r.subs.size()==1?"":"s")+(r.dev!=null?" and the development in progress":"")+" destroyed with it.");
    Plugin.Sync.signatures.remove(r.ship);
   }else r.missing=0;
  }
 }

 /** Announces, once, when a set switches between active and inactive because the installed core changed. */
 static void transition(Record r,FleetMemberAPI m){
  PersonAPI c=m.getCaptain();boolean now=eligibleCore(c)&&r.coreType!=null&&r.coreType.equals(c.getAICoreId())&&same(r.personality,personalityOf(m));
  if(now==r.active)return;
  r.active=now;Plugin.Sync.signatures.remove(r.ship);
  if(r.subs.isEmpty()&&r.dev==null)return;
  String ship=m.getShipName();
  if(now)tell("AI Subroutines: "+owner(r)+(r.personality==null?" reinstalled on ":" back on ")+ship+". "+r.subs.size()+" subroutine"+(r.subs.size()==1?"":"s")+" reactivated"+(r.dev!=null?"; development resumes with "+(int)Math.ceil(r.dev.left)+" days remaining":"")+".");
  else tell("AI Subroutines: "+owner(r)+" removed from "+ship+". Its "+r.subs.size()+" subroutine"+(r.subs.size()==1?" is":"s are")+" inactive but preserved"+(r.dev!=null?"; development paused with "+(int)Math.ceil(r.dev.left)+" of "+(int)r.dev.total+" days remaining":"")+". "+(r.personality==null?"Reinstall a "+r.coreName:"Put "+owner(r)+" back on this ship with a "+r.coreName)+" to reactivate.");
 }

 // ---- adopting a legacy set into a personality (#63) -----------------------------------------------
 /** The legacy (unbound) set on this ship that holds something worth adopting, or null. */
 static Record legacySet(FleetMemberAPI m){
  State s=state();if(s==null||m==null||!eligibleShip(m))return null;String type=m.getCaptain().getAICoreId();
  for(Record r:s.records)if(m.getId().equals(r.ship)&&type.equals(r.coreType)&&r.personality==null&&(!r.subs.isEmpty()||r.dev!=null))return r;
  return null;
 }
 /**
  * The legacy set that the personality now on this ship could adopt, or null: needs an active personality, a legacy set of the same
  * core type with content and no set of its own on this ship yet. Applied automatically when the personality takes command.
  */
 public static Record adoptionOffer(FleetMemberAPI m){
  String who=personalityOf(m);if(who==null)return null;
  Record legacy=legacySet(m);if(legacy==null)return null;
  for(Record r:recordsFor(m))if(who.equals(r.personality)&&r.coreType.equals(legacy.coreType)&&(!r.subs.isEmpty()||r.dev!=null))return null;
  return legacy;
 }
 /** The legacy set becomes this personality's set (once; it is no longer a legacy set). Automatic, not a choice. Returns an error text, or null. */
 public static String adopt(FleetMemberAPI m){
  Record legacy=adoptionOffer(m);if(legacy==null)return "There is nothing to adopt.";
  String who=personalityOf(m);State s=state();
  Iterator<Record> it=s.records.iterator();
  while(it.hasNext()){Record r=it.next();if(r!=legacy&&m.getId().equals(r.ship)&&who.equals(r.personality)&&r.coreType.equals(legacy.coreType)&&r.subs.isEmpty()&&r.dev==null)it.remove();}
  legacy.personality=who;legacy.asked=new ArrayList<String>();legacy.active=true;
  Plugin.Sync.signatures.remove(m.getId());
  tell("AI Subroutines: "+owner(legacy)+" adopted the "+legacy.subs.size()+" subroutine"+(legacy.subs.size()==1?"":"s")+" on "+m.getShipName()+".");
  return null;
 }

 // ---- development ---------------------------------------------------------------------------
 /** Why development cannot start on this ship right now, or null when it can. The one rule set behind both the button state and {@link #authorise}. */
 public static String initiationBlock(FleetMemberAPI m){
  Record r=find(m);if(r==null)return "No AI core is installed on this ship.";
  if(m.isMothballed())return "Reactivate this ship first.";
  if(r.dev!=null)return "Development is already in progress.";
  if(r.subs.size()>=MAX_SUBS)return "All "+MAX_SUBS+" subroutine slots are filled.";
  if(AiPersonality.awaitsPersonality(m)){int left=AiPersonality.daysLeft(m);return left>0?"A personality comes first: this core can develop one in "+left+" more days. Subroutine service counts once it has taken command.":"A personality is ready to develop. Choose it first; subroutine service counts once it has taken command.";}
  if(r.service<eligibleDays())return "Not yet eligible: "+(int)Math.ceil(eligibleDays()-r.service)+" more days of service.";
  CampaignFleetAPI fleet=Global.getSector()==null?null:Global.getSector().getPlayerFleet();if(fleet==null)return "No fleet.";CargoAPI cargo=fleet.getCargo();
  int slot=r.subs.size(),price=credits(slot);String core=coreCost(slot);
  if(cargo.getCredits().get()<price)return "You need "+price+" credits.";
  if(cargo.getCommodityQuantity(core)<1f)return "You need 1 "+coreName(core)+".";
  return null;
 }
 public static String authorise(FleetMemberAPI m){
  String block=initiationBlock(m);if(block!=null)return block;
  Record r=find(m);CargoAPI cargo=Global.getSector().getPlayerFleet().getCargo();
  int slot=r.subs.size(),price=credits(slot);String core=coreCost(slot);
  cargo.getCredits().subtract(price);cargo.removeCommodity(core,1f);
  Dev d=new Dev();d.slot=slot;d.total=d.left=devDays(slot);r.dev=d;r.offered=true;r.service=0;
  tell("AI Subroutines: development authorised for "+m.getShipName()+" ("+owner(r)+"): "+price+" credits and 1 "+coreName(core)+", "+devDays(slot)+" days.");
  return null;
 }
 public static final String DEVELOPED="Developed",DEVELOPING="Developing",AVAILABLE="Available",LOCKED="Locked";
 /** One of the {@link #MAX_SUBS} slots as the player sees it. {@code state} is one of the four labels above. */
 public static final class Slot{public int index;public String state,title,detail;}
 /**
  * Every slot with a state: Developed (its specialisation), Developing (days left), Available (the next one, with cost and
  * whether it can start), Locked (later slots, waiting for the one before). Empty when no core set applies.
  */
 public static List<Slot> slots(FleetMemberAPI m){
  List<Slot> out=new ArrayList<Slot>();Record r=find(m);if(r==null)return out;
  for(int i=0;i<MAX_SUBS;i++){
   Slot s=new Slot();s.index=i+1;
   if(i<r.subs.size()){Spec sp=Spec.of(r.subs.get(i));s.state=DEVELOPED;s.title=sp==null?r.subs.get(i):sp.title;s.detail=sp==null?"":sp.effect;}
   else if(r.dev!=null&&r.dev.slot==i){s.state=DEVELOPING;s.title="In development";s.detail=(int)Math.ceil(r.dev.left)+" of "+(int)r.dev.total+" days remaining. Its specialisation is decided when it finishes.";}
   else if(i==r.subs.size()&&r.dev==null){s.state=AVAILABLE;s.title="Next subroutine";s.detail=credits(i)+" credits + 1 "+coreName(coreCost(i))+", "+devDays(i)+" days.";}
   else{s.state=LOCKED;s.title="Locked";s.detail="Opens after slot "+i+" is developed.";}
   out.add(s);
  }
  return out;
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
  for(Record r:s.records){FleetMemberAPI m=Plugin.member(r.ship);if(m!=null&&!m.isMothballed()&&find(m)==r&&r.dev==null&&!r.offered&&r.subs.size()<MAX_SUBS&&r.service>=eligibleDays()&&!AiPersonality.awaitsPersonality(m))return r;}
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
   else if(r.subs.size()<MAX_SUBS){if(AiPersonality.awaitsPersonality(m))r.service=0;else r.service+=days;}
  }
 }

 static void complete(Record r,FleetMemberAPI m){
  Random random=new Random(Events_rollSeed(r.coreType+":"+r.ship+":"+r.subs.size()+":"+(Global.getSector()==null?0:Global.getSector().getClock().getTimestamp())));
  Spec pick=pick(profile(m),r.subs,random);
  r.dev=null;r.service=0;r.offered=false;
  if(pick==null){tell("AI Subroutines: development on "+m.getShipName()+" finished but no compatible specialisation remained.");return;}
  r.subs.add(pick.id());
  AiPortraits.assign(r,pick,random);
  Plugin.Sync.signatures.remove(r.ship);
  tell("AI Subroutines: "+owner(r)+" on "+m.getShipName()+" developed "+pick.title+" ("+r.subs.size()+"/"+MAX_SUBS+"): "+pick.effect+".");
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
  boolean bold="aggressive".equals(p.personality)||"reckless".equals(p.personality),careful="cautious".equals(p.personality)||"steady".equals(p.personality);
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
  if((Plugin.fleetReady()&&Plugin.member(m.getId())!=null)||FleetCommand.holds(m.getId())){Record r=find(m);return r==null?Collections.<Spec>emptyList():specs(r.subs);}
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
  int lo="gamma_core".equals(coreId)?0:"beta_core".equals(coreId)?1:2;
  int n=lo+random.nextInt(2);
  if(flagship)n=Math.max(n,lo+random.nextInt(2));
  return Math.min(MAX_SUBS,n);
 }

 // ---- effects -------------------------------------------------------------------------------
 static final String AUTOMATION="kete_ai_automation",UPKEEP="kete_ai_upkeep";
 /** The core captain's own multiplier on the fleet "automated ship points" its ship costs (vanilla key); 0 or missing means 1. */
 public static final String POINTS_MULT="$autoPointsMult",POINTS_VALUE="$autoPointsValue",POINTS_ORIG="$kete_aps_orig",VALUE_ORIG="$kete_aps_value_orig";
 /**
  * The Automated Ships skill counts, for each automated hull with a penalty, {@code round(deploymentCost * captain.$autoPointsMult)}
  * (a missing or 0 multiplier counts as 1) plus the captain's flat {@code $autoPointsValue}. Subroutines lower BOTH of the core's
  * numbers by the mitigation, keeping the originals in memory and restoring them when the ship has no active subroutines
  * (core removed, set inactive), so nothing is permanent and it never stacks. When anything changed, the fleet is re-synced so the
  * skill's cached bonus is recomputed.
  */
 public static void syncAutomationPoints(){
  if(Global.getSector()==null||!Plugin.fleetReady())return;
  boolean changed=false;
  for(FleetMemberAPI m:Plugin.members()){
   PersonAPI c=m.getCaptain();if(c==null||c.getMemoryWithoutUpdate()==null)continue;
   boolean has=c.getMemoryWithoutUpdate().contains(POINTS_ORIG);
   if(!has&&!eligibleShip(m))continue;
   changed|=applyPoints(c.getMemoryWithoutUpdate(),eligibleShip(m)&&Misc.isAutomated(m)?count(m):0);
  }
  if(changed){try{com.fs.starfarer.api.campaign.CampaignFleetAPI f=Global.getSector().getPlayerFleet();if(f!=null&&f.getFleetData()!=null){f.getFleetData().setSyncNeeded();f.getFleetData().syncIfNeeded();}}catch(RuntimeException ignored){/* the next natural sync will refresh it */}}
 }
 /** Returns true when the captain's numbers changed. */
 static boolean applyPoints(com.fs.starfarer.api.campaign.rules.MemoryAPI mem,int subs){
  if(subs>0){
   if(!mem.contains(POINTS_ORIG)){mem.set(POINTS_ORIG,mem.contains(POINTS_MULT)?mem.getFloat(POINTS_MULT):0f);mem.set(VALUE_ORIG,mem.contains(POINTS_VALUE)?mem.getFloat(POINTS_VALUE):0f);}
   float base=mem.getFloat(POINTS_ORIG);if(base<=0)base=1f;
   float keep=1f-mitigation(subs),mult=base*keep,value=mem.getFloat(VALUE_ORIG)*keep;
   boolean same=mem.contains(POINTS_MULT)&&Math.abs(mem.getFloat(POINTS_MULT)-mult)<1e-6f&&Math.abs(mem.getFloat(POINTS_VALUE)-value)<1e-6f;
   mem.set(POINTS_MULT,mult);if(mem.getFloat(VALUE_ORIG)>0||mem.contains(POINTS_VALUE))mem.set(POINTS_VALUE,value);
   return !same;
  }
  if(!mem.contains(POINTS_ORIG))return false;
  float orig=mem.getFloat(POINTS_ORIG),origValue=mem.getFloat(VALUE_ORIG);
  if(orig>0)mem.set(POINTS_MULT,orig);else mem.unset(POINTS_MULT);
  if(origValue>0)mem.set(POINTS_VALUE,origValue);else if(mem.contains(POINTS_VALUE))mem.unset(POINTS_VALUE);
  mem.unset(POINTS_ORIG);mem.unset(VALUE_ORIG);
  return true;
 }
 /** Total fraction of the automated ship points removed for n subroutines. Never exceeds the cap. */
 public static float mitigation(int n){return Math.max(0,Math.min(MAX_MITIGATION,mitigationPercent()/100f*n));}
 public static float upkeep(int n){return Math.max(0,upkeepPercent()*Math.min(MAX_SUBS,n));}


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
  s.getSuppliesPerMonth().unmodify(UPKEEP);s.getMaxCombatReadiness().unmodify(AUTOMATION);// AUTOMATION: old saves/effects only; points are handled by syncAutomationPoints
 }

 public static void apply(MutableShipStatsAPI s,ShipAPI.HullSize size){
  FleetMemberAPI m=s.getFleetMember();if(m==null)return;
  List<Spec> subs=subsFor(m);if(subs.isEmpty())return;
  float k=strength(m.getCaptain().getAICoreId());
  for(Spec sp:subs)effect(s,sp,k);
  // Upkeep exists only where Automation does. The fleet automated-points reduction is applied separately (syncAutomationPoints).
  if(Misc.isAutomated(s)){
   s.getSuppliesPerMonth().modifyPercent(UPKEEP,upkeep(subs.size()),"AI Subroutines upkeep");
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

 // ---- bonus summary (shown in Intel) ------------------------------------------------------------
 /** How a stat changes: a percentage rise, a percentage cut, or points added to a rating. */
 static final int UP=0,CUT=1,PTS=2;
 /** One stat a specialisation changes, at base (gamma) strength. Must match {@link #effect}; a test checks that it does. */
 static final class Bonus{
  final String label;final int kind;final float base;
  Bonus(String label,int kind,float base){this.label=label;this.kind=kind;this.base=base;}
 }
 static Bonus b(String label,int kind,float base){return new Bonus(label,kind,base);}
 /** The stats each specialisation changes, with their base amounts (percent for UP and CUT, points for PTS). */
 static List<Bonus> bonuses(Spec sp){
  switch(sp){
   case TACTICAL:return Arrays.asList(b("Autofire accuracy",UP,15f),b("Weapon turn rate",UP,10f));
   case NAVIGATION:return Arrays.asList(b("Acceleration",UP,10f),b("Deceleration",UP,10f),b("Turn acceleration",UP,10f),b("Maximum turn rate",UP,10f));
   case REPAIR:return Arrays.asList(b("Engine repair time",CUT,15f),b("Weapon repair time",CUT,15f),b("Campaign hull repair rate",UP,10f),b("EMP damage taken",CUT,8f));
   case FIGHTERS:return Arrays.asList(b("Fighter replacement time",CUT,15f));
   case PHASE:return Arrays.asList(b("Phase cloak upkeep",CUT,10f));
   case RESOURCE:return Arrays.asList(b("Supply consumption",CUT,8f),b("Fuel consumption",CUT,8f));
   case SENSORS:return Arrays.asList(b("Sensor strength",UP,15f));
   case EW:return Arrays.asList(b("ECM rating",PTS,5f));
  }
  return new ArrayList<Bonus>();
 }
 static String number(float v){float r=Math.round(v*10f)/10f;return r==(int)r?String.valueOf((int)r):String.valueOf(r);}
 /** Display text of a bonus at a given core strength, e.g. "+10%", "-15%", "+5". */
 static String value(int kind,float base,float k){
  float v=base*k;
  return kind==CUT?"-"+number(v)+"%":kind==PTS?"+"+number(v):"+"+number(v)+"%";
 }
 /**
  * The combined bonuses of this ship's active subroutines as display lines, one per stat, scaled by the core grade (gamma 1.0 up to omega 1.75), followed by
  * the upkeep and Automation effects. Empty when the ship has no active subroutines.
  */
 public static List<String> bonusSummary(FleetMemberAPI m){
  List<String> out=new ArrayList<String>();List<Spec> subs=subsFor(m);if(subs.isEmpty())return out;
  float k=strength(m.getCaptain().getAICoreId());
  // Each specialisation changes its own stats, so no stat appears twice.
  for(Spec sp:subs)for(Bonus x:bonuses(sp))out.add(x.label+" "+value(x.kind,x.base,k));
  if(Misc.isAutomated(m.getVariant())){
   out.add("Supply upkeep +"+(int)upkeep(subs.size())+"%");
   out.add("Fleet automated ship points for this ship reduced by "+(int)Math.round(mitigation(subs.size())*100)+"%");
  }
  return out;
 }

 /** Part of the per-ship sync signature so a change re-applies stats. */
 public static String signature(FleetMemberAPI m){
  StringBuilder sb=new StringBuilder();for(Spec s:subsFor(m))sb.append(s.id()).append(',');
  Record r=find(m);if(r!=null&&r.dev!=null)sb.append("dev");
  return sb.toString();
 }

 // ---- display -------------------------------------------------------------------------------
 static String names(List<String> ids){StringBuilder sb=new StringBuilder();for(String id:ids){Spec sp=Spec.of(id);if(sb.length()>0)sb.append(", ");sb.append(sp==null?id:sp.title);}return sb.toString();}

 /** Lines for the Crew Board and Refit panels: the active set, then any preserved inactive sets for other core types. */
 public static List<String> describe(FleetMemberAPI m){
  List<String> out=new ArrayList<String>();Record active=find(m);
  if(active!=null){
   Record r=active;
   out.add(owner(r)+" ("+r.subs.size()+"/"+MAX_SUBS+" subroutines) - bound to this ship and "+(r.personality==null?"core type":"this personality"));
   for(int i=0;i<MAX_SUBS;i++){
    if(i<r.subs.size()){Spec sp=Spec.of(r.subs.get(i));out.add((i+1)+". "+(sp==null?r.subs.get(i):sp.title+": "+sp.effect));}
    else out.add((i+1)+". (empty)");
   }
   boolean auto=Misc.isAutomated(m.getVariant());
   if(!r.subs.isEmpty()){
    if(auto)out.add("Supply upkeep +"+(int)upkeep(r.subs.size())+"%; this ship counts "+(int)Math.round(mitigation(r.subs.size())*100)+"% fewer automated ship points.");
    else out.add("Upkeep and the automated-points reduction apply only to automated hulls.");
   }
   if(r.dev!=null)out.add("Developing slot "+(r.dev.slot+1)+": "+(int)Math.ceil(r.dev.left)+" of "+(int)r.dev.total+" days remaining.");
   else if(r.subs.size()>=MAX_SUBS)out.add("All subroutine slots filled.");
   else if(AiPersonality.awaitsPersonality(m))out.add("A personality comes first; subroutine service counts once it has taken command.");
   else if(r.service>=eligibleDays()){out.add("Eligible: "+credits(r.subs.size())+" credits + 1 "+coreName(coreCost(r.subs.size()))+", "+devDays(r.subs.size())+" days.");String lack=shortfall(r.subs.size());if(lack!=null)out.add("Cannot afford yet: still need "+lack+".");}
   else out.add("Eligible in "+(int)Math.ceil(eligibleDays()-r.service)+" days of service.");
   if(!r.subs.isEmpty()||r.dev!=null)out.add("Removing this core deactivates these subroutines and pauses development. They stay on this ship and return when "+(r.personality==null?"a "+r.coreName+" is reinstalled.":owner(r)+" returns to this ship."));
  }
  for(Record r:recordsFor(m)){
   if(r==active||(r.subs.isEmpty()&&r.dev==null))continue;
   out.add("Inactive: "+owner(r)+" set ("+r.subs.size()+"/"+MAX_SUBS+"): "+(r.subs.isEmpty()?"none developed":names(r.subs))+". Preserved; "+(r.personality==null?"reinstall a "+r.coreName:"return "+owner(r)+" to this ship")+" to reactivate."+(r.dev!=null?" Development paused with "+(int)Math.ceil(r.dev.left)+" of "+(int)r.dev.total+" days remaining.":""));
  }
  return out;
 }

 /** What to show for a ship on every surface: the installed set, or the preserved set when no core of that type is installed. */
 public static class View{
  public final List<Spec> specs;public final List<String> portraits;public final boolean active;public final Record record;
  View(List<Spec> specs,List<String> portraits,boolean active,Record record){this.specs=specs;this.portraits=portraits;this.active=active;this.record=record;}
 }
 /** Null when the ship has no AI core and no preserved set. An AI-captained ship always has a view, even with no subroutines yet. */
 public static View view(FleetMemberAPI m){
  if(m==null)return null;
  Record active=find(m);
  if(active!=null||eligibleShip(m)){
   List<Spec> specs=subsFor(m);List<String> paths=new ArrayList<String>();
   for(Spec sp:specs)paths.add(active==null?null:AiPortraits.portrait(active,sp.id()));
   return new View(specs,paths,true,active);
  }
  Record best=null;for(Record r:recordsFor(m))if(!r.subs.isEmpty()&&(best==null||r.subs.size()>best.subs.size()))best=r;
  if(best==null)return null;
  List<Spec> specs=specs(best.subs);List<String> paths=new ArrayList<String>();for(Spec sp:specs)paths.add(AiPortraits.portrait(best,sp.id()));
  return new View(specs,paths,false,best);
 }

 // seeds (kept local so tests need no engine)
 static long Events_rollSeed(String text){return 4817201L*31+text.hashCode();}
}
