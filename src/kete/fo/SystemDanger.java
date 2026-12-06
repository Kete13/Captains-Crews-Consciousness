package kete.fo;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import com.fs.starfarer.api.util.Misc;

import java.util.HashMap;
import java.util.Map;

/**
 * Where autonomous fleets will not go. A system's danger is the strongest warning beacon belonging to it: one inside the
 * system, or one in hyperspace by its star (the kind the Convergence raises). Beacons carry the game's own
 * beacon_low / beacon_medium / beacon_high tags; one without a tag counts as low.
 * Everyone avoids a high-danger system and a system a hostile faction controls. Explorers, traders and shoppers avoid every beacon;
 * privateers also avoid medium danger unless their fleet is large. A fleet's own home system is never avoided.
 */
final class SystemDanger {
    private SystemDanger() {}

    static final int NONE = 0, LOW = 1, MEDIUM = 2, HIGH = 3;
    /** Fleet points from which a privateer fleet counts as large. */
    static final float LARGE_FLEET_POINTS = 150f;
    /** A hyperspace beacon belongs to the system whose star it is within this many units of. */
    static final float HYPERSPACE_REACH = 1500f;

    enum Role { EXPLORER, TRADER, PRIVATEER }

    static int level(StarSystemAPI sys) {
        int best = NONE;
        if (sys == null) return best;
        try {
            for (SectorEntityToken e : sys.getEntitiesWithTag(Tags.WARNING_BEACON)) best = Math.max(best, levelOf(e));
            for (SectorEntityToken e : sys.getAllEntities()) {
                if (e.getCustomEntityType() != null && e.getCustomEntityType().equals("warning_beacon")) best = Math.max(best, levelOf(e));
            }
            SectorEntityToken anchor = sys.getHyperspaceAnchor();
            if (anchor != null) {
                for (SectorEntityToken e : Global.getSector().getHyperspace().getCustomEntities()) {
                    if (e.getCustomEntityType() == null || !e.getCustomEntityType().equals("warning_beacon")) continue;
                    if (Misc.getDistance(e, anchor) <= HYPERSPACE_REACH) best = Math.max(best, levelOf(e));
                }
            }
        } catch (Throwable t) {
            // a system the game can't be asked about is not marked
        }
        return best;
    }

    private static int levelOf(SectorEntityToken e) {
        if (e.hasTag(Tags.BEACON_HIGH)) return HIGH;
        if (e.hasTag(Tags.BEACON_MEDIUM)) return MEDIUM;
        return LOW;
    }

    /** The faction holding most of a system's market size, or null if nobody lives there. */
    static FactionAPI controller(StarSystemAPI sys) {
        if (sys == null) return null;
        Map<FactionAPI, Float> weight = new HashMap<FactionAPI, Float>();
        for (MarketAPI m : Global.getSector().getEconomy().getMarketsCopy()) {
            if (m.isHidden() || m.getFaction() == null || m.getStarSystem() != sys) continue;
            Float w = weight.get(m.getFaction());
            weight.put(m.getFaction(), (w == null ? 0f : w) + Math.max(1, m.getSize()));
        }
        FactionAPI best = null;
        float top = 0f;
        for (Map.Entry<FactionAPI, Float> e : weight.entrySet()) if (e.getValue() > top) { top = e.getValue(); best = e.getKey(); }
        return best;
    }

    static boolean hostileControlled(StarSystemAPI sys) {
        FactionAPI f = controller(sys);
        return f != null && !f.isPlayerFaction() && f.isHostileTo(Factions.PLAYER);
    }

    /** True if this fleet should keep out of the system. {@code home} is the fleet's base system, which it never avoids. */
    static boolean avoid(StarSystemAPI sys, Role role, float fleetPoints, StarSystemAPI home) {
        if (sys == null || sys == home) return false;
        int lv = level(sys);
        if (lv >= HIGH || hostileControlled(sys)) return true;
        switch (role) {
            case EXPLORER:
            case TRADER:
                return lv > NONE;
            default:
                return lv >= MEDIUM && fleetPoints < LARGE_FLEET_POINTS;
        }
    }
}
