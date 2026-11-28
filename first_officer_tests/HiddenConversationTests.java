package kete.fo;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.comm.*;
import legendaryhulls.CaptainConversations;
/** Existing saved conversations must stay stored but have no Intel entry or action. */
public class HiddenConversationTests extends CrewHubTests {
 public static void main(String[] args) {try{
  setup();resetHub();
  SectorAPI previous=Global.getSector();
  CaptainConversations journal=new CaptainConversations();
  Global.setSector(proxy(SectorAPI.class,(n,t,a)->n.equals("getIntelManager")?proxy(IntelManagerAPI.class,(mn,mt,ma)->mn.equals("getIntel")?(((Class)ma[0]).isInstance(journal)?Arrays.asList(journal):Collections.emptyList()):null):DossierRecruitmentTests.invoke(previous,n,t,a)));
  ok(!CrewIntelView.records().containsValue(journal),"Existing captain journal excluded from hub records");
  CrewBoard board=new CrewBoard();board.openReport(journal);
  ok(board.rosterState().selectedReport==null,"Saved captain journal cannot reopen as a report");
  labels.clear();CrewIntelView.index(new Tip().api,500,new CrewButtons(()->true,id->{}));
  ok(!labels.contains("Conversations"),"Conversation heading removed");
  ok(!new CrewBoard().getName().contains("conversations"),"Intel label has no unread conversation badge");
  Plugin.Officer officer=person("Hidden",Role.SCIENCE);CrewHistory.recruited(officer);
  CrewHistory.Entry saved=CrewHistory.add("hidden-test","conversation","Hidden transcript",Arrays.asList(CrewHistory.id(officer)),Arrays.asList("Secret saved line"),null,false);
  CrewHistory.record(officer,"battle","Visible battle","Visible service record","visible-test");
  CrewRosterView.State state=new CrewRosterView.State();state.diaryFilter="conversation";
  CrewRosterView view=new CrewRosterView(board,state);
  java.lang.reflect.Field buttonsField=CrewRosterView.class.getDeclaredField("buttons");buttonsField.setAccessible(true);buttonsField.set(view,new CrewButtons(()->true,id->{}));
  labels.clear();view.diary(new Tip().api,officer,500);
  ok("all".equals(state.diaryFilter),"Old conversation filter reset");
  ok(!labels.contains("Hidden transcript")&&!labels.contains("Secret saved line"),"Saved transcripts hidden from diary");
  ok(labels.contains("Visible battle"),"Ordinary service history retained");
  ok(CrewHistory.state().entries.get("hidden-test")==saved,"Conversation save data retained");
  view.action("roster:conversation:0",null);view.action("roster:dossierStory:0",null);
  ok(true,"Stale crew conversation callbacks ignored");
  labels.clear();journal.describeInHub(new Tip().api,500,600,null);journal.buttonPressConfirmed(Integer.valueOf(0),null);
  ok(labels.isEmpty()&&!journal.isNew(),"Direct captain rendering and launch disabled");
  System.out.println("PASS: "+checks+" hidden conversation checks");
  }catch(Exception e){throw new RuntimeException(e);}
 }
}
