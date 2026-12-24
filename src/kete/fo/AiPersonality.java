package kete.fo;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.characters.FullName;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import java.util.*;

/**
 * Issue #62 (design: documentation/Issue_55_AI_Personalities_Design.md). A personality is a saved identity (name, portrait,
 * temperament) that an installed AI core wears. It is data in the save, never an inventory item.
 *
 * <p>The record is authoritative. The vanilla core captain is only re-skinned (overlay): its name, portrait and personality are
 * written from the record and the captain carries the record id in memory. Removing the core, or swapping to another core type,
 * detaches the personality and restores the core's own look. Nothing is ever deleted; a lost ship returns its personality to the
 * roster. A personality is active on one ship at a time.
 *
 * <p>Personalities are not generated on demand. A core that has served {@link #developDays()} days on a ship without a personality
 * triggers a development event: the player chooses between three directions (temperament, portrait, name). Personalities already
 * on the roster can be invoked on any ship with a compatible core immediately. Unbound cores keep their default captain
 * portrait. Enemy AI captains receive a personality on sight (see {@link #npc}).
 */
public final class AiPersonality {
 private AiPersonality(){}
 public static final String KEY="nc_ai_personalities_v1",MEMO="$kete_aip_id",ORIG_NAME="$kete_aip_orig_name",ORIG_PORTRAIT="$kete_aip_orig_portrait",ORIG_PERSONALITY="$kete_aip_orig_personality";
 public static final String ROSTER="ROSTER",ACTIVE="ACTIVE";
 /** Consecutive checks a ship must be missing from fleet and storage before its personality is returned to the roster. */
 public static final int MISSING_LIMIT=3;
 public static final int CANDIDATES=3;

 public static class Person{
  public String id,name,portrait,coreType,temperament,status=ROSTER,shipId,shipName;
  public int missing;
  public long created;
  public List<String> history=new ArrayList<String>();
  /** Flavour traits (text and chatter only), assigned once; null in saves from before they existed. */
  public List<String> traits;
 }
 /** Service of one core person on one ship without a personality. The core person id is the key, so a new core starts again. */
 public static class Watch{public String person,ship;public float days;public boolean offered;}
 public static class State{public int version=2;public int next=1;public List<Person> people=new ArrayList<Person>();public List<Watch> watches=new ArrayList<Watch>();}
 /** A not-yet-saved direction offered by the development event. */
 public static class Candidate{public String name,portrait,temperament,description;}
 public static final String MIGRATED="$kete_aip_migrated",NPC_DONE="$kete_aip_npc",NPC_TEMP="$kete_aip_temp";
 public static int developDays(){return AiSub.setting("kete_aip_developDays",30,1,365);}

 /** Names for generated personalities. A number is appended when every name is taken. */
 static final String[] NAMES={"Verity","Halcyon","Ledger","Marrow","Cinder","Tallis","Orrin","Sable","Quill","Vesper","Argent","Brindle","Corvid","Dunmore","Ember","Fathom","Gantry","Harrow","Ibis","Juniper","Kestrel","Lumen","Mercer","Nimbus","Onyx","Pallas","Quarry","Rook","Solace","Thrane","Umber","Vigil","Wren","Xanthe","Yarrow","Zephyr","Anvil","Bastion","Cobalt","Dirge","Echo","Flint","Gale","Hearth","Indigo","Jasper","Keel","Lantern"};

 // ---- storage -----------------------------------------------------------------------------------
 public static State state(){
  if(Global.getSector()==null)return null;
  Map<String,Object> data=Global.getSector().getPersistentData();if(data==null)return null;
  Object value=data.get(KEY);
  if(!(value instanceof State)){value=new State();data.put(KEY,value);}
  State s=(State)value;if(s.people==null)s.people=new ArrayList<Person>();
  for(Person p:s.people){if(p.history==null)p.history=new ArrayList<String>();if(p.status==null)p.status=ROSTER;p.temperament=AiVariety.normalise(p.temperament);}
  if(s.watches==null)s.watches=new ArrayList<Watch>();
  return s;
 }
 /** The personality's flavour traits, assigned on first use and kept (deterministic for its id, so a reload never changes them). */
 public static List<String> traitsOf(Person p){
  if(p==null)return new ArrayList<String>();
  if(p.traits==null){List<String> picked=AiChatter.pickTraits(p.id);if(AiChatter.traits.isEmpty())return picked;p.traits=picked;}
  return p.traits;
 }
 public static Person get(String id){State s=state();if(s==null||id==null)return null;for(Person p:s.people)if(id.equals(p.id))return p;return null;}
 public static List<Person> all(){State s=state();return s==null?new ArrayList<Person>():new ArrayList<Person>(s.people);}
 /** Personalities that can be worn by this core type, available ones first. */
 public static List<Person> compatible(String coreType){List<Person> out=new ArrayList<Person>();for(Person p:all())if(coreType!=null&&coreType.equals(p.coreType))out.add(p);Collections.sort(out,(a,b)->(ROSTER.equals(b.status)?1:0)-(ROSTER.equals(a.status)?1:0));return out;}

