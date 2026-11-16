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
 private int generation;private Plugin.Officer selected;private String message="";private boolean portraitMode;private PortraitGrid portraitGrid;
 public String getName(){return "Command Crew";}
 public String getIcon(){return Global.getSettings().getSkillSpec("helmsmanship").getSpriteName();}
 public boolean hasLargeDescription(){return true;}
 public boolean isHidden(){return false;}
 public Set<String> getIntelTags(SectorMapAPI map){Set<String> tags=super.getIntelTags(map);tags.add("Fleet log");tags.add("Personal");return tags;}
 public void createSmallDescription(TooltipMakerAPI t,float w,float h){OfficerRow.text(t,"Recruit, assign and customise Command Crew. "+Plugin.state().roster.size()+" on payroll.",0);}
 private void button(TooltipMakerAPI t,String label,String id,float w){t.addButton(label,id,w-24,24,5);}
 private void officer(TooltipMakerAPI t,Plugin.Officer o,float width){OfficerRow.describe(t,o,48,width);}
 private List<String> portraits(){FactionAPI faction=selected==null?Global.getSector().getPlayerFaction():selected.person.getFaction();return OfficerPortraits.available(faction,null);}
 public void createLargeDescription(CustomPanelAPI panel,float w,float h){final int current=++generation;final IntelUIAPI intel=panel.getIntelUI();final float contentWidth=w-32;if(portraitGrid!=null){portraitGrid.dispose();portraitGrid=null;}TooltipMakerAPI t=panel.createUIElement(w-8,h,!portraitMode);Plugin.State s=Plugin.state();t.addSectionHeading("Command Crew",Alignment.MID,0);
  if(message!=null&&!message.isEmpty())OfficerRow.text(t,message,8);
  if(selected!=null&&!s.roster.contains(selected))selected=null;
  if(portraitMode&&selected!=null){final Plugin.Officer target=selected;List<String> choices=portraits();OfficerRow.text(t,"Choose a portrait for "+selected.person.getNameString()+". Click to select; scroll to browse. The current portrait has a green border.",6);button(t,"Return to officer","closePortrait",w);if(choices.isEmpty())OfficerRow.text(t,"This faction has no portraits available.",8);else portraitGrid=new PortraitGrid(t,w-32,Math.max(88,h-110),choices,()->target.person.getPortraitSprite(),path->{if(!portraitMode||selected!=target||!Plugin.state().roster.contains(target))return;try{Global.getSettings().loadTexture(path);target.person.setPortraitSprite(path);}catch(Exception ex){Global.getLogger(Manager.class).warn("Portrait unavailable",ex);}});panel.addUIElement(t).inTL(0,0);return;}
  TooltipMakerAPI backControl=null;
  if(selected!=null){TooltipMakerAPI back=panel.createUIElement(104,28,false);back.setActionListenerDelegate((data,source)->{if(intel!=null&&generation==current)buttonPressConfirmed("back",intel);});back.addButton("Back","back",100,24,0);backControl=back;t.addSpacer(8);officer(t,selected,contentWidth);OfficerRow.text(t,selected.story==null?selected.role.background:selected.story,6);OfficerRow.text(t,"Recruited via: "+selected.source+". Salary: "+(int)Plugin.salary+" credits/month.",5);
   OfficerRow.text(t,"Portrait choices use this officer's faction pool, including compatible portrait packs.",5);
   OfficerRow.text(t,"Advancement: "+selected.advancement+" / 2. Each step adds 10% of the original bonus. Salary stays "+(int)Plugin.salary+" credits/month.",5);

   {FleetMemberAPI old=Plugin.member(selected.ship);OfficerRow.text(t,old==null?"In reserve":("Assigned to "+old.getShipName()+" | Captain: "+IntelCards.captain(old)),8);
    float actionWidth=(contentWidth-16)/3,start=t.getHeightSoFar();ButtonAPI portrait=t.addButton("Change portrait","portraits",actionWidth,24,5);ButtonAPI unassign=t.addButton("Unassign to reserve","unassign",actionWidth,24,0);unassign.getPosition().rightOfTop(portrait,8);ButtonAPI dismiss=t.addButton("Dismiss permanently","dismiss",actionWidth,24,0);dismiss.getPosition().rightOfTop(unassign,8);t.setHeightSoFar(start+34);
    t.addSectionHeading("Assign to ship",Alignment.MID,10).getPosition().inTL(0,start+44);t.setHeightSoFar(start+68);Plugin.Officer target=selected;IntelCards.ships(t,target,contentWidth,id->{if(intel!=null&&generation==current&&selected==target)buttonPressConfirmed(id,intel);});}

  }else{
   OfficerRow.text(t,"Departments: red Command and Tactics; gold Engineering; blue Science and Intelligence; green Navigation; purple Operations and Logistics; silver Medical and Personnel.",6);
   OfficerRow.text(t,"Three Command Crew per ship, with one officer per category (border colour); a captain is required. Department colour identifies the role group. Fleet support uses only the strongest active provider per role. Every recruited officer costs "+(int)Plugin.salary+" credits/month, including reserves. Bonuses pause when a captain is removed or a ship leaves the active fleet.",8);
   t.addSectionHeading("Promotion recommendations",Alignment.MID,12);if(s.promotions.isEmpty())OfficerRow.text(t,"No pending recommendations.",5);for(Plugin.Officer o:s.promotions){officer(t,o,contentWidth);OfficerRow.text(t,o.story,3);button(t,"Promote to Command Crew","promote:"+o.person.getId(),w);button(t,"Decline recommendation","decline:"+o.person.getId(),w);}
   t.addSectionHeading("Officer event journal",Alignment.MID,12);if(s.officerEvents.isEmpty())OfficerRow.text(t,"No officer events yet.",5);for(String entry:s.officerEvents)OfficerRow.text(t,entry,3);
   t.addSectionHeading("Recent advancements",Alignment.MID,12);if(s.advancementHistory.isEmpty())OfficerRow.text(t,"No advancements yet. Assigned officers can improve twice through relevant activities.",5);for(String entry:s.advancementHistory)OfficerRow.text(t,entry,3);
   t.addSectionHeading("Your officers - monthly payroll "+(int)(s.roster.size()*Plugin.salary)+" credits",Alignment.MID,12);if(s.roster.isEmpty())OfficerRow.text(t,"No Command Crew recruited yet.",5);for(Plugin.Officer o:s.roster)IntelCards.roster(t,o,contentWidth,()->{if(intel!=null&&generation==current)buttonPressConfirmed("manage:"+o.person.getId(),intel);});
   t.addSectionHeading("Recruitment",Alignment.MID,12);com.fs.starfarer.api.campaign.econ.MarketAPI market=Plugin.currentMarket();if(Plugin.marketAllowed(market)){OfficerRow.text(t,"Port personnel office: "+market.getName()+". Candidates refresh monthly.",5);for(Plugin.Officer o:Plugin.pool("market:"+market.getId(),market.getFaction(),6)){officer(t,o,contentWidth);button(t,"Recruit - "+(int)Plugin.salary+" credits/month","hire:"+o.person.getId(),w);}}else OfficerRow.text(t,"Dock at a populated market for port personnel listings. Specialists also appear in bars and through military contacts. Captains may recommend promotions after a victory.",5);
   t.addSectionHeading("Active fleet support",Alignment.MID,12);for(Plugin.Officer provider:FleetSupport.leaders().values()){OfficerRow.bonus(t,provider.person.getNameString()+" - "+provider.role.title+": ",FleetSupport.bonus(provider),4);OfficerRow.traits(t,provider,2,false);}
   OfficerRow.text(t,"Optional training adds 10% of the original bonus on matching faction-family, escort, heavy, carrier or expedition hulls. Affinity is separate from advancement and never fills another role.",8);t.addSectionHeading("Positions and bonuses",Alignment.MID,12);for(Role r:Role.recruitable())OfficerRow.bonus(t,r.title+": ",r.bonus,5);
  }
  panel.addUIElement(t).inTL(0,0);if(backControl!=null)panel.addUIElement(backControl).inTR(12,2);
 }
 public boolean doesButtonHaveConfirmDialog(Object id){return "dismiss".equals(id);}
 public void createConfirmationPrompt(Object id,TooltipMakerAPI t){OfficerRow.text(t,"Permanently dismiss this Command Crew member?",0);}
 public void buttonPressConfirmed(Object data,IntelUIAPI ui){String id=String.valueOf(data);message="";Plugin.State s=Plugin.state();
  if("back".equals(id)){selected=null;portraitMode=false;}else if("portraits".equals(id)){portraitMode=true;}else if("closePortrait".equals(id))portraitMode=false;
  else if("unassign".equals(id)&&selected!=null){CaptainCrew.unassign(selected);Plugin.sync(true);}else if("dismiss".equals(id)&&selected!=null){s.roster.remove(selected);selected=null;Plugin.sync(true);}
  else if(id.startsWith("manage:")){for(Plugin.Officer o:s.roster)if(o.person.getId().equals(id.substring(7))){selected=o;portraitMode=false;}}
  else if(id.startsWith("ship:")&&selected!=null){String error=Plugin.assign(selected,Plugin.member(id.substring(5)));message=error==null?"Assignment updated.":error;}
  else if(id.startsWith("hire:")){com.fs.starfarer.api.campaign.econ.MarketAPI m=Plugin.currentMarket();if(Plugin.marketAllowed(m)){List<Plugin.Officer> p=Plugin.pool("market:"+m.getId(),m.getFaction(),6);for(Plugin.Officer o:new ArrayList<Plugin.Officer>(p))if(o.person.getId().equals(id.substring(5)))Plugin.recruit(o,p);}else message="Dock at a populated market to recruit.";}
  else if(id.startsWith("promote:")||id.startsWith("decline:")){String key=id.substring(id.indexOf(':')+1);for(Plugin.Officer o:new ArrayList<Plugin.Officer>(s.promotions))if(o.person.getId().equals(key)){if(id.startsWith("promote:"))Plugin.recruit(o,s.promotions);else s.promotions.remove(o);}}
  ui.updateUIForItem(this);
 }
}
