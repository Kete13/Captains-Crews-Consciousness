package kete.fo;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import java.util.*;
/** Small positive personal traits; never reroll existing traits on loading. */
public enum Trait {
 PRECISE("Precise","+1% local weapon damage"),RESOURCEFUL("Resourceful","-1% local supply maintenance"),MENTOR("Mentor","+5% of this officer's fleet benefit"),EXPLORER("Inquisitive","+1 percentage point to rare officer-event chance"),DAMAGE_VETERAN("Damage Control Veteran","-5% local disabled-component repair time"),ESCAPE_ARTIST("Escape Artist","+2% local manoeuvrability");
 public final String title,benefit;Trait(String title,String benefit){this.title=title;this.benefit=benefit;}
 public static List<Trait> list(Plugin.Officer o){if(o.traits==null)o.traits=new ArrayList<Trait>();return o.traits;}
 public static String names(Plugin.Officer o){String text="";for(Trait t:list(o))text+=(text.isEmpty()?"":"; ")+t.title;return text.isEmpty()?"None":text;}
 public static String describe(Plugin.Officer o){String text="";for(Trait trait:list(o))text+=(text.isEmpty()?"":"; ")+trait.title+" ("+trait.benefit+")";return text.isEmpty()?"No personal traits":text;}
 static void onAdvance(Plugin.Officer o,Random random){if(list(o).size()>=2||random.nextFloat()>=Plugin.traitChance)return;List<Trait> choices=new ArrayList<Trait>(Arrays.asList(PRECISE,RESOURCEFUL,MENTOR,EXPLORER));choices.removeAll(list(o));if(!choices.isEmpty())grant(o,choices.get(random.nextInt(choices.size())));}
 static void grant(Plugin.Officer o,Trait trait){if(list(o).size()>=2||list(o).contains(trait)){EventDebug.message("Trait reward / "+o.person.getNameString()+": "+trait.title+" not granted; "+(list(o).contains(trait)?"already owned":"both trait slots occupied"));return;}list(o).add(trait);Global.getSector().getCampaignUI().addMessage("First officers: "+o.person.getNameString()+" gained "+trait.title+". "+trait.benefit);}
 public static void clear(MutableShipStatsAPI s){s.getBallisticWeaponDamageMult().unmodify("kete_fo_trait_precision");s.getEnergyWeaponDamageMult().unmodify("kete_fo_trait_precision");s.getMissileWeaponDamageMult().unmodify("kete_fo_trait_precision");s.getSuppliesPerMonth().unmodify("kete_fo_trait_resources");s.getCombatWeaponRepairTimeMult().unmodify("kete_fo_trait_repair");s.getCombatEngineRepairTimeMult().unmodify("kete_fo_trait_repair");s.getAcceleration().unmodify("kete_fo_trait_escape");s.getTurnAcceleration().unmodify("kete_fo_trait_escape");s.getMaxTurnRate().unmodify("kete_fo_trait_escape");}
 public static void apply(Plugin.Officer o,MutableShipStatsAPI s){for(Trait t:list(o))switch(t){case PRECISE:Role.damage(s,"kete_fo_trait_precision",1);break;case RESOURCEFUL:s.getSuppliesPerMonth().modifyMult("kete_fo_trait_resources",.99f);break;case DAMAGE_VETERAN:s.getCombatWeaponRepairTimeMult().modifyMult("kete_fo_trait_repair",.95f);s.getCombatEngineRepairTimeMult().modifyMult("kete_fo_trait_repair",.95f);break;case ESCAPE_ARTIST:s.getAcceleration().modifyPercent("kete_fo_trait_escape",2);s.getTurnAcceleration().modifyPercent("kete_fo_trait_escape",2);s.getMaxTurnRate().modifyPercent("kete_fo_trait_escape",2);break;default:break;}}
}

