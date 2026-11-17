package kete.fo;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;
/** A durable commission card, including the final recruitment encounter. */
public class DossierMissionIntel extends BaseIntelPlugin implements CrewIntelContent {
 public boolean isHidden(){return true;}
 public final String who;public DossierMissionIntel(String who){this.who=who;}
 static String status(DossierCrew.Record r){return r.refused?"Declined":r.joined?(r.recruitedThroughMission?"Completed":"Recruited separately"):"Active";}
 public String getName(){return DossierCrew.def(who).title+" ["+status(DossierCrew.record(who))+"]";}
 public String getIcon(){return DossierCrew.portrait(who);}
 public SectorEntityToken getMapLocation(SectorMapAPI map){SectorEntityToken site=DossierCrew.record(who).site;return site!=null&&!site.isExpired()?site:null;}
 public Set<String> getIntelTags(SectorMapAPI map){Set<String> tags=super.getIntelTags(map);DossierCrew.Record r=DossierCrew.record(who);tags.add(r.refused||r.joined?"Completed":"Missions");tags.add("Personal");return tags;}
 public void createSmallDescription(TooltipMakerAPI t,float w,float h){describeInHub(t,w,h,null);}
 public void describeInHub(TooltipMakerAPI t,float w,float h,CrewButtons buttons){DossierCrew.Definition d=DossierCrew.def(who);DossierCrew.Record r=DossierCrew.record(who);TooltipMakerAPI header=t.beginImageWithText(getIcon(),64);OfficerRow.text(header,d.name,0);OfficerRow.text(header,d.intro,5);t.addImageWithText(5);
  if(r.refused)OfficerRow.text(t,"Recruitment declined. This commission is closed.",5);
  else if(r.joined)OfficerRow.text(t,r.recruitedThroughMission?"Commission complete. The specialist has joined your Command Crew roster.":"The specialist was recruited separately. This commission was not completed.",5);
  else if(DossierMissions.ready(who)){OfficerRow.text(t,"Objectives complete. Speak with "+d.name+" to recruit them.",5);CrewButtons.add(buttons,t,"Speak with the specialist","speak",w-10,24,5);}
  else{org.json.JSONObject stage=DossierMissions.stage(who);if(stage!=null){OfficerRow.text(t,"Step "+(r.stage+1)+" / "+d.stages.length()+": "+stage.optString("title"),5);OfficerRow.text(t,stage.optString("objective"),5);if(r.battleWon)OfficerRow.text(t,"The opposition has been resolved. Return to the objective marker to continue.",5);}
   SectorEntityToken site=getMapLocation(null);if(site!=null){StarSystemAPI system=site.getStarSystem();OfficerRow.text(t,"Destination: "+site.getName()+(system==null?"":" in "+system.getName())+". Interact with the rendezvous to continue. No deadline.",5);CrewButtons.add(buttons,t,"Show destination on map","map",w-10,24,5);}else{OfficerRow.text(t,"Destination unavailable. Request updated coordinates; your progress is preserved.",5);CrewButtons.add(buttons,t,"Update coordinates","restore",w-10,24,5);}}
  OfficerRow.text(t,"Signature: "+d.signature+". "+d.effect,6);
 }
 public boolean doesButtonHaveConfirmDialog(Object id){return false;}
 public void buttonPressConfirmed(Object id,final IntelUIAPI ui){if("map".equals(id)&&getMapLocation(null)!=null)ui.showOnMap(getMapLocation(null));else if("restore".equals(id)){DossierMissions.restore(who);ui.updateUIForItem(CrewHub.ensure());}else if("speak".equals(id)&&DossierMissions.ready(who)&&Global.getSector().getPlayerFleet().getBattle()==null){DossierDialog encounter=new DossierDialog(who,false);encounter.closed=()->ui.updateUIForItem(CrewHub.ensure());ui.showDialog(Global.getSector().getPlayerFleet(),encounter);}}
}
