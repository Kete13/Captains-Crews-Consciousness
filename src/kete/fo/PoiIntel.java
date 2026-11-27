package kete.fo;

import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;

/** The points of interest your fleets have found and left for you, each with a button to show it on the map. Only places not yet dealt with are listed. */
public class PoiIntel extends BaseIntelPlugin{
 public static void ensure(){
  if(Global.getSector()==null||Global.getSector().getIntelManager()==null)return;
  if(Global.getSector().getIntelManager().getIntel(PoiIntel.class).isEmpty())Global.getSector().getIntelManager().addIntel(new PoiIntel(),true);
 }
 public boolean isHidden(){return !FleetCommand.enabled()&&reports().isEmpty();}
 public boolean hasSmallDescription(){return true;}
 public boolean hasLargeDescription(){return false;}
 public boolean isEnded(){return false;}
 public boolean isEnding(){return false;}
 public String getName(){return "Points of interest";}
 public String getIcon(){return FleetCommandIntel.icon(FleetCommandIntel.POI_ICON);}
 public Set<String> getIntelTags(SectorMapAPI map){Set<String> tags=super.getIntelTags(map);tags.add(FleetCommandIntel.SECTION);return tags;}
 public void createIntelInfo(TooltipMakerAPI info,ListInfoMode mode){
  info.addPara(getName(),Misc.getBasePlayerColor(),0f);
  int n=FleetCommand.pois().size()+reports().size();
  info.addPara(n==0?"Nothing waiting":n+" waiting for you",Misc.getGrayColor(),2f);
 }
 private transient Map<String,SectorEntityToken> reportTargets;
 private transient int reportGeneration;
 public void createSmallDescription(TooltipMakerAPI t,float w,float h){
  reportGeneration++;
  reportTargets=new HashMap<String,SectorEntityToken>();
  t.addPara("Locations reported by your officers and autonomous fleets. Investigate them using the map buttons below. Expired reports and resolved fleet discoveries drop off the list.",Misc.getGrayColor(),4f);
  List<FleetCommand.Poi> list=FleetCommand.pois();
  List<BaseIntelPlugin> reports=reports();
  if(list.isEmpty()&&reports.isEmpty()){t.addPara("No points of interest are waiting.",6f);return;}
  for(FleetCommand.Poi p:list){
   String where=null;try{where=FleetCommand.world.poiWhere(p.entityId);}catch(RuntimeException ignored){}
   t.addSectionHeading(where==null?p.why:where,Alignment.MID,8f);
   String icon=null;try{icon=FleetCommand.world.poiIcon(p.entityId);}catch(RuntimeException ignored){}
   String text=p.why+(p.foundBy==null?"":". Found by "+p.foundBy)+".";
   if(icon!=null){// the object as it looks in campaign view
    try{t.beginImageWithText(icon,56f).addPara(text,0f);t.addImageWithText(4f);}catch(Throwable e){t.addPara(text,3f);}
   }else t.addPara(text,3f);
   t.addButton("Show on map","fc:ent:"+p.entityId,120,20,3);
  }
  if(!reports.isEmpty())t.addSectionHeading("Reported locations",Alignment.MID,10f);
  for(int index=0;index<reports.size();index++){
   BaseIntelPlugin report=reports.get(index);
   t.addSectionHeading(((CrewIntelContent)report).getName(),Alignment.MID,8f);
   // Dossier discovery cards normally supply a button when registry is null;
   // render their text here and use one common, validated map action below.
   if(report instanceof DossierDiscoveryIntel)((DossierDiscoveryIntel)report).describeReport(t,w,h);
   else ((CrewIntelContent)report).describeInHub(t,w,h,null);
   String action="poi:report:"+reportGeneration+":"+index;reportTargets.put(action,report.getMapLocation(null));
   t.addButton("Show reported location on map",action,180,24,5);
  }
 }
 /** Read existing saved cards directly: no duplicate copies or reset expiry timers. */
 static List<BaseIntelPlugin> reports(){
  List<BaseIntelPlugin> result=new ArrayList<BaseIntelPlugin>();
  if(Global.getSector()==null||Global.getSector().getIntelManager()==null)return result;
  Set<IntelInfoPlugin> seen=Collections.newSetFromMap(new IdentityHashMap<IntelInfoPlugin,Boolean>());
  for(Class type:new Class[]{DossierDiscoveryIntel.class,OfficerSiteReport.class,OfficerFleetReport.class})
   for(IntelInfoPlugin item:Global.getSector().getIntelManager().getIntel(type)){
    BaseIntelPlugin report=(BaseIntelPlugin)item;SectorEntityToken target=report.getMapLocation(null);
    if(seen.add(item)&&!report.isEnded()&&target!=null&&!target.isExpired())result.add(report);
   }
  return result;
 }
 public void buttonPressConfirmed(Object id,IntelUIAPI ui){
  if(id instanceof String&&((String)id).startsWith("poi:report:")){
   // Resolve the captured target, not a live list index. A stale press must not
   // point at a different report after a preceding entry expires.
   SectorEntityToken target=reportTargets==null?null:reportTargets.get(id);
   if(target!=null&&!target.isExpired())for(BaseIntelPlugin report:reports())
    if(report.getMapLocation(null)==target){ui.showOnMap(target);break;}
   return;
  }
  if(FleetCommandIntel.press(id,ui,this,new HashSet<String>(),null))ui.updateUIForItem(this);
 }
}

