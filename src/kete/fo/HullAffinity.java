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
    static final Map<String,HullAffinity> BY_PORTRAIT = new HashMap<>();
    static { HullPreferences.register(); }

    final String hull, theme;
    private HullAffinity(String hull, String theme) {
        this.hull = hull;
        this.theme = theme;
    }

    static void add(String portrait, String hull, String theme) {
        if (BY_PORTRAIT.put(portrait, new HullAffinity(hull, theme)) != null)
            throw new IllegalStateException("Duplicate affinity " + portrait);
    }

    String sprite() { return "ccc_attuned_" + hull + "_" + theme; }
    String title() {
        return Character.toUpperCase(hull.charAt(0)) + hull.substring(1) + " (" + theme + ")";
    }

    static void describeChoices(List<AiPersonality.Candidate> choices) {
        for (AiPersonality.Candidate c : choices) {
            HullAffinity a = BY_PORTRAIT.get(c.portrait);
            if (a != null) c.description += " Favourite: " + a.title() + ".";
        }
    }

    // Only primitive save values. Two people may share artwork without sharing progress.
    static float days(AiPersonality.Person p) {
        if (Global.getSector() == null) return 0;
        Object n = Global.getSector().getPersistentData().get(KEY + ":" + p.id);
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
        HullAffinity a = p == null ? null : BY_PORTRAIT.get(p.portrait);
        if (a == null || !a.matches(m)) return;
        float old = days(p);
        if (old >= DAYS) return;
        float next = accrue(old, elapsed, true, AiSub.count(m));
        if (old == next) return;
        Global.getSector().getPersistentData().put(KEY + ":" + p.id, next);
        if (next >= DAYS) {
            String message = p.name + " attuned to " + a.title() + ". " + a.bonus();
            AiPersonality.note(p, message);
            AiSub.tell(message + " \"The hull is part of me now.\"");
        }
    }

    static void show(TooltipMakerAPI t, AiPersonality.Person p, FleetMemberAPI m) {
        HullAffinity a = p == null ? null : BY_PORTRAIT.get(p.portrait);
        if (a == null) return;
        int d = (int)days(p);
        String status = d >= DAYS ? (a.matches(m) ? "active" : "unlocked") : d + "/90 days";
        OfficerRow.text(t, "Favourite: " + a.title() + "  |  IV " + status, 3);
        if (m != null) {
            OfficerRow.text(t, "Hull Attunement: " + a.bonus() + " on the favourite hull.", 2);
            if (d < DAYS) OfficerRow.text(t, "Serve 90 days on that hull with 3 subroutines. "
                + (!a.matches(m) ? "Paused on this hull." : m.isMothballed() ? "Paused while mothballed."
                : AiSub.count(m) < 3 ? "Waiting for subroutines." : "In progress."), 2);
        }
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
        HullAffinity a = p == null ? null : BY_PORTRAIT.get(p.portrait);
        return a != null && a.matches(m) && days(p) >= DAYS;
    }

    static HullAffinity deployed(ShipAPI ship) {
        if (!AiVariety.master || ship.getCaptain() == null || !ship.getCaptain().isAICore()
                || Global.getSector() == null) return null;
        FleetMemberAPI m = ship.getFleetMember();
        if (m == null) return null;
        String id = AiPersonality.memo(ship.getCaptain(), AiPersonality.MEMO);
        if (id == null) return null;
        AiPersonality.Person p = AiPersonality.on(m);
        if (p == null || !id.equals(p.id) || days(p) < DAYS) return null;
        HullAffinity a = BY_PORTRAIT.get(p.portrait);
        return a != null && a.matches(m) && a.hull.equals(ship.getHullSpec().getBaseHullId()) ? a : null;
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
