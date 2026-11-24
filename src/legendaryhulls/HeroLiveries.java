package legendaryhulls;

import com.fs.starfarer.api.Global;
import java.util.HashSet;
import java.util.Set;
import java.util.ArrayList;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.econ.SubmarketAPI;

/** Optional library bridges: hero geometry is native; recruitment earns the original livery. */
public final class HeroLiveries {
    private static final Set<String> confirmed = new HashSet<String>();
    private static boolean unlockWarning;
    private HeroLiveries() {}

    public static String paintjobId(int i) { return "ccc_legacy_" + HeroCampaign.HERO[i]; }

    public static boolean earned(boolean recruited, boolean granted, boolean owns) {
        return recruited && (granted || owns);
    }

    public static void loadLighting() {
        if (!Global.getSettings().getModManager().isModEnabled("shaderLib")) return;
        try {
            GraphicsLibBridge.load();
        } catch (RuntimeException ex) {
            Global.getLogger(HeroLiveries.class).warn("Could not register hero lighting maps", ex);
        } catch (LinkageError ex) {
            Global.getLogger(HeroLiveries.class).warn("GraphicsLib is unavailable; using painted sprite shading", ex);
        }
    }

    public static void onGameLoad() {
        confirmed.clear();
        unlockWarning = false;
        migrateVariants();
        syncUnlocks();
        backfillOwnedShipsOnLoad(); // TEMPORARY: remove after the old-save livery migration is confirmed.
    }

    /** Also catches existing saves and individually recruited group members. Unlocks remain install-wide. */
    public static void syncUnlocks() {
        if (Global.getSector() == null || !Global.getSettings().getModManager().isModEnabled("MagicLib")) return;
        for (int i = 0; i < HeroCampaign.HERO.length; i++) {
            String id = paintjobId(i);
            if (confirmed.contains(id)) continue;
            if (!LegendRecruitment.recruited(i)) continue;
            LegendState state = LegendRecruitment.state(i);
            if (!earned(LegendRecruitment.recruited(i), state.shipGranted, state.shipGranted || LegendRecruitment.ownsShip(i))) continue;
            unlock(i);
        }
    }

    private static boolean unlock(int i) {
        String id = paintjobId(i);
        if (confirmed.contains(id)) return true;
        try {
            if (MagicLibBridge.unlock(id)) {
                confirmed.add(id); return true;
            }
        } catch (RuntimeException ex) {
            warnUnlock(ex);
        } catch (LinkageError ex) {
            warnUnlock(ex);
        }
        return false;
    }

    /** TEMPORARY old-save migration. Ownership alone suffices here, only on campaign load.
     * Remove this method and its onGameLoad call once the player's save has been updated.
     * No completion flag: absence of MagicLib must not consume the migration opportunity.
     */
    private static void backfillOwnedShipsOnLoad() {
        if (Global.getSector() == null || !Global.getSettings().getModManager().isModEnabled("MagicLib")) return;
        if (Global.getSector().getPlayerFleet() != null)
            for (FleetMemberAPI member : Global.getSector().getPlayerFleet().getFleetData().getMembersListCopy())
                unlockOwnedHero(member);
        if (Global.getSector().getEconomy() != null)
            for (MarketAPI market : Global.getSector().getEconomy().getMarketsCopy())
                for (SubmarketAPI sub : market.getSubmarketsCopy()) {
                    if (!"storage".equals(sub.getSpecId()) || sub.getCargo() == null || sub.getCargo().getMothballedShips() == null) continue;
                    for (FleetMemberAPI member : sub.getCargo().getMothballedShips().getMembersListCopy())
                        unlockOwnedHero(member);
                }
    }

    private static void unlockOwnedHero(FleetMemberAPI member) {
        if (member == null || member.isFighterWing()) return;
        int i = HeroCampaign.heroIndex(member.getHullSpec().getHullId());
        if (i >= 0) unlock(i);
    }

    /** Remove obsolete redesign paintjob tags only; all unrelated paintjobs are retained. */
    public static void clearObsoletePaintjob(ShipVariantAPI variant) {
        boolean changed = false;
        for (String tag : new ArrayList<String>(variant.getTags())) {
            if (!tag.startsWith("ML_paintjob-ccc_")) continue;
            String id = tag.substring("ML_paintjob-".length());
            if (id.endsWith("_character") || id.equals("ccc_red_ledger_battleworn") || id.equals("ccc_far_horizon_long_return")) {
                variant.removeTag(tag); changed = true;
            }
        }
        if (changed) {
            for (String tag : variant.getTags()) if (tag.startsWith("ML_paintjob-")) return;
            variant.removePermaMod("ML_skinSwap");
        }
    }

    private static void migrateVariants() {
        if (Global.getSector() == null) return;
        if (Global.getSector().getPlayerFleet() != null)
            for (FleetMemberAPI member : Global.getSector().getPlayerFleet().getFleetData().getMembersListCopy())
                clearObsoletePaintjob(member.getVariant());
        if (Global.getSector().getEconomy() != null)
            for (MarketAPI market : Global.getSector().getEconomy().getMarketsCopy())
                for (SubmarketAPI sub : market.getSubmarketsCopy()) {
                    if (!"storage".equals(sub.getSpecId()) || sub.getCargo() == null || sub.getCargo().getMothballedShips() == null) continue;
                    for (FleetMemberAPI member : sub.getCargo().getMothballedShips().getMembersListCopy())
                        clearObsoletePaintjob(member.getVariant());
                }
    }

    /** Kept in separate classes so disabled optional libraries are never resolved. */
    private static final class GraphicsLibBridge {
        static void load() {
            org.dark.shaders.util.TextureData.readTextureDataCSV("data/lights/ccc_hero_texture_data.csv");
        }
    }

    private static final class MagicLibBridge {
        static boolean unlock(String id) {
            org.magiclib.paintjobs.MagicPaintjobManager manager =
                org.magiclib.paintjobs.MagicPaintjobManager.getInstance();
            if (!manager.isPaintjobUnlocked(id))
                org.magiclib.paintjobs.MagicPaintjobManager.unlockPaintjob(id);
            return manager.isPaintjobUnlocked(id);
        }
    }

    private static void warnUnlock(Throwable ex) {
        if (unlockWarning) return;
        unlockWarning = true;
        Global.getLogger(HeroLiveries.class).warn("Could not unlock original hero liveries; will retry", ex);
    }
}
