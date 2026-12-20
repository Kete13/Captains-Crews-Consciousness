package legendaryhulls;
import java.util.*;
import com.fs.starfarer.api.Global;
import org.json.JSONObject;
/**
 * Plays the CCC Voice Pack's recordings for combat chatter. Does nothing unless that mod is enabled and has a
 * sound registered for the line. Lines are played without a position, so they are heard wherever the camera is,
 * and only for the player's side: enemy captains stay text only.
 */
public final class VoicePlayback implements VoiceApi.Listener {
 public static final String PACK="ccc_voice_pack",SOUNDS="data/config/sounds.json",ENABLED="kete_voice_enabled",VOLUME="kete_voice_volume";
 private static volatile Set<String> known=Collections.emptySet();
 private static boolean installed;
 /** Registers the listener once. Safe to call when the voice pack is absent. */
 public static void install(){
  if(installed)return;
  try{
   if(!Global.getSettings().getModManager().isModEnabled(PACK))return;
   JSONObject sounds=Global.getSettings().loadJSON(SOUNDS,PACK);
   Set<String> ids=new HashSet<String>();
   Iterator<?> keys=sounds.keys();while(keys.hasNext())ids.add(String.valueOf(keys.next()));
   known=Collections.unmodifiableSet(ids);
   VoiceApi.register(new VoicePlayback());
   installed=true;
   Global.getLogger(VoicePlayback.class).info("Voice pack found: "+ids.size()+" recorded lines.");
  }catch(Throwable t){try{Global.getLogger(VoicePlayback.class).warn("Voice playback not installed: "+t);}catch(Throwable ignored){}}
 }
 /** The sound id for a pack line: its Line ID with the dots turned into underscores. */
 public static String soundId(String lineId){return "ccc_voice_"+lineId.replace('.','_');}
 /** The sound to play for this line, or null: only chatter on the player's side, only when enabled and recorded. */
 static String choose(VoiceApi.Line line,Set<String> recorded,boolean enabled){
  if(!enabled||line==null||line.id==null||!VoiceApi.CHATTER.equals(line.kind)||line.owner()!=0)return null;
  String id=soundId(line.id);
  return recorded.contains(id)?id:null;
 }
 static boolean enabled(){try{Boolean b=lunalib.lunaSettings.LunaSettings.getBoolean(LegendSettings.MOD,ENABLED);return b==null||b;}catch(Throwable t){return true;}}
 static float volume(){try{Integer v=lunalib.lunaSettings.LunaSettings.getInt(LegendSettings.MOD,VOLUME);return v==null?1f:Math.max(0,Math.min(100,v))/100f;}catch(Throwable t){return 1f;}}
 public void onLine(VoiceApi.Line line){
  String sound=choose(line,known,enabled());
  if(sound==null)return;
  float volume=volume();
  if(volume<=0f)return;
  Global.getSoundPlayer().playUISound(sound,1f,volume);
 }
}
