package kete.fo;

import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;

/** Fleet Command dialogs: create an explorer fleet (ships, commander, base), move its base, or talk to one in space. */
public class FleetCommandDialog implements InteractionDialogPlugin{
 public static final int CREATE=0,ENCOUNTER=6,BASE=7;
 static final int PAGE=8;private int page=0;
 private final int mode;private final String fleetId;private final com.fs.starfarer.api.ui.IntelUIAPI ui;private InteractionDialogAPI dialog;
 private List<FleetMemberAPI> chosen=new ArrayList<FleetMemberAPI>();private FleetMemberAPI commander;private List<FleetCommand.Place> places=new ArrayList<FleetCommand.Place>();
 public FleetCommandDialog(int mode,String fleetId,com.fs.starfarer.api.ui.IntelUIAPI ui){this.mode=mode;this.fleetId=fleetId;this.ui=ui;}
 public FleetCommandDialog(int mode,String fleetId){this(mode,fleetId,null);}

 public void init(InteractionDialogAPI d){
  dialog=d;
  if(!FleetCommand.enabled()){d.getTextPanel().addPara("Fleet Command is switched off in the mod settings.");d.getOptionPanel().addOption("Close","close");return;}
  if(mode==ENCOUNTER)encounter();else if(mode==CREATE)pickShips();else if(mode==BASE)pickPlace();else pickPlace();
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
 private boolean creatingAuto;private String role=FleetCommand.EXPLORER;
 /** What the fleet will do: explore, or trade (stock the base, then buy low and sell high). */
 private void pickRole(){
  dialog.getOptionPanel().clearOptions();
  dialog.getTextPanel().addPara("Commander: "+commander.getCaptain().getNameString()+". What is the fleet for?");
  dialog.getTextPanel().addPara("Explorer: sweeps nearby systems from its base, salvages what it can, and keeps a share of what it finds.");
  dialog.getTextPanel().addPara("Trader: keeps the base stocked with supplies, fuel and heavy machinery first. When the base is stocked it buys low and sells high between markets in its range, keeps a share of the profit and pays the rest to you.");
  dialog.getTextPanel().addPara("Privateer: hunts the active bounties it expects to win, avoiding anything stronger than its commander would stand against, keeps a share of each reward and pays the rest to you.");
  dialog.getOptionPanel().addOption("Explorer fleet","role:explorer");
  dialog.getOptionPanel().addOption("Trader fleet","role:trader");
  dialog.getOptionPanel().addOption("Privateer fleet","role:privateer");
  dialog.getOptionPanel().addOption("Cancel","close");
 }
 /** Opening comms with one of your own fleets in space. */
 private void encounter(){
  FleetCommand.Fleet f=FleetCommand.get(fleetId);
  if(f==null||!f.active()){dialog.getTextPanel().addPara("There is nothing to say to that fleet.");dialog.getOptionPanel().addOption("Leave","close");return;}
  dialog.getTextPanel().addPara(f.name+" is under the command of "+f.commanderName+". Status: "+FleetCommandIntel.statusText(f)+". Funds: "+FleetCommand.fundsText(f)+".");
  if(FleetCommand.canReabsorb(f)){
   dialog.getOptionPanel().addOption("Reabsorb the fleet into mine","reabsorb");
   if(f.auto())dialog.getOptionPanel().addOption("Transfer ships and their captains to this fleet","transfer");
  }
  else dialog.getTextPanel().addPara("It is too far from your fleet to be reabsorbed.");
  dialog.getOptionPanel().addOption("Leave it to carry on","close");
 }
 /** Gives ships (with whoever commands them) from your fleet to this one. */
 private void pickTransfer(){
  final List<FleetMemberAPI> pool=FleetCommand.available();
  dialog.getOptionPanel().clearOptions();
  if(pool.isEmpty()){dialog.getTextPanel().addPara("You have no ships that can be sent. The flagship, fighter wings and ships already in a fleet cannot be.");dialog.getOptionPanel().addOption("Close","close");return;}
  dialog.getTextPanel().addPara("Choose the ships to hand over. Each keeps its captain; a captain you rescued from this fleet goes back aboard the ship of theirs that you recovered, if it has no captain now.");
  dialog.showFleetMemberPickerDialog("Choose ships to transfer","Transfer","Cancel",6,4,64f,false,true,pool,new FleetMemberPickerListener(){
   public void pickedFleetMembers(List<FleetMemberAPI> members){
    String e=members==null||members.isEmpty()?"No ships chosen.":FleetCommand.transfer(fleetId,new ArrayList<FleetMemberAPI>(members));
    dialog.getOptionPanel().clearOptions();dialog.getTextPanel().addPara(e==null?"The ships are now part of the fleet.":e);dialog.getOptionPanel().addOption("Done","close");
   }
   public void cancelledFleetMemberPicking(){dialog.getOptionPanel().clearOptions();dialog.getOptionPanel().addOption("Close","close");}
  });
 }
 private void pickPlace(){
  FleetCommand.Fleet f=FleetCommand.get(fleetId);
  if(!creatingAuto&&(f==null||!f.active())){dialog.getTextPanel().addPara("That fleet cannot take orders.");dialog.getOptionPanel().addOption("Close","close");return;}
  if(places.isEmpty())places=FleetCommand.world.bases();
  dialog.getOptionPanel().clearOptions();
  int pages=Math.max(1,(places.size()+PAGE-1)/PAGE);page=Math.max(0,Math.min(page,pages-1));
  dialog.getTextPanel().addPara("Choose the base: a friendly market where you can use storage. The fleet unloads its finds there and takes supplies and fuel from the base's storage first.");
  if(places.isEmpty())dialog.getTextPanel().addPara("There is no friendly market where you can use storage.");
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
  dialog.getTextPanel().addPara(p.name+" - make this the base?");
  dialog.getOptionPanel().addOption("Confirm","confirm");dialog.getOptionPanel().addOption("Choose a different place","back");dialog.getOptionPanel().addOption("Cancel","close");
 }
 private int chosenPlace=-1;
 private void done(String error,String okText){
  dialog.getOptionPanel().clearOptions();dialog.getTextPanel().addPara(error==null?okText:error);dialog.getOptionPanel().addOption("Close","close");
  FleetCommandIntel.refresh(ui);// show the change in Intel without leaving it
 }
 public void optionSelected(String text,Object id){
  String s=String.valueOf(id);
  if("close".equals(s)){FleetCommandIntel.refresh(ui);dialog.dismiss();return;}
  if("again".equals(s)){dialog.getOptionPanel().clearOptions();pickShips();return;}
  if(s.startsWith("cmd:")){List<FleetMemberAPI> who=FleetCommand.commanders(chosen);int i=Integer.parseInt(s.substring(4));if(i>=0&&i<who.size()){commander=who.get(i);pickRole();}return;}
  if(s.startsWith("role:")){role=s.substring(5);creatingAuto=true;places=new ArrayList<FleetCommand.Place>();page=0;pickPlace();return;}
  if("transfer".equals(s)){pickTransfer();return;}
  if("reabsorb".equals(s)){String e=FleetCommand.reabsorb(fleetId);dialog.getOptionPanel().clearOptions();dialog.getTextPanel().addPara(e==null?"The ships rejoin your fleet. What is left of its purse is returned to you.":e);dialog.getOptionPanel().addOption("Done","close");return;}
  if("prev".equals(s)){page--;pickPlace();return;}
  if("next".equals(s)){page++;pickPlace();return;}
  if("back".equals(s)){try{dialog.getVisualPanel().removeMapMarkerFromPersonInfo();}catch(Throwable ignored){}pickPlace();return;}
  if(s.startsWith("place:")){int i=Integer.parseInt(s.substring(6));if(i>=0&&i<places.size())preview(i);return;}
  if("confirm".equals(s)){
   int i=chosenPlace;if(i<0||i>=places.size())return;FleetCommand.Place p=places.get(i);
   if(creatingAuto){String name=commander.getCaptain().getName()==null?null:commander.getCaptain().getName().getLast()+(FleetCommand.TRADER.equals(role)?"'s traders":FleetCommand.PRIVATEER.equals(role)?"'s privateers":"'s explorers");
    done(FleetCommand.createAutonomous(name,chosen,commander,p,role),"The "+FleetCommand.roleName(role).toLowerCase()+" fleet is formed and heading for "+p.name+". It will dock there and set out on its own. Change its share, base or orders from Intel > Fleet Command.");return;}
   if(mode==BASE){FleetCommand.Fleet bf=FleetCommand.get(fleetId);done(FleetCommand.setBase(fleetId,p),"Order sent: move base to "+p.name+". "+(bf==null?"":FleetComms.describe(bf.link,bf.delay)+"; see the order status in the fleet's page."));return;}
  }
 }
 public void optionMousedOver(String text,Object id){}public void advance(float a){}public void backFromEngagement(EngagementResultAPI r){}public Object getContext(){return null;}public Map<String,MemoryAPI> getMemoryMap(){return null;}
}
