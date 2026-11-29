package kete.fo;
import java.nio.file.*;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.combat.BattleCreationContext;
import legendaryhulls.*;

/** Hero mission enemies never retreat; the captain's debrief dialog opens once, only when it is safe, and says where to go. */
public class MissionFinishTests extends HeroDepartureTests {
 static int shown;static boolean busy;static boolean battle;
 static void ui(){
  final CampaignUIAPI ui=proxy(CampaignUIAPI.class,(n,t,a)->{if(n.equals("isShowingDialog"))return busy;if(n.equals("showInteractionDialog")){shown++;return true;}return null;});
  final CampaignFleetAPI fleet=proxy(CampaignFleetAPI.class,(n,t,a)->n.equals("getBattle")&&battle?proxy(BattleAPI.class,(x,y,z)->null):null);
  final com.fs.starfarer.api.campaign.SectorAPI original=Global.getSector();
  Global.setSector(proxy(SectorAPI.class,(n,t,a)->n.equals("getCampaignUI")?ui:n.equals("getPlayerFleet")?fleet:n.equals("getEconomy")?null:DossierRecruitmentTests.invoke(original,n,t,a)));
 }
 public static void main(String[] args){try{run();System.out.println("PASS: "+checks+" mission finish checks");}catch(Exception e){throw new RuntimeException(e);}}
 static void run()throws Exception{
  setup();sector();
  // 1. The battle context the mission dialog hands to the game forbids AI retreat.
  BattleCreationContext bcc=new BattleCreationContext(null,null,null,null);
  ok(bcc.aiRetreatAllowed,"the game allows AI retreat by default");
  LegendDialog.noRetreat().battleContextCreated(null,bcc);
  ok(!bcc.aiRetreatAllowed,"mission opposition may not retreat");
  String dialog=new String(Files.readAllBytes(Paths.get("src/legendaryhulls/LegendDialog.java")),"UTF-8");
  ok(dialog.contains("cfg.delegate=noRetreat();"),"every mission battle starts with the no-retreat delegate");
  // 2. The debrief notice.
  int h=3;
  ok(LegendDebriefNotice.where(h).contains("any port"),"with no rendezvous market the captain says any bar");
  LegendState s=LegendRecruitment.state(h);s.phase=LegendState.RETURN;s.debriefPending=true;
  ui();
  CampaignFleetAPI player=Global.getSector().getPlayerFleet();
  busy=true;LegendDebriefNotice.advance(player);ok(shown==0&&s.debriefPending,"nothing opens while a dialog is up, and the notice stays owed");
  busy=false;battle=true;LegendDebriefNotice.advance(player);ok(shown==0&&s.debriefPending,"nothing opens during a battle");
  battle=false;LegendDebriefNotice.advance(player);ok(shown==1&&!s.debriefPending,"the notice opens once when the screen is clear");
  LegendDebriefNotice.advance(player);ok(shown==1,"it is not repeated");
  s.debriefPending=true;s.phase=LegendState.RECRUITED;LegendDebriefNotice.advance(player);ok(shown==1&&!s.debriefPending,"a recruited captain needs no notice");
  String rec=new String(Files.readAllBytes(Paths.get("src/legendaryhulls/LegendRecruitment.java")),"UTF-8");
  ok(rec.contains("s.phase=LegendState.RETURN;s.debriefPending=true;"),"finishing a mission owes the notice");
  ok(rec.contains("LegendDebriefNotice.advance(player);"),"the campaign script offers the notice");
 }
}
