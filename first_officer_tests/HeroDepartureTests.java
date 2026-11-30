package kete.fo;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.OfficerDataAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import legendaryhulls.*;

/** A recruited notable captain who is dismissed leaves service, can be rehired at a bar, and stops counting against the limit. */
public class HeroDepartureTests extends CrewHubTests {
 static final int H=5;
 static List<OfficerDataAPI> officers=new ArrayList<OfficerDataAPI>();static List<FleetMemberAPI> members=new ArrayList<FleetMemberAPI>();static int messages;
 static PersonAPI person(final int index){
  return proxy(PersonAPI.class,(n,t,a)->{if(n.equals("hasTag"))return ((String)a[0]).equals(CaptainRoster.TAG+index);if(n.equals("getId"))return "hero"+index;if(n.equals("isDefault"))return false;return null;});
 }
 static OfficerDataAPI officer(PersonAPI p){return proxy(OfficerDataAPI.class,(n,t,a)->n.equals("getPerson")?p:null);}
 static void sector(){
  final com.fs.starfarer.api.campaign.SectorAPI original=Global.getSector();
  final FleetDataAPI data=proxy(FleetDataAPI.class,(n,t,a)->n.equals("getOfficersCopy")?new ArrayList<OfficerDataAPI>(officers):n.equals("getMembersListCopy")?new ArrayList<FleetMemberAPI>(members):null);
  final CampaignFleetAPI fleet=proxy(CampaignFleetAPI.class,(n,t,a)->n.equals("getFleetData")?data:null);
  final CampaignUIAPI ui=proxy(CampaignUIAPI.class,(n,t,a)->{if(n.equals("addMessage"))messages++;return null;});
  Global.setSector(proxy(SectorAPI.class,(n,t,a)->n.equals("getPlayerFleet")?fleet:n.equals("getCampaignUI")?ui:n.equals("getEconomy")?null:n.equals("getPlayerPerson")?null:DossierRecruitmentTests.invoke(original,n,t,a)));
 }
 static void recruitedHero(int i){LegendState s=LegendRecruitment.state(i);s.phase=LegendState.RECRUITED;s.person=person(i);}
 static void rule(){
  ok(!LegendRecruitment.hasDeparted(true,false,5)&&!LegendRecruitment.hasDeparted(false,true,5),"serving or accounted-for captains never depart");
  ok(!LegendRecruitment.hasDeparted(false,false,LegendRecruitment.DEPART_CHECKS-1)&&LegendRecruitment.hasDeparted(false,false,LegendRecruitment.DEPART_CHECKS),"a captain departs only after enough consecutive missed checks");
  ok(LegendRecruitment.DEPART_CHECKS>=2,"one missed check is never enough");
 }
 static void departure()throws Exception{
  persistent.remove("lh_captains_v1");officers.clear();members.clear();persistent.remove(FleetCommand.KEY);sector();
  recruitedHero(H);int count=LegendRecruitment.recruitedCount();
  officers.add(officer(LegendRecruitment.state(H).person));
  LegendRecruitment.checkDepartures();LegendRecruitment.checkDepartures();LegendRecruitment.checkDepartures();
  ok(LegendRecruitment.recruited(H)&&!LegendRecruitment.state(H).departed,"a serving captain is left alone");
  officers.clear();LegendRecruitment.checkDepartures();
  ok(LegendRecruitment.recruited(H)&&!LegendRecruitment.state(H).departed,"one missed check does nothing");
  officers.add(officer(LegendRecruitment.state(H).person));LegendRecruitment.checkDepartures();officers.clear();LegendRecruitment.checkDepartures();
  ok(!LegendRecruitment.state(H).departed,"coming back resets the count");
  messages=0;LegendRecruitment.checkDepartures();
  LegendState s=LegendRecruitment.state(H);
  ok(s.departed&&s.phase==LegendState.READY&&!LegendRecruitment.recruited(H)&&messages==1,"a captain who stays missing leaves service, and you are told once");
  ok(LegendRecruitment.recruitedCount()==count-1,"a departed captain no longer counts against the notable captain limit");
  ok(s.person!=null&&s.person.getId().equals("hero"+H),"the same person is kept, so skills and level come back with them");
  LegendRecruitment.checkDepartures();LegendRecruitment.checkDepartures();ok(messages==1,"it is not announced again");
  ok(!LegendRecruitment.recruit(H),"the ordinary recruitment path refuses a departed captain");
  // a hero who is only the captain of a ship in the fleet is still serving
  persistent.remove("lh_captains_v1");recruitedHero(H);PersonAPI p=LegendRecruitment.state(H).person;
  members.add(proxy(FleetMemberAPI.class,(n,t,a)->n.equals("getCaptain")?p:null));
  for(int i=0;i<4;i++)LegendRecruitment.checkDepartures();ok(!LegendRecruitment.state(H).departed,"a ship's captain counts as serving");members.clear();
<<<<<<< HEAD
  // A rehired captain gets the ship stage they left with.
  ok(HeroUpgradePlans.reached(20,1)==null&&HeroUpgradePlans.reached(20,0)==null,"stage 1 is the original hull");
  ok(HeroUpgradePlans.reached(20,2)!=null&&"lh_undertow_ii_Hull".equals(HeroUpgradePlans.reached(20,2).variantId)&&"Undertow II".equals(HeroUpgradePlans.reached(20,2).shipName),"Undertow stage 2 is Undertow II");
  ok(HeroUpgradePlans.reached(30,3)!=null&&"Redacted III".equals(HeroUpgradePlans.reached(30,3).shipName)&&HeroUpgradePlans.reached(20,3)==null&&HeroUpgradePlans.reached(999,2)==null,"a third stage is found where it exists, and nothing is invented where it does not");
  String grant=new String(Files.readAllBytes(Paths.get("src/legendaryhulls/LegendRecruitment.java")),"UTF-8");
  ok(grant.contains("HeroUpgradePlans.reached(i,HeroUpgrades.completed(i))")&&grant.contains("stage.variantId")&&grant.contains("stage.shipName"),"granting a hero ship uses the stage the captain reached, falling back to the original hull");
=======
  // A captain who left only because their ship was lost with a whole fleet is put back as missing.
  persistent.remove("lh_captains_v1");recruitedHero(H);LegendState rs=LegendRecruitment.state(H);rs.departed=true;rs.phase=LegendState.READY;
  ok(LegendRecruitment.reinstate("hero"+H)&&!rs.departed&&rs.phase==LegendState.RECRUITED,"a departed captain is put back as recruited");
  ok(!LegendRecruitment.reinstate("hero"+H),"one who has not left is left alone");
  rs.departed=true;rs.betrayed=true;ok(!LegendRecruitment.reinstate("hero"+H)&&rs.departed,"a captain who betrayed you is never put back");
  ok(!LegendRecruitment.reinstate("nobody")&&!LegendRecruitment.reinstate(null),"an unknown person changes nothing");
  persistent.remove("lh_captains_v1");recruitedHero(H);
>>>>>>> origin/main
  // away in a Fleet Command fleet, or being rescued: not departed
  FleetCommand.State st=FleetCommand.state();FleetCommand.Fleet f=new FleetCommand.Fleet();f.id="fc1";f.captains.put("ship1","hero"+H);st.fleets.add(f);
  for(int i=0;i<4;i++)LegendRecruitment.checkDepartures();ok(!LegendRecruitment.state(H).departed,"a captain serving in a Fleet Command fleet is not counted as gone");
  f.status=FleetCommand.DISBANDED;st.fleets.clear();
  FleetCommand.Captain c=new FleetCommand.Captain();c.personId="hero"+H;c.state=FleetRecovery.MISSING;st.captains.add(c);
  for(int i=0;i<4;i++)LegendRecruitment.checkDepartures();ok(!LegendRecruitment.state(H).departed,"a captain recorded as missing or being rescued is not counted as gone");
  c.state=FleetRecovery.DEAD;LegendRecruitment.checkDepartures();LegendRecruitment.checkDepartures();ok(LegendRecruitment.state(H).departed,"a captain who died is no longer accounted for");
 }
 static void bars()throws Exception{
  persistent.remove("lh_captains_v1");for(int i=0;i<CaptainRoster.NAMES.length;i++)LegendRecruitment.state(i).phase=LegendState.RECRUITED;
  LegendState s=LegendRecruitment.state(H);s.phase=LegendState.READY;
  ok(LegendReturnBarEvent.pending(H),"a captain whose job is done and is not yet recruited is met through the guaranteed contact");
  s.departed=true;ok(!LegendReturnBarEvent.pending(H),"a departed captain is not offered through the guaranteed contact");
  ok(LegendBarEvent.weight(H)==LegendBarEvent.REHIRE_WEIGHT&&LegendBarEvent.REHIRE_WEIGHT>1f,"departed captains are favoured in the bar rotation");
  // the rotation offers them: find a market whose seeded roll passes, with the departed captain the only possible offer
  final com.fs.starfarer.api.campaign.SectorAPI original=Global.getSector();
  final CampaignClockAPI clock=proxy(CampaignClockAPI.class,(n,t,a)->n.equals("getCycle")?207:n.equals("getMonth")?3:0);
  Global.setSector(proxy(SectorAPI.class,(n,t,a)->n.equals("getClock")?clock:n.equals("getEconomy")?null:DossierRecruitmentTests.invoke(original,n,t,a)));
  LegendBarEvent ev=new LegendBarEvent();Field idx=LegendBarEvent.class.getDeclaredField("index");idx.setAccessible(true);boolean shown=false;
  final Map<String,Object> mem=new HashMap<String,Object>();
  for(int k=0;k<5000&&!shown;k++){
   final String id="mk"+k;MemoryAPI memory=proxy(MemoryAPI.class,(n,t,a)->n.equals("get")?mem.get(a[0]):null);
   MarketAPI m=proxy(MarketAPI.class,(n,t,a)->n.equals("getId")?id:n.equals("isHidden")?false:n.equals("getMemoryWithoutUpdate")?memory:null);
   if(ev.shouldShowAtMarket(m)){shown=true;ok(((Integer)idx.get(ev))==H,"the offer is the departed captain");}
  }
  ok(shown,"a bar can offer a departed captain");
  Global.setSector(original);
  // a returning contact waits at the market chosen when the mission concluded, not at every bar
  persistent.remove("lh_captains_v1");LegendState wait=LegendRecruitment.state(H);wait.phase=LegendState.READY;wait.rendezvous="portA";
  final boolean[] hostile={false};final com.fs.starfarer.api.campaign.LocationAPI where=proxy(com.fs.starfarer.api.campaign.LocationAPI.class,(n,t,a)->null);
  final Map<String,MarketAPI> markets=new HashMap<String,MarketAPI>();
  for(final String id:new String[]{"portA","portB"}){
   final com.fs.starfarer.api.campaign.SectorEntityToken entity=proxy(com.fs.starfarer.api.campaign.SectorEntityToken.class,(n,t,a)->n.equals("isExpired")?false:n.equals("getContainingLocation")?where:null);
   final com.fs.starfarer.api.campaign.FactionAPI faction=proxy(com.fs.starfarer.api.campaign.FactionAPI.class,(n,t,a)->n.equals("isHostileTo")?(id.equals("portA")&&hostile[0]):null);
   markets.put(id,proxy(MarketAPI.class,(n,t,a)->n.equals("getId")?id:n.equals("isHidden")?false:n.equals("getPrimaryEntity")?entity:n.equals("getFaction")?faction:null));
  }
  final com.fs.starfarer.api.campaign.econ.EconomyAPI economy=proxy(com.fs.starfarer.api.campaign.econ.EconomyAPI.class,(n,t,a)->n.equals("getMarket")?markets.get(a[0]):null);
  Global.setSector(proxy(SectorAPI.class,(n,t,a)->n.equals("getEconomy")?economy:DossierRecruitmentTests.invoke(original,n,t,a)));
  ok(LegendReturnBarEvent.contacts(markets.get("portA")).contains(H),"the contact is at the chosen market's bar");
  ok(!LegendReturnBarEvent.contacts(markets.get("portB")).contains(H),"the contact is not at any other bar");
  hostile[0]=true;ok(LegendReturnBarEvent.contacts(markets.get("portB")).contains(H),"if the chosen market is no longer open the contact can be met at any bar");
  hostile[0]=false;wait.rendezvous=null;ok(LegendReturnBarEvent.contacts(markets.get("portB")).contains(H),"a mission concluded before this rule still shows at every bar");
  Global.setSector(original);
  // a group member who left does not keep the whole group's contact open
  int g=HeroGroups.group(29);int[] ms=HeroGroups.MEMBERS[g];persistent.remove("lh_captains_v1");
  for(int m:ms)LegendRecruitment.state(m).phase=LegendState.RECRUITED;
  ok(HeroGroups.allRecruited(ms[0]),"a fully recruited group is complete");
  LegendRecruitment.state(ms[1]).phase=LegendState.READY;ok(!HeroGroups.allRecruited(ms[0]),"an unrecruited member keeps the group open");
  LegendRecruitment.state(ms[1]).departed=true;ok(HeroGroups.allRecruited(ms[0]),"a member who left is handled by the bar rotation, not the group contact");
 }
 static void wiring()throws Exception{
  String rec=new String(Files.readAllBytes(Paths.get("src/legendaryhulls/LegendRecruitment.java")),"UTF-8"),bar=new String(Files.readAllBytes(Paths.get("src/legendaryhulls/LegendBarEvent.java")),"UTF-8");
  ok(rec.contains("elapsed=0f;\n  checkDepartures();"),"departures are checked daily from the recruitment script");
  ok(rec.contains("s.joinedUnassigned=false;s.departed=false;absent.remove(i);"),"recruiting clears the departed flag");
  ok(rec.contains("public static boolean recruit(int i){return !state(i).departed&&recruit(i,false);}"),"the ordinary path cannot recruit a departed captain");
  ok(rec.contains("if(!recruit(i,false))return false;")&&rec.contains("m.setCaptain(person(i))"),"rehiring uses the normal checks (including the limit) and gives the captain their ship back");
  ok(bar.contains("lh_rehire")&&bar.contains("LegendRecruitment.rehire(who)"),"the bar offers a rehire");
  ok(read("src/legendaryhulls/LegendDialog.java").contains("!LegendRecruitment.recruited(index)&&!s.departed"),"the intel dialog does not recruit a departed captain around the bar");
 }
 static String read(String p)throws Exception{return new String(Files.readAllBytes(Paths.get(p)),"UTF-8");}
 public static void main(String[] args){try{setup();rule();departure();bars();wiring();System.out.println("PASS: "+checks+" hero departure checks");}catch(Exception e){throw new RuntimeException(e);}}
}
