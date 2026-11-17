package kete.fo;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;
/** A dedicated mission card, including for commissions accepted before this fix. */
public class NamedCrewMissionIntel extends BaseIntelPlugin implements CrewIntelContent {
 public boolean isHidden(){return true;}
 public String getName(){return "Yara Sen - The Silent Outpost";}
 public String getIcon(){return NamedCrew.portrait(2);}
 public SectorEntityToken getMapLocation(SectorMapAPI map){return NamedCrew.memo().yaraSite;}
 public Set<String> getIntelTags(SectorMapAPI map){Set<String> tags=super.getIntelTags(map);tags.add(NamedCrew.memo().phase[2]==2?"Completed":"Missions");tags.add("Personal");return tags;}
 public static String destination(){SectorEntityToken target=NamedCrew.memo().yaraSite;if(target==null)return "Coordinates temporarily unavailable; reopen this mission after loading your campaign.";StarSystemAPI system=target.getStarSystem();return target.getName()+" in "+(system==null?"the marked system":system.getName())+".";}
 public void createSmallDescription(TooltipMakerAPI t,float w,float h){describeInHub(t,w,h,null);}
 public void describeInHub(TooltipMakerAPI t,float w,float h,CrewButtons buttons){TooltipMakerAPI header=t.beginImageWithText(NamedCrew.portrait(2),64);OfficerRow.text(header,"Yara Sen - Science officer",0);OfficerRow.text(header,NamedCrew.memo().phase[2]==2?"Archive recovered. Yara has joined your Command Crew roster.":"Restore the isolated archive recorder at Sen's Silent Outpost.",5);t.addImageWithText(5);OfficerRow.text(t,"Destination: "+destination(),6);OfficerRow.text(t,"Interact with the outpost and choose 'Help Yara restore the isolated recorder'. No deadline, combat requirement or payment.",6);OfficerRow.text(t,"Reward: Yara joins with Patient Listener. Use Intel > Command Crew to assign her after recruitment.",6);if(NamedCrew.memo().yaraSite!=null)CrewButtons.add(buttons,t,"Show destination on map","nc_yara_map",Math.max(120,w-10),24,8);}
 public boolean doesButtonHaveConfirmDialog(Object id){return false;}
 public void buttonPressConfirmed(Object id,IntelUIAPI ui){if("nc_yara_map".equals(id)&&NamedCrew.memo().yaraSite!=null)ui.showOnMap(NamedCrew.memo().yaraSite);}
 public static void ensure(){if(Global.getSector()==null||NamedCrew.memo().phase[2]!=1)return;NamedCrew.Memo memo=NamedCrew.memo();if(memo.yaraIntel==null){memo.yaraIntel=new NamedCrewMissionIntel();memo.yaraIntel.setImportant(true);Global.getSector().getIntelManager().addIntel(memo.yaraIntel);} }
 public static void completed(){if(NamedCrew.memo().yaraIntel!=null){NamedCrew.memo().yaraIntel.setImportant(false);NamedCrew.memo().yaraIntel.endAfterDelay(7);}}
}
