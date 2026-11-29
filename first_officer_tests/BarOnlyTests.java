package kete.fo;
import java.nio.file.*;
/** Crew candidates are met in the bar only, and a finished hero upgrade is collected at the rendezvous bar. */
public class BarOnlyTests extends BridgeCrewTests {
 static String read(String p)throws Exception{return new String(Files.readAllBytes(Paths.get(p)),"UTF-8");}
 public static void main(String[] args)throws Exception{
  String rules=read("data/campaign/rules.csv"),cmd=read("src/kete/fo/CrewCommand.java"),visits=read("src/kete/fo/RecruitmentVisits.java"),menu=read("data/config/LunaSettings.csv");
  ok(!rules.contains("kete_bridge_market")&&!rules.contains("Open the Command Crew directory"),"no Command Crew directory option in market dialogs");
  ok(rules.contains("kete_bridge_contact"),"the military contact recommendation option is untouched");
  ok(!cmd.contains("canMarket")&&!cmd.contains("\"market\".equals(mode)"),"the market dialog command is gone");
  ok(visits.contains("next.bar=true")&&!visits.contains("\"market:\"+market.getId()"),"every station offer is placed in the bar");
  ok(visits.contains("return visit!=null&&!visit.people.isEmpty();"),"offers saved from before the change are still shown in the bar");
  ok(!menu.contains("kete_rec_barShare"),"the bar share setting no longer exists");
  String upgrades=read("src/legendaryhulls/HeroUpgrades.java"),bar=read("src/legendaryhulls/LegendReturnBarEvent.java");
  ok(upgrades.contains("boolean ready=false;"),"a finished upgrade no longer pops up a conversation by itself");
  ok(bar.contains("upgrades(MarketAPI market)")&&bar.contains("lh_upgrade_choose_")&&bar.contains(".embedded()"),"a finished upgrade is a bar option at its rendezvous market");
  ok(read("src/legendaryhulls/HeroUpgradeDialog.java").contains("if(!embedded)dialog.dismiss();"),"the upgrade conversation does not dismiss the bar when it ends");
  System.out.println("PASS: "+checks+" bar-only checks");
 }
}
