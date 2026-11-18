package kete.fo;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;

/** Personal quest card participates in the existing Command Crew mission index. */
public class DossierQuestIntel extends BaseIntelPlugin implements CrewIntelContent {
 public final String who;public DossierQuestIntel(String who){this.who=who;}
 public boolean isHidden(){return true;}
 public String getName(){return DossierQuests.title(who)+(DossierCrew.record(who).quest==null?(DossierCrew.record(who).questCancelled?" [Closed]":" [Completed]"):" [Personal quest]");}
 public String getIcon(){return DossierCrew.portrait(who);}
 public SectorEntityToken getMapLocation(SectorMapAPI map){SectorEntityToken site=DossierCrew.record(who).site;return DossierCrew.record(who).quest!=null&&site!=null&&!site.isExpired()?site:null;}
 public Set<String> getIntelTags(SectorMapAPI map){Set<String> tags=super.getIntelTags(map);tags.add(DossierCrew.record(who).quest==null?"Completed":"Missions");tags.add("Personal");return tags;}
 public void createSmallDescription(TooltipMakerAPI t,float w,float h){describeInHub(t,w,h,null);}
 public void describeInHub(TooltipMakerAPI t,float w,float h,CrewButtons buttons){DossierCrew.Record r=DossierCrew.record(who);TooltipMakerAPI head=t.beginImageWithText(getIcon(),64);OfficerRow.text(head,DossierCrew.def(who).name,0);t.addImageWithText(5);if(r.quest==null){OfficerRow.text(t,r.questCancelled?"Expedition closed after the specialist left. No final reward was granted.":"Expedition complete. Read the preserved conversations and outcome in Officer Roster > Service Diary.",5);return;}org.json.JSONObject step=DossierQuests.step(who);if(step!=null){OfficerRow.text(t,"Step "+(r.questStage+1)+" / "+DossierQuests.steps(who).length()+": "+step.optString("title"),5);OfficerRow.text(t,step.optString("objective"),5);OfficerRow.text(t,"Required supplies: "+step.optInt("supplies",0)+". No deadline.",5);}SectorEntityToken site=getMapLocation(null);if(site!=null){OfficerRow.text(t,"Destination: "+site.getName()+" in "+site.getStarSystem().getName()+". Travel there and interact to continue.",5);CrewButtons.add(buttons,t,"Show destination on map","map",w-10,24,5);}else CrewButtons.add(buttons,t,"Restore destination coordinates","restore",w-10,24,5);}
 public boolean doesButtonHaveConfirmDialog(Object id){return false;}
 public void buttonPressConfirmed(Object id,IntelUIAPI ui){if("map".equals(id)&&getMapLocation(null)!=null)ui.showOnMap(getMapLocation(null));else if("restore".equals(id)){DossierQuests.restore(who);ui.updateUIForItem(CrewHub.ensure());}}
}
