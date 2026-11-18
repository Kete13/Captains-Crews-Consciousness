package kete.fo;
import java.util.*;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.listeners.FleetInflationListener;
import com.fs.starfarer.api.fleet.*;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.loading.VariantSource;
/** Captain-owned memory keeps NPC crews stable across repeat encounters and saves. */
public class NpcCrew extends BaseCampaignEventListener implements FleetInflationListener,EveryFrameScript {
 private static final Map<String,java.lang.ref.WeakReference<FleetMemberAPI>> originals=new LinkedHashMap<String,java.lang.ref.WeakReference<FleetMemberAPI>>();
 public static FleetMemberAPI member(String id){java.lang.ref.WeakReference<FleetMemberAPI> ref=originals.get(id);FleetMemberAPI real=ref==null?null:ref.get();return real!=null&&isNpc(real)?real:null;}
 static FleetMemberAPI original(FleetMemberAPI member){if(member==null)return null;if(isNpc(member))return member;java.lang.ref.WeakReference<FleetMemberAPI> ref=originals.get(member.getId());FleetMemberAPI real=ref==null?null:ref.get();return real!=null&&isNpc(real)?real:null;}
 public static final String KEY="$nc_first_officer_";private float elapsed;
 public NpcCrew(){super(false);}
 public static boolean high(String faction){return "pirates".equals(faction)||"independent".equals(faction)||"luddic_path".equals(faction);}
 public static boolean navy(String faction){return "hegemony".equals(faction)||"tritachyon".equals(faction)||"persean".equals(faction)||"sindrian_diktat".equals(faction)||"luddic_church".equals(faction)||"lions_guard".equals(faction);}
 public static float initialFactor(String faction,float roll){float u=Math.max(0,Math.min(1,roll));return .5f+2.5f*(high(faction)?(float)Math.sqrt(u):navy(faction)?u*u:u);}
 public static boolean selected(float roll){return roll<1f/3f;}
 /** Keep the one-third prevalence, then favour smaller crews: weights cap, cap-1, ... 1. */
 static int officerCount(int maximum,Random random){
  int cap=Math.max(0,Math.min(Department.values().length,maximum));
  if(cap==0||!selected(random.nextFloat()))return 0;
  int roll=random.nextInt(cap*(cap+1)/2);
  for(int count=1;count<=cap;count++){int weight=cap+1-count;if(roll<weight)return count;roll-=weight;}
  return cap;
 }
 static boolean roleAllowed(Role role,FleetMemberAPI member){return role!=null&&(!role.phaseRole()||member.getHullSpec().isPhase())&&(!role.carrierRole()||member.getStats().getNumFighterBays().getModifiedValue()>0);}

 public static boolean isNpc(FleetMemberAPI member){if(member==null||member.getFleetData()==null)return false;CampaignFleetAPI fleet=member.getFleetData().getFleet();return fleet!=null&&!fleet.isPlayerFleet()&&Global.getSector()!=null&&fleet!=Global.getSector().getPlayerFleet();}
 static List<Plugin.Officer> savedCrew(Object value){List<Plugin.Officer> crew=new ArrayList<Plugin.Officer>();if(value instanceof Plugin.Officer)crew.add((Plugin.Officer)value);else if(value instanceof List)for(Object item:(List<?>)value)if(item instanceof Plugin.Officer)crew.add((Plugin.Officer)item);return crew;}
 public static List<Plugin.Officer> active(FleetMemberAPI member){if(!Plugin.fleetReady()||member==null||Plugin.member(member.getId())!=null)return Collections.emptyList();member=original(member);if(member==null||!Plugin.captain(member)||member.isMothballed()||member.getCaptain().getMemoryWithoutUpdate()==null)return Collections.emptyList();List<Plugin.Officer> result=new ArrayList<Plugin.Officer>();Set<Department> roles=new HashSet<Department>();for(Plugin.Officer o:savedCrew(member.getCaptain().getMemoryWithoutUpdate().get(KEY+member.getId())))if(member.getId().equals(o.ship)&&o.role!=null&&roleAllowed(o.role,member)&&roles.add(Department.of(o.role))&&result.size()<Plugin.slots(member))result.add(o);return result;}
 private static void fillCrew(CampaignFleetAPI fleet,FleetMemberAPI member,List<Plugin.Officer> crew,int target,Random random){Set<Department> used=new HashSet<Department>();for(Plugin.Officer o:crew)used.add(Department.of(o.role));List<Role> choices=new ArrayList<Role>();for(Role role:Role.recruitable())if(roleAllowed(role,member)&&!used.contains(Department.of(role)))choices.add(role);while(crew.size()<target&&!choices.isEmpty()){Plugin.Officer officer=Plugin.generate(fleet.getFaction(),random,"NPC shipboard service");officer.role=Affinity.chooseRole(fleet.getFaction(),random,choices);Affinity.assign(officer,fleet.getFaction(),random);final Department department=Department.of(officer.role);for(Iterator<Role> it=choices.iterator();it.hasNext();)if(Department.of(it.next())==department)it.remove();officer.story=officer.role.background;officer.ship=member.getId();officer.advancement=random.nextFloat()<.25f?1:0;Familiarity.history(officer).put(Familiarity.captainKey(member.getCaptain()),Familiarity.daysFor(initialFactor(fleet.getFaction().getId(),random.nextFloat())));crew.add(officer);try{Global.getSettings().loadTexture(officer.person.getPortraitSprite());}catch(java.io.IOException ignored){}}}

