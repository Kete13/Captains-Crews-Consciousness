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
 }
 public static class State{public int version=1;public int next=1;public List<Person> people=new ArrayList<Person>();}
 /** A not-yet-saved choice offered by Generate. */
 public static class Candidate{public String name,portrait,temperament;}

 /** Names for generated personalities. A number is appended when every name is taken. */
 static final String[] NAMES={"Verity","Halcyon","Ledger","Marrow","Cinder","Tallis","Orrin","Sable","Quill","Vesper","Argent","Brindle","Corvid","Dunmore","Ember","Fathom","Gantry","Harrow","Ibis","Juniper","Kestrel","Lumen","Mercer","Nimbus","Onyx","Pallas","Quarry","Rook","Solace","Thrane","Umber","Vigil","Wren","Xanthe","Yarrow","Zephyr","Anvil","Bastion","Cobalt","Dirge","Echo","Flint","Gale","Hearth","Indigo","Jasper","Keel","Lantern"};

 // ---- storage -----------------------------------------------------------------------------------
 public static State state(){
  if(Global.getSector()==null)return null;
  Map<String,Object> data=Global.getSector().getPersistentData();if(data==null)return null;
  Object value=data.get(KEY);
  if(!(value instanceof State)){value=new State();data.put(KEY,value);}
  State s=(State)value;if(s.people==null)s.people=new ArrayList<Person>();
  for(Person p:s.people){if(p.history==null)p.history=new ArrayList<String>();if(p.status==null)p.status=ROSTER;}
  return s;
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

 // ---- generating ---------------------------------------------------------------------------------
 static String temperamentFor(String portrait){
  if(portrait==null)return null;
  int slash=portrait.lastIndexOf('/');return AiVariety.personalities.get(slash<0?portrait:portrait.substring(slash+1));
 }
 static String freshName(Random random,Set<String> taken){
  List<String> free=new ArrayList<String>();for(String n:NAMES)if(!taken.contains(n))free.add(n);
  if(!free.isEmpty())return free.get(random.nextInt(free.size()));
  for(int round=2;;round++)for(String n:NAMES)if(!taken.contains(n+" "+round))return n+" "+round;
 }
 /**
  * Three distinct choices for a core type. Gamma/Beta/Alpha draw portraits from their tier (unused ones first) and take the
  * approved portrait temperament; other core types keep their own portrait and temperament (a name only).
  */
 public static List<Candidate> candidates(String coreType,Random random){
  List<Candidate> out=new ArrayList<Candidate>();Set<String> names=new HashSet<String>(),usedPortraits=new HashSet<String>();
  for(Person p:all()){names.add(p.name);if(p.portrait!=null)usedPortraits.add(p.portrait);}
  String tier=AiVariety.tier(coreType);List<String> pool=tier==null?new ArrayList<String>():AiVariety.tierPortraits(tier);
  List<String> fresh=new ArrayList<String>(),rest=new ArrayList<String>();for(String path:pool)(usedPortraits.contains(path)?rest:fresh).add(path);
  Collections.shuffle(fresh,random);Collections.shuffle(rest,random);fresh.addAll(rest);
  for(int i=0;i<CANDIDATES;i++){
   Candidate c=new Candidate();c.name=freshName(random,names);names.add(c.name);
   if(i<fresh.size()){c.portrait=fresh.get(i);c.temperament=temperamentFor(c.portrait);}
   out.add(c);
  }
  return out;
 }
 static Person create(Candidate c,String coreType){
  State s=state();Person p=new Person();p.id="aip_"+(s.next++);p.name=c.name;p.portrait=c.portrait;p.temperament=c.temperament;p.coreType=coreType;p.created=Global.getSector().getClock().getTimestamp();s.people.add(p);return p;
 }

 // ---- invoking and detaching -----------------------------------------------------------------------
 /** Creates the chosen candidate and puts it on the ship. Returns an error text, or null. */
 public static String generate(Candidate c,FleetMemberAPI m){
  String error=precheck(m);if(error!=null)return error;
  if(c==null)return "Choose a personality.";
  Person p=create(c,m.getCaptain().getAICoreId());
  return invoke(p.id,m);
 }
 static String precheck(FleetMemberAPI m){
  if(m==null||!AiSub.eligibleShip(m))return "This ship has no AI core captain.";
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
  Plugin.Sync.signatures.remove(m.getId());
  return null;
 }
 /** Returns the ship's personality to the roster and restores the core's own name, portrait and temperament. */
 public static String detach(FleetMemberAPI m){
  Person p=on(m);if(p==null)return "No personality is active on this ship.";
  release(p,m.getCaptain(),"Left "+m.getShipName()+".");
  AiSub.tell("AI Personality: "+p.name+" returned to the roster.");
  Plugin.Sync.signatures.remove(m.getId());
  return null;
 }
 static void release(Person p,PersonAPI captain,String entry){
  p.status=ROSTER;p.shipId=null;p.missing=0;
  if(captain!=null&&p.id.equals(memo(captain,MEMO)))restore(captain);
  if(entry!=null)note(p,entry);
 }
 static void note(Person p,String text){p.history.add(text);while(p.history.size()>20)p.history.remove(0);}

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
  if(p.temperament!=null&&(core.getPersonalityAPI()==null||!p.temperament.equals(core.getPersonalityAPI().getId())))core.setPersonality(p.temperament);
 }
 static void restore(PersonAPI core){
  MemoryAPI mem=core.getMemoryWithoutUpdate();
  String name=mem.contains(ORIG_NAME)?mem.getString(ORIG_NAME):null;
  if(name!=null){String[] parts=name.split("\t",-1);core.setName(new FullName(parts[0],parts.length>1?parts[1]:"",FullName.Gender.ANY));}
  if(mem.contains(ORIG_PORTRAIT))core.setPortraitSprite(mem.getString(ORIG_PORTRAIT));
  if(mem.contains(ORIG_PERSONALITY)&&mem.getString(ORIG_PERSONALITY)!=null)core.setPersonality(mem.getString(ORIG_PERSONALITY));
  for(String key:new String[]{MEMO,ORIG_NAME,ORIG_PORTRAIT,ORIG_PERSONALITY})mem.unset(key);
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
 public static void reconcile(){
  State s=state();if(s==null||!Plugin.fleetReady())return;
  // 1. Active personalities.
  for(Person p:s.people){
   if(!ACTIVE.equals(p.status))continue;
   FleetMemberAPI m=Plugin.member(p.shipId);
   if(m!=null){
    p.missing=0;p.shipName=m.getShipName();PersonAPI core=m.getCaptain();
    boolean worn=AiSub.eligibleCore(core)&&p.id.equals(memo(core,MEMO))&&p.coreType.equals(core.getAICoreId());
    if(worn){apply(p,core);continue;}
    // Core removed or replaced: the personality is detached, never lost. A replaced core is a fresh person, so nothing to restore.
    release(p,core,"Detached from "+m.getShipName()+" (core removed or changed).");
    AiSub.tell("AI Personality: "+p.name+" detached from "+m.getShipName()+" and returned to the roster.");
    Plugin.Sync.signatures.remove(m.getId());
    continue;
   }
   int where=storage.apply(p.shipId);
   if(where==AiSub.NOT_FOUND){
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
