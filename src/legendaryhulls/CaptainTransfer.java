package legendaryhulls;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.loading.VariantSource;
public class CaptainTransfer {
 /** Signatures are skills now. This only removes the old "Signature Command" hullmod from ships that still carry it. */
 public static void update(FleetMemberAPI m){
  if(m==null||m.getVariant()==null)return;
  if(m.getVariant().hasHullMod(CaptainSignature.MOD)){
   ShipVariantAPI v=m.getVariant().clone();v.setSource(VariantSource.REFIT);
   v.removeMod(CaptainSignature.MOD);v.removePermaMod(CaptainSignature.MOD);
   float cr=m.getRepairTracker().getCR();
   m.setVariant(v,false,true);
   if(m.getRepairTracker().getCR()<cr)m.getRepairTracker().setCR(cr);
   Global.getLogger(CaptainTransfer.class).info("Removed legacy Signature Command hullmod from "+m.getShipName());
  }
  m.getStats().getSuppliesPerMonth().unmodify(CaptainSignature.KEY);
 }
}
