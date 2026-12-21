package legendaryhulls;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.ShipHullSpecAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import com.fs.starfarer.api.loading.WeaponSlotAPI;
import java.util.*;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Which ships count as a version of the hull a hero upgrade asks for: the standard hull, its faction and
 * pirate versions, and any modded copy of it (see {@link HullFamilies}). Built once, on first use, from every
 * loaded hull; hero hulls are never donors.
 */
public final class DonorHulls {
    private DonorHulls() {}
    static final String LINKS = "data/config/ccc_hull_families.csv";
    /** Service Liveries' own file, read too if that mod is installed, so one set of links serves both. */
    static final String SERVICE_LIVERIES_LINKS = "data/config/service_liveries/hull_families.csv";
    private static HullFamilies families;

    /** True for hulls this mod adds: captains' ships and their upgrades are never donors. */
    static boolean ours(String id) {
        return id != null && (id.startsWith("lh_") || id.startsWith("ccc_") || HeroUpgradeHulls.heroIndex(id) >= 0);
    }

    public static synchronized HullFamilies families() {
        if (families == null) families = build();
        return families;
    }

    static HullFamilies build() {
        List<HullFamilies.Hull> all = new ArrayList<HullFamilies.Hull>();
        Set<String> excluded = new HashSet<String>();
        List<ShipHullSpecAPI> specs = Global.getSettings().getAllShipHullSpecs();
        if (specs != null) for (ShipHullSpecAPI spec : specs) {
            try {
                all.add(describe(spec));
                if (ours(spec.getHullId())) excluded.add(spec.getHullId());
            } catch (Exception odd) { /* A malformed modded hull is simply not a donor. */ }
        }
        Map<String,String> links = new HashMap<String,String>();
        read(LINKS, "legendary_hero_hulls", links, excluded);
        read(SERVICE_LIVERIES_LINKS, "service_liveries", links, excluded);
        return new HullFamilies(all, links, excluded, true);
    }

    private static void read(String path, String mod, Map<String,String> links, Set<String> excluded) {
        try {
            JSONArray rows = Global.getSettings().getMergedSpreadsheetDataForMod("hullId", path, mod);
            for (int i = 0; i < rows.length(); i++) {
                JSONObject row = rows.getJSONObject(i);
                String id = row.optString("hullId", "").trim(), base = row.optString("baseHullId", "").trim();
                if (id.isEmpty() || id.startsWith("#")) continue;
                if ("exclude".equalsIgnoreCase(row.optString("mode", "").trim())) excluded.add(id);
                else if (!base.isEmpty() && !ours(id)) links.put(id, base);
            }
        } catch (Exception none) { /* The file is optional, and the other mod may not be installed. */ }
    }

    static HullFamilies.Hull describe(ShipHullSpecAPI spec) {
        List<String> hints = new ArrayList<String>();
        if (spec.getHints() != null) for (Object hint : spec.getHints()) hints.add(String.valueOf(hint));
        List<String> slots = new ArrayList<String>();
        if (spec.getAllWeaponSlotsCopy() != null) for (WeaponSlotAPI slot : spec.getAllWeaponSlotsCopy()) {
            if (slot.isBuiltIn() || slot.isDecorative() || slot.isSystemSlot() || slot.isStationModule() || !slot.isWeaponSlot()) continue;
            slots.add(slot.getId() + "|" + slot.getWeaponType() + "|" + slot.getSlotSize() + "|" + (slot.isHardpoint() ? "HP" : slot.isTurret() ? "T" : "H"));
        }
        return new HullFamilies.Hull(spec.getHullId(), spec.getBaseHullId(), spec.getHullName(), String.valueOf(spec.getHullSize()),
            spec.getManufacturer(), hints, spec.getTags(), spec.getBuiltInMods(), slots, spec.isDHull(), spec.isRestoreToBase(), spec.isCompatibleWithBase());
    }

    /** Whether {@code actual} is the hull a plan asks for or any version of it. */
    public static boolean matches(String required, String actual) {
        HullFamilies f = null;
        try { f = Global.getSettings() == null ? null : families(); } catch (Throwable unavailable) { /* exact match only */ }
        return HeroUpgradePlans.matchesDonor(required, actual, f);
    }
}
