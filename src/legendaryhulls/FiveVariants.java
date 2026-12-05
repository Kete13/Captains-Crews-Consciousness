package legendaryhulls;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.loading.*;
/** Uses installed fittings only; obsolete or incompatible templates never abort startup. */
public final class FiveVariants {
 private FiveVariants(){}
 static boolean fits(ShipVariantAPI dest,String slot,String weapon){
  WeaponSlotAPI mount=dest.getSlot(slot);if(mount==null)return false;
  WeaponSpecAPI spec=Global.getSettings().getWeaponSpec(weapon);
  return spec!=null&&mount.weaponFits(spec);
 }
 static int preference(String id){
  String name=id.toLowerCase(java.util.Locale.ROOT);int score=name.endsWith("_standard")?100:name.endsWith("_assault")?90:name.endsWith("_balanced")?80:name.endsWith("_strike")?70:name.endsWith("_attack")?60:name.endsWith("_support")?50:10;
  if(name.contains("outdated")||name.contains("obsolete"))score-=1000;
  return score;
 }
 public static void install(){
  List<String> ids=new ArrayList<String>(Global.getSettings().getAllVariantIds());Collections.sort(ids);
  for(int i=24;i<HeroCampaign.HERO.length;i++){
   // Heroes with no ship of their own (Ilyra Sable) have no stock variant, and a missing variant must never abort startup.
   if(ExternalHeroes.isShipless(i))continue;
   String base=HeroCampaign.BASE[i];ShipVariantAPI dest=Global.getSettings().getVariant(HeroCampaign.HERO[i]+"_Standard");
   if(dest==null){Global.getLogger(FiveVariants.class).warn("Hero Hulls: no stock variant "+HeroCampaign.HERO[i]+"_Standard; skipping its refit loadout.");continue;}
   // Keep the stock loadout available in Refit > Autofit, including when
   // no compatible installed template exists and the current fitting is kept.
   dest.setGoalVariant(true);
   ShipVariantAPI source=null;int best=Integer.MIN_VALUE;
   for(String id:ids){
    if(id.startsWith("lh_"))continue;ShipVariantAPI v=Global.getSettings().getVariant(id);
    if(v==null||!base.equals(v.getHullSpec().getHullId())||v.getFittedWeaponSlots().isEmpty())continue;
    int good=0,bad=0;
    for(String slot:v.getNonBuiltInWeaponSlots()){String weapon=v.getWeaponId(slot);if(weapon!=null){if(fits(dest,slot,weapon))good++;else bad++;}}
    if(good==0)continue;
    // A fully compatible loadout always beats a partial one. Fitted goal variants are legitimate templates.
    int score=(bad==0?100000:0)+good*100-bad*1000+preference(id);
    if(score>best){source=v;best=score;}
   }
   if(source==null){Global.getLogger(FiveVariants.class).warn("Hero Hulls: no compatible installed loadout for "+base+"; retaining its current fitting for refit.");continue;}
   for(String slot:new ArrayList<String>(dest.getNonBuiltInWeaponSlots()))dest.clearSlot(slot);
   dest.clearHullMods();dest.clearPermaMods();dest.getWeaponGroups().clear();
   for(String mod:source.getNonBuiltInHullmods())dest.addMod(mod);
   int skipped=0;
   for(String slot:source.getNonBuiltInWeaponSlots()){
    String weapon=source.getWeaponId(slot);if(weapon==null)continue;
    if(fits(dest,slot,weapon))dest.addWeapon(slot,weapon);
    else{skipped++;Global.getLogger(FiveVariants.class).warn("Hero Hulls: left incompatible slot empty for refit: "+base+" / "+slot+" / "+weapon+" from "+source.getHullVariantId());}
   }
   for(WeaponGroupSpec group:source.getWeaponGroups()){
    WeaponGroupSpec copy=group.clone();
    for(String slot:new ArrayList<String>(copy.getSlots()))if(dest.getWeaponId(slot)==null)copy.removeSlot(slot);
    if(!copy.getSlots().isEmpty())dest.addWeaponGroup(copy);
   }
   for(int bay=0;bay<source.getWings().size();bay++)dest.setWingId(bay,source.getWingId(bay));
   dest.setNumFluxVents(source.getNumFluxVents());dest.setNumFluxCapacitors(source.getNumFluxCapacitors());dest.addTag("always_recoverable");
   ShipOfLegend.protect(dest);
   Global.getLogger(FiveVariants.class).info("notable loadout "+HeroCampaign.HERO[i]+" fitted from installed "+source.getHullVariantId()+"; skipped incompatible slots: "+skipped);
  }
 }
}
