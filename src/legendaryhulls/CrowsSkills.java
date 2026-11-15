package legendaryhulls;
import com.fs.starfarer.api.combat.*;
public class CrowsSkills {
 public static class S41 extends CaptainSkills.Sig{protected int idx(){return 41;}protected void mod(MutableShipStatsAPI s,String id){s.getCombatWeaponRepairTimeMult().modifyMult(id,1f/1.15f);s.getCombatEngineRepairTimeMult().modifyMult(id,1f/1.15f);}protected void unmod(MutableShipStatsAPI s,String id){s.getCombatWeaponRepairTimeMult().unmodify(id);s.getCombatEngineRepairTimeMult().unmodify(id);}}
 public static class S42 extends CaptainSkills.Sig{protected int idx(){return 42;}protected void mod(MutableShipStatsAPI s,String id){s.getEnergyWeaponFluxCostMod().modifyMult(id,0.95f);}protected void unmod(MutableShipStatsAPI s,String id){s.getEnergyWeaponFluxCostMod().unmodify(id);}}
 public static class S43 extends CaptainSkills.Sig{protected int idx(){return 43;}protected void mod(MutableShipStatsAPI s,String id){s.getDynamic().getMod("lh_emp_dealt").modifyPercent(id,10);}protected void unmod(MutableShipStatsAPI s,String id){s.getDynamic().getMod("lh_emp_dealt").unmodify(id);}protected void onShip(ShipAPI ship){SixCaptainSkills.emp(ship);}}
 public static class S44 extends CaptainSkills.Sig{protected int idx(){return 44;}protected void mod(MutableShipStatsAPI s,String id){s.getMaxTurnRate().modifyPercent(id,15);s.getTurnAcceleration().modifyPercent(id,15);}protected void unmod(MutableShipStatsAPI s,String id){s.getMaxTurnRate().unmodify(id);s.getTurnAcceleration().unmodify(id);}}
 public static class S45 extends CaptainSkills.Sig{protected int idx(){return 45;}protected void mod(MutableShipStatsAPI s,String id){s.getPeakCRDuration().modifyPercent(id,10);}protected void unmod(MutableShipStatsAPI s,String id){s.getPeakCRDuration().unmodify(id);}}
}
