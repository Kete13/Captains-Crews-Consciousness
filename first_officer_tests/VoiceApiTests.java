package legendaryhulls;
import java.util.*;

/** Voice hook: line ids, listener safety and the id list the CCC Voice Pack expects. Plain main() suite. */
public class VoiceApiTests {
    static void check(boolean ok,String what){if(!ok)throw new AssertionError(what);}
    public static void main(String[] args){
        check("irena_voss".equals(VoiceApi.slug("Irena Voss")),"plain slug");
        check("valeria".equals(VoiceApi.slug("Valeria 'The Red Viper'")),"nickname dropped");
        check("dr_elian_vey".equals(VoiceApi.slug("Dr. Elian Vey")),"punctuation");
        check("unit_echo_7".equals(VoiceApi.slug("Unit ECHO-7")),"hyphen");
        check("00_irena_voss.deploy.0".equals(VoiceApi.lineId(0,CaptainChatter.DEPLOY,0)),"first id");
        Set<String> ids=new HashSet<String>();int total=0;
        for(int c=0;c<CaptainRoster.NAMES.length;c++)for(int e=0;e<VoiceApi.EVENTS.length;e++)for(int v=0;v<CaptainChatter.LINES[c][e].length;v++){
            check(ids.add(VoiceApi.lineId(c,e,v)),"duplicate id "+VoiceApi.lineId(c,e,v));total++;
        }
        check(total==ids.size(),"unique");
        check(total==CaptainRoster.NAMES.length*29,"29 lines per captain (27 combat lines and 2 death lines), got "+total);
        // A failing listener must not stop the others or escape.
        final int[] heard={0};
        VoiceApi.Listener bad=new VoiceApi.Listener(){public void onLine(VoiceApi.Line l){throw new IllegalStateException("boom");}};
        VoiceApi.Listener good=new VoiceApi.Listener(){public void onLine(VoiceApi.Line l){heard[0]++;
            check("chatter".equals(l.kind)&&l.variant==1&&"kill".equals(l.event)&&"01_sable_okonkwo.kill.1".equals(l.id),"line fields");}};
        VoiceApi.register(bad);VoiceApi.register(good);VoiceApi.register(good);
        VoiceApi.chatter(null,1,CaptainChatter.KILL,1,"x");
        check(heard[0]==1,"delivered once");
        VoiceApi.unregister(good);VoiceApi.chatter(null,1,CaptainChatter.KILL,1,"x");
        check(heard[0]==1,"unregistered");
        VoiceApi.unregister(bad);
        // Radio lines carry no id.
        final String[] radio={null};
        VoiceApi.Listener r=new VoiceApi.Listener(){public void onLine(VoiceApi.Line l){radio[0]=l.kind+"|"+l.id+"|"+l.variant;}};
        VoiceApi.register(r);VoiceApi.chatter(null,7,CaptainChatter.DEPLOY,-1,"Holt, I have the bearing.");
        check("radio_call|null|-1".equals(radio[0]),"radio call");
        VoiceApi.radioReply(null,8,"Then I have the sentence.");
        check("radio_reply|null|-1".equals(radio[0]),"radio reply");
        VoiceApi.unregister(r);
        System.out.println("VoiceApiTests passed ("+total+" ids)");
    }
}
