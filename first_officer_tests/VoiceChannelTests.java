package legendaryhulls;
import java.util.*;

/** Voice channel: overlap window, dropping, low-hull interrupt and the deploy/victory queue. Plain main() suite. */
public class VoiceChannelTests {
    static void check(boolean ok,String what){if(!ok)throw new AssertionError(what);}
    static final class Clip implements VoiceChannel.Handle{
        final String id;final float start,length;boolean stopped;float now;
        Clip(String id,float start,float length){this.id=id;this.start=start;this.length=length;}
        public boolean isPlaying(){return !stopped&&now<start+length;}
        public void stop(){stopped=true;}
    }
    static final class Rig implements VoiceChannel.Out{
        final List<Clip> played=new ArrayList<Clip>();final List<Boolean> loud=new ArrayList<Boolean>();float now;final Map<String,Float> lengths=new HashMap<String,Float>();
        public VoiceChannel.Handle play(String sound,boolean isLoud){loud.add(isLoud);Float l=lengths.get(sound);Clip c=new Clip(sound,now,l==null?3f:l);played.add(c);return c;}
        void at(float t){now=t;for(Clip c:played)c.now=t;}
        List<String> ids(){List<String> r=new ArrayList<String>();for(Clip c:played)r.add(c.id);return r;}
    }
    public static void main(String[] args){
        // A free channel plays the line.
        Rig r=new Rig();r.lengths.put("a",3f);r.lengths.put("b",3f);r.lengths.put("c",3f);
        VoiceChannel ch=new VoiceChannel(r,r.lengths);
        r.at(0);ch.request("a","kill",0);
        check(r.ids().equals(Arrays.asList("a")),"plays when free");
        // Busy: a second line is dropped.
        r.at(1);ch.request("b","kill",1);
        check(r.ids().equals(Arrays.asList("a")),"dropped while busy");
        // With a second left the next line may overlap.
        r.at(2.0f);ch.request("b","hurt",2.0f);
        check(r.ids().equals(Arrays.asList("a","b")),"overlaps in the last second");
        // Low hull ignores the rules: it plays at once, over the clip, without cutting it off, and louder.
        r.at(2.1f);ch.request("c","low",2.1f);
        check(r.ids().equals(Arrays.asList("a","b","c"))&&!r.played.get(1).stopped,"low plays over without cutting off");
        check(r.loud.equals(Arrays.asList(false,false,true)),"only low is loud");
        r.at(2.2f);ch.request("e","kill",2.2f);
        check(r.ids().size()==3,"later lines wait for the low-hull clip");
        r.at(3f);ch.request("lo2","low",3f);
        check(r.ids().size()==4,"low plays even while another low is playing");
        // Deployment: first speaks, the rest queue in order, extras beyond the limit are dropped.
        Rig r2=new Rig();VoiceChannel d=new VoiceChannel(r2,r2.lengths);
        for(String s:new String[]{"d1","d2","d3","d4","d5","d6"})r2.lengths.put(s,2f);
        r2.at(0);for(String s:new String[]{"d1","d2","d3","d4","d5","d6"})d.request(s,"deploy",0);
        check(r2.ids().equals(Arrays.asList("d1"))&&d.waiting()==VoiceChannel.QUEUE_MAX,"queue limit");
        r2.at(0.9f);d.advance(0.9f);check(r2.ids().size()==1,"still too early");
        r2.at(1.0f);d.advance(1.0f);check(r2.ids().equals(Arrays.asList("d1","d2")),"next waits for the overlap window");
        r2.at(2.0f);d.advance(2.0f);check(r2.ids().equals(Arrays.asList("d1","d2","d3")),"in order");
        // Non-queued lines are dropped while a queue is waiting.
        r2.lengths.put("k","k".length()*1f);r2.at(2.1f);d.request("k","kill",2.1f);
        check(!r2.ids().contains("k"),"kill does not jump the queue");
        // Waiting lines expire.
        Rig r3=new Rig();VoiceChannel e=new VoiceChannel(r3,r3.lengths);r3.lengths.put("v1",20f);r3.lengths.put("v2",2f);
        r3.at(0);e.request("v1","victory",0);e.request("v2","victory",0);
        r3.at(VoiceChannel.QUEUE_WAIT+1);e.advance(VoiceChannel.QUEUE_WAIT+1);
        check(r3.ids().equals(Arrays.asList("v1"))&&e.waiting()==0,"expired");
        // Unknown length: busy until the clip stops.
        Rig r4=new Rig();VoiceChannel u=new VoiceChannel(r4,Collections.<String,Float>emptyMap());
        r4.at(0);u.request("x","kill",0);r4.at(2.9f);u.request("y","kill",2.9f);
        check(r4.ids().equals(Arrays.asList("x")),"unknown length stays busy");
        r4.at(3.1f);u.request("y","kill",3.1f);check(r4.ids().equals(Arrays.asList("x","y")),"free once it stops");
        // clear
        u.clear();check(r4.played.get(1).stopped,"clear stops");
        System.out.println("VoiceChannelTests passed");
    }
}
