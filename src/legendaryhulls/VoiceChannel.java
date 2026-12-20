package legendaryhulls;
import java.util.*;
/**
 * One shared speaking channel, so captains do not talk over each other.
 * <ul>
 * <li>A clip may start while the last one has {@link #OVERLAP} seconds or less left.</li>
 * <li>Otherwise a line is dropped (its text still shows), except that a low-hull line cuts off whatever is playing,
 * and deployment and victory lines wait in a short queue.</li>
 * </ul>
 * Times are seconds on any steadily increasing clock the caller supplies.
 */
public final class VoiceChannel {
 public static final float OVERLAP=1f,QUEUE_WAIT=8f;
 public static final int QUEUE_MAX=4;
 public interface Handle{boolean isPlaying();void stop();}
 public interface Out{Handle play(String sound);}
 private static final class Queued{final String sound;final float expires;Queued(String s,float e){sound=s;expires=e;}}
 private final Out out;private final Map<String,Float> lengths;
 private Handle current;private float endsAt=-1f;
 private final ArrayDeque<Queued> queue=new ArrayDeque<Queued>();
 /** @param lengths clip lengths in seconds by sound id; a clip not listed is treated as busy until it stops playing. */
 public VoiceChannel(Out out,Map<String,Float> lengths){this.out=out;this.lengths=lengths==null?Collections.<String,Float>emptyMap():lengths;}
 private boolean free(float now){
  if(current==null)return true;
  if(endsAt>=0f)return now>=endsAt-OVERLAP;
  return !current.isPlaying();
 }
 private void play(String sound,float now){
  Float length=lengths.get(sound);
  current=out.play(sound);
  endsAt=length==null?-1f:now+length;
 }
 /** A line wants to be heard. {@code event} is one of {@link VoiceApi#EVENTS}. */
 public void request(String sound,String event,float now){
  if("low".equals(event)){
   if(current!=null&&current.isPlaying())current.stop();
   play(sound,now);return;
  }
  if(queue.isEmpty()&&free(now)){play(sound,now);return;}
  if(("deploy".equals(event)||"victory".equals(event))&&queue.size()<QUEUE_MAX)queue.add(new Queued(sound,now+QUEUE_WAIT));
 }
 /** Call every frame: plays the next waiting line once the channel is free. */
 public void advance(float now){
  while(!queue.isEmpty()&&queue.peek().expires<now)queue.poll();
  if(!queue.isEmpty()&&free(now))play(queue.poll().sound,now);
 }
 /** Stops the current clip and forgets anything waiting. */
 public void clear(){queue.clear();if(current!=null&&current.isPlaying())current.stop();current=null;endsAt=-1f;}
 public int waiting(){return queue.size();}
}
