package legendaryhulls;

import java.util.Set;

/** Asset-stage integration. Story recruitment and succession are separate work. */
public final class NinthThroneShips {
    private NinthThroneShips() {}

    private static final String[] SHIPS = {
        "ccc_nt_valeria_enforcer", "ccc_nt_aurelian_hammerhead",
        "ccc_nt_valeria_dominator", "ccc_nt_aurelian_eagle",
        "ccc_nt_valeria_retribution", "ccc_nt_aurelian_onslaught",
        "ccc_nt_joint_invictus"
    };

    /** Valeria's line carries her hull mod; Aurelian's line carries his; the Invictus carries both. */
    public static final String VALERIA_MOD = "lh_nt_red_viper";
    public static final String AURELIAN_MOD = "lh_nt_black_baron";

    /** True for any Ninth Throne skin or private frame hull, including default D-hulls. */
    public static boolean isShip(String hull) {
        String id = normalise(hull);
        if (id == null) return false;
        for (String ship : SHIPS) if (ship.equals(id)) return true;
        return false;
    }

    static String normalise(String hull) {
        if (hull == null) return null;
        String id = hull;
        if (id.endsWith("_default_D")) id = id.substring(0, id.length() - 10);
        if (id.endsWith("_frame")) id = id.substring(0, id.length() - 6);
        return id;
    }

    /** Existing fleet/storage scan also repairs unlocks on older saves. The
     * optional MagicLib bridge persists unlocks after ship sale or loss. */
    public static void syncUnlocks(Set<String> owned) {
        for (String id : SHIPS) {
            if (ownsCustomHull(owned, id)) HeroLiveries.unlock(id + "_paintjob");
        }
    }

    static boolean ownsCustomHull(Set<String> owned, String id) {
        return owned.contains(id) || owned.contains(id + "_frame");
    }
}
