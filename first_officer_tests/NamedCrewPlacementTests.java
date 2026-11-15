package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import legendaryhulls.*;
public class NamedCrewPlacementTests extends NamedCrewTests {
 static PersonAPI captain(final int index){return proxy(PersonAPI.class,(n,t,a)->n.equals("hasTag")?(CaptainRoster.TAG+index).equals(a[0]):n.equals("getId")?"captain_"+index:null);}
 static void clean(){reset();persistent.remove(NamedCrew.KEY);}
 public static void main(String[] args){init();Global.setFactory(proxy(FactoryAPI.class,(n,t,a)->n.equals("createPerson")?namedPerson():null));
  for(int i:new int[]{0,1,3}){clean();Ship ship=new Ship("linked_"+i,HullSize.CRUISER);ship.captain=captain(NamedCrew.CAPTAIN[i]);ok(NamedCrew.join(i),"linked first officer recruits");Plugin.Officer officer=NamedCrew.officer(i);ok(ship.id.equals(officer.ship),"linked officer starts assigned to their captain's ship");ok(NamedCrew.storyReady(i),"linked conversation available immediately");officer.ship=null;ok(!NamedCrew.placeInitially(i,officer)&&officer.ship==null,"later unassignment respected");}
  clean();Ship ship=new Ship("occupied",HullSize.CRUISER);ship.captain=captain(41);Plugin.Officer existing=officer(Role.HELM);existing.ship=ship.id;NamedCrew.join(0);ok(ship.id.equals(NamedCrew.officer(0).ship)&&ship.id.equals(existing.ship),"named officer joins alongside existing specialist");existing.ship=null;ok(!NamedCrew.placeInitially(0,NamedCrew.officer(0)),"one initial attempt never steals a later vacant slot");
  clean();Ship unavailable=new Ship("mothballed",HullSize.CRUISER);unavailable.captain=captain(41);unavailable.mothballed=true;NamedCrew.join(0);ok(NamedCrew.officer(0).ship==null,"mothballed ship not assigned");
  clean();Ship migration=new Ship("migration",HullSize.CRUISER);migration.captain=captain(32);Plugin.Officer bram=NamedCrew.create(3);Plugin.state().roster.add(bram);NamedCrew.memo().phase[3]=2;NamedCrew.memo().initialPlacement=null;ok(NamedCrew.placeInitially(3,bram)&&migration.id.equals(bram.ship),"0.15.0 reserve officer receives one-time placement on upgrade");
  clean();Ship other=new Ship("chosen_by_player",HullSize.CRUISER);Plugin.Officer nadia=NamedCrew.create(0);Plugin.state().roster.add(nadia);nadia.ship=other.id;ok(!NamedCrew.placeInitially(0,nadia)&&other.id.equals(nadia.ship),"player's existing assignment preserved");
  clean();NamedCrew.join(2);NamedCrew.join(4);ok(NamedCrew.officer(2).ship==null&&NamedCrew.officer(4).ship==null,"independent specialists remain freely assignable reserves");
  System.out.println("PASS: "+checks+" linked placement, existing-save migration, reserve and non-displacement checks");
 }
}
