package kete.fo;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import java.util.*;
/** One strongest active provider per specialisation, with stable tie-breaking. */
public final class FleetSupport {
 private FleetSupport(){}
 public static float strength(Plugin.Officer o){return Progression.factor(o.advancement)*(Trait.list(o).contains(Trait.MENTOR)?1.05f:1);}
 public static Map<Role,Plugin.Officer> leaders(){Map<Role,Plugin.Officer> leaders=new EnumMap<Role,Plugin.Officer>(Role.class);if(Plugin.state()==null)return leaders;for(FleetMemberAPI member:Plugin.members())for(Plugin.Officer o:Plugin.active(member)){if(o.role.carrierRole()&&member.getStats().getNumFighterBays().getModifiedValue()<=0)continue;Plugin.Officer old=leaders.get(o.role);if(old==null||strength(o)>strength(old)||(strength(o)==strength(old)&&o.person.getId().compareTo(old.person.getId())<0))leaders.put(o.role,o);}return leaders;}
 public static String key(Role role){return "kete_fo_fleet_"+role.name();}
 public static String signature(){String text="";for(Map.Entry<Role,Plugin.Officer> e:leaders().entrySet())text+=e.getKey()+":"+e.getValue().person.getId()+":"+strength(e.getValue())+";";return text;}
 public static String bonus(Plugin.Officer o){switch(o.role){case HELM:return "+1 maximum burn for active fleet ships (one shared bonus; does not stack)";case ENGINEERING:return "+"+format(strength(o))+"% campaign hull repair rate for active fleet ships";case DAMAGE_CONTROL:return "+"+format(strength(o))+"% hull strength for active fleet ships";case TACTICAL:return "+"+format(2*strength(o))+"% weapon turn rate for active fleet ships";default:return Progression.bonusAt(o,.2f*strength(o))+" — fleet support";}}
 public static String shortBonus(Plugin.Officer o){switch(o.role){case HELM:return "+1 maximum burn";case ENGINEERING:return "+"+format(strength(o))+"% hull repair rate";case DAMAGE_CONTROL:return "+"+format(strength(o))+"% hull strength";case TACTICAL:return "+"+format(2*strength(o))+"% weapon turn rate";default:return Progression.shortBonusAt(o,.2f*strength(o));}}
 public static String format(float v){return String.format(java.util.Locale.ROOT,"%.2f",v).replaceAll("0+$","").replaceAll("\\.$","");}
 public static String description(Plugin.Officer o){Plugin.Officer winner=leaders().get(o.role);String state=winner==o?"Providing":winner==null?"Inactive":("Covered by "+winner.person.getNameString());return "Fleet benefit: "+bonus(o)+". "+state+". Strongest active officer of this role wins; reserves do not contribute.";}
 public static void clear(MutableShipStatsAPI s){for(Role role:Role.recruitable())role.clearId(s,key(role));s.getMaxBurnLevel().unmodify(key(Role.HELM));s.getRepairRatePercentPerDay().unmodify(key(Role.ENGINEERING));s.getHullBonus().unmodify(key(Role.DAMAGE_CONTROL));s.getWeaponTurnRateBonus().unmodify(key(Role.TACTICAL));s.getBeamWeaponTurnRateBonus().unmodify(key(Role.TACTICAL));}
 public static void apply(MutableShipStatsAPI s,HullSize size){FleetMemberAPI member=s.getFleetMember();if(member==null||member.isMothballed()||Plugin.member(member.getId())==null)return;for(Map.Entry<Role,Plugin.Officer> e:leaders().entrySet()){Role role=e.getKey();Plugin.Officer officer=e.getValue();String id=key(role);float strength=strength(officer);
  if((role==Role.SCIENCE||role==Role.SALVAGE||role==Role.GROUND||role==Role.EW)&&!member.getId().equals(officer.ship))continue;
  switch(role){case HELM:s.getMaxBurnLevel().modifyFlat(id,1);break;case ENGINEERING:s.getRepairRatePercentPerDay().modifyPercent(id,strength);break;case DAMAGE_CONTROL:s.getHullBonus().modifyPercent(id,strength);break;case TACTICAL:s.getWeaponTurnRateBonus().modifyPercent(id,2*strength);s.getBeamWeaponTurnRateBonus().modifyPercent(id,2*strength);break;default:role.applyScaled(s,size,.2f*strength,id);break;}
 }}
 public static void fighters(ShipAPI fighter,ShipAPI carrier){if(carrier.getFleetMember()==null||Plugin.member(carrier.getFleetMember().getId())==null)return;for(Map.Entry<Role,Plugin.Officer> e:leaders().entrySet()){float value=strength(e.getValue());if(e.getKey()==Role.FLIGHT)Role.damage(fighter.getMutableStats(),key(Role.FLIGHT),value);if(e.getKey()==Role.HANGAR)fighter.getMutableStats().getHullBonus().modifyPercent(key(Role.HANGAR),value);if(e.getKey()==Role.SURGEON)fighter.getMutableStats().getDynamic().getStat(com.fs.starfarer.api.impl.campaign.ids.Stats.FIGHTER_CREW_LOSS_MULT).modifyMult(key(Role.SURGEON),1-.02f*value);}}
}
