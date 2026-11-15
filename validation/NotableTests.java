package legendaryhulls;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.characters.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.ui.IntelUIAPI;
import com.fs.starfarer.api.impl.campaign.OfficerLevelupPluginImpl;
public class NotableTests extends GroupTests {
 static class Build {
  Set<String> tags=new HashSet<String>();Map<String,Float> skills=new HashMap<String,Float>();int level,points;long xp;Mock stats,person;
  Build(){
   Mock dyn=new Mock(com.fs.starfarer.api.util.DynamicStatsAPI.class);dyn.put("getMod",new Call(){public Object run(Object[] a){return new com.fs.starfarer.api.combat.StatBonus();}});
   stats=new Mock(MutableCharacterStatsAPI.class);stats.put("getDynamic",dyn.proxy).put("getLevel",new Call(){public Object run(Object[] a){return level;}}).put("setLevel",new Call(){public Object run(Object[] a){level=(Integer)a[0];return null;}}).put("getXP",new Call(){public Object run(Object[] a){return xp;}}).put("setXP",new Call(){public Object run(Object[] a){xp=(Long)a[0];return null;}}).put("getPoints",new Call(){public Object run(Object[] a){return points;}}).put("setPoints",new Call(){public Object run(Object[] a){points=(Integer)a[0];return null;}});
   stats.put("getSkillLevel",new Call(){public Object run(Object[] a){Float v=skills.get(a[0]);return v==null?0f:v;}}).put("setSkillLevel",new Call(){public Object run(Object[] a){skills.put((String)a[0],((Number)a[1]).floatValue());return null;}});
   stats.put("getSkillsCopy",new Call(){public Object run(Object[] a){List<MutableCharacterStatsAPI.SkillLevelAPI> out=new ArrayList<MutableCharacterStatsAPI.SkillLevelAPI>();for(final String id:skills.keySet()){Mock sl=new Mock(MutableCharacterStatsAPI.SkillLevelAPI.class);try{Mock spec=new Mock(MutableCharacterStatsAPI.SkillLevelAPI.class.getMethod("getSkill").getReturnType());spec.put("getId",id);sl.put("getSkill",spec.proxy);}catch(Exception e){throw new RuntimeException(e);}out.add((MutableCharacterStatsAPI.SkillLevelAPI)sl.proxy);}return out;}});
   person=new Mock(PersonAPI.class);person.put("getStats",stats.proxy).put("hasTag",new Call(){public Object run(Object[] a){return tags.contains(a[0]);}}).put("addTag",new Call(){public Object run(Object[] a){tags.add((String)a[0]);return null;}});
  }
  PersonAPI api(){return (PersonAPI)person.proxy;}
 }
 public static void main(String[] args){
  setup();people();
  for(int i=0;i<46;i++){
   Build b=new Build();CaptainRoster.initialize(b.api(),i);int n=0,elite=0;for(String key:b.skills.keySet())if(!key.equals(CaptainRoster.SKILL_ID[i])&&b.skills.get(key)>0){n++;if(b.skills.get(key)>1)elite++;}
   yes(b.level==CaptainRoster.startingLevel(i),"level follows mission rating");yes(n==b.level,"ordinary skill count equals officer level");yes(elite==CaptainRoster.startingElites(i),"elite skill count scales with difficulty");yes(b.skills.get(CaptainRoster.SKILL_ID[i])==1f,"signature remains additional");yes(b.xp==new OfficerLevelupPluginImpl().getXPForLevel(b.level),"starting XP matches actual level");
   b.xp+=100;CaptainRoster.initialize(b.api(),i);yes(b.xp==new OfficerLevelupPluginImpl().getXPForLevel(b.level)+100,"reinitializing preserves earned XP");
  }
  for(int i:new int[]{2,4,29,32,13})yes(CaptainRoster.startingLevel(i)==(i==2?3:i==4?4:i==29?5:i==32?6:7),"all five difficulty bands represented");
  Build old=new Build();old.tags.add(CaptainRoster.TAG+2);old.level=6;old.xp=new OfficerLevelupPluginImpl().getXPForLevel(6);for(String key:CaptainRoster.SKILLS[2])old.skills.put(key,1f);CaptainRoster.initialize(old.api(),2);yes(old.level==3&&old.tags.contains(CaptainRoster.LEVEL_TAG),"untouched old level-six build migrates once");int ordinary=0;for(String key:old.skills.keySet())if(!key.equals(CaptainRoster.SKILL_ID[2])&&old.skills.get(key)>0)ordinary++;yes(ordinary==3,"migration removes excess old skills");old.level=4;old.xp+=500;CaptainRoster.initialize(old.api(),2);yes(old.level==4,"trained migrated captain not reset");
  Build trained=new Build();trained.tags.add(CaptainRoster.TAG+2);trained.level=6;trained.xp=new OfficerLevelupPluginImpl().getXPForLevel(6)+1000;CaptainRoster.initialize(trained.api(),2);yes(trained.level==6&&trained.xp==new OfficerLevelupPluginImpl().getXPForLevel(6)+1000,"old captain with earned XP keeps level and XP");
  // The intel overlay can report a dialog open: the button must still invoke the Intel UI dialog API.
  final List<OfficerDataAPI> officers=new ArrayList<OfficerDataAPI>();for(int i:new int[]{2,29}){Mock o=new Mock(OfficerDataAPI.class);o.put("getPerson",LegendRecruitment.state(i).person);officers.add((OfficerDataAPI)o.proxy);LegendRecruitment.state(i).phase=LegendState.RECRUITED;}
  Mock fd=new Mock(FleetDataAPI.class);fd.put("getOfficersCopy",officers);player.put("getFleetData",fd.proxy);Mock campaignUI=new Mock(CampaignUIAPI.class);campaignUI.put("isShowingDialog",true);sector.put("getCampaignUI",campaignUI.proxy);
  CaptainConversations.refresh();CaptainConversations journal=CaptainConversations.get();final int[] opened={0};Mock ui=new Mock(IntelUIAPI.class);ui.put("showDialog",new Call(){public Object run(Object[] a){yes(a[1] instanceof ConversationDialog,"button opens correct conversation plugin");opened[0]++;return null;}});
  journal.buttonPressConfirmed(Integer.valueOf(0),(IntelUIAPI)ui.proxy);yes(opened[0]==1,"Hear works while intel reports a dialog open");yes(!journal.doesButtonHaveConfirmDialog(0),"Hear does not need confirmation");
  player.put("getBattle",new Mock(BattleAPI.class).proxy);journal.buttonPressConfirmed(0,(IntelUIAPI)ui.proxy);yes(opened[0]==1,"actual battle still blocks dialogue");
  System.out.println("PASS: "+checks+" notable-captain assertions: 41 starting builds, migrations, XP preservation and intel-button regression.");
 }
}
