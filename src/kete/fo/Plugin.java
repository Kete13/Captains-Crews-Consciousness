package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.*;
import com.fs.starfarer.api.characters.*;
import com.fs.starfarer.api.fleet.*;
import com.fs.starfarer.api.impl.campaign.intel.bar.events.BarEventManager;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import java.util.*;
import org.json.JSONObject;

public class Plugin extends BaseModPlugin {
 public static final String ID="kete_first_officer",KEY="kete_fo_state",MOD="kete_fo_link";
 public static final Set<Integer> groupArt=new HashSet<Integer>();
 public static float nonBattleRecruitmentChance=.015625f, nonBattleCooldownDays=7, traitChance=1f, officerEventChance=.04f, officerEventCooldownDays=15;
 public static float firstAdvancementChance=.125f, secondAdvancementChance=.03125f;
 public static boolean debugOfficerRecruitment=false;
 public static float salary=50, promotionChance=.0625f, captainSize=36, crewScale=.8f;
 // Keep original class names and fields so 0.1.0 saves can be migrated.
 public static class Officer { /** Set by another mod via CrewApi: no standard fleet benefit; that mod provides its own. Null for ordinary crew. */public String tag;public boolean originResolved,originPendingPlayer;public String recruitmentActivity,recruitmentTarget,recruitmentShip;public String originFactionId,originFactionName,originMarketId,originMarketName;public PersonAPI person; public String crewCaptain,crewCaptainName,crewPlacement,crewTransferWarning; public boolean crewAssociationKnown; public String skill; public int rank; public int advancement; public String ship; public Role role; public String source,story,background,affinity,biography,biographyRole;public List<Trait> traits=new ArrayList<Trait>(); public boolean announced; public Map<String,Float> serviceDays=new HashMap<String,Float>();public int familiarityModel; }
 public static class Pool {public List<Officer> people=new ArrayList<Officer>();public int month;}
 public static class State {
  public List<Officer> roster=new ArrayList<Officer>(),candidates=new ArrayList<Officer>();public int month=-1,version;
  public Map<String,Pool> pools=new LinkedHashMap<String,Pool>();public List<Officer> promotions=new ArrayList<Officer>();
  public Set<String> processedBattles=new LinkedHashSet<String>();public Map<String,List<String>> battleSurvivors=new LinkedHashMap<String,List<String>>();
  public Set<String> recruitmentEvents=new LinkedHashSet<String>();public long recruitmentSeed; public List<String> advancementHistory=new ArrayList<String>();
  public Set<String> damagedShips=new HashSet<String>(),escapeDangerShips=new HashSet<String>();
  public boolean nonBattleRecruitmentUsed,officerEventUsed;public long lastNonBattleRecruitment,lastOfficerEvent;public List<String> officerEvents=new ArrayList<String>();
  public Map<String,Float> repairProgress=new HashMap<String,Float>(),engineerCRBonus=new HashMap<String,Float>();public Map<String,String> repairEngineers=new HashMap<String,String>();public Map<String,Long> engineerCR=new HashMap<String,Long>();public long repairSequence;public boolean navigationEventUsed;public long navigationStarted;public String navigationOfficer;public float navigationReduction;
  public Set<String> pursuitShips=new HashSet<String>();
 }
 public static State state(){if(Global.getSector()==null)return null;Object s=Global.getSector().getPersistentData().get(KEY);return s instanceof State?(State)s:null;}
 public void onApplicationLoad() throws Exception {
  OfficerPortraits.reload();
  Affinity.load();
  JSONObject config=Global.getSettings().loadJSON("data/config/kete_bridge_crew.json","legendary_hero_hulls");
  RecruitmentSettings.configure(config.optJSONObject("recruitment"));try{ActivityRecruitment.configure(Global.getSettings().loadJSON("data/config/nc_recruitment_text.json","legendary_hero_hulls"));}catch(Exception missing){ActivityRecruitment.configure(null);}
  EventDebug.enabled=config.optBoolean("debugEvents",false);EventDebug.screen=config.optBoolean("debugEventMessages",false);debugOfficerRecruitment=config.optBoolean("debugOfficerRecruitment",false);
  firstAdvancementChance=(float)Math.max(0,Math.min(1,config.optDouble("firstAdvancementChance",.125)));secondAdvancementChance=(float)Math.max(0,Math.min(1,config.optDouble("secondAdvancementChance",.03125)));
  nonBattleRecruitmentChance=(float)Math.max(0,Math.min(1,config.optDouble("nonBattleRecruitmentChance",.015625)));nonBattleCooldownDays=(float)Math.max(0,config.optDouble("nonBattleRecruitmentCooldownDays",7));traitChance=(float)Math.max(0,Math.min(1,config.optDouble("traitChanceOnAdvancement",1)));officerEventChance=(float)Math.max(0,Math.min(1,config.optDouble("officerEventChance",.04)));officerEventCooldownDays=(float)Math.max(0,config.optDouble("officerEventCooldownDays",15));
  salary=(float)Math.max(0,config.optDouble("monthlySalary",50));promotionChance=(float)Math.max(0,Math.min(1,config.optDouble("promotionChance",.0625)));
  captainSize=(float)Math.max(20,Math.min(64,config.optDouble("captainPortraitSize",36)));crewScale=(float)Math.max(.5,Math.min(.95,config.optDouble("crewPortraitScale",.8)));
  groupArt.clear(); // Shared frames always use actual individual portraits.
 }
 public void onGameLoad(boolean newGame){
  OfficerPortraits.restrictRegularPools();
  if(state()==null)Global.getSector().getPersistentData().put(KEY,new State());State s=state();
  migrate(s);
  EventDebug.message("Event tracing enabled: salvage, discovery, survey, battle and completed-repair checks. Detailed output also goes to starsector.log.");
  CrewHistory.migrate();CrewHub.ensure();
  if(!Global.getSector().hasTransientScript(Sync.class))Global.getSector().addTransientScript(new Sync());
  Global.getSector().getListenerManager().removeListenerOfClass(Payroll.class);Global.getSector().getListenerManager().addListener(new Payroll(),true);
  for(CampaignEventListener listener:new ArrayList<CampaignEventListener>(Global.getSector().getAllListeners()))if(listener instanceof Events)Global.getSector().removeListener(listener);Events events=new Events();Global.getSector().addTransientListener(events);Global.getSector().getListenerManager().removeListenerOfClass(Events.class);Global.getSector().getListenerManager().addListener(events,true);
  BarEventManager b=BarEventManager.getInstance();if(b!=null&&!b.hasEventCreator(CrewBarCreator.class))b.addEventCreator(new CrewBarCreator());
  RecruitmentVisits.install();
  RefitButton.register();
  if(!Global.getSector().hasTransientScript(RefitCrewBox.class))Global.getSector().addTransientScript(new RefitCrewBox());
  if(!Global.getSector().hasTransientScript(FleetOfficerIndicators.class))Global.getSector().addTransientScript(new FleetOfficerIndicators());
  FleetCommand.reset();FleetCommand.onLoad();FleetCommandIntel.ensure();
  Sync.signatures.clear();Sync.talentSignatures.clear();sync(true);
 }
 public static void migrate(State s){
  if(s.escapeDangerShips==null)s.escapeDangerShips=new HashSet<String>();s.escapeDangerShips.clear();
  if(s.repairProgress==null)s.repairProgress=new HashMap<String,Float>();if(s.repairEngineers==null)s.repairEngineers=new HashMap<String,String>();if(s.engineerCR==null)s.engineerCR=new HashMap<String,Long>();if(s.engineerCRBonus==null)s.engineerCRBonus=new HashMap<String,Float>();
  if(s.damagedShips==null)s.damagedShips=new HashSet<String>();s.damagedShips.clear();
  if(s.officerEvents==null)s.officerEvents=new ArrayList<String>();
  if(s.advancementHistory==null)s.advancementHistory=new ArrayList<String>();
  if(s.recruitmentEvents==null)s.recruitmentEvents=new LinkedHashSet<String>();if(s.recruitmentSeed==0)s.recruitmentSeed=new Random().nextLong();
  if(s.roster==null)s.roster=new ArrayList<Officer>();for(Officer o:s.roster)o.advancement=Math.max(0,Math.min(2,o.advancement));if(s.candidates==null)s.candidates=new ArrayList<Officer>();
  if(s.pools==null)s.pools=new LinkedHashMap<String,Pool>();if(s.promotions==null)s.promotions=new ArrayList<Officer>();if(s.processedBattles==null)s.processedBattles=new LinkedHashSet<String>();if(s.battleSurvivors==null)s.battleSurvivors=new LinkedHashMap<String,List<String>>();s.pursuitShips=new HashSet<String>();
  if(s.version<2){for(Officer o:s.roster){o.role=legacyRole(o.skill);o.source="Transferred from Command Crew service";o.story=o.role.background;for(MutableCharacterStatsAPI.SkillLevelAPI skill:o.person.getStats().getSkillsCopy())o.person.getStats().setSkillLevel(skill.getSkill().getId(),0);o.person.getStats().setLevel(1);}s.candidates.clear();s.month=-1;s.version=2;}
  if(s.version<3){List<Officer> all=new ArrayList<Officer>(s.roster);all.addAll(s.candidates);all.addAll(s.promotions);for(Pool pool:s.pools.values())all.addAll(pool.people);for(Officer o:all){if(o.role==Role.PURSUIT)o.role=Role.HELM;if(o.role==null)o.role=Role.HELM;if(o.background==null)Affinity.assign(o,o.person.getFaction(),new Random(Events.rollSeed(s.recruitmentSeed,o.person.getId())));}
   Set<String> occupied=new HashSet<String>();int moved=0;for(Officer o:s.roster)if(o.ship!=null&&!occupied.add(o.ship+":"+o.role)){o.ship=null;moved++;}if(moved>0)Global.getSector().getCampaignUI().addMessage("Command Crew: "+moved+" duplicate specialist(s) moved to reserve after role consolidation.");s.version=3;}
  for(Officer o:s.roster)Trait.list(o);for(Officer o:s.promotions)Trait.list(o);
  // Update stored display prose only; save keys, officer identities and mechanics stay stable.
  List<Officer> displayRecords=new ArrayList<Officer>(s.roster);displayRecords.addAll(s.candidates);displayRecords.addAll(s.promotions);for(Pool pool:s.pools.values())displayRecords.addAll(pool.people);
  for(Officer o:displayRecords){o.source=commandCrewText(o.source);o.story=commandCrewText(o.story);OfficerOrigin.prepare(o,o.background==null?null:Global.getSector().getFaction(o.background));OfficerOrigin.freeze(o);}

  if(s.version<4){Map<String,Set<Role>> roles=new HashMap<String,Set<Role>>();int moved=0;for(Officer o:s.roster)if(o.ship!=null){Set<Role> used=roles.get(o.ship);if(used==null){used=new HashSet<Role>();roles.put(o.ship,used);}if(o.role==null||used.contains(o.role)||used.size()>=3){o.ship=null;moved++;}else used.add(o.role);}s.version=4;if(moved>0)Global.getSector().getCampaignUI().addMessage("Command Crew: excess or duplicate specialists moved to reserve; officers preserved.");}
  if(s.version<5){Map<String,Set<Department>> categories=new HashMap<String,Set<Department>>();int moved=0;for(Officer o:s.roster)if(o.ship!=null&&o.role!=null){Set<Department> used=categories.get(o.ship);if(used==null){used=new HashSet<Department>();categories.put(o.ship,used);}if(!used.add(Department.of(o.role))){o.ship=null;moved++;}}s.version=5;if(moved>0)Global.getSector().getCampaignUI().addMessage("Command Crew: "+moved+" officers sharing an occupied category moved to reserve; all officers retained.");}

 }
 public static String commandCrewText(String text){return text==null?null:text.replaceAll("(?i)first[ -]officers?", "Command Crew");}
 public static Role legacyRole(String skill){if(skill==null)return Role.HELM;if(skill.equals("helmsmanship"))return Role.HELM;if(skill.equals("combat_endurance"))return Role.STEWARD;if(skill.equals("point_defense"))return Role.TACTICAL;if(skill.equals("field_modulation")||skill.equals("systems_expertise"))return Role.ENGINEERING;if(skill.equals("impact_mitigation")||skill.equals("damage_control")||skill.equals("polarized_armor"))return Role.DAMAGE_CONTROL;if(skill.equals("ordnance_expert"))return Role.QUARTERMASTER;return Role.GUNNERY;}
 public static int month(){return Global.getSector().getClock().getCycle()*12+Global.getSector().getClock().getMonth();}
 public static boolean fleetReady(){return Global.getSector()!=null&&Global.getSector().getPlayerFleet()!=null&&Global.getSector().getPlayerFleet().getFleetData()!=null;}
 // Scoped to one synchronous refresh; never retained in saves or reused by a later tick.
 private static final class FleetSnapshot {
  final List<FleetMemberAPI> members;final Map<String,FleetMemberAPI> byId=new HashMap<String,FleetMemberAPI>();
  FleetSnapshot(){members=Global.getSector().getPlayerFleet().getFleetData().getMembersListCopy();for(FleetMemberAPI member:members)byId.put(member.getId(),member);}
 }
 private static final ThreadLocal<FleetSnapshot> refreshFleet=new ThreadLocal<FleetSnapshot>();
 public static List<FleetMemberAPI> members(){FleetSnapshot snapshot=refreshFleet.get();if(snapshot!=null)return snapshot.members;if(!fleetReady())return Collections.emptyList();return Global.getSector().getPlayerFleet().getFleetData().getMembersListCopy();}
 public static FleetMemberAPI member(String id){if(id==null)return null;FleetSnapshot snapshot=refreshFleet.get();if(snapshot!=null)return snapshot.byId.get(id);for(FleetMemberAPI m:members())if(id.equals(m.getId()))return m;return null;}
 public static boolean captain(FleetMemberAPI m){return m!=null&&m.getCaptain()!=null&&!m.getCaptain().isDefault()&&!m.getCaptain().isAICore()&&!com.fs.starfarer.api.util.Misc.isAutomated(m.getVariant());}
 public static int slots(FleetMemberAPI m){return m==null||m.isFighterWing()?0:Role.slots(m.getHullSpec().getHullSize());}
 /** True while this officer's ship is away in a Fleet Command fleet: the crew went with it and return with it. */
 public static boolean away(Officer o){return o!=null&&o.ship!=null&&member(o.ship)==null&&FleetCommand.holds(o.ship);}
 public static List<Officer> assigned(String ship){List<Officer> found=new ArrayList<Officer>();State s=state();if(s!=null&&ship!=null)for(Officer o:s.roster)if(ship.equals(o.ship))found.add(o);return found;}
 public static List<Officer> active(FleetMemberAPI m){if(!fleetReady()||state()==null||m==null)return Collections.emptyList();if(member(m.getId())==null&&!FleetCommand.holds(m.getId()))return NpcCrew.active(m);if(m.isMothballed()||!captain(m))return Collections.emptyList();List<Officer> list=assigned(m.getId());List<Officer> eligible=new ArrayList<Officer>();for(Officer o:list.subList(0,Math.min(slots(m),list.size())))if(o.role!=null&&(!o.role.phaseRole()||m.getHullSpec().isPhase()))eligible.add(o);return eligible;}
 public static boolean has(FleetMemberAPI m,Role r){for(Officer o:active(m))if(o.role==r)return true;return false;}
 public static String validateAssignment(Officer officer,FleetMemberAPI m){
  if(officer==null||!state().roster.contains(officer))return "Officer is no longer on your roster.";
  if(m==null||member(m.getId())==null)return "Ship is not in your active fleet.";
  if(!captain(m))return "Assign a captain.";
  if(m.isMothballed())return "Reactivate this ship before assigning Command Crew.";
  if(officer.role.carrierRole()&&m.getStats().getNumFighterBays().getModifiedValue()<=0)return "This role requires a ship with fighter bays.";
  if(officer.role.phaseRole()&&!m.getHullSpec().isPhase())return "This role requires a phase ship.";
  if(m.getId().equals(officer.ship))return "Already assigned to this ship.";
  List<Officer> crew=assigned(m.getId());for(Officer o:crew)if(Department.of(o.role)==Department.of(officer.role))return "This officer category (border colour) is already filled.";
  if(crew.size()>=slots(m))return "All "+slots(m)+" officer positions are filled. Unassign an officer first.";
  return null;
 }
 public static String assign(Officer o,FleetMemberAPI m){String error=validateAssignment(o,m);if(error!=null)return error;o.ship=m.getId();CaptainCrew.bind(o,m);sync(true);return null;}
 public static Officer generate(FactionAPI faction,Random random,String source){Officer o=new Officer();o.person=faction.createRandomPerson(random);if(faction.getId()!=null)o.person.setFaction(faction.getId());OfficerPortraits.select(o,faction,random);for(MutableCharacterStatsAPI.SkillLevelAPI skill:o.person.getStats().getSkillsCopy())o.person.getStats().setSkillLevel(skill.getSkill().getId(),0);o.person.getStats().setLevel(1);o.role=Affinity.chooseRole(faction,random);OfficerPortraits.applyPack(o,faction,random);Affinity.assign(o,faction,random);o.source=source.startsWith("market:")?"Port personnel office":source.startsWith("bar:")?"Bar encounter":source.startsWith("contact:")?"Military recommendation":source;o.story=o.role.background;OfficerOrigin.prepare(o,faction);OfficerOrigin.freeze(o);CrewHistory.created(o);return o;}
 public static int colonyCount(int roll){return roll<25?0:roll<75?1:2;}
 public static List<Officer> pool(String key,FactionAPI faction,int count){if(RecruitmentVisits.generic(key))return RecruitmentVisits.channelPool(key);State s=state();Pool p=s.pools.get(key);int month=month();if(p==null||p.month!=month||(key.startsWith("market:")&&p.people.size()>2)){p=new Pool();p.month=month;Random random=new Random(977L*month+key.hashCode());if(key.startsWith("market:"))count=colonyCount(random.nextInt(100));for(int i=0;i<count;i++)p.people.add(generate(faction,random,key));s.pools.put(key,p);}return p.people;}
 public static MarketAPI currentMarket(){InteractionDialogAPI d=Global.getSector().getCampaignUI().getCurrentInteractionDialog();return d==null||d.getInteractionTarget()==null?null:d.getInteractionTarget().getMarket();}
 public static boolean marketAllowed(MarketAPI m){return m!=null&&m.getSize()>=3&&!m.isHidden()&&!m.isPlanetConditionMarketOnly();}
 public static boolean military(PersonAPI p){if(p==null)return false;String post=p.getPostId();post=post==null?"":post.toLowerCase(Locale.ROOT);return p.hasTag(Tags.CONTACT_MILITARY)||post.contains("military")||post.equals("basecommander")||post.equals("stationcommander");}
 public static void recruit(Officer o,List<Officer> origin){if(o==null||origin==null||!origin.remove(o))return;if(!state().roster.contains(o)){state().roster.add(o);CrewHistory.recruited(o);}}
 public static void sync(boolean force){
  State s=state();if(s==null||Global.getSector().getPlayerFleet()==null)return;
  FleetSnapshot previous=refreshFleet.get();refreshFleet.set(new FleetSnapshot());try{
  CaptainCrew.reconcile();CrewHistory.observePlacements();
  String supportSignature=FleetSupport.signature()+DossierCrew.supportSignature();boolean supportPresent=!supportSignature.isEmpty();
  for(FleetMemberAPI m:members()){
   List<Officer> crew=assigned(m.getId());Set<Department> occupied=new HashSet<Department>();int n=0;for(Officer o:crew){if(o.role==null||occupied.contains(Department.of(o.role))||n>=slots(m)){o.ship=null;continue;}occupied.add(Department.of(o.role));n++;}
   boolean want=!assigned(m.getId()).isEmpty()||supportPresent||AiSub.count(m)>0,had=m.getVariant().hasHullMod(MOD);
   String signature=(m.getCaptain()==null?"":m.getCaptain().getId())+":"+m.isMothballed()+":"+m.getHullSpec().getHullSize()+":"+supportSignature+":ai="+AiSub.signature(m);String talentSignature="";for(Officer o:assigned(m.getId())){signature+=":"+o.person.getId()+":"+o.role+":"+o.advancement+":"+o.affinity+":"+Trait.list(o);talentSignature+=":"+Math.round(Familiarity.factor(o,m)*1000);}
   
   // Transient map avoids storing mutable UI/cache data in variants or save memory.
   if(want!=had){com.fs.starfarer.api.combat.ShipVariantAPI variant=m.getVariant().clone();variant.setSource(com.fs.starfarer.api.loading.VariantSource.REFIT);if(want)variant.addPermaMod(MOD);else variant.removePermaMod(MOD);m.setVariant(variant,false,false);}
   if(force||had!=want||!signature.equals(Sync.signatures.get(m.getId()))){DossierEffects.clear(m.getStats());NamedCrewEffects.clear(m.getStats());Role.clear(m.getStats());FleetSupport.clear(m.getStats());Trait.clear(m.getStats());AiSub.clear(m.getStats());m.updateStats();Sync.signatures.put(m.getId(),signature);}
   else if(!talentSignature.equals(Sync.talentSignatures.get(m.getId()))){
    // Only the local role multiplier changed; avoid rerunning every installed hullmod.
    Role.clear(m.getStats());for(Officer o:active(m))o.role.applyScaled(m.getStats(),m.getHullSpec().getHullSize(),Affinity.factor(o,m.getStats(),m.getHullSpec().getHullSize())*Familiarity.factor(o,m));
   }
   Sync.talentSignatures.put(m.getId(),talentSignature);
  }
  // Bound candidate caches without allowing repeated same-month rerolls.
  if(s.pools.size()>500){Iterator<Map.Entry<String,Pool>> i=s.pools.entrySet().iterator();while(i.hasNext()){Map.Entry<String,Pool> entry=i.next();if(!RecruitmentVisits.generic(entry.getKey())&&entry.getValue().month!=month())i.remove();}}
  }finally{if(previous==null)refreshFleet.remove();else refreshFleet.set(previous);}
 }
 public static class Sync implements EveryFrameScript {
  static final Map<String,String> signatures=new HashMap<String,String>(),talentSignatures=new HashMap<String,String>();float elapsed;int pausedFrames;
  public boolean isDone(){return false;}public boolean runWhilePaused(){return true;}
  public void advance(float amount){
 try{// The engine reference may outlive combat (including simulator use).
   if(Global.getCurrentState()==GameState.COMBAT)return;
   if(Global.getSector().isPaused()||amount<=0){
    // Core screens deliver zero campaign time. Observe placement without touching
    // variants: Refit owns an uncommitted edited variant until the screen closes.
    if(pausedFrames++%10==0){CaptainCrew.reconcile();AiSub.reconcile(false);AiSub.syncAutomationPoints();AiPersonality.reconcile(false);}
    return;
   }
   pausedFrames=0;elapsed+=amount;if(elapsed<.5f)return;final float dt=elapsed;elapsed=0;// reset first: a failing step must not make every later frame retry it with a growing delta
   Safe.run("Familiarity.advance",()->Familiarity.advance(dt));Safe.run("AiSub.advance",()->AiSub.advance(dt));Safe.run("AiSub.syncAutomationPoints",()->AiSub.syncAutomationPoints());Safe.run("FleetCommand.advance",()->FleetCommand.advance(dt));Safe.run("AiPersonality.advance",()->AiPersonality.advance(dt));Safe.run("AiPersonality.reconcile",()->AiPersonality.reconcile());
   Safe.run("debug setting",()->{debugOfficerRecruitment=legendaryhulls.LegendSettings.debugMode();});Safe.run("sync",()->sync(false));Safe.run("FleetSupport.applyFleet",()->FleetSupport.applyFleet());Safe.run("OfficerEvents.maintain",()->OfficerEvents.maintain());State s=state();if(s==null)return;
   if(Global.getSector().getCampaignUI().getCurrentInteractionDialog()!=null||Global.getSector().getCampaignUI().isShowingDialog()||Global.getSector().getCampaignUI().isShowingMenu())return;
   for(Officer o:s.promotions)if(!o.announced){o.announced=true;Global.getSector().getCampaignUI().showInteractionDialog(new PromotionDialog(o),Global.getSector().getPlayerFleet());return;}
   AiSub.Record offer=AiSub.pendingOffer();if(offer!=null){offer.offered=true;Global.getSector().getCampaignUI().showInteractionDialog(new AiOfferDialog(offer.ship),Global.getSector().getPlayerFleet());}
   else{FleetMemberAPI emerging=AiPersonality.pendingOffer();if(emerging!=null){AiPersonality.markOffered(emerging);Global.getSector().getCampaignUI().showInteractionDialog(new AiPersonalityDialog(emerging.getId()),Global.getSector().getPlayerFleet());}}
  
 }catch(Throwable lhFail){Safe.fail("Plugin.advance:148",lhFail);}
}
 }
}



