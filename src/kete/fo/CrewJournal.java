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
 public void createSmallDescription(TooltipMakerAPI t,float w,float h){OfficerRow.text(t,"Named Command Crew, commissions and personal conversations.",0);if(NamedCrew.memo().phase[2]==1)OfficerRow.text(t,"Yara's commission: travel to Sen's Silent Outpost and restore the archive recorder. No deadline.",5);}
 public boolean isHidden(){return true;}
 public void createLargeDescription(CustomPanelAPI p,float w,float h){CrewBoard hub=CrewHub.ensure();if(hub!=null){hub.openRoster();hub.rosterState().detail=1;hub.createLargeDescription(p,w,h);}}
 public boolean doesButtonHaveConfirmDialog(Object id){return false;}
 public void buttonPressConfirmed(Object id,IntelUIAPI ui){CrewBoard hub=CrewHub.ensure();if(hub!=null){hub.openRoster();if(id instanceof Integer&&(Integer)id>=0&&(Integer)id<5&&NamedCrew.officer((Integer)id)!=null)hub.openOfficer(CrewHistory.id(NamedCrew.officer((Integer)id)));hub.rosterState().detail=1;ui.selectItem(hub);}}
}
