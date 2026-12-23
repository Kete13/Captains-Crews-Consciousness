package legendaryhulls;
import java.util.*;
/**
 * The speaking channels, so captains do not talk over each other. There are two layers.
 * <ul>
 * <li><b>Ordinary lines</b> (deployment, kills, losses, victory) share one channel. A clip may start while the last one has {@link #OVERLAP} seconds or less left. Otherwise a line is dropped (its text still shows), except that deployment and victory lines wait in a short queue, spoken in random order, and all finished within {@link #QUEUE_SPAN} seconds of being called or dropped.</li>
 * <li><b>Status lines</b> (overloaded, damaged, badly damaged, dead) are on their own layer and always play at once, whatever the ordinary channel is doing. Only the same speaker's other clips matter: the priority is overloaded &lt; damaged &lt; badly damaged &lt; dead. A line cuts off anything else that speaker is saying (an ordinary line or a lower status line), and is itself dropped if that speaker is still saying a higher one. A badly-damaged line is played slightly louder.</li>
 * </ul>
 * Times are seconds on any steadily increasing clock the caller supplies.
 */
public final class VoiceChannel {
 public static final float OVERLAP=1f,QUEUE_SPAN=20f,GATHER=.3f;
 public static final int QUEUE_MAX=5;
 public interface Handle{boolean isPlaying();void stop();}
 /** @param loud true for a low-hull line, which should be played slightly louder than the rest. */
 public interface Out{Handle play(String sound,boolean loud);
  /** Plays at a pitch, which also sets speed (AI cores by tier). */
  default Handle play(String sound,boolean loud,float pitch){return play(sound,loud);}}
 private static final class Queued{final String sound,event;final float ready,expires,pitch;final Object speaker;Queued(String s,String ev,float r,float e,float p,Object who){sound=s;event=ev;ready=r;expires=e;pitch=p;speaker=who;}}
 /** Told whenever a line is not played, and why (for the debug log). */
 public interface Drop{void dropped(String sound,String event,String reason);}
 private Drop drop;
 public void onDrop(Drop d){drop=d;}
 private void dropped(String sound,String event,String reason){if(drop!=null){try{drop.dropped(sound,event,reason);}catch(RuntimeException ignored){}}}
 private final Out out;private final Map<String,Float> lengths;private final Random random;
 private Handle current;private float endsAt=-1f;private Object currentSpeaker;
 /** What each speaker is saying on the status layer, and the rank of that line. */
 private final Map<Object,Active> active=new IdentityHashMap<Object,Active>();
 private static final class Active{final Handle handle;final float endsAt;final int rank;Active(Handle h,float e,int r){handle=h;endsAt=e;rank=r;}}
 /** Priority of a status event, or 0 for an ordinary one. */
 public static int rank(String event){return "overload".equals(event)?1:"hurt".equals(event)?2:"low".equals(event)?3:"death".equals(event)?4:0;}
 private final ArrayDeque<Queued> queue=new ArrayDeque<Queued>();
 /** @param lengths clip lengths in seconds by sound id; a clip not listed is treated as busy until it stops playing. */
 public VoiceChannel(Out out,Map<String,Float> lengths){this(out,lengths,new Random());}
 public VoiceChannel(Out out,Map<String,Float> lengths,Random random){this.random=random;this.out=out;this.lengths=lengths==null?Collections.<String,Float>emptyMap():lengths;}
 private boolean free(float now,float overlap){
  if(current==null)return true;
  if(endsAt>=0f)return now>=endsAt-overlap;
  return !current.isPlaying();
 }
 private static boolean playing(Handle h,float endsAt,float now){return h!=null&&(endsAt>=0f?now<endsAt:h.isPlaying());}
 private void play(String sound,boolean loud,float now,float pitch,Object speaker){
  Float length=lengths.get(sound);
  current=pitch==1f?out.play(sound,loud):out.play(sound,loud,pitch);
  currentSpeaker=speaker;
  endsAt=length==null?-1f:now+length/pitch;
 }
 /** The status clip this speaker is still saying, or null. Finished ones are forgotten. */
 private Active saying(Object speaker,float now){
  if(speaker==null)return null;
  Active a=active.get(speaker);
  if(a!=null&&!playing(a.handle,a.endsAt,now)){active.remove(speaker);return null;}
  return a;
 }
 /** A line wants to be heard. {@code event} is one of {@link VoiceApi#EVENTS}. */
 public void request(String sound,String event,float now){request(sound,event,now,1f);}
 /** As {@link #request(String,String,float)}, played at {@code pitch} (1 is normal; it also sets speed). */
 public void request(String sound,String event,float now,float pitch){request(sound,event,now,pitch,null);}
 /** As above, for a named speaker (any object that is the same one each time, such as the ship): status lines are ranked against that speaker's other clips. */
 public void request(String sound,String event,float now,float pitch,Object speaker){
  if(!(pitch>0f))pitch=1f;
  int rank=rank(event);
  Active said=saying(speaker,now);
  if(rank>0){
   if(said!=null&&said.rank>rank){dropped(sound,event,"the same speaker is still saying a higher-priority line");return;}
   if(said!=null){said.handle.stop();active.remove(speaker);}
   // An ordinary clip from the same speaker is cut off too, and the channel is free for the next line.
   if(speaker!=null&&speaker==currentSpeaker&&playing(current,endsAt,now)){current.stop();current=null;endsAt=-1f;currentSpeaker=null;}
   Float length=lengths.get(sound);
   Handle h=pitch==1f?out.play(sound,"low".equals(event)):out.play(sound,"low".equals(event),pitch);
   if(speaker!=null&&h!=null)active.put(speaker,new Active(h,length==null?-1f:now+length/pitch,rank));
   return;
  }
  if(said!=null){dropped(sound,event,"the same speaker is still saying a higher-priority line");return;}
  if("deploy".equals(event)||"victory".equals(event)){
   // Held for a moment so every captain's line arrives, then spoken in random order.
   if(queue.size()<QUEUE_MAX)queue.add(new Queued(sound,event,now+GATHER,now+QUEUE_SPAN,pitch,speaker));
   else dropped(sound,event,"waiting queue full ("+QUEUE_MAX+" lines already waiting)");
   return;
  }
  if(queue.isEmpty()&&free(now,OVERLAP))play(sound,false,now,pitch,speaker);
  else dropped(sound,event,queue.isEmpty()?"another clip was still playing":"deployment or victory lines were still waiting");
 }
 /** Call every frame: plays the next waiting line once the channel is free. */
 public void advance(float now){
  while(!queue.isEmpty()&&queue.peek().expires<now){Queued gone=queue.poll();dropped(gone.sound,gone.event,"waited more than "+(int)QUEUE_SPAN+" seconds");}
  if(queue.isEmpty()||!free(now,OVERLAP))return;
  List<Queued> ready=new ArrayList<Queued>();
  for(Queued q:queue)if(q.ready<=now)ready.add(q);
  if(ready.isEmpty())return;
  Queued pick=ready.get(random.nextInt(ready.size()));
  queue.remove(pick);
  Float len=lengths.get(pick.sound);
  if(len!=null&&now+len/pick.pitch>pick.expires){dropped(pick.sound,pick.event,"would have run past the "+(int)QUEUE_SPAN+" second limit");return;} // dropped
  if(saying(pick.speaker,now)!=null){dropped(pick.sound,pick.event,"the same speaker is still saying a higher-priority line");return;}
  play(pick.sound,false,now,pick.pitch,pick.speaker);
 }
 /** Stops every clip and forgets anything waiting. */
 public void clear(){
  queue.clear();
  if(current!=null&&current.isPlaying())current.stop();
  for(Active a:active.values())if(a.handle.isPlaying())a.handle.stop();
  active.clear();current=null;endsAt=-1f;currentSpeaker=null;
 }
 public int waiting(){return queue.size();}
}