 public static void decorate(CampaignFleetAPI fleet){decorate(fleet,false);}
 private static void ensureLink(FleetMemberAPI member){if(member.getVariant().hasHullMod(Plugin.MOD))return;ShipVariantAPI variant=member.getVariant().clone();variant.setSource(VariantSource.REFIT);variant.addPermaMod(Plugin.MOD);member.setVariant(variant,false,false);member.updateStats();}
 private static void decorate(CampaignFleetAPI fleet,boolean confirmedInflation){if(fleet==null||fleet.isPlayerFleet()||Global.getSector()==null||fleet==Global.getSector().getPlayerFleet()||(!confirmedInflation&&!fleet.isInflated()))return;for(FleetMemberAPI member:fleet.getFleetData().getMembersListCopy()){
  if(member.isFighterWing()||member.isStation()||!Plugin.captain(member)||member.getCaptain().getMemoryWithoutUpdate()==null)continue;
  originals.put(member.getId(),new java.lang.ref.WeakReference<FleetMemberAPI>(member));if(originals.size()>2048){Iterator<String> keys=originals.keySet().iterator();keys.next();keys.remove();}String key=KEY+member.getId();com.fs.starfarer.api.campaign.rules.MemoryAPI memory=member.getCaptain().getMemoryWithoutUpdate();Random random=new Random(Events.rollSeed(9135871L,fleet.getId()+":"+member.getId()+":"+Familiarity.captainKey(member.getCaptain())));
  if(memory.contains(key)){
   // Saved false/empty/partial/full decisions are final. Never top up or reroll on inflation/load.
   if(memory.get(key) instanceof Plugin.Officer)memory.set(key,savedCrew(memory.get(key)));
   if(!savedCrew(memory.get(key)).isEmpty())ensureLink(member);
   continue;
  }
  int target=officerCount(Plugin.slots(member),random);
  if(target==0){memory.set(key,Boolean.FALSE);continue;}
  List<Plugin.Officer> crew=new ArrayList<Plugin.Officer>();fillCrew(fleet,member,crew,target,random);memory.set(key,crew);if(!crew.isEmpty())ensureLink(member);
 }}
 public void reportFleetSpawned(CampaignFleetAPI fleet){decorate(fleet);}public void reportFleetInflated(CampaignFleetAPI fleet,FleetInflater inflater){decorate(fleet,true);}
 public boolean isDone(){return false;}public boolean runWhilePaused(){return false;}
 public void advance(float amount){// The engine reference may outlive combat (including simulator use).
   if(Global.getCurrentState()==GameState.COMBAT)return;elapsed+=amount;if(elapsed<2)return;float days=Global.getSector().getClock().convertToDays(elapsed);elapsed=0;if(Global.getSector().getCurrentLocation()!=null)for(CampaignFleetAPI fleet:Global.getSector().getCurrentLocation().getFleets()){decorate(fleet);if(fleet.isInflated()&&!fleet.isPlayerFleet())for(FleetMemberAPI member:fleet.getFleetData().getMembersListCopy())for(Plugin.Officer officer:active(member))Familiarity.addDays(officer,member.getCaptain(),days);}}
 public static void install(){SectorAPI sector=Global.getSector();sector.removeTransientScriptsOfClass(NpcCrew.class);for(CampaignEventListener old:new ArrayList<CampaignEventListener>(sector.getAllListeners()))if(old instanceof NpcCrew)sector.removeListener(old);sector.getListenerManager().removeListenerOfClass(NpcCrew.class);NpcCrew service=new NpcCrew();sector.addTransientListener(service);sector.getListenerManager().addListener(service,true);sector.addTransientScript(service);service.advance(2);}
}

