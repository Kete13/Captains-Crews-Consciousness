package kete.fo;
import java.util.*;
import java.util.function.BooleanSupplier;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;
/** One index for the mod's missions, reports and captain conversations; underlying records stay alive. */
final class CrewIntelView {
 static Map<String,BaseIntelPlugin> records(){
  Map<String,BaseIntelPlugin> result=new LinkedHashMap<String,BaseIntelPlugin>();
  if(Global.getSector()==null||Global.getSector().getIntelManager()==null)return result;
  for(Class type:new Class[]{DossierMissionIntel.class,NamedCrewMissionIntel.class,legendaryhulls.LegendIntel.class,legendaryhulls.CaptainConversations.class,DossierDiscoveryIntel.class,OfficerSiteReport.class,OfficerFleetReport.class,DossierNotice.class,OfficerEventIntel.class}){
   for(IntelInfoPlugin item:Global.getSector().getIntelManager().getIntel(type)){
    BaseIntelPlugin card=(BaseIntelPlugin)item;if(card.isEnded())continue;
    String base=type.getName()+":"+((CrewIntelContent)card).getName(),key=base;int duplicate=1;while(result.containsKey(key))key=base+":"+(duplicate++);
    result.put(key,card);
   }
  }
  // Hidden cards may be absent from a filtered manager view; saved mission state is authoritative.
  for(int index=0;index<legendaryhulls.CaptainRoster.NAMES.length;index++){legendaryhulls.LegendState state=legendaryhulls.LegendRecruitment.state(index);if((state.known||state.phase>legendaryhulls.LegendState.AVAILABLE)&&state.intel!=null&&!state.intel.isEnded()&&!result.containsValue(state.intel))result.put(legendaryhulls.LegendIntel.class.getName()+":"+state.intel.getName(),state.intel);}
  return result;
 }
 static void index(TooltipMakerAPI t,float w,CrewButtons buttons){
  t.addSectionHeading("Missions, reports & conversations",Alignment.MID,5);
  Map<String,BaseIntelPlugin> records=records();if(records.isEmpty())OfficerRow.text(t,"No crew missions or reports yet.",5);
  for(Map.Entry<String,BaseIntelPlugin> entry:records.entrySet())buttons.add(t,((CrewIntelContent)entry.getValue()).getName()+(entry.getValue() instanceof legendaryhulls.LegendIntel?" — "+((legendaryhulls.LegendIntel)entry.getValue()).getStatusSummary():""),"roster:report:"+entry.getKey(),Math.max(80,w-14),28,5);
 }
 static boolean detail(String key,TooltipMakerAPI t,float w,float h,CustomPanelAPI panel,BooleanSupplier current,IntelUIAPI ui,CrewBoard board,CrewButtons navigation){
  BaseIntelPlugin card=records().get(key);if(!(card instanceof CrewIntelContent))return false;
  navigation.add(t,"Back to recruitment & reports","roster:reportsBack",Math.max(80,w-14),24,4);
  t.addSectionHeading(((CrewIntelContent)card).getName(),Alignment.MID,8);
  CrewButtons actions=new CrewButtons(current,id->{Object action=card instanceof legendaryhulls.CaptainConversations?Integer.valueOf(id):id;if("hub:map".equals(id)){SectorEntityToken location=card.getMapLocation(null);if(ui!=null&&location!=null&&!location.isExpired())ui.showOnMap(location);}else if(ui!=null){card.buttonPressConfirmed(action,ui);if(!"map".equals(id)&&!"nc_yara_map".equals(id)&&!"speak".equals(id)&&!"contact".equals(id)&&!(card instanceof legendaryhulls.CaptainConversations))ui.updateUIForItem(board);}});
  actions.attach(panel);((CrewIntelContent)card).describeInHub(t,w,h,actions);
  if(card instanceof OfficerSiteReport||card instanceof OfficerFleetReport){SectorEntityToken location=card.getMapLocation(null);if(location!=null&&!location.isExpired())actions.add(t,"Show report location on map","hub:map",Math.max(80,w-14),24,5);}
  return true;
 }
 private CrewIntelView(){}
}
