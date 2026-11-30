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
 * Intel > Fleet management > Fleet Command: the overview (create a fleet, summary). Each active fleet also has its own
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
 /** One map-marked Intel item per active fleet; items of finished fleets are removed (their records are dropped from the save). */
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
  if(FleetCommand.RETREATING.equals(status))return "falling back"+(dest==null?"":" to "+dest);
  if(FleetCommand.RESUPPLYING.equals(status))return "resupplying"+(dest==null?"":" at "+dest);
  if(FleetCommand.RECALLING.equals(status))return "returning to "+(dest==null?"its home":dest);
  return "holding position";
 }
 /** "3 days ago" style age of a report. */
 /** A line of fleet text with its dates and times (and how long ago they were) picked out in the highlight colour. */
 static void dated(TooltipMakerAPI t,String text,float pad,Color color,String... stamps){
  List<String> hs=new ArrayList<String>();for(String x:stamps)if(x!=null&&!x.isEmpty()&&text.contains(x)&&!hs.contains(x))hs.add(x);
  LabelAPI l=t.addPara(text,color,pad);if(!hs.isEmpty()){l.setHighlightColor(Misc.getHighlightColor());l.setHighlight(hs.toArray(new String[0]));}
 }
 static String age(float days){
  if(days<0.05f)return "just now";if(days<1.5f)return "1 day ago";return (int)Math.round(days)+" days ago";
 }
 public void createSmallDescription(TooltipMakerAPI t,float w,float h){
  Color gray=Misc.getGrayColor();
  t.addPara("Autonomous fleets (module in development). A fleet is a real fleet that keeps operating while you are elsewhere, commanded by one of its officers. An Explorer fleet works out of a base, pays its own way and keeps a share of what it finds. A Trader fleet keeps the base stocked with supplies, fuel and heavy machinery, then buys low and sells high, keeping a share of the profit. A Privateer fleet hunts the bounties it expects to win and keeps a share of the reward. Each active fleet has its own entry in this section and is marked on the map with its commander's portrait. Orders travel by comm link: instant beside you or in a system with a friendly comm relay, delayed within about 18 light years, and held until contact returns beyond that. Fleets decide risk, retreat and resupply by themselves, and you only ever see what they last reported.",gray,6f);
  t.addButton("Create a fleet...","fc:new",220,26,8);
  List<FleetCommand.Wreck> wrecks=FleetRecovery.knownWrecks();List<FleetCommand.Captain> missing=FleetRecovery.knownMissing();
  if(!wrecks.isEmpty()||!missing.isEmpty()){
   t.addSectionHeading("Lost ships and missing captains",Alignment.MID,10f);
   for(FleetCommand.Wreck wr:wrecks){t.addPara("Wreck of "+wr.shipName+" near "+(wr.locName==null?"an unknown place":wr.locName)+" (lost by "+wr.fleetName+"). Can be recovered.",Misc.getNegativeHighlightColor(),2f);
    if(wr.entityId!=null)t.addButton("Show on map","fc:ent:"+wr.entityId,120,20,1);}
   for(FleetCommand.Captain mc:missing)t.addPara(mc.name+" ("+mc.shipName+") is missing near "+(mc.locName==null?"an unknown place":mc.locName)+". Can be rescued.",Misc.getNegativeHighlightColor(),2f);
  }
  List<FleetCommand.Fleet> active=new ArrayList<FleetCommand.Fleet>();
  for(FleetCommand.Fleet f:FleetCommand.fleets())if(f.shownActive())active.add(f);
  if(active.isEmpty())t.addPara("No active fleets.",gray,10f);
  for(FleetCommand.Fleet f:active)t.addPara(f.name+": "+statusText(f)+", commanded by "+f.commanderName+", "+f.shipIds.size()+" ship"+(f.shipIds.size()==1?"":"s")+", "+FleetCommand.fundsText(f)+".",4f);
  fallen(t,fullHistory);
 }
 /** Fleets that were lost, kept after their own Intel entry is gone: final service record and the last few log entries. */
 static final int SHOWN_FALLEN=10,SHOWN_ENTRIES=3;
 static void fallen(TooltipMakerAPI t,Set<String> open){
  List<FleetCommand.Fallen> all=FleetMemorial.list();if(all.isEmpty())return;
  Color gray=Misc.getGrayColor();
  t.addSectionHeading("Fallen fleets",Alignment.MID,10f);
  for(int k=0;k<all.size()&&k<SHOWN_FALLEN;k++){
   FleetCommand.Fallen d=all.get(k);
   t.addPara(d.name+" ("+FleetCommand.roleName(d.role)+"), commanded by "+d.commanderName+". Lost "+(d.lostWhen==null?"":d.lostWhen)+(d.lastLocName==null?"":", last seen near "+d.lastLocName)+".",Misc.getNegativeHighlightColor(),6f);
   t.addPara(FleetMemorial.serviceRecord(d),gray,2f);
   List<FleetCommand.Event> es=d.entries==null?new ArrayList<FleetCommand.Event>():d.entries;boolean all6=open.contains("fallen:"+d.id);
   int from=all6?0:Math.max(0,es.size()-SHOWN_ENTRIES);
   for(int i=es.size()-1;i>=from;i--){FleetCommand.Event e=es.get(i);dated(t,e.when+": "+e.text,1f,gray,e.when);}
   if(es.size()>SHOWN_ENTRIES)t.addButton(all6?"Show fewer entries":"Show all "+es.size()+" saved entries","fc:fallen:"+d.id,170,20,2);
  }
  if(all.size()>SHOWN_FALLEN)t.addPara((all.size()-SHOWN_FALLEN)+" older fallen fleet"+(all.size()-SHOWN_FALLEN==1?"":"s")+" not shown.",gray,4f);
 }
 /** Full description of one fleet; used by the per-fleet item. */
 static void describe(TooltipMakerAPI t,FleetCommand.Fleet f,boolean live,Set<String> fullHistory){
  Color gray=Misc.getGrayColor(),hl=Misc.getHighlightColor();
  // The commander first, large, then the fleet's ships.
  if(f.commanderPortrait!=null&&!f.commanderPortrait.isEmpty())try{t.addImage(f.commanderPortrait,128f,128f,8f);}catch(Throwable ignored){}
  t.addSectionHeading(f.name,Alignment.MID,6f);
  t.addPara(f.name+" - "+statusText(f),Misc.getBasePlayerColor(),3f);
  ships(t,f);
  t.addPara("Commander: "+f.commanderName+". Ships: "+join(f.shipNames,f.shipIds)+".",3f);
  if(!f.lostShips.isEmpty())t.addPara("Lost: "+join(f.lostShips,new ArrayList<String>(f.lostShips.keySet()))+".",Misc.getNegativeHighlightColor(),3f);
  if(live){
   boolean up=FleetComms.CONNECTED.equals(f.link)||!f.known.any;
   t.addPara("Link: "+FleetComms.describe(f.link,f.delay)+".",FleetComms.CONNECTED.equals(f.link)?hl:Misc.getNegativeHighlightColor(),3f);
   if(up){
    FleetCommand.Handle handle=null;try{handle=FleetCommand.world.find(f.id);}catch(Throwable ignored){}
    String where=handle==null||!handle.alive()?"unknown":handle.where();
    t.addPara("Location: "+where+". Role: "+FleetCommand.roleName(f.role)+", working from "+f.baseName+(f.baseLost?" (base unavailable)":"")+". Purse: "+FleetCommand.fundsText(f)+".",3f);
   }else{
    FleetCommand.Known k=f.known;
    dated(t,"Last report ("+age(FleetCommand.now()-k.day)+", "+k.when+"): "+(k.locName==null?"location unknown":k.locName)+", "+k.ships+" ship"+(k.ships==1?"":"s")+", about "+(int)k.budget+" credits left"+(k.rate>0?" (roughly "+Math.round(k.budget/k.rate)+" days)":"")+". The fleet may have changed since; this is what you were last told.",3f,Misc.getTextColor(),age(FleetCommand.now()-k.day),k.when);
   }
   String obj=up?FleetCommand.objective(f):f.known.objective;
   t.addPara("Objective: "+(obj==null?(f.standDown?"standing down at the base":"working from its base"):obj)+". "+f.trips+" trip"+(f.trips==1?"":"s")+" completed; "+(FleetCommand.PRIVATEER.equals(f.role)?f.bounties+" bount"+(f.bounties==1?"y":"ies")+" collected, worth about "+(int)f.earned+" credits, of which it kept "+(int)f.kept+" and the rest came to you.":FleetCommand.TRADER.equals(f.role)?f.runs+" trading run"+(f.runs==1?"":"s")+" for a profit of about "+(int)f.tradeProfit+" credits, of which it kept "+(int)f.kept+" and the rest came to you; "+f.delivered+" units delivered to the base's storage."+(f.dockShipsSold>0?" Sold "+f.dockShipsSold+" of your ship"+(f.dockShipsSold==1?"":"s")+" from Sale Docks for "+(int)f.dockSales+" credits; commission kept "+(int)f.dockKept+".":""):"hauled about "+(int)f.earned+" credits' worth, of which it kept "+(int)f.kept+" credits and stored the rest at "+f.baseName+"."),3f);
   if(up&&f.carried!=null&&!f.carried.isEmpty())t.addPara("Carrying recovered cargo: "+f.carried+". It comes back with the fleet when it rejoins you.",Misc.getPositiveHighlightColor(),3f);
   List<FleetCommand.Order> waiting=FleetCommand.pending(f);
   for(FleetCommand.Order o:waiting)t.addPara("Order on its way: "+o.text+" (sent "+o.sentWhen+(o.deliverDay<0?", waiting for contact":", arrives in "+String.format("%.1f",Math.max(0f,o.deliverDay-FleetCommand.now()))+" days")+").",Misc.getHighlightColor(),1f);
   {
    t.addButton("Recall to base and stand down","fc:recall:"+f.id,330,22,2);
    t.addButton(f.standDown?"Resume "+(FleetCommand.TRADER.equals(f.role)?"trading":FleetCommand.PRIVATEER.equals(f.role)?"hunting":"exploring"):"Stand down at your next visit to the base","fc:standdown:"+f.id,330,22,2);
    t.addButton("Move base... ("+(f.baseName==null?"none":f.baseName)+")","fc:base:"+f.id,330,22,2);
    t.addButton("Fleet keeps "+Math.round(f.cut*100)+"% of "+(FleetCommand.TRADER.equals(f.role)?"profit":FleetCommand.PRIVATEER.equals(f.role)?"bounties":"earnings")+" (change)","fc:cut:"+f.id,330,22,2);
    t.addButton("Give 50,000","fc:purse50000:"+f.id,110,22,6);t.addButton("Give 100,000","fc:purse100000:"+f.id,110,22,2);t.addButton("Give 200,000","fc:purse200000:"+f.id,110,22,2);
   }
   if(FleetCommand.canReabsorb(f))t.addButton("Rejoin my fleet","fc:rejoin:"+f.id,170,22,2);
   else t.addPara("To take it back into your fleet, bring yours next to it.",gray,2f);
  }
  boolean full=fullHistory.contains(f.id);int n=f.history.size(),from=full?0:Math.max(0,n-8);
  t.addPara("History"+(n>8?(full?" (all "+n+" entries)":" (latest 8 of "+n+")"):"")+":",hl,6f);
  for(int i=n-1;i>=from;i--){FleetCommand.Event e=f.history.get(i);dated(t,e.when+": "+e.text+(e.received==null?"":" (received "+e.received+")"),1f,gray,e.when,e.received);}
  if(n>8)t.addButton(full?"Show latest only":"Show full history","fc:hist:"+f.id,170,20,4);
 }
