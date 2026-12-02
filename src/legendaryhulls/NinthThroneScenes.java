package legendaryhulls;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;
import kete.fo.Plugin;
/**
 * Ninth Throne story scenes: the first mates' arrivals, the Invictus handover and the crowning, plus each captain's
 * acceptance line. Scenes are queued in the arc memo and opened by NinthThroneCaptains once no other dialog is showing.
 * The shared backstory (the disastrous job, the relationship between Jack and Jill) stays deliberately unresolved.
 */
public final class NinthThroneScenes {
 private NinthThroneScenes(){}
 public static final String ARRIVAL_JILL="arrival_jill",ARRIVAL_JACK="arrival_jack",HANDOVER="handover",CROWNING="crowning";

 /** One page: who is on screen (portrait keys) and the lines, as "Speaker|words" or plain narration. */
 static final class Page {final String first,second;final String[] lines;final String option;
  Page(String first,String second,String option,String... lines){this.first=first;this.second=second;this.option=option;this.lines=lines;}}

 static Page[] script(String id){
  if(ARRIVAL_JILL.equals(id))return new Page[]{
   new Page("valeria","jill_mate","Hear Jill out",
    "When Valeria comes aboard the Gilded Viper for the first time, she is not alone. A woman in a patched flight jacket follows two steps behind, carrying both of their bags.",
    "Valeria|Captain, this is Jill. My first mate. She has been with me since before I was anyone.",
    "Jill|Since before you were anyone with a ship that didn't leak.",
    "Valeria|Jill will be joining your Command Crew. She is excellent with guns and terrible with authority.",
    "Jill|I'm fine with authority. I just like to see it earn its keep first."),
   new Page("valeria","jill_mate","Welcome Jill aboard",
    "Jill|She's going to be insufferable in this thing, you know. Gold trim. She's already asked about a throne room.",
    "Valeria|A throne alcove. I am being entirely reasonable.",
    "Jill joins your Command Crew as a Weapons officer.")};
  if(ARRIVAL_JACK.equals(id))return new Page[]{
   new Page("aurelian","jack_mate","Hear Jack out",
    "Aurelian arrives to take command of the Iron Baron with a leather folio under one arm and a weathered man at his shoulder, who is reading the folio upside down.",
    "Aurelian|Captain. My first mate, Jack. He has seen every plan I have made for the past decade.",
    "Jack|And fixed most of them.",
    "Aurelian|Adjusted. He has adjusted some of them.",
    "Jack|Adjusted, sir. Of course."),
   new Page("aurelian","jack_mate","Welcome Jack aboard",
    "Aurelian|Jack will join your Command Crew. He is steady, practical, and has never once panicked, which I find occasionally infuriating.",
    "Jack|Somebody has to stay calm. He gets very excited about logistics.",
    "Jack joins your Command Crew as an Executive officer.")};
  if(HANDOVER.equals(id))return new Page[]{
   new Page("valeria","aurelian","Listen in",
    "The donated Invictus sits in its refit cradle, stripped to the frame. Valeria and Aurelian stand in front of it as if it were a coronation hall, which, as far as they are concerned, it is.",
    "Valeria|Thirty days. Then the Ninth Throne.",
    "Aurelian|Thirty days if the yard keeps to my schedule. I have sent them my schedule.",
    "Valeria|Of course you have.",
    "Aurelian|Twice."),
   new Page("jill","jack","Watch them take command",
    "Jill and Jack have been summoned, and are trying very hard to look as though they have not guessed why.",
    "Valeria|Jill. The Scarlet Regnant is yours. Try not to scratch the paint.",
    "Jill|Mine? Properly mine?",
    "Valeria|Properly yours. A queen needs captains, not deckhands.",
    "Aurelian|Jack. The Iron Majesty. I have prepared a short document outlining my expectations.",
    "Jack|How short?",
    "Aurelian|Forty pages.",
    "Jack|I'll read it on the way to the bridge, sir."),
   new Page("jill","jack","Leave them to it",
    "Afterwards, the two new captains stand on the observation deck, watching the yard tugs close around the Invictus.",
    "Jill|Captain Jill. Sounds wrong.",
    "Jack|Sounds earned.",
    "Jill|Don't get sentimental. You're terrible at it.",
    "Jack|I learned from the best.",
    "Jill now commands the Scarlet Regnant and Jack the Iron Majesty. Valeria and Aurelian will return in 30 days, aboard the Ninth Throne.")};
  if(CROWNING.equals(id))return new Page[]{
   new Page("throne",null,"Hear them out",
    "The Ninth Throne arrives under its own power, gold and black. Its running lights spell out nothing in particular, though everyone agrees it looks like a coronation.",
    "Valeria|Captain. We have returned.",
    "Aurelian|On schedule.",
    "Valeria|Two days late.",
    "Aurelian|On my revised schedule."),
   new Page("throne",null,"Ask how it works",
    "After what the yard crew describe as thirty days of continuous negotiation, they have decided to command the Invictus together. One chair. Two opinions. Remarkably, it works.",
    "Valeria|I take the battles.",
    "Aurelian|And I make sure there is a fleet left after them.",
    "Valeria|Between us, we are very difficult to kill."),
   new Page("jill","jack","Long may they reign",
    "Jill|So who actually gives the orders?",
    "Jack|Both of them. At the same time. In slightly different words.",
    "Jill|And that works?",
    "Jack|Apparently the Ninth Throne does not fall.",
    "The Ninth Throne now commands the Invictus as a single captain.")};
  return new Page[0];
 }

