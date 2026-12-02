package legendaryhulls;
import java.util.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;
import kete.fo.Plugin;
/**
 * Jill and Jack recognise each other and introduce their captains. Opens on its own once both captains and both
 * first mates are in the fleet. The reunion is recorded when the conversation opens, so it never repeats. The
 * disastrous job they share and the nature of their relationship are deliberately left unresolved.
 */
public class NinthThroneReunionDialog implements InteractionDialogPlugin {
 private transient InteractionDialogAPI dialog;
 private int page;
 public void init(InteractionDialogAPI d){dialog=d;NinthThroneCaptains.completeReunion();show();}
 private PersonAPI mate(int captain){Plugin.Officer o=NinthThroneCaptains.crew(captain);return o==null?null:o.person;}
 private void people(PersonAPI first,PersonAPI second){
  if(first!=null)dialog.getVisualPanel().showPersonInfo(first,true);
  if(second!=null)dialog.getVisualPanel().showSecondPerson(second);else dialog.getVisualPanel().hideSecondPerson();
 }
 private void say(String who,String words){dialog.getTextPanel().addPara(who+": "+words);}
 private void narrate(String words){dialog.getTextPanel().addPara(words);}
 private void option(String label,String id){dialog.getOptionPanel().addOption(label,id);}
 private void show(){
  dialog.getOptionPanel().clearOptions();
  int v=NinthThroneCaptains.VALERIA,a=NinthThroneCaptains.AURELIAN;
  switch(page){
   case 0:
    people(mate(v),mate(a));
    narrate("Two of your Command Crew stop dead in a corridor between docking rings. Jill, Valeria's first mate, and Jack, Aurelian's, look at each other for a long moment.");
    say("Jill","Jack. I heard you were dead.");
    say("Jack","I heard the same about you. I was more upset about it than you'd expect.");
    say("Jill","You still owe me for the last job.");
    say("Jack","The last job is the reason I owe nobody anything, ever again. Including you.");
    option("Ask how they know each other","next");break;
   case 1:
    say("Jill","We crewed together. Before.");
    say("Jack","Before it all went wrong.");
    say("Jill","It went wrong because you said everything was fine.");
    say("Jack","Everything was fine. Right up until it wasn't. That's how fine works.");
    narrate("Neither of them explains any further. Neither of them stops smiling.");
    option("Ask about their captains","next");break;
   case 2:
    say("Jill","Mine's a queen. Well. She will be. She's very clear on that.");
    say("Jack","Mine's a baron. Officially. In his own records.");
    say("Jill","Valeria's brilliant. Reasonable, too, once you get to know her.");
    narrate("Jack leans towards you and lowers his voice.");
    say("Jack","She's lying about the second part. I'm about to lie about mine.");
    say("Jack","Aurelian is the most flexible man I've ever served under.");
    option("Introduce the captains to each other","next");break;
   case 3:
    people(LegendRecruitment.person(v),LegendRecruitment.person(a));
    narrate("Within the hour, Valeria and Aurelian share a wardroom, each seated as far from the door as the furniture allows.");
    say("Valeria","So you are the baron. You are shorter than your reputation.");
    say("Aurelian","And you are the queen. I note that nobody has crowned you.");
    say("Valeria","Nobody has dared.");
    say("Aurelian","Then we have something in common. Nobody has dared to dispute my title either. Not to my face.");
    narrate("Behind them, Jill and Jack exchange a look that suggests this is going exactly as well as they hoped, and no better.");
    say("Jill","They'll get on.");
    say("Jack","They'll get on each other's nerves. Same thing, with those two.");
    narrate("Valeria and Aurelian now know each other, and their first mates are back in touch. Their shared refits, the Queen's ship and the King's ship, can begin while both captains and both first mates serve in your fleet.");
    option("Leave them to it","leave");break;
   default:dialog.dismiss();
  }
 }
 public void optionSelected(String text,Object data){
  if("leave".equals(data)){dialog.dismiss();return;}
  page++;show();
 }
 public void advance(float amount){}
 public void optionMousedOver(String text,Object data){}
 public void backFromEngagement(EngagementResultAPI result){}
 public Object getContext(){return null;}
 public Map<String,MemoryAPI> getMemoryMap(){return new HashMap<String,MemoryAPI>();}
}