/** Ship cells per row: four fit the narrow right-hand panel with room to spare (six ran off its edge). */
 static final int MAX_COLS=4;
/** Sprites of every ship in the fleet, one cell each so hovering names the ship: live ones as the game draws a fleet list, otherwise the hull sprites last seen. */
 static void ships(TooltipMakerAPI t,FleetCommand.Fleet f){
  try{
   List<com.fs.starfarer.api.fleet.FleetMemberAPI> members=FleetCommandWorld.membersOf(f);
   final float cell=56f,gap=6f;
   if(members!=null&&!members.isEmpty()){
    int cols=Math.min(members.size(),MAX_COLS),rows=(members.size()+cols-1)/cols;
    com.fs.starfarer.api.ui.CustomPanelAPI panel=com.fs.starfarer.api.Global.getSettings().createCustom(cols*(cell+gap),rows*(cell+gap),null);
    for(int i=0;i<members.size();i++){
     com.fs.starfarer.api.fleet.FleetMemberAPI m=members.get(i);
     TooltipMakerAPI e=panel.createUIElement(cell,cell,false);
     e.addShipList(1,1,cell,Misc.getBasePlayerColor(),java.util.Collections.singletonList(m),0f);
     String cap=m.getCaptain()==null||m.getCaptain().isDefault()?null:m.getCaptain().getNameString();
     e.addTooltipToPrevious(nameTip(m.getShipName(),m.getHullSpec().getHullNameWithDashClass()+(cap==null?"":", captain "+cap)),TooltipMakerAPI.TooltipLocation.BELOW);
     panel.addUIElement(e).inTL((i%cols)*(cell+gap),(i/cols)*(cell+gap));
    }
    t.addCustom(panel,4f);return;
   }
   if(f.shipSprites!=null&&!f.shipSprites.isEmpty()){
    List<String> ids=new ArrayList<String>(),sprites=new ArrayList<String>();for(String id:f.shipIds){String sp=f.shipSprites.get(id);if(sp!=null){ids.add(id);sprites.add(sp);}}
    int cols=Math.min(Math.max(sprites.size(),1),MAX_COLS),rows=(sprites.size()+cols-1)/cols;
    com.fs.starfarer.api.ui.CustomPanelAPI panel=com.fs.starfarer.api.Global.getSettings().createCustom(cols*(cell+gap),rows*(cell+gap),null);
    for(int i=0;i<sprites.size();i++){
     TooltipMakerAPI e=panel.createUIElement(cell,cell,false);
     e.addImage(sprites.get(i),cell,cell,0f);
     String n=f.shipNames.get(ids.get(i));
     e.addTooltipToPrevious(nameTip(n==null?"Ship":n,null),TooltipMakerAPI.TooltipLocation.BELOW);
     panel.addUIElement(e).inTL((i%cols)*(cell+gap),(i/cols)*(cell+gap));
    }
    t.addCustom(panel,4f);
   }
  }catch(Throwable ignored){/* the ship names below still list them */}
 }
 /** Small hover tip: the ship's name, and its class and captain when known. */
 static TooltipMakerAPI.TooltipCreator nameTip(final String name,final String detail){
  return new com.fs.starfarer.api.ui.BaseTooltipCreator(){
   public float getTooltipWidth(Object o){return 260f;}
   public void createTooltip(TooltipMakerAPI tt,boolean expanded,Object o){
    tt.addPara(name,Misc.getHighlightColor(),0f);
    if(detail!=null)tt.addPara(detail,Misc.getGrayColor(),2f);
   }
  };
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
  if("ent".equals(p[1])){SectorEntityToken target=FleetCommandWorld.entityOf(p[2]);if(target!=null&&!target.isExpired())ui.showOnMap(target);else FleetCommand.world.tell("Fleet Command: that place can no longer be found.");return false;}
  if("base".equals(p[1])){ui.showDialog(Global.getSector().getPlayerFleet(),new FleetCommandDialog(FleetCommandDialog.BASE,fleet,ui));return false;}
  if("cut".equals(p[1])){FleetCommand.Fleet f=FleetCommand.get(fleet);String error=f==null?"That fleet cannot take orders.":FleetCommand.setCut(fleet,FleetBase.nextCut(f.cut));if(error!=null)FleetCommand.world.tell("Fleet Command: "+error);}
  else if("standdown".equals(p[1])){FleetCommand.Fleet f=FleetCommand.get(fleet);String error=f==null?"That fleet cannot take orders.":FleetCommand.standDown(fleet,!f.standDown);if(error!=null)FleetCommand.world.tell("Fleet Command: "+error);}
  else if("recall".equals(p[1])){String error=FleetCommand.recall(fleet,null);if(error!=null)FleetCommand.world.tell("Fleet Command: "+error);}
  else if(p[1].startsWith("purse")){String error=FleetCommand.fundPurse(fleet,Float.parseFloat(p[1].substring(5)));if(error!=null)FleetCommand.world.tell("Fleet Command: "+error);}
  else if("rejoin".equals(p[1])){String error=FleetCommand.reabsorb(fleet);if(error!=null)FleetCommand.world.tell("Fleet Command: "+error);else{refresh(ui);return false;}}
  else if("hist".equals(p[1])){if(!fullHistory.remove(fleet))fullHistory.add(fleet);}
  else if("fallen".equals(p[1])){if(!fullHistory.remove("fallen:"+fleet))fullHistory.add("fallen:"+fleet);}
  return true;
 }
 public void buttonPressConfirmed(Object id,IntelUIAPI ui){
  if(press(id,ui,this,fullHistory,new Runnable(){public void run(){showPast=!showPast;}}))ui.updateUIForItem(this);
 }
}
