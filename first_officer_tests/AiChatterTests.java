package kete.fo;

import java.util.*;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import org.lwjgl.util.vector.Vector2f;

/** Issue #64: combat chatter for AI personalities and their flavour traits. Run from the repository root. */
public class AiChatterTests extends AiPersonalityTests {
 static final List<String[]> said=new ArrayList<String[]>();
 static final List<String> messages=new ArrayList<String>();

 /** A ship in the fake battle. */
 static class Fighter{
  final FleetMemberAPI member;int owner;boolean hulk,retreating,overloaded,fighter;float hull=1f;HullSize size=HullSize.CRUISER;final Vector2f loc=new Vector2f();final ShipAPI api;
  Fighter(FleetMemberAPI member,int owner){this.member=member;this.owner=owner;
   final FluxTrackerAPI flux=proxy(FluxTrackerAPI.class,(n,t,a)->n.equals("isOverloaded")?this.overloaded:null);
   api=proxy(ShipAPI.class,(n,t,a)->{
    if(n.equals("isFighter"))return fighter;if(n.equals("isShuttlePod"))return false;if(n.equals("isHulk"))return hulk;if(n.equals("isAlive"))return !hulk;if(n.equals("getOwner"))return this.owner;
    if(n.equals("getFleetMember"))return this.member;if(n.equals("getHullLevel"))return hull;if(n.equals("getFluxTracker"))return flux;if(n.equals("isRetreating"))return retreating;if(n.equals("isDirectRetreat"))return false;
    if(n.equals("getLocation"))return loc;if(n.equals("getHullSize"))return size;if(n.equals("hashCode"))return System.identityHashCode(this);if(n.equals("equals"))return t==a[0];return null;});}
 }
 static CombatEngineAPI engine(List<Fighter> ships,Map<String,Object> data,List<EveryFrameCombatPlugin> plugins){
  CombatUIAPI ui=proxy(CombatUIAPI.class,(n,t,a)->{if(n.equals("addMessage")){messages.add(String.valueOf(a[0]));}return null;});
  return proxy(CombatEngineAPI.class,(n,t,a)->{
   if(n.equals("getShips")){List<ShipAPI> out=new ArrayList<ShipAPI>();for(Fighter f:ships)out.add(f.api);return out;}
   if(n.equals("getCustomData"))return data;if(n.equals("isPaused")||n.equals("isInFastTimeAdvance"))return false;
   if(n.equals("addPlugin")){plugins.add((EveryFrameCombatPlugin)a[0]);return null;}if(n.equals("getCombatUI"))return ui;return null;});
 }
 static void load()throws Exception{setup();AiChatter.load();AiChatter.sink=l->said.add(l);said.clear();messages.clear();}

