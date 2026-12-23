package kete.fo;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import java.util.*;

/**
 * A fourth milestone, independent of the three ship-bound subroutine slots: each AI personality prefers one class of ship
 * (any ship of that class counts, modded ones included). Once all three subroutines are developed, time served in a ship
 * of its class builds an attachment; when it is complete the personality keeps a class bonus for good, like an officer skill.
 */
final class HullAffinity {
    /** The six classes. Frigate to capital come from the hull size; carrier and phase ship come from the game's own flags, so a ship can belong to two. */
    enum ShipClass {
        FRIGATE("Frigate","+10% maximum speed"),
        DESTROYER("Destroyer","+15% weapon turn rate"),
        CRUISER("Cruiser","+8% flux dissipation"),
        CAPITAL("Capital ship","-20% EMP damage taken"),
        CARRIER("Carrier","-15% fighter replacement time"),
        PHASE("Phase ship","-15% phase cloak cooldown");

        final String title, bonus;
        ShipClass(String title, String bonus) { this.title = title; this.bonus = bonus; }

        boolean matches(FleetMemberAPI m) {
            if (m == null || m.getHullSpec() == null) return false;
            ShipAPI.HullSize size = m.getHullSpec().getHullSize();
            switch (this) {
                case FRIGATE: return size == ShipAPI.HullSize.FRIGATE;
                case DESTROYER: return size == ShipAPI.HullSize.DESTROYER;
                case CRUISER: return size == ShipAPI.HullSize.CRUISER;
                case CAPITAL: return size == ShipAPI.HullSize.CAPITAL_SHIP;
                case CARRIER: return m.isCarrier();
                default: return m.getHullSpec().isPhase();
            }
        }

        void apply(MutableShipStatsAPI s) {
            String label = "Class attunement";
            switch (this) {
                case FRIGATE: s.getMaxSpeed().modifyPercent(KEY,10f,label); break;
                case DESTROYER: s.getWeaponTurnRateBonus().modifyPercent(KEY,15f,label); break;
                case CRUISER: s.getFluxDissipation().modifyPercent(KEY,8f,label); break;
                case CAPITAL: s.getEmpDamageTakenMult().modifyMult(KEY,.8f,label); break;
                case CARRIER: s.getFighterRefitTimeMult().modifyMult(KEY,.85f,label); break;
                default: s.getPhaseCloakCooldownBonus().modifyMult(KEY,.85f,label); break;
            }
        }
    }

    /** One portrait's preference: its class, its art theme, and the two hulls it used to favour (old saves keep that progress). */
    static final class Pref {
        final ShipClass cls; final String theme, first, second;
        Pref(ShipClass cls, String theme, String first, String second) { this.cls = cls; this.theme = theme; this.first = first; this.second = second; }
    }

    static final String KEY = "ccc_hull_affinity_v1";
    static final String CLASS_KEY = "ccc_ship_class_v1";
    static final Map<String,Pref> BY_PORTRAIT = new HashMap<>();
    /** The hulls that have attunement paintjobs. */
    static final List<String> PAINT_HULLS = Arrays.asList("glimmer","lumen","fulgent","scintilla","apex","brilliant","nova","radiant");
    static { HullPreferences.register(); }

    private HullAffinity() {}

    /** The class a portrait prefers: avian art carries fighters, serpentine art phases, every other portrait keeps the size of its original favourite hull. */
    static ShipClass classFor(String first, String theme) {
        if ("avian".equals(theme)) return ShipClass.CARRIER;
        if ("serpentine".equals(theme)) return ShipClass.PHASE;
        switch (first) {
            case "glimmer": case "lumen": return ShipClass.FRIGATE;
            case "fulgent": case "scintilla": return ShipClass.DESTROYER;
            case "apex": case "brilliant": return ShipClass.CRUISER;
            case "radiant": case "nova": return ShipClass.CAPITAL;
            default: throw new IllegalArgumentException(first);
        }
    }

