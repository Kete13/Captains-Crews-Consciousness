package kete.fo;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import java.util.*;

/** A fourth milestone, independent of the three ship-bound subroutine slots. */
final class HullAffinity {
    static final int DAYS = 90;
    static final String KEY = "ccc_hull_affinity_v1";
    static final Map<String,List<HullAffinity>> BY_PORTRAIT = new HashMap<>();
    static { HullPreferences.register(); }

    final String hull, theme;
    final boolean original;

    private HullAffinity(String hull, String theme, boolean original) {
        this.hull = hull;
        this.theme = theme;
        this.original = original;
    }

    static boolean small(String h) {
        return Arrays.asList("glimmer","lumen","fulgent","scintilla").contains(h);
    }

    static void add(String portrait, String first, String second, String theme) {
        if (small(first) == small(second)) throw new IllegalArgumentException(portrait);
        HullAffinity a = new HullAffinity(first, theme, true);
        HullAffinity b = new HullAffinity(second, theme, false);
        if (BY_PORTRAIT.put(portrait, small(first) ? Arrays.asList(a,b) : Arrays.asList(b,a)) != null)
            throw new IllegalStateException("Duplicate affinity " + portrait);
    }

    static HullAffinity current(AiPersonality.Person p, FleetMemberAPI m) {
        List<HullAffinity> pair = p == null ? null : BY_PORTRAIT.get(p.portrait);
        if (pair != null) for (HullAffinity a : pair) if (a.matches(m)) return a;
        return null;
    }

    // Preserve the existing campaign key for the original favourite.
    String progressKey(String id) {
        return KEY + ":" + id + (original ? "" : ":" + hull);
    }

    String sprite() { return "ccc_attuned_" + hull + "_" + theme; }
    String title() {
        return Character.toUpperCase(hull.charAt(0)) + hull.substring(1) + " (" + theme + ")";
    }

    static void describeChoices(List<AiPersonality.Candidate> choices) {
        for (AiPersonality.Candidate c : choices) {
            List<HullAffinity> pair = BY_PORTRAIT.get(c.portrait);
            if (pair != null) c.description += " Favourites: " + pair.get(0).title() + " and " + pair.get(1).title() + ".";
        }
    }

    // Only primitive save values. Two people may share artwork without sharing progress.
    float days(AiPersonality.Person p) {
        if (Global.getSector() == null) return 0;
        Object n = Global.getSector().getPersistentData().get(progressKey(p.id));
        return n instanceof Number ? ((Number)n).floatValue() : 0;
    }

    static float accrue(float old, float elapsed, boolean matching, int subs) {
        if (!matching || subs < AiSub.MAX_SUBS || elapsed <= 0) return old;
        return Math.min(DAYS, old + elapsed);
    }

    boolean matches(FleetMemberAPI m) {
        return m != null && m.getHullSpec() != null && hull.equals(m.getHullSpec().getBaseHullId());
    }

    static void serve(FleetMemberAPI m, float elapsed) {
        if (m == null || m.isMothballed() || !AiSub.eligibleShip(m)
                || AiPersonality.memo(m.getCaptain(), AiPersonality.MEMO) == null) return;
        AiPersonality.Person p = AiPersonality.on(m);
        HullAffinity a = current(p, m);
        if (a == null) return;
        float old = a.days(p);
        if (old >= DAYS) return;
        float next = accrue(old, elapsed, true, AiSub.count(m));
        if (old == next) return;
        Global.getSector().getPersistentData().put(a.progressKey(p.id), next);
        if (next >= DAYS) {
            String message = p.name + " attuned to " + a.title() + ". " + a.bonus();
            AiPersonality.note(p, message);
            AiSub.tell(message + " \"The hull is part of me now.\"");
        }
    }

    static void show(TooltipMakerAPI t, AiPersonality.Person p, FleetMemberAPI m) {
        for (String line : lines(p, m)) OfficerRow.text(t, line, 2);
    }

    /** The favourite-hull text for a personality: its two favourite hulls with progress, the active bonus, and a progress hint when on a ship. Empty when it has none. */
    static List<String> lines(AiPersonality.Person p, FleetMemberAPI m) {
        List<String> out = new java.util.ArrayList<String>();
        List<HullAffinity> pair = p == null ? null : BY_PORTRAIT.get(p.portrait);
        if (pair == null) return out;
        for (HullAffinity a : pair) {
            int d = (int)a.days(p);
            boolean here = a.matches(m);
            String status = d >= DAYS ? (here ? "active" : "unlocked") : d + "/" + DAYS + " days";
            out.add("Favourite hull: " + a.title() + "  |  " + status);
            if (here) out.add("Hull Attunement: " + a.bonus());
        }
        if (m != null) {
            HullAffinity a = current(p, m);
            if (a == null) out.add("Serve on a favourite hull to progress.");
            else if (a.days(p) < DAYS) out.add(m.isMothballed() ? "Paused while mothballed."
                : AiSub.count(m) < AiSub.MAX_SUBS ? "Develop all three subroutines to start attunement."
                : "Attunement in progress. Each favourite takes 90 days of service.");
        }
        return out;
    }

    String bonus() {
        switch (hull) {
            case "glimmer": return "+10% maximum speed";
            case "lumen": return "+15% acceleration";
            case "fulgent": return "+20% weapon turn rate";
            case "scintilla": return "-15% fighter replacement time";
            case "apex": return "-20% EMP damage taken";
            case "brilliant": return "+15% maximum turn rate";
            case "nova": return "-20% engine repair time";
            case "radiant": return "-20% weapon repair time";
            default: throw new IllegalStateException(hull);
        }
    }

    static boolean active(FleetMemberAPI m) {
        if (!AiVariety.master || !AiSub.eligibleShip(m)) return false;
        AiPersonality.Person p = AiPersonality.on(m);
        HullAffinity a = current(p, m);
        return a != null && a.days(p) >= DAYS;
    }

    static HullAffinity deployed(ShipAPI ship) {
        if (!AiVariety.master || ship.getCaptain() == null || !ship.getCaptain().isAICore()
                || Global.getSector() == null) return null;
        FleetMemberAPI m = ship.getFleetMember();
        if (m == null) return null;
        String id = AiPersonality.memo(ship.getCaptain(), AiPersonality.MEMO);
        if (id == null) return null;
        AiPersonality.Person p = AiPersonality.on(m);
        if (p == null || !id.equals(p.id)) return null;
        HullAffinity a = current(p, m);
        return a != null && a.days(p) >= DAYS && a.hull.equals(ship.getHullSpec().getBaseHullId()) ? a : null;
    }

    void apply(MutableShipStatsAPI s) {
        String label = "Hull Attunement";
        switch (hull) {
            case "glimmer": s.getMaxSpeed().modifyPercent(KEY,10f,label); break;
            case "lumen": s.getAcceleration().modifyPercent(KEY,15f,label); break;
            case "fulgent": s.getWeaponTurnRateBonus().modifyPercent(KEY,20f,label); break;
            case "scintilla": s.getFighterRefitTimeMult().modifyMult(KEY,.85f,label); break;
            case "apex": s.getEmpDamageTakenMult().modifyMult(KEY,.8f,label); break;
            case "brilliant": s.getMaxTurnRate().modifyPercent(KEY,15f,label); break;
            case "nova": s.getCombatEngineRepairTimeMult().modifyMult(KEY,.8f,label); break;
            case "radiant": s.getCombatWeaponRepairTimeMult().modifyMult(KEY,.8f,label); break;
        }
    }
}
