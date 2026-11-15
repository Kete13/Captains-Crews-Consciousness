package legendaryhulls;
import java.util.*;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.loading.*;
public class FiveVariantTests extends FiveTestSupport {
 static class Variant extends Mock {
  String id;final Map<String,String> weapons=new LinkedHashMap<String,String>();final Set<String> mods=new LinkedHashSet<String>(),tags=new HashSet<String>();final List<WeaponGroupSpec> groups=new ArrayList<WeaponGroupSpec>();final List<String> wings=new ArrayList<String>();int vents,caps;boolean goal;
  Variant(String name,String hull){super(ShipVariantAPI.class);id=name;put("setGoalVariant",new Call(){public Object run(Object[] a){goal=(Boolean)a[0];return null;}}).put("isGoalVariant",new Call(){public Object run(Object[] a){return goal;}});Mock spec=new Mock(ShipHullSpecAPI.class);spec.put("getHullId",hull);put("getHullSpec",spec.proxy).put("getHullVariantId",name).put("getFittedWeaponSlots",weapons.keySet()).put("getNonBuiltInHullmods",mods).put("getWeaponGroups",groups).put("getWings",wings);
   put("getNonBuiltInWeaponSlots",new Call(){public Object run(Object[] a){return new ArrayList<String>(weapons.keySet());}});put("getWeaponId",new Call(){public Object run(Object[] a){return weapons.get(a[0]);}});Mock slot=new Mock(WeaponSlotAPI.class);slot.put("weaponFits",true);put("getSlot",slot.proxy);
   put("clearSlot",new Call(){public Object run(Object[] a){weapons.remove(a[0]);return null;}}).put("clearHullMods",new Call(){public Object run(Object[] a){mods.clear();return null;}}).put("addMod",new Call(){public Object run(Object[] a){mods.add((String)a[0]);return null;}}).put("addWeapon",new Call(){public Object run(Object[] a){weapons.put((String)a[0],(String)a[1]);return null;}}).put("addWeaponGroup",new Call(){public Object run(Object[] a){groups.add((WeaponGroupSpec)a[0]);return null;}}).put("addTag",new Call(){public Object run(Object[] a){tags.add((String)a[0]);return null;}});
   put("getNumFluxVents",new Call(){public Object run(Object[] a){return vents;}}).put("getNumFluxCapacitors",new Call(){public Object run(Object[] a){return caps;}}).put("setNumFluxVents",new Call(){public Object run(Object[] a){vents=(Integer)a[0];return null;}}).put("setNumFluxCapacitors",new Call(){public Object run(Object[] a){caps=(Integer)a[0];return null;}}).put("getWingId",new Call(){public Object run(Object[] a){return wings.get((Integer)a[0]);}}).put("setWingId",new Call(){public Object run(Object[] a){int index=(Integer)a[0];while(wings.size()<=index)wings.add(null);wings.set(index,(String)a[1]);return null;}});
  }
 }
 public static void main(String[] args){
  final Map<String,Variant> variants=new HashMap<String,Variant>();
  for(int i=24;i<46;i++){
   Variant base=new Variant(HeroCampaign.BASE[i]+"_Standard",HeroCampaign.BASE[i]);base.weapons.put("actual installed slot","actual installed weapon");base.mods.add("actual installed hullmod");base.groups.add(new WeaponGroupSpec(WeaponGroupType.LINKED));base.groups.get(0).addSlot("actual installed slot");base.vents=20;base.caps=5;if(i==26)base.wings.add("actual installed wing");variants.put(base.id,base);
   Variant other=new Variant(HeroCampaign.BASE[i]+"_pirate",HeroCampaign.BASE[i]+"_pirates");other.weapons.put("wrong slot","wrong weapon");variants.put(other.id,other);
   Variant dest=new Variant(HeroCampaign.HERO[i]+"_Standard",HeroCampaign.HERO[i]);dest.weapons.put("old slot","old weapon");variants.put(dest.id,dest);
  }
  Mock settings=new Mock(SettingsAPI.class);settings.put("getAllVariantIds",new ArrayList<String>(variants.keySet())).put("getVariant",new Call(){public Object run(Object[] a){return variants.get(a[0]).proxy;}});settings.put("getWeaponSpec",new Mock(WeaponSpecAPI.class).proxy);Global.setSettings((SettingsAPI)settings.proxy);
  Variant venture=variants.get("venture_Standard");
  final Mock legalMount=new Mock(WeaponSlotAPI.class);legalMount.put("weaponFits",true);
  Variant carrion=variants.get("lh_carrion_king_Standard");carrion.put("getSlot",new Call(){public Object run(Object[] a){return "WS 002".equals(a[0])?null:legalMount.proxy;}});
  Variant outdated=new Variant("venture_Outdated2","venture");outdated.weapons.put("WS 002","actual installed weapon");outdated.weapons.put("actual installed slot","actual installed weapon");variants.put(outdated.id,outdated);
  venture.put("isGoalVariant",true);
  settings.put("getAllVariantIds",new ArrayList<String>(variants.keySet()));
  FiveVariants.install();FiveVariants.install();
  for(int i=24;i<46;i++){Variant source=variants.get(HeroCampaign.BASE[i]+"_Standard"),dest=variants.get(HeroCampaign.HERO[i]+"_Standard");yes(dest.goal,"stock fitting remains selectable in refit after initialization");yes(dest.weapons.equals(source.weapons),"copies exact real base slots and weapons");yes(dest.mods.equals(source.mods),"copies installed loadout hullmods");yes(dest.vents==20&&dest.caps==5,"copies installed vents/capacitors");yes(dest.groups.size()==1&&dest.groups.get(0)!=source.groups.get(0),"weapon groups cloned without duplicates");yes(dest.wings.equals(source.wings),"carrier wing loadout preserved");yes(dest.tags.contains("always_recoverable"),"recovery tag retained");yes(dest.weapons.size()==1&&!dest.weapons.containsKey("wrong slot"),"never copies another hull's mount layout");}
  yes(!carrion.weapons.containsKey("WS 002"),"reported Venture slot mismatch chooses a compatible template");
  // If every template has an incompatible slot, preserve compatible guns without a startup exception.
  venture.weapons.put("WS 002","actual installed weapon");FiveVariants.install();
  yes(carrion.weapons.containsKey("actual installed slot")&&!carrion.weapons.containsKey("WS 002"),"partial fallback retains legal weapon and skips rejected slot");
  // No usable source must also leave startup running.
  carrion.put("getSlot",new Call(){public Object run(Object[] a){return null;}});FiveVariants.install();
  yes(carrion.goal,"no-template fallback remains selectable in refit");yes(carrion.weapons.containsKey("actual installed slot"),"no compatible template retains previous fitting without crashing");
  yes(FiveVariants.preference("eradicator_Outdated2")<FiveVariants.preference("eradicator_Support"),"outdated templates are deprioritized");
  System.out.println("PASS: "+checks+" installed-loadout copy assertions; repeat initialization is idempotent.");
 }
}
