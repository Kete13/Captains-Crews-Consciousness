package kete.fo;
import java.util.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
public class ThreeOfficerTests extends NamedCrewTests {
 public static void main(String[] args){init();for(HullSize size:new HullSize[]{HullSize.FRIGATE,HullSize.DESTROYER,HullSize.CRUISER,HullSize.CAPITAL_SHIP}){clean();Ship ship=new Ship("three-"+size,HullSize.CRUISER);Plugin.Officer a=officer(Role.SCIENCE),b=officer(Role.CARGO),c=officer(Role.HELM),duplicate=officer(Role.SCIENCE),fourth=officer(Role.GUNNERY);ok(Role.slots(size)==3,"three slots for each ship size");ok(Plugin.assign(a,ship.api)==null,"first specialist assigned");ok(Plugin.assign(duplicate,ship.api)!=null,"same specialisation blocked before full");ok(Plugin.assign(b,ship.api)==null&&Plugin.assign(c,ship.api)==null,"second and third distinct specialists assigned");ok(Plugin.active(ship.api).size()==3,"all three officers active");ok(Plugin.assign(fourth,ship.api)!=null,"fourth specialist blocked");b.ship=null;ok(Plugin.assign(fourth,ship.api)==null,"freed slot can be refilled");Plugin.sync(true);ok(Plugin.assigned(ship.id).size()==3,"sync retains all three");}System.out.println("PASS: "+checks+" three-slot and unique-role checks");}
 static void clean(){Plugin.state().roster.clear();fleet.clear();}
}
