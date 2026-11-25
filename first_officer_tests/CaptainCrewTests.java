package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import java.util.*;
public class CaptainCrewTests extends BridgeCrewTests {
 static void migrationAndSwap(){reset();Ship a=new Ship("a",HullSize.CRUISER),b=new Ship("b",HullSize.CRUISER);Plugin.Officer x=officer(Role.HELM),y=officer(Role.ENGINEERING);x.ship=a.id;y.ship=b.id;x.advancement=2;x.traits.add(Trait.values()[0]);x.serviceDays.put(a.captain.getId(),73f);
  CaptainCrew.reconcile();ok(x.crewCaptain.equals(a.captain.getId()),"legacy crew bind once to current captain");ok(x.ship.equals(a.id),"migration leaves original placement");PersonAPI ca=a.captain,cb=b.captain;a.captain=cb;b.captain=ca;CaptainCrew.reconcile();
  ok(x.ship.equals(b.id)&&y.ship.equals(a.id),"swap moves both crews atomically");ok(x.advancement==2&&x.traits.size()==1&&x.serviceDays.get(ca.getId())==73f,"progression and service history preserved");
  // Simulate a reload: runtime signatures are discarded, saved association fields remain.
  Plugin.Sync.signatures.clear();CaptainCrew.reconcile();ok(x.ship.equals(b.id)&&x.crewCaptain.equals(ca.getId()),"reload retains person association");
  b.captain=person(true);CaptainCrew.reconcile();ok(x.ship==null&&x.crewCaptain.equals(ca.getId()),"captain unassignment parks crew without losing association");ok(CaptainCrew.reserveStatus(x).contains(ca.getNameString()),"reserve UI names associated captain");
  a.captain=ca;CaptainCrew.reconcile();ok(x.ship.equals(a.id)&&y.ship==null,"later captain placement restores own crew and reserves displaced captain crew");
  CaptainCrew.unassign(x);CaptainCrew.reconcile();ok(x.ship==null&&x.crewCaptain==null,"explicit crew unassignment clears association");
 }
 static void conflicts(){reset();Ship a=new Ship("a",HullSize.CRUISER),b=new Ship("b",HullSize.CRUISER);Plugin.Officer moving=officer(Role.HELM),resident=officer(Role.JUMP);moving.ship=a.id;resident.ship=b.id;CaptainCrew.reconcile();PersonAPI ca=a.captain;a.captain=person(true);b.captain=ca;
  // Crew manually associated with destination captain stay first; incoming crew cannot replace them.
  resident.crewCaptain=ca.getId();CaptainCrew.reconcile();ok(moving.ship==null&&resident.ship.equals(b.id),"occupied department reserves incoming officer");ok(moving.crewTransferWarning.contains("category"),"conflict reason retained visibly");ok(Plugin.state().roster.size()==2,"no crew lost");CaptainCrew.unassign(resident);CaptainCrew.reconcile();ok(moving.ship.equals(b.id),"waiting officer retries after conflict cleared");
  reset();a=new Ship("a",HullSize.CRUISER);b=new Ship("b",HullSize.CRUISER);List<Plugin.Officer> crew=new ArrayList<Plugin.Officer>();for(Role r:Arrays.asList(Role.HELM,Role.SCIENCE,Role.ENGINEERING,Role.SALVAGE)){Plugin.Officer o=officer(r);o.ship=a.id;crew.add(o);}CaptainCrew.reconcile();b.captain=a.captain;a.captain=person(true);CaptainCrew.reconcile();ok(Plugin.assigned(b.id).size()==3&&crew.get(3).ship==null,"automatic transfer never exceeds three slots");ok(crew.get(3).crewTransferWarning.contains("capacity"),"overflow reason visible");
 }
 static void restrictionsAndManual(){reset();Ship a=new Ship("a",HullSize.CRUISER),b=new Ship("b",HullSize.CRUISER);Plugin.Officer flight=officer(Role.FLIGHT);flight.ship=a.id;CaptainCrew.reconcile();b.captain=a.captain;a.captain=person(true);b.stats.api.getNumFighterBays().modifyFlat("no_bays",-100);CaptainCrew.reconcile();ok(flight.ship==null&&flight.crewTransferWarning.contains("fighter bays"),"carrier specialisation cannot transfer to incompatible hull");b.stats.api.getNumFighterBays().unmodify("no_bays");CaptainCrew.reconcile();ok(flight.ship.equals(b.id),"carrier officer rejoins when bays become available");
  Ship c=new Ship("c",HullSize.CRUISER);ok(Plugin.assign(flight,c.api)==null,"manual assignment succeeds");ok(flight.crewCaptain.equals(c.captain.getId()),"manual assignment changes captain association");
  c.automated=true;CaptainCrew.reconcile();ok(flight.ship==null,"automated ship is not a transfer target");c.automated=false;CaptainCrew.reconcile();ok(flight.ship.equals(c.id),"eligible captain restored without loss");
  fleet.remove(c.api);CaptainCrew.reconcile();ok(flight.ship==null&&flight.crewCaptain.equals(c.captain.getId()),"ship removal reserves crew with association retained");fleet.add(c.api);CaptainCrew.reconcile();ok(flight.ship.equals(c.id),"returning captain restores crew");
 }
 static void legacyAndRefit(){reset();Ship a=new Ship("legacy",HullSize.CRUISER),b=new Ship("destination",HullSize.CRUISER);a.captain=person(true);Plugin.Officer x=officer(Role.HELM);x.ship=a.id;CaptainCrew.reconcile();ok(x.crewCaptain==null&&x.ship.equals(a.id),"legacy captainless ship retains crew");a.captain=person(false);CaptainCrew.reconcile();ok(x.crewCaptain.equals(a.captain.getId()),"legacy crew bind when first eligible captain arrives");
  ok(RefitAssignments.assign(x,b.api,b.variant)==null,"refit assignment succeeds");ok(x.crewCaptain.equals(b.captain.getId()),"refit assignment binds new captain");
  ok(RefitAssignments.unassign(x,b.api,b.variant)==null,"refit explicit unassignment succeeds");CaptainCrew.reconcile();ok(x.ship==null&&x.crewCaptain==null,"refit unassignment keeps crew in free reserve");
 }
 static void syncAndAmbiguity(){reset();Ship a=new Ship("stats-old",HullSize.CRUISER),b=new Ship("stats-new",HullSize.CRUISER);Plugin.Officer x=officer(Role.ENGINEERING);x.ship=a.id;Plugin.sync(true);ok(a.stats.api.getFluxDissipation().getModifiedValue()>100,"source bonus initially active");b.captain=a.captain;a.captain=person(true);Plugin.sync(false);ok(x.ship.equals(b.id),"actual sync transfers crew");close(a.stats.api.getFluxDissipation().getModifiedValue(),100,"old ship bonus removed");ok(b.stats.api.getFluxDissipation().getModifiedValue()>100,"new ship bonus active");ok(b.variant.hasHullMod(Plugin.MOD),"new ship has effect link; old ship may retain fleet support link");
  a.captain=b.captain;CaptainCrew.reconcile();ok(x.ship==null&&x.crewTransferWarning.contains("multiple ships"),"ambiguous captain identity uses reserve fallback");a.captain=person(true);CaptainCrew.reconcile();ok(x.ship.equals(b.id),"resolved identity restores crew without duplication");
 }
 static void noSpamAndAccrual(){reset();Ship a=new Ship("a",HullSize.CRUISER),b=new Ship("b",HullSize.CRUISER);Plugin.Officer x=officer(Role.HELM);x.ship=a.id;CaptainCrew.reconcile();PersonAPI captain=a.captain;b.captain=captain;a.captain=person(true);
  SectorAPI sector=Global.getSector();List<String> messages=new ArrayList<String>();CampaignUIAPI ui=proxy(CampaignUIAPI.class,(n,t,v)->{if(n.equals("addMessage"))messages.add((String)v[0]);return null;});CampaignClockAPI clock=proxy(CampaignClockAPI.class,(n,t,v)->n.equals("convertToDays")?1f:null);Global.setSector(proxy(SectorAPI.class,(n,t,v)->n.equals("getCampaignUI")?ui:n.equals("getPlayerFleet")?sector.getPlayerFleet():n.equals("getPersistentData")?persistent:n.equals("getClock")?clock:null));
  float before=Familiarity.history(x).get(captain.getId());Familiarity.advance(1);ok(x.ship.equals(b.id),"transfer precedes service accrual");close(Familiarity.history(x).get(captain.getId()),before+1,"service accrues to associated captain on new hull");b.captain=person(true);CaptainCrew.reconcile();int count=messages.size();for(int i=0;i<20;i++)CaptainCrew.reconcile();ok(messages.size()==count,"repeated waiting checks do not spam notifications");Global.setSector(sector);
 }
 static void pausedScreens(){
  for(final CoreUITabId tab:new CoreUITabId[]{CoreUITabId.FLEET,CoreUITabId.REFIT}){
   reset();Ship a=new Ship("paused-old",HullSize.CRUISER),b=new Ship("paused-new",HullSize.CRUISER);
   Plugin.Officer crew=officer(Role.ENGINEERING);crew.ship=a.id;Plugin.sync(true);
   final SectorAPI sector=Global.getSector();final boolean[] paused={true};
   CampaignUIAPI ui=proxy(CampaignUIAPI.class,(n,t,v)->n.equals("getCurrentCoreTab")?tab:null);
   Global.setSector(proxy(SectorAPI.class,(n,t,v)->n.equals("isPaused")?paused[0]:n.equals("getCampaignUI")?ui:n.equals("getPlayerFleet")?sector.getPlayerFleet():n.equals("getPersistentData")?persistent:n.equals("getClock")?sector.getClock():null));
   Plugin.Sync service=new Plugin.Sync();
   PersonAPI captain=a.captain;float before=Familiarity.days(crew,a.api);b.captain=captain;a.captain=person(true);
   // Engine delivery: paused scripts are called with zero campaign time.
   for(int frame=0;frame<30;frame++)if(service.runWhilePaused())service.advance(0);
   ok(b.id.equals(crew.ship),tab+" moves crew while paused with zero elapsed time");
   close(Familiarity.days(crew,b.api),before,tab+" paused reconciliation grants no service time");
   PersonAPI other=b.captain;b.captain=person(true);
   for(int frame=0;frame<30;frame++)if(service.runWhilePaused())service.advance(0);
   ok(crew.ship==null&&other.getId().equals(crew.crewCaptain),tab+" captain unassignment reserves crew while paused");
   Global.setSector(sector);
  }
 }
 static void awayWithFleet(){
  reset();persistent.remove(FleetCommand.KEY);Ship a=new Ship("away-ship",HullSize.CRUISER);Plugin.Officer x=officer(Role.HELM);x.ship=a.id;CaptainCrew.reconcile();String cap=a.captain.getId();
  ok(x.crewCaptain.equals(cap)&&x.ship.equals(a.id),"crew bound to the captain before departure");
  FleetCommand.Fleet f=new FleetCommand.Fleet();f.id="fcT";f.shipIds.add(a.id);FleetCommand.state().fleets.add(f);fleet.remove(a.api);
  CaptainCrew.reconcile();ok(x.ship.equals(a.id)&&x.crewCaptain.equals(cap),"crew stay on a ship that left in a Fleet Command fleet");
  ok(Plugin.away(x),"away is reported");ok(Plugin.active(a.api).contains(x),"away crew still count as the ship's active crew");
  ok(!CrewAutoAssign.idle(x),"away crew are not offered to auto-assign");
  CaptainCrew.reconcile();Plugin.sync(true);ok(x.ship.equals(a.id),"repeated reconciliation leaves them be");
  fleet.add(a.api);f.shipIds.clear();CaptainCrew.reconcile();ok(x.ship.equals(a.id)&&!Plugin.away(x),"crew are aboard again when the ship returns");
  fleet.remove(a.api);CaptainCrew.reconcile();ok(x.ship==null&&x.crewCaptain.equals(cap),"a ship that is gone and not in a fleet still parks its crew");
 }
 public static void main(String[] args){init();awayWithFleet();pausedScreens();migrationAndSwap();conflicts();restrictionsAndManual();legacyAndRefit();syncAndAmbiguity();noSpamAndAccrual();System.out.println("PASS: "+checks+" captain/crew transfer checks");}
}
