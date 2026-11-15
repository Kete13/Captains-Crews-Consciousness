package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import java.util.*;
import java.nio.file.*;
import org.json.*;
public class ModPhaseTests extends SpecialisationTests {
 static void run(){
  reset();SectorAPI original=Global.getSector();Map<String,FactionAPI> registered=new HashMap<String,FactionAPI>();Global.setSector(proxy(SectorAPI.class,(n,t,a)->{if(n.equals("getAllFactions"))return new ArrayList<FactionAPI>(registered.values());if(n.equals("getFaction"))return registered.get(a[0]);if(n.equals("getPersistentData"))return persistent;if(n.equals("getPlayerFleet"))return original.getPlayerFleet();if(n.equals("getPlayerFaction"))return original.getPlayerFaction();if(n.equals("getCampaignUI"))return original.getCampaignUI();if(n.equals("getClock"))return original.getClock();return null;}));
  ok(Affinity.labels.size()==85,"85 total configured background profiles");
  String[] mods={"HMI","ironshell","mayasura","roider","knights_of_selkie","kesteven","navarchy_of_tania","nightcross","rat_exotech","sotf_dustkeepers","tahlan_legioinfernalis","his_voice"};
  for(String id:mods){ok(Affinity.labels.containsKey(id)&&!Affinity.present(id),"installed profile gated until faction is registered: "+id);}
  Plugin.Officer o=officer(Role.SHIELDS);FactionAPI hmi=faction("HMI");float chance=Affinity.chance;Affinity.chance=1;Affinity.assign(o,hmi,new Random(2));ok(o.affinity==null,"absent faction cannot supply faction training");
  registered.put("HMI",hmi);Affinity.assign(o,hmi,new Random(2));ok("faction:HMI".equals(o.affinity),"loaded faction can supply its own training");String hullId=Affinity.hulls.get("HMI").iterator().next();ok(Affinity.matchesHull("HMI",hull(hullId,null,HullSize.CRUISER)),"loaded faction's exact installed hull matches");registered.clear();ok(!Affinity.matchesHull("HMI",hull(hullId,null,HullSize.CRUISER)),"removing faction registration deactivates its hull profile");
  registered.put("his_voice",faction("his_voice"));ok(Affinity.matchesHull("his_voice",hull("hv_messenger",null,HullSize.FRIGATE)),"His Voice prefix works only when present");
  ShipHullSpecAPI phase=proxy(ShipHullSpecAPI.class,(n,t,a)->{if(n.equals("isPhase"))return true;if(n.equals("getHullId"))return "unknown_mod_phase_ship";if(n.equals("getHullSize"))return HullSize.DESTROYER;return null;});o.affinity="phase";o.role=Role.ENGINEERING;
  ok(Affinity.matches(o,phase,HullSize.DESTROYER,0),"modded phase ships work without guessed faction or ID");ok(!Affinity.matches(o,hull("hammerhead",null,HullSize.DESTROYER),HullSize.DESTROYER,0),"ordinary hull cannot trigger phase specialisation");
  Ship ship=new Ship("phase_ship",HullSize.DESTROYER);ship.hull=phase;o.ship=ship.id;Plugin.sync(true);close(ship.stats.api.getFluxDissipation().getModifiedValue(),103.3f,"phase affinity boosts only existing reactor bonus");ok(Affinity.conditionLine(o).contains("phase ships")&&Affinity.conditionLine(o).contains("ACTIVE"),"phase benefit and active condition are visible");
  int phaseOffers=0;for(int i=0;i<100;i++){Plugin.Officer test=officer(Role.ENGINEERING);Affinity.assign(test,faction("independent"),new Random(i*29L));if("phase".equals(test.affinity))phaseOffers++;}ok(phaseOffers>0,"phase specialisation is generated naturally");
  ok(!Affinity.backgroundLine(o).contains("origin only"),"origin-only suffix removed from visible background labels");Affinity.chance=chance;Global.setSector(original);
 }
 public static void main(String[] args)throws Exception{init();Affinity.configure(new JSONObject(new String(Files.readAllBytes(Paths.get(args.length>0?args[0]:"Bridge_Crew/data/config/kete_senior_affinities.json")),"UTF-8")));run();System.out.println("PASS: "+checks+" optional mod-faction and phase-specialisation checks");}
}
