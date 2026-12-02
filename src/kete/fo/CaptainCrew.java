package kete.fo;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import java.util.*;

/** Persistent person-to-person association; ship is the current placement, never the identity. */
public final class CaptainCrew {
 private CaptainCrew(){}
 public static void bind(Plugin.Officer officer,FleetMemberAPI member){
  officer.crewCaptain=member==null?null:Familiarity.captainKey(member.getCaptain());
  officer.crewCaptainName=officer.crewCaptain==null?null:member.getCaptain().getNameString();
  officer.crewPlacement=officer.ship;officer.crewAssociationKnown=true;officer.crewTransferWarning=null;
 }
 public static void unassign(Plugin.Officer officer){officer.ship=null;bind(officer,null);}
 /** Removes a member from Command Crew with a history entry, as dismissal does: cancels their dossier quest, unassigns and syncs. */
 public static void leaveRoster(Plugin.Officer officer,String title,String detail,String key){
  if(officer==null||Plugin.state()==null)return;
  DossierQuests.cancel(DossierCrew.id(officer));CrewHistory.record(officer,"career",title,detail,key+":"+CrewHistory.id(officer));
  unassign(officer);Plugin.state().roster.remove(officer);Plugin.sync(true);
 }
 private static String captain(FleetMemberAPI member){return Plugin.captain(member)?Familiarity.captainKey(member.getCaptain()):null;}
 public static String reserveStatus(Plugin.Officer officer){
  if(officer.ship!=null||officer.crewCaptain==null)return "";
  String reason=officer.crewTransferWarning;int colon=reason==null?-1:reason.indexOf(':');
  return "Following captain: "+(officer.crewCaptainName==null?"retained association":officer.crewCaptainName)+(colon<0?"":"; waiting: "+reason.substring(colon+1))+". Manual reassignment changes this association.";
 }
 public static void reconcile(){
  Plugin.State state=Plugin.state();if(state==null||!Plugin.fleetReady())return;
  List<FleetMemberAPI> fleet=Plugin.members();Map<String,FleetMemberAPI> ships=new HashMap<String,FleetMemberAPI>(),captains=new HashMap<String,FleetMemberAPI>();Set<String> ambiguous=new HashSet<String>();
  for(FleetMemberAPI member:fleet){ships.put(member.getId(),member);String id=captain(member);if(id!=null&&captains.put(id,member)!=null)ambiguous.add(id);}
  List<Plugin.Officer> moving=new ArrayList<Plugin.Officer>();Map<Plugin.Officer,FleetMemberAPI> destinations=new IdentityHashMap<Plugin.Officer,FleetMemberAPI>();
  for(Plugin.Officer officer:state.roster){
   // Crew on a ship that is away in a Fleet Command fleet went with it: they stay on it, and come back with it.
   if(Plugin.away(officer))continue;
   // Existing saves bind to their current captain once. Direct legacy/UI edits are manual overrides.
   if(!officer.crewAssociationKnown||!Objects.equals(officer.ship,officer.crewPlacement)||(officer.crewCaptain==null&&captain(ships.get(officer.ship))!=null))bind(officer,ships.get(officer.ship));
   if(officer.crewCaptain==null)continue;
   FleetMemberAPI target=ambiguous.contains(officer.crewCaptain)?null:captains.get(officer.crewCaptain);
   if(target!=null&&target.getId().equals(officer.ship)){officer.crewTransferWarning=null;continue;}
   moving.add(officer);destinations.put(officer,target);
  }
  // Clear the whole batch first: swaps must not collide with crew about to leave the other hull.
  for(Plugin.Officer officer:moving)officer.ship=null;
  Map<String,List<Plugin.Officer>> placed=new HashMap<String,List<Plugin.Officer>>();
  for(Plugin.Officer officer:state.roster)if(officer.ship!=null){List<Plugin.Officer> list=placed.get(officer.ship);if(list==null){list=new ArrayList<Plugin.Officer>();placed.put(officer.ship,list);}list.add(officer);}
  for(Plugin.Officer officer:moving){
   FleetMemberAPI target=destinations.get(officer);String reason=null;
   if(target==null)reason=ambiguous.contains(officer.crewCaptain)?"captain appears on multiple ships":"captain is not assigned to an eligible ship";
   else{
    List<Plugin.Officer> crew=placed.get(target.getId());if(crew==null){crew=new ArrayList<Plugin.Officer>();placed.put(target.getId(),crew);}
    if(officer.role==null)reason="specialisation is unavailable";
    else if(crew.size()>=Plugin.slots(target))reason="crew capacity is full";
    else if(officer.role.phaseRole()&&!target.getHullSpec().isPhase())reason="specialisation requires a phase ship";
    else if(officer.role.carrierRole()&&target.getStats().getNumFighterBays().getModifiedValue()<=0)reason="specialisation requires fighter bays";
    else for(Plugin.Officer resident:crew)if(resident.role!=null&&Department.of(resident.role)==Department.of(officer.role)){reason="specialisation category is already occupied";break;}
    if(reason==null){officer.ship=target.getId();crew.add(officer);}
   }
   officer.crewPlacement=officer.ship;
   if(reason!=null){String warning=(target==null?"reserve":target.getId())+":"+reason;if(!warning.equals(officer.crewTransferWarning))Global.getSector().getCampaignUI().addMessage("Command Crew: "+officer.person.getNameString()+" remains in reserve: "+reason+". Captain association retained; reassign manually to change it.");officer.crewTransferWarning=warning;}
   else{officer.crewTransferWarning=null;Global.getSector().getCampaignUI().addMessage("Command Crew: "+officer.person.getNameString()+" followed their captain to "+target.getShipName()+".");}
  }
 }
}