 // ---- ship classification (Fleet & Crew tab vs AI Ships tab) -----------------------------------
 /** An AI core captain, or an automated hull. AI cores cannot captain human-crewed ships, so a ship is in exactly one tab. */
 public static boolean isAiShip(FleetMemberAPI m){
  if(m==null||m.isFighterWing())return false;
  if(AiSub.eligibleShip(m))return true;
  try{return com.fs.starfarer.api.util.Misc.isAutomated(m);}catch(Throwable t){return false;}
 }
 /** The personality currently worn on this ship, or null. */
 public static Person on(FleetMemberAPI m){
  if(m==null||m.getCaptain()==null)return null;
  String id=memo(m.getCaptain(),MEMO);Person p=get(id);
  return p!=null&&ACTIVE.equals(p.status)&&m.getId().equals(p.shipId)?p:null;
 }

// ---- developing ---------------------------------------------------------------------------------
 static final Random SEEDS=new Random();
 /** One line per temperament, shown with the choices. */
 public static String flavour(String temperament){
  if("cautious".equals(temperament))return "Careful and measured; it commits when the odds are good.";
  if("steady".equals(temperament))return "Balanced and dependable; it follows orders without drama.";
  if("aggressive".equals(temperament))return "Presses the attack and seeks the fight.";
  if("reckless".equals(temperament))return "Throws itself at the enemy: brilliant or fatal.";
  return "Keeps the core's own temperament.";
 }
 public static String freshName(Random random,Set<String> taken){
  List<String> free=new ArrayList<String>();for(String n:NAMES)if(!taken.contains(n))free.add(n);
  if(!free.isEmpty())return free.get(random.nextInt(free.size()));
  for(int round=2;;round++)for(String n:NAMES)if(!taken.contains(n+" "+round))return n+" "+round;
 }
 static String pickUnused(List<String> from,Set<String> used,Random random){
  List<String> fresh=new ArrayList<String>();for(String path:from)if(!used.contains(path))fresh.add(path);
  List<String> src=fresh.isEmpty()?from:fresh;return src.isEmpty()?null:src.get(random.nextInt(src.size()));
 }
 /**
  * Three directions to steer a developing personality, each with a different temperament: option 1 is aggressive or reckless,
  * option 2 is steady or cautious, option 3 is anything else. The portrait comes from the core's pool and always matches
  * the temperament (every Gamma/Beta/Alpha and modded portrait has a fixed temperament), unused portraits first (a temperament with an unused portrait is preferred). A temperament
  * no portrait in the pool wears is not offered. Core types without a pool keep the core's own portrait.
  */
 public static List<Candidate> candidates(String coreType,Random random){
  List<Candidate> out=new ArrayList<Candidate>();Set<String> names=new HashSet<String>(),usedPortraits=new HashSet<String>();
  for(Person p:all()){names.add(p.name);if(p.portrait!=null)usedPortraits.add(p.portrait);}
  List<String> pool=AiVariety.poolFor(coreType);
  Set<String> offered=new HashSet<String>();
  if(pool.isEmpty())offered.addAll(Arrays.asList(AiVariety.TEMPERAMENTS));else for(String path:pool){String t=AiVariety.temperamentOf(path);if(t!=null)offered.add(t);}
  if(offered.isEmpty())offered.addAll(Arrays.asList(AiVariety.TEMPERAMENTS));
  Set<String> fresh=new HashSet<String>();for(String path:pool)if(!usedPortraits.contains(path)&&AiVariety.temperamentOf(path)!=null)fresh.add(AiVariety.temperamentOf(path));
  List<String> first=new ArrayList<String>(),second=new ArrayList<String>(),firstFresh=new ArrayList<String>(),secondFresh=new ArrayList<String>();
  for(String t:AiVariety.TEMPERAMENTS)if(offered.contains(t)){boolean hot="aggressive".equals(t)||"reckless".equals(t);(hot?first:second).add(t);if(fresh.contains(t))(hot?firstFresh:secondFresh).add(t);}
  if(!firstFresh.isEmpty())first=firstFresh;if(!secondFresh.isEmpty())second=secondFresh;
  List<String> chosen=new ArrayList<String>();
  if(!first.isEmpty())chosen.add(first.get(random.nextInt(first.size())));
  if(!second.isEmpty())chosen.add(second.get(random.nextInt(second.size())));
  List<String> rest=new ArrayList<String>(),restFresh=new ArrayList<String>();for(String t:AiVariety.TEMPERAMENTS)if(!chosen.contains(t)&&offered.contains(t)){rest.add(t);if(fresh.contains(t))restFresh.add(t);}
  if(!restFresh.isEmpty())rest=restFresh;
  Collections.shuffle(rest,random);
  List<String> all=new ArrayList<String>(Arrays.asList(AiVariety.TEMPERAMENTS));Collections.shuffle(all,random);
  for(String t:rest)if(chosen.size()<CANDIDATES)chosen.add(t);
  for(String t:all)if(chosen.size()<CANDIDATES&&!chosen.contains(t))chosen.add(t);
  for(int i=0;i<CANDIDATES;i++){
   Candidate c=new Candidate();c.temperament=chosen.get(i);c.description=flavour(c.temperament);c.name=freshName(random,names);names.add(c.name);
   if(!pool.isEmpty()){
    List<String> match=new ArrayList<String>();
    for(String path:pool)if(c.temperament.equals(AiVariety.temperamentOf(path)))match.add(path);
    c.portrait=pickUnused(match.isEmpty()?pool:match,usedPortraits,random);usedPortraits.add(c.portrait);
   }
   out.add(c);
  }
  HullAffinity.describeChoices(out);
  return out;
 }
 public static Person create(Candidate c,String coreType){
  State s=state();Person p=new Person();p.id="aip_"+(s.next++);p.name=c.name;p.portrait=c.portrait;p.temperament=c.temperament;p.coreType=coreType;p.created=Global.getSector().getClock().getTimestamp();s.people.add(p);traitsOf(p);return p;
 }

