package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
public class SaveLoadTests extends BridgeCrewTests {
 public static void main(String[] args){init();Ship ship=new Ship("load-test",HullSize.CRUISER);Plugin.Officer officer=officer(Role.HELM);officer.ship=ship.id;final SectorAPI loaded=Global.getSector();
 Global.setSector(proxy(SectorAPI.class,(n,t,a)->n.equals("getPersistentData")?loaded.getPersistentData():null));
 ok(!Plugin.fleetReady(),"loading sector has no player fleet");ok(Plugin.members().isEmpty(),"member enumeration safe before player fleet");ok(Plugin.member(ship.id)==null,"lookup safe before player fleet");ok(Plugin.active(ship.api).isEmpty(),"crew effects deferred while loading");new Link().applyEffectsBeforeShipCreation(HullSize.CRUISER,ship.stats.api,"load");FleetSupport.apply(ship.stats.api,HullSize.CRUISER);NamedCrewEffects.apply(ship.stats.api);ok(true,"actual hullmod loading path does not throw");
 Global.setSector(null);ok(Plugin.members().isEmpty(),"member lookup safe without campaign");new Link().applyEffectsBeforeShipCreation(HullSize.CRUISER,ship.stats.api,"menu");ok(true,"hullmod safe without campaign");
 Global.setSector(loaded);ok(Plugin.fleetReady(),"fleet available after load");ok(Plugin.member(ship.id)==ship.api,"loaded member lookup resumes");ok(Plugin.active(ship.api).contains(officer),"crew assignments survive loading");new Link().applyEffectsBeforeShipCreation(HullSize.CRUISER,ship.stats.api,"ready");ok(true,"normal hullmod effects resume");System.out.println("PASS: "+checks+" save-loading lifecycle checks");
 }
}
