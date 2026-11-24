package kete.fo;

import java.util.*;
import java.util.function.Function;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.impl.campaign.ids.Stats;

/** The per-ship bonus summary in Intel: every figure shown must equal the stat change the game really applies. */
public class AiBonusSummaryTests extends AiPersonalityTests{
 static final Map<String,Function<MutableShipStatsAPI,Float>> actual=new LinkedHashMap<String,Function<MutableShipStatsAPI,Float>>();
 static void up(String label,Function<MutableShipStatsAPI,Float> read){actual.put(label,read);}
 static{
  up("Autofire accuracy",s->(s.getAutofireAimAccuracy().getModifiedValue()-100f)*100f);
  up("Weapon turn rate",s->s.getWeaponTurnRateBonus().computeEffective(100f)-100f);
  up("Acceleration",s->s.getAcceleration().getModifiedValue()-100f);up("Deceleration",s->s.getDeceleration().getModifiedValue()-100f);
  up("Turn acceleration",s->s.getTurnAcceleration().getModifiedValue()-100f);up("Maximum turn rate",s->s.getMaxTurnRate().getModifiedValue()-100f);
  up("Engine repair time",s->100f-s.getCombatEngineRepairTimeMult().getModifiedValue());up("Weapon repair time",s->100f-s.getCombatWeaponRepairTimeMult().getModifiedValue());
  up("Campaign hull repair rate",s->s.getRepairRatePercentPerDay().getModifiedValue()-100f);up("EMP damage taken",s->100f-s.getEmpDamageTakenMult().getModifiedValue());
  up("Fighter replacement time",s->100f-s.getFighterRefitTimeMult().getModifiedValue());up("Phase cloak upkeep",s->100f-s.getPhaseCloakUpkeepCostBonus().computeEffective(100f));
  up("Supply consumption",s->100f-s.getSuppliesPerMonth().getModifiedValue());up("Fuel consumption",s->100f-s.getFuelUseMod().computeEffective(100f));
  up("Sensor strength",s->s.getSensorStrength().getModifiedValue()-100f);up("ECM rating",s->s.getDynamic().getMod(Stats.ELECTRONIC_WARFARE_FLAT).computeEffective(0f));
 }
 public static void main(String[] a)throws Exception{init();figures();lines();gating();System.out.println("PASS: "+checks+" bonus summary checks");}

 /** Applies one specialisation for real and compares each listed bonus with the resulting stat change. */
 static void figures(){
  Set<String> covered=new HashSet<String>();
  for(String grade:new String[]{"gamma_core","beta_core","alpha_core","omega_core","seraph_core"})
   for(AiSub.Spec sp:AiSub.Spec.values()){
    world();Ship one=aiShip("f_"+sp.id()+grade,core("c_"+sp.id()+grade,grade));days(1);AiSub.find(one.api).subs.add(sp.id());one.api.updateStats();
    float k=AiSub.strength(grade);MutableShipStatsAPI st=one.stats.api;
    for(AiSub.Bonus b:AiSub.bonuses(sp)){
     Function<MutableShipStatsAPI,Float> read=actual.get(b.label);ok(read!=null,"every listed stat is checked: "+b.label);covered.add(b.label);
     close(read.apply(st),b.base*k,sp.title+" / "+b.label+" at "+grade);
    }
   }
  ok(covered.equals(actual.keySet()),"no checked stat is missing from the list, and none is unlisted: "+covered);
  for(AiSub.Spec sp:AiSub.Spec.values())ok(!AiSub.bonuses(sp).isEmpty(),sp.title+" lists at least one stat");
 }

 static boolean has(List<String> lines,String text){for(String l:lines)if(l.equals(text))return true;return false;}
 static void lines(){
  world();Ship s=aiShip("sum",core("sum_c","gamma_core"));days(1);AiSub.find(s.api).subs.addAll(Arrays.asList("tactical","navigation"));
  List<String> out=AiSub.bonusSummary(s.api);
  ok(has(out,"Autofire accuracy +15%")&&has(out,"Weapon turn rate +10%")&&has(out,"Acceleration +10%")&&has(out,"Maximum turn rate +10%"),"a gamma core lists each stat of each specialisation: "+out);
  ok(out.size()==6,"one line per stat, no upkeep lines on a non-automated hull: "+out);
  world();Ship al=aiShip("al",core("al_c","alpha_core"));days(1);AiSub.find(al.api).subs.addAll(Arrays.asList("tactical","repair","sensors"));
  List<String> a2=AiSub.bonusSummary(al.api);
  ok(has(a2,"Autofire accuracy +22.5%")&&has(a2,"Weapon turn rate +15%")&&has(a2,"Engine repair time -22.5%")&&has(a2,"EMP damage taken -12%")&&has(a2,"Sensor strength +22.5%"),"alpha figures are scaled by 1.5: "+a2);
  world();Ship om=aiShip("om",core("om_c","omega_core"));days(1);AiSub.find(om.api).subs.addAll(Arrays.asList("ew","phase","resource"));
  List<String> o2=AiSub.bonusSummary(om.api);
  ok(has(o2,"ECM rating +8.8")&&has(o2,"Phase cloak upkeep -17.5%")&&has(o2,"Supply consumption -14%")&&has(o2,"Fuel consumption -14%"),"omega figures are scaled by 1.75, points shown without a percent sign: "+o2);
  world();Ship au=autoShip("au",core("au_c","beta_core"),true);days(1);AiSub.find(au.api).subs.addAll(Arrays.asList("tactical","fighters"));
  List<String> a3=AiSub.bonusSummary(au.api);
  ok(has(a3,"Supply upkeep +20%")&&a3.get(a3.size()-1).startsWith("Fleet automated ship points for this ship reduced by 20%"),"an automated hull also shows its upkeep and Automation effects: "+a3);
  String board=AiVarietyTests.read("src/kete/fo/CrewBoard.java");
  ok(board.contains("AiSub.bonusSummary(ship)")&&board.contains("Combined bonuses: "),"the AI Ships panel in Intel shows the summary for the selected ship");
 }
 static void gating(){
  world();Ship none=aiShip("none",core("none_c","gamma_core"));days(1);
  ok(AiSub.bonusSummary(none.api).isEmpty(),"no subroutines: no summary");
  Ship bare=autoShip("bare",core("bare_c","gamma_core"),true);days(1);ok(AiSub.bonusSummary(bare.api).isEmpty(),"an automated hull with no subroutines shows no upkeep or Automation lines");
  ok(AiSub.bonusSummary(new Ship("hum",com.fs.starfarer.api.combat.ShipAPI.HullSize.CRUISER).api).isEmpty(),"a human-captained ship has none");
  // Only the installed core's active set counts.
  world();Ship s=aiShip("act",core("act_c","gamma_core"));days(1);AiSub.find(s.api).subs.add("sensors");
  AiPersonality.Person p=make("gamma_core","Verity",gp(3),"steady");AiPersonality.invoke(p.id,s.api);days(1);
  List<String> out=AiSub.bonusSummary(s.api);
  ok(out.contains("Sensor strength +15%"),"the set that came with the personality is summarised: "+out);
 }
}
