package legendaryhulls;
import java.awt.Color;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;
/** The visible Intel entry for one recruitment mission: "Recruitment - X". It sits on the Intel map and lists progress, the opposition fleet and the next stage. The hidden LegendIntel still feeds the fleet management view. */
public class RecruitmentIntel extends BaseIntelPlugin {
 private final int index;
 public RecruitmentIntel(int i){index=i;}
 public int missionIndex(){return index;}
 /** True once there is nothing left to do for this contact. */
 public static boolean finished(int index){
  LegendState s=LegendRecruitment.state(index);
  boolean done=s.betrayed||(HeroGroups.group(index)>=0?HeroGroups.allRecruited(index):s.phase==LegendState.RECRUITED);
  if(index==7&&!LegendRecruitment.recruited(8))done=false;
  return done;
 }
 /** Adds the card for every known, unfinished mission that lacks one (new contacts, and saves from before the cards existed). */
 public static void sync(boolean quiet){
  for(int i=0;i<CaptainRoster.NAMES.length;i++){
   try{
    if(i!=LegendRecruitment.job(i))continue;
    LegendState s=LegendRecruitment.state(i);
    if(s==null||!s.known||s.card!=null||finished(i))continue;
    s.card=new RecruitmentIntel(i);Global.getSector().getIntelManager().addIntel(s.card,quiet);
   }catch(RuntimeException ex){kete.fo.Safe.fail("RecruitmentIntel.sync",ex);}
  }
 }
 public String getName(){return "Recruitment - "+HeroGroups.name(index);}
 public String getIcon(){LegendaryCaptains.loadPortrait(index);return LegendaryCaptains.portrait(index);}
 public boolean isHidden(){return !LegendRecruitment.state(index).known;}
 public boolean hasSmallDescription(){return true;}
 public String getSortString(){return "Recruitment "+HeroGroups.name(index);}
 private String status(){return new LegendIntel(index).statusText();}
 public String getStatusSummary(){return status();}
 public void createIntelInfo(TooltipMakerAPI info,ListInfoMode mode){
  info.addPara(getName(),getTitleColor(mode),0f);
  info.addPara(status(),Misc.getGrayColor(),3f);
 }
 public void createSmallDescription(TooltipMakerAPI t,float width,float height){
  LegendState s=LegendRecruitment.state(index);
  Color hl=Misc.getHighlightColor();
  t.addSectionHeading("Progress",Alignment.MID,4f);
  t.addPara(status(),5f);
  if(!finished(index)){
   t.addSectionHeading("What you need to do",Alignment.MID,10f);
   t.addPara(LegendRecruitment.instructions(index),5f);
   String associates=CaptainGroups.associates(index);if(associates!=null)t.addPara(associates,5f);
  }
  CampaignFleetAPI f=s.opposition;
  if(f!=null&&f.isAlive()&&f.getContainingLocation()!=null&&s.phase==LegendState.ACTIVE){
   t.addSectionHeading("Opposition",Alignment.MID,10f);
   String where=f.getStarSystem()!=null?f.getStarSystem().getNameWithLowercaseType():"hyperspace";
   t.addPara(f.getName()+" ("+f.getFaction().getDisplayName()+"), "+f.getFleetData().getNumMembers()+" ships, holding position in "+where+".",5f,hl,f.getName());
   List<FleetMemberAPI> ships=f.getFleetData().getMembersListCopy();
   if(!ships.isEmpty()){int cols=Math.min(ships.size(),8);int rows=(ships.size()+cols-1)/cols;t.addShipList(cols,rows,40f,Misc.getBasePlayerColor(),ships,5f);}
  }
  SectorEntityToken at=getMapLocation(null);
  if(!finished(index)&&at!=null&&!at.isExpired()){
   t.addSectionHeading(s.phase==LegendState.ACTIVE?"Next stage":"Meeting point",Alignment.MID,10f);
   t.addPara(s.phase==LegendState.ACTIVE?LegendRecruitment.where(index,s):LegendRecruitment.where(index),5f);
   addGenericButton(t,width,"Show on map","map");
  }
  t.addPara("There is no deadline.",Misc.getGrayColor(),10f);
 }
 public void buttonPressConfirmed(Object id,IntelUIAPI ui){
  if("map".equals(id)){SectorEntityToken at=getMapLocation(null);if(at!=null&&!at.isExpired())ui.showOnMap(at);}
 }
 public SectorEntityToken getMapLocation(SectorMapAPI map){
  LegendState s=LegendRecruitment.state(index);
  if(s.phase==LegendState.ACTIVE&&s.objective!=null&&!s.objective.isExpired())return s.objective;
  if(s.phase==LegendState.RETURN||s.phase==LegendState.READY){MarketAPI m=LegendRecruitment.rendezvous(index);if(m!=null&&m.getPrimaryEntity()!=null)return m.getPrimaryEntity();}
  return s.origin;
 }
 public Set<String> getIntelTags(SectorMapAPI map){
  Set<String> tags=new HashSet<String>();
  if(finished(index))return tags; // a completed recruitment leaves every category (Missions, Accepted, Completed and Fleet management)
  tags.add("Missions");
  tags.add(kete.fo.FleetCommandIntel.SECTION); // also listed under Fleet management, with the other Command Crew items
  LegendState s=LegendRecruitment.state(index);
  if(!s.betrayed&&s.phase>=LegendState.ACTIVE&&s.phase<LegendState.RECRUITED)tags.add("Accepted");
  return tags;
 }
 protected void advanceImpl(float amount){
  super.advanceImpl(amount);
  try{if(finished(index)&&!isEnded()){LegendRecruitment.state(index).card=null;endImmediately();}}catch(RuntimeException ex){kete.fo.Safe.fail("RecruitmentIntel.advance",ex);}
 }
}
