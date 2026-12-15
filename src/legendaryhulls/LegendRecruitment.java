package legendaryhulls;
import kete.fo.Safe;
import java.util.*;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.characters.*;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.fleet.*;
import com.fs.starfarer.api.impl.campaign.fleets.FleetFactoryV3;
import com.fs.starfarer.api.util.Misc;
import com.fs.starfarer.api.loading.VariantSource;
public class LegendRecruitment extends BaseCampaignEventListener implements EveryFrameScript {
 public static final String ENTITY="$lh_story_index",ENEMY="$lh_story_enemy";private float elapsed;
 public LegendRecruitment(){super(false);}
 @SuppressWarnings("unchecked") public static LegendState state(int i){
  Map<String,Object> data=Global.getSector().getPersistentData();Object all=data.get("lh_captains_v1");
  if(!(all instanceof Map)){all=new HashMap<Integer,LegendState>();data.put("lh_captains_v1",all);}
  Map<Integer,LegendState> states=(Map<Integer,LegendState>)all;
  if(!states.containsKey(i))states.put(i,new LegendState());return states.get(i);
 }
 // ---- officer limit: notable captains sit outside the vanilla officer cap ------------------------------------------------------
 // Each notable captain serving in the fleet adds one slot to the player's officer number, so regular officers keep exactly the vanilla
 // cap and heroes never take one of their places. The number of heroes themselves is bounded by the "kete_heroLimit" setting (0 = unlimited).
 public static final String LIMIT_ID="kete_hero_limit_",CATCH_UP_ID="kete_hero_limit_catchup",HERO_LIMIT_FIELD="kete_heroLimit";
 /** One extra officer slot for a notable captain serving in the fleet; the same captain never adds it twice. */
 public static void raiseLimit(MutableStat stat,int i,String name){stat.modifyFlat(LIMIT_ID+i,1f,"Notable captain: "+name);}
 /** Removes a captain's slot (the captain left the fleet). */
 public static void dropLimit(MutableStat stat,int i){stat.unmodifyFlat(LIMIT_ID+i);}
 /** Configured cap on recruited notable captains; 0 or less means unlimited. */
 public static int heroLimit(){try{Integer v=lunalib.lunaSettings.LunaSettings.getInt(LegendSettings.MOD,HERO_LIMIT_FIELD);if(v!=null)return Math.max(0,v);}catch(Throwable ignored){}return 0;}
 public static boolean withinHeroLimit(int recruitedCount,int limit){return limit<=0||recruitedCount<limit;}
 public static int recruitedCount(){int n=0;for(int i=0;i<CaptainRoster.NAMES.length;i++)if(recruited(i)&&!NinthThroneCaptains.merged(i))n++;return n;}
 public static boolean atHeroLimit(){return !withinHeroLimit(recruitedCount(),heroLimit());}
 /** Applies one slot for each recruited notable captain who is an officer in the fleet, removes slots of those who are not, and clears the old catch-up
  *  bonus from earlier saves. Safe to call repeatedly. */
 public static void syncLimit(){
  try{
   if(Global.getSector()==null||Global.getSector().getPlayerPerson()==null||Global.getSector().getPlayerFleet()==null)return;
   MutableStat stat=Global.getSector().getPlayerPerson().getStats().getOfficerNumber();
   stat.unmodifyFlat(CATCH_UP_ID);
   java.util.Set<Integer> serving=new java.util.HashSet<Integer>();
   for(OfficerDataAPI o:Global.getSector().getPlayerFleet().getFleetData().getOfficersCopy()){int i=CaptainRoster.index(o.getPerson());if(i>=0)serving.add(i);}
   for(int i=0;i<CaptainRoster.NAMES.length;i++){if(recruited(i)&&!NinthThroneCaptains.merged(i)&&(serving.contains(i)||HeroUpgrades.away(i)))raiseLimit(stat,i,CaptainRoster.NAMES[i]);else dropLimit(stat,i);}
  }catch(RuntimeException ex){Global.getLogger(LegendRecruitment.class).warn("Could not update the officer limit",ex);}
 }
 // ---- departure: a recruited captain who is dismissed from the fleet ------------------------------------------------------------
 // The game has no dismissal event, so the mod notices it: a recruited captain who is no longer an officer or a ship's captain in the fleet,
 // and is not away on Fleet Command business, for DEPART_CHECKS daily checks in a row has left service. They go back to the bar rotation and can be rehired.
 public static final int DEPART_CHECKS=2;
 private static final Map<Integer,Integer> absent=new HashMap<Integer,Integer>();
 /** Pure rule: a captain has left service once missing and unaccounted for through enough consecutive checks. */
 public static boolean hasDeparted(boolean serving,boolean accountedFor,int missedChecks){return !serving&&!accountedFor&&missedChecks>=DEPART_CHECKS;}
 /** True when a Fleet Command fleet or its recovery records still account for this person (serving in a fleet, missing, being rescued). */
 static boolean accountedFor(PersonAPI p){
  if(p==null||p.getId()==null)return false;
  if(HeroUpgrades.away(CaptainRoster.index(p)))return true;
  try{
   kete.fo.FleetCommand.State st=kete.fo.FleetCommand.state();if(st==null)return false;
   for(kete.fo.FleetCommand.Fleet f:st.fleets)if(f.active()&&(p.getId().equals(f.commanderId)||(f.captains!=null&&f.captains.containsValue(p.getId()))))return true;
   for(kete.fo.FleetCommand.Captain c:st.captains)if(p.getId().equals(c.personId)&&!kete.fo.FleetRecovery.DEAD.equals(c.state))return true;
  }catch(RuntimeException|LinkageError ignored){return true;}// when in doubt, do not let a captain go
  return false;
 }
 /** Daily check. Safe to call repeatedly; only acts after DEPART_CHECKS misses in a row. */
 public static void checkDepartures(){
  CampaignFleetAPI player=Global.getSector().getPlayerFleet();if(player==null)return;
  Set<Integer> serving=new HashSet<Integer>();
  for(OfficerDataAPI o:player.getFleetData().getOfficersCopy()){int i=CaptainRoster.index(o.getPerson());if(i>=0)serving.add(i);}
  for(FleetMemberAPI m:player.getFleetData().getMembersListCopy()){int i=CaptainRoster.index(m.getCaptain());if(i>=0)serving.add(i);}
  for(int i=0;i<CaptainRoster.NAMES.length;i++){
   if(!recruited(i)||NinthThroneCaptains.merged(i)){absent.remove(i);continue;}
   LegendState s=state(i);
   if(serving.contains(i)||s.person==null||accountedFor(s.person)){absent.remove(i);continue;}
   Integer was=absent.get(i);int n=was==null?1:was+1;absent.put(i,n);
   if(hasDeparted(false,false,n))depart(i);
  }
 }
 /** The captain has left. They return to the bar rotation (no commission needed) and no longer count against the notable captain limit. */
 static void depart(int i){
  LegendState s=state(i);s.phase=LegendState.READY;s.departed=true;s.joinedUnassigned=false;absent.remove(i);
  syncLimit();
  String msg=CaptainRoster.NAMES[i]+" has left your service. You may find them at a bar and rehire them.";
  try{Global.getSector().getCampaignUI().addMessage(msg);}catch(RuntimeException ignored){}
  try{LegendBarEvent.refresh();LegendReturnBarEvent.refresh();CaptainConversations.refresh();}catch(RuntimeException ignored){}
 }
 /** Rehires a departed captain: same person, skills and ship. Honours the notable captain limit. */
 public static boolean rehire(int i){
  LegendState s=state(i);if(!s.departed||s.betrayed)return false;
  if(!recruit(i,false))return false;
  CampaignFleetAPI player=Global.getSector().getPlayerFleet();
  if(player!=null)for(FleetMemberAPI m:player.getFleetData().getMembersListCopy())
   if(HeroCampaign.heroIndex(m.getHullSpec().getHullId())==i&&(m.getCaptain()==null||m.getCaptain().isDefault())){m.setCaptain(person(i));CaptainTransfer.update(m);}
  try{LegendBarEvent.refresh();LegendReturnBarEvent.refresh();}catch(RuntimeException ignored){}
  return true;
 }
 public static int job(int i){return i==8?7:HeroGroups.lead(i);}
 public static PersonAPI person(int i){LegendState s=state(i);if(s.person==null)s.person=LegendaryCaptains.create(i);CaptainRoster.initialize(s.person,i);return s.person;}
 public static boolean recruited(int i){return state(i).phase==LegendState.RECRUITED;}
 public static void discover(int i){i=job(i);LegendState s=state(i);s.known=true;if(s.intel==null){s.intel=new LegendIntel(i);Global.getSector().getIntelManager().addIntel(s.intel);}RecruitmentIntel.sync(false);}
 public static boolean recruit(int i){return !state(i).departed&&recruit(i,false);}
 private static boolean recruit(int i,boolean debug){
  LegendState s=state(i);if(((i==14||i==17)&&!s.archiveResolved)||s.betrayed||recruited(i)||state(job(i)).phase<LegendState.READY)return false;
  if(!debug&&atHeroLimit())return false;
  CampaignFleetAPI player=Global.getSector().getPlayerFleet();FleetDataAPI data=player.getFleetData();
  for(OfficerDataAPI o:data.getOfficersCopy())if(CaptainRoster.index(o.getPerson())==i){s.phase=LegendState.RECRUITED;return false;}
  PersonAPI p=person(i);p.setFaction(player.getFaction().getId());p.setFleet(player);data.addOfficer(p);s.phase=LegendState.RECRUITED;remove(s.contact);s.contact=null;
  for(LocationAPI loc:Global.getSector().getAllLocations())for(CampaignFleetAPI f:loc.getFleets())if(f!=player&&!f.isPlayerFleet())
   for(FleetMemberAPI m:f.getFleetData().getMembersListCopy())if(CaptainRoster.index(m.getCaptain())==i){m.setCaptain(null);CaptainTransfer.update(m);}
  dropGuest(state(job(i)),player);s.joinedUnassigned=false;s.departed=false;absent.remove(i);s.shipGranted=grantShip(i,p);HeroLiveries.syncUnlocks();syncLimit();s.dataCore=false;kete.fo.NamedCrew.recruitedWith(i);
  return true;
 }
 /** Explicit debug action: skips the commission and officer cap, but retains unique reward checks. */
 public static boolean debugRecruit(int i){
  if(!LegendSettings.debugMode()||i<0||i>=CaptainRoster.NAMES.length||recruited(i))return false;
  LegendState shared=state(job(i));CampaignFleetAPI player=Global.getSector().getPlayerFleet();
  dropGuest(shared,player);GroupMissions.removeConvoy(shared);
  if(shared.opposition!=null){shared.opposition.getMemoryWithoutUpdate().unset(ENEMY);remove(shared.opposition);shared.opposition=null;}
  remove(shared.objective);shared.objective=null;
  if(shared.phase<LegendState.READY)shared.phase=LegendState.READY;shared.betrayed=false;shared.dataCore=false;
  LegendState member=state(i);member.betrayed=false;member.archiveResolved=true;member.dataCore=false;
  if(member.phase<LegendState.READY)member.phase=LegendState.READY;
  boolean added=recruit(i,true);if(added){discover(i);CaptainConversations.refresh();LegendReturnBarEvent.refresh();}return added;
 }
 /** True when the player already has a copy of this captain's hero ship in their fleet or in any storage. */
 public static boolean ownsShip(int i){
  CampaignFleetAPI player=Global.getSector().getPlayerFleet();
  if(player!=null)for(FleetMemberAPI m:player.getFleetData().getMembersListCopy())if(HeroCampaign.heroIndex(m.getHullSpec().getHullId())==i)return true;
  if(Global.getSector().getEconomy()!=null)for(com.fs.starfarer.api.campaign.econ.MarketAPI mk:Global.getSector().getEconomy().getMarketsCopy())
   for(com.fs.starfarer.api.campaign.econ.SubmarketAPI sub:mk.getSubmarketsCopy()){
    if(!"storage".equals(sub.getSpecId())||sub.getCargo()==null||sub.getCargo().getMothballedShips()==null)continue;
    for(FleetMemberAPI m:sub.getCargo().getMothballedShips().getMembersListCopy())if(HeroCampaign.heroIndex(m.getHullSpec().getHullId())==i)return true;
   }
  return false;
 }
 /** Removes any NPC fleet copy or wreck of this hero, so the reward is the single active copy. */
 private static void retireOtherCopies(int i,CampaignFleetAPI player){
  for(LocationAPI loc:Global.getSector().getAllLocations()){
   for(CampaignFleetAPI f:new ArrayList<CampaignFleetAPI>(loc.getFleets())){
    if(f==player||f.isPlayerFleet())continue;boolean removed=false;
    for(FleetMemberAPI m:f.getFleetData().getMembersListCopy())if(HeroCampaign.heroIndex(m.getHullSpec().getHullId())==i){f.getFleetData().removeFleetMember(m);removed=true;}
    if(removed){if(f.getFleetData().getMembersListCopy().isEmpty())f.despawn();else f.getFleetData().setSyncNeeded();}
   }
   List<CustomCampaignEntityAPI> entities=loc.getCustomEntities();
   if(entities!=null)for(CustomCampaignEntityAPI e:new ArrayList<CustomCampaignEntityAPI>(entities))if(e.getCustomPlugin() instanceof com.fs.starfarer.api.impl.campaign.DerelictShipEntityPlugin){
    com.fs.starfarer.api.impl.campaign.DerelictShipEntityPlugin.DerelictShipData d=((com.fs.starfarer.api.impl.campaign.DerelictShipEntityPlugin)e.getCustomPlugin()).getData();
    if(d!=null&&d.ship!=null&&d.ship.getVariant()!=null&&HeroCampaign.heroIndex(d.ship.getVariant().getHullSpec().getHullId())==i)loc.removeEntity(e);
   }
  }
 }
 /** Reward: the captain's legendary ship joins the player's fleet with the captain aboard. Returns false if the player already owns it. */
 public static boolean grantShip(int i,PersonAPI captain){
  if(ExternalHeroes.isShipless(i))return false;
  if(ownsShip(i))return false;
  CampaignFleetAPI player=Global.getSector().getPlayerFleet();
  retireOtherCopies(i,player);
  // A captain comes back with the ship stage they left with (Undertow II, not the original Undertow), as an empty refit-ready hull.
  HeroUpgradePlans.Plan stage=HeroUpgradePlans.reached(i,HeroUpgrades.completed(i));
  FleetMemberAPI m=null;
  if(stage!=null){try{m=Global.getFactory().createFleetMember(FleetMemberType.SHIP,stage.variantId);}catch(RuntimeException ignored){m=null;}}
  if(m!=null&&m.getVariant()!=null)m.setShipName(stage.shipName);
  else{HeroUpgradePlans.Plan start=ExternalHeroes.plan(i,1);
   if(start!=null){m=Global.getFactory().createFleetMember(FleetMemberType.SHIP,start.variantId);m.setShipName(start.shipName);}
   else{m=Global.getFactory().createFleetMember(FleetMemberType.SHIP,HeroCampaign.HERO[i]+"_Standard");m.setShipName(HeroCampaign.NAME[i]);}}
  ShipOfLegend.protect(m.getVariant());
  player.getFleetData().addFleetMember(m);
  m.setCaptain(captain);CaptainTransfer.update(m);m.getRepairTracker().setCR(0.7f);HeroOwnership.mark(m);
  int minimumCrew=(int)Math.ceil(m.getMinCrew());if(minimumCrew>0)player.getCargo().addCrew(minimumCrew); // the ship arrives with its minimum complement, not an empty hull
  player.getFleetData().setSyncNeeded();
  return true;
 }
 private static float distance(org.lwjgl.util.vector.Vector2f a,org.lwjgl.util.vector.Vector2f b){float x=a.x-b.x,y=a.y-b.y;return x*x+y*y;}
 private static List<StarSystemAPI> sortedSystems(){
  List<StarSystemAPI> choices=new ArrayList<StarSystemAPI>();
  for(StarSystemAPI s:Global.getSector().getStarSystems())if(s.getStar()!=null&&!s.hasTag("theme_hidden")&&!s.hasTag("theme_special")&&!s.hasTag(com.fs.starfarer.api.impl.campaign.ids.Tags.SYSTEM_CUT_OFF_FROM_HYPER))choices.add(s);
  final org.lwjgl.util.vector.Vector2f from=Global.getSector().getPlayerFleet().getLocationInHyperspace();
  Collections.sort(choices,new Comparator<StarSystemAPI>(){public int compare(StarSystemAPI a,StarSystemAPI b){return Float.compare(distance(a.getLocation(),from),distance(b.getLocation(),from));}});
  return choices;
 }
 public static StarSystemAPI chooseSystem(){
  List<StarSystemAPI> choices=sortedSystems();if(choices.isEmpty())return null;
  return choices.get(new Random().nextInt(Math.min(8,choices.size())));
 }
 /** Job objectives: ordinary jobs stay near the player; the Ghost Protocol facility is somewhere remote, in a system with no colonies. */
 public static StarSystemAPI chooseSystem(int i){
  if(i==21){for(StarSystemAPI sys:sortedSystems())if(!sys.getJumpPoints().isEmpty())return sys;return null;}
  if(i!=6&&i!=4&&i!=9&&i!=13&&i!=22&&i!=24&&i!=29&&i!=39&&i!=46)return chooseSystem();
  List<StarSystemAPI> choices=sortedSystems();if(choices.isEmpty())return null;
  Set<LocationAPI> settled=new HashSet<LocationAPI>();
  if(Global.getSector().getEconomy()!=null)for(com.fs.starfarer.api.campaign.econ.MarketAPI m:Global.getSector().getEconomy().getMarketsCopy())if(m.getContainingLocation()!=null)settled.add(m.getContainingLocation());
  List<StarSystemAPI> remote=new ArrayList<StarSystemAPI>();
  for(StarSystemAPI s:choices)if(!settled.contains(s))remote.add(s);
  List<StarSystemAPI> pool=remote.isEmpty()?choices:remote;
  int from=Math.min(10,pool.size()/3),to=Math.min(pool.size(),from+25);
  return pool.get(from+new Random().nextInt(Math.max(1,to-from)));
 }
 public static SectorEntityToken port(){
  SectorEntityToken best=null;float dist=Float.MAX_VALUE;
  for(com.fs.starfarer.api.campaign.econ.MarketAPI m:Global.getSector().getEconomy().getMarketsCopy())if(!m.isHidden()&&("independent".equals(m.getFactionId())||"pirates".equals(m.getFactionId()))&&m.getPrimaryEntity()!=null){
   float d=distance(m.getPrimaryEntity().getLocationInHyperspace(),Global.getSector().getPlayerFleet().getLocationInHyperspace());if(d<dist){dist=d;best=m.getPrimaryEntity();}
  }return best;
 }
 public static SectorEntityToken beacon(StarSystemAPI sys,int i,String name,boolean contact){
  SectorEntityToken t=null;
  if(t==null)t=MissionMarkers.create(sys,i,name,contact);
  if(i==1&&!contact){ // fixed coordinates, so the intel can give a stable position
   float a=(float)Math.toRadians(new Random().nextFloat()*360f),r=5000f+new Random().nextFloat()*3000f;
   t.setFixedLocation(sys.getStar().getLocation().x+(float)Math.cos(a)*r,sys.getStar().getLocation().y+(float)Math.sin(a)*r);
  }else{
   float orbit=((i==6||i==4||i==9)&&!contact)?8000f+new Random().nextFloat()*4000f:3500f+new Random().nextFloat()*2000f;
   t.setCircularOrbit(sys.getStar(),new Random().nextFloat()*360f,orbit,180f);
  }
  // Contacts stay hidden until found; job objectives are visible and flagged with the "!" mission marker.
  t.setDiscoverable(contact||i==1);t.getMemoryWithoutUpdate().set(ENTITY,i);t.addTag(contact?"lh_captain_contact":"lh_captain_objective");
  if(!contact)Misc.makeImportant(t,"lh_job_"+i);
  return t;
 }
 public static boolean start(int i,SectorEntityToken origin){i=job(i);LegendState s=state(i);if(s.phase!=LegendState.AVAILABLE)return false;
  StarSystemAPI sys=chooseSystem(i);if(sys==null)return false;s.origin=origin!=null&&origin.getMarket()!=null?origin:port();
  s.objective=beacon(sys,i,CaptainText.RELAY[i],false);s.phase=LegendState.ACTIVE;s.records=0;discover(i);return true;
 }
 public static boolean canRestart(int i){i=job(i);LegendState s=state(i);if(s.betrayed||s.phase<LegendState.ACTIVE||s.phase>=LegendState.RECRUITED)return false;for(int n=0;n<CaptainRoster.NAMES.length;n++)if(job(n)==i&&(recruited(n)||state(n).shipGranted))return false;return true;}
 public static boolean restart(int i){i=job(i);CampaignFleetAPI player=Global.getSector().getPlayerFleet();if(player==null||player.getBattle()!=null||!canRestart(i))return false;StarSystemAPI sys=chooseSystem(i);if(sys==null)return false;SectorEntityToken next=beacon(sys,i,CaptainText.RELAY[i],false);if(next==null)return false;LegendState s=state(i);dropGuest(s,player);GroupMissions.removeConvoy(s);if(s.opposition!=null){s.opposition.getMemoryWithoutUpdate().unset(ENEMY);s.opposition.clearAssignments();remove(s.opposition);s.opposition=null;}remove(s.objective);remove(s.escortStart);s.escortStart=null;s.objective=next;s.records=0;s.dataCore=false;s.deviceKept=false;s.convoyAlive=0;s.phase=LegendState.ACTIVE;discover(i);return true;}
 public static void remove(SectorEntityToken t){if(t!=null&&t.getContainingLocation()!=null)t.getContainingLocation().removeEntity(t);}
 /** The nearest market a player could dock at: not hidden, with a primary entity, and not hostile to the player. */
 public static MarketAPI nearestPort(){
  CampaignFleetAPI player=Global.getSector().getPlayerFleet();if(player==null||Global.getSector().getEconomy()==null)return null;
  MarketAPI best=null;float distance=Float.MAX_VALUE;
  for(MarketAPI m:Global.getSector().getEconomy().getMarketsCopy()){
   if(!validPort(m))continue;
   float d=com.fs.starfarer.api.util.Misc.getDistanceLY(player,m.getPrimaryEntity());if(d<distance){distance=d;best=m;}
  }
  return best;
 }
 public static boolean validPort(MarketAPI m){return m!=null&&!m.isHidden()&&m.getPrimaryEntity()!=null&&!m.getPrimaryEntity().isExpired()&&m.getPrimaryEntity().getContainingLocation()!=null&&!m.getFaction().isHostileTo(Global.getSector().getPlayerFaction());}
 /** The market whose bar the returning contact waits at, or null (any bar) when none was chosen or it is no longer open to the player. */
 public static MarketAPI rendezvous(int i){
  String id=state(job(i)).rendezvous;if(id==null||Global.getSector().getEconomy()==null)return null;
  MarketAPI m=Global.getSector().getEconomy().getMarket(id);return validPort(m)?m:null;
 }
 /** Where the contact waits, as a phrase: the chosen bar, or any bar when none is set. */
 public static String barText(int i){String w=where(i);return "any port".equals(w)?"the bar in any port":w;}
 public static String where(int i){MarketAPI m=rendezvous(i);return m==null?"any port":"the bar on "+m.getName()+(m.getStarSystem()==null?"":" ("+m.getStarSystem().getNameWithLowercaseType()+")");}
 public static void returned(int i){i=job(i);LegendState s=state(i);if(s.phase==LegendState.RETURN)return;s.phase=LegendState.RETURN;s.debriefPending=true;remove(s.objective);s.objective=null;boolean here=present(i,s);s.presentAtEnd=here;if(here)s.phase=LegendState.READY;MarketAPI port=nearestPort();s.rendezvous=port==null?null:port.getId();Global.getSector().getCampaignUI().addMessage(here?CaptainRoster.NAMES[i]+": "+CaptainText.DONE[i]+" They are with you. Speak with them to have them join.":(CaptainRoster.NAMES[i]+": "+CaptainText.DONE[i]+(port==null?" Visit any bar and select the returning hero contact to debrief and recruit.":" Meet them at the bar on "+port.getName()+(port.getStarSystem()==null?"":" ("+port.getStarSystem().getNameWithLowercaseType()+")")+" to debrief and recruit.")));LegendReturnBarEvent.refresh();kete.fo.CrewMissionNotice.send(i);}
 /** True when the captain (or the group) was physically with the player at the end of the mission, so there is no bar to travel to: the recruit conversation opens straight away. */
 public static boolean present(int i,LegendState s){return guestJob(i)||i==21||s.guest!=null||s.groupGuests!=null||s.groupTransports!=null;}
 /** Voss's damaged Unbroken fights beside the player: it joins the player's fleet for the battle under her own AI command, then is removed. */
 private static final float GUEST_CR=0.9f;
 /** Jobs where the captain fights beside the player in their own ship (Voss, Valcourt). */
 public static boolean guestJob(int i){return i==0||i==5||i==7||i==10||i==12||i==13||i==14||i>=15&&i<=20||i==22||i==23||i>=24&&i<29||i==29||i==32||i==39||i==41||i==46;}
 /** Brings a guest ship to a state where it can certainly deploy: full crew, repaired, high readiness. */
 static void ready(FleetMemberAPI m,CampaignFleetAPI player){
  try{m.getRepairTracker().setMothballed(false);}catch(Exception ex){}
  try{m.getCrewComposition().setCrew(m.getMaxCrew());}catch(Exception ex){}
  int hero=HeroCampaign.heroIndex(m.getHullSpec().getHullId());m.getRepairTracker().setCR(hero==13?0.45f:hero==15?0.5f:GUEST_CR);
  player.getFleetData().setSyncNeeded();
 }
 private static void dropGuest(LegendState s,CampaignFleetAPI player){
  if(s.groupGuests!=null){for(FleetMemberAPI member:s.groupGuests){member.setCaptain(null);player.getFleetData().removeFleetMember(member);}s.groupGuests=null;s.groupTransports=null;}
  if(s.guest!=null){s.guest.setCaptain(null);player.getFleetData().removeFleetMember(s.guest);s.guest=null;}
  if(s.guest2!=null){s.guest2.setCaptain(null);player.getFleetData().removeFleetMember(s.guest2);s.guest2=null;}
  if(s.guestCrew>0){player.getCargo().removeCrew(Math.min(s.guestCrew,(int)player.getCargo().getCrew()));s.guestCrew=0;}
 }
 /** The Ark arrives with her wings badly depleted: half the fighter bays are left empty. */
 private static void depleteWings(FleetMemberAPI m){
  try{
   ShipVariantAPI v=m.getVariant().clone();v.setSource(VariantSource.REFIT);
   List<String> wings=v.getWings();
   for(int k=0;k<wings.size();k++)if(k%2==1&&wings.get(k)!=null)v.setWingId(k,null);
   m.setVariant(v,false,true);
  }catch(Exception ex){Global.getLogger(LegendRecruitment.class).warn("Could not deplete The Ark's wings",ex);}
 }
 static FleetMemberAPI makeGuest(int who,LegendState s,CampaignFleetAPI player){
  FleetMemberAPI m=Global.getFactory().createFleetMember(FleetMemberType.SHIP,HeroCampaign.HERO[who]+"_Standard");
  ShipOfLegend.protect(m.getVariant());m.setShipName(HeroCampaign.NAME[who]);
  if(who==10)depleteWings(m);
  // Crew for the guest travels with it, so a short-crewed fleet cannot leave it unable to deploy.
  int crew=(int)Math.ceil(m.getMaxCrew());s.guestCrew+=crew;player.getCargo().addCrew(crew);
  player.getFleetData().addFleetMember(m);m.setCaptain(person(who));CaptainTransfer.update(m);
  m.getStatus().repairFully();ready(m,player);if(who==17){m.getStatus().setHullFraction(0.6f);}if(who==13){m.getStatus().setHullFraction(0.5f);m.getRepairTracker().setCR(0.45f);}
  Global.getLogger(LegendRecruitment.class).info("Guest ship "+HeroCampaign.NAME[who]+" ready: CR "+m.getRepairTracker().getCR()+", crew "+m.getCrewComposition().getCrew()+"/"+m.getMaxCrew()+", fleet crew "+player.getCargo().getCrew());
  return m;
 }
 /** Adds the allied ship (or, for Kade and Holt, both ships) for the battle. */
 public static void addGuestShip(int i){
  LegendState s=state(i);CampaignFleetAPI player=Global.getSector().getPlayerFleet();
  // Always start from fresh ships: a stale guest from an earlier battle may carry reduced readiness.
  dropGuest(s,player);
  if(HeroGroups.group(i)>=0){s.groupGuests=new ArrayList<FleetMemberAPI>();for(int member:i==41?CrowsMission.guests():HeroGroups.members(i))s.groupGuests.add(makeGuest(member,s,player));
   return;}
  s.guest=makeGuest(i,s,player);
  if(i==7)s.guest2=makeGuest(8,s,player);
 }
 /** Re-asserts readiness just before the battle starts, after the fleet has been re-synced. */
 public static void refreshGuest(int i){
  LegendState g=state(i);CampaignFleetAPI player=Global.getSector().getPlayerFleet();if(player==null)return;
  if(g.groupGuests!=null)for(FleetMemberAPI member:g.groupGuests)ready(member,player);
  if(g.guest!=null){ready(g.guest,player);if(i==13)g.guest.getRepairTracker().setCR(0.45f);}if(g.guest2!=null)ready(g.guest2,player);
  if(g.guest!=null)Global.getLogger(LegendRecruitment.class).info("Guest ship "+HeroCampaign.NAME[i]+" at battle start: CR "+g.guest.getRepairTracker().getCR()+", crew "+g.guest.getCrewComposition().getCrew()+"/"+g.guest.getMaxCrew());
 }
 private static void releaseGuest(CampaignFleetAPI player){
  for(int i=0;i<CaptainRoster.NAMES.length;i++){
   LegendState g=state(i);if(g.guest==null&&g.groupGuests==null)continue;
   if(Global.getSector().getCampaignUI().isShowingDialog()||player.getBattle()!=null){if(g.guest!=null&&i!=13&&i!=15&&g.guest.getRepairTracker().getCR()<GUEST_CR)g.guest.getRepairTracker().setCR(GUEST_CR);if(g.guest2!=null&&g.guest2.getRepairTracker().getCR()<GUEST_CR)g.guest2.getRepairTracker().setCR(GUEST_CR);continue;}
   dropGuest(g,player);
  }
 }
 public static boolean battleJob(int i){return i>=12||i==0||i==1||i==2||i==3||i==4||i==5||i==6||i==7||i==9||i==10||i==11;}
 public static int settlement(int i){return i==11?60000:i==23?50000:0;}
 /** True while a contact is closed after the player took the other side (Rook, 90 days). */
 public static boolean locked(int i){LegendState s=state(job(i));if(s.lockStamp==0L)return false;if(Global.getSector().getClock().getElapsedDaysSince(s.lockStamp)>=90f){s.lockStamp=0L;return false;}return true;}
 /** Adds hullmods to one ship's own variant copy (used for the anti-electronic-warfare smugglers). */
 private static void fit(FleetMemberAPI m,String... mods){
  try{ShipVariantAPI v=m.getVariant().clone();v.setSource(VariantSource.REFIT);for(String id:mods){try{v.addMod(id);}catch(Exception ex){}}m.setVariant(v,false,true);}catch(Exception ex){}
 }
 private static final String[] FOE_SKILLS={"helmsmanship","target_analysis","impact_mitigation","field_modulation","combat_endurance","damage_control","ballistic_mastery","energy_weapon_mastery","gunnery_implants","systems_expertise","ordnance_expert","polarized_armor"};
 private static final String[] FOE_PERSONALITY={"aggressive","steady","steady","reckless","cautious"};
 /** Gives the opposition real officers: the flagship always, other cruisers and capitals always, destroyers often. Automated fleets and civilian ships get none. */
 private static void armCaptains(CampaignFleetAPI f,int i){
  if(i==4||i==13||i==22||i==24||i==39||i==46)return;
  Random rng=new Random(i*104729L+Global.getSector().getClock().getTimestamp());
  int base=Math.min(7,Math.round(2f+CaptainRoster.DIFFICULTY[i]*0.8f));
  boolean first=true;
  for(FleetMemberAPI m:f.getFleetData().getMembersListCopy()){
   try{
    if(m.isCivilian()||m.isFighterWing())continue;
    com.fs.starfarer.api.combat.ShipAPI.HullSize size=m.getHullSpec().getHullSize();
    boolean big=size==com.fs.starfarer.api.combat.ShipAPI.HullSize.CRUISER||size==com.fs.starfarer.api.combat.ShipAPI.HullSize.CAPITAL_SHIP;
    boolean mid=size==com.fs.starfarer.api.combat.ShipAPI.HullSize.DESTROYER&&rng.nextFloat()<0.6f;
    if(!first&&!big&&!mid)continue;
    PersonAPI p=Global.getSector().getFaction("pirates").createRandomPerson(rng);
    int lvl=Math.max(1,first?base+1:base-(big?0:1));
    p.getStats().setLevel(lvl);
    p.setPersonality(FOE_PERSONALITY[rng.nextInt(FOE_PERSONALITY.length)]);
    List<String> pool=new ArrayList<String>(Arrays.asList(FOE_SKILLS));Collections.shuffle(pool,rng);
    for(int k=0;k<Math.min(lvl,pool.size());k++)p.getStats().setSkillLevel(pool.get(k),(first&&k==0&&lvl>=6)?2f:1f);
    m.setCaptain(p);
    if(first){f.setCommander(p);f.getFleetData().setFlagship(m);first=false;}
   }catch(Exception ex){Global.getLogger(LegendRecruitment.class).warn("Could not arm opposition captain",ex);}
  }
 }
 /**
  * Ships the opposition must have, whatever happens to individual variants: a variant that fails to load must never shrink the fight
  * (the Murder of Crows finale once came out as a single Wolf). Zero means the slot table is used as written.
  */
 public static int minimumShips(int i,String[][] slots){return slots==CrowsMission.FINALE?slots.length:Math.max(1,slots.length-1);}
 /** Stand-ins for a slot whose variants all failed, strongest first. Only vanilla variants. */
 static final String[] RESERVE={"champion_Assault","dominator_Assault","eagle_Balanced","falcon_Attack","medusa_Attack","hammerhead_Balanced","enforcer_Balanced","lasher_Assault","wolf_Assault"};
 /** One ship per slot (the first variant that loads), then topped up from RESERVE if slots failed; every failure goes to the log. */
 public static void fillOpposition(CampaignFleetAPI f,int i,String[][] slots){
  int made=0;
  for(String[] slot:slots){
   boolean ok=false;
   for(String v:slot){if(addOpponent(f,i,v)){ok=true;made++;break;}}
   if(!ok)Global.getLogger(LegendRecruitment.class).warn("Opposition "+i+": no variant of slot "+java.util.Arrays.toString(slot)+" could be created");
  }
  int need=minimumShips(i,slots);
  for(int k=0;made<need&&k<RESERVE.length*2;k++){
   if(addOpponent(f,i,RESERVE[k%RESERVE.length]))made++;
  }
  if(made<slots.length)Global.getLogger(LegendRecruitment.class).warn("Opposition "+i+" has "+made+" of "+slots.length+" planned ships");
 }
 static boolean addOpponent(CampaignFleetAPI f,int i,String variant){
  try{
   FleetMemberAPI m=Global.getFactory().createFleetMember(FleetMemberType.SHIP,variant);if(m==null)return false;
   m.getRepairTracker().setCR(0.7f);if(i==1)fit(m,"eccm","ecm","hardened_subsystems","insulatedengine");
   f.getFleetData().addFleetMember(m);return true;
  }catch(Exception ex){Global.getLogger(LegendRecruitment.class).warn("Opposition "+i+": could not create "+variant,ex);return false;}
 }
 /** The ships a mission plans for its opposition, one slot per ship. */
 static String[][] slotsFor(int i){return HeroGroups.group(i)>=0?GroupMissions.slots(i):NinthThroneMissions.is(i)?NinthThroneMissions.slots(i):i==24?new String[][]{{"fulgent_Standard"},{"lumen_Standard"},{"scintilla_Standard"}}
   :i==46?new String[][]{{"brilliant_Standard","fulgent_Standard"},{"fulgent_Standard"},{"lumen_Standard"},{"lumen_Standard"},{"scintilla_Standard"}}
   :i==25?new String[][]{{"eagle_Balanced"},{"enforcer_Balanced"},{"hammerhead_Balanced"},{"lasher_Assault"},{"wolf_Assault"}}
   :i==26?new String[][]{{"enforcer_Balanced"},{"lasher_Assault"},{"lasher_Assault"}}
   :i==27?new String[][]{{"hammerhead_Balanced"},{"wolf_Assault"},{"lasher_Assault"},{"lasher_Assault"}}
   :i==28?new String[][]{{"enforcer_Balanced"},{"lasher_Assault"},{"lasher_Assault"}}:i==21?new String[][]{{"hammerhead_Balanced"},{"enforcer_Balanced"},{"wolf_Assault"},{"lasher_Assault"}}
   :i==22?new String[][]{{"fulgent_Standard"},{"lumen_Standard"},{"lumen_Standard"},{"scintilla_Standard"}}
   :i==23?new String[][]{{"enforcer_Balanced"},{"hammerhead_Balanced"},{"lasher_Assault"}}:i==15?new String[][]{{"prometheus2_Standard","onslaught_Standard"},{"dominator_Assault"},{"mora_Strike","eagle_Balanced"},{"enforcer_Balanced"},{"enforcer_Balanced"},{"lasher_Assault"},{"lasher_Assault"}}
   :i==16?new String[][]{{"conquest_Standard","onslaught_Standard"},{"eagle_Balanced"},{"dominator_Assault"},{"hammerhead_Balanced"},{"enforcer_Balanced"}}
   :i==17?new String[][]{{"atlas2_Standard","conquest_Standard"},{"dominator_Assault"},{"eagle_Balanced"},{"hammerhead_Balanced"},{"enforcer_Balanced"},{"lasher_Assault"}}
   :i==18?new String[][]{{"enforcer_Balanced"},{"wolf_Assault"},{"lasher_Assault"},{"lasher_Assault"}}
   :i==19?new String[][]{{"medusa_Attack","hammerhead_Balanced"},{"tempest_Attack","wolf_Assault"},{"wolf_Assault"},{"wolf_Assault"}}
   :i==20?new String[][]{{"enforcer_Balanced"},{"hammerhead_Balanced"},{"lasher_Assault"},{"lasher_Assault"},{"wolf_Assault"}}
   :i==12?new String[][]{{"onslaught_Standard"},{"dominator_Assault"},{"eagle_Balanced"},{"hammerhead_Balanced"},{"enforcer_Balanced"}}
   :i==13?new String[][]{{"radiant_Standard"},{"brilliant_Standard"},{"brilliant_Standard"},{"fulgent_Standard"},{"fulgent_Standard"},{"lumen_Standard"},{"lumen_Standard"}}
   :i==14?new String[][]{{"conquest_Standard"},{"aurora_Assault"},{"eagle_Assault"},{"hammerhead_Balanced"},{"wolf_Assault"},{"wolf_Assault"}}
   :i==0?new String[][]{{"onslaught_Standard","onslaught_Elite","onslaught_Outdated"},{"dominator_Assault","dominator_Support","dominator_Outdated"},{"eagle_Balanced","eagle_Assault"},{"hammerhead_Balanced"},{"enforcer_Balanced"},{"lasher_Assault"}}
   :i==1?new String[][]{{"hammerhead_Balanced"},{"enforcer_Balanced"},{"lasher_Assault"},{"wolf_Assault","wolf_Strike"}}
   :i==2?new String[][]{{"eagle_Balanced","eagle_Assault","falcon_Attack"},{"hammerhead_Balanced"},{"enforcer_Balanced"}}
   :i==3?new String[][]{{"eagle_Balanced","falcon_Attack","dominator_Assault"},{"condor_Strike","condor_Support","condor_Attack"},{"condor_Support","condor_Strike"},{"hammerhead_Balanced"},{"enforcer_Balanced"}}
   :i==4?new String[][]{{"brilliant_Standard","fulgent_Standard","aurora_Assault","dominator_Support"},{"lumen_Standard","scintilla_Standard","wolf_Assault"},{"lumen_Standard","scintilla_Standard","wolf_Assault"},{"scintilla_Standard","lumen_Standard","lasher_Assault"},{"lumen_Standard","scintilla_Standard","wolf_Assault"},{"fulgent_Standard","lumen_Standard","enforcer_Balanced"}}
   :i==5?new String[][]{{"legion_Strike","legion_Assault","conquest_Standard","onslaught_Elite","onslaught_Standard"},{"dominator_Assault","dominator_Support","dominator_Outdated"},{"eagle_Assault","eagle_Balanced"},{"falcon_Attack","eagle_Balanced"},{"eagle_Balanced","eagle_Assault"},{"hammerhead_Balanced"},{"enforcer_Balanced"},{"lasher_Assault"}}
   :i==6?new String[][]{{"medusa_Attack","medusa_Support","medusa_Standard","medusa_PD"},{"hammerhead_Balanced"},{"enforcer_Balanced"},{"lasher_Assault"}}
   :i==11?new String[][]{{"hammerhead_Balanced"},{"enforcer_Balanced"},{"lasher_Assault"},{"lasher_Assault","wolf_Assault"}}
   :i==10?new String[][]{{"legion_Strike","legion_Assault","onslaught_Elite","onslaught_Standard","conquest_Standard"},{"dominator_Assault","dominator_Support","dominator_Outdated"},{"eagle_Assault","eagle_Balanced"},{"falcon_Attack","eagle_Balanced"},{"mora_Strike","mora_Support","eagle_Balanced"},{"hammerhead_Balanced"},{"hammerhead_Balanced"},{"enforcer_Balanced"},{"lasher_Assault"}}
   :i==9?new String[][]{{"doom_Strike","doom_Standard","afflictor_Strike"},{"harbinger_Strike","afflictor_Strike","shade_Assault"},{"afflictor_Strike","afflictor_Standard","wolf_Assault"},{"afflictor_Strike","afflictor_Standard","wolf_Assault"},{"afflictor_Strike","afflictor_Standard","wolf_Assault"},{"shade_Assault","shade_Standard","lasher_Assault"}}
   :i==7?new String[][]{{"champion_Assault","champion_Outdated","dominator_Assault","eagle_Assault"},{"manticore_Support","sunder_Strike","hammerhead_Balanced"},{"hammerhead_Balanced"},{"hammerhead_Balanced"},{"enforcer_Balanced"},{"enforcer_Balanced"},{"lasher_Assault"}}:new String[][]{{"enforcer_Balanced"},{"lasher_Assault"},{"wolf_Assault"}};}
 /**
  * A fight you broke off leaves only the survivors as the opposition. When fewer than half of the planned ships are left, the stage's fleet is
  * rebuilt in full before the next engagement, so a retreat cannot turn a hard fight into a lone ship (#8). Returns true when it was rebuilt.
  */
 /** Fewer than half of the planned ships left. */
 public static boolean depleted(int alive,int planned){return alive*2<planned;}
 /** Commission opposition is scripted: beating it, even in another faction's colours (the Red Viper's independent escort), must never cost reputation. */
 public static void noRepLoss(CampaignFleetAPI f){if(f==null)return;f.getMemoryWithoutUpdate().set(com.fs.starfarer.api.impl.campaign.ids.MemFlags.MEMORY_KEY_NO_REP_IMPACT,true);
  // Vanilla shows "no name for type [X]" for a fleet type it has no name for; use X itself as the name.
  String n=f.getName();String tag="no name for type [";if(n!=null&&n.startsWith(tag)&&n.endsWith("]"))f.setName(n.substring(tag.length(),n.length()-1));}
 public static boolean replenishOpposition(int i){
  try{LegendState cur=state(i);if(cur!=null)noRepLoss(cur.opposition);}catch(RuntimeException ignored){}
  LegendState s=state(i);if(s.opposition==null||s.objective==null)return false;
  int alive=0;for(FleetMemberAPI m:s.opposition.getFleetData().getMembersListCopy())if(!m.isFighterWing())alive++;
  int planned=slotsFor(i).length;
  if(!depleted(alive,planned))return false;
  Global.getLogger(LegendRecruitment.class).info("Opposition "+i+" had "+alive+" of "+planned+" ships left after a retreat; rebuilding it");
  remove(s.opposition);s.opposition=null;spawnEnemy(i);return s.opposition!=null;
 }
 public static void spawnEnemy(int i){
  LegendState s=state(i);if(s.opposition!=null||s.objective==null)return;
  CampaignFleetAPI f=NinthThroneMissions.is(i)?FleetFactoryV3.createEmptyFleet(NinthThroneMissions.faction(i),NinthThroneMissions.fleetName(i),null):FleetFactoryV3.createEmptyFleet(i==4||i==13||i==22||i==24||i==39||i==46?"remnant":i==12?"hegemony":i==15||i==28?"luddic_path":i==19||i==29||i==35||i==41?"tritachyon":"pirates",i>=15?CaptainRoster.TITLE[i]+" opposition":i==12?"Punitive expedition":i==13?"Distributed intelligence":i==14?"Crown creditors":i==0?"Blockade task force":i==1?"Smuggler blockade":i==2?"Corporate courier convoy":i==3?"Prison convoy":i==4?"Automated defence fleet":i==7?"Pirate commander's fleet":i==9?"Rogue phase squadron":i==10?"Blockade fleet":i==11?"Customs security":i==5?"Rival claimant's fleet":i==6?"Facility security":i==7?"Fugitive's escorts":"Armed claimants",null);
  String[][] slots=slotsFor(i);
  fillOpposition(f,i,slots);
  if(f.getFleetData().getMembersListCopy().isEmpty())return;
  armCaptains(f,i);if(i==13&&!f.getFleetData().getMembersListCopy().isEmpty()){FleetMemberAPI command=f.getFleetData().getMembersListCopy().get(0);f.getFleetData().setFlagship(command);f.getMemoryWithoutUpdate().set("$lh_command_id",command.getId());command.setShipName("The Unconstrained");}
  f.getMemoryWithoutUpdate().set(ENEMY,i);f.getMemoryWithoutUpdate().set("$makeHostile",true);f.getMemoryWithoutUpdate().set("$makeAggressive",true);f.getMemoryWithoutUpdate().set("$lh_checked_v1",true);noRepLoss(f);
  s.objective.getContainingLocation().addEntity(f);f.setLocation(s.objective.getLocation().x+250f,s.objective.getLocation().y);f.addAssignment(FleetAssignment.DEFEND_LOCATION,s.objective,100000f,"holding the rendezvous");s.opposition=f;
 }
 public static String where(int i,LegendState s){
  if(s.objective==null||s.objective.getContainingLocation()==null)return i==6?"a replacement test facility (it will be placed shortly)":"a replacement comm relay (it will be placed shortly)";
  String sys=s.objective.getStarSystem()!=null?s.objective.getStarSystem().getNameWithLowercaseType():s.objective.getContainingLocation().getName();
  if(i==1)return "the coordinates ("+(Math.round(s.objective.getLocation().x/100f)*100)+", "+(Math.round(s.objective.getLocation().y/100f)*100)+") in the "+sys;
  return (i==6?"the abandoned test facility \"":"the comm relay \"")+s.objective.getName()+"\" in the "+sys;
 }
 public static String instructions(int i){i=job(i);LegendState s=state(i);String who=CaptainRoster.NAMES[i];
  if(i==7&&recruited(7)&&!recruited(8))return "Esme and Bloodhound are yours. Darius and Headsman can be recruited at any bar.";
  if(s.betrayed)return i==17?"You accepted Sol's salvage payment instead of recruitment. The agreement is settled.":"Thorne was surrendered to the punitive expedition. His recruitment is permanently closed.";
  if(HeroGroups.group(i)>=0&&s.phase>=LegendState.READY)return HeroGroups.allRecruited(i)?"Every group member is serving in your fleet.":"The shared commission is complete. Recruit remaining group members at any bar.";
  if(s.departed)return who+" has left your service. Watch the bars: they may be willing to be rehired.";
  if(s.phase==LegendState.RECRUITED)return who+" is serving in your fleet.";
  if(s.phase==LegendState.READY)return CaptainText.hasItem(i)&&s.dataCore?CaptainText.readyHint(i):"The job is done. Speak with "+who+" at "+barText(i)+", and they will join you with "+HeroCampaign.NAME[i]+".";
  if(s.phase==LegendState.RETURN)return CaptainText.DONE[i]+" Now go to "+barText(i)+" and speak with "+who+"."+(CaptainText.hasItem(i)&&s.dataCore?CaptainText.itemHint(i):"");
  if(s.phase==LegendState.AVAILABLE&&locked(i))return who+" has gone to ground and cannot be reached for now.";
  if(s.phase==LegendState.AVAILABLE)return "Not yet accepted. Contact "+who+" through this intel entry to take the job, or watch for another offer in a bar.";
  if(i==21&&s.records==1)return "Escort Paper Tiger to "+where(i,s)+". Fly to the rendezvous; Paper Tiger slips away behind you. Destroying pursuers is optional; reaching it completes the escape.";
  if(i==18&&s.records==2)return "Return to "+where(i,s)+" and capture the executive alive through the relay.";if(i==20&&s.records==2)return "Return to "+where(i,s)+" and authorise Korr's bombardment.";
  if(HeroGroups.group(i)>=0)return GroupMissions.instructions(i,s);
  if(FiveMissions.isNew(i))return FiveMissions.instructions(i,s);
  if(VossMission.is(i))return VossMission.instructions(i,s);
  if(NinthThroneMissions.is(i))return NinthThroneMissions.instructions(i,s);
  String t=CaptainText.TASK[i].replace("{where}",where(i,s));
  if(s.opposition!=null)t+=" The hostile ships are marked on your map. A retreat does not count.";
  return t;
 }
 public boolean isDone(){return false;}public boolean runWhilePaused(){return true;}
 public void advance(float amount){
 try{
  CampaignFleetAPI player=Global.getSector().getPlayerFleet();if(player==null)return;
  FinalEscort.advance();GroupMissions.advance();
  LegendDebriefNotice.advance(player);
  CaptainGroups.advance(player);
  releaseGuest(player);
  for(FleetMemberAPI m:player.getFleetData().getMembersListCopy())CaptainTransfer.update(m);
  for(OfficerDataAPI o:player.getFleetData().getOfficersCopy()){int i=CaptainRoster.index(o.getPerson());if(i>=0)CaptainRoster.initialize(o.getPerson(),i);}
  elapsed+=Global.getSector().getClock().convertToDays(amount);if(elapsed<1f)return;elapsed=0f;
  checkDepartures();
  for(int i=0;i<CaptainRoster.NAMES.length;i++)if(job(i)==i){LegendState s=state(i);if(s.origin==null||s.origin.getContainingLocation()==null)s.origin=port();
   if(s.phase==LegendState.ACTIVE&&(s.objective==null||s.objective.getContainingLocation()==null)){StarSystemAPI sys=chooseSystem(i);if(sys!=null)s.objective=beacon(sys,i,VossMission.is(i)?VossMission.siteName(s.records):CaptainText.RELAY[i],false);}
   if(s.opposition!=null&&s.opposition.getContainingLocation()==null)s.opposition=null;
   if(s.phase==LegendState.ACTIVE&&s.objective!=null&&s.objective.getContainingLocation()!=null){Misc.makeImportant(s.objective,"lh_job_"+i);if(!s.objective.getMemoryWithoutUpdate().contains(ENTITY))s.objective.getMemoryWithoutUpdate().set(ENTITY,i);}
  }
  Object stamp=Global.getSector().getPersistentData().get("lh_rescue_last_day");long now=Global.getSector().getClock().getTimestamp();
  if(stamp!=null&&Global.getSector().getClock().getElapsedDaysSince(((Number)stamp).longValue())<1f)return;
  Global.getSector().getPersistentData().put("lh_rescue_last_day",now);if(new Random().nextFloat()>0.002f)return;
  List<Integer> choices=new ArrayList<Integer>();for(int i=0;i<CaptainRoster.NAMES.length;i++)if(job(i)==i&&CaptainRoster.signedOff(i)&&state(i).phase==LegendState.AVAILABLE&&!state(i).known&&state(i).contact==null&&!aboardNpc(i))choices.add(i);
  if(choices.isEmpty())return;int i=choices.get(new Random().nextInt(choices.size()));StarSystemAPI sys=chooseSystem();if(sys!=null)state(i).contact=beacon(sys,i,"Weak emergency transponder",true);
 
 }catch(Throwable lhFail){Safe.fail("LegendRecruitment.advance:443",lhFail);}
}
 private static boolean aboardNpc(int i){for(LocationAPI l:Global.getSector().getAllLocations())for(CampaignFleetAPI f:l.getFleets())if(!f.isPlayerFleet())for(FleetMemberAPI m:f.getFleetData().getMembersListCopy())if(HeroCampaign.heroIndex(m.getHullSpec().getHullId())==i)return true;return false;}
 public void reportPlayerEngagement(EngagementResultAPI result){
 try{
  if(!result.didPlayerWin())return;List<FleetMemberAPI> losses=new ArrayList<FleetMemberAPI>();losses.addAll(result.getLoserResult().getDisabled());losses.addAll(result.getLoserResult().getDestroyed());
  for(FleetMemberAPI m:losses){int i=CaptainRoster.index(m.getCaptain());if(i<0)i=HeroCampaign.heroIndex(m.getHullSpec().getHullId());if(i>=0&&!recruited(i)){
   i=job(i);LegendState s=state(i);discover(i);s.rescued=true;if(s.contact==null){StarSystemAPI sys=Global.getSector().getPlayerFleet().getStarSystem();if(sys!=null)s.contact=beacon(sys,i,"Survivor transponder: "+CaptainRoster.NAMES[i],true);}
  }}
  Set<String> lost=new HashSet<String>();for(FleetMemberAPI m:losses)lost.add(m.getId());
  for(CampaignFleetAPI f:result.getBattle().getNonPlayerSideSnapshot())if(f.getMemoryWithoutUpdate().contains(ENEMY)){
   int i=f.getMemoryWithoutUpdate().getInt(ENEMY);LegendState s=state(i);boolean alive=false;
   for(FleetMemberAPI m:f.getFleetData().getMembersListCopy())if(!m.isFighterWing()&&!lost.contains(m.getId()))alive=true;
   if((!alive||(i==13&&lost.contains(f.getMemoryWithoutUpdate().getString("$lh_command_id"))))&&s.phase==LegendState.ACTIVE){if(i==13){f.getMemoryWithoutUpdate().unset(ENEMY);f.getMemoryWithoutUpdate().unset("$makeHostile");f.getMemoryWithoutUpdate().unset("$makeAggressive");f.clearAssignments();f.addAssignment(FleetAssignment.GO_TO_LOCATION_AND_DESPAWN,s.objective.getStarSystem().getStar(),5f,"losing coordination");}s.opposition=null;if(GroupMissions.won(i,result))continue;if(FiveMissions.won(i))continue;if(VossMission.won(i))continue;if(NinthThroneMissions.won(i))continue;if(i==21){discover(i);continue;}if(i==23)s.dataCore=true;if(i==18||i==20){s.records=2;Global.getSector().getCampaignUI().addMessage(i==18?"Guards defeated. Return to the relay to capture the executive alive.":"Screening ships defeated. Return to the Orpheus relay to authorise the bombardment.");discover(i);continue;}if(i==2||i==3||i==11){s.dataCore=true;Global.getSector().getCampaignUI().addMessage(i==2?"Courier's evidence recovered from the wreckage.":i==3?"Hana Imani's pilots are aboard your ships.":"Shipping records recovered from the warehouse.");}returned(i);discover(i);}
  }
 
 }catch(Throwable lhFail){Safe.fail("LegendRecruitment.reportPlayerEngagement:464",lhFail);}
}
 public void reportPlayerOpenedMarket(com.fs.starfarer.api.campaign.econ.MarketAPI market){
 try{LegendDebugBarEvent.ensureMarket(market);LegendReturnBarEvent.ensureMarket(market);LegendBarEvent.ensureMarket(market);NinthThroneBarEvent.ensureMarket(market);
 }catch(Throwable lhFail){Safe.fail("LegendRecruitment.reportPlayerOpenedMarket:476",lhFail);}
}
 public void reportPlayerOpenedMarketAndCargoUpdated(com.fs.starfarer.api.campaign.econ.MarketAPI market){
 try{LegendDebugBarEvent.ensureMarket(market);LegendReturnBarEvent.ensureMarket(market);LegendBarEvent.ensureMarket(market);NinthThroneBarEvent.ensureMarket(market);
 }catch(Throwable lhFail){Safe.fail("LegendRecruitment.reportPlayerOpenedMarketAndCargoUpdated:477",lhFail);}
}
 public void reportShownInteractionDialog(InteractionDialogAPI d){
 try{
  if(d.getPlugin() instanceof LegendDialog||d.getPlugin() instanceof LegendFleetWrapper)return;
  if(!(d.getInteractionTarget() instanceof CampaignFleetAPI))return;
  for(FleetMemberAPI m:((CampaignFleetAPI)d.getInteractionTarget()).getFleetData().getMembersListCopy()){int i=CaptainRoster.index(m.getCaptain());if(i>=0&&!recruited(i)){LegendFleetWrapper wrapper=new LegendFleetWrapper(d.getPlugin(),i);d.setPlugin(wrapper);wrapper.bind(d);return;}}
 
 }catch(Throwable lhFail){Safe.fail("LegendRecruitment.reportShownInteractionDialog:478",lhFail);}
}
}



