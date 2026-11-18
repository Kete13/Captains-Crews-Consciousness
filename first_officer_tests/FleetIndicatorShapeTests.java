package kete.fo;
import java.util.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
public class FleetIndicatorShapeTests extends BridgeCrewTests {
 public static void main(String[] args){init();Ship ship=new Ship("fleet_shapes",HullSize.CRUISER);Set<Department> expected=new LinkedHashSet<Department>();
  for(Role role:Role.recruitable())if(expected.add(Department.of(role))){Plugin.Officer o=officer(role);o.ship=ship.id;}
  List<Department> actual=FleetOfficerIndicators.departments(ship.api);ok(actual.equals(new ArrayList<Department>(expected)),"fleet markers retain all six department identities");ok(actual.size()==6,"six department shapes available");
  for(int i=0;i<actual.size();i++){ok(FleetOfficerIndicators.colours(ship.api).get(i).equals(actual.get(i).color),"fleet shape keeps department colour");ok(CombatCrewPips.shape(actual.get(i)).length>=6,"same polygon available for fleet and combat");}
  ok(FleetOfficerIndicators.departments(null).isEmpty(),"missing ship has no markers");
  System.out.println("PASS: "+checks+" fleet shape and colour checks");
 }
}
