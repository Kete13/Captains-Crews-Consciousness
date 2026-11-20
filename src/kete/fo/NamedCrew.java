package kete.fo;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.characters.*;
import com.fs.starfarer.api.characters.FullName.Gender;
import com.fs.starfarer.api.impl.campaign.intel.bar.PortsideBarData;
import legendaryhulls.*;
/** Stable identities share the original Command Crew roster, assignments and advancement. */
public final class NamedCrew {
 public static final String KEY="nc_named_crew_v1",TARGET="$nc_named_site";
 public static final String[] ID={"nadia_serrat","oren_tal","yara_sen","bram_holt","celia_voss"};
 public static final String[] NAME={"Nadia Serrat","Oren Tal","Yara Sen","Bram Holt","Celia Voss"};
 public static final String[] SKILL={"Walking the Decks","Borrowed Hands","Patient Listener","One More Burn","Nothing Wasted"};
 public static final String[] EFFECT={"After hull damage, disabled weapon and engine repair time is reduced by 15 percent for 10 seconds. Triggers at most once every 25 seconds.","On carriers, fighter replacement time is reduced by an additional 5 percent. On other ships, disabled weapons repair 5 percent faster.","The assigned ship has an additional 5 percent lower sensor profile and contributes 5 fewer heavy machinery to survey requirements, subject to vanilla minimums.","Once per battle below 30 percent hull, acceleration, deceleration and turn acceleration increase by 15 percent for 10 seconds.","The assigned ship uses an additional 3 percent fewer monthly supplies, or 5 percent fewer while mothballed."};
 public static final Role[] ROLE={Role.REPAIRS,Role.ENGINEERING,Role.SCIENCE,Role.CHIEF_ENGINEER,Role.QUARTERMASTER};
 public static final int[] CAPTAIN={41,39,-1,32,-1};
 public static final String[] BIO={"A Crows damage-control chief who keeps a personal list of every pressure door and every person behind it.","A roboticist who maintains the Drowned Choir's interface hardware and insists that maintenance drones are tools, never expendable people.","A patient field scientist who records uncertainty as carefully as discoveries. Her abandoned outpost still holds work worth saving.","A former military engineer who stayed with Harker's evacuation fleet. He distrusts speeches and trusts a completed repair.","A dry-witted quartermaster who diverted an employer's supplies to stranded civilian crews and kept the receipts."};
 public static class Memo {public int[] phase=new int[5];public boolean[] read=new boolean[5];public boolean[] initialPlacement=new boolean[5];public SectorEntityToken yaraSite;public CrewJournal journal;public NamedCrewMissionIntel yaraIntel;}
 public static Memo memo(){Object value=Global.getSector().getPersistentData().get(KEY);if(!(value instanceof Memo)){value=new Memo();Global.getSector().getPersistentData().put(KEY,value);}Memo memo=(Memo)value;if(memo.initialPlacement==null)memo.initialPlacement=new boolean[5];return memo;}
 public static int index(Plugin.Officer o){if(o==null||o.person==null)return -1;for(int i=0;i<ID.length;i++)if(("nc_"+ID[i]).equals(o.person.getId()))return i;return -1;}
 public static String portrait(int i){return "graphics/portraits/notablecrews/"+ID[i]+".png";}
 public static Plugin.Officer officer(int i){if(Plugin.state()!=null)for(Plugin.Officer o:Plugin.state().roster)if(index(o)==i)return o;return null;}
 public static Plugin.Officer create(int i){Plugin.Officer o=new Plugin.Officer();o.person=Global.getFactory().createPerson();o.person.setId("nc_"+ID[i]);String[] names=NAME[i].split(" ",2);o.person.setName(new FullName(names[0],names[1],i==1||i==3?Gender.MALE:Gender.FEMALE));o.person.setFaction("independent");o.person.setPortraitSprite(portrait(i));o.person.setPersonality("steady");o.person.getStats().setLevel(1);o.person.getStats().setSkillLevel("nc_sig_"+ID[i],1);o.role=ROLE[i];o.background="independent";o.story=BIO[i];o.source=CAPTAIN[i]>=0?"Recruited with "+CaptainRoster.NAMES[CAPTAIN[i]]:"Personal commission";return o;}
 public static boolean join(int i){if(Plugin.state()==null||i<0||i>=5||memo().phase[i]==2||officer(i)!=null)return false;Plugin.Officer officer=create(i);Plugin.state().roster.add(officer);CrewHistory.recruited(officer);memo().phase[i]=2;if(i==2)NamedCrewMissionIntel.completed();placeInitially(i,officer);Plugin.sync(true);com.fs.starfarer.api.fleet.FleetMemberAPI ship=Plugin.member(officer.ship);Global.getSector().getCampaignUI().addMessage(NAME[i]+" joined as a Command Crew member."+(ship==null?" Available in reserve through Intel > Command Crew.":" Assigned to "+ship.getShipName()+"."));return true;}
 /** One initial placement only. Never displaces another officer or reverses a player's transfer. */
 public static boolean placeInitially(int i,Plugin.Officer officer){if(officer==null||memo().initialPlacement[i])return false;memo().initialPlacement[i]=true;if(CAPTAIN[i]<0||officer.ship!=null)return false;com.fs.starfarer.api.fleet.FleetMemberAPI choice=null;for(com.fs.starfarer.api.fleet.FleetMemberAPI ship:Plugin.members())if(CaptainRoster.index(ship.getCaptain())==CAPTAIN[i]&&Plugin.validateAssignment(officer,ship)==null){if(choice==null||HeroCampaign.HERO[CAPTAIN[i]].equals(ship.getHullSpec().getHullId()))choice=ship;}if(choice==null)return false;officer.ship=choice.getId();Plugin.sync(true);return true;}
 public static void recruitedWith(int captain){if(Plugin.state()==null)return;for(int i=0;i<5;i++)if(CAPTAIN[i]==captain)join(i);}
 public static boolean available(int i,MarketAPI market){if(memo().phase[i]==2)return false;if(CAPTAIN[i]>=0)return LegendRecruitment.recruited(CAPTAIN[i]);if(i==2&&memo().phase[i]==1)return false;return market!=null&&Math.floorMod(market.getId().hashCode()+Plugin.month(),16)==0;}
 public static boolean hasOffers(MarketAPI market){if(!Plugin.marketAllowed(market))return false;for(int i=0;i<5;i++)if(available(i,market))return true;return false;}
 public static boolean storyReady(int i){Plugin.Officer o=officer(i);if(o==null)return false;if(memo().read[i])return true;if(CAPTAIN[i]<0)return true;com.fs.starfarer.api.fleet.FleetMemberAPI ship=Plugin.member(o.ship);return ship!=null&&Plugin.active(ship).contains(o)&&CaptainRoster.index(ship.getCaptain())==CAPTAIN[i];}
 public static boolean startYara(){Memo m=memo();if(m.phase[2]!=0){NamedCrewMissionIntel.ensure();return m.yaraSite!=null;}StarSystemAPI chosen=null;for(StarSystemAPI sys:Global.getSector().getStarSystems())if(!sys.hasTag("theme_core")&&sys.getCenter()!=null&&(chosen==null||sys.getId().compareTo(chosen.getId())<0))chosen=sys;if(chosen==null)return false;SectorEntityToken t=chosen.addCustomEntity(null,"Sen's Silent Outpost","station_research","independent");if(t==null)return false;t.setCircularOrbit(chosen.getCenter(),45,1600,120);t.setDiscoverable(false);t.getMemoryWithoutUpdate().set(TARGET,true);m.yaraSite=t;m.phase[2]=1;NamedCrewMissionIntel.ensure();return true;}
 public static boolean restartYara(){Memo m=memo();if(m.phase[2]!=1||officer(2)!=null)return false;SectorEntityToken old=m.yaraSite;m.phase[2]=0;if(!startYara()){m.phase[2]=1;m.yaraSite=old;return false;}if(old!=null){old.getMemoryWithoutUpdate().unset(TARGET);old.setExpired(true);}return true;}
 public static void install(){Memo m=memo();CrewHub.ensure();CrewHistory.migrate();for(int i=0;i<5;i++){placeInitially(i,officer(i));try{Global.getSettings().loadTexture(portrait(i));}catch(java.io.IOException e){throw new RuntimeException("Missing named Command Crew portrait: "+portrait(i),e);}}NamedCrewBar.install();NamedCrewMissionIntel.ensure();}
}


