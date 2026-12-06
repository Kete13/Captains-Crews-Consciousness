package legendaryhulls;
import kete.fo.Safe;

import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;

/**
 * Sealed Compartments: Captain Ilyra Sable's refit of the severed Onslaught. Weapons and engines are much harder to knock out,
 * and EMP arcs do less, at a small cost in speed for the extra armour and hatches. Added by Convergence to the ship she is found
 * in; not installable by the player.
 */
public class SealedCompartments extends BaseHullMod {
    static final float COMPONENT_HEALTH = 50f, EMP_TAKEN = 0.70f, SPEED = -8f;

    public boolean isApplicableToShip(ShipAPI ship) { return false; }
    public String getUnapplicableReason(ShipAPI ship) { return "Fitted to the ship Captain Ilyra Sable is found in."; }

    public void applyEffectsBeforeShipCreation(HullSize size, MutableShipStatsAPI stats, String id) {
 try{
        stats.getWeaponHealthBonus().modifyPercent(id, COMPONENT_HEALTH);
        stats.getEngineHealthBonus().modifyPercent(id, COMPONENT_HEALTH);
        stats.getEmpDamageTakenMult().modifyMult(id, EMP_TAKEN);
        stats.getMaxSpeed().modifyPercent(id, SPEED);
    
 }catch(Throwable lhFail){Safe.fail("SealedCompartments.applyEffectsBeforeShipCreation:19",lhFail);}
}

    public String getDescriptionParam(int index, HullSize hullSize) {
        if (index == 0) return Math.round(COMPONENT_HEALTH) + "%";
        if (index == 1) return Math.round((1f - EMP_TAKEN) * 100f) + "%";
        if (index == 2) return Math.round(-SPEED) + "%";
        return null;
    }
}
