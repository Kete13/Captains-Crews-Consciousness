package legendaryhulls;
import kete.fo.Safe;
import java.util.*;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.combat.EngagementResultAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
/** Transient listener writes only counters into the persistent journal. */
public class ConversationCampaign extends BaseCampaignEventListener implements EveryFrameScript {
 float elapsed;transient EngagementResultAPI last;
 public ConversationCampaign(){super(false);}
 public boolean isDone(){return false;}public boolean runWhilePaused(){return false;}
 public void advance(float amount){
 try{if(Global.getSector().getPlayerFleet()==null||Global.getSector().getPlayerFleet().getBattle()!=null||Global.getSector().getCampaignUI().isShowingDialog())return;elapsed+=amount;if(elapsed<1)return;elapsed=0;CaptainConversations.refresh();
 }catch(Throwable lhFail){Safe.fail("ConversationCampaign.advance:12",lhFail);}
}
 public void reportPlayerEngagement(EngagementResultAPI result){
 try{
  if(result==null||result==last)return;last=result;
  EngagementResultForFleetAPI own=result.didPlayerWin()?result.getWinnerResult():result.getLoserResult();if(own==null)return;
  Set<FleetMemberAPI> lost=new HashSet<FleetMemberAPI>();lost.addAll(own.getDestroyed());lost.addAll(own.getDisabled());
  List<FleetMemberAPI> deployed=new ArrayList<FleetMemberAPI>(own.getDeployed());deployed.addAll(own.getRetreated());
  Set<Integer> survived=new HashSet<Integer>();for(FleetMemberAPI m:deployed)if(!lost.contains(m)){int i=CaptainRoster.index(m.getCaptain());if(i>=0&&LegendRecruitment.recruited(i))survived.add(i);}
  record(survived);
 
 }catch(Throwable lhFail){Safe.fail("ConversationCampaign.reportPlayerEngagement:13",lhFail);}
}
 static void record(Set<Integer> survived){CaptainConversations log=CaptainConversations.get();for(int a=0;a<3;a++)if(log.completed[a]>0&&log.completed[a]<3&&!log.ready[a]&&CaptainConversations.hasCast(a,survived))log.battles[a]=Math.min(2,log.battles[a]+1);}
}
