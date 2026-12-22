package legendaryhulls;
import com.fs.starfarer.api.combat.ShipAPI;
import java.lang.reflect.Proxy;
import java.util.*;

/** Voice playback: which lines get a sound. Plain main() suite. */
public class VoicePlaybackTests {
    static void check(boolean ok,String what){if(!ok)throw new AssertionError(what);}
    static ShipAPI ship(final int owner){
        return (ShipAPI)Proxy.newProxyInstance(ShipAPI.class.getClassLoader(),new Class[]{ShipAPI.class},(p,m,a)->{
            if(m.getName().equals("getOwner"))return owner;
            if(m.getName().equals("hashCode"))return System.identityHashCode(p);
            if(m.getName().equals("equals"))return p==a[0];
            return null;});
    }
    static VoiceApi.Line line(String id,String kind,int owner){return new VoiceApi.Line(id,kind,14,"kill",1,"x",ship(owner));}
    public static void main(String[] args){
        Set<String> recorded=new HashSet<String>(Arrays.asList("ccc_voice_14_seraphine_marr_kill_1"));
        check("ccc_voice_14_seraphine_marr_kill_1".equals(VoicePlayback.soundId("14_seraphine_marr.kill.1")),"sound id");
        check("ccc_voice_14_seraphine_marr_kill_1".equals(VoicePlayback.choose(line("14_seraphine_marr.kill.1","chatter",0),recorded,true)),"plays recorded player line");
        check(VoicePlayback.choose(line("14_seraphine_marr.kill.1","chatter",1),recorded,true)==null,"enemy side stays text only");
        check(VoicePlayback.choose(line("14_seraphine_marr.kill.2","chatter",0),recorded,true)==null,"unrecorded line is silent");
        check(VoicePlayback.choose(line("14_seraphine_marr.kill.1","chatter",0),recorded,false)==null,"disabled");
        check(VoicePlayback.choose(line(null,"radio_call",0),recorded,true)==null,"radio lines have no recording");
        check(VoicePlayback.choose(line("14_seraphine_marr.kill.1","radio_reply",0),recorded,true)==null,"only chatter");
        check(VoicePlayback.choose(null,recorded,true)==null,"null line");
        VoiceApi.Line other=new VoiceApi.Line("14_seraphine_marr.kill.1","chatter",14,"kill",1,"x",ship(0),false);
        check(VoicePlayback.choose(other,recorded,true)==null,"a kill another captain is voiced for is silent");
        check(VoicePlayback.choose(line("14_seraphine_marr.kill.1","chatter",0),Collections.<String>emptySet(),true)==null,"no pack");
        // Wreck claims: an unvoiced captain can't take the wreck from a voiced one; only the first voiced captain speaks.
        Object wreck=new Object(),other2=new Object();
        check(!WreckClaims.claim(wreck,false),"unvoiced captain does not claim");
        check(WreckClaims.claim(wreck,true),"first voiced captain is heard");
        check(!WreckClaims.claim(wreck,true),"second voiced captain stays quiet");
        check(WreckClaims.claim(other2,true),"a different wreck is separate");
        check(WreckClaims.claim(null,false),"lines not about a wreck are always primary");
        WreckClaims.clear();
        // Every Line ID maps to the id build_sounds.py gives the file in the voice pack.
        for(int c=0;c<CaptainRoster.NAMES.length;c++)check(VoicePlayback.soundId(VoiceApi.lineId(c,0,0)).startsWith("ccc_voice_"+String.format("%02d_",c)),"prefix "+c);
        // A battle with no captain chatter still moves the channel: the ticker is an every-frame plugin that calls tick() and never throws, even with no battle.
        VoicePlayback.Ticker ticker=new VoicePlayback.Ticker();
        ticker.advance(0f,null);ticker.advance(0.016f,new ArrayList<com.fs.starfarer.api.input.InputEventAPI>());
        check(ticker instanceof com.fs.starfarer.api.combat.EveryFrameCombatPlugin,"the channel has its own every-frame plugin");
        System.out.println("VoicePlaybackTests passed");
    }
}
