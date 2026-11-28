package legendaryhulls;
import kete.fo.*;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.characters.OfficerDataAPI;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;
/** One persistent journal; progression is independent of recruitment mission flags. */
public class CaptainConversations extends BaseIntelPlugin implements CrewIntelContent {
 /** Temporarily disabled in Intel while conversations are reworked; saved progress is retained. */
 public static boolean intelVisible(){return false;}
 public boolean isHidden(){return true;}
 static final String KEY="lh_captain_conversations_v1";
 int[] completed=new int[3],battles=new int[3];boolean[] ready=new boolean[3];
 int[][] choices={{-1,-1,-1},{-1,-1,-1},{-1,-1,-1}};
 boolean listed;
 public static CaptainConversations get(){Map<String,Object> data=Global.getSector().getPersistentData();Object old=data.get(KEY);if(!(old instanceof CaptainConversations)){old=new CaptainConversations();data.put(KEY,old);}return (CaptainConversations)old;}
 public static Set<Integer> aboard(){Set<Integer> ids=new HashSet<Integer>();CampaignFleetAPI p=Global.getSector().getPlayerFleet();if(p!=null)for(OfficerDataAPI o:p.getFleetData().getOfficersCopy()){int i=CaptainRoster.index(o.getPerson());if(i>=0&&LegendRecruitment.recruited(i))ids.add(i);}return ids;}
 static boolean hasCast(int a,Set<Integer> ids){for(int i:ConversationText.CAST[a])if(!ids.contains(i))return false;return true;}
 static int required(int stage){return stage==0?0:stage==1?1:2;}
 public static void refresh(){
  if(Global.getSector()==null||Global.getSector().getPlayerFleet()==null)return;
  CaptainConversations log=get();Set<Integer> ids=aboard();boolean notify=false;
  for(int a=0;a<3;a++)if(log.completed[a]<3&&hasCast(a,ids)&&log.battles[a]>=required(log.completed[a])&&!log.ready[a]){log.ready[a]=true;notify=true;}
  if(!log.listed){for(boolean value:log.ready)if(value){Global.getSector().getIntelManager().addIntel(log);log.listed=true;break;}}
  if(intelVisible()&&notify&&Global.getSector().getCampaignUI()!=null)Global.getSector().getCampaignUI().addMessage("A captain conversation is available. Open Command Crew > Recruit / promote in Intel.");
 }
 public static int stage(int arc){if(Global.getSector()==null)return 0;Object old=Global.getSector().getPersistentData().get(KEY);return old instanceof CaptainConversations?((CaptainConversations)old).completed[arc]:0;}
 public static boolean debugUnlock(int arc){if(!LegendSettings.debugMode()||arc<0||arc>=3||!hasCast(arc,aboard()))return false;CaptainConversations log=get();if(log.completed[arc]>=3)return false;log.battles[arc]=required(log.completed[arc]);refresh();return log.ready[arc];}
 public boolean available(int arc){return arc>=0&&arc<3&&completed[arc]<3&&ready[arc]&&hasCast(arc,aboard());}
 public boolean complete(int arc,int scene,int choice){if(!available(arc)||completed[arc]!=scene||choice<0||choice>1)return false;choices[arc][scene]=choice;completed[arc]++;battles[arc]=0;ready[arc]=false;return true;}
 public int unreadCount(){int n=0;for(int a=0;a<3;a++)if(completed[a]<3&&ready[a])n++;return n;}
 public boolean isNew(){return intelVisible()&&unreadCount()>0;}
 public String getName(){int n=unreadCount();return "Captain Conversations"+(n>0?" [NEW: "+n+"]":"");}
 static void portraitLine(TooltipMakerAPI t,String encoded){int who=speaker(encoded);LegendaryCaptains.loadPortrait(who);TooltipMakerAPI row=t.beginImageWithText(LegendaryCaptains.portrait(who),48);row.addPara(display(encoded),0);t.addImageWithText(8);}
 static void playerLine(TooltipMakerAPI t,String text){String portrait=Global.getSector().getPlayerPerson().getPortraitSprite();if(portrait==null){t.addPara("You: "+text,5);return;}TooltipMakerAPI row=t.beginImageWithText(portrait,48);row.addPara("You: "+text,0);t.addImageWithText(8);}

 public String getIcon(){return "graphics/hullmods/lh_ledger.png";}
 public boolean hasSmallDescription(){return true;}
 public Set<String> getIntelTags(SectorMapAPI map){Set<String> t=new HashSet<String>();t.add("Personal");return t;}
 public void createIntelInfo(TooltipMakerAPI t,ListInfoMode mode){t.addPara(getName(),0);int n=0;for(int a=0;a<3;a++)if(available(a))n++;t.addPara(n+" conversations available",5);}
 public void createSmallDescription(TooltipMakerAPI t,float width,float height){describeInHub(t,width,height,null);}
 public void describeInHub(TooltipMakerAPI t,float width,float height,CrewButtons buttons){
  if(!intelVisible())return;
  t.addPara("Private discussions and records from your notable captains. Conversations wait until you choose to hear them. Completed transcripts remain here.",10);
  Set<Integer> ids=aboard();
  for(int a=0;a<3;a++){
   if(completed[a]==0&&!hasCast(a,ids)&&!ready[a])continue;
   t.addSectionHeading((available(a)?"NEW - ":"")+ConversationText.ARC[a],Alignment.MID,10);
   if(completed[a]<3){if(available(a))CrewButtons.add(buttons,t,"NEW - Hear: "+ConversationText.TITLES[a][completed[a]],Integer.valueOf(a),width,24,5);
    else if(!hasCast(a,ids))t.addPara("Waiting for all participants to return to your officer roster.",5);
    else t.addPara("Continue serving together: "+Math.max(0,required(completed[a])-battles[a])+" more shared combat engagements. All participants must deploy and survive.",5);
   }else t.addPara("Conversation arc complete.",5);
   for(int n=0;n<completed[a];n++){
    t.addSectionHeading("READ - "+ConversationText.TITLES[a][n],Alignment.MID,10);
    for(String line:ConversationText.lines(a,n))portraitLine(t,line);
    int c=choices[a][n];if(c>=0&&c<2){playerLine(t,ConversationText.CHOICES[a][n][c]);portraitLine(t,ConversationText.ANSWERS[a][n][c]);}
   }
  }
 }
 static int speaker(String line){return Integer.parseInt(line.substring(0,line.indexOf('|')));}
 static String words(String line){return line.substring(line.indexOf('|')+1);}
 static String display(String line){return CaptainRoster.NAMES[speaker(line)]+": "+words(line);}
 public boolean doesButtonHaveConfirmDialog(Object id){return false;}
 public void buttonPressConfirmed(Object id,IntelUIAPI ui){if(!intelVisible())return;if(!(id instanceof Integer))return;int a=(Integer)id;if(!available(a))return;CampaignFleetAPI p=Global.getSector().getPlayerFleet();if(p.getBattle()!=null)return;ui.showDialog(p,new ConversationDialog(a,completed[a]));}
}

