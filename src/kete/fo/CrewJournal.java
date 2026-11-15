package kete.fo;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;
import java.util.*;
public class CrewJournal extends BaseIntelPlugin {
 public String getName(){for(int i=0;i<5;i++)if(NamedCrew.storyReady(i)&&!NamedCrew.memo().read[i])return "Crew journal [NEW]";return NamedCrew.memo().phase[2]==1?"Crew journal - Yara Sen mission active":"Crew journal";}
 public String getIcon(){return NamedCrew.portrait(0);}public boolean hasLargeDescription(){return true;}
 public SectorEntityToken getMapLocation(SectorMapAPI map){return NamedCrew.memo().phase[2]==1?NamedCrew.memo().yaraSite:null;}
 public Set<String> getIntelTags(SectorMapAPI map){Set<String> tags=super.getIntelTags(map);tags.add("Personal");if(NamedCrew.memo().phase[2]==1)tags.add("Missions");return tags;}
 public void createSmallDescription(TooltipMakerAPI t,float w,float h){OfficerRow.text(t,"Named first officers, commissions and personal conversations.",0);if(NamedCrew.memo().phase[2]==1)OfficerRow.text(t,"Yara's commission: travel to Sen's Silent Outpost and restore the archive recorder. No deadline.",5);}
 public void createLargeDescription(CustomPanelAPI p,float w,float h){TooltipMakerAPI t=p.createUIElement(w-12,h,true);if(NamedCrew.memo().phase[2]==1)OfficerRow.text(t,"Active commission: restore Yara's archive recorder. Destination: "+NamedCrewMissionIntel.destination()+" See Yara Sen - The Silent Outpost in Missions for the map button.",5);for(int i=0;i<5;i++){Plugin.Officer o=NamedCrew.officer(i);if(o==null)continue;OfficerRow.describe(t,o,48,w-32);OfficerRow.text(t,NamedCrew.BIO[i],5);OfficerRow.text(t,"Signature: "+NamedCrew.SKILL[i]+" — "+NamedCrew.EFFECT[i],5);if(NamedCrew.memo().read[i]){t.addSectionHeading(CrewStoryDialog.TITLE[i]+" — transcript",Alignment.MID,10);CrewStoryDialog.transcript(t,i);}else if(NamedCrew.storyReady(i))t.addButton("NEW: "+CrewStoryDialog.TITLE[i],Integer.valueOf(i),w-40,24,6);else OfficerRow.text(t,"Conversation available when assigned to the ship commanded by "+legendaryhulls.CaptainRoster.NAMES[NamedCrew.CAPTAIN[i]]+".",5);}p.addUIElement(t).inTL(0,0);}
 public boolean doesButtonHaveConfirmDialog(Object id){return false;}
 public void buttonPressConfirmed(Object id,final IntelUIAPI ui){if(id instanceof Integer&&NamedCrew.storyReady((Integer)id)&&Global.getSector().getPlayerFleet().getBattle()==null){CrewStoryDialog story=new CrewStoryDialog((Integer)id);story.setClose(new Runnable(){public void run(){ui.updateUIForItem(CrewJournal.this);}});ui.showDialog(Global.getSector().getPlayerFleet(),story);}}
}