    /** Called by HullPreferences: the first hull is the original favourite, which decides the class. */
    static void add(String portrait, String first, String second, String theme) {
        if (!PAINT_HULLS.contains(first) || !PAINT_HULLS.contains(second)) throw new IllegalArgumentException(portrait);
        if (BY_PORTRAIT.put(portrait, new Pref(classFor(first, theme), theme, first, second)) != null)
            throw new IllegalStateException("Duplicate affinity " + portrait);
    }

    /** The ship classes a ship belongs to, such as "Destroyer, Carrier" (its size, plus carrier or phase), or "" for none. */
    static String classNames(FleetMemberAPI m) {
        StringBuilder out = new StringBuilder();
        for (ShipClass c : ShipClass.values()) if (c.matches(m)) { if (out.length() > 0) out.append(", "); out.append(c.title); }
        return out.toString();
    }

    static Pref pref(AiPersonality.Person p) { return p == null ? null : BY_PORTRAIT.get(p.portrait); }

    static void describeChoices(List<AiPersonality.Candidate> choices) {
        for (AiPersonality.Candidate c : choices) {
            Pref pref = BY_PORTRAIT.get(c.portrait);
            if (pref != null) c.description += " Favourite ship class: " + pref.cls.title + ".";
        }
    }

    // ---- progress: only primitive save values, kept per personality (two people may share artwork without sharing progress) ----

    /** Days to develop the attachment: a fixed value in the settings range for each personality. */
    static int required(AiPersonality.Person p) {
        int lo = AiSub.setting("kete_ai_attuneMinDays", 30, 1, 730), hi = AiSub.setting("kete_ai_attuneMaxDays", 60, 1, 730);
        return required(p == null ? "" : p.id, lo, hi);
    }

    static int required(String id, int lo, int hi) {
        if (hi < lo) { int t = lo; lo = hi; hi = t; }
        return lo + ((id == null ? 0 : id.hashCode()) & 0x7fffffff) % (hi - lo + 1);
    }

    static String progressKey(String id) { return CLASS_KEY + ":" + id; }

    private static float number(Object n) { return n instanceof Number ? ((Number)n).floatValue() : 0; }

    /** Days served so far. A personality with no class progress yet inherits what it had towards its old favourite hulls. */
    static float days(AiPersonality.Person p) {
        if (Global.getSector() == null || p == null) return 0;
        Map<String,Object> data = Global.getSector().getPersistentData();
        Object own = data.get(progressKey(p.id));
        if (own != null) return number(own);
        Pref pref = pref(p);
        float old = number(data.get(KEY + ":" + p.id));
        if (pref != null) old = Math.max(old, number(data.get(KEY + ":" + p.id + ":" + pref.second)));
        return old;
    }

    static boolean attuned(AiPersonality.Person p) { return pref(p) != null && days(p) >= required(p); }

    static float accrue(float old, float elapsed, boolean matching, int subs, int required) {
        if (!matching || subs < AiSub.MAX_SUBS || elapsed <= 0) return old;
        return Math.min(required, old + elapsed);
    }

    static void serve(FleetMemberAPI m, float elapsed) {
        if (m == null || m.isMothballed() || !AiSub.eligibleShip(m)
                || AiPersonality.memo(m.getCaptain(), AiPersonality.MEMO) == null) return;
        AiPersonality.Person p = AiPersonality.on(m);
        Pref pref = pref(p);
        if (pref == null || !pref.cls.matches(m)) return;
        int need = required(p);
        float old = days(p);
        if (old >= need) return;
        float next = accrue(old, elapsed, true, AiSub.count(m), need);
        if (old == next) return;
        Global.getSector().getPersistentData().put(progressKey(p.id), next);
        if (next >= need) {
            String message = p.name + " is attuned to " + pref.cls.title.toLowerCase() + "s. " + pref.cls.bonus + " on any ship of that class.";
            AiPersonality.note(p, message);
            AiSub.tell(message + " \"This is the kind of ship I was made for.\"");
        }
    }

