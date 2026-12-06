package legendaryhulls;
import kete.fo.Safe;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
/** Passive effects; no shared mutable combat state or target-dependent behaviour. */
public class NewLegends extends BaseHullMod {
 public boolean isApplicableToShip(ShipAPI ship) {return false;}
 public String getUnapplicableReason(ShipAPI ship) {return "Unique to its named custom hull.";}
 public void applyEffectsBeforeShipCreation(HullSize size, MutableShipStatsAPI stats, String id) {
 try{
  if ("lh_silent_running".equals(id)) {
   stats.getPhaseCloakUpkeepCostBonus().modifyMult(id,0.75f);
   stats.getPeakCRDuration().modifyPercent(id,20f);
  } else if ("lh_survey_crest".equals(id)) {
   stats.getSensorStrength().modifyPercent(id,10f);
  } else if ("lh_royal_charter".equals(id)) {
   stats.getCargoMod().modifyPercent(id,20f);
   stats.getMaxBurnLevel().modifyFlat(id,1f);
  }
 
 }catch(Throwable lhFail){Safe.fail("NewLegends.applyEffectsBeforeShipCreation:8",lhFail);}
}
 public void applyEffectsToFighterSpawnedByShip(ShipAPI fighter, ShipAPI ship, String id) {
  if (!"lh_sanctuary".equals(id) || fighter==null || ship==null || !fighter.isFighter()) return;
  // Native carrier callback also covers replacement fighters, never unrelated wings.
  if (fighter.getCustomData().containsKey(id+"_spawned")) return;
  fighter.setCustomData(id+"_spawned",true);
  fighter.getMutableStats().getHullBonus().modifyPercent(id,25f);
  fighter.getMutableStats().getArmorBonus().modifyPercent(id,25f);
  fighter.setHitpoints(fighter.getMaxHitpoints());
  ArmorGridAPI grid=fighter.getArmorGrid();
  if(grid!=null) {
   float[][] cells=grid.getGrid();
   for(int x=0;x<cells.length;x++) for(int y=0;y<cells[x].length;y++)
    grid.setArmorValue(x,y,grid.getMaxArmorInCell());
  }
 }
}
