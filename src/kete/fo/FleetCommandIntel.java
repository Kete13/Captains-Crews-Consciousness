package kete.fo;

import java.awt.Color;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;

/**
 * Intel > Fleet management > Fleet Command: the overview (create a fleet, summary, past fleets). Each active fleet also has its own
 * {@link FleetIntel} item, marked on the map at the fleet's position with its commander's portrait.
 */
public class FleetCommandIntel extends BaseIntelPlugin{
 /** The Intel section (filter) that holds Command Crew and Fleet Command. */
 public static final String SECTION="Fleet management";
 private boolean showPast;
 private final Set<String> fullHistory=new HashSet<String>();

 public static FleetCommandIntel ensure(){
  if(Global.getSector()==null||Global.getSector().getIntelManager()==null)return null;
  List<IntelInfoPlugin> found=Global.getSector().getIntelManager().getIntel(FleetCommandIntel.class);
  FleetCommandIntel intel;
  if(!found.isEmpty())intel=(FleetCommandIntel)found.get(0);
  else{intel=new FleetCommandIntel();Global.getSector().getIntelManager().addIntel(intel,true);}
  sync();return intel;
 }
 /** One map-marked Intel item per active fleet; items of finished fleets are removed (they stay listed in the overview). */
 public static void sync(){
  try{
   if(Global.getSector()==null||Global.getSector().getIntelManager()==null)return;
   com.fs.starfarer.api.campaign.comm.IntelManagerAPI manager=Global.getSector().getIntelManager();
   Set<String> wanted=new HashSet<String>();for(FleetCommand.Fleet f:FleetCommand.fleets())if(f.shownActive())wanted.add(f.id);
   Set<String> have=new HashSet<String>();
   for(IntelInfoPlugin i:new ArrayList<IntelInfoPlugin>(manager.getIntel(FleetIntel.class))){
    FleetIntel item=(FleetIntel)i;
    if(!wanted.contains(item.fleetId)||!have.add(item.fleetId))manager.removeIntel(item);
   }
   for(String id:wanted)if(!have.contains(id))manager.addIntel(new FleetIntel(id),true);
   RecoveryIntel.sync(manager);
   if(manager.getIntel(PoiIntel.class).isEmpty())manager.addIntel(new PoiIntel(),true);
  }catch(RuntimeException ignored){/* Intel is a convenience; the fleets work without it */}
 }
 public boolean isHidden(){return !FleetCommand.enabled();}
 public boolean hasSmallDescription(){return true;}
 public boolean hasLargeDescription(){return false;}
 public boolean isEnded(){return false;}
 public boolean isEnding(){return false;}
 public String getName(){return "Fleet Command";}
 public String getIcon(){return defaultIcon();}
 static final String ICON="graphics/ui/nc_fleet_command_icon.png",POI_ICON="graphics/ui/nc_points_of_interest_icon.png";
 private static boolean iconsLoaded;
 /** The icon textures are loaded once, the first time an Intel item asks for one. */
 static String icon(String path){
  if(!iconsLoaded){iconsLoaded=true;for(String p:new String[]{ICON,POI_ICON})try{Global.getSettings().loadTexture(p);}catch(Throwable ignored){}}
  return path;
 }
 static String defaultIcon(){return icon(ICON);}
 public Set<String> getIntelTags(SectorMapAPI map){Set<String> tags=super.getIntelTags(map);tags.add(SECTION);return tags;}
 public void createIntelInfo(TooltipMakerAPI info,ListInfoMode mode){
  info.addPara(getName(),Misc.getBasePlayerColor(),0f);
  int active=0;for(FleetCommand.Fleet f:FleetCommand.fleets())if(f.shownActive())active++;
  info.addPara(active+" active fleet"+(active==1?"":"s"),Misc.getGrayColor(),2f);
 }
 static String statusText(FleetCommand.Fleet f){
  if(FleetCommand.DISBANDED.equals(f.status))return "disbanded";
  if(FleetCommand.LOST.equals(f.status)&&f.lostAnnounced)return "lost";
  // What the player is allowed to know: live while in contact, otherwise what was last reported.
  boolean live=FleetComms.CONNECTED.equals(f.link)||!f.known.any;
  String status=live?(FleetCommand.LOST.equals(f.status)?FleetCommand.HOLDING:f.status):f.known.status;
  String text=statusWords(status,live?f.destName:null,live?FleetCommand.objective(f):f.known.objective);
  return live?text:"last reported "+text;
 }
 static String statusWords(String status,String dest,String objective){
  if(FleetCommand.TRAVELLING.equals(status))return "travelling to "+(dest==null?"its destination":dest);
  if(FleetCommand.PATROLLING.equals(status))return objective==null?"patrolling":objective;
  if(FleetCommand.TRAVELLING.equals(status)&&objective!=null&&(objective.startsWith("salvage ")||objective.startsWith("scout ")))return "on its way to "+objective;
  if(FleetCommand.RETREATING.equals(status))return "falling back"+(dest==null?"":" to "+dest);
  if(FleetCommand.RESUPPLYING.equals(status))return "resupplying"+(dest==null?"":" at "+dest);
  if(FleetCommand.AWAITING.equals(status))return "waiting for funds"+(dest==null?"":" at "+dest);
  if(FleetCommand.RECALLING.equals(status))return "returning to "+(dest==null?"its home":dest);
  return "holding position";
 }
 /** "3 days ago" style age of a report. */
 static String age(float days){
  if(days<0.05f)return "just now";if(days<1.5f)return "1 day ago";return (int)Math.round(days)+" days ago";
 }
 public void createSmallDescription(TooltipMakerAPI t,float w,float h){
  Color gray=Misc.getGrayColor();
  t.addPara("Autonomous fleets (module in development). A fleet is a real fleet that keeps operating while you are elsewhere, commanded by one of its officers. A directed fleet is paid from a prepaid budget; an Explorer fleet works out of a base, pays its own way and keeps a share of what it finds. Each active fleet has its own entry in this section and is marked on the map with its commander's portrait. Orders travel by comm link: instant beside you or in a system with a friendly comm relay, delayed within about 18 light years, and held until contact returns beyond that. Fleets decide risk, retreat and resupply by themselves, and you only ever see what they last reported.",gray,6f);
  t.addButton("Create a fleet...","fc:new",220,26,8);
  List<FleetCommand.Wreck> wrecks=FleetRecovery.knownWrecks();List<FleetCommand.Captain> missing=FleetRecovery.knownMissing();
  if(!wrecks.isEmpty()||!missing.isEmpty()){
   t.addSectionHeading("Lost ships and missing captains",Alignment.MID,10f);
   for(FleetCommand.Wreck wr:wrecks){t.addPara("Wreck of "+wr.shipName+" near "+(wr.locName==null?"an unknown place":wr.locName)+" (lost by "+wr.fleetName+"). Can be recovered.",Misc.getNegativeHighlightColor(),2f);
    if(wr.entityId!=null)t.addButton("Show on map","fc:ent:"+wr.entityId,120,20,1);}
   for(FleetCommand.Captain mc:missing)t.addPara(mc.name+" ("+mc.shipName+") is missing near "+(mc.locName==null?"an unknown place":mc.locName)+". Can be rescued.",Misc.getNegativeHighlightColor(),2f);
  }
  List<FleetCommand.Fleet> active=new ArrayList<FleetCommand.Fleet>(),past=new ArrayList<FleetCommand.Fleet>();
  for(FleetCommand.Fleet f:FleetCommand.fleets())(f.shownActive()?active:past).add(f);
  if(active.isEmpty())t.addPara("No active fleets.",gray,10f);
  for(FleetCommand.Fleet f:active)t.addPara(f.name+": "+statusText(f)+", commanded by "+f.commanderName+", "+f.shipIds.size()+" ship"+(f.shipIds.size()==1?"":"s")+", "+FleetCommand.fundsText(f)+".",4f);
  if(!past.isEmpty()){
   t.addButton((showPast?"Hide":"Show")+" past fleets ("+past.size()+")","fc:past",220,22,10);
   if(showPast)for(FleetCommand.Fleet f:past)describe(t,f,false,fullHistory);
  }
 }
 /** Full description of one fleet; shared by the per-fleet item and the past-fleet list. */
 static void describe(TooltipMakerAPI t,FleetCommand.Fleet f,boolean live,Set<String> fullHistory){
  Color gray=Misc.getGrayColor(),hl=Misc.getHighlightColor();
  // The commander first, large, then the fleet's ships.
  if(f.commanderPortrait!=null&&!f.commanderPortrait.isEmpty())try{t.addImage(f.commanderPortrait,128f,128f,8f);}catch(Throwable ignored){}
  t.addSectionHeading(f.name+" - "+statusText(f),Alignment.MID,6f);
  ships(t,f);
  t.addPara("Commander: "+f.commanderName+". Ships: "+join(f.shipNames,f.shipIds)+".",3f);
  if(!f.lostShips.isEmpty())t.addPara("Lost: "+join(f.lostShips,new ArrayList<String>(f.lostShips.keySet()))+".",Misc.getNegativeHighlightColor(),3f);
  if(live){
   boolean up=FleetComms.CONNECTED.equals(f.link)||!f.known.any;
   t.addPara("Link: "+FleetComms.describe(f.link,f.delay)+".",FleetComms.CONNECTED.equals(f.link)?hl:Misc.getNegativeHighlightColor(),3f);
   if(up){
    FleetCommand.Handle handle=null;try{handle=FleetCommand.world.find(f.id);}catch(Throwable ignored){}
    String where=handle==null||!handle.alive()?"unknown":handle.where();
    if(f.auto())t.addPara("Location: "+where+". Role: Explorer, working from "+f.baseName+(f.baseLost?" (base unavailable)":"")+". Purse: "+FleetCommand.fundsText(f)+".",3f);
    else t.addPara("Location: "+where+". Funds: "+FleetCommand.fundsText(f)+" ("+(int)f.spent+" spent). Home: "+(f.homeName==null?"none":f.homeName)+".",3f);
   }else{
    FleetCommand.Known k=f.known;
    t.addPara("Last report ("+age(FleetCommand.now()-k.day)+", "+k.when+"): "+(k.locName==null?"location unknown":k.locName)+", "+k.ships+" ship"+(k.ships==1?"":"s")+", about "+(int)k.budget+" credits left"+(k.rate>0?" (roughly "+Math.round(k.budget/k.rate)+" days)":"")+". The fleet may have changed since; this is what you were last told.",3f);
   }
   String obj=up?FleetCommand.objective(f):f.known.objective;
   if(f.auto())t.addPara("Objective: "+(obj==null?(f.standDown?"standing down at the base":"working from its base"):obj)+". "+f.trips+" trip"+(f.trips==1?"":"s")+" completed; hauled about "+(int)f.earned+" credits' worth, of which it kept "+(int)f.kept+" credits and stored the rest at "+f.baseName+".",3f);
   else t.addPara("Objective: "+(obj==null?"none":obj)+". When done: "+("home".equals(f.standing)?"return home":"hold position")+".",3f);
   if(f.requests!=null)for(int q=0;q<f.requests.size();q++){
    t.addPara("Needs you: "+f.requests.get(q)+".",Misc.getNegativeHighlightColor(),2f);
    if(f.requestIds!=null&&q<f.requestIds.size()&&f.requestIds.get(q)!=null)t.addButton("Show on map","fc:loc:"+f.id+":"+q,120,20,1);
   }
   if(up&&f.carried!=null&&!f.carried.isEmpty())t.addPara("Carrying recovered cargo: "+f.carried+". It comes back with the fleet when it rejoins you.",Misc.getPositiveHighlightColor(),3f);
   List<FleetCommand.Order> waiting=FleetCommand.pending(f);
   for(FleetCommand.Order o:waiting)t.addPara("Order on its way: "+o.text+" (sent "+o.sentWhen+(o.deliverDay<0?", waiting for contact":", arrives in "+String.format("%.1f",Math.max(0f,o.deliverDay-FleetCommand.now()))+" days")+").",Misc.getHighlightColor(),1f);
   t.addButton("Go to...","fc:send:"+f.id,140,22,4);
   t.addButton("Patrol a system...","fc:patrol:"+f.id,140,22,2);
   t.addButton("Mission...","fc:mission:"+f.id,140,22,2);
   if(f.auto()){
    t.addButton("Recall to base and stand down","fc:recall:"+f.id,220,22,2);
    t.addButton(f.standDown?"Resume exploring":"Stand down at the base","fc:standdown:"+f.id,220,22,2);
    t.addButton("Move base... ("+(f.baseName==null?"none":f.baseName)+")","fc:base:"+f.id,220,22,2);
    t.addButton("Fleet keeps "+Math.round(f.cut*100)+"% of earnings (change)","fc:cut:"+f.id,260,22,2);
    t.addButton("Give 50,000","fc:purse50000:"+f.id,110,22,6);t.addButton("Give 100,000","fc:purse100000:"+f.id,110,22,2);t.addButton("Give 200,000","fc:purse200000:"+f.id,110,22,2);
   }else{
   t.addButton("Recall","fc:recall:"+f.id,140,22,2);
   t.addButton("Set home... ("+(f.homeName==null?"none":f.homeName)+")","fc:home:"+f.id,220,22,2);
   t.addButton("When done: "+("home".equals(f.standing)?"return home":"hold")+" (change)","fc:standing:"+f.id,220,22,2);
   t.addButton("Send 10,000 credits","fc:fund:"+f.id,170,22,2);
   }
   if(FleetCommand.canReabsorb(f))t.addButton("Rejoin my fleet","fc:rejoin:"+f.id,170,22,2);
   else t.addPara("To take it back into your fleet, bring yours next to it.",gray,2f);
  }
  boolean full=fullHistory.contains(f.id);int n=f.history.size(),from=full?0:Math.max(0,n-8);
  t.addPara("History"+(n>8?(full?" (all "+n+" entries)":" (latest 8 of "+n+")"):"")+":",hl,6f);
  for(int i=n-1;i>=from;i--){FleetCommand.Event e=f.history.get(i);t.addPara(e.when+": "+e.text+(e.received==null?"":" (received "+e.received+")"),gray,1f);}
  if(n>8)t.addButton(full?"Show latest only":"Show full history","fc:hist:"+f.id,170,20,4);
 }
/** Sprites of every ship in the fleet: live ones as the game draws a fleet list, otherwise the hull sprites last seen. */
 static void ships(TooltipMakerAPI t,FleetCommand.Fleet f){
  try{
   List<com.fs.starfarer.api.fleet.FleetMemberAPI> members=FleetCommandWorld.membersOf(f);
   if(members!=null&&!members.isEmpty()){int cols=Math.min(members.size(),6);t.addShipList(cols,(members.size()+cols-1)/cols,56f,Misc.getBasePlayerColor(),members,4f);return;}
   if(f.shipSprites!=null&&!f.shipSprites.isEmpty()){
    List<String> sprites=new ArrayList<String>();for(String id:f.shipIds){String s=f.shipSprites.get(id);if(s!=null)sprites.add(s);}
    for(int i=0;i<sprites.size();i+=6)t.addImages(380f,56f,4f,6f,sprites.subList(i,Math.min(sprites.size(),i+6)).toArray(new String[0]));
   }
  }catch(Throwable ignored){/* the ship names below still list them */}
 }
 static String join(Map<String,String> names,List<String> ids){
  StringBuilder sb=new StringBuilder();for(String id:ids){if(sb.length()>0)sb.append(", ");String n=names.get(id);sb.append(n==null?"ship":n);}return sb.length()==0?"none":sb.toString();
 }
 /** Rebuilds the Intel list and the open page, so new, changed and finished fleets show without leaving Intel. */
 static void refresh(IntelUIAPI ui){
  if(ui==null)return;
  try{sync();ui.recreateIntelUI();}catch(Throwable ignored){/* the page is rebuilt next time it opens */}
 }
 /** Button handling shared by the overview and the per-fleet items. Returns true when the page should be redrawn. */
 static boolean press(Object id,IntelUIAPI ui,BaseIntelPlugin self,Set<String> fullHistory,Runnable togglePast){
  String s=String.valueOf(id);
  if("fc:new".equals(s)){ui.showDialog(Global.getSector().getPlayerFleet(),new FleetCommandDialog(FleetCommandDialog.CREATE,null,ui));return false;}
  if("fc:past".equals(s)){if(togglePast!=null)togglePast.run();return true;}
  String[] p=s.split(":",3);if(p.length<3)return false;String fleet=p[2];
  if("send".equals(p[1])){ui.showDialog(Global.getSector().getPlayerFleet(),new FleetCommandDialog(FleetCommandDialog.SEND,fleet,ui));return false;}
  if("mission".equals(p[1])){ui.showDialog(Global.getSector().getPlayerFleet(),new FleetCommandDialog(FleetCommandDialog.MISSION,fleet,ui));return false;}
  if("patrol".equals(p[1])){ui.showDialog(Global.getSector().getPlayerFleet(),new FleetCommandDialog(FleetCommandDialog.PATROL,fleet,ui));return false;}
  if("ent".equals(p[1])){SectorEntityToken target=FleetCommandWorld.entityOf(p[2]);if(target!=null&&!target.isExpired())ui.showOnMap(target);else FleetCommand.world.tell("Fleet Command: that place can no longer be found.");return false;}
  if("loc".equals(p[1])){
   int c=p[2].lastIndexOf(':');FleetCommand.Fleet lf=c<0?null:FleetCommand.get(p[2].substring(0,c));
   try{int q=Integer.parseInt(p[2].substring(c+1));String eid=lf==null||lf.requestIds==null||q<0||q>=lf.requestIds.size()?null:lf.requestIds.get(q);
    SectorEntityToken target=eid==null?null:FleetCommandWorld.entityOf(eid);
    if(target!=null&&!target.isExpired())ui.showOnMap(target);else FleetCommand.world.tell("Fleet Command: that place can no longer be found.");}catch(RuntimeException ignored){}
   return false;
  }
  if("home".equals(p[1])){ui.showDialog(Global.getSector().getPlayerFleet(),new FleetCommandDialog(FleetCommandDialog.HOME,fleet,ui));return false;}
  if("base".equals(p[1])){ui.showDialog(Global.getSector().getPlayerFleet(),new FleetCommandDialog(FleetCommandDialog.BASE,fleet,ui));return false;}
  if("cut".equals(p[1])){FleetCommand.Fleet f=FleetCommand.get(fleet);String error=f==null?"That fleet cannot take orders.":FleetCommand.setCut(fleet,FleetBase.nextCut(f.cut));if(error!=null)FleetCommand.world.tell("Fleet Command: "+error);}
  else if("standdown".equals(p[1])){FleetCommand.Fleet f=FleetCommand.get(fleet);String error=f==null?"That fleet cannot take orders.":FleetCommand.standDown(fleet,!f.standDown);if(error!=null)FleetCommand.world.tell("Fleet Command: "+error);}
  else if("recall".equals(p[1])){String error=FleetCommand.recall(fleet,null);if(error!=null)FleetCommand.world.tell("Fleet Command: "+error);}
  else if("standing".equals(p[1])){FleetCommand.Fleet f=FleetCommand.get(fleet);String error=FleetCommand.standing(fleet,f!=null&&"home".equals(f.standing)?"hold":"home");if(error!=null)FleetCommand.world.tell("Fleet Command: "+error);}
  else if(p[1].startsWith("purse")){String error=FleetCommand.fundPurse(fleet,Float.parseFloat(p[1].substring(5)));if(error!=null)FleetCommand.world.tell("Fleet Command: "+error);}
  else if("fund".equals(p[1])){String error=FleetCommand.fund(fleet,10000);if(error!=null)FleetCommand.world.tell("Fleet Command: "+error);}
  else if("rejoin".equals(p[1])){String error=FleetCommand.reabsorb(fleet);if(error!=null)FleetCommand.world.tell("Fleet Command: "+error);else{refresh(ui);return false;}}
  else if("hist".equals(p[1])){if(!fullHistory.remove(fleet))fullHistory.add(fleet);}
  return true;
 }
 public void buttonPressConfirmed(Object id,IntelUIAPI ui){
  if(press(id,ui,this,fullHistory,new Runnable(){public void run(){showPast=!showPast;}}))ui.updateUIForItem(this);
 }
}
