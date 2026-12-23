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
    static class Rig implements VoiceChannel.Out{
        final List<Clip> played=new ArrayList<Clip>();final List<Boolean> loud=new ArrayList<Boolean>();float now;final Map<String,Float> lengths=new HashMap<String,Float>();
        public VoiceChannel.Handle play(String sound,boolean isLoud){loud.add(isLoud);Float l=lengths.get(sound);Clip c=new Clip(sound,now,l==null?3f:l);played.add(c);return c;}
        void at(float t){now=t;for(Clip c:played)c.now=t;}
        List<String> ids(){List<String> r=new ArrayList<String>();for(Clip c:played)r.add(c.id);return r;}
    }
    /** Pitch: passed through for AI cores, and a lower pitch keeps the channel busy for longer. */
    static void pitch(){
        final List<Float> pitches=new ArrayList<Float>();
        Rig r=new Rig(){public VoiceChannel.Handle play(String sound,boolean isLoud,float p){pitches.add(p);return play(sound,isLoud);}};
        r.lengths.put("slow",2f);r.lengths.put("next",2f);
        VoiceChannel ch=new VoiceChannel(r,r.lengths);
        r.at(0);ch.request("slow","kill",0,.8f);
        check(pitches.equals(Arrays.asList(.8f)),"the pitch reaches the player");
        // 2 s at 0.8 lasts 2.5 s, so the channel is busy until 1.5 s (one second of overlap).
        r.at(1.2f);ch.request("next","kill",1.2f);
        check(r.ids().size()==1,"a slower clip keeps the channel busy longer");
        r.at(1.6f);ch.request("next","kill",1.6f);
        check(r.ids().size()==2&&pitches.size()==1,"then the next plays, at normal pitch through the old call");
        r.at(9f);ch.request("next","kill",9f,0f);
        check(r.ids().size()==3&&pitches.size()==1,"a bad pitch is treated as normal");
    }
    public static void main(String[] args){
        pitch();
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
        // Badly damaged is a status line: it plays at once, over the clip, without cutting it off (another speaker), and louder.
        r.at(2.1f);ch.request("c","low",2.1f);
        check(r.ids().equals(Arrays.asList("a","b","c"))&&!r.played.get(1).stopped,"low plays over without cutting off");
        check(r.loud.equals(Arrays.asList(false,false,true)),"only low is loud");
        r.at(3f);ch.request("lo2","low",3f);
        check(r.ids().size()==4,"low plays even while another low is playing");
        // Deployment: lines gather briefly, then speak one at a time in random order; extras beyond the limit are dropped.
        Rig r2=new Rig();VoiceChannel d=new VoiceChannel(r2,r2.lengths,new Random(7));
        String[] ds={"d1","d2","d3","d4","d5","d6"};
        for(String s:ds)r2.lengths.put(s,4f);
        r2.at(0);for(String s:ds)d.request(s,"deploy",0);
        check(r2.ids().isEmpty()&&d.waiting()==VoiceChannel.QUEUE_MAX,"queue limit, held while gathering");
        r2.at(0.35f);d.advance(0.35f);check(r2.ids().size()==1,"first speaks after the gather");
        r2.at(3.3f);d.advance(3.3f);check(r2.ids().size()==1,"next waits for the overlap window");
        r2.at(3.4f);d.advance(3.4f);check(r2.ids().size()==2,"deploy lines overlap by one second");
        for(float t=3.5f;t<19f;t+=.5f){r2.at(t);d.advance(t);}
        check(r2.ids().size()==VoiceChannel.QUEUE_MAX&&new HashSet<String>(r2.ids()).size()==VoiceChannel.QUEUE_MAX,"each queued line spoke once");
        // The order is random: across seeds, more than one captain speaks first.
        Set<String> firsts=new HashSet<String>();
        for(long seed=0;seed<30;seed++){Rig q=new Rig();VoiceChannel c=new VoiceChannel(q,q.lengths,new Random(seed));
         for(String s:ds)q.lengths.put(s,4f);q.at(0);for(String s:ds)c.request(s,"deploy",0);q.at(.4f);c.advance(.4f);if(!q.ids().isEmpty())firsts.add(q.ids().get(0));}
        check(firsts.size()>1,"order is shuffled");
        // A kill does not jump a waiting queue.
        Rig k=new Rig();VoiceChannel kc=new VoiceChannel(k,k.lengths,new Random(1));k.lengths.put("a",2f);k.lengths.put("b",2f);
        k.at(0);kc.request("a","deploy",0);kc.request("b","deploy",0);k.at(.1f);kc.request("kx","kill",.1f);
        check(!k.ids().contains("kx"),"kill is dropped while a deploy queue waits");
        // Waiting lines expire.
        Rig r3=new Rig();VoiceChannel e=new VoiceChannel(r3,r3.lengths);r3.lengths.put("v2",2f);
        r3.at(0);e.request("v1","victory",0);e.advance(.4f);r3.at(.4f);e.request("v2","victory",.4f);
        r3.at(VoiceChannel.QUEUE_SPAN+1);e.advance(VoiceChannel.QUEUE_SPAN+1);
        check(r3.ids().equals(Arrays.asList("v1"))&&e.waiting()==0,"expired");
        // A line that could not finish inside the 20 second budget is dropped.
        Rig r5=new Rig();VoiceChannel b=new VoiceChannel(r5,r5.lengths,new Random(3));r5.lengths.put("a",18f);r5.lengths.put("b",4f);
        r5.at(0);b.request("a","victory",0);b.request("b","victory",0);
        for(float t=.3f;t<20f;t+=.1f){r5.at(t);b.advance(t);}
        check(r5.ids().size()==1&&b.waiting()==0,"over budget is dropped");
        // Unknown length: busy until the clip stops.
        Rig r4=new Rig();VoiceChannel u=new VoiceChannel(r4,Collections.<String,Float>emptyMap());
        r4.at(0);u.request("x","kill",0);r4.at(2.9f);u.request("y","kill",2.9f);
        check(r4.ids().equals(Arrays.asList("x")),"unknown length stays busy");
        r4.at(3.1f);u.request("y","kill",3.1f);check(r4.ids().equals(Arrays.asList("x","y")),"free once it stops");
        // Every dropped line is reported with a reason.
        {Rig dr=new Rig();final List<String> why=new ArrayList<String>();VoiceChannel c=new VoiceChannel(dr,dr.lengths,new Random(3));
         c.onDrop(new VoiceChannel.Drop(){public void dropped(String sound,String event,String reason){why.add(sound+"/"+event+"/"+reason);}});
         dr.lengths.put("busy",10f);dr.at(0);c.request("busy","kill",0);dr.at(1);c.request("late","kill",1);
         check(why.size()==1&&why.get(0).contains("another clip was still playing"),"busy drop is reported: "+why);
         Rig qr=new Rig();final List<String> qw=new ArrayList<String>();VoiceChannel qc=new VoiceChannel(qr,qr.lengths,new Random(3));
         qc.onDrop(new VoiceChannel.Drop(){public void dropped(String sound,String event,String reason){qw.add(reason);}});
         for(int i=0;i<VoiceChannel.QUEUE_MAX+2;i++)qc.request("d"+i,"deploy",0);
         check(qw.size()==2&&qw.get(0).contains("queue full"),"queue-full drops are reported: "+qw);}
        // Status layer: overloaded < damaged < badly damaged < dead. Always plays; ranked only against the same speaker.
        {Rig sr=new Rig();VoiceChannel c=new VoiceChannel(sr,sr.lengths,new Random(5));Object a1=new Object(),b1=new Object();
         for(String id:new String[]{"talk","ov","hu","lo","de","other","ov2"})sr.lengths.put(id,6f);
         sr.at(0);c.request("talk","kill",0,1f,a1);
         sr.at(1);c.request("other","bigkill",1,1f,b1);
         check(sr.ids().equals(Arrays.asList("talk")),"an ordinary line from another speaker is dropped while the channel is busy");
         c.request("ov","overload",1,1f,b1);
         check(sr.ids().equals(Arrays.asList("talk","ov"))&&!sr.played.get(0).stopped,"an overload line always plays, and does not touch another speaker");
         c.request("ov2","overload",1.2f,1f,a1);
         check(sr.ids().size()==3&&sr.played.get(0).stopped,"an overload line cuts off that speaker's own ordinary line");
         sr.at(2);c.request("hu","hurt",2,1f,a1);
         check(sr.ids().size()==4&&sr.played.get(2).stopped,"damaged cuts off overloaded from the same speaker");
         sr.at(3);c.request("ov","overload",3,1f,a1);
         check(sr.ids().size()==4,"a lower line is dropped while the same speaker says a higher one");
         c.request("k","kill",3,1f,a1);check(sr.ids().size()==4,"and so is an ordinary line");
         sr.at(4);c.request("lo","low",4,1f,a1);
         check(sr.ids().size()==5&&sr.played.get(3).stopped&&sr.loud.get(4),"badly damaged cuts off damaged, and is louder");
         sr.at(5);c.request("de","death",5,1f,a1);
         check(sr.ids().size()==6&&sr.played.get(4).stopped&&!sr.played.get(5).stopped,"death cuts off badly damaged");
         sr.at(5.5f);c.request("lo","low",5.5f,1f,a1);check(sr.ids().size()==6,"nothing cuts off a death line");
         check(!sr.played.get(1).stopped,"the other speaker's overload line was never cut");
         sr.at(20);c.request("k2","kill",20,1f,a1);check(sr.ids().size()==7,"the speaker can talk again once the death clip is done");
         // A speaker's ordinary clip cut by a status line frees the channel for the next ordinary line.
         Rig fr=new Rig();VoiceChannel f=new VoiceChannel(fr,fr.lengths,new Random(1));Object x=new Object(),y=new Object();
         fr.lengths.put("t",8f);fr.lengths.put("n",2f);fr.lengths.put("h",2f);
         fr.at(0);f.request("t","kill",0,1f,x);f.request("h","hurt",1,1f,x);fr.at(1);f.request("n","kill",1,1f,y);
         check(fr.ids().equals(Arrays.asList("t","h","n")),"a status line frees the channel when it cuts the speaker's ordinary line");
         // Without a speaker, status lines still always play.
         Rig nr=new Rig();VoiceChannel n=new VoiceChannel(nr,nr.lengths);nr.at(0);n.request("a","kill",0);n.request("d","death",0);n.request("o","overload",0);
         check(nr.ids().equals(Arrays.asList("a","d","o")),"status lines play with no speaker given");}
        // clear
        u.clear();check(r4.played.get(1).stopped,"clear stops");
        System.out.println("VoiceChannelTests passed");
    }
}
