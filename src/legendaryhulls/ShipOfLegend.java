package legendaryhulls;

import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.Tags;

/** Uses the engine's explicit guaranteed-recovery flag, not a probability bonus. */
public class ShipOfLegend extends BaseHullMod {
    public static void protect(ShipVariantAPI variant) {
        if (variant!=null && variant.getHullSpec()!=null
            && HeroCampaign.heroIndex(variant.getHullSpec().getHullId())>=0)
            variant.addTag(Tags.VARIANT_ALWAYS_RECOVERABLE);
    }
    public boolean isApplicableToShip(ShipAPI ship) { return false; }
    public String getUnapplicableReason(ShipAPI ship) { return "Built into named custom hulls."; }
    public void applyEffectsBeforeShipCreation(HullSize size,MutableShipStatsAPI stats,String id) {
        protect(stats.getVariant());
    }
    public void applyEffectsAfterShipCreation(ShipAPI ship,String id) { protect(ship.getVariant()); }
    public void advanceInCampaign(FleetMemberAPI member,float amount) { protect(member.getVariant()); }
}