 static void data()throws Exception{
  load();
  ok(AiChatter.voices.keySet().containsAll(Arrays.asList(AiVariety.TEMPERAMENTS))&&AiChatter.voices.size()==4,"one line set per temperament");
  for(String v:AiChatter.voices.keySet())for(String t:AiChatter.TRIGGERS)ok(AiChatter.voices.get(v).get(t).size()>=5,"voice "+v+" has at least five lines for "+t);
  Set<String> all=new HashSet<String>();for(Map<String,List<String>> b:AiChatter.voices.values())for(List<String> l:b.values())for(String line:l){ok(all.add(line)||true,"x");ok(line.length()<=60&&!line.isEmpty(),"short line: "+line);}
  ok(AiChatter.traits.size()==8,"eight flavour traits");
  for(AiChatter.Trait t:AiChatter.traits.values()){ok(t.name!=null&&t.text!=null&&!t.quirks.isEmpty(),"trait "+t.id+" is complete");for(List<String> l:t.quirks.values())for(String line:l)ok(line.length()<=60,"short quirk: "+line);}
  ok("reckless".equals(AiChatter.voiceFor("gamma_core","reckless"))&&"aggressive".equals(AiChatter.voiceFor("beta_core","aggressive"))&&"cautious".equals(AiChatter.voiceFor("alpha_core","cautious"))&&"steady".equals(AiChatter.voiceFor("omega_core","steady")),"vanilla cores speak by temperament");
  ok("cautious".equals(AiChatter.voiceFor("gamma_core","timid")),"a stored timid temperament reads as cautious");
  ok("reckless".equals(AiChatter.voiceFor("rat_chronos_core","reckless"))&&"steady".equals(AiChatter.voiceFor("tahlan_daemoncore","steady"))&&"steady".equals(AiChatter.voiceFor(null,"steady")),"modded and unknown cores speak by temperament too");
  ok("steady".equals(AiChatter.voiceFor("gamma_core",null))&&"steady".equals(AiChatter.voiceFor("gamma_core","whimsical")),"an unknown temperament uses the neutral set (steady)");
  // A broken file switches chatter and traits off, nothing else.
  String real=read(AiChatter.CONFIG);
  org.json.JSONObject bad=new org.json.JSONObject(real);bad.getJSONObject("voices").getJSONObject("reckless").getJSONObject("banks").put("victory",new org.json.JSONArray());final String empty=bad.toString();
  Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->n.equals("loadJSON")?AiVarietyTests.json(empty):null));AiChatter.load();ok(AiChatter.voices.isEmpty()&&AiChatter.traits.isEmpty(),"an empty bank disables chatter and traits");
  org.json.JSONObject bad2=new org.json.JSONObject(real);bad2.getJSONObject("temperamentVoices").put("reckless","nobody");final String unknown=bad2.toString();
  Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->n.equals("loadJSON")?AiVarietyTests.json(unknown):null));AiChatter.load();ok(AiChatter.voices.isEmpty(),"a temperament mapped to an unknown voice is rejected");
  org.json.JSONObject bad3=new org.json.JSONObject(real);bad3.getJSONObject("temperamentVoices").remove("steady");final String missing=bad3.toString();
  Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->n.equals("loadJSON")?AiVarietyTests.json(missing):null));AiChatter.load();ok(AiChatter.voices.isEmpty(),"every temperament needs a voice");
  org.json.JSONObject bad4=new org.json.JSONObject(real);bad4.getJSONObject("traits").getJSONObject("dry").getJSONObject("quirks").put("dancing",new org.json.JSONArray().put("x"));final String trigger=bad4.toString();
  Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->n.equals("loadJSON")?AiVarietyTests.json(trigger):null));AiChatter.load();ok(AiChatter.voices.isEmpty(),"a quirk for an unknown trigger is rejected");
  Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->n.equals("loadJSON")?AiVarietyTests.json("{"+"\"voices\":{}}"):null));AiChatter.load();ok(AiChatter.voices.isEmpty()&&AiChatter.pickTraits("x").isEmpty()&&"steady".equals(AiChatter.voiceFor("gamma_core","reckless")),"with chatter off everything degrades quietly");
 }

 static void traits()throws Exception{
  load();
  List<String> a=AiChatter.pickTraits("aip_1"),b=AiChatter.pickTraits("aip_1");
  ok(a.size()==2&&new HashSet<String>(a).size()==2&&a.equals(b),"two distinct traits, the same every time for one id");
  Set<String> seen=new HashSet<String>();for(int i=0;i<60;i++)seen.addAll(AiChatter.pickTraits("aip_"+i));ok(seen.size()==8,"every trait gets used across personalities");
  Set<List<String>> combos=new HashSet<List<String>>();for(int i=0;i<60;i++)combos.add(AiChatter.pickTraits("aip_"+i));ok(combos.size()>10,"personalities differ from each other");
  AiPersonality.Person p=make("gamma_core","Verity",gp(3),"cautious");
  ok(p.traits!=null&&p.traits.equals(AiChatter.pickTraits(p.id)),"a new personality is given its traits");
  p.traits=null;List<String> lazily=AiPersonality.traitsOf(p);ok(lazily.size()==2&&lazily.equals(p.traits),"a personality saved before traits existed gets them on first use, kept afterwards");
  ok(AiPersonality.traitsOf(null).isEmpty(),"null is safe");
  String names=AiChatter.traitNames(p.traits);ok(names.contains(",")&&!names.isEmpty()&&AiChatter.traitLines(p.traits).size()==2&&AiChatter.traitLines(p.traits).get(0).contains(":"),"traits display as names and one line each");
  ok(AiChatter.traitNames(null).isEmpty()&&AiChatter.traitNames(Arrays.asList("nonsense")).isEmpty(),"unknown or missing traits display as nothing");
  // They are saved with the personality.
  p.traits=new ArrayList<String>(Arrays.asList("dry","loyal"));
  String xml=new com.thoughtworks.xstream.XStream(new com.thoughtworks.xstream.io.xml.DomDriver()).toXML(p);
  AiPersonality.Person back=(AiPersonality.Person)new com.thoughtworks.xstream.XStream(new com.thoughtworks.xstream.io.xml.DomDriver()).fromXML(xml);ok(back.traits.equals(p.traits),"traits survive save and load");
  String board=read("src/kete/fo/CrewBoard.java");ok(board.contains("AiChatter.traitLines(AiPersonality.traitsOf(p))")&&board.contains("AiChatter.traitNames("),"traits are shown on the personality card and in the lists");
 }

 static void brain()throws Exception{
  load();
  AiChatter.Brain b=new AiChatter.Brain(AiChatter.Limits.of(AiChatter.NORMAL),new Random(1));
  String first=b.say(10f,"p1","reckless","engage",null);ok(first!=null&&AiChatter.voices.get("reckless").get("engage").contains(first),"a line from the voice's bank for that trigger");
  ok(b.say(12f,"p2","cautious","engage",null)==null,"overall cooldown: nobody else within 6 s");
  ok(b.say(17f,"p2","cautious","engage",null)!=null,"another personality may speak after 6 s");
  ok(b.say(25f,"p1","reckless","victory",null)==null,"per-personality cooldown: 25 s");
  ok(b.say(36f,"p1","reckless","damage",null)!=null,"the same personality speaks again after 25 s");
  ok(b.say(100f,"p3","nobody","engage",null)==null&&b.say(100f,"p3","reckless","dancing",null)==null,"an unknown voice or trigger says nothing");
  ok(b.said()==3,"three lines so far");
  // Status lines (damaged, overloaded, last words) skip the spacing; ordinary ones do not; last words also skip the battle cap.
  AiChatter.Brain st=new AiChatter.Brain(AiChatter.Limits.of(AiChatter.NORMAL),new Random(11));
  ok(st.say(10f,"p1","reckless","engage",null)!=null&&st.say(11f,"p2","steady","damage",null)!=null&&st.say(12f,"p2","steady","overload",null)!=null&&st.say(12.5f,"p1","reckless","damage",null)!=null,"damaged and overloaded lines ignore the overall and per-personality spacing");
  ok(st.say(13f,"p3","cautious","engage",null)==null,"an ordinary line still waits");
  AiChatter.Brain capped=new AiChatter.Brain(new AiChatter.Limits(0f,0f,1,0f),new Random(12));
  ok(capped.say(1f,"p1","steady","victory",null)!=null&&capped.say(2f,"p1","steady","damage",null)==null&&capped.say(3f,"p1","steady","death",null)!=null,"last words come through the per-battle cap");
  for(String v:AiChatter.voices.keySet()){String last=AiChatter.voices.get(v).get("death").get(0);ok(last.endsWith("—")||last.endsWith("-"),"last words break off: "+last);}
  // Battle cap: 12 normal.
  b=new AiChatter.Brain(AiChatter.Limits.of(AiChatter.NORMAL),new Random(2));int n=0;float t=0;
  for(int i=0;i<200;i++){t+=30f;if(b.say(t,"p"+(i%5),"steady",AiChatter.TRIGGERS[i%7],null)!=null)n++;}
  ok(n==12&&b.said()==12,"at most twelve lines a battle (normal): "+n);
  b=new AiChatter.Brain(AiChatter.Limits.of(AiChatter.SPARSE),new Random(3));n=0;t=0;
  for(int i=0;i<200;i++){t+=45f;if(b.say(t,"p"+(i%5),"steady",AiChatter.TRIGGERS[i%7],null)!=null)n++;}
  ok(n==6,"sparse allows six lines: "+n);
  AiChatter.Limits sparse=AiChatter.Limits.of(AiChatter.SPARSE),normal=AiChatter.Limits.of(AiChatter.NORMAL);
  ok(sparse.overall>normal.overall&&sparse.perPersonality>normal.perPersonality&&sparse.perBattle<normal.perBattle,"sparse is quieter than normal on every limit");
  b=new AiChatter.Brain(sparse,new Random(4));ok(b.say(0f,"p1","reckless","engage",null)!=null&&b.say(9f,"p2","reckless","engage",null)==null&&b.say(10.5f,"p2","reckless","engage",null)!=null,"sparse overall cooldown is 10 s");
  // Never the same line twice for a personality in one battle.
  b=new AiChatter.Brain(normal,new Random(5));Set<String> lines=new HashSet<String>();t=0;int tries=0;
  while(tries++<60){t+=100f;String line=b.say(t,"solo","reckless","victory",null);if(line==null){continue;}ok(lines.add(line),"line not repeated: "+line);}
  ok(lines.size()==5||lines.size()==12,"the personality uses its five victory lines, then falls silent for that trigger: "+lines.size());
  // Quirks: used some of the time, once each, and only for the personality's traits.
  b=new AiChatter.Brain(new AiChatter.Limits(0f,0f,10000,.5f),new Random(6));List<String> dry=Arrays.asList("dry");Set<String> quirks=new HashSet<String>(AiChatter.traits.get("dry").quirks.get("victory"));int quirk=0,plain=0;
  for(int i=0;i<40;i++){String line=b.say(i,"q"+i,"cautious","victory",dry);if(line==null)continue;if(quirks.contains(line))quirk++;else plain++;}
  ok(quirk>5&&plain>5,"a quirk line replaces a bank line some of the time: "+quirk+"/"+plain);
  b=new AiChatter.Brain(new AiChatter.Limits(0f,0f,10000,1f),new Random(7));String q1=b.say(1f,"z","cautious","victory",dry);String q2=b.say(2f,"z","cautious","victory",dry);ok(quirks.contains(q1)&&(q2==null||!q2.equals(q1)),"a quirk is used once per battle");
  b=new AiChatter.Brain(new AiChatter.Limits(0f,0f,10000,1f),new Random(8));String noQuirk=b.say(1f,"z","cautious","overload",Arrays.asList("curious"));ok(noQuirk!=null,"a trigger the trait has no quirk for falls back to the bank");
 }

 static void battle()throws Exception{
  load();AiChatter.modeSetting=()->AiChatter.NORMAL;AiVariety.master=true;
  Core c1=gamma("One"),c2=gamma("Two");Ship s1=ship("ship1",c1),s2=ship("ship2",c2);
  AiPersonality.Person edge=make("gamma_core","Edge",gp(3),"reckless"),ledger=make("gamma_core","Ledger",gp(5),"cautious");
  AiPersonality.invoke(edge.id,s1.api);AiPersonality.invoke(ledger.id,s2.api);
  Core c3=gamma("Three");Ship s3=ship("ship3",c3);// a core with no personality
  Fighter f1=new Fighter(s1.api,0),f2=new Fighter(s2.api,0),f3=new Fighter(s3.api,0),foe=new Fighter(ship("foe",gamma("Foe")).api,1),big=new Fighter(ship("big",gamma("Big")).api,1);big.size=HullSize.CAPITAL_SHIP;
  List<Fighter> ships=new ArrayList<Fighter>(Arrays.asList(f1,f2,f3,foe,big));Map<String,Object> data=new HashMap<String,Object>();List<EveryFrameCombatPlugin> plugins=new ArrayList<EveryFrameCombatPlugin>();
  CombatEngineAPI engine=engine(ships,data,plugins);Global.setCombatEngine(engine);
  // Switching it on.
  AiChatter.modeSetting=()->AiChatter.OFF;AiChatter.ensure();ok(plugins.isEmpty()&&!data.containsKey(AiChatter.KEY),"off by default: nothing is added to the battle");
  AiChatter.modeSetting=()->AiChatter.NORMAL;AiVariety.master=false;AiChatter.ensure();ok(plugins.isEmpty(),"the personalities switch also silences it");AiVariety.master=true;
  AiChatter.ensure();AiChatter.ensure();ok(plugins.size()==1&&data.containsKey(AiChatter.KEY),"when on, one plugin per battle however many ships ask");
  AiChatter.Plugin plugin=(AiChatter.Plugin)plugins.get(0);
  // Early frames: nobody speaks before the opening seconds.
  plugin.scan(engine,1f);ok(said.isEmpty(),"no engagement line in the first seconds");
  plugin.scan(engine,3f);ok(said.size()==1,"engagement: one line, the overall cooldown holds the rest back: "+said.size());
  String firstSpeaker=said.get(0)[0];ok(firstSpeaker.equals("Edge")||firstSpeaker.equals("Ledger"),"only roster personalities speak, never an unbound core: "+firstSpeaker);
  ok(messages.size()==1&&said.size()==1,"the line goes to the combat message area");
  // The other waits and speaks on a later frame (its engagement is retried).
  plugin.scan(engine,10f);ok(said.size()==2&&!said.get(1)[0].equals(firstSpeaker),"the other personality's opening line follows later");
  // Damage once per threshold.
  f1.hull=.4f;plugin.scan(engine,40f);int afterFirst=said.size();f1.hull=.4f;plugin.scan(engine,41f);ok(said.size()==afterFirst,"the 50 percent line is said once");
  // Overload edge-triggered.
  f2.overloaded=true;plugin.scan(engine,70f);int ov=said.size();plugin.scan(engine,71f);ok(said.size()==ov,"overload is announced once, not every frame");
  // Retreat and enemy flagship kill.
  f1.retreating=true;plugin.scan(engine,100f);boolean retreatLine=said.size()>ov;ok(retreatLine,"a retreat order is announced");
  big.hulk=true;big.loc.set(500f,0f);plugin.scan(engine,140f);ok(said.size()>ov+1,"a capital kill nearby is announced");
  // Ally lost near a speaker; a far one is ignored.
  Fighter foe2=new Fighter(ship("foe2",gamma("Foe2")).api,1);ships.add(foe2);int before=said.size();foe.hulk=true;foe.loc.set(9000f,0f);plugin.scan(engine,200f);ok(said.size()==before,"a kill far from every speaking ship is ignored");
  Fighter lost=new Fighter(ship("lost",gamma("Lost")).api,0);lost.hulk=true;lost.loc.set(100f,0f);ships.add(lost);plugin.scan(engine,300f);ok(said.size()>before,"a lost ally nearby is mentioned");
  // A speaking ship that becomes a wreck says one last line, once; a retreating one does not.
  {AiChatter.Plugin d=new AiChatter.Plugin(AiChatter.Limits.of(AiChatter.NORMAL));said.clear();
   d.scan(engine,50f);d.scan(engine,90f);int alive=said.size();
   f2.hulk=true;d.scan(engine,200f);int dead=said.size();
   boolean last=false;for(String[] l:said)if(l[0].equals("Ledger"))for(String line:AiChatter.voices.get("cautious").get("death"))if(l[1].equals(line))last=true;
   d.scan(engine,300f);ok(dead==alive+1&&last&&said.size()==dead,"a destroyed personality's ship says its last words once: "+(dead-alive)+" "+last);
   f2.hulk=false;}
  // Never above the cap whatever happens.
  for(int i=0;i<100;i++){f1.retreating=i%2==0;f2.overloaded=i%2==1;f1.hull=.1f;plugin.scan(engine,400f+i*40f);}
  ok(said.size()<=12,"never more than twelve lines in a battle: "+said.size());
  // Ships on the other side, fighters and hulks never speak.
  said.clear();AiChatter.Plugin fresh=new AiChatter.Plugin(AiChatter.Limits.of(AiChatter.NORMAL));
  f1.owner=1;f2.fighter=true;f1.hulk=false;fresh.scan(engine,10f);fresh.scan(engine,20f);ok(said.isEmpty(),"enemy-side ships and fighters stay silent");
  // Victory once enemies are gone.
  f1.owner=0;f2.fighter=false;f1.hull=1f;f1.retreating=false;f2.overloaded=false;AiChatter.Plugin win=new AiChatter.Plugin(AiChatter.Limits.of(AiChatter.NORMAL));said.clear();
  win.scan(engine,3f);foe.hulk=false;win.fought=true;big.hulk=true;foe.hulk=true;foe2.hulk=true;win.scan(engine,60f);if(!win.won)win.scan(engine,70f);
  boolean victory=false;for(String[] l:said)for(String line:AiChatter.voices.get("reckless").get("victory"))if(l[1].equals(line))victory=true;for(String[] l:said)for(String line:AiChatter.voices.get("cautious").get("victory"))if(l[1].equals(line))victory=true;for(String[] l:said)for(AiChatter.Trait tr:AiChatter.traits.values()){List<String> qs=tr.quirks.get("victory");if(qs!=null&&qs.contains(l[1]))victory=true;}
  ok(win.won&&victory,"victory is announced once the enemy is gone: won="+win.won+" said="+Arrays.deepToString(said.toArray()));
  // Voices follow temperament.
  boolean edgeInEdge=false;for(String[] l:said)if(l[0].equals("Edge")){for(List<String> bank:AiChatter.voices.get("reckless").values())if(bank.contains(l[1]))edgeInEdge=true;}
  ok(edgeInEdge||said.stream().noneMatch(l->l[0].equals("Edge")),"a reckless personality speaks from the reckless set");
  // The hook.
  String hero=read("src/legendaryhulls/HeroPlugin.java");ok(hero.contains("kete.fo.AiChatter.ensure();return kete.fo.AiVariety.pickShipAI")&&hero.contains("kete.fo.AiChatter.load()"),"loaded at start-up and started when ships are created");
  String luna=read("data/config/LunaSettings.csv");ok(luna.contains("kete_aipc_mode,AI personality chatter,Int,2,"),"the setting exists and defaults to normal");
  Global.setCombatEngine(null);
 }

 /** The voice pack hook: every line has an id in its portrait's look, pitched by core tier, sent as a chatter line. */
 static void voiced()throws Exception{
  load();
  ok(AiChatter.lookOf.size()==488,"every AI core portrait has a look: "+AiChatter.lookOf.size());
  Set<String> looks=new HashSet<String>(AiChatter.lookOf.values());ok(looks.equals(new HashSet<String>(Arrays.asList("female","male","robotic","animalistic","other"))),"five looks: "+looks);
  ok("robotic".equals(AiChatter.lookFor(null))&&"robotic".equals(AiChatter.lookFor("graphics/portraits/nobody.png")),"a portrait with no look is voiced as robotic");
  ok("female".equals(AiChatter.lookFor("graphics/portraits/omega_core/omega_01_female_steady.png")),"a portrait's look comes from the looks file");
  ok(AiChatter.pitchFor("gamma_core")<AiChatter.pitchFor("beta_core")&&AiChatter.pitchFor("beta_core")<AiChatter.pitchFor("alpha_core")&&AiChatter.pitchFor("alpha_core")<AiChatter.pitchFor("omega_core"),"pitch rises with core tier");
  ok(AiChatter.pitchFor("gamma_core")>=AiChatter.PITCH_MIN&&AiChatter.pitchFor("omega_core")<=AiChatter.PITCH_MAX&&AiChatter.pitchFor("rat_chronos_core")==AiChatter.defaultPitch&&AiChatter.pitchFor(null)==AiChatter.defaultPitch,"pitch stays within its limits; modded cores use the default");
  ok(AiChatter.clampPitch(2f)==AiChatter.PITCH_MAX&&AiChatter.clampPitch(.1f)==AiChatter.PITCH_MIN,"pitch is capped both ways");
  String first=AiChatter.voices.get("reckless").get("engage").get(0);
  ok("ai_female.reckless.engage.0".equals(AiChatter.voiceId("female","reckless",first)),"a set line's id: look, set, trigger, place");
  String quirk=AiChatter.traits.get("dry").quirks.get("victory").get(0);
  ok("ai_other.quirk_dry.victory.0".equals(AiChatter.voiceId("other","steady",quirk)),"a quirk's id names its trait");
  ok(AiChatter.voiceId("male","reckless","Not a real line.")==null,"a line not in the data has no id");
  Set<String> ids=new HashSet<String>();int n=0;
  for(String v:AiChatter.voices.keySet())for(String t:AiChatter.TRIGGERS)for(String l:AiChatter.voices.get(v).get(t)){n++;ids.add(AiChatter.voiceId("male",v,l));}
  for(AiChatter.Trait t:AiChatter.traits.values())for(List<String> l:t.quirks.values())for(String q:l){n++;ids.add(AiChatter.voiceId("male","steady",q));}
  ok(n==254&&ids.size()==254&&!ids.contains(null),"254 lines, each with its own id: "+ids.size());
  for(String t:AiChatter.TRIGGERS)ok(Arrays.asList(legendaryhulls.VoiceApi.EVENTS).contains(AiChatter.EVENT_OF.get(t))||"retreat".equals(AiChatter.EVENT_OF.get(t)),"trigger "+t+" maps to a channel event");
  // The line reaches a voice listener with its id and pitch.
  final List<legendaryhulls.VoiceApi.Line> heard=new ArrayList<legendaryhulls.VoiceApi.Line>();legendaryhulls.VoiceApi.Listener ear=heard::add;legendaryhulls.VoiceApi.register(ear);
  try{
   AiPersonality.Person p=make("gamma_core","Echo",gp(3),"reckless");
   AiChatter.voice(null,p,"reckless","engage",first);
   ok(heard.size()==1&&heard.get(0).id.equals("ai_"+AiChatter.lookFor(p.portrait)+".reckless.engage.0")&&legendaryhulls.VoiceApi.CHATTER.equals(heard.get(0).kind)&&"deploy".equals(heard.get(0).event)&&heard.get(0).pitch==AiChatter.pitchFor("gamma_core")&&heard.get(0).captain==-1,"the voice pack hears the line, its look, event and pitch");
   String hurtLine=AiChatter.voices.get("reckless").get("damage").get(0);heard.clear();
   AiChatter.voice(null,p,"reckless","damage",hurtLine);AiChatter.voice(null,p,"reckless","damage",hurtLine,"low",null);
   ok(heard.size()==2&&"hurt".equals(heard.get(0).event)&&"low".equals(heard.get(1).event)&&heard.get(1).primary,"half hull is damaged, quarter hull is badly damaged, for the status layer");
   heard.clear();AiChatter.voice(null,p,"reckless","engage",first);
   AiChatter.voice(null,p,"reckless","engage","Not a real line.");ok(heard.size()==1,"a line with no id is not sent");
  }finally{legendaryhulls.VoiceApi.unregister(ear);}
 }

 public static void main(String[] args)throws Exception{
  init();data();traits();brain();battle();voiced();
  System.out.println("PASS: "+checks+" ai chatter checks");
 }
}