 // ---- service and the development event ----------------------------------------------------------
 static Watch watch(String personId){State s=state();if(s==null||personId==null)return null;for(Watch w:s.watches)if(personId.equals(w.person))return w;return null;}
 /** Whole days of service still needed before a personality can develop on this ship's core; 0 when ready; -1 when not applicable. */
 /** True when the ship's AI core is a named character (Sierra, Seraph...): no personality, subroutines as normal. */
 public static boolean named(FleetMemberAPI m){return m!=null&&m.getCaptain()!=null&&AiVariety.named(m.getCaptain());}
 public static int daysLeft(FleetMemberAPI m){
  if(m==null||!AiSub.eligibleShip(m)||named(m)||on(m)!=null)return -1;
  Watch w=watch(m.getCaptain().getId());float left=developDays()-(w==null?0:w.days);return Math.max(0,(int)Math.ceil(left));
 }
 public static boolean ready(FleetMemberAPI m){return daysLeft(m)==0;}
 /**
  * True while this ship's core has no personality and has not yet been offered one: the personality comes first, and subroutine
  * service only counts once it has taken command. False for named characters, enemy-style cores that already have one, a core
  * whose offer was already shown (declined), and when personalities are switched off.
  */
 public static boolean awaitsPersonality(FleetMemberAPI m){
  if(m==null||state()==null||!AiVariety.master||!AiSub.eligibleShip(m)||named(m)||on(m)!=null)return false;
  PersonAPI core=m.getCaptain();if(memo(core,NPC_DONE)!=null)return false;
  Watch w=watch(core.getId());return w==null||!w.offered;
 }
 /** Adds service days for every core on a ship without a personality (not while mothballed). */
 public static void advance(float seconds){
  State s=state();if(s==null||Global.getSector()==null||Global.getSector().getClock()==null||!Plugin.fleetReady())return;
  float days=Global.getSector().getClock().convertToDays(seconds);if(days<=0||!AiVariety.master)return;
  for(FleetMemberAPI m:Plugin.members()){
   HullAffinity.serve(m,days);
   if(!AiSub.eligibleShip(m)||named(m)||m.isMothballed()||on(m)!=null)continue;
   PersonAPI core=m.getCaptain();if(memo(core,NPC_DONE)!=null)continue;
   Watch w=watch(core.getId());if(w==null){w=new Watch();w.person=core.getId();s.watches.add(w);}
   w.ship=m.getId();w.days+=days;
  }
 }
 /** The ship whose core has just finished developing and has not been offered yet, or null. */
 public static FleetMemberAPI pendingOffer(){
  State s=state();if(s==null||!AiVariety.master)return null;
  for(Watch w:s.watches){if(w.offered)continue;FleetMemberAPI m=Plugin.member(w.ship);if(m!=null&&ready(m)&&w.person.equals(m.getCaptain().getId()))return m;}
  return null;
 }
 static void markOffered(FleetMemberAPI m){Watch w=watch(m.getCaptain().getId());if(w!=null)w.offered=true;}
 /** The player's choice: creates the personality from the chosen direction and puts it on the ship. Returns an error text, or null. */
 public static String develop(Candidate c,FleetMemberAPI m){
  String error=precheck(m);if(error!=null)return error;
  int left=daysLeft(m);if(left>0)return "This core needs "+left+" more day"+(left==1?"":"s")+" of service before a personality can develop.";
  if(c==null)return "Choose a direction.";
  String corePerson=m.getCaptain().getId();
  Person p=create(c,m.getCaptain().getAICoreId());
  error=invoke(p.id,m);
  if(error==null){Watch w=watch(corePerson);if(w!=null)state().watches.remove(w);}
  else state().people.remove(p);// a direction that could not be worn must not linger on the roster as a second personality
  return error;
 }

