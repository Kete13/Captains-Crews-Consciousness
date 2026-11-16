package kete.fo;
import java.util.*;
public class CommandCrewTerminologyTests extends BridgeCrewTests {
 public static void main(String[] args){init();reset();Plugin.State s=Plugin.state();s.version=5;
  Plugin.Officer o=officer(Role.SCIENCE);o.ship="old_ship";o.advancement=2;o.source="First Officer recommendation";o.story="Promoted to first-officer duties";o.traits.add(Trait.values()[0]);o.serviceDays.put("captain",123f);
  Plugin.Officer candidate=new Plugin.Officer();candidate.source="First Officers";s.candidates.add(candidate);
  Plugin.Pool pool=new Plugin.Pool();Plugin.Officer market=new Plugin.Officer();market.story="first officer seeking work";pool.people.add(market);s.pools.put("market",pool);
  Plugin.migrate(s);ok(o.source.equals("Command Crew recommendation")&&o.story.equals("Promoted to Command Crew duties"),"saved display prose updated");
  ok(candidate.source.equals("Command Crew")&&market.story.equals("Command Crew seeking work"),"pending and pooled display records updated");
  ok(o.ship.equals("old_ship")&&o.advancement==2&&o.traits.size()==1&&o.serviceDays.get("captain")==123f,"save assignments and progression preserved");
  ok(Plugin.KEY.equals("kete_fo_state")&&Plugin.MOD.equals("kete_fo_link")&&Plugin.ID.equals("kete_first_officer"),"persistent integration IDs retained");
  ok(new Manager().getName().equals("Command Crew")&&new CrewBoard().getName().startsWith("Command Crew"),"Intel labels updated");
  Plugin.migrate(s);ok(o.source.equals("Command Crew recommendation"),"display migration idempotent");
  System.out.println("PASS: "+checks+" Command Crew terminology and compatibility checks");
 }
}
