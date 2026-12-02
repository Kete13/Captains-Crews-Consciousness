package legendaryhulls;
import java.util.Random;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
/**
 * Introductory commissions for the Ninth Throne captains. Explicit stages on the persisted records field, as with
 * Voss, so a retreat, a revisit or a reload never skips or repeats one.
 *
 * Valeria, The Coronation Heist: 0 at the courier (force or bluff), 1 fighting the escort, then the generic return.
 * Aurelian, Powder and Patience: 0 at the depot (deliver the cells), 1 cells delivered (withdraw on schedule),
 * 2 fighting the pursuit squadron, then the generic return.
 */
public final class NinthThroneMissions {
 private NinthThroneMissions(){}
 /** Chance that the pirate-transponder bluff gets the regalia without a fight. */
 public static final float BLUFF_CHANCE=0.5f;
 public static boolean is(int i){return NinthThroneCaptains.is(i);}
 private static void para(InteractionDialogAPI d,String t){d.getTextPanel().addPara(t);}
 private static void opt(InteractionDialogAPI d,String t,String id){d.getOptionPanel().addOption(t,id);}

 /** Opposition fleet: Valeria's courier escort flies independent colours; Aurelian's pursuers are the warlord's pirates. */
 public static String faction(int i){return i==NinthThroneCaptains.VALERIA?"independent":"pirates";}
 public static String fleetName(int i){return i==NinthThroneCaptains.VALERIA?"Collector's courier escort":"Warlord's pursuit squadron";}
 public static String[][] slots(int i){
  if(i==NinthThroneCaptains.VALERIA)return new String[][]{{"hammerhead_Balanced"},{"enforcer_Balanced"},{"wolf_Assault","lasher_Assault"},{"mule_Standard"}};
  return new String[][]{{"enforcer_Balanced"},{"hammerhead_Balanced"},{"lasher_Assault"},{"lasher_Assault","wolf_Assault"}};
 }

 public static boolean show(int i,LegendState s,InteractionDialogAPI d){
  if(!is(i))return false;
  if(s.opposition!=null){
   para(d,i==NinthThroneCaptains.VALERIA?"The courier's escort has formed up between you and the regalia. A retreat leaves the commission active."
    :"The warlord's pursuit squadron is closing on your fleet. A retreat leaves the commission active.");
   opt(d,i==NinthThroneCaptains.VALERIA?"Break the escort (starts a battle)":"Turn and fight the pursuers (starts a battle)","engage");
   opt(d,"Leave for now","leave");return true;
  }
  if(i==NinthThroneCaptains.VALERIA){
   if(s.records==0){
    para(d,CaptainText.SITE[i]);
    para(d,"Valeria's instructions were brief: \"Take it. I do not care how, as long as nothing is scratched.\"");
    opt(d,"Board the courier by force (starts a battle with the escort)","nt_force");
    opt(d,"Hail the escort on a pirate transponder and bluff your way aboard","nt_bluff");
   }else para(d,CaptainText.SITE[i]);
  }else{
   if(s.records==0){
    para(d,CaptainText.SITE[i]);
    para(d,"Aurelian's cargo sits in your hold under a forged manifest: sealed fuel cells, each stamped with the warlord's own supplier mark. His plan gives you exactly twelve minutes after the handover.");
    opt(d,"Deliver the fuel cells under the forged manifest","nt_deliver");
   }else if(s.records==1){
    para(d,"The harbourmaster signs for the cells without opening a single one. Somewhere below the docking arms, Aurelian's timers have started.");
    opt(d,"Withdraw on schedule, exactly as the plan says","nt_withdraw");
   }else para(d,CaptainText.SITE[i]);
  }
  opt(d,"Leave for now","leave");return true;
 }

 public static boolean act(String id,int i,LegendState s,InteractionDialogAPI d){
  if(!is(i)||!id.startsWith("nt_")||s.phase!=LegendState.ACTIVE||s.opposition!=null)return false;
  if(i==NinthThroneCaptains.VALERIA&&s.records==0){
   if(id.equals("nt_force")){
    s.records=1;para(d,"Your fleet closes on the courier. Its escort breaks formation and turns to meet you.");
    LegendRecruitment.spawnEnemy(i);
   }else if(id.equals("nt_bluff")){
    if(new Random().nextFloat()<BLUFF_CHANCE){
     para(d,"The escort commander accepts your transponder, your story and, eventually, your boarding party. By the time anyone checks the manifest, the regalia is in your hold and the courier is drifting with its lights off.");
     LegendRecruitment.returned(i);
    }else{
     s.records=1;para(d,"\"That transponder was reported stolen a cycle ago.\" The escort commander cuts the channel and the escort moves to intercept.");
     LegendRecruitment.spawnEnemy(i);
    }
   }
  }else if(i==NinthThroneCaptains.AURELIAN){
   if(id.equals("nt_deliver")&&s.records==0){
    s.records=1;para(d,"The handover takes eleven minutes. Aurelian, listening on a relay, notes that this is one minute ahead of schedule and that he will be adjusting the plan accordingly.");
   }else if(id.equals("nt_withdraw")&&s.records==1){
    SectorEntityToken old=s.objective;
    StarSystemAPI sys=old==null?null:old.getStarSystem();
    SectorEntityToken next=sys==null?null:LegendRecruitment.beacon(sys,i,"Warlord's pursuit squadron",false);
    if(next==null){para(d,"Your navigator cannot plot a clean withdrawal yet. Try again shortly.");return true;}
    s.objective=next;LegendRecruitment.remove(old);s.records=2;
    para(d,"Your fleet is well clear when the depot goes up, one tank at a time and then all at once. The warlord's pursuit squadron is already burning after you.");
    LegendRecruitment.spawnEnemy(i);
   }
  }
  return true;
 }

 /** A battle win against the commission's opposition completes the job; a retreat leaves it in place. */
 public static boolean won(int i){
  if(!is(i))return false;
  LegendRecruitment.returned(i);
  return true;
 }

 public static String instructions(int i,LegendState s){
  String where=LegendRecruitment.where(i,s);
  if(i==NinthThroneCaptains.VALERIA){
   if(s.records==0)return "Intercept the collector's courier at "+where+". Take the regalia by force, or bluff past the escort with a pirate transponder.";
   return "Defeat the courier's escort at "+where+" and take the regalia. A retreat does not count.";
  }
  if(s.records==0)return "Deliver Aurelian's doctored fuel cells to the warlord's fuel depot at "+where+".";
  if(s.records==1)return "The cells are delivered. Withdraw from "+where+" on schedule.";
  return "Defeat the warlord's pursuit squadron at "+where+". A retreat does not count.";
 }
}
