package kete.fo;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import java.awt.Color;
import java.util.*;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Combat chatter for AI personalities (issue #64): short text lines on the combat message area, by temperament voice, with an
 * occasional quirk line from the personality's flavour traits. Text only; no effect on combat. Off by default; sparse by design.
 *
 * <p>Voices, trait quirks and the temperament-to-voice map are data ({@code kete_ai_voices.json}). With the CCC Voice Pack each
 * line is also spoken, in the voice of the personality's portrait look ({@code kete_ai_looks.json}), pitched by core tier. Only personalities on the
 * player's roster that are in battle on the player's side speak. Throttling (per personality, overall, per battle, and never the
 * same line twice for one personality in one battle) lives in {@link Brain}, which has no engine dependencies and is unit tested.
 */
public final class AiChatter {
 private AiChatter(){}
 public static final String CONFIG="data/config/kete_ai_voices.json",LOOKS="data/config/kete_ai_looks.json",KEY="kete_ai_chatter",MOD="legendary_hero_hulls";
 /** A portrait with no look in kete_ai_looks.json is voiced as this look. */
 public static final String DEFAULT_LOOK="robotic";
 /** The voice pack's event for each trigger, which decides how its speaking channel treats the line. */
 static final Map<String,String> EVENT_OF=new HashMap<String,String>();
 static{EVENT_OF.put("engage","deploy");EVENT_OF.put("damage","hurt");EVENT_OF.put("overload","overload");EVENT_OF.put("ally_lost","allylost");EVENT_OF.put("big_kill","bigkill");EVENT_OF.put("retreat","retreat");EVENT_OF.put("victory","victory");EVENT_OF.put("death","death");}
 static final float PITCH_MIN=.85f,PITCH_MAX=1.08f;
 /** Triggers that always get through the chatter spacing (see {@link Brain#say}). */
 static final Set<String> STATUS=new HashSet<String>(Arrays.asList("damage","overload","death"));
 public static final String[] TRIGGERS={"engage","damage","overload","ally_lost","big_kill","retreat","victory","death"};
 public static final int OFF=0,SPARSE=1,NORMAL=2;

 // ---- data (reset on every load) ------------------------------------------------------------------
 static final Map<String,Map<String,List<String>>> voices=new LinkedHashMap<String,Map<String,List<String>>>();
 static final Map<String,String> temperamentVoices=new HashMap<String,String>();
 static final Set<String> vanillaCores=new HashSet<String>();
 static String neutralVoice="steady";
 /** Each portrait's look, and the voice-pack id of every line: set lines by voice and text, quirks by text. */
 static final Map<String,String> lookOf=new HashMap<String,String>(),setIds=new HashMap<String,String>(),quirkIds=new HashMap<String,String>();
 static final Map<String,Float> tierPitch=new HashMap<String,Float>();
 static float defaultPitch=1f;
 /** A flavour trait: display name, one-line description and quirk lines by trigger. */
 public static final class Trait{public String id,name,text;public Map<String,List<String>> quirks=new HashMap<String,List<String>>();}
 static final Map<String,Trait> traits=new LinkedHashMap<String,Trait>();
 static int mode=OFF;
 /** Replaceable in tests. */
 static java.util.function.Supplier<Integer> modeSetting=new java.util.function.Supplier<Integer>(){public Integer get(){return AiSub.setting("kete_aipc_mode",OFF,OFF,NORMAL);}};

 /** Loads the voices and traits. A bad file switches chatter and traits off rather than breaking anything. */
 public static void load(){
  voices.clear();temperamentVoices.clear();vanillaCores.clear();traits.clear();neutralVoice="steady";setIds.clear();quirkIds.clear();tierPitch.clear();defaultPitch=1f;
  try{
   JSONObject config=Global.getSettings().loadJSON(CONFIG,MOD);
   Map<String,Map<String,List<String>>> readVoices=new LinkedHashMap<String,Map<String,List<String>>>();
   JSONObject v=config.getJSONObject("voices");
   for(Iterator<?> it=v.keys();it.hasNext();){
    String id=(String)it.next();JSONObject banks=v.getJSONObject(id).getJSONObject("banks");Map<String,List<String>> bank=new LinkedHashMap<String,List<String>>();
    for(String trigger:TRIGGERS){JSONArray lines=banks.getJSONArray(trigger);if(lines.length()==0)throw new IllegalArgumentException("Empty bank: "+id+" "+trigger);List<String> list=new ArrayList<String>();for(int i=0;i<lines.length();i++)list.add(lines.getString(i));bank.put(trigger,list);}
    readVoices.put(id,bank);
   }
   String neutral=config.getString("neutralVoice");if(!readVoices.containsKey(neutral))throw new IllegalArgumentException("Missing neutral voice");
   Map<String,String> readMap=new HashMap<String,String>();JSONObject tv=config.getJSONObject("temperamentVoices");
   for(Iterator<?> it=tv.keys();it.hasNext();){String t=(String)it.next();String voice=tv.getString(t);if(!AiVariety.validPersonality(t)||!readVoices.containsKey(voice))throw new IllegalArgumentException("Bad voice map: "+t);readMap.put(t,voice);}
   for(String t:AiVariety.TEMPERAMENTS)if(!readMap.containsKey(t))throw new IllegalArgumentException("No voice for "+t);
   Set<String> readCores=new HashSet<String>();JSONArray cores=config.getJSONArray("vanillaCores");for(int i=0;i<cores.length();i++)readCores.add(cores.getString(i));
   Map<String,Trait> readTraits=new LinkedHashMap<String,Trait>();JSONObject tr=config.getJSONObject("traits");
   for(Iterator<?> it=tr.keys();it.hasNext();){
    String id=(String)it.next();JSONObject o=tr.getJSONObject(id);Trait t=new Trait();t.id=id;t.name=o.getString("name");t.text=o.getString("text");
    JSONObject q=o.getJSONObject("quirks");for(Iterator<?> qi=q.keys();qi.hasNext();){String trigger=(String)qi.next();if(!Arrays.asList(TRIGGERS).contains(trigger))throw new IllegalArgumentException("Unknown trigger: "+trigger);JSONArray lines=q.getJSONArray(trigger);List<String> list=new ArrayList<String>();for(int i=0;i<lines.length();i++)list.add(lines.getString(i));t.quirks.put(trigger,list);}
    readTraits.put(id,t);
   }
   voices.putAll(readVoices);neutralVoice=neutral;temperamentVoices.putAll(readMap);vanillaCores.addAll(readCores);traits.putAll(readTraits);
   for(Map.Entry<String,Map<String,List<String>>> e:voices.entrySet())for(Map.Entry<String,List<String>> b:e.getValue().entrySet())for(int i=0;i<b.getValue().size();i++)setIds.put(e.getKey()+"\n"+b.getValue().get(i),e.getKey()+"."+b.getKey()+"."+i);
   for(Trait t:traits.values())for(Map.Entry<String,List<String>> b:t.quirks.entrySet())for(int i=0;i<b.getValue().size();i++)quirkIds.put(b.getValue().get(i),"quirk_"+t.id+"."+b.getKey()+"."+i);
   JSONObject tp=config.optJSONObject("tierPitch");
   if(tp!=null)for(Iterator<?> it=tp.keys();it.hasNext();){String k=(String)it.next();if(k.startsWith("_"))continue;float f=clampPitch((float)tp.getDouble(k));if("default".equals(k))defaultPitch=f;else tierPitch.put(k,f);}
  }catch(Exception ex){voices.clear();temperamentVoices.clear();vanillaCores.clear();traits.clear();setIds.clear();quirkIds.clear();tierPitch.clear();Global.getLogger(AiChatter.class).error("AI chatter and traits disabled: invalid config",ex);}
  loadLooks();
 }
 /** Portrait looks for voicing. A missing or bad file only means every portrait uses the default look. */
 static void loadLooks(){
  lookOf.clear();
  try{JSONObject p=Global.getSettings().loadJSON(LOOKS,MOD).getJSONObject("portraits");for(Iterator<?> it=p.keys();it.hasNext();){String k=(String)it.next();lookOf.put(k,p.getString(k));}}
  catch(Throwable t){lookOf.clear();try{Global.getLogger(AiChatter.class).warn("AI portrait looks not loaded: "+t);}catch(Throwable ignored){}}
 }
 static float clampPitch(float f){return Math.max(PITCH_MIN,Math.min(PITCH_MAX,f));}
 /** The look a portrait is voiced in. */
 public static String lookFor(String portrait){String l=portrait==null?null:lookOf.get(portrait);return l==null?DEFAULT_LOOK:l;}
 /** Pitch (and speed) of a core type's voice: lower for weaker tiers, higher for stronger ones. */
 public static float pitchFor(String coreType){Float f=coreType==null?null:tierPitch.get(coreType);return f==null?defaultPitch:f;}
 /** The voice-pack Line ID of a line, such as {@code ai_female.reckless.engage.0}, or null for a line not in the data. */
 public static String voiceId(String look,String voice,String line){
  String id=quirkIds.get(line);if(id==null)id=setIds.get(voice+"\n"+line);
  return id==null?null:"ai_"+(look==null?DEFAULT_LOOK:look)+"."+id;
 }

 // ---- voices and traits --------------------------------------------------------------------------------
 /** The line set a personality speaks from: its temperament's, on any core type; the neutral set when the temperament is unknown. */
 public static String voiceFor(String coreType,String temperament){
  String v=temperament==null?null:temperamentVoices.get(AiVariety.normalise(temperament));
  return v==null?neutralVoice:v;
 }
 public static Trait trait(String id){return traits.get(id);}
 /** Number of flavour traits every personality has. */
 public static final int TRAITS_EACH=2;
 /** Picks distinct traits for a personality, deterministic for its id so the same personality always gets the same ones. */
 public static List<String> pickTraits(String personId){
  List<String> ids=new ArrayList<String>(traits.keySet());List<String> out=new ArrayList<String>();if(ids.isEmpty())return out;
  Random random=new Random(("traits:"+personId).hashCode()*7919L+13);Collections.shuffle(ids,random);
  for(int i=0;i<ids.size()&&i<TRAITS_EACH;i++)out.add(ids.get(i));return out;
 }
 /** "Dry humour, Wistful" for display; empty when the personality has none. */
 public static String traitNames(List<String> ids){
  StringBuilder sb=new StringBuilder();if(ids!=null)for(String id:ids){Trait t=traits.get(id);if(t==null)continue;if(sb.length()>0)sb.append(", ");sb.append(t.name);}
  return sb.toString();
 }
 /** One short line per trait, for the personality card. */
 public static List<String> traitLines(List<String> ids){
  List<String> out=new ArrayList<String>();if(ids!=null)for(String id:ids){Trait t=traits.get(id);if(t!=null)out.add(t.name+": "+t.text);}return out;
 }

 // ---- throttling and line choice (pure) -------------------------------------------------------------------------
 /** What each setting allows. {@code quirkChance} is how often a quirk line replaces a bank line when the personality has one. */
 public static final class Limits{
  public final float perPersonality,overall;public final int perBattle;public final float quirkChance;
  Limits(float perPersonality,float overall,int perBattle,float quirkChance){this.perPersonality=perPersonality;this.overall=overall;this.perBattle=perBattle;this.quirkChance=quirkChance;}
  public static Limits of(int mode){return mode==SPARSE?new Limits(40f,10f,6,.35f):new Limits(25f,6f,12,.35f);}
 }
 /** One battle's chatter bookkeeping. */
 public static final class Brain{
  final Limits limits;final Random random;float lastAny=-1e9f;int said;
  final Map<String,Float> lastBy=new HashMap<String,Float>();
  final Map<String,Set<String>> used=new HashMap<String,Set<String>>();
  public Brain(Limits limits,Random random){this.limits=limits;this.random=random;}
  public int said(){return said;}
  /**
   * Returns the line a personality says for a trigger now, or null if the limits forbid it or it has nothing unused to say.
   * The caller must only ask for triggers that actually happened.
   */
  public String say(float now,String personId,String voice,String trigger,List<String> traitIds){
   // Damaged, overloaded and last-words lines are status lines: the voice layer ranks them per speaker, so the chatter spacing does not hold them back. A last line also ignores the per-battle cap.
   boolean status=STATUS.contains(trigger);
   if(said>=limits.perBattle&&!"death".equals(trigger))return null;
   if(!status&&now-lastAny<limits.overall)return null;
   Float last=lastBy.get(personId);if(!status&&last!=null&&now-last<limits.perPersonality)return null;
   List<String> bank=voices.containsKey(voice)?voices.get(voice).get(trigger):null;if(bank==null)return null;
   Set<String> done=used.get(personId);if(done==null){done=new HashSet<String>();used.put(personId,done);}
   List<String> quirks=new ArrayList<String>();if(traitIds!=null)for(String id:traitIds){Trait t=traits.get(id);if(t!=null&&t.quirks.get(trigger)!=null)for(String q:t.quirks.get(trigger))if(!done.contains(q))quirks.add(q);}
   List<String> fresh=new ArrayList<String>();for(String line:bank)if(!done.contains(line))fresh.add(line);
   String line=null;
   if(!quirks.isEmpty()&&(fresh.isEmpty()||random.nextFloat()<limits.quirkChance))line=quirks.get(random.nextInt(quirks.size()));
   else if(!fresh.isEmpty())line=fresh.get(random.nextInt(fresh.size()));
   if(line==null)return null;
   done.add(line);lastAny=now;lastBy.put(personId,now);said++;return line;
  }
 }

 // ---- combat ------------------------------------------------------------------------------------------------
 /** Facts about one ship that triggers need, read by the plugin so trigger logic stays testable. */
 static final class Seen{boolean engaged,hurt50,hurt25,overloaded,retreating,died;AiPersonality.Person person;}

 /** Starts chatter for this battle if it is switched on. Called when ships are created; safe to call many times. */
 public static void ensure(){
  CombatEngineAPI engine=Global.getCombatEngine();if(engine==null||engine.getCustomData()==null||engine.getCustomData().containsKey(KEY))return;
  int m;try{m=modeSetting.get();}catch(Throwable t){m=OFF;}
  mode=m;if(m<=OFF||voices.isEmpty()||!AiVariety.master)return;
  Plugin plugin=new Plugin(Limits.of(m));engine.getCustomData().put(KEY,plugin);engine.addPlugin(plugin);
 }

 /** The roster personality on this ship's captain when it is on the player's side, or null. */
 static AiPersonality.Person speaker(ShipAPI ship){
  if(ship==null||ship.isFighter()||ship.isShuttlePod()||ship.isHulk()||ship.getOwner()!=0)return null;
  FleetMemberAPI member=ship.getFleetMember();if(member==null)return null;
  return AiPersonality.on(member);
 }

 public static class Plugin extends BaseEveryFrameCombatPlugin{
  final Brain brain;float clock;final Map<ShipAPI,Seen> seen=new HashMap<ShipAPI,Seen>();final Set<ShipAPI> counted=new HashSet<ShipAPI>();boolean fought,won;
  Plugin(Limits limits){brain=new Brain(limits,new Random());}
  public void advance(float amount,List<InputEventAPI> events){
 try{
   CombatEngineAPI engine=Global.getCombatEngine();if(engine==null||engine.isPaused()||engine.isInFastTimeAdvance())return;
   clock+=amount;scan(engine,clock);
  
 }catch(Throwable lhFail){Safe.fail("AiChatter.advance:149",lhFail);}
}
  /** One frame of trigger detection. Package-visible so tests can drive it with fake ships. */
  void scan(CombatEngineAPI engine,float now){
   int foes=0;List<ShipAPI> mine=new ArrayList<ShipAPI>();
   for(ShipAPI ship:engine.getShips()){
    if(ship.isFighter()||ship.isShuttlePod())continue;
    if(ship.getOwner()!=0&&!ship.isHulk()&&ship.isAlive())foes++;
    if(speaker(ship)!=null)mine.add(ship);
   }
   if(foes>0)fought=true;
   // A speaking ship that is now a wreck gets one last, cut-off line. Retreated ships are not wrecks and stay quiet.
   for(Map.Entry<ShipAPI,Seen> e:new ArrayList<Map.Entry<ShipAPI,Seen>>(seen.entrySet())){
    ShipAPI gone=e.getKey();Seen was=e.getValue();
    if(was.died||was.person==null||!gone.isHulk()||gone.getOwner()!=0)continue;
    was.died=true;say(gone,was.person,"death",now);
   }
   for(ShipAPI ship:mine){
    AiPersonality.Person p=speaker(ship);if(p==null)continue;Seen s=seen.get(ship);if(s==null){s=new Seen();seen.put(ship,s);}s.person=p;
    if(!s.engaged&&foes>0&&now>2f&&now<40f){if(say(ship,p,"engage",now))s.engaged=true;}
    float hp=ship.getHullLevel();
    if(!s.hurt50&&hp<.5f){s.hurt50=true;say(ship,p,"damage",now);}
    if(!s.hurt25&&hp<.25f){s.hurt25=true;say(ship,p,"damage",now,"low",null);}
    boolean ov=ship.getFluxTracker()!=null&&ship.getFluxTracker().isOverloaded();if(ov&&!s.overloaded)say(ship,p,"overload",now);s.overloaded=ov;
    boolean out=ship.isRetreating()||ship.isDirectRetreat();if(out&&!s.retreating)say(ship,p,"retreat",now);s.retreating=out;
   }
   // Kills and losses: hulks near any of our speaking ships.
   if(!mine.isEmpty())for(ShipAPI hulk:engine.getShips()){
    if(!hulk.isHulk()||hulk.isFighter()||hulk.isShuttlePod()||counted.contains(hulk))continue;counted.add(hulk);
    ShipAPI near=nearest(mine,hulk);if(near==null)continue;AiPersonality.Person p=speaker(near);if(p==null)continue;
    if(hulk.getOwner()==0){say(near,p,"ally_lost",now);}
    else if(hulk.getHullSize()==HullSize.CRUISER||hulk.getHullSize()==HullSize.CAPITAL_SHIP)say(near,p,"big_kill",now,null,hulk);
   }
   if(fought&&foes==0&&!won&&!mine.isEmpty()&&now>30f){for(ShipAPI first:mine){AiPersonality.Person p=speaker(first);if(p!=null&&say(first,p,"victory",now)){won=true;break;}}}
  }
  static ShipAPI nearest(List<ShipAPI> mine,ShipAPI hulk){
   ShipAPI best=null;float bestD=2500f*2500f;
   for(ShipAPI s:mine){if(s==hulk||s.getLocation()==null||hulk.getLocation()==null)continue;float dx=s.getLocation().x-hulk.getLocation().x,dy=s.getLocation().y-hulk.getLocation().y,d=dx*dx+dy*dy;if(d<bestD){bestD=d;best=s;}}
   return best;
  }
  boolean say(ShipAPI ship,AiPersonality.Person p,String trigger,float now){return say(ship,p,trigger,now,null,null);}
  /** {@code event}: the voice event when it is not the trigger's usual one; {@code wreck}: the ship this line reacts to, so only one speaker (captain or personality) is voiced for it. */
  boolean say(ShipAPI ship,AiPersonality.Person p,String trigger,float now,String event,ShipAPI wreck){
   String voice=voiceFor(p.coreType,p.temperament);
   String line=brain.say(now,p.id,voice,trigger,AiPersonality.traitsOf(p));
   if(line==null)return false;
   show(ship,p,line);
   voice(ship,p,voice,trigger,line,event,wreck);return true;
  }
 }

 /** Replaceable in tests. */
 static java.util.function.Consumer<String[]> sink=new java.util.function.Consumer<String[]>(){public void accept(String[] nameAndLine){}};
 /** Hands the line to the voice pack, if one is listening: in the portrait's look, pitched by core tier. */
 static void voice(ShipAPI ship,AiPersonality.Person p,String voice,String trigger,String line){voice(ship,p,voice,trigger,line,null,null);}
 static void voice(ShipAPI ship,AiPersonality.Person p,String voice,String trigger,String line,String eventOverride,ShipAPI wreck){
  try{
   String who=p.name+" on "+(ship==null?"?":ship.getName())+" ("+trigger+")";
   if(!legendaryhulls.VoiceApi.listening()){legendaryhulls.VoiceApi.debug("AI line shown but not voiced: "+who+": the voice pack is not listening (not installed, or its playback failed to start).");return;}
   String look=lookFor(p.portrait),id=voiceId(look,voice,line),event=eventOverride!=null?eventOverride:EVENT_OF.get(trigger);
   if(id==null){legendaryhulls.VoiceApi.debug("AI line shown but not voiced: "+who+": no voice-pack id for the line \""+line+"\" (voice "+voice+", look "+look+").");return;}
   if(event==null){legendaryhulls.VoiceApi.debug("AI line shown but not voiced: "+who+": trigger has no voice event.");return;}
   legendaryhulls.VoiceApi.debug("AI line sent to the voice pack: "+who+" -> "+id);
   legendaryhulls.VoiceApi.aiChatter(ship,id,event,line,pitchFor(p.coreType),wreck==null||legendaryhulls.VoiceApi.claimWreck(wreck,id));
  }catch(Throwable failure){try{legendaryhulls.VoiceApi.debug("AI line shown but not voiced: "+failure);}catch(Throwable ignored){}}
 }
 static void show(ShipAPI ship,AiPersonality.Person p,String line){
  try{sink.accept(new String[]{p.name,line});}catch(RuntimeException ignored){}
  try{Global.getCombatEngine().getCombatUI().addMessage(1,ship,new Color(190,215,255),p.name+": ",Color.WHITE,line);}catch(Throwable ignored){}
 }
}
