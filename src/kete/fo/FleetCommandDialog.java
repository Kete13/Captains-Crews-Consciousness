package kete.fo;

import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;

/** Fleet Command dialogs: create a fleet (ships, commander, budget), or choose a destination to send or recall one. */
public class FleetCommandDialog implements InteractionDialogPlugin{
 public static final int CREATE=0,SEND=1,RECALL=2,PATROL=3,MISSION=4,HOME=5,ENCOUNTER=6;
 static final int PAGE=8;private int page=0;
 static final int[] BUDGETS={10000,25000,50000,100000,250000};
 private final int mode;private final String fleetId;private final com.fs.starfarer.api.ui.IntelUIAPI ui;private InteractionDialogAPI dialog;
 private List<FleetMemberAPI> chosen=new ArrayList<FleetMemberAPI>();private FleetMemberAPI commander;private List<FleetCommand.Place> places=new ArrayList<FleetCommand.Place>();private List<String[]> missions=new ArrayList<String[]>();
 public FleetCommandDialog(int mode,String fleetId,com.fs.starfarer.api.ui.IntelUIAPI ui){this.mode=mode;this.fleetId=fleetId;this.ui=ui;}
 public FleetCommandDialog(int mode,String fleetId){this(mode,fleetId,null);}

 public void init(InteractionDialogAPI d){
  dialog=d;
  if(!FleetCommand.enabled()){d.getTextPanel().addPara("Fleet Command is switched off in the mod settings.");d.getOptionPanel().addOption("Close","close");return;}
  if(mode==ENCOUNTER)encounter();else if(mode==CREATE)pickShips();else if(mode==MISSION)pickMission();else pickPlace();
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
  if(f==null||!f.active()){dialog.getTextPanel().addPara("That fleet cannot take orders.");dialog.getOptionPanel().addOption("Close","close");return;}
  if(places.isEmpty())places=mode==PATROL?FleetCommand.world.systems():FleetCommand.world.places();
  dialog.getOptionPanel().clearOptions();
  int pages=Math.max(1,(places.size()+PAGE-1)/PAGE);page=Math.max(0,Math.min(page,pages-1));
  dialog.getTextPanel().addPara(mode==PATROL?"Which system should "+f.name+" patrol? It visits the friendly places there in turn until you give new orders.":mode==RECALL?"Where should "+f.name+" wait for you?":mode==HOME?"Where is home for "+f.name+"? It returns there when recalled or when its standing order says to go home. Now: "+(f.homeName==null?"not set":f.homeName)+".":"Where should "+f.name+" go? It holds position there until its standing order says otherwise. "+FleetComms.describe(f.link,f.delay)+". Places are listed nearest first; choosing one shows it on the map before you confirm.");
  if(places.isEmpty())dialog.getTextPanel().addPara(mode==PATROL?"There is no friendly system to patrol.":"There is no friendly market to send it to.");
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
  dialog.getTextPanel().addPara(p.name+(mode==PATROL?" - patrol it?":mode==HOME?" - make this home?":mode==RECALL?" - recall there?":" - send the fleet there?"));
  dialog.getOptionPanel().addOption("Confirm","confirm");dialog.getOptionPanel().addOption("Choose a different place","back");dialog.getOptionPanel().addOption("Cancel","close");
 }
 private int chosenPlace=-1;
 /** The available objectives: known salvage and scouting targets, and hunts in known systems. */
 private void pickMission(){
  FleetCommand.Fleet f=FleetCommand.get(fleetId);
  if(f==null||!f.shownActive()){dialog.getTextPanel().addPara("That fleet cannot take orders.");dialog.getOptionPanel().addOption("Close","close");return;}
  missions.clear();
  for(FleetCommand.Wreck w:FleetRecovery.knownWrecks())missions.add(new String[]{"recover",w.id,"the wreck of "+w.shipName});
  for(FleetCommand.Captain c:FleetRecovery.knownMissing())missions.add(new String[]{"rescue",c.id,c.name});
  int n=0;for(FleetCommand.Target t:FleetCommand.world.targets()){if(n++>=8)break;missions.add(new String[]{t.kind,t.id,t.name});}
  n=0;for(FleetCommand.Place s:FleetCommand.world.systems()){if(n++>=4)break;missions.add(new String[]{"hunt",s.id,s.name});}
  n=0;for(FleetCommand.Place s:FleetCommand.world.sweepSystems()){if(n++>=6)break;missions.add(new String[]{"sweep",s.id,s.name});}
  dialog.getTextPanel().addPara("Choose an objective for "+f.name+". Recover brings back a lost ship from its wreck; rescue picks up a missing captain, who comes home with the fleet. If hostile forces are close when it arrives, the fleet withdraws and reports. Salvage recovers a target that has nothing guarding it, including whole derelict ships; anything else is only scouted and left exactly as it was. Sweep sends the fleet to a whole system to find and visit everything in it, salvage what is unguarded and survey the planets; anything defended or special is listed for you to decide. A hunt looks for hostile fleets in a system for up to "+(int)FleetCommand.HUNT_DAYS+" days. The commander's personality and the hard safety limits still decide when to fall back. "+FleetComms.describe(f.link,f.delay)+".");
  if(missions.isEmpty())dialog.getTextPanel().addPara("There are no known targets yet. Explore systems and find derelicts first.");
  for(int i=0;i<missions.size();i++){String[] m=missions.get(i);dialog.getOptionPanel().addOption(("salvage".equals(m[0])?"Salvage: ":"scout".equals(m[0])?"Scout: ":"recover".equals(m[0])?"Recover: ":"rescue".equals(m[0])?"Rescue: ":"sweep".equals(m[0])?"Sweep: ":"Hunt in ")+m[2],"mission:"+i);}
  dialog.getOptionPanel().addOption("Cancel","close");
 }
 private void done(String error,String okText){
  dialog.getOptionPanel().clearOptions();dialog.getTextPanel().addPara(error==null?okText:error);dialog.getOptionPanel().addOption("Close","close");
  FleetCommandIntel.refresh(ui);// show the change in Intel without leaving it
 }
 public void optionSelected(String text,Object id){
  String s=String.valueOf(id);
  if("close".equals(s)){FleetCommandIntel.refresh(ui);dialog.dismiss();return;}
  if("again".equals(s)){dialog.getOptionPanel().clearOptions();pickShips();return;}
  if(s.startsWith("cmd:")){List<FleetMemberAPI> who=FleetCommand.commanders(chosen);int i=Integer.parseInt(s.substring(4));if(i>=0&&i<who.size()){commander=who.get(i);pickBudget();}return;}
  if(s.startsWith("budget:")){
   float budget=Float.parseFloat(s.substring(7));String name=commander.getCaptain().getName()==null?null:commander.getCaptain().getName().getLast()+"'s fleet";
   done(FleetCommand.create(name,chosen,commander,budget),"The fleet is formed and waiting beside you. Send it somewhere from Intel > Fleet Command.");return;
  }
  if(s.startsWith("mission:")){
   int i=Integer.parseInt(s.substring(8));if(i<0||i>=missions.size())return;String[] m=missions.get(i);
   String error=FleetCommand.mission(fleetId,m[0],m[1],m[2]);FleetCommand.Fleet f=FleetCommand.get(fleetId);
   done(error,"Order sent: "+m[0]+" "+m[2]+". "+(f==null?"":FleetComms.describe(f.link,f.delay)+"; see the order status in the fleet's page."));return;
  }
  if("reabsorb".equals(s)){String e=FleetCommand.reabsorb(fleetId);dialog.getOptionPanel().clearOptions();dialog.getTextPanel().addPara(e==null?"The ships rejoin your fleet. What is left of the budget is returned to you.":e);dialog.getOptionPanel().addOption("Done","close");return;}
  if("prev".equals(s)){page--;pickPlace();return;}
  if("next".equals(s)){page++;pickPlace();return;}
  if("back".equals(s)){try{dialog.getVisualPanel().removeMapMarkerFromPersonInfo();}catch(Throwable ignored){}pickPlace();return;}
  if(s.startsWith("place:")){int i=Integer.parseInt(s.substring(6));if(i>=0&&i<places.size())preview(i);return;}
  if("confirm".equals(s)){
   int i=chosenPlace;if(i<0||i>=places.size())return;FleetCommand.Place p=places.get(i);
   if(mode==HOME){done(FleetCommand.setHome(fleetId,p),p.name+" is now home.");return;}
   String error=mode==PATROL?FleetCommand.patrol(fleetId,p):mode==RECALL?FleetCommand.recall(fleetId,p):FleetCommand.sendTo(fleetId,p);
   FleetCommand.Fleet f=FleetCommand.get(fleetId);
   done(error,"Order sent: "+(mode==PATROL?"patrol ":"go to ")+p.name+". "+(f==null?"":FleetComms.describe(f.link,f.delay)+"; see the order status in the fleet's page."));
  }
 }
 public void optionMousedOver(String text,Object id){}public void advance(float a){}public void backFromEngagement(EngagementResultAPI r){}public Object getContext(){return null;}public Map<String,MemoryAPI> getMemoryMap(){return null;}
}
