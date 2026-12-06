package legendaryhulls;
import kete.fo.Safe;

import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;

/**
 * Ninth Throne line hull mods. Built into the skins and carried through every upgrade:
 * Valeria's Enforcer, Dominator and Retribution carry Viper's Strike; Aurelian's Hammerhead,
 * Eagle and Onslaught carry Ivory Bastions; the joint Invictus carries both, so their speed
 * changes cancel and it keeps both sets of weapon and protection bonuses.
 */
public class NinthThroneHullmods extends BaseHullMod {
    static final float VIPER_SPEED = 10f;
    static final float VIPER_ROF = 10f;
    static final float VIPER_SHIELD_TAKEN = 1.10f;
    static final float BARON_ARMOUR_TAKEN = 0.90f;
    static final float BARON_RANGE = 10f;
    static final float BARON_SPEED = -10f;

    public boolean isApplicableToShip(ShipAPI ship) { return false; }
    public String getUnapplicableReason(ShipAPI ship) { return "Built into a Ninth Throne ship."; }

    public void applyEffectsBeforeShipCreation(HullSize size, MutableShipStatsAPI stats, String id) {
 try{
        if (NinthThroneShips.VALERIA_MOD.equals(id)) {
            stats.getMaxSpeed().modifyPercent(id, VIPER_SPEED);
            stats.getBallisticRoFMult().modifyPercent(id, VIPER_ROF);
            stats.getEnergyRoFMult().modifyPercent(id, VIPER_ROF);
            stats.getShieldDamageTakenMult().modifyMult(id, VIPER_SHIELD_TAKEN);
        } else if (NinthThroneShips.AURELIAN_MOD.equals(id)) {
            stats.getArmorDamageTakenMult().modifyMult(id, BARON_ARMOUR_TAKEN);
            stats.getBallisticWeaponRangeBonus().modifyPercent(id, BARON_RANGE);
            stats.getEnergyWeaponRangeBonus().modifyPercent(id, BARON_RANGE);
            stats.getMaxSpeed().modifyPercent(id, BARON_SPEED);
        }
    
 }catch(Throwable lhFail){Safe.fail("NinthThroneHullmods.applyEffectsBeforeShipCreation:25",lhFail);}
}
}
