package legendaryhulls;
import java.util.*;
import com.fs.starfarer.api.Global;
import kete.fo.Safe;
import org.json.JSONObject;
import com.fs.starfarer.api.SoundAPI;
/**
 * Plays the CCC Voice Pack's recordings for combat chatter. Does nothing unless that mod is enabled and has a
 * sound registered for the line. Lines are played without a position, so they are heard wherever the camera is,
 * and only for the player's side: enemy captains stay text only. A {@link VoiceChannel} keeps captains from talking
 * over each other.
 */
public final class VoicePlayback implements VoiceApi.Listener {
 public static final String PACK="ccc_voice_pack",SOUNDS="data/config/sounds.json",LENGTHS="data/config/ccc_voice_lengths.json",ENABLED="kete_voice_enabled",VOLUME="kete_voice_volume";
 private static volatile Set<String> known=Collections.emptySet();
 private static volatile Map<String,Float> lengths=Collections.emptyMap();
 private static boolean installed;
 /** Ordinary lines play a little under the volume setting so a low-hull warning can stand out at the full setting. */
 static final float NORMAL_GAIN=0.85f;
 private static VoiceChannel channel;private static Object channelEngine;
 /** Registers the listener once. Safe to call when the voice pack is absent. */
 public static void install(){
  if(installed)return;
  try{
   if(!Global.getSettings().getModManager().isModEnabled(PACK))return;
   JSONObject sounds=Global.getSettings().loadJSON(SOUNDS,PACK);
   Set<String> ids=new HashSet<String>();
   Iterator<?> keys=sounds.keys();while(keys.hasNext())ids.add(String.valueOf(keys.next()));
   known=Collections.unmodifiableSet(ids);
   lengths=loadLengths();
   VoiceApi.register(new VoicePlayback());
   installed=true;
   Global.getLogger(VoicePlayback.class).info("Voice pack found: "+ids.size()+" recorded lines.");
  }catch(Throwable t){try{Global.getLogger(VoicePlayback.class).warn("Voice playback not installed: "+t);}catch(Throwable ignored){}}
 }
 /** Clip lengths in seconds, written by the pack's build_sounds.py. Missing or unreadable means lengths are unknown, and a clip counts as busy until it stops. */
 private static Map<String,Float> loadLengths(){
  Map<String,Float> out=new HashMap<String,Float>();
  try{
   JSONObject j=Global.getSettings().loadJSON(LENGTHS,PACK);
   Iterator<?> keys=j.keys();while(keys.hasNext()){String k=String.valueOf(keys.next());out.put(k,(float)j.getDouble(k));}
  }catch(Throwable t){out.clear();}
  return out;
 }
 private static float now(){return System.nanoTime()/1e9f;}
 /** The channel for the battle in progress; a new battle starts with a clean one. */
 private static VoiceChannel channel(){
  Object engine=Global.getCombatEngine();
  if(channel==null||engine!=channelEngine){
   if(channel!=null)channel.clear();
   channelEngine=engine;
   // Waiting deployment and victory lines are released by tick(). Captain chatter calls it, but a battle with only AI personalities
   // on the player's side has no captain chatter, so the channel gets its own every-frame plugin (paused or not).
   if(engine instanceof com.fs.starfarer.api.combat.CombatEngineAPI)try{((com.fs.starfarer.api.combat.CombatEngineAPI)engine).addPlugin(new Ticker());}catch(RuntimeException ignored){}
   channel=new VoiceChannel(new VoiceChannel.Out(){public VoiceChannel.Handle play(String sound,boolean loud){return play(sound,loud,1f);}
    public VoiceChannel.Handle play(String sound,boolean loud,float pitch){
    final SoundAPI s=Global.getSoundPlayer().playUISound(sound,pitch,volume()*(loud?1f:NORMAL_GAIN));
    if(s==null){debug("Voice line not played: "+sound+": the game could not play that sound id.");return null;}
    return new VoiceChannel.Handle(){public boolean isPlaying(){return s.isPlaying();}public void stop(){s.stop();}};
   }},lengths);
   channel.onDrop(new VoiceChannel.Drop(){public void dropped(String sound,String event,String reason){debug("Voice line not played: "+sound+" ("+event+"): "+reason+".");}});
  }
  return channel;
 }
 /** Keeps the speaking channel moving for the battle in progress, whoever is talking. */
 static final class Ticker extends com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin{
  @Override public void advance(float amount,List<com.fs.starfarer.api.input.InputEventAPI> events){try{tick();}catch(Throwable failure){Safe.fail("VoicePlayback.Ticker",failure);}}
 }
 /** Called every combat frame: lets a waiting deployment or victory line speak once the channel is free. */
 public static void tick(){if(installed&&channel!=null&&Global.getCombatEngine()==channelEngine)channel.advance(now());}
 /** The sound id for a pack line: its Line ID with the dots turned into underscores. */
 public static String soundId(String lineId){return "ccc_voice_"+lineId.replace('.','_');}
 /** True if the voice pack is installed and has a recording for this chatter Line ID. */
 static boolean recorded(String lineId){return installed&&lineId!=null&&known.contains(soundId(lineId));}
 /** The sound to play for this line, or null: only chatter on the player's side, only when enabled and recorded. */
 static String choose(VoiceApi.Line line,Set<String> recorded,boolean enabled){
  if(!enabled||line==null||line.id==null||!VoiceApi.CHATTER.equals(line.kind)||line.owner()!=0||!line.primary)return null;
  String id=soundId(line.id);
  return recorded.contains(id)?id:null;
 }
 static boolean enabled(){try{Boolean b=lunalib.lunaSettings.LunaSettings.getBoolean(LegendSettings.MOD,ENABLED);return b==null||b;}catch(Throwable t){return true;}}
 static float volume(){try{Integer v=lunalib.lunaSettings.LunaSettings.getInt(LegendSettings.MOD,VOLUME);return v==null?1f:Math.max(0,Math.min(100,v))/100f;}catch(Throwable t){return 1f;}}
 /** Debug mode only: says in the log why a line was not voiced. */
 static void debug(String message){try{if(LegendSettings.debugMode())Global.getLogger(VoicePlayback.class).info(message);}catch(RuntimeException|LinkageError ignored){}}
 public void onLine(VoiceApi.Line line){
  String sound=choose(line,known,enabled());
  if(sound==null){
   if(line!=null&&line.id!=null&&VoiceApi.CHATTER.equals(line.kind)&&line.owner()==0&&line.primary&&enabled())debug("Voice line not played: "+soundId(line.id)+" ("+line.event+"): no recording in the voice pack.");
   return;
  }
  if(volume()<=0f||Global.getCombatEngine()==null){debug("Voice line not played: "+sound+": voice volume is 0 or no battle is running.");return;}
  channel().request(sound,line.event,now(),line.pitch,line.ship);
 }
}
