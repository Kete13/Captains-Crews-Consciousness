package legendaryhulls;

/** Approved progression, separate from the encounter roster and game state. */
public final class HeroUpgradePlans {
    private HeroUpgradePlans() {}
    public static final class Plan {
        public final int captain,stage;
        public final String baseHull,hullId,variantId,shipName;
        public Plan(int captain,int stage,String baseHull,String hullId,String variantId,String shipName) {
            this.captain=captain;this.stage=stage;this.baseHull=baseHull;
            this.hullId=hullId;this.variantId=variantId;this.shipName=shipName;
        }
    }
    public static final Plan[] ALL = {
        new Plan(29, 2, "odyssey", "lh_black_ledger_ii", "lh_black_ledger_ii_Hull", "Black Ledger II"),
        new Plan(30, 2, "medusa", "lh_redacted_ii", "lh_redacted_ii_Hull", "Redacted II"),
        new Plan(30, 3, "fury", "lh_redacted_iii", "lh_redacted_iii_Hull", "Redacted III"),
        new Plan(31, 2, "hammerhead", "lh_final_notice_ii", "lh_final_notice_ii_Hull", "Final Notice II"),
        new Plan(31, 3, "eagle", "lh_final_notice_iii", "lh_final_notice_iii_Hull", "Final Notice III"),
        new Plan(32, 2, "legion", "lh_iron_oath_ii", "lh_iron_oath_ii_Hull", "Iron Oath II"),
        new Plan(33, 2, "enforcer", "lh_last_bastion_ii", "lh_last_bastion_ii_Hull", "Last Bastion II"),
        new Plan(33, 3, "dominator", "lh_last_bastion_iii", "lh_last_bastion_iii_Hull", "Last Bastion III"),
        new Plan(34, 2, "heron", "lh_broken_spear_ii", "lh_broken_spear_ii_Hull", "Broken Spear II"),
        new Plan(35, 2, "conquest", "lh_ghostrunner_ii", "lh_ghostrunner_ii_Hull", "Ghostrunner II"),
        new Plan(36, 2, "venture", "lh_false_manifest_ii", "lh_false_manifest_ii_Hull", "False Manifest II"),
        new Plan(37, 2, "falcon", "lh_needles_eye_ii", "lh_needles_eye_ii_Hull", "Needle's Eye II"),
        new Plan(38, 2, "colossus", "lh_dead_drop_ii", "lh_dead_drop_ii_Hull", "Dead Drop II"),
        new Plan(39, 2, "odyssey", "lh_first_voice_ii", "lh_first_voice_ii_Hull", "First Voice II"),
        new Plan(40, 2, "eagle", "lh_second_voice_ii", "lh_second_voice_ii_Hull", "Second Voice II"),
        new Plan(41, 2, "conquest", "lh_gallows_ii", "lh_gallows_ii_Hull", "The Gallows II"),
        new Plan(42, 2, "fury", "lh_carrion_ii", "lh_carrion_ii_Hull", "Carrion II"),
        new Plan(43, 2, "falcon", "lh_raven_ii", "lh_raven_ii_Hull", "Raven II"),
        new Plan(44, 2, "fury", "lh_jackdaw_ii", "lh_jackdaw_ii_Hull", "Jackdaw II"),
        new Plan(45, 2, "falcon", "lh_magpie_ii", "lh_magpie_ii_Hull", "Magpie II"),
        new Plan(7, 2, "fury", "lh_bloodhound_ii", "lh_bloodhound_ii_Hull", "Bloodhound II"),
        new Plan(8, 2, "champion", "lh_headsman_ii", "lh_headsman_ii_Hull", "Headsman II"),
        new Plan(1, 2, "medusa", "lh_widows_wake_ii", "lh_widows_wake_ii_Hull", "Widow's Wake II"),
        new Plan(1, 3, "aurora", "lh_widows_wake_iii", "lh_widows_wake_iii_Hull", "Widow's Wake III"),
        new Plan(2, 2, "eagle", "lh_red_ledger_ii", "lh_red_ledger_ii_Hull", "Red Ledger II"),
        new Plan(6, 2, "aurora", "lh_afterimage_ii", "lh_afterimage_ii_Hull", "Afterimage II"),
        new Plan(18, 2, "harbinger", "lh_last_laugh_ii", "lh_last_laugh_ii_Hull", "Last Laugh II"),
        new Plan(18, 3, "doom", "lh_last_laugh_iii", "lh_last_laugh_iii_Hull", "Last Laugh III"),
        new Plan(19, 2, "fury", "lh_saint_elmo_ii", "lh_saint_elmo_ii_Hull", "Saint Elmo II"),
        new Plan(20, 2, "dominator", "lh_undertow_ii", "lh_undertow_ii_Hull", "Undertow II"),
        new Plan(21, 2, "eagle", "lh_paper_tiger_ii", "lh_paper_tiger_ii_Hull", "Paper Tiger II"),
        new Plan(22, 2, "aurora", "lh_needle_ii", "lh_needle_ii_Hull", "Needle II"),
        new Plan(24, 2, "doom", "lh_last_witness_ii", "lh_last_witness_ii_Hull", "The Last Witness II"),
        new Plan(27, 2, "fury", "lh_quietus_ii", "lh_quietus_ii_Hull", "The Quietus II"),
        new Plan(28, 2, "enforcer", "lh_saint_of_ashes_ii", "lh_saint_of_ashes_ii_Hull", "Saint of Ashes II"),
        new Plan(28, 3, "dominator", "lh_saint_of_ashes_iii", "lh_saint_of_ashes_iii_Hull", "Saint of Ashes III"),
        new Plan(47, 2, "dominator", "ccc_nt_valeria_dominator", "ccc_nt_valeria_dominator_Hull", "The Gilded Viper"),
        new Plan(47, 3, "retribution", "ccc_nt_valeria_retribution", "ccc_nt_valeria_retribution_Hull", "Scarlet Regnant"),
        new Plan(48, 2, "eagle", "ccc_nt_aurelian_eagle", "ccc_nt_aurelian_eagle_Hull", "The Iron Baron"),
        new Plan(48, 3, "onslaught", "ccc_nt_aurelian_onslaught", "ccc_nt_aurelian_onslaught_Hull", "Iron Majesty"),
        // Joint final stage, on Valeria's record: Aurelian leaves with her and the combined captain returns (NinthThroneCaptains).
        new Plan(47, 4, "invictus", "ccc_nt_joint_invictus", "ccc_nt_joint_invictus_Hull", "The Ninth Throne"),
        new Plan(53, 2, "enforcer", "lh_still_awake", "lh_still_awake_Hull", "Still Awake"),
        new Plan(54, 2, "harbinger", "lh_carrier_wave", "lh_carrier_wave_Hull", "Carrier Wave"),
        new Plan(55, 2, "shrike", "lh_third_way_out", "lh_third_way_out_Hull", "Third Way Out"),
        new Plan(56, 2, "dominator", "lh_safe_harbour", "lh_safe_harbour_Hull", "Safe Harbour"),
        new Plan(56, 3, "onslaught", "lh_last_lifeboat", "lh_last_lifeboat_Hull", "Last Lifeboat"),
        new Plan(57, 2, "medusa", "lh_return_to_sender", "lh_return_to_sender_Hull", "Return to Sender"),
        new Plan(58, 2, "sunder", "lh_peer_review", "lh_peer_review_Hull", "Peer Review"),
        new Plan(59, 2, "heron", "lh_clear_title", "lh_clear_title_Hull", "Clear Title"),
        new Plan(60, 2, "hammerhead", "lh_matter_of_honour", "lh_matter_of_honour_Hull", "Matter of Honour"),
        new Plan(60, 3, "eradicator", "lh_court_of_appeal", "lh_court_of_appeal_Hull", "Court of Appeal"),
        new Plan(61, 2, "sunder", "lh_prime_time", "lh_prime_time_Hull", "Prime Time"),
        new Plan(61, 3, "champion", "lh_last_broadcast", "lh_last_broadcast_Hull", "Last Broadcast"),
        new Plan(62, 2, "manticore", "lh_warrant_served", "lh_warrant_served_Hull", "Warrant Served")
    };
    public static Plan next(int captain,int completedStage) {
        for(Plan plan:ALL)if(plan.captain==captain && plan.stage==completedStage+1)return plan;
        return completedStage>=1?ExternalHeroes.plan(captain,completedStage+1):null;
    }
    /** The plan whose ship a captain has when they have completed this stage (stage 2 or higher), or null for the original hull. */
    public static Plan reached(int captain,int completedStage) {
        if(completedStage<2)return null;
        for(Plan plan:ALL)if(plan.captain==captain && plan.stage==completedStage)return plan;
        return ExternalHeroes.plan(captain,completedStage);
    }
    public static boolean prerequisites(int captain,int chenStage,int mercerStage) {
        return captain!=29 || chenStage>=2 && mercerStage>=2;
    }
    /** The stock hull or its generated damaged form only: the rule before hull families. */
    public static boolean matchesDonor(String required,String actual) {
        return matchesDonor(required,actual,null);
    }
    /**
     * The requested hull, its damaged form, or any other member of its family (faction and pirate versions,
     * modded copies such as "Eradicator (HV)"), never one of this mod's hero hulls.
     * @param families the loaded hull families, or null to accept the exact hull only
     */
    public static boolean matchesDonor(String required,String actual,HullFamilies families) {
        if(required==null||actual==null)return false;
        if(required.equals(actual)||(required+"_default_D").equals(actual))return true;
        if(families==null||DonorHulls.ours(actual))return false;
        String hull=actual.endsWith("_default_D")?actual.substring(0,actual.length()-10):actual;
        String wanted=families.root(required);
        return wanted!=null&&wanted.equals(families.root(hull));
    }
}
