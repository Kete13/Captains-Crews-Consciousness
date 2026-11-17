package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.characters.*;
import com.fs.starfarer.api.fleet.*;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;
import java.util.*;
public class Manager extends BaseIntelPlugin {
 private int generation;private Plugin.Officer selected;private String message="";private boolean portraitMode;private transient PortraitGrid portraitGrid;
 public String getName(){return "Command Crew";}
 public String getIcon(){return Global.getSettings().getSkillSpec("helmsmanship").getSpriteName();}
 public boolean hasLargeDescription(){return true;}
 public boolean isHidden(){return true;}
 public Set<String> getIntelTags(SectorMapAPI map){Set<String> tags=super.getIntelTags(map);tags.add("Fleet log");tags.add("Personal");return tags;}
 public void createSmallDescription(TooltipMakerAPI t,float w,float h){OfficerRow.text(t,"Recruit, assign and customise Command Crew. "+Plugin.state().roster.size()+" on payroll.",0);}
 private void button(TooltipMakerAPI t,String label,String id,float w){t.addButton(label,id,w-24,24,5);}
 private void officer(TooltipMakerAPI t,Plugin.Officer o,float width){OfficerRow.describe(t,o,48,width);}
 private List<String> portraits(){FactionAPI faction=selected==null?Global.getSector().getPlayerFaction():selected.person.getFaction();return OfficerPortraits.available(faction,null);}
 public void createLargeDescription(CustomPanelAPI panel,float w,float h){CrewBoard hub=CrewHub.ensure();if(hub!=null){hub.openRoster();hub.createLargeDescription(panel,w,h);}}
 public boolean doesButtonHaveConfirmDialog(Object id){return "dismiss".equals(id);}
 public void createConfirmationPrompt(Object id,TooltipMakerAPI t){OfficerRow.text(t,"Permanently dismiss this Command Crew member?",0);}
 public void buttonPressConfirmed(Object data,IntelUIAPI ui){CrewBoard hub=CrewHub.ensure();if(hub!=null){hub.openRoster();String id=String.valueOf(data);if(id.startsWith("manage:"))hub.openOfficer(id.substring(7));ui.selectItem(hub);}}
}
