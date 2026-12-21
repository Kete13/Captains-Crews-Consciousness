package legendaryhulls;
import java.util.*;
/**
 * One shared speaking channel, so captains do not talk over each other.
 * <ul>
 * <li>A clip may start while the last one has {@link #OVERLAP} seconds or less left.</li>
 * <li>Otherwise a line is dropped (its text still shows), except that deployment and victory lines wait in a short
 * queue, spoken in random order, and all finished within {@link #QUEUE_SPAN} seconds of being called or dropped. A low-hull line ignores all of this: it always plays at once, over anything else, and is played louder. A death line also plays at once, over anything else, at the normal volume.</li>
 * </ul>
 * Times are seconds on any steadily increasing clock the caller supplies.
 */
public final class VoiceChannel {
 public static final float OVERLAP=1f,QUEUE_SPAN=20f,GATHER=.3f;
 public static final int QUEUE_MAX=5;
 public interface Handle{boolean isPlaying();void stop();}
 /** @param loud true for a low-hull line, which should be played slightly louder than the rest. */
 public interface Out{Handle play(String sound,boolean loud);}
 private static final class Queued{final String sound;final float ready,expires;Queued(String s,float r,float e){sound=s;ready=r;expires=e;}}
 private final Out out;private final Map<String,Float> lengths;private final Random random;
 private Handle current;private float endsAt=-1f;
 private final ArrayDeque<Queued> queue=new ArrayDeque<Queued>();
 /** @param lengths clip lengths in seconds by sound id; a clip not listed is treated as busy until it stops playing. */
 public VoiceChannel(Out out,Map<String,Float> lengths){this(out,lengths,new Random());}
 public VoiceChannel(Out out,Map<String,Float> lengths,Random random){this.random=random;this.out=out;this.lengths=lengths==null?Collections.<String,Float>emptyMap():lengths;}
 private boolean free(float now,float overlap){
  if(current==null)return true;
  if(endsAt>=0f)return now>=endsAt-overlap;
  return !current.isPlaying();
 }
 private void play(String sound,boolean loud,float now){
  Float length=lengths.get(sound);
  current=out.play(sound,loud);
  endsAt=length==null?-1f:now+length;
 }
 /** A line wants to be heard. {@code event} is one of {@link VoiceApi#EVENTS}. */
 public void request(String sound,String event,float now){
  if("low".equals(event)){play(sound,true,now);return;}
  if("death".equals(event)){play(sound,false,now);return;}
  if("deploy".equals(event)||"victory".equals(event)){
   // Held for a moment so every captain's line arrives, then spoken in random order.
   if(queue.size()<QUEUE_MAX)queue.add(new Queued(sound,now+GATHER,now+QUEUE_SPAN));
   return;
  }
  if(queue.isEmpty()&&free(now,OVERLAP))play(sound,false,now);
 }
 /** Call every frame: plays the next waiting line once the channel is free. */
 public void advance(float now){
  while(!queue.isEmpty()&&queue.peek().expires<now)queue.poll();
  if(queue.isEmpty()||!free(now,OVERLAP))return;
  List<Queued> ready=new ArrayList<Queued>();
  for(Queued q:queue)if(q.ready<=now)ready.add(q);
  if(ready.isEmpty())return;
  Queued pick=ready.get(random.nextInt(ready.size()));
  queue.remove(pick);
  Float len=lengths.get(pick.sound);
  if(len!=null&&now+len>pick.expires)return; // would run past the time budget: dropped
  play(pick.sound,false,now);
 }
 /** Stops the current clip and forgets anything waiting. */
 public void clear(){queue.clear();if(current!=null&&current.isPlaying())current.stop();current=null;endsAt=-1f;}
 public int waiting(){return queue.size();}
}
