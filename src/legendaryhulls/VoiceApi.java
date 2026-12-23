package legendaryhulls;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.ShipAPI;
/**
 * Lets another mod (such as the CCC Voice Pack) hear each line a notable captain speaks in combat.
 * CCC only announces the line; it plays nothing itself. Listener errors are caught and logged, so they can never
 * interrupt a battle. The Line IDs match the voice pack's manifest: {@code <NN>_<name>.<event>.<variant>}.
 */
public final class VoiceApi {
 /** Bumped when these signatures change. */
 public static final int VERSION=4;
 /** Event names, in the order of {@link CaptainChatter}'s DEPLOY..DEATH constants. */
 public static final String[] EVENTS={"deploy","kill","bigkill","hurt","low","overload","allylost","victory","death"};
 /** Kinds of line. CHATTER lines come from {@code CaptainChatter.LINES}, or from AI personality chatter (captain -1, id {@code ai_<look>.<set>.<trigger>.<n>}), and have an id; radio lines do not. */
 public static final String CHATTER="chatter",RADIO_CALL="radio_call",RADIO_REPLY="radio_reply";
 /** One spoken line. {@code id} and {@code variant} are set for CHATTER and are null and -1 for radio lines, which vary with the story stage: match those by exact text. */
 public static final class Line {
  public final String id,kind,event,text;public final int captain,variant;public final ShipAPI ship;
  /** False when several captains reacted to the same wreck and another is voiced for it, or this line has no recording: show its text, but a voice mod should stay quiet. */
  public final boolean primary;
  /** Playback pitch, which also sets speed: 1 for captains; AI cores are lower or higher by tier. */
  public final float pitch;
  Line(String id,String kind,int captain,String event,int variant,String text,ShipAPI ship){this(id,kind,captain,event,variant,text,ship,true);}
  Line(String id,String kind,int captain,String event,int variant,String text,ShipAPI ship,boolean primary){this(id,kind,captain,event,variant,text,ship,primary,1f);}
  Line(String id,String kind,int captain,String event,int variant,String text,ShipAPI ship,boolean primary,float pitch){this.id=id;this.kind=kind;this.captain=captain;this.event=event;this.variant=variant;this.text=text;this.ship=ship;this.primary=primary;this.pitch=pitch;}
  /** The side the speaking ship fights for: 0 is the player's side. */
  public int owner(){return ship==null?-1:ship.getOwner();}
 }
 public interface Listener{void onLine(Line line);}
 private static final List<Listener> LISTENERS=new CopyOnWriteArrayList<Listener>();
 public static void register(Listener l){if(l!=null&&!LISTENERS.contains(l))LISTENERS.add(l);}
 public static void unregister(Listener l){LISTENERS.remove(l);}
 /** The voice pack's file-name form of a name: nicknames in single quotes dropped, then lower-case words joined by underscores. */
 public static String slug(String name){
  String n=name.replaceAll("'[^']*'","").toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+","_");
  int a=0,b=n.length();while(a<b&&n.charAt(a)=='_')a++;while(b>a&&n.charAt(b-1)=='_')b--;return n.substring(a,b);
 }
 /** The id of a chatter line, such as {@code 00_irena_voss.deploy.0}. */
 public static String lineId(int captain,int event,int variant){
  return String.format(Locale.ROOT,"%02d_%s.%s.%d",captain,slug(CaptainRoster.NAMES[captain]),EVENTS[event],variant);
 }
 static void chatter(ShipAPI ship,int captain,int event,int variant,String text){chatter(ship,captain,event,variant,text,true);}
 static void chatter(ShipAPI ship,int captain,int event,int variant,String text,boolean primary){
  if(captain<0||captain>=CaptainRoster.NAMES.length||event<0||event>=EVENTS.length)return;
  if(variant>=0)fire(new Line(lineId(captain,event,variant),CHATTER,captain,EVENTS[event],variant,text,ship,primary));
  else fire(new Line(null,RADIO_CALL,captain,EVENTS[event],-1,text,ship));
 }
 /** An AI personality's chatter line. {@code event} is one of {@link #EVENTS}, for the speaking channel. */
 public static void aiChatter(ShipAPI ship,String id,String event,String text,float pitch){
  aiChatter(ship,id,event,text,pitch,true);
 }
 /** As above; {@code primary} false when another speaker is voiced for the same wreck (see {@link #claimWreck}). */
 public static void aiChatter(ShipAPI ship,String id,String event,String text,float pitch,boolean primary){
  if(id==null||event==null)return;
  fire(new Line(id,CHATTER,-1,event,-1,text,ship,primary,pitch));
 }
 /** True if this line should be voiced for {@code wreck}: it has a recording and no other captain or AI personality has claimed the wreck. The same claim the named captains use. */
 public static boolean claimWreck(Object wreck,String lineId){return WreckClaims.claim(wreck,VoicePlayback.recorded(lineId));}
 static void radioReply(ShipAPI ship,int captain,String text){
  if(captain<0||captain>=CaptainRoster.NAMES.length)return;
  fire(new Line(null,RADIO_REPLY,captain,"radio",-1,text,ship));
 }
 /** True when a voice pack is listening. */
 public static boolean listening(){return !LISTENERS.isEmpty();}
 /** Debug mode only: a line in the log about why a spoken line did or did not happen. */
 public static void debug(String message){VoicePlayback.debug(message);}
 static void fire(Line line){
  if(LISTENERS.isEmpty())return;
  for(Listener l:LISTENERS){try{l.onLine(line);}catch(Throwable t){try{Global.getLogger(VoiceApi.class).warn("Voice listener failed: "+t);}catch(Throwable ignored){}}}
 }
}
