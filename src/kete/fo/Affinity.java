package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import java.util.*;
import org.json.*;
/** Persistent officer training; hull identity is independent of current fleet ownership. */
public final class Affinity {
 private Affinity(){}
 static final Map<String,Set<String>> hulls=new LinkedHashMap<String,Set<String>>(),prefixes=new LinkedHashMap<String,Set<String>>(),hullTags=new LinkedHashMap<String,Set<String>>();
 static final Set<String> conditionalFactions=new HashSet<String>();
 static final Map<String,String> labels=new LinkedHashMap<String,String>();
 static final Map<String,List<Role>> preferences=new LinkedHashMap<String,List<Role>>();
 public static float chance=.5f,bonus=.1f;
 static Set<String> expeditionHulls=new HashSet<String>();
 public static void load() throws Exception {configure(Global.getSettings().loadJSON("data/config/kete_senior_affinities.json","legendary_hero_hulls"));}
 public static void configure(JSONObject config) throws JSONException {
  hulls.clear();prefixes.clear();hullTags.clear();conditionalFactions.clear();labels.clear();preferences.clear();expeditionHulls=strings(config.optJSONArray("expeditionHulls"));chance=(float)config.optDouble("specialisationChance",.5);bonus=(float)config.optDouble("bonusFraction",.1);chance=Math.max(0,Math.min(1,chance));bonus=Math.max(0,Math.min(.25f,bonus));
  JSONObject factions=config.getJSONObject("factions");for(Iterator<?> it=factions.keys();it.hasNext();){String id=(String)it.next();JSONObject value=factions.getJSONObject(id);labels.put(id,value.getString("name"));if(value.optBoolean("requiresCampaignFaction",false))conditionalFactions.add(id);hullTags.put(id,strings(value.optJSONArray("hullTags")));hulls.put(id,strings(value.optJSONArray("hulls")));prefixes.put(id,strings(value.optJSONArray("prefixes")));List<Role> roles=new ArrayList<Role>();JSONArray names=value.optJSONArray("roles");if(names!=null)for(int i=0;i<names.length();i++){Role r=Role.valueOf(names.getString(i));if(r!=Role.PURSUIT)roles.add(r);}preferences.put(id,roles);}
 }
 static Set<String> strings(JSONArray array) throws JSONException {Set<String> result=new LinkedHashSet<String>();if(array!=null)for(int i=0;i<array.length();i++)result.add(array.getString(i));return result;}
 public static String normalise(String id){if("lions_guard".equals(id))return "sindrian_diktat";if(id==null||id.isEmpty()||"player".equals(id)||"neutral".equals(id)||"mercenary".equals(id))return "independent";return id;}
 public static boolean present(String id){if(!conditionalFactions.contains(id))return true;if(Global.getSector()==null||Global.getSector().getAllFactions()==null)return false;for(FactionAPI faction:Global.getSector().getAllFactions())if(id.equals(faction.getId()))return true;return false;}
 public static boolean supportsTraining(String id){return labels.containsKey(id)&&present(id)&&((hulls.containsKey(id)&&!hulls.get(id).isEmpty())||(prefixes.containsKey(id)&&!prefixes.get(id).isEmpty())||(hullTags.containsKey(id)&&!hullTags.get(id).isEmpty()));}
 public static Role chooseRole(FactionAPI faction,Random random){return chooseRole(faction,random,Role.recruitable());}
 /** Apply the existing faction weights only to roles allowed on this ship and in unused departments. */
 static Role chooseRole(FactionAPI faction,Random random,List<Role> eligible){
  Map<Department,Double> balance=RecruitBalance.current();
  if(!RecruitBalance.neutral(balance))return chooseBalanced(faction,random,eligible,balance);
  return chooseLegacy(faction,random,eligible);
 }
 /** The same faction preferences, with each department's weight scaled by how thin the player's crew is there. */
 static Role chooseBalanced(FactionAPI faction,Random random,List<Role> eligible,Map<Department,Double> balance){
  String id=normalise(faction==null?null:faction.getId());List<Role> preferred=preferences.get(id);boolean prefer=preferred!=null&&present(id);
  double[] weight=new double[eligible.size()];double total=0;
  for(int i=0;i<weight.length;i++){Role role=eligible.get(i);double w=1;if(prefer)for(Role p:preferred)if(p==role)w+=3;weight[i]=w*balance.get(Department.of(role));total+=weight[i];}
  double pick=random.nextDouble()*total;for(int i=0;i<weight.length;i++){pick-=weight[i];if(pick<0)return eligible.get(i);}
  return eligible.get(eligible.size()-1);
 }
 static Role chooseLegacy(FactionAPI faction,Random random,List<Role> eligible){List<Role> weighted=new ArrayList<Role>(eligible);String id=normalise(faction==null?null:faction.getId());List<Role> preferred=preferences.get(id);if(preferred!=null&&present(id))for(int i=0;i<3;i++)for(Role role:preferred)if(eligible.contains(role))weighted.add(role);return weighted.get(random.nextInt(weighted.size()));}
 public static void assign(Plugin.Officer o,FactionAPI faction,Random random){if(!o.originResolved){o.background=faction==null||faction.getId()==null?"independent":faction.getId();OfficerOrigin.prepare(o,faction);}o.affinity=null;if(random.nextFloat()>=chance)return;
  List<String> choices=new ArrayList<String>();String training=normalise(o.background);if(supportsTraining(training)&&!"independent".equals(training))choices.add("faction:"+training);
  if(o.role==Role.PROPULSION_ENGINEER||o.role==Role.HELM||o.role==Role.SIGNALS||o.role==Role.TACTICAL)choices.add("escort");
  if(o.role==Role.DAMAGE_CONTROL_CHIEF||o.role==Role.REACTOR_SPECIALIST||o.role==Role.DAMAGE_CONTROL||o.role==Role.ENGINEERING||o.role==Role.REPAIRS)choices.add("heavy");
  if(o.role==Role.SHIELD_TECHNICIAN||o.role==Role.PHASE_SYSTEMS||o.role==Role.HELM||o.role==Role.ENGINEERING||o.role==Role.SIGNALS||o.role==Role.FIRE_CONTROL||o.role==Role.EXECUTIVE||o.role==Role.GUNNERY||o.role==Role.REPAIRS)choices.add("phase");
  if(o.role.carrierRole())choices.add("carrier");
  if(o.role==Role.SCIENCE||o.role==Role.SALVAGE||o.role==Role.QUARTERMASTER||o.role==Role.JUMP||o.role==Role.CARGO)choices.add("expedition");
  if(!choices.isEmpty())o.affinity=choices.get(random.nextInt(choices.size()));
 }
 public static String label(Plugin.Officer o){if(o.affinity==null)return "Generalist";if(o.affinity.startsWith("faction:")){String id=o.affinity.substring(8);String label=labels.get(id);return (label==null?id:label)+"-trained";}return o.affinity.equals("escort")?"Escort specialist":o.affinity.equals("heavy")?"Heavy-ship specialist":o.affinity.equals("carrier")?"Carrier specialist":o.affinity.equals("expedition")?"Expedition specialist":o.affinity.equals("phase")?"Phase specialist":"Generalist";}
 public static boolean eventRecruit(Plugin.Officer o){return o.source!=null&&o.source.startsWith("Promoted after ");}
 public static String background(Plugin.Officer o){if(OfficerOrigin.needsResolution(o))OfficerOrigin.freeze(o);String frozen=OfficerOrigin.display(o);if(frozen!=null)return frozen;if(o.background==null||o.background.trim().isEmpty())return "";FactionAPI faction=Global.getSector()==null?null:Global.getSector().getFaction(o.background);if(faction!=null&&faction.getDisplayName()!=null&&!faction.getDisplayName().isEmpty())return faction.getDisplayName();String id=normalise(o.background);return labels.containsKey(id)?labels.get(id):o.background;}
 public static String backgroundLine(Plugin.Officer o){String name=background(o);return name.isEmpty()?"":"Background: "+name;}
 public static String trainingLine(Plugin.Officer o){return o.affinity==null||o.affinity.isEmpty()?"":label(o)+": +"+Math.round(bonus*100)+"% base bonus";}
 public static String condition(Plugin.Officer o){if(o.affinity==null)return "";if(o.affinity.startsWith("faction:")){String id=o.affinity.substring(8);return (labels.containsKey(id)?labels.get(id):id)+"-family hulls";}if(o.affinity.equals("escort"))return "frigates / destroyers";if(o.affinity.equals("heavy"))return "cruisers / capitals";if(o.affinity.equals("carrier"))return "ships with fighter bays";if(o.affinity.equals("phase"))return "phase ships";return "expedition / survey / salvage hulls";}
 public static String conditionLine(Plugin.Officer o){if(o.affinity==null||o.affinity.isEmpty())return "";FleetMemberAPI member=Plugin.member(o.ship);String status=member==null?"Unassigned":!matches(o,member)?"Inactive":Plugin.active(member).contains(o)?"ACTIVE":"Duties suspended";return "On: "+condition(o)+" | "+status;}
 public static String description(Plugin.Officer o){String prefix=backgroundLine(o);if(!prefix.isEmpty())prefix+=". ";if(o.affinity==null||o.affinity.isEmpty())return backgroundLine(o);float normal=Progression.factor(o.advancement);return prefix+trainingLine(o)+". "+conditionLine(o)+". Before captain familiarity. Normal: "+Progression.bonusAt(o,normal)+". Matching hull: "+Progression.bonusAt(o,normal+bonus)+". Training adds a fraction of the original role bonus, not extra percentage points. Game caps, rounding and diminishing returns still apply.";}

