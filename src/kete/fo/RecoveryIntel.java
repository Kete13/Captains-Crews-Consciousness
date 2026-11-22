package kete.fo;

import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;

/** A map-marked Intel item for something the player knows about: a wreck of a lost ship, or a captain who is missing. */
public class RecoveryIntel extends BaseIntelPlugin{
 final String kind,id;// kind: "wreck" or "captain"
 RecoveryIntel(String kind,String id){this.kind=kind;this.id=id;}
 FleetCommand.Wreck wreck(){return "wreck".equals(kind)?FleetRecovery.wreck(id):null;}
 FleetCommand.Captain captain(){return "captain".equals(kind)?FleetRecovery.captain(id):null;}
 /** Shown only while it is known and unresolved. */
 boolean live(){
  FleetCommand.Wreck w=wreck();if(w!=null)return FleetRecovery.WRECK.equals(w.state)&&w.knownDay>=0;
  FleetCommand.Captain c=captain();return c!=null&&FleetRecovery.MISSING.equals(c.state)&&c.knownDay>=0;
 }
 public boolean isHidden(){return !FleetCommand.enabled()||!live();}
 public boolean hasSmallDescription(){return true;}
 public boolean hasLargeDescription(){return false;}
 public boolean isEnded(){return false;}
 public boolean isEnding(){return false;}
 public String getName(){
  FleetCommand.Wreck w=wreck();if(w!=null)return "Wreck: "+w.shipName;
  FleetCommand.Captain c=captain();return c==null?"Missing captain":"Missing: "+c.name;
 }
 public String getIcon(){
  FleetCommand.Captain c=captain();
  if(c!=null&&c.portrait!=null&&!c.portrait.isEmpty())return c.portrait;
  return FleetCommandIntel.defaultIcon();
 }
 public Set<String> getIntelTags(SectorMapAPI map){Set<String> tags=super.getIntelTags(map);tags.add(FleetCommandIntel.SECTION);return tags;}
 public SectorEntityToken getMapLocation(SectorMapAPI map){
  try{
   FleetCommand.Wreck w=wreck();if(w!=null){SectorEntityToken e=w.entityId==null?null:Global.getSector().getEntityById(w.entityId);return e!=null?e:FleetCommand.world.markerAt(w.locId,w.x,w.y);}
   FleetCommand.Captain c=captain();return c==null?null:FleetCommand.world.markerAt(c.locId,c.x,c.y);
  }catch(RuntimeException e){return null;}
 }
 public void createIntelInfo(TooltipMakerAPI info,ListInfoMode mode){
  info.addPara(getName(),Misc.getBasePlayerColor(),0f);
  FleetCommand.Wreck w=wreck();FleetCommand.Captain c=captain();
  info.addPara(w!=null?(w.locName==null?"unknown location":w.locName):(c==null?"":(c.locName==null?"unknown location":c.locName)),Misc.getGrayColor(),2f);
 }
 public void createSmallDescription(TooltipMakerAPI t,float width,float height){
  FleetCommand.Wreck w=wreck();FleetCommand.Captain c=captain();
  if(w!=null){
   t.addPara(w.shipName+" was lost by "+w.fleetName+" near "+(w.locName==null?"an unknown place":w.locName)+". Its beacon is still active and the wreck can be recovered. Send a fleet from its page (Mission... > Recover), or go there yourself.",6f);
  }else if(c!=null){
   t.addPara(c.name+", captain of "+c.shipName+", is missing near "+(c.locName==null?"an unknown place":c.locName)+" ("+("pod".equals(c.circumstance)?"escape pod":"shelter".equals(c.circumstance)?"planetary shelter":"damaged vessel")+"). They may start for home on their own. Fly close to rescue them, or send a fleet from its page (Mission... > Rescue). This is where they were last heard from.",6f);
  }else t.addPara("This is no longer relevant.",Misc.getGrayColor(),6f);
 }
 /** Keeps one item per known wreck or missing captain. */
 static void sync(com.fs.starfarer.api.campaign.comm.IntelManagerAPI manager){
  Set<String> wanted=new HashSet<String>();
  for(FleetCommand.Wreck w:FleetRecovery.knownWrecks())wanted.add("wreck:"+w.id);
  for(FleetCommand.Captain c:FleetRecovery.knownMissing())wanted.add("captain:"+c.id);
  Set<String> have=new HashSet<String>();
  for(com.fs.starfarer.api.campaign.comm.IntelInfoPlugin i:new ArrayList<com.fs.starfarer.api.campaign.comm.IntelInfoPlugin>(manager.getIntel(RecoveryIntel.class))){
   RecoveryIntel item=(RecoveryIntel)i;String key=item.kind+":"+item.id;
   if(!wanted.contains(key)||!have.add(key))manager.removeIntel(item);
  }
  for(String key:wanted)if(!have.contains(key)){String[] p=key.split(":",2);manager.addIntel(new RecoveryIntel(p[0],p[1]),true);}
 }
}