    // ---- what the player sees ----

    static void show(TooltipMakerAPI t, AiPersonality.Person p, FleetMemberAPI m) {
        for (String line : lines(p, m)) OfficerRow.text(t, line, 2);
    }

    /** The favourite-class text: the class, the earned bonus, and a progress hint when on a ship. Empty when the personality has no preference. */
    static List<String> lines(AiPersonality.Person p, FleetMemberAPI m) {
        List<String> out = new ArrayList<String>();
        Pref pref = pref(p);
        if (pref == null) return out;
        boolean done = attuned(p);
        out.add("Favourite ship class: " + pref.cls.title);
        if (done) out.add("Class attunement: " + pref.cls.bonus);
        else if (m != null) {
            if (!pref.cls.matches(m)) out.add("Serve on a " + pref.cls.title.toLowerCase() + " to progress.");
            else if (m.isMothballed()) out.add("Paused while mothballed.");
            else if (AiSub.count(m) < AiSub.MAX_SUBS) out.add("Develop all three subroutines to start attunement.");
            else out.add("Attunement in progress: " + (int)days(p) + " of " + required(p) + " days.");
        }
        return out;
    }

    // ---- effects ----

    /** True when the ship's AI captain has earned its class bonus and the ship is of that class (the fleet screen's badge). */
    static boolean active(FleetMemberAPI m) {
        if (!AiVariety.master || !AiSub.eligibleShip(m)) return false;
        AiPersonality.Person p = AiPersonality.on(m);
        Pref pref = pref(p);
        return pref != null && pref.cls.matches(m) && attuned(p);
    }

    /** Applies the class bonus to a ship being created. Called for every ship, so it must do nothing for anything but an attuned AI captain in its class. */
    static void applyTo(MutableShipStatsAPI s) {
        if (s == null || !AiVariety.master || Global.getSector() == null) return;
        FleetMemberAPI m = s.getFleetMember();
        if (m == null || m.getCaptain() == null || !m.getCaptain().isAICore()) return;
        String id = AiPersonality.memo(m.getCaptain(), AiPersonality.MEMO);
        if (id == null) return;
        AiPersonality.Person p = AiPersonality.on(m);
        Pref pref = pref(p);
        if (pref == null || !id.equals(p.id) || !pref.cls.matches(m) || !attuned(p)) return;
        pref.cls.apply(s);
    }

    static void clear(MutableShipStatsAPI s) {
        s.getMaxSpeed().unmodify(KEY);
        s.getWeaponTurnRateBonus().unmodify(KEY);
        s.getFluxDissipation().unmodify(KEY);
        s.getEmpDamageTakenMult().unmodify(KEY);
        s.getFighterRefitTimeMult().unmodify(KEY);
        s.getPhaseCloakCooldownBonus().unmodify(KEY);
    }

    /** The attunement paintjob for a deployed ship, or null. Only the eight painted hulls have art; a ship of any other hull keeps its bonus without a paintjob. */
    static String paint(ShipAPI ship) {
        if (!AiVariety.master || ship.getCaptain() == null || !ship.getCaptain().isAICore() || Global.getSector() == null) return null;
        String hull = ship.getHullSpec().getBaseHullId();
        if (!PAINT_HULLS.contains(hull)) return null;
        FleetMemberAPI m = ship.getFleetMember();
        if (m == null) return null;
        String id = AiPersonality.memo(ship.getCaptain(), AiPersonality.MEMO);
        if (id == null) return null;
        AiPersonality.Person p = AiPersonality.on(m);
        Pref pref = pref(p);
        if (pref == null || !id.equals(p.id) || !pref.cls.matches(m) || !attuned(p)) return null;
        return "ccc_attuned_" + hull + "_" + pref.theme;
    }
}
