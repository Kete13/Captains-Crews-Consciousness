package legendaryhulls;
import kete.fo.Safe;

import java.util.*;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.campaign.econ.*;
import com.fs.starfarer.api.impl.campaign.DerelictShipEntityPlugin;
import com.fs.starfarer.api.impl.campaign.DerelictShipEntityPlugin.DerelictShipData;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.special.ShipRecoverySpecial.*;
import com.fs.starfarer.api.impl.campaign.ids.*;

/** Keeps the player's hero ships marked as owned and hero battle wrecks recoverable. Heroes no longer appear at random: they come only from recruitment. */
public class HeroCampaign implements EveryFrameScript {
    public static final String[] BASE={"onslaught","omen","hammerhead","heron","apogee","conquest","medusa","wolf","sunder","doom","astral","atlas","dominator","paragon","odyssey","retribution","executor","legion","afflictor","tempest","manticore","monitor","hyperion","enforcer", "harbinger", "eradicator", "venture", "shrike", "vanguard","fury","scarab","brawler","mora","centurion","condor","falcon","mule","kite","buffalo","aurora","manticore","eagle","wolf","wolf","wolf","wolf","apogee","enforcer","hammerhead","invictus","retribution","onslaught","onslaught","centurion","shade","kite","enforcer","wolf","lasher","condor","brawler","wolf","vigilance"};
    public static final String[] HERO={"lh_unbroken","lh_widows_wake","lh_red_ledger","lh_lamplighter","lh_far_horizon","lh_crown_of_tides","lh_afterimage","lh_bloodhound","lh_headsman","lh_dead_reckoning","lh_the_ark","lh_kings_ransom","lh_iron_testament","lh_pale_equation","lh_gilded_lie","lh_penitent","lh_hollow_crown","lh_carrion_saint","lh_last_laugh","lh_saint_elmo","lh_undertow","lh_paper_tiger","lh_needle","lh_wretched", "lh_last_witness", "lh_widowmaker", "lh_carrion_king", "lh_quietus", "lh_saint_of_ashes","lh_black_ledger","lh_redacted","lh_final_notice","lh_iron_oath","lh_last_bastion","lh_broken_spear","lh_ghostrunner","lh_false_manifest","lh_needles_eye","lh_dead_drop","lh_first_voice","lh_second_voice","lh_gallows","lh_carrion","lh_raven","lh_jackdaw","lh_magpie","lh_last_meridian","ccc_nt_valeria_enforcer","ccc_nt_aurelian_hammerhead","ccc_nt_joint_invictus","ccc_nt_valeria_retribution","ccc_nt_aurelian_onslaught","ccc_no_hull_ilyra_sable","lh_third_watch","lh_dead_air","lh_second_door","lh_right_of_passage","lh_dead_letter","lh_field_notes","lh_buyout","lh_satisfaction","lh_open_mic","lh_case_file"};
    public static final String[] NAME={"The Unbroken","Widow's Wake","Red Ledger","Lamplighter","Far Horizon","Crown of Tides","Afterimage","Bloodhound","Headsman","Dead Reckoning","The Ark","King's Ransom","Iron Testament","Pale Equation","Gilded Lie","Penitent","Hollow Crown","Carrion Saint","Last Laugh","Saint Elmo","Undertow","Paper Tiger","Needle","Wretched", "The Last Witness", "Widowmaker", "The Carrion King", "The Quietus", "Saint of Ashes","Black Ledger","Redacted","Final Notice","Iron Oath","Last Bastion","Broken Spear","Ghostrunner","False Manifest","Needle's Eye","Dead Drop","First Voice","Second Voice","The Gallows","Carrion","Raven","Jackdaw","Magpie","The Last Meridian","Serpent's Kiss","Black Writ","The Ninth Throne","Scarlet Regnant","Iron Majesty","Unbroken Vigil","Third Watch","Dead Air","Second Door","Right of Passage","Dead Letter","Field Notes","Buyout","Satisfaction","Open Mic","Case File"};
    private float elapsed=1f;
    public static int heroIndex(String hull) {
        int successor = NinthThroneCaptains.successor(hull);
        if (successor >= 0) return successor;
        int upgrade = HeroUpgradeHulls.heroIndex(hull);
        if (upgrade >= 0) return upgrade;
        if (hull==null) return -1;
        int external = ExternalHeroes.heroIndex(hull);
        if (external >= 0) return external;
        if (hull.endsWith("_default_D")) hull=hull.substring(0,hull.length()-10);
        for(int i=0;i<HERO.length;i++) if(HERO[i].equals(hull)) return i;
        return -1;
    }
    /** Any hull that gets hero protection (recovery, persistent wrecks), including the Ninth Throne
     * hulls, which are not roster captains and therefore have no captain index. */
    public static boolean isHeroHull(String hull) {
        return heroIndex(hull)>=0 || NinthThroneShips.isShip(hull);
    }
    public boolean isDone(){return false;}
    public boolean runWhilePaused(){return true;}
    private void recordPlayerFleet() {
        CampaignFleetAPI player=Global.getSector().getPlayerFleet();
        if(player!=null) for(FleetMemberAPI member:player.getFleetData().getMembersListCopy()) HeroOwnership.mark(member);
    }
    public void advance(float amount) {
 try{
        recordPlayerFleet(); // Also while paused; no gap between recovery and later fleet management.
        elapsed+=Global.getSector().getClock().convertToDays(amount);
        if(elapsed<0.5f) return;
        elapsed=0f;
        HeroLiveries.syncUnlocks();
        // Hero ships that were lost in battle leave a wreck that must stay recoverable.
        for(LocationAPI location:Global.getSector().getAllLocations()) {
            List<CustomCampaignEntityAPI> entities=location.getCustomEntities();
            if(entities==null) continue;
            for(CustomCampaignEntityAPI entity:entities) {
                if(!(entity.getCustomPlugin() instanceof DerelictShipEntityPlugin)) continue;
                DerelictShipData wreck=((DerelictShipEntityPlugin)entity.getCustomPlugin()).getData();
                if(wreck.ship!=null && wreck.ship.getVariant()!=null && isHeroHull(wreck.ship.getVariant().getHullSpec().getHullId())) {
                    wreck.durationDays=Float.MAX_VALUE;
                    entity.removeTag(Tags.EXPIRES);
                }
            }
        }
    
 }catch(Throwable lhFail){Safe.fail("HeroCampaign.advance:43",lhFail);}
}
}


