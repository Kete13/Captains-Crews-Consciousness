package legendaryhulls;
import com.fs.starfarer.api.campaign.*;
/**
 * Where the Compass Breaks: the recruitment commission for Commander Elian Voss (index 46). Explicit stages on the persisted
 * records field, so a retreat, a revisit or a reload can never skip or repeat one:
 * 0 abandoned survey probe, 1 the drifting Last Meridian, 2 the survey shuttle, 3 the anomalous beacon (starts the fight),
 * 4 defending the Meridian against the automated fleet, 5 back to Voss, 6 complete (the generic return and recruit flow takes over).
 */
public final class VossMission {
 public static final int VOSS=46;
 private static final String[] SITE={"Abandoned Survey Probe","The Last Meridian","Survey Shuttle","Anomalous Navigation Beacon","Anomalous Navigation Beacon","The Last Meridian"};
 private VossMission(){}
 public static boolean is(int i){return i==VOSS;}
 public static String siteName(int records){return SITE[Math.max(0,Math.min(SITE.length-1,records))];}
 private static void para(InteractionDialogAPI d,String t){d.getTextPanel().addPara(t);}
 private static void opt(InteractionDialogAPI d,String t,String id){d.getOptionPanel().addOption(t,id);}
 /** Replaces the objective marker: in a new remote system, or beside the old one. Keeps the old marker if no system is available. */
 static boolean move(LegendState s,String name,boolean newSystem){
  SectorEntityToken old=s.objective;
  StarSystemAPI sys=newSystem||old==null?LegendRecruitment.chooseSystem(VOSS):old.getStarSystem();
  if(sys==null)sys=LegendRecruitment.chooseSystem(VOSS);
  if(sys==null)return false;
  SectorEntityToken next=LegendRecruitment.beacon(sys,VOSS,name,false);
  if(next==null)return false;
  s.objective=next;LegendRecruitment.remove(old);return true;
 }
 public static boolean show(int i,LegendState s,InteractionDialogAPI d){
  if(!is(i))return false;
  if(s.opposition!=null){
   para(d,"Automated ships hold this approach. A retreat leaves the commission active.");
   opt(d,"Defend the Last Meridian against the automated fleet","engage");opt(d,"Leave for now","leave");return true;
  }
  switch(s.records){
   case 0:para(d,CaptainText.SITE[i]);opt(d,"Recover the expedition records","voss_records");break;
   case 1:
    para(d,"The Last Meridian drifts here, her armour scorched and half her sensor masts gone. A weathered woman in a navy survey coat answers your hail with a drawn sidearm on the open channel.");
    para(d,"\"Those are my records. Whoever sent you, they were meant to be erased. Tell me why I shouldn't scuttle this ship with you alongside it.\"");
    opt(d,"Tell her you only want the route found","voss_trust");break;
   case 2:
    para(d,"Voss has a condition. \"My survey shuttle went dark in this system when the beacons began to move. It carried the raw bearings. Bring it back and I will talk.\"");
    opt(d,"Recover the survey shuttle","voss_shuttle");break;
   case 3:
    para(d,"The shuttle's bearings point at a navigation beacon that should not be here. Its coordinates change each time your sensors resolve them.");
    opt(d,"Investigate the anomalous beacon (draws an automated fleet)","voss_beacon");break;
   case 4:para(d,"The automated fleet is still active around the beacon.");opt(d,"Face the automated fleet beside the Last Meridian","fight");break;
   case 5:
    para(d,"The automated ships are scrap. Voss watches the beacon's last signal blink out, then lowers her sidearm for the first time.");
    para(d,"\"Seventeen cycles. Nobody has ever come back with a bearing that held. Yours did.\"");
    opt(d,"Give her the recovered route fragment","voss_finish");break;
   default:para(d,CaptainText.SITE[i]);
  }
  opt(d,"Leave for now","leave");return true;
 }
 /** The battle is won only while stage 4 is active; a retreat leaves the opposition in place and the stage unchanged. */
 public static boolean won(int i){
  if(!is(i))return false;
  LegendState s=LegendRecruitment.state(i);
  if(s.records==5)return true;
  if(s.records!=4)return true;
  s.records=5;move(s,siteName(5),false);
  LegendRecruitment.discover(i);kete.fo.CrewMissionNotice.send(i);
  com.fs.starfarer.api.Global.getSector().getCampaignUI().addMessage("The automated fleet is broken. Return to the Last Meridian.");
  return true;
 }
 public static String instructions(int i,LegendState s){
  String where=LegendRecruitment.where(i,s);
  switch(s.records){
   case 0:return "Recover the expedition records from "+where+".";
   case 1:return "Follow the records' coordinates to the damaged Last Meridian at "+where+" and speak to Commander Voss.";
   case 2:return "Voss wants her survey shuttle back before she will trust you. Recover it at "+where+".";
   case 3:return "Investigate the anomalous beacon at "+where+". It will draw an automated fleet, and the Last Meridian will fight beside you.";
   case 4:return "Defend the Last Meridian against the automated fleet at "+where+". A retreat does not count.";
   case 5:return "The automated fleet is broken. Return to "+where+" and give Voss the route fragment.";
   default:return CaptainText.DONE[i];
  }
 }
 public static boolean act(String id,int i,LegendState s,InteractionDialogAPI d){
  if(!is(i)||!id.startsWith("voss_")||s.phase!=LegendState.ACTIVE||s.opposition!=null)return false;
  if(id.equals("voss_records")&&s.records==0){
   if(!move(s,siteName(1),true)){para(d,"The probe's records are corrupted past reading for now. Try again later.");return true;}
   s.records=1;para(d,"You pull what the probe still holds: a manifest of three vanished escorts and a string of coordinates that ends at an unlisted system. The new destination is marked on your map.");
  }else if(id.equals("voss_trust")&&s.records==1){
   if(!move(s,siteName(2),false)){para(d,"The channel drops before she answers. Try again later.");return true;}
   s.records=2;para(d,"\"The route, not the credit.\" She lowers the weapon a few degrees. \"Prove it.\" Her shuttle's last transponder ping is marked in this system.");
  }else if(id.equals("voss_shuttle")&&s.records==2){
   if(!move(s,siteName(3),false)){para(d,"The shuttle's recorder will not release its data yet. Try again later.");return true;}
   s.records=3;para(d,"The shuttle is intact, its recorder still counting seventeen cycles of silence. The bearings it holds lead to a beacon elsewhere in this system.");
  }else if(id.equals("voss_beacon")&&s.records==3){
   s.records=4;para(d,"The beacon's coordinates slip as you close. Dormant automated ships wake around it and open fire. The Last Meridian limps in beside you.");
   LegendRecruitment.spawnEnemy(i);
  }else if(id.equals("voss_finish")&&s.records==5){
   s.records=6;para(d,"Voss reads the bearing twice, then saves it somewhere she does not show you. \"Then we are going to need a better chart.\"");
   LegendRecruitment.returned(i);
  }
  return true;
 }
}
