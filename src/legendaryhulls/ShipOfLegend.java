package legendaryhulls;
import kete.fo.Safe;

import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.Tags;

/** Uses the engine's explicit guaranteed-recovery flag, not a probability bonus. */
public class ShipOfLegend extends BaseHullMod {
    public static void protect(ShipVariantAPI variant) {
        if (variant!=null && variant.getHullSpec()!=null
            && HeroCampaign.isHeroHull(variant.getHullSpec().getHullId()))
            variant.addTag(Tags.VARIANT_ALWAYS_RECOVERABLE);
    }
    public boolean isApplicableToShip(ShipAPI ship) { return false; }
    public String getUnapplicableReason(ShipAPI ship) { return "Built into named custom hulls."; }
    public void applyEffectsBeforeShipCreation(HullSize size,MutableShipStatsAPI stats,String id) {
 try{
        protect(stats.getVariant());
    
 }catch(Throwable lhFail){Safe.fail("ShipOfLegend.applyEffectsBeforeShipCreation:17",lhFail);}
}
    public void applyEffectsAfterShipCreation(ShipAPI ship,String id) {
 try{ protect(ship.getVariant()); 
 }catch(Throwable lhFail){Safe.fail("ShipOfLegend.applyEffectsAfterShipCreation:20",lhFail);}
}
    public void advanceInCampaign(FleetMemberAPI member,float amount) { protect(member.getVariant()); }
}
