package legendaryhulls;

/** Upgrade aliases only; never add upgrades to the encounter roster. */
public final class HeroUpgradeHulls {
    private HeroUpgradeHulls() {}
    private static final String[] HULLS = {
        "lh_black_ledger_ii",
        "lh_redacted_ii",
        "lh_redacted_iii",
        "lh_final_notice_ii",
        "lh_final_notice_iii",
        "lh_iron_oath_ii",
        "lh_last_bastion_ii",
        "lh_last_bastion_iii",
        "lh_broken_spear_ii",
        "lh_ghostrunner_ii",
        "lh_false_manifest_ii",
        "lh_needles_eye_ii",
        "lh_dead_drop_ii",
        "lh_first_voice_ii",
        "lh_second_voice_ii",
        "lh_gallows_ii",
        "lh_carrion_ii",
        "lh_raven_ii",
        "lh_jackdaw_ii",
        "lh_magpie_ii",
        "lh_bloodhound_ii",
        "lh_headsman_ii",
        "lh_widows_wake_ii",
        "lh_widows_wake_iii",
        "lh_red_ledger_ii",
        "lh_afterimage_ii",
        "lh_last_laugh_ii",
        "lh_last_laugh_iii",
        "lh_saint_elmo_ii",
        "lh_undertow_ii",
        "lh_paper_tiger_ii",
        "lh_needle_ii",
        "lh_last_witness_ii",
        "lh_quietus_ii",
        "lh_saint_of_ashes_ii",
        "lh_saint_of_ashes_iii",
        "ccc_nt_valeria_dominator",
        "ccc_nt_valeria_retribution",
        "ccc_nt_aurelian_eagle",
        "ccc_nt_aurelian_onslaught",
        "lh_still_awake",
        "lh_carrier_wave",
        "lh_third_way_out",
        "lh_safe_harbour",
        "lh_last_lifeboat",
        "lh_return_to_sender",
        "lh_peer_review",
        "lh_clear_title",
        "lh_matter_of_honour",
        "lh_court_of_appeal",
        "lh_prime_time",
        "lh_last_broadcast",
        "lh_warrant_served"
    };
    private static final int[] CAPTAINS = {29, 30, 30, 31, 31, 32, 33, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 7, 8, 1, 1, 2, 6, 18, 18, 19, 20, 21, 22, 24, 27, 28, 28, 47, 47, 48, 48, 53, 54, 55, 56, 56, 57, 58, 59, 60, 60, 61, 61, 62};
    public static int heroIndex(String hull) {
        if (hull == null) return -1;
        if (hull.endsWith("_default_D")) hull = hull.substring(0, hull.length()-10);
        for (int i=0; i<HULLS.length&&i<CAPTAINS.length; i++) if (HULLS[i].equals(hull)) return CAPTAINS[i];
        return -1;
    }
}
