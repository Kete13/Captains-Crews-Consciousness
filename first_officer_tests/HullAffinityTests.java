package kete.fo;

import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import java.lang.reflect.Proxy;
import java.util.*;

public class HullAffinityTests {
    static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }

    /** A ship that answers only the questions the class rules ask. */
    static FleetMemberAPI ship(final ShipAPI.HullSize size, final boolean carrier, final boolean phase) {
        final com.fs.starfarer.api.combat.ShipHullSpecAPI spec = (com.fs.starfarer.api.combat.ShipHullSpecAPI)Proxy.newProxyInstance(
            HullAffinityTests.class.getClassLoader(), new Class[]{com.fs.starfarer.api.combat.ShipHullSpecAPI.class},
            (p, m, a) -> m.getName().equals("getHullSize") ? size : m.getName().equals("isPhase") ? (Object)phase : null);
        return (FleetMemberAPI)Proxy.newProxyInstance(HullAffinityTests.class.getClassLoader(), new Class[]{FleetMemberAPI.class},
            (p, m, a) -> m.getName().equals("getHullSpec") ? spec : m.getName().equals("isCarrier") ? (Object)carrier : null);
    }

    public static void main(String[] args) {
        check(HullAffinity.BY_PORTRAIT.size() == 488, "488 portraits");
        EnumMap<HullAffinity.ShipClass,Integer> counts = new EnumMap<>(HullAffinity.ShipClass.class);
        for (HullAffinity.Pref pref : HullAffinity.BY_PORTRAIT.values()) {
            counts.merge(pref.cls, 1, Integer::sum);
            check(HullAffinity.PAINT_HULLS.contains(pref.first) && HullAffinity.PAINT_HULLS.contains(pref.second), "paint hulls");
            check(AiLiveryPlugin.AI_HULLS.contains(pref.first), "painted hull is an AI hull");
        }
        for (HullAffinity.ShipClass c : HullAffinity.ShipClass.values()) check(counts.getOrDefault(c, 0) > 0, "every class is preferred by someone: " + c);
        // Avian art carries fighters, serpentine art phases, the rest keep the size of the original favourite.
        check(HullAffinity.classFor("glimmer", "avian") == HullAffinity.ShipClass.CARRIER, "avian");
        check(HullAffinity.classFor("radiant", "serpentine") == HullAffinity.ShipClass.PHASE, "serpentine");
        check(HullAffinity.classFor("lumen", "regal") == HullAffinity.ShipClass.FRIGATE, "lumen");
        check(HullAffinity.classFor("scintilla", "regal") == HullAffinity.ShipClass.DESTROYER, "scintilla");
        check(HullAffinity.classFor("brilliant", "bestial") == HullAffinity.ShipClass.CRUISER, "brilliant");
        check(HullAffinity.classFor("nova", "mechanical") == HullAffinity.ShipClass.CAPITAL, "nova");
        for (HullAffinity.ShipClass c : HullAffinity.ShipClass.values()) check(!c.bonus.isEmpty() && !c.title.isEmpty(), "text");

        // Class rules: any ship counts; a ship can be two classes.
        FleetMemberAPI frigate = ship(ShipAPI.HullSize.FRIGATE, false, false), phaseCruiser = ship(ShipAPI.HullSize.CRUISER, false, true);
        FleetMemberAPI carrierCapital = ship(ShipAPI.HullSize.CAPITAL_SHIP, true, false);
        check(HullAffinity.ShipClass.FRIGATE.matches(frigate) && !HullAffinity.ShipClass.DESTROYER.matches(frigate), "frigate");
        check(!HullAffinity.ShipClass.CARRIER.matches(frigate) && !HullAffinity.ShipClass.PHASE.matches(frigate), "plain frigate");
        check(HullAffinity.ShipClass.CRUISER.matches(phaseCruiser) && HullAffinity.ShipClass.PHASE.matches(phaseCruiser), "phase cruiser is two classes");
        check(HullAffinity.ShipClass.CAPITAL.matches(carrierCapital) && HullAffinity.ShipClass.CARRIER.matches(carrierCapital), "carrier capital is two classes");
        check(!HullAffinity.ShipClass.CAPITAL.matches(null), "no ship");
        check(HullAffinity.classNames(phaseCruiser).equals("Cruiser, Phase ship") && HullAffinity.classNames(carrierCapital).equals("Capital ship, Carrier") && HullAffinity.classNames(frigate).equals("Frigate") && HullAffinity.classNames(null).isEmpty(), "class names for the AI ship list");

        // Attunement time: fixed per personality, inside the range, and the order of the limits does not matter.
        Set<Integer> seen = new HashSet<>();
        for (int i = 0; i < 400; i++) {
            int days = HullAffinity.required("person_" + i, 30, 60);
            check(days >= 30 && days <= 60, "in range " + days);
            check(days == HullAffinity.required("person_" + i, 30, 60), "stable");
            check(days == HullAffinity.required("person_" + i, 60, 30), "limits swapped");
            seen.add(days);
        }
        check(seen.size() > 15, "values spread over the range");
        check(HullAffinity.required("anyone", 45, 45) == 45, "equal limits");
        check(HullAffinity.required(null, 30, 60) >= 30, "no id");

        // Progress: only with all three subroutines, only in the class, never past the target.
        check(HullAffinity.accrue(0, 90, false, 3, 45) == 0, "wrong class");
        check(HullAffinity.accrue(10, 20, true, 2, 45) == 10, "subroutines missing");
        check(HullAffinity.accrue(10, 20, true, 3, 45) == 30, "progress");
        check(HullAffinity.accrue(40, 20, true, 3, 45) == 45, "capped at the target");
        check(HullAffinity.accrue(45, 1, false, 0, 45) == 45, "kept");

        AiPersonality.Candidate c = new AiPersonality.Candidate();
        c.portrait = "graphics/portraits/rat_core_variety/neuro/neuro_19.png";
        c.description = "Reckless.";
        HullAffinity.describeChoices(Collections.singletonList(c));
        check(c.description.contains("Favourite ship class: Cruiser."), "choice text: " + c.description);
        System.out.println("HullAffinityTests passed");
    }
}
