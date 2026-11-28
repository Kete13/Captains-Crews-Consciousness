package kete.fo;
import java.util.*;
import java.util.function.BooleanSupplier;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;
/** One index for the mod's missions and captain conversations; underlying records stay alive. */
final class CrewIntelView {
 static Map<String,BaseIntelPlugin> records(){
  Map<String,BaseIntelPlugin> result=new LinkedHashMap<String,BaseIntelPlugin>();
  if(Global.getSector()==null||Global.getSector().getIntelManager()==null)return result;
  for(Class type:new Class[]{DossierQuestIntel.class,DossierMissionIntel.class,NamedCrewMissionIntel.class,legendaryhulls.LegendIntel.class,legendaryhulls.HeroUpgradeIntel.class,legendaryhulls.CaptainConversations.class}){
   for(IntelInfoPlugin item:Global.getSector().getIntelManager().getIntel(type)){
    BaseIntelPlugin card=(BaseIntelPlugin)item;if(card.isEnded())continue;
    String base=type.getName()+":"+((CrewIntelContent)card).getName(),key=base;int duplicate=1;while(result.containsKey(key))key=base+":"+(duplicate++);
    result.put(key,card);
   }
  }
  for(DossierCrew.Definition definition:DossierCrew.DEFINITIONS){DossierCrew.Record record=DossierCrew.record(definition.id);if(record.accepted&&record.intel!=null&&!record.intel.isEnded()&&!result.containsValue(record.intel))result.put(DossierMissionIntel.class.getName()+":"+record.intel.getName(),record.intel);}
  for(DossierCrew.Definition definition:DossierCrew.DEFINITIONS){DossierCrew.Record r=DossierCrew.record(definition.id);if(r.quest!=null&&r.questIntel!=null&&!result.containsValue(r.questIntel))result.put(DossierQuestIntel.class.getName()+":"+definition.id,r.questIntel);}
  if(NamedCrew.memo().yaraIntel!=null&&!NamedCrew.memo().yaraIntel.isEnded()&&!result.containsValue(NamedCrew.memo().yaraIntel))result.put(NamedCrewMissionIntel.class.getName(),NamedCrew.memo().yaraIntel);
  // Hidden cards may be absent from a filtered manager view; saved mission state is authoritative.
  for(int index=0;index<legendaryhulls.CaptainRoster.NAMES.length;index++){legendaryhulls.LegendState state=legendaryhulls.LegendRecruitment.state(index);if((state.known||state.phase>legendaryhulls.LegendState.AVAILABLE)&&state.intel!=null&&!state.intel.isEnded()&&!result.containsValue(state.intel))result.put(legendaryhulls.LegendIntel.class.getName()+":"+state.intel.getName(),state.intel);}
  for(legendaryhulls.HeroUpgrades.Record upgrade:legendaryhulls.HeroUpgrades.records().values())if(upgrade.intel!=null&&!upgrade.intel.isEnded()&&!result.containsValue(upgrade.intel))result.put(legendaryhulls.HeroUpgradeIntel.class.getName()+":"+upgrade.intel.getName(),upgrade.intel);
  for(Iterator<BaseIntelPlugin> it=result.values().iterator();it.hasNext();){
   BaseIntelPlugin card=it.next();
   if(!CrewMissionActions.accepted(card)||inactiveUpgrade(card))it.remove();
  }
  return result;
 }
 // A collected stage stays in saved history, but is no longer an active mission.
 static boolean inactiveUpgrade(BaseIntelPlugin card){
  if(!(card instanceof legendaryhulls.HeroUpgradeIntel))return false;
  legendaryhulls.HeroUpgrades.Record r=legendaryhulls.HeroUpgrades.record(((legendaryhulls.HeroUpgradeIntel)card).captain);
  return r==null||r.phase==legendaryhulls.HeroUpgradeProgress.DONE||r.phase==legendaryhulls.HeroUpgradeProgress.WAITING;
 }
 static int group(BaseIntelPlugin card){return card instanceof legendaryhulls.CaptainConversations?1:card instanceof DossierQuestIntel||card instanceof DossierMissionIntel||card instanceof NamedCrewMissionIntel||card instanceof legendaryhulls.LegendIntel||card instanceof legendaryhulls.HeroUpgradeIntel?0:2;}
 static boolean completed(BaseIntelPlugin card){return !(card instanceof legendaryhulls.HeroUpgradeIntel)&&group(card)==0&&card.getIntelTags(null).contains("Completed");}
 static String distance(BaseIntelPlugin card){SectorEntityToken target=CrewMissionMap.location(card);if(target==null&&card instanceof legendaryhulls.HeroUpgradeIntel)return "";if(target==null)return group(card)==0?"Destination unavailable":"";if(Global.getSector().getPlayerFleet()==null||Global.getSector().getPlayerFleet().getLocationInHyperspace()==null||target.getLocationInHyperspace()==null)return "Distance unavailable";return String.format(java.util.Locale.ROOT,"%.1f LY",com.fs.starfarer.api.util.Misc.getDistanceLY(Global.getSector().getPlayerFleet(),target));}
 static void index(TooltipMakerAPI t,float w,CrewButtons buttons){Map<String,BaseIntelPlugin> records=records();String[] headings={"Missions","Conversations"};for(int group=0;group<headings.length;group++){t.addSectionHeading(headings[group],Alignment.MID,8);int count=0;for(Map.Entry<String,BaseIntelPlugin> entry:records.entrySet()){if(group(entry.getValue())!=group||completed(entry.getValue()))continue;count++;missionRow(t,w,buttons,entry);if(entry.getValue() instanceof legendaryhulls.LegendIntel){String status=((legendaryhulls.LegendIntel)entry.getValue()).getStatusSummary();if(status!=null&&!status.isEmpty())OfficerRow.text(t,status,2);}if(entry.getValue() instanceof legendaryhulls.HeroUpgradeIntel)OfficerRow.text(t,((legendaryhulls.HeroUpgradeIntel)entry.getValue()).status(),2);String range=distance(entry.getValue());if(!range.isEmpty())OfficerRow.text(t,range,2);}if(count==0)OfficerRow.text(t,"No "+headings[group].toLowerCase(java.util.Locale.ROOT)+" yet.",5);}}
 /** A button label that fits: long names are cut with an ellipsis (the full name is the heading of the page it opens). */
 static String fit(String name){return name==null?"":name.length()>44?name.substring(0,43).trim()+"\u2026":name;}
 static void missionRow(TooltipMakerAPI t,float w,CrewButtons buttons,Map.Entry<String,BaseIntelPlugin> entry){BaseIntelPlugin card=entry.getValue();String label=fit(((CrewIntelContent)card).getName());if(!CrewMissionActions.canRestart(card)){buttons.add(t,label,"roster:report:"+entry.getKey(),Math.max(80,w-14),28,5);return;}float width=Math.max(180,w-14);CustomPanelAPI row=Global.getSettings().createCustom(width,30,null);TooltipMakerAPI line=row.createUIElement(width,30,false);buttons.add(line,label,"roster:report:"+entry.getKey(),width-88,28,0).getPosition().inTL(0,0);buttons.add(line,"Restart","roster:restart:"+entry.getKey(),82,28,0).getPosition().inTL(width-82,0);row.addUIElement(line).inTL(0,0);row.updateUIElementSizeAndMakeItProcessInput(line);t.addCustom(row,5);}
 static boolean detail(String key,TooltipMakerAPI t,float w,float h,CustomPanelAPI panel,BooleanSupplier current,IntelUIAPI ui,CrewBoard board,CrewButtons navigation){
  BaseIntelPlugin card=records().get(key);if(!(card instanceof CrewIntelContent)||completed(card))return false;
  navigation.add(t,"Back to Recruitment & Missions","roster:reportsBack",Math.max(80,w-14),24,4);
  t.addSectionHeading(((CrewIntelContent)card).getName(),Alignment.MID,8);
  CrewButtons actions=new CrewButtons(current,id->{Object action=card instanceof legendaryhulls.CaptainConversations?Integer.valueOf(id):id;if("hub:map".equals(id)||"map".equals(id)||"nc_yara_map".equals(id)){board.locateMission(card,ui);}else if(ui!=null){card.buttonPressConfirmed(action,ui);if(!"map".equals(id)&&!"nc_yara_map".equals(id)&&!"speak".equals(id)&&!"contact".equals(id)&&!(card instanceof legendaryhulls.CaptainConversations)&&!(card instanceof legendaryhulls.HeroUpgradeIntel))ui.updateUIForItem(board);}});
  actions.attach(panel);((CrewIntelContent)card).describeInHub(t,w,h,actions);
  return true;
 }
 private CrewIntelView(){}
}






