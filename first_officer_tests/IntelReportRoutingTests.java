package kete.fo;

import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.comm.*;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;

/** Reuses the existing API/UI doubles to check saved reports and new notifications. */
public class IntelReportRoutingTests extends CrewHubTests {
 static void routing(){
  resetHub();SectorAPI before=Global.getSector();FleetCommand.World previous=FleetCommand.world;
  List<IntelInfoPlugin> saved=new ArrayList<IntelInfoPlugin>();List<SectorEntityToken> mapped=new ArrayList<SectorEntityToken>();int[] notices={0};
  IntelManagerAPI manager=proxy(IntelManagerAPI.class,(n,t,a)->{
   if(n.equals("getIntel")){List<IntelInfoPlugin> out=new ArrayList<IntelInfoPlugin>();for(IntelInfoPlugin item:saved)if(a.length==0||((Class)a[0]).isInstance(item))out.add(item);return out;}
   if(n.equals("addIntel")){saved.add((IntelInfoPlugin)a[0]);return null;}return null;
  });
  CampaignUIAPI campaign=proxy(CampaignUIAPI.class,(n,t,a)->{if(n.equals("addMessage"))notices[0]++;return null;});
  Global.setSector(proxy(SectorAPI.class,(n,t,a)->n.equals("getIntelManager")?manager:n.equals("getCampaignUI")?campaign:DossierRecruitmentTests.invoke(before,n,t,a)));
  FleetCommand.world=proxy(FleetCommand.World.class,(n,t,a)->n.equals("enabled")?false:n.equals("poiOpen")?true:null);
  try{
   boolean[] expired={false};StarSystemAPI system=proxy(StarSystemAPI.class,(n,t,a)->n.equals("getName")?"Test system":null);
   SectorEntityToken site=proxy(SectorEntityToken.class,(n,t,a)->n.equals("getName")?"Intercept site":n.equals("isExpired")?expired[0]:n.equals("getStarSystem")?system:null);
   SectorEntityToken position=proxy(SectorEntityToken.class,(n,t,a)->n.equals("getName")?"Last known position":null);
   OfficerSiteReport intercept=new OfficerSiteReport(site,"Intercept coordinates");OfficerFleetReport fleet=new OfficerFleetReport(position,"Fleet position, not live tracking");
   DossierDiscoveryIntel discovery=new DossierDiscoveryIntel("unit_k47_patch",position);
   Plugin.Officer officer=person("Contributor",Role.SCIENCE);
   OfficerEventIntel oldEvent=new OfficerEventIntel(officer,"Old contribution");DossierNotice oldNotice=new DossierNotice("unit_k47_patch","Old update");
   saved.addAll(Arrays.asList(intercept,fleet,discovery,oldEvent,oldNotice));
   PoiIntel.ensure();PoiIntel.ensure();ok(saved.stream().filter(c->c instanceof PoiIntel).count()==1,"POI report created once with Fleet Command off");
   PoiIntel poi=(PoiIntel)saved.stream().filter(c->c instanceof PoiIntel).findFirst().get();
   ok(!poi.isHidden(),"Officer reports make POI visible without autonomous fleets");
   List<BaseIntelPlugin> reports=PoiIntel.reports();ok(reports.size()==3&&reports.contains(intercept)&&reports.contains(fleet)&&reports.contains(discovery),"Existing saved location reports reused without copying");
   Map<String,BaseIntelPlugin> missions=CrewIntelView.records();ok(!missions.containsValue(intercept)&&!missions.containsValue(fleet)&&!missions.containsValue(discovery)&&!missions.containsValue(oldEvent)&&!missions.containsValue(oldNotice),"No location/update/contribution clutter in recruitment");
   FleetCommand.Poi autonomous=new FleetCommand.Poi();autonomous.entityId="autonomous_site";autonomous.why="Fleet found a wreck";FleetCommand.state().pois=new ArrayList<FleetCommand.Poi>(Arrays.asList(autonomous));
   Tip tip=new Tip();poi.createSmallDescription(tip.api,600,800);
   @SuppressWarnings("unchecked") Map<String,SectorEntityToken> actions=(Map<String,SectorEntityToken>)field(poi,"reportTargets");
   String siteAction=null;for(Map.Entry<String,SectorEntityToken> action:actions.entrySet())if(action.getValue()==site)siteAction=action.getKey();
   ok(siteAction!=null,"POI includes a map action for the intercepted target");
   ok(FleetCommand.pois().contains(autonomous),"Autonomous fleet POIs retained");
   IntelUIAPI ui=proxy(IntelUIAPI.class,(n,t,a)->{if(n.equals("showOnMap"))mapped.add((SectorEntityToken)a[0]);return null;});
   saved.remove(discovery); // preceding entry disappears after the screen rendered
   poi.buttonPressConfirmed(siteAction,ui);
   ok(mapped.size()==1&&mapped.get(0)==site,"Rendered map action retains correct target after report order changes");
   poi.createSmallDescription(tip.api,600,800);poi.buttonPressConfirmed(siteAction,ui);ok(mapped.size()==1,"Redraw invalidates old map actions");
   expired[0]=true;poi.buttonPressConfirmed(siteAction,ui);ok(mapped.size()==1,"Expired report cannot redirect a stale click");
   ok(!PoiIntel.reports().contains(intercept),"Expired locations omitted");
   int count=saved.size(),history=CrewHistory.entries(CrewHistory.id(officer),"event").size();
   OfficerEvents.record(officer,"New contribution");DossierCrew.notice("unit_k47_patch","New crew update");
   ok(saved.size()==count&&Plugin.state().officerEvents.isEmpty(),"New routine notices are not registered or appended to event history");
   ok(CrewHistory.entries(CrewHistory.id(officer),"event").size()==history,"Contribution no longer creates diary event");
   ok(notices[0]==2&&Plugin.state().officerEventUsed,"Immediate notifications and event cooldown retained");
   saved.remove(fleet);ok(poi.isHidden(),"POI report hides with Fleet Command off when no valid officer reports remain");
  }finally{FleetCommand.world=previous;Global.setSector(before);}
 }
 public static void main(String[] args){try{setup();routing();System.out.println("PASS: "+checks+" report routing, existing-save, map, notification and lifecycle checks");}catch(Exception ex){throw new RuntimeException(ex);}}
}