 /** Said when the captain joins (or rejoins) at a bar. Null for captains outside the arc. */
 public static String acceptance(int i){
  switch(i){
   case NinthThroneCaptains.VALERIA:return "Valeria sets the stolen crown on her head, checks the fit in a polished bar mirror and offers you her hand to kiss. You shake it instead. \"Close enough,\" she says. \"For now.\"";
   case NinthThroneCaptains.AURELIAN:return "Aurelian presses his seal to the bottom of a contract you were not aware you were signing. \"Our arrangement is recorded,\" he says. \"I keep very good records.\"";
   case NinthThroneCaptains.THRONE:return "\"The Ninth Throne returns to your service,\" says Valeria. \"As previously agreed,\" adds Aurelian.";
   case NinthThroneCaptains.JILL:return "\"Back to the Regnant, then,\" says Jill. \"Somebody has to keep it pointed at the enemy.\"";
   case NinthThroneCaptains.JACK:return "\"Iron Majesty's still in one piece? Good,\" says Jack. \"Let's keep it that way.\"";
   default:return null;
  }
 }

 // ---- queue -----------------------------------------------------------------------------------------------------------
 static List<String> queue(){NinthThroneCaptains.Memo m=NinthThroneCaptains.memo();if(m.scenes==null)m.scenes=new ArrayList<String>();return m.scenes;}
 public static void queue(String id){List<String> q=queue();if(!q.contains(id))q.add(id);}
 static String next(){List<String> q=queue();return q.isEmpty()?null:q.get(0);}
 static void done(String id){queue().remove(id);}

 static PersonAPI person(String key){
  if(key==null)return null;
  if(key.equals("valeria"))return LegendRecruitment.state(NinthThroneCaptains.VALERIA).person;
  if(key.equals("aurelian"))return LegendRecruitment.state(NinthThroneCaptains.AURELIAN).person;
  if(key.equals("throne"))return LegendRecruitment.state(NinthThroneCaptains.THRONE).person;
  if(key.equals("jill"))return LegendRecruitment.state(NinthThroneCaptains.JILL).person;
  if(key.equals("jack"))return LegendRecruitment.state(NinthThroneCaptains.JACK).person;
  Plugin.Officer o=key.equals("jill_mate")?NinthThroneCaptains.crew(NinthThroneCaptains.VALERIA):key.equals("jack_mate")?NinthThroneCaptains.crew(NinthThroneCaptains.AURELIAN):null;
  return o==null?null:o.person;
 }

 /** Plays one queued scene. The scene leaves the queue when it opens, so a crash or reload never loops it. */
 public static class SceneDialog implements InteractionDialogPlugin {
  private final String id;private final Page[] pages;private int page;private transient InteractionDialogAPI dialog;
  public SceneDialog(String id){this.id=id;this.pages=script(id);}
  public void init(InteractionDialogAPI d){dialog=d;done(id);show();}
  private void show(){
   dialog.getOptionPanel().clearOptions();
   if(page>=pages.length){dialog.dismiss();return;}
   Page p=pages[page];PersonAPI a=person(p.first),b=person(p.second);
   if(a!=null)dialog.getVisualPanel().showPersonInfo(a,true);
   if(b!=null)dialog.getVisualPanel().showSecondPerson(b);else dialog.getVisualPanel().hideSecondPerson();
   for(String line:p.lines){int bar=line.indexOf('|');dialog.getTextPanel().addPara(bar<0?line:line.substring(0,bar)+": "+line.substring(bar+1));}
   dialog.getOptionPanel().addOption(p.option,"next");
  }
  public void optionSelected(String text,Object data){page++;show();}
  public void advance(float amount){}
  public void optionMousedOver(String text,Object data){}
  public void backFromEngagement(EngagementResultAPI result){}
  public Object getContext(){return null;}
  public Map<String,MemoryAPI> getMemoryMap(){return new HashMap<String,MemoryAPI>();}
 }
}
