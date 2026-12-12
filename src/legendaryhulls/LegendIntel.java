package legendaryhulls;
import kete.fo.*;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;
public class LegendIntel extends BaseIntelPlugin implements CrewIntelContent {
 public boolean isHidden(){return true;}
 private final int index;public LegendIntel(int i){index=i;}
 public int missionIndex(){return index;}
 public String getName(){return HeroGroups.name(index)+" - "+CaptainRoster.TITLE[index];}
 public String getIcon(){LegendaryCaptains.loadPortrait(index);return LegendaryCaptains.portrait(index);}
 public boolean hasSmallDescription(){return true;}
 public void createIntelInfo(TooltipMakerAPI t,ListInfoMode mode){t.addPara(getName(),0f);t.addPara(status(),5f);}
 public String getStatusSummary(){return status();}
 String statusText(){return status();}
 private String status(){
  LegendState s=LegendRecruitment.state(index);
  if(index==7&&LegendRecruitment.recruited(7)&&!LegendRecruitment.recruited(8))return "Esme has joined. Darius can be recruited at any bar.";
  if(s.betrayed)return "Recruitment permanently forfeited.";
  if(HeroGroups.group(index)>=0&&s.phase>=LegendState.READY)return HeroGroups.allRecruited(index)?"All available group members recruited.":"Commission complete. Remaining group members await recruitment at any bar.";
  if(s.departed)return "Left your service. They may turn up at a bar, willing to be rehired.";
  if(s.phase==LegendState.RECRUITED)return "Recruited.";
  if(s.phase==LegendState.READY)return "Job done. Meet "+CaptainRoster.NAMES[index]+" at "+LegendRecruitment.barText(index)+" to have them join you.";
  if(s.phase==LegendState.RETURN)return "Go to "+LegendRecruitment.barText(index)+" and speak with "+CaptainRoster.NAMES[index]+".";
  if(s.phase==LegendState.ACTIVE&&index==28&&s.records==2)return "Evacuate prisoners — 20 fuel required";
  if(s.phase==LegendState.ACTIVE&&FiveMissions.isNew(index)&&(s.records==2||index==27&&s.records==4))return "Battle complete — return to the objective";
  if(s.phase==LegendState.ACTIVE&&VossMission.is(index)&&s.records==5)return "Battle complete — return to the Last Meridian";
  if(s.phase==LegendState.ACTIVE)return "Active: "+LegendRecruitment.where(index,s)+".";
  return LegendRecruitment.locked(index)?"Contact lost for now.":"Offer not yet accepted.";
 }
 public void createSmallDescription(TooltipMakerAPI t,float width,float height){describeInHub(t,width,height,null);}
 public void describeInHub(TooltipMakerAPI t,float width,float height,CrewButtons buttons){
  LegendState s=LegendRecruitment.state(index);
  t.addSectionHeading("Current status",Alignment.MID,4);t.addPara(status(),5f);
  t.addPara(CaptainRoster.INTRO[index],10f);
  t.addSectionHeading("What you need to do",Alignment.MID,10f);t.addPara(LegendRecruitment.instructions(index),5f);
  if(CaptainText.hasItem(index)&&s.dataCore)t.addPara("In your possession: "+CaptainText.itemName(index)+".",5f);
  t.addSectionHeading("Reward",Alignment.MID,10f);
  if(HeroGroups.group(index)>=0)t.addPara(HeroGroups.reward(index),5f);else t.addPara(CaptainRoster.NAMES[index]+" joins your fleet, bringing "+HeroCampaign.NAME[index]+(index==7?". Darius Holt joins separately, bringing "+HeroCampaign.NAME[8]+".":"."),5f);
  if(getMapLocation(null)!=null&&!getMapLocation(null).isExpired())CrewButtons.add(buttons,t,"Show mission destination on map","map",width,24f,8f);
  t.addPara("There is no deadline.",10f);// Contact from Intel is only for taking the offer. Once accepted, the captain is met in person (a bar) to finish, and the dialog just repeated this page.
  if(s.phase==LegendState.AVAILABLE&&!s.betrayed&&!LegendRecruitment.locked(index))CrewButtons.add(buttons,t,"Contact "+HeroGroups.name(index),"contact",width,24f,10f);
 }
 public void buttonPressConfirmed(Object id,IntelUIAPI ui){if("map".equals(id)&&getMapLocation(null)!=null&&!getMapLocation(null).isExpired()){ui.showOnMap(getMapLocation(null));}else if("contact".equals(id)){SectorEntityToken origin=LegendRecruitment.state(index).origin;LegendDialog dialog=new LegendDialog(index,false);dialog.setClose(()->ui.updateUIForItem(CrewHub.ensure()),true);ui.showDialog(origin==null?Global.getSector().getPlayerFleet():origin,dialog);}}
 public SectorEntityToken getMapLocation(SectorMapAPI map){LegendState s=LegendRecruitment.state(index);return s.phase==LegendState.ACTIVE?s.objective:s.origin;}
 public Set<String> getIntelTags(SectorMapAPI map){Set<String> tags=new HashSet<String>();LegendState s=LegendRecruitment.state(index);boolean finished=s.betrayed||(HeroGroups.group(index)>=0?HeroGroups.allRecruited(index):s.phase==LegendState.RECRUITED);if(index==7&&!LegendRecruitment.recruited(8))finished=false;tags.add(finished?"Completed":"Missions");if(!s.betrayed&&s.phase>=LegendState.ACTIVE&&s.phase<LegendState.RECRUITED)tags.add("Accepted");return tags;}
}

