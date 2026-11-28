package kete.fo;
import java.util.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.characters.PersonAPI;
/** Crew following the same person across an upgrade and recovery from old reserve placement. */
public class CaptainCrewCapacityTests extends BridgeCrewTests {
 static void transfers(){
  reset();Ship old=new Ship("original",HullSize.DESTROYER),upgraded=new Ship("upgrade",HullSize.CRUISER);
  List<Plugin.Officer> crew=new ArrayList<Plugin.Officer>();Set<Department> departments=new HashSet<Department>();
  for(Role role:Role.values())if(!role.carrierRole()&&!role.phaseRole()&&departments.add(Department.of(role))){Plugin.Officer o=officer(role);o.ship=old.id;CaptainCrew.bind(o,old.api);crew.add(o);}
  ok(crew.size()==6&&Plugin.slots(upgraded.api)==6,"six distinct eligible departments at default capacity");
  PersonAPI captain=old.captain;old.captain=null;CaptainCrew.reconcile();
  ok(Plugin.assigned(old.id).isEmpty()&&crew.stream().allMatch(o->o.crewCaptain!=null),"away captain keeps all crew associations in reserve");
  upgraded.captain=captain;CaptainCrew.reconcile();
  ok(Plugin.assigned(upgraded.id).size()==6,"all six crew follow captain onto upgraded hull");
  CaptainCrew.reconcile();ok(Plugin.assigned(upgraded.id).size()==6&&Plugin.state().roster.size()==6,"repeated sync neither loses nor duplicates crew");
  for(int i=3;i<crew.size();i++){Plugin.Officer o=crew.get(i);o.ship=null;o.crewPlacement=null;o.crewTransferWarning=upgraded.id+":crew capacity is full";}
  CaptainCrew.reconcile();ok(Plugin.assigned(upgraded.id).size()==6,"previously stranded reserve crew rejoin automatically");
  Plugin.Officer extra=officer(crew.get(0).role);extra.crewAssociationKnown=true;extra.crewCaptain=crew.get(0).crewCaptain;
  CaptainCrew.reconcile();ok(extra.ship==null&&Plugin.assigned(upgraded.id).size()==6,"full configured capacity never overfilled");
  CaptainCrew.unassign(crew.get(0));CaptainCrew.reconcile();
  ok(crew.get(0).ship==null&&extra.ship.equals(upgraded.id),"manual unassignment respected and retained reserve association fills vacancy");
  CaptainCrew.unassign(crew.get(1));Plugin.Officer duplicate=officer(extra.role);duplicate.crewAssociationKnown=true;duplicate.crewCaptain=extra.crewCaptain;
  CaptainCrew.reconcile();ok(duplicate.ship==null&&duplicate.crewTransferWarning.contains("category"),"duplicate department remains excluded with free capacity");
 }
 public static void main(String[] args){init();transfers();System.out.println("PASS: "+checks+" captain crew capacity checks");}
}
