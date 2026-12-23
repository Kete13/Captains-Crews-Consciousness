package legendaryhulls;
import java.util.*;
/**
 * One shared speaking channel, so captains do not talk over each other.
 * <ul>
 * <li>A clip may start while the last one has {@link #OVERLAP} seconds or less left.</li>
 * <li>Otherwise a line is dropped (its text still shows), except that deployment and victory lines wait in a short
 * queue, spoken in random order, and all finished within {@link #QUEUE_SPAN} seconds of being called or dropped. A low-hull line ignores all of this: it always plays at once, over anything else, and is played louder. A death line has the same priority: it cuts off whatever is speaking (a clip with a second or less left is let finish) and clears the waiting queue ahead of it. A second death line while one is playing waits for it, up to {@link #DEATH_MAX} of them, so simultaneous losses are each heard. It plays at the normal volume.</li>
 * </ul>
 * Times are seconds on any steadily increasing clock the caller supplies.
 */
public final class VoiceChannel {
 public static final float OVERLAP=1f,QUEUE_SPAN=20f,GATHER=.3f;
 public static final int QUEUE_MAX=5,DEATH_MAX=4;
 public static final float DEATH_SPAN=10f;
 public interface Handle{boolean isPlaying();void stop();}
 /** @param loud true for a low-hull line, which should be played slightly louder than the rest. */
 public interface Out{Handle play(String sound,boolean loud);
  /** Plays at a pitch, which also sets speed (AI cores by tier). */
  default Handle play(String sound,boolean loud,float pitch){return play(sound,loud);}}
 private static final class Queued{final String sound,event;final float ready,expires,pitch;Queued(String s,String ev,float r,float e,float p){sound=s;event=ev;ready=r;expires=e;pitch=p;}}
 /** Told whenever a line is not played, and why (for the debug log). */
 public interface Drop{void dropped(String sound,String event,String reason);}
 private Drop drop;
 public void onDrop(Drop d){drop=d;}
 private void dropped(String sound,String event,String reason){if(drop!=null){try{drop.dropped(sound,event,reason);}catch(RuntimeException ignored){}}}
 private final Out out;private final Map<String,Float> lengths;private final Random random;
 private Handle current;private float endsAt=-1f;private boolean currentDeath;
 private final ArrayDeque<Queued> deaths=new ArrayDeque<Queued>();
 private final ArrayDeque<Queued> queue=new ArrayDeque<Queued>();
 /** @param lengths clip lengths in seconds by sound id; a clip not listed is treated as busy until it stops playing. */
 public VoiceChannel(Out out,Map<String,Float> lengths){this(out,lengths,new Random());}
 public VoiceChannel(Out out,Map<String,Float> lengths,Random random){this.random=random;this.out=out;this.lengths=lengths==null?Collections.<String,Float>emptyMap():lengths;}
 private boolean free(float now,float overlap){
  if(current==null)return true;
  if(endsAt>=0f)return now>=endsAt-overlap;
  return !current.isPlaying();
 }
 private void play(String sound,boolean loud,float now,float pitch){
  Float length=lengths.get(sound);
  current=pitch==1f?out.play(sound,loud):out.play(sound,loud,pitch);
  currentDeath=false;
  endsAt=length==null?-1f:now+length/pitch;
 }
 /** A line wants to be heard. {@code event} is one of {@link VoiceApi#EVENTS}. */
 public void request(String sound,String event,float now){request(sound,event,now,1f);}
 /** As {@link #request(String,String,float)}, played at {@code pitch} (1 is normal; it also sets speed). */
 public void request(String sound,String event,float now,float pitch){
  if(!(pitch>0f))pitch=1f;
  if("low".equals(event)){play(sound,true,now,pitch);return;}
  if("death".equals(event)){
   if(currentDeath&&!free(now,OVERLAP)){
    if(deaths.size()<DEATH_MAX)deaths.add(new Queued(sound,event,now,now+DEATH_SPAN,pitch));
    else dropped(sound,event,"too many death lines waiting");
    return;
   }
   // Cut off whatever is speaking, and anything waiting, so the last words are clear.
   if(current!=null&&current.isPlaying()&&!free(now,OVERLAP))current.stop();
   queue.clear();
   play(sound,false,now,pitch);currentDeath=true;return;
  }
  if("deploy".equals(event)||"victory".equals(event)){
   // Held for a moment so every captain's line arrives, then spoken in random order.
   if(queue.size()<QUEUE_MAX)queue.add(new Queued(sound,event,now+GATHER,now+QUEUE_SPAN,pitch));
   else dropped(sound,event,"waiting queue full ("+QUEUE_MAX+" lines already waiting)");
   return;
  }
  if(queue.isEmpty()&&free(now,OVERLAP))play(sound,false,now,pitch);
  else dropped(sound,event,queue.isEmpty()?"another clip was still playing":"deployment or victory lines were still waiting");
 }
 /** Call every frame: plays the next waiting line once the channel is free. */
 public void advance(float now){
  while(!deaths.isEmpty()&&deaths.peek().expires<now){Queued gone=deaths.poll();dropped(gone.sound,gone.event,"waited more than "+(int)DEATH_SPAN+" seconds");}
  if(!deaths.isEmpty()){
   if(free(now,OVERLAP)){Queued d=deaths.poll();play(d.sound,false,now,d.pitch);currentDeath=true;}
   return;
  }
  while(!queue.isEmpty()&&queue.peek().expires<now){Queued gone=queue.poll();dropped(gone.sound,gone.event,"waited more than "+(int)QUEUE_SPAN+" seconds");}
  if(queue.isEmpty()||!free(now,OVERLAP))return;
  List<Queued> ready=new ArrayList<Queued>();
  for(Queued q:queue)if(q.ready<=now)ready.add(q);
  if(ready.isEmpty())return;
  Queued pick=ready.get(random.nextInt(ready.size()));
  queue.remove(pick);
  Float len=lengths.get(pick.sound);
  if(len!=null&&now+len/pick.pitch>pick.expires){dropped(pick.sound,pick.event,"would have run past the "+(int)QUEUE_SPAN+" second limit");return;} // dropped
  play(pick.sound,false,now,pick.pitch);
 }
 /** Stops the current clip and forgets anything waiting. */
 public void clear(){queue.clear();deaths.clear();currentDeath=false;if(current!=null&&current.isPlaying())current.stop();current=null;endsAt=-1f;}
 public int waiting(){return queue.size()+deaths.size();}
}
