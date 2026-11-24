package kete.fo;

import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;

/** Fleet Command dialogs: create a fleet (ships, commander, budget), or choose a destination to send or recall one. */
public class FleetCommandDialog implements InteractionDialogPlugin{
 public static final int CREATE=0,SEND=1,RECALL=2,PATROL=3,MISSION=4,HOME=5,ENCOUNTER=6,BASE=7;
 static final int PAGE=8;private int page=0;
 static final int[] BUDGETS={10000,25000,50000,100000,250000};
 private final int mode;private final String fleetId;private final com.fs.starfarer.api.ui.IntelUIAPI ui;private InteractionDialogAPI dialog;
 private List<FleetMemberAPI> chosen=new ArrayList<FleetMemberAPI>();private FleetMemberAPI commander;private List<FleetCommand.Place> places=new ArrayList<FleetCommand.Place>();private List<String[]> missions=new ArrayList<String[]>();
 public FleetCommandDialog(int mode,String fleetId,com.fs.starfarer.api.ui.IntelUIAPI ui){this.mode=mode;this.fleetId=fleetId;this.ui=ui;}
 public FleetCommandDialog(int mode,String fleetId){this(mode,fleetId,null);}

 public void init(InteractionDialogAPI d){
  dialog=d;
  if(!FleetCommand.enabled()){d.getTextPanel().addPara("Fleet Command is switched off in the mod settings.");d.getOptionPanel().addOption("Close","close");return;}
  if(mode==ENCOUNTER)encounter();else if(mode==CREATE)pickShips();else if(mode==BASE)pickPlace();else if(mode==MISSION)pickMission();else pickPlace();
 }
 private void pickShips(){
  final List<FleetMemberAPI> pool=FleetCommand.available();
  if(pool.isEmpty()){dialog.getTextPanel().addPara("You have no ships that can be sent away. The flagship, fighter wings and ships already in a fleet are not available.");dialog.getOptionPanel().addOption("Close","close");return;}
  dialog.getTextPanel().addPara("Choose the ships for the new fleet. They leave your fleet and keep their captains, Command Crew assignments and AI records. A commander (a human officer on one of these ships) is required.");
  dialog.showFleetMemberPickerDialog("Choose fleet ships","Choose","Cancel",6,4,64f,false,true,pool,new FleetMemberPickerListener(){
   public void pickedFleetMembers(List<FleetMemberAPI> members){chosen=new ArrayList<FleetMemberAPI>(members==null?new ArrayList<FleetMemberAPI>():members);pickCommander();}
   public void cancelledFleetMemberPicking(){dialog.dismiss();}
  });
 }
 private void pickCommander(){
  dialog.getOptionPanel().clearOptions();
  if(chosen.isEmpty()){dialog.getTextPanel().addPara("No ships chosen.");dialog.getOptionPanel().addOption("Close","close");return;}
  List<FleetMemberAPI> who=FleetCommand.commanders(chosen);
  if(who.isEmpty()){dialog.getTextPanel().addPara("None of those ships has a human officer to command the fleet. Assign an officer to one of them, or choose different ships.");dialog.getOptionPanel().addOption("Choose again","again");dialog.getOptionPanel().addOption("Cancel","close");return;}
  dialog.getTextPanel().addPara("Chosen: "+chosen.size()+" ship"+(chosen.size()==1?"":"s")+". Who commands the fleet?");
  for(int i=0;i<who.size();i++)dialog.getOptionPanel().addOption(who.get(i).getCaptain().getNameString()+" ("+who.get(i).getShipName()+")","cmd:"+i);
  dialog.getOptionPanel().addOption("Cancel","close");
 }
 private boolean creatingAuto;
 /** Directed fleets are prepaid and take orders; Explorer fleets work out of a base and pay their own way. */
 private void pickKind(){
  dialog.getOptionPanel().clearOptions();
  dialog.getTextPanel().addPara("Commander: "+commander.getCaptain().getNameString()+". What kind of fleet is this?");
  dialog.getTextPanel().addPara("Directed fleet: paid from a prepaid operating budget and sent where you say.");
  dialog.getTextPanel().addPara("Explorer fleet: works out of a base you choose. It sweeps nearby systems for you, unloads its finds into the base's storage, keeps "+Math.round(FleetBase.DEFAULT_CUT*100)+"% of their value to pay for its own supplies and repairs, and never needs a budget. You can change its share, move its base, stand it down or recall it.");
  dialog.getOptionPanel().addOption("Directed fleet (prepaid budget)","kind:directed");
  dialog.getOptionPanel().addOption("Explorer fleet (works from a base)","kind:explorer");
  dialog.getOptionPanel().addOption("Cancel","close");
 }
 private void pickBudget(){
  dialog.getOptionPanel().clearOptions();
  float daily=FleetCommand.dailyCost(chosen);
  dialog.getTextPanel().addPara("Commander: "+commander.getCaptain().getNameString()+". The fleet's running cost is about "+(int)daily+" credits a day, paid from a prepaid operating budget. When the budget is spent the fleet is recalled. Unspent budget is returned when the fleet rejoins you.");
  boolean any=false;
  for(int b:BUDGETS){if(b<FleetCommand.minBudget()||b>FleetCommand.world.credits())continue;any=true;dialog.getOptionPanel().addOption("Budget "+b+" credits"+(daily>0?" (about "+(int)(b/daily)+" days)":""),"budget:"+b);}
  if(!any)dialog.getTextPanel().addPara("You cannot afford the minimum budget of "+FleetCommand.minBudget()+" credits.");
  dialog.getOptionPanel().addOption("Cancel","close");
 }
 /** Opening comms with one of your own fleets in space. */
 private void encounter(){
  FleetCommand.Fleet f=FleetCommand.get(fleetId);
  if(f==null||!f.active()){dialog.getTextPanel().addPara("There is nothing to say to that fleet.");dialog.getOptionPanel().addOption("Leave","close");return;}
  dialog.getTextPanel().addPara(f.name+" is under the command of "+f.commanderName+". Status: "+FleetCommandIntel.statusText(f)+". Funds: "+FleetCommand.fundsText(f)+".");
  if(FleetCommand.canReabsorb(f))dialog.getOptionPanel().addOption("Reabsorb the fleet into mine","reabsorb");
  else dialog.getTextPanel().addPara("It is too far from your fleet to be reabsorbed.");
  dialog.getOptionPanel().addOption("Leave it to carry on","close");
 }
 private void pickPlace(){
  FleetCommand.Fleet f=FleetCommand.get(fleetId);
  if(!creatingAuto&&(f==null||!f.active())){dialog.getTextPanel().addPara("That fleet cannot take orders.");dialog.getOptionPanel().addOption("Close","close");return;}
  if(places.isEmpty())places=mode==PATROL?FleetCommand.world.systems():(mode==BASE||creatingAuto)?FleetCommand.world.bases():FleetCommand.world.places();
  dialog.getOptionPanel().clearOptions();
  int pages=Math.max(1,(places.size()+PAGE-1)/PAGE);page=Math.max(0,Math.min(page,pages-1));
  dialog.getTextPanel().addPara((mode==BASE||creatingAuto)?"Choose the base: a friendly market where you can use storage. The fleet unloads its finds there and takes supplies and fuel from the base's storage first.":mode==PATROL?"Which system should "+f.name+" patrol? It visits the friendly places there in turn until you give new orders.":mode==RECALL?"Where should "+f.name+" wait for you?":mode==HOME?"Where is home for "+f.name+"? It returns there when recalled or when its standing order says to go home. Now: "+(f.homeName==null?"not set":f.homeName)+".":"Where should "+f.name+" go? It holds position there until its standing order says otherwise. "+FleetComms.describe(f.link,f.delay)+". Places are listed nearest first; choosing one shows it on the map before you confirm.");
  if(places.isEmpty())dialog.getTextPanel().addPara(mode==PATROL?"There is no friendly system to patrol.":(mode==BASE||creatingAuto)?"There is no friendly market where you can use storage.":"There is no friendly market to send it to.");
  for(int i=page*PAGE;i<Math.min(places.size(),(page+1)*PAGE);i++)dialog.getOptionPanel().addOption(places.get(i).name,"place:"+i);
  if(page>0)dialog.getOptionPanel().addOption("Nearer places","prev");
  if(page<pages-1)dialog.getOptionPanel().addOption("More distant places (page "+(page+2)+" of "+pages+")","next");
  dialog.getOptionPanel().addOption("Cancel","close");
 }
 /** Shows the chosen place on the map and asks for confirmation. */
 private void preview(int i){
  FleetCommand.Place p=places.get(i);chosenPlace=i;
  dialog.getOptionPanel().clearOptions();
  try{
   com.fs.starfarer.api.campaign.SectorEntityToken e=FleetCommandWorld.entityOf(p.id);
   if(e!=null)dialog.getVisualPanel().showMapMarker(e,p.name,com.fs.starfarer.api.util.Misc.getBasePlayerColor(),true,null,null,null);
  }catch(Throwable ignored){}
  dialog.getTextPanel().addPara(p.name+((mode==BASE||creatingAuto)?" - make this the base?":mode==PATROL?" - patrol it?":mode==HOME?" - make this home?":mode==RECALL?" - recall there?":" - send the fleet there?"));
  dialog.getOptionPanel().addOption("Confirm","confirm");dialog.getOptionPanel().addOption("Choose a different place","back");dialog.getOptionPanel().addOption("Cancel","close");
 }
 private int chosenPlace=-1;
 private static final String[][] CATEGORIES={
  {"salvage","Salvage a derelict or cache","Takes an unguarded wreck or cache, including whole derelict ships."},
  {"sweep","Sweep a system","Starts at the system's jump point: finds and visits everything, salvages what is unguarded, surveys planets, lists the rest for you."},
  {"scout","Scout a place","Visit and report only; nothing is touched."},
  {"hunt","Hunt in a system","Look for hostile fleets for up to "+(int)FleetCommand.HUNT_DAYS+" days."},
  {"recover","Recover a lost ship","Bring a lost ship back from its wreck."},
  {"rescue","Rescue a missing captain","Pick up a captain; they come home with the fleet."}};
 /** First step: the kinds of mission, each its own conversation option. */
 private void pickMission(){
  FleetCommand.Fleet f=FleetCommand.get(fleetId);
  if(f==null||!f.shownActive()){dialog.getTextPanel().addPara("That fleet cannot take orders.");dialog.getOptionPanel().addOption("Close","close");return;}
  missions.clear();
  for(FleetCommand.Wreck w:FleetRecovery.knownWrecks())missions.add(new String[]{"recover",w.id,"the wreck of "+w.shipName,hullSprite(w.hull),w.locName==null?null:"Near "+w.locName});
  for(FleetCommand.Captain c:FleetRecovery.knownMissing())missions.add(new String[]{"rescue",c.id,c.name,null,c.locName==null?null:"Near "+c.locName});
  for(FleetCommand.Target t:FleetCommand.world.targets())missions.add(new String[]{t.kind,t.id,t.name,t.icon,null});
  for(FleetCommand.Place s:FleetCommand.world.sweepSystems()){missions.add(new String[]{"sweep",s.id,s.name,null,null});}
  for(FleetCommand.Place s:FleetCommand.world.systems())missions.add(new String[]{"hunt",s.id,s.name,null,null});
  dialog.getOptionPanel().clearOptions();
  dialog.getTextPanel().addPara("What kind of mission for "+f.name+"? If hostile forces are close when it arrives, the fleet withdraws and reports. The commander's personality and the hard safety limits still decide when to fall back. "+FleetComms.describe(f.link,f.delay)+".");
  boolean any=false;
  for(int c=0;c<CATEGORIES.length;c++){
   int n=0;for(String[] m:missions)if(inCategory(m[0],CATEGORIES[c][0]))n++;
   if(n==0)continue;any=true;
   dialog.getOptionPanel().addOption(CATEGORIES[c][1]+" ("+n+")","cat:"+c);
   dialog.getOptionPanel().setTooltip("cat:"+c,CATEGORIES[c][2]);
  }
  if(!any)dialog.getTextPanel().addPara("There are no known targets yet. Explore systems and find derelicts first.");
  dialog.getOptionPanel().addOption("Cancel","close");
 }
 /** Salvage and scout share a target list: a target is salvage or scout depending on what a fleet can do with it. */
 private static boolean inCategory(String kind,String category){return kind.equals(category);}
 private static String hullSprite(String hullId){try{return hullId==null?null:Global.getSettings().getHullSpec(hullId).getSpriteName();}catch(Throwable t){return null;}}
 /** Second step: a grid of the choices of one kind. */
 private void showCategory(int c){
  final String kind=CATEGORIES[c][0];final List<String[]> subset=new ArrayList<String[]>();
  for(String[] m:missions)if(inCategory(m[0],kind))subset.add(m);
  List<MissionGrid.Tile> tiles=new ArrayList<MissionGrid.Tile>();
  for(int i=0;i<subset.size();i++){String[] m=subset.get(i);tiles.add(new MissionGrid.Tile(String.valueOf(missions.indexOf(m)),m[2],m[4],m[3]));}
  dialog.getOptionPanel().clearOptions();dialog.getTextPanel().addPara(CATEGORIES[c][1]+": choose a target in the window.");
  try{
   MissionGrid.open(dialog,CATEGORIES[c][1],tiles,new MissionGrid.Result(){
    public void picked(String id){send(Integer.parseInt(id));}
    public void cancelled(){dialog.getOptionPanel().clearOptions();pickMission();}
   });
  }catch(Throwable e){
   // No grid available: fall back to plain options.
   dialog.getOptionPanel().clearOptions();
   for(String[] m:subset)dialog.getOptionPanel().addOption(m[2],"mission:"+missions.indexOf(m));
   dialog.getOptionPanel().addOption("Back","missions");
  }
 }
 private void send(int i){
  if(i<0||i>=missions.size())return;String[] m=missions.get(i);
  String error=FleetCommand.mission(fleetId,m[0],m[1],m[2]);FleetCommand.Fleet f=FleetCommand.get(fleetId);
  done(error,"Order sent: "+m[0]+" "+m[2]+". "+(f==null?"":FleetComms.describe(f.link,f.delay)+"; see the order status in the fleet's page."));
 }
 private void done(String error,String okText){
  dialog.getOptionPanel().clearOptions();dialog.getTextPanel().addPara(error==null?okText:error);dialog.getOptionPanel().addOption("Close","close");
  FleetCommandIntel.refresh(ui);// show the change in Intel without leaving it
 }
 public void optionSelected(String text,Object id){
  String s=String.valueOf(id);
  if("close".equals(s)){FleetCommandIntel.refresh(ui);dialog.dismiss();return;}
  if("again".equals(s)){dialog.getOptionPanel().clearOptions();pickShips();return;}
  if(s.startsWith("cmd:")){List<FleetMemberAPI> who=FleetCommand.commanders(chosen);int i=Integer.parseInt(s.substring(4));if(i>=0&&i<who.size()){commander=who.get(i);pickKind();}return;}
  if("kind:directed".equals(s)){creatingAuto=false;pickBudget();return;}
  if("kind:explorer".equals(s)){creatingAuto=true;places=new ArrayList<FleetCommand.Place>();page=0;pickPlace();return;}
  if(s.startsWith("budget:")){
   float budget=Float.parseFloat(s.substring(7));String name=commander.getCaptain().getName()==null?null:commander.getCaptain().getName().getLast()+"'s fleet";
   done(FleetCommand.create(name,chosen,commander,budget),"The fleet is formed and waiting beside you. Send it somewhere from Intel > Fleet Command.");return;
  }
  if(s.startsWith("cat:")){showCategory(Integer.parseInt(s.substring(4)));return;}
  if("missions".equals(s)){dialog.getOptionPanel().clearOptions();pickMission();return;}
  if(s.startsWith("mission:")){send(Integer.parseInt(s.substring(8)));return;}
  if("reabsorb".equals(s)){String e=FleetCommand.reabsorb(fleetId);dialog.getOptionPanel().clearOptions();dialog.getTextPanel().addPara(e==null?"The ships rejoin your fleet. What is left of the budget is returned to you.":e);dialog.getOptionPanel().addOption("Done","close");return;}
  if("prev".equals(s)){page--;pickPlace();return;}
  if("next".equals(s)){page++;pickPlace();return;}
  if("back".equals(s)){try{dialog.getVisualPanel().removeMapMarkerFromPersonInfo();}catch(Throwable ignored){}pickPlace();return;}
  if(s.startsWith("place:")){int i=Integer.parseInt(s.substring(6));if(i>=0&&i<places.size())preview(i);return;}
  if("confirm".equals(s)){
   int i=chosenPlace;if(i<0||i>=places.size())return;FleetCommand.Place p=places.get(i);
   if(mode==HOME){done(FleetCommand.setHome(fleetId,p),p.name+" is now home.");return;}
   if(creatingAuto){String name=commander.getCaptain().getName()==null?null:commander.getCaptain().getName().getLast()+"'s explorers";
    done(FleetCommand.createAutonomous(name,chosen,commander,p),"The explorer fleet is formed and heading for "+p.name+". It will unload there and set out on its own. Change its share, base or orders from Intel > Fleet Command.");return;}
   if(mode==BASE){FleetCommand.Fleet bf=FleetCommand.get(fleetId);done(FleetCommand.setBase(fleetId,p),"Order sent: move base to "+p.name+". "+(bf==null?"":FleetComms.describe(bf.link,bf.delay)+"; see the order status in the fleet's page."));return;}
   String error=mode==PATROL?FleetCommand.patrol(fleetId,p):mode==RECALL?FleetCommand.recall(fleetId,p):FleetCommand.sendTo(fleetId,p);
   FleetCommand.Fleet f=FleetCommand.get(fleetId);
   done(error,"Order sent: "+(mode==PATROL?"patrol ":"go to ")+p.name+". "+(f==null?"":FleetComms.describe(f.link,f.delay)+"; see the order status in the fleet's page."));
  }
 }
 public void optionMousedOver(String text,Object id){}public void advance(float a){}public void backFromEngagement(EngagementResultAPI r){}public Object getContext(){return null;}public Map<String,MemoryAPI> getMemoryMap(){return null;}
}