 // ---- invoking and detaching -----------------------------------------------------------------------
 static String precheck(FleetMemberAPI m){
  if(m==null||!AiSub.eligibleShip(m))return "This ship has no AI core captain.";
  if(named(m))return m.getCaptain().getNameString()+" is a named character and keeps its own personality.";
  if(on(m)!=null)return "Detach the current personality first.";
  return null;
 }
 /** Puts a roster personality on the ship's installed core. Returns an error text, or null. */
 public static String invoke(String id,FleetMemberAPI m){
  String error=precheck(m);if(error!=null)return error;
  Person p=get(id);if(p==null)return "That personality no longer exists.";
  if(ACTIVE.equals(p.status)){FleetMemberAPI where=Plugin.member(p.shipId);return "Already active on "+(where==null?(p.shipName==null?"another ship":p.shipName):where.getShipName())+".";}
  PersonAPI core=m.getCaptain();
  if(!p.coreType.equals(core.getAICoreId()))return p.name+" needs a "+AiSub.coreName(p.coreType)+".";
  p.status=ACTIVE;p.shipId=m.getId();p.shipName=m.getShipName();p.missing=0;
  remember(core);apply(p,core);
  note(p,"Took command of "+m.getShipName()+".");
  AiSub.tell("AI Personality: "+p.name+" is now captain of "+m.getShipName()+".");
  AiSub.adopt(m);// existing subroutines on this ship simply go with the personality; no choice, no reroll
  Plugin.Sync.signatures.remove(m.getId());
  return null;
 }
 /** Returns the ship's personality to the roster and restores the core's own name, portrait and temperament. */
 public static String detach(FleetMemberAPI m){
  Person p=on(m);if(p==null)return "No personality is active on this ship.";
  PersonAPI core=m.getCaptain();
  release(p,core,"Left "+m.getShipName()+".");
  // With no personality the core starts again as if just installed: a new personality first, subroutines a set time after that.
  Watch w=core==null?null:watch(core.getId());if(w!=null)state().watches.remove(w);
  AiSub.tell("AI Personality: "+p.name+" returned to the roster.");
  Plugin.Sync.signatures.remove(m.getId());
  return null;
 }
 static void release(Person p,PersonAPI captain,String entry){
  p.status=ROSTER;p.shipId=null;p.missing=0;
  if(captain!=null&&p.id.equals(memo(captain,MEMO)))restore(captain);
  if(entry!=null)note(p,entry);
 }
 public static void note(Person p,String text){p.history.add(text);while(p.history.size()>20)p.history.remove(0);}

