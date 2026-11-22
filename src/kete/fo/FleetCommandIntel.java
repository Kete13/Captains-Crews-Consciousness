package kete.fo;

import java.awt.Color;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;

/** Intel > Fleet Command: overview of every autonomous fleet with its commander, ships, budget, orders and full history. */
public class FleetCommandIntel extends BaseIntelPlugin{
 /** The Intel section (filter) that holds Command Crew and Fleet Command. */
 public static final String SECTION="Fleet management";
 private final Set<String> fullHistory=new HashSet<String>();
 private boolean showPast;

 public static FleetCommandIntel ensure(){
  if(Global.getSector()==null||Global.getSector().getIntelManager()==null)return null;
  List<IntelInfoPlugin> found=Global.getSector().getIntelManager().getIntel(FleetCommandIntel.class);
  if(!found.isEmpty())return (FleetCommandIntel)found.get(0);
  FleetCommandIntel intel=new FleetCommandIntel();Global.getSector().getIntelManager().addIntel(intel,true);return intel;
 }
 public boolean isHidden(){return !FleetCommand.enabled();}
 public boolean hasSmallDescription(){return true;}
 public boolean hasLargeDescription(){return false;}
 public boolean isEnded(){return false;}
 public boolean isEnding(){return false;}
 public String getName(){return "Fleet Command";}
 public String getIcon(){try{String s=Global.getSettings().getSpriteName("intel","fleet_log");if(s!=null)return s;}catch(Throwable ignored){}return Global.getSettings().getSkillSpec("helmsmanship").getSpriteName();}
 public Set<String> getIntelTags(SectorMapAPI map){Set<String> tags=super.getIntelTags(map);tags.add(SECTION);return tags;}
 public void createIntelInfo(TooltipMakerAPI info,ListInfoMode mode){
  info.addPara(getName(),Misc.getBasePlayerColor(),0f);
  int active=0;for(FleetCommand.Fleet f:FleetCommand.fleets())if(f.active())active++;
  info.addPara(active+" active fleet"+(active==1?"":"s"),Misc.getGrayColor(),2f);
 }
 static String statusText(FleetCommand.Fleet f){
  if(FleetCommand.TRAVELLING.equals(f.status))return "travelling to "+(f.destName==null?"its destination":f.destName);
  if(FleetCommand.RECALLING.equals(f.status))return "returning to "+(f.destName==null?"its home":f.destName);
  if(FleetCommand.LOST.equals(f.status))return "lost";
  if(FleetCommand.DISBANDED.equals(f.status))return "disbanded";
  return "holding position";
 }
 public void createSmallDescription(TooltipMakerAPI t,float w,float h){
  Color gray=Misc.getGrayColor(),hl=Misc.getHighlightColor();
  t.addPara("Autonomous fleets (module in development: phase 1). A fleet is a real fleet that keeps operating while you are elsewhere, commanded by one of its officers and paid from a prepaid budget. Orders here are carried out at once; communication delays arrive in a later phase.",gray,6f);
  t.addButton("Create a fleet...","fc:new",220,26,8);
  List<FleetCommand.Fleet> active=new ArrayList<FleetCommand.Fleet>(),past=new ArrayList<FleetCommand.Fleet>();
  for(FleetCommand.Fleet f:FleetCommand.fleets())(f.active()?active:past).add(f);
  if(active.isEmpty())t.addPara("No active fleets.",gray,10f);
  for(FleetCommand.Fleet f:active)describe(t,f,w,true);
  if(!past.isEmpty()){
   t.addButton((showPast?"Hide":"Show")+" past fleets ("+past.size()+")","fc:past",220,22,10);
   if(showPast)for(FleetCommand.Fleet f:past)describe(t,f,w,false);
  }
 }
 private void describe(TooltipMakerAPI t,FleetCommand.Fleet f,float w,boolean live){
  Color gray=Misc.getGrayColor(),hl=Misc.getHighlightColor();
  t.addSectionHeading(f.name+" - "+statusText(f),Alignment.MID,10f);
  t.addPara("Commander: "+f.commanderName+". Ships: "+join(f.shipNames,f.shipIds)+".",3f);
  if(!f.lostShips.isEmpty())t.addPara("Lost: "+join(f.lostShips,new ArrayList<String>(f.lostShips.keySet()))+".",Misc.getNegativeHighlightColor(),3f);
  if(live){
   FleetCommand.Handle handle=null;try{handle=FleetCommand.world.find(f.id);}catch(Throwable ignored){}
   String where=handle==null||!handle.alive()?"unknown":handle.where();
   t.addPara("Location: "+where+". Budget: "+(int)f.budget+" credits ("+(int)f.spent+" spent). Home: "+(f.homeName==null?"none":f.homeName)+".",3f);
   t.addButton("Send to...","fc:send:"+f.id,140,22,4);
   t.addButton("Recall...","fc:recall:"+f.id,140,22,2);
   t.addButton("Add 10,000 credits","fc:fund:"+f.id,170,22,2);
   if(FleetCommand.canRejoin(f))t.addButton("Rejoin my fleet","fc:rejoin:"+f.id,170,22,2);
   else t.addPara("To rejoin your fleet, bring yours next to it once it is holding position.",gray,2f);
  }
  boolean full=fullHistory.contains(f.id);int n=f.history.size(),from=full?0:Math.max(0,n-8);
  t.addPara("History"+(n>8?(full?" (all "+n+" entries)":" (latest 8 of "+n+")"):"")+":",hl,6f);
  for(int i=from;i<n;i++){FleetCommand.Event e=f.history.get(i);t.addPara(e.when+": "+e.text,gray,1f);}
  if(n>8)t.addButton(full?"Show latest only":"Show full history","fc:hist:"+f.id,170,20,4);
 }
 static String join(Map<String,String> names,List<String> ids){
  StringBuilder sb=new StringBuilder();for(String id:ids){if(sb.length()>0)sb.append(", ");String n=names.get(id);sb.append(n==null?"ship":n);}return sb.length()==0?"none":sb.toString();
 }
 public void buttonPressConfirmed(Object id,IntelUIAPI ui){
  String s=String.valueOf(id);
  if("fc:new".equals(s)){ui.showDialog(Global.getSector().getPlayerFleet(),new FleetCommandDialog(FleetCommandDialog.CREATE,null));return;}
  if("fc:past".equals(s)){showPast=!showPast;ui.updateUIForItem(this);return;}
  String[] p=s.split(":",3);if(p.length<3)return;String fleet=p[2];
  if("send".equals(p[1])){ui.showDialog(Global.getSector().getPlayerFleet(),new FleetCommandDialog(FleetCommandDialog.SEND,fleet));return;}
  if("recall".equals(p[1])){ui.showDialog(Global.getSector().getPlayerFleet(),new FleetCommandDialog(FleetCommandDialog.RECALL,fleet));return;}
  if("fund".equals(p[1])){String error=FleetCommand.fund(fleet,10000);if(error!=null)FleetCommand.world.tell("Fleet Command: "+error);}
  else if("rejoin".equals(p[1])){String error=FleetCommand.rejoin(fleet);if(error!=null)FleetCommand.world.tell("Fleet Command: "+error);}
  else if("hist".equals(p[1])){if(!fullHistory.remove(fleet))fullHistory.add(fleet);}
  ui.updateUIForItem(this);
 }
}
