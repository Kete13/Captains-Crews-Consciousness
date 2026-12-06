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
 /** Ordinary ships carry 2-4 specialists; flagships carry 4-6, within the configured cap. */
 static int officerCount(int maximum,Random random){return officerCount(maximum,false,random);}
 static int officerCount(int maximum,boolean flagship,Random random){
  int cap=Math.max(0,Math.min(Department.values().length,maximum));
  if(cap==0)return 0;
  return Math.min(cap,(flagship?4:2)+random.nextInt(3));
 }
 static boolean roleAllowed(Role role,FleetMemberAPI member){return role!=null&&(!role.phaseRole()||member.getHullSpec().isPhase())&&(!role.carrierRole()||member.getStats().getNumFighterBays().getModifiedValue()>0);}

 public static boolean isNpc(FleetMemberAPI member){if(member==null||member.getFleetData()==null)return false;CampaignFleetAPI fleet=member.getFleetData().getFleet();return fleet!=null&&!fleet.isPlayerFleet()&&Global.getSector()!=null&&fleet!=Global.getSector().getPlayerFleet();}
 static List<Plugin.Officer> savedCrew(Object value){List<Plugin.Officer> crew=new ArrayList<Plugin.Officer>();if(value instanceof Plugin.Officer)crew.add((Plugin.Officer)value);else if(value instanceof List)for(Object item:(List<?>)value)if(item instanceof Plugin.Officer)crew.add((Plugin.Officer)item);return crew;}
 public static List<Plugin.Officer> active(FleetMemberAPI member){if(!Plugin.fleetReady()||member==null||Plugin.member(member.getId())!=null)return Collections.emptyList();member=original(member);if(member==null||!Plugin.captain(member)||member.isMothballed()||member.getCaptain().getMemoryWithoutUpdate()==null)return Collections.emptyList();List<Plugin.Officer> result=new ArrayList<Plugin.Officer>();Set<Department> roles=new HashSet<Department>();for(Plugin.Officer o:savedCrew(member.getCaptain().getMemoryWithoutUpdate().get(KEY+member.getId())))if(member.getId().equals(o.ship)&&o.role!=null&&roleAllowed(o.role,member)&&roles.add(Department.of(o.role))&&result.size()<Plugin.slots(member))result.add(o);return result;}
 private static void fillCrew(CampaignFleetAPI fleet,FleetMemberAPI member,List<Plugin.Officer> crew,int target,Random random){Set<Department> used=new HashSet<Department>();for(Plugin.Officer o:crew)used.add(Department.of(o.role));List<Role> choices=new ArrayList<Role>();for(Role role:Role.recruitable())if(roleAllowed(role,member)&&!used.contains(Department.of(role)))choices.add(role);while(crew.size()<target&&!choices.isEmpty()){Plugin.Officer officer=Plugin.generate(fleet.getFaction(),random,"NPC shipboard service");officer.role=Affinity.chooseRole(fleet.getFaction(),random,choices);Affinity.assign(officer,fleet.getFaction(),random);final Department department=Department.of(officer.role);for(Iterator<Role> it=choices.iterator();it.hasNext();)if(Department.of(it.next())==department)it.remove();officer.story=officer.role.background;officer.ship=member.getId();officer.advancement=random.nextFloat()<.25f?1:0;Familiarity.history(officer).put(Familiarity.captainKey(member.getCaptain()),Familiarity.daysFor(initialFactor(fleet.getFaction().getId(),random.nextFloat())));crew.add(officer);try{Global.getSettings().loadTexture(officer.person.getPortraitSprite());}catch(java.io.IOException ignored){}}}

 public static void decorate(CampaignFleetAPI fleet){decorate(fleet,false);}
 private static void ensureLink(FleetMemberAPI member){if(member.getVariant().hasHullMod(Plugin.MOD))return;ShipVariantAPI variant=member.getVariant().clone();variant.setSource(VariantSource.REFIT);variant.addPermaMod(Plugin.MOD);member.setVariant(variant,false,false);member.updateStats();}
 private static void decorate(CampaignFleetAPI fleet,boolean confirmedInflation){if(fleet==null||fleet.isPlayerFleet()||Global.getSector()==null||fleet==Global.getSector().getPlayerFleet()||(!confirmedInflation&&!fleet.isInflated()))return;for(FleetMemberAPI member:fleet.getFleetData().getMembersListCopy()){
  if(FleetCommand.holds(member.getId()))continue;// the player's own ship away on Fleet Command keeps its own crew and subroutines
  if(AiSub.eligibleShip(member)&&member.getCaptain().getMemoryWithoutUpdate()!=null){if(!AiSub.subsFor(member).isEmpty())ensureLink(member);continue;}
  if(member.isFighterWing()||member.isStation()||!Plugin.captain(member)||member.getCaptain().getMemoryWithoutUpdate()==null)continue;
  originals.put(member.getId(),new java.lang.ref.WeakReference<FleetMemberAPI>(member));if(originals.size()>2048){Iterator<String> keys=originals.keySet().iterator();keys.next();keys.remove();}String key=KEY+member.getId();com.fs.starfarer.api.campaign.rules.MemoryAPI memory=member.getCaptain().getMemoryWithoutUpdate();Random random=new Random(Events.rollSeed(9135871L,fleet.getId()+":"+member.getId()+":"+Familiarity.captainKey(member.getCaptain())));
  String densityKey=key+"_density_v2";
  if(memory.contains(densityKey)){
   if(!savedCrew(memory.get(key)).isEmpty())ensureLink(member);
   continue;
  }
  // One-time upgrade: keep existing people and add missing specialists, never replace or remove them.
  List<Plugin.Officer> crew=savedCrew(memory.get(key));
  int target=officerCount(Plugin.slots(member),member==fleet.getFlagship(),random);
  fillCrew(fleet,member,crew,target,random);
  memory.set(key,crew);memory.set(densityKey,Boolean.TRUE);
  if(!crew.isEmpty())ensureLink(member);
 }}
 public void reportFleetSpawned(CampaignFleetAPI fleet){
 try{decorate(fleet);
 }catch(Throwable lhFail){Safe.fail("NpcCrew.reportFleetSpawned:53",lhFail);}
}public void reportFleetInflated(CampaignFleetAPI fleet,FleetInflater inflater){
 try{decorate(fleet,true);
 }catch(Throwable lhFail){Safe.fail("NpcCrew.reportFleetInflated:53",lhFail);}
}
 public boolean isDone(){return false;}public boolean runWhilePaused(){return false;}
 public void advance(float amount){
 try{// The engine reference may outlive combat (including simulator use).
   if(Global.getCurrentState()==GameState.COMBAT)return;elapsed+=amount;if(elapsed<2)return;float days=Global.getSector().getClock().convertToDays(elapsed);elapsed=0;if(Global.getSector().getCurrentLocation()!=null)for(CampaignFleetAPI fleet:Global.getSector().getCurrentLocation().getFleets()){decorate(fleet);if(fleet.isInflated()&&!fleet.isPlayerFleet())for(FleetMemberAPI member:fleet.getFleetData().getMembersListCopy())for(Plugin.Officer officer:active(member))Familiarity.addDays(officer,member.getCaptain(),days);}
 }catch(Throwable lhFail){Safe.fail("NpcCrew.advance:55",lhFail);}
}
 public static void install(){SectorAPI sector=Global.getSector();sector.removeTransientScriptsOfClass(NpcCrew.class);for(CampaignEventListener old:new ArrayList<CampaignEventListener>(sector.getAllListeners()))if(old instanceof NpcCrew)sector.removeListener(old);sector.getListenerManager().removeListenerOfClass(NpcCrew.class);NpcCrew service=new NpcCrew();sector.addTransientListener(service);sector.getListenerManager().addListener(service,true);sector.addTransientScript(service);service.advance(2);}
}

