package legendaryhulls;

import java.util.Set;

/** Asset-stage integration. Story recruitment and succession are separate work. */
public final class NinthThroneShips {
    private NinthThroneShips() {}

    private static final String[] SHIPS = {
        "ccc_nt_valeria_enforcer", "ccc_nt_cassian_hammerhead",
        "ccc_nt_valeria_dominator", "ccc_nt_cassian_eagle",
        "ccc_nt_valeria_retribution", "ccc_nt_cassian_onslaught",
        "ccc_nt_joint_invictus"
    };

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