 // ---- overlay ------------------------------------------------------------------------------------
 static String memo(PersonAPI person,String key){
  if(person==null||person.getMemoryWithoutUpdate()==null)return null;MemoryAPI mem=person.getMemoryWithoutUpdate();
  return mem.contains(key)?mem.getString(key):null;
 }
 /** Saves the core's own look once, before the first overlay. */
 static void remember(PersonAPI core){
  MemoryAPI mem=core.getMemoryWithoutUpdate();
  if(!mem.contains(ORIG_NAME)){FullName n=core.getName();mem.set(ORIG_NAME,(n==null?"":n.getFirst())+"\t"+(n==null?"":n.getLast()));}
  if(!mem.contains(ORIG_PORTRAIT)&&core.getPortraitSprite()!=null)mem.set(ORIG_PORTRAIT,core.getPortraitSprite());
  if(!mem.contains(ORIG_PERSONALITY)&&core.getPersonalityAPI()!=null)mem.set(ORIG_PERSONALITY,core.getPersonalityAPI().getId());
 }
 static void apply(Person p,PersonAPI core){
  if(core==null)return;
  MemoryAPI mem=core.getMemoryWithoutUpdate();
  if(!p.id.equals(memo(core,MEMO)))mem.set(MEMO,p.id);
  if(!p.name.equals(core.getNameString()))core.setName(new FullName(p.name,"",FullName.Gender.ANY));
  if(p.portrait!=null&&!p.portrait.equals(core.getPortraitSprite())&&AiVariety.ensureTexture(p.portrait))core.setPortraitSprite(p.portrait);
  String want=AiVariety.personalityOn?p.temperament:mem.contains(ORIG_PERSONALITY)?mem.getString(ORIG_PERSONALITY):null;
  if(want!=null&&(core.getPersonalityAPI()==null||!want.equals(core.getPersonalityAPI().getId())))core.setPersonality(want);
 }
 static void restore(PersonAPI core){
  MemoryAPI mem=core.getMemoryWithoutUpdate();
  String name=mem.contains(ORIG_NAME)?mem.getString(ORIG_NAME):null;
  if(name!=null){String[] parts=name.split("\t",-1);core.setName(new FullName(parts[0],parts.length>1?parts[1]:"",FullName.Gender.ANY));}
  if(mem.contains(ORIG_PORTRAIT))core.setPortraitSprite(mem.getString(ORIG_PORTRAIT));
  if(mem.contains(ORIG_PERSONALITY)&&mem.getString(ORIG_PERSONALITY)!=null)core.setPersonality(mem.getString(ORIG_PERSONALITY));
  for(String key:new String[]{MEMO,ORIG_NAME,ORIG_PORTRAIT,ORIG_PERSONALITY,"$aiPortraitVarietyAssigned","$aiPortraitVarietyVersion","$aiPortraitVarietyTier","$aipvOriginalPersonality","$aipvAppliedPersonality"})mem.unset(key);
 }

// ---- temperament in combat ------------------------------------------------------------------------
 /** The temperament that should drive this captain in combat: a worn personality's, or an enemy AI personality's; otherwise null. */
 public static String temperamentOf(PersonAPI person){
  if(person==null||person.getMemoryWithoutUpdate()==null)return null;
  String id=memo(person,MEMO);
  if(id!=null){Person p=get(id);if(p!=null&&ACTIVE.equals(p.status)&&p.temperament!=null)return AiVariety.normalise(p.temperament);}
  return AiVariety.normalise(memo(person,NPC_TEMP));
 }

