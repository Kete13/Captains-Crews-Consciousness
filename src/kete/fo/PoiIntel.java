package kete.fo;

import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;

/** The points of interest your fleets have found and left for you, each with a button to show it on the map. Only places not yet dealt with are listed. */
public class PoiIntel extends BaseIntelPlugin{
 public boolean isHidden(){return !FleetCommand.enabled();}
 public boolean hasSmallDescription(){return true;}
 public boolean hasLargeDescription(){return false;}
 public boolean isEnded(){return false;}
 public boolean isEnding(){return false;}
 public String getName(){return "Points of interest";}
 public String getIcon(){return FleetCommandIntel.icon(FleetCommandIntel.POI_ICON);}
 public Set<String> getIntelTags(SectorMapAPI map){Set<String> tags=super.getIntelTags(map);tags.add(FleetCommandIntel.SECTION);return tags;}
 public void createIntelInfo(TooltipMakerAPI info,ListInfoMode mode){
  info.addPara(getName(),Misc.getBasePlayerColor(),0f);
  int n=FleetCommand.pois().size();
  info.addPara(n==0?"Nothing waiting":n+" waiting for you",Misc.getGrayColor(),2f);
 }
 public void createSmallDescription(TooltipMakerAPI t,float w,float h){
  t.addPara("Places your fleets have found and left for you to decide about. A place drops off this list once it has been salvaged, recovered or otherwise dealt with.",Misc.getGrayColor(),4f);
  List<FleetCommand.Poi> list=FleetCommand.pois();
  if(list.isEmpty()){t.addPara("No points of interest are waiting.",6f);return;}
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
 }
 public void buttonPressConfirmed(Object id,IntelUIAPI ui){
  if(FleetCommandIntel.press(id,ui,this,new HashSet<String>(),null))ui.updateUIForItem(this);
 }
}