 static Set<String> owners(String hull){Set<String> result=new HashSet<String>();if(hull==null)return result;for(String faction:hulls.keySet()){if(present(faction)&&hulls.get(faction).contains(hull))result.add(faction);for(String prefix:prefixes.get(faction))if(present(faction)&&hull.startsWith(prefix))result.add(faction);}return result;}
 public static boolean matchesHull(String faction,ShipHullSpecAPI hull){Set<ShipHullSpecAPI> seen=Collections.newSetFromMap(new IdentityHashMap<ShipHullSpecAPI,Boolean>());while(hull!=null&&seen.size()<8&&seen.add(hull)){Set<String> exact=owners(hull.getHullId());if(!exact.isEmpty())return exact.contains(faction);ShipHullSpecAPI parent=hull.getDParentHull();if(parent!=null&&parent!=hull){hull=parent;continue;}Set<String> base=owners(hull.getBaseHullId());if(!base.isEmpty())return base.contains(faction);if(present(faction)&&hull.getTags()!=null&&hullTags.containsKey(faction))for(String tag:hullTags.get(faction))if(hull.getTags().contains(tag))return true;ShipHullSpecAPI original=hull.getBaseHull();if(original==hull)break;hull=original;}return false;}
 public static boolean matches(Plugin.Officer o,ShipHullSpecAPI hull,HullSize size,float bays){if(o.affinity==null)return false;if(o.affinity.startsWith("faction:"))return matchesHull(o.affinity.substring(8),hull);if("escort".equals(o.affinity))return size==HullSize.FRIGATE||size==HullSize.DESTROYER;if("heavy".equals(o.affinity))return size==HullSize.CRUISER||size==HullSize.CAPITAL_SHIP;if("phase".equals(o.affinity))return hull!=null&&hull.isPhase();if("carrier".equals(o.affinity))return bays>0;if("expedition".equals(o.affinity)&&hull!=null){java.util.Collection<String> mods=hull.getBuiltInMods();return expeditionHulls.contains(hull.getHullId())||expeditionHulls.contains(hull.getBaseHullId())||(mods!=null&&(mods.contains("surveying_equipment")||mods.contains("salvage_gantry")));}return false;}
 public static boolean matches(Plugin.Officer o,FleetMemberAPI member){return member!=null&&matches(o,member.getHullSpec(),member.getHullSpec().getHullSize(),member.getStats().getNumFighterBays().getModifiedValue());}
 public static float factor(Plugin.Officer o,FleetMemberAPI member){return Progression.factor(o.advancement)+(matches(o,member)?bonus:0);}
 public static float factor(Plugin.Officer o,MutableShipStatsAPI stats,HullSize size){ShipHullSpecAPI hull=stats.getVariant()==null?(stats.getFleetMember()==null?null:stats.getFleetMember().getHullSpec()):stats.getVariant().getHullSpec();return Progression.factor(o.advancement)+(matches(o,hull,size,stats.getNumFighterBays().getModifiedValue())?bonus:0);}
}