 // ---- enemy and other non-player AI captains -------------------------------------------------------------
 public static int seed(String text){int h=17;for(int i=0;i<text.length();i++)h=h*31+text.charAt(i);return h;}
 /**
  * Gives a non-player AI core captain a personality, once. Stable per person (seeded by its id), not on the player's roster, never
  * spent or listed. Cores of the three vanilla tiers and the modded pools wear a portrait from their pool; other cores keep their
  * portrait and get a name and temperament only. A portrait already given by the standalone variety mod is kept.
  */
 public static void npc(PersonAPI person){
  if(person==null||!AiVariety.master||!AiSub.eligibleCore(person)||AiVariety.named(person)||person.getMemoryWithoutUpdate()==null)return;
  MemoryAPI mem=person.getMemoryWithoutUpdate();
  if(mem.contains(MEMO))return;
  if(mem.contains(NPC_DONE)){String done=person.getPortraitSprite();if(done!=null&&mem.contains(NPC_TEMP)&&done.startsWith("graphics/portraits/"))AiVariety.ensureTexture(done);return;}
  Random random=new Random(seed(person.getId()==null?person.getNameString():person.getId()));
  List<String> pool=AiVariety.poolFor(person.getAICoreId());
  String portrait=null,temperament;
  String current=person.getPortraitSprite();
  if(mem.contains("$aiPortraitVarietyAssigned")&&AiVariety.temperamentOf(current)!=null){portrait=current;temperament=AiVariety.temperamentOf(current);}
  else if(!pool.isEmpty()){portrait=pool.get(random.nextInt(pool.size()));String t=AiVariety.temperamentOf(portrait);temperament=t!=null?t:AiVariety.TEMPERAMENTS[random.nextInt(AiVariety.TEMPERAMENTS.length)];}
  else temperament=AiVariety.TEMPERAMENTS[random.nextInt(AiVariety.TEMPERAMENTS.length)];
  Set<String> taken=new HashSet<String>();for(Person p:all())taken.add(p.name);
  person.setName(new FullName(freshName(random,taken),"",FullName.Gender.ANY));
  if(portrait!=null&&!portrait.equals(current)&&AiVariety.ensureTexture(portrait))person.setPortraitSprite(portrait);
  if(AiVariety.personalityOn)person.setPersonality(temperament);
  mem.set(NPC_DONE,true);mem.set(NPC_TEMP,temperament);
 }

 // ---- cores that already carry a portrait from the standalone variety mod -----------------------------------
 static final Map<String,String> defaults=new HashMap<String,String>();
 /** The portrait a freshly made core of this type wears (cached). */
 static String defaultPortrait(String coreType){
  if(defaults.containsKey(coreType))return defaults.get(coreType);
  String portrait=null;try{PersonAPI fresh=AiCores.factory.apply(coreType);if(fresh!=null)portrait=fresh.getPortraitSprite();}catch(RuntimeException ignored){}
  defaults.put(coreType,portrait);return portrait;
 }
 /**
  * Player cores that earlier versions (or the standalone mod) already gave a variety portrait become personalities, so saved
  * captains keep their look. The core's own default portrait, name and temperament are restored if the personality is detached.
  */
 static void migrateLegacy(){
  State s=state();if(s==null||!AiVariety.master)return;
  for(FleetMemberAPI m:Plugin.members()){
   PersonAPI core=m.getCaptain();if(!AiSub.eligibleCore(core)||AiVariety.named(core)||core.getMemoryWithoutUpdate()==null)continue;
   MemoryAPI mem=core.getMemoryWithoutUpdate();
   if(mem.contains(MEMO)||mem.contains(NPC_DONE)||mem.contains(MIGRATED)||!mem.contains("$aiPortraitVarietyAssigned"))continue;
   mem.set(MIGRATED,true);// once per core, ever: detaching clears the variety flag, and an older variety mod may set it again
   String portrait=core.getPortraitSprite();if(portrait==null)continue;
   Candidate c=new Candidate();Set<String> taken=new HashSet<String>();for(Person p:all())taken.add(p.name);
   c.name=freshName(SEEDS,taken);c.portrait=portrait;
   String applied=mem.contains("$aipvAppliedPersonality")?mem.getString("$aipvAppliedPersonality"):null;
   c.temperament=AiVariety.normalise(applied!=null?applied:AiVariety.temperamentOf(portrait));
   if(c.temperament==null&&core.getPersonalityAPI()!=null)c.temperament=AiVariety.normalise(core.getPersonalityAPI().getId());
   // Originals first, so a later detach returns the core to its default look.
   FullName n=core.getName();mem.set(ORIG_NAME,(n==null?"":n.getFirst())+"\t"+(n==null?"":n.getLast()));
   String def=defaultPortrait(core.getAICoreId());if(def!=null)mem.set(ORIG_PORTRAIT,def);else mem.set(ORIG_PORTRAIT,portrait);
   String original=mem.contains("$aipvOriginalPersonality")?mem.getString("$aipvOriginalPersonality"):core.getPersonalityAPI()==null?null:core.getPersonalityAPI().getId();
   if(original!=null)mem.set(ORIG_PERSONALITY,original);
   Person p=create(c,core.getAICoreId());p.status=ACTIVE;p.shipId=m.getId();p.shipName=m.getShipName();note(p,"Carried over from the portrait variety mod on "+m.getShipName()+".");
   apply(p,core);
   AiSub.adopt(m);// carrying over a captain the player already had is not a new invocation: its subroutines stay with it
   AiSub.tell("AI Personality: "+p.name+" (existing "+AiSub.coreName(p.coreType)+" captain on "+m.getShipName()+") is now on your personality roster.");
  }
 }

 // ---- keeping the rules ----------------------------------------------------------------------------
 /** Replaceable in tests. Same probe as Subroutines. */
 static java.util.function.Function<String,Integer> storage=new java.util.function.Function<String,Integer>(){
  public Integer apply(String shipId){AiSub.Record r=new AiSub.Record();r.ship=shipId;return AiSub.storage.apply(r);}
 };
 /**
  * Enforces: one ship per personality; the core must still be present and of the personality's type; a lost ship returns its
  * personality to the roster (after repeated checks); the overlay is reapplied. Never deletes a personality.
  */
 public static void reconcile(){reconcile(true);}
 /**
  * @param settled false while the game is paused (fleet, refit and other core screens). A ship being dragged in the fleet view is
  *   briefly missing or captainless, so a paused observation never detaches a personality, drops a service counter or counts a
  *   ship as lost; those are judged only as campaign time passes.
  */
 public static void reconcile(boolean settled){
  State s=state();if(s==null||!Plugin.fleetReady())return;
  migrateLegacy();
  // 0. Service counters of cores that are gone, or that now wear a personality.
  Set<String> present=new HashSet<String>();for(FleetMemberAPI m:Plugin.members())if(AiSub.eligibleShip(m)&&on(m)==null)present.add(m.getCaptain().getId());
  if(settled){Iterator<Watch> wit=s.watches.iterator();while(wit.hasNext())if(!present.contains(wit.next().person))wit.remove();}
  // 1. Active personalities.
  for(Person p:s.people){
   if(!ACTIVE.equals(p.status))continue;
   FleetMemberAPI m=Plugin.member(p.shipId);
   if(m!=null){
    p.missing=0;p.shipName=m.getShipName();PersonAPI core=m.getCaptain();
    boolean worn=AiSub.eligibleCore(core)&&p.id.equals(memo(core,MEMO))&&p.coreType.equals(core.getAICoreId());
    if(worn){apply(p,core);continue;}
    if(!settled)continue;// maybe mid-drag in the fleet view: decide once time passes
    // Core removed or replaced: the personality is detached, never lost. A replaced core is a fresh person, so nothing to restore.
    release(p,core,"Detached from "+m.getShipName()+" (core removed or changed).");
    AiSub.tell("AI Personality: "+p.name+" detached from "+m.getShipName()+" and returned to the roster.");
    Plugin.Sync.signatures.remove(m.getId());
    continue;
   }
   int where=storage.apply(p.shipId);
   if(where==AiSub.IN_STORAGE&&!FleetCommand.holds(p.shipId)){
    // Left in a market's storage: the ship is out of your fleet, so its personality comes back to the roster, free for another core. (A ship away with a Fleet Command fleet is not in storage and keeps it.)
    if(!settled)continue;
    FleetMemberAPI parked=AiSub.stored(p.shipId);PersonAPI core=parked==null?null:parked.getCaptain();
    String where2=p.shipName==null?"its ship":p.shipName;
    release(p,core,"Released when "+where2+" went into storage.");
    Watch w=core==null?null:watch(core.getId());if(w!=null)s.watches.remove(w);
    AiSub.tell("AI Personality: "+p.name+" was released when "+where2+" went into storage and is back on the roster.");
    if(parked!=null)Plugin.Sync.signatures.remove(parked.getId());
    continue;
   }
   if(where==AiSub.NOT_FOUND){
    if(!settled)continue;
    if(++p.missing<MISSING_LIMIT)continue;
    p.status=ROSTER;p.shipId=null;p.missing=0;note(p,"Ship lost; returned to the roster.");
    AiSub.tell("AI Personality: "+p.name+" survived the loss of "+(p.shipName==null?"its ship":p.shipName)+" and is back on the roster.");
   }else p.missing=0;
  }
  // 2. Captains carrying an id they no longer own (duplicate claim, orphaned or detached record).
  for(FleetMemberAPI m:Plugin.members()){
   PersonAPI core=m.getCaptain();String id=memo(core,MEMO);if(id==null)continue;
   Person p=get(id);
   if(p==null||!ACTIVE.equals(p.status)||!m.getId().equals(p.shipId))restore(core);
  }
 }
}
