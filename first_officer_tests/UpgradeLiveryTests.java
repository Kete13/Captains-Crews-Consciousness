package legendaryhulls;

import java.util.*;
import org.lwjgl.util.vector.Vector2f;
import org.magiclib.paintjobs.MagicPaintjobManager;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.econ.*;
import com.fs.starfarer.api.fleet.FleetMemberAPI;

/** Uses the same public MagicLib method signatures verified against the real jar. */
public class UpgradeLiveryTests {
 static int checks;
 static void check(boolean value,String text){checks++;if(!value)throw new AssertionError(text);}
 static String id(int captain,int completed){return HeroLiveries.upgradePaintjobId(HeroUpgradePlans.next(captain,completed));}
 public static void main(String[] args){
  HeroUpgradeMissionTests.World world=new HeroUpgradeMissionTests.World();SettingsAPI settings=Global.getSettings();boolean[] magic={true};
  Global.setSettings(HeroUpgradeMissionTests.proxy(SettingsAPI.class,(p,m,a)->{
   if(m.getName().equals("getModManager"))return HeroUpgradeMissionTests.proxy(m.getReturnType(),(q,method,arguments)->method.getName().equals("isModEnabled")&&"MagicLib".equals(arguments[0])?magic[0]:HeroUpgradeMissionTests.empty(method.getReturnType()));
   return m.invoke(settings,a);
  }));
  MagicPaintjobManager.unlocked.clear();MagicPaintjobManager.calls=0;
  String reward=id(2,1);HeroLiveries.onGameLoad();
  check(!MagicPaintjobManager.unlocked.contains(reward),"Unfinished request and standard donor do not earn custom upgrade livery");
  check(HeroUpgrades.handover(2,2,"donor")==null,"Donor accepted");HeroLiveries.syncUnlocks();
  check(!MagicPaintjobManager.unlocked.contains(reward),"Ship away for refit does not unlock reward early");
  HeroUpgradeMissionTests.Port port=new HeroUpgradeMissionTests.Port("port",2000,world.location);world.ports.put(port.id,port.api);
  new HeroUpgrades().advance(30);HeroLiveries.syncUnlocks();
  check(!MagicPaintjobManager.unlocked.contains(reward),"Ready ship not yet collected remains locked");
  world.position=new Vector2f(2000,0);check(HeroUpgrades.collect(2,2)==null,"New custom ship collected");
  check(MagicPaintjobManager.unlocked.contains(reward),"Collection immediately unlocks corresponding standard hull paintjob");
  int calls=MagicPaintjobManager.calls;HeroLiveries.syncUnlocks();HeroLiveries.onGameLoad();
  check(MagicPaintjobManager.calls==calls,"Unlock is idempotent across tick and load");
  world.ships.remove(world.donor.api);HeroLiveries.onGameLoad();
  check(MagicPaintjobManager.unlocked.contains(reward),"Completed upgrade stays earned after selling or losing the ship");
  HeroUpgrades.Record chen=new HeroUpgrades.Record(30);chen.completedStage=2;chen.phase=HeroUpgradeProgress.REFIT;HeroUpgrades.records().put(30,chen);HeroLiveries.syncUnlocks();
  check(MagicPaintjobManager.unlocked.contains(id(30,1))&&!MagicPaintjobManager.unlocked.contains(id(30,2)),"II completion unlocks only II while III refit is away");
  chen.completedStage=3;HeroLiveries.onGameLoad();check(MagicPaintjobManager.unlocked.contains(id(30,2)),"Completed III stage backfilled on load");
  world.ships.add(new HeroUpgradeMissionTests.Ship("recovered-upgrade","lh_widows_wake_ii_default_D",null).api);HeroLiveries.onGameLoad();
  check(MagicPaintjobManager.unlocked.contains(id(1,1)),"Owned damaged upgraded hull backfills its livery without a mission record");
  FleetMemberAPI stored=new HeroUpgradeMissionTests.Ship("stored-upgrade","lh_needle_ii",null).api;
  final com.fs.starfarer.api.campaign.SectorAPI sector=Global.getSector();
  Global.setSector(HeroUpgradeMissionTests.proxy(com.fs.starfarer.api.campaign.SectorAPI.class,(p,m,a)->{
   if(m.getName().equals("getEconomy"))return HeroUpgradeMissionTests.proxy(EconomyAPI.class,(q,method,arguments)->{
    if(method.getName().equals("getMarketsCopy"))return Arrays.asList(HeroUpgradeMissionTests.proxy(MarketAPI.class,(mkt,member,values)->{
     if(member.getName().equals("getSubmarketsCopy"))return Arrays.asList(HeroUpgradeMissionTests.proxy(SubmarketAPI.class,(sub,field,keys)->{
      if(field.getName().equals("getSpecId"))return "storage";
      if(field.getName().equals("getCargo"))return HeroUpgradeMissionTests.proxy(field.getReturnType(),(cargo,property,params)->property.getName().equals("getMothballedShips")?HeroUpgradeMissionTests.proxy(property.getReturnType(),(fleet,get,args2)->get.getName().equals("getMembersListCopy")?Arrays.asList(stored):HeroUpgradeMissionTests.empty(get.getReturnType())):HeroUpgradeMissionTests.empty(property.getReturnType()));
      return HeroUpgradeMissionTests.empty(field.getReturnType());
     }));return HeroUpgradeMissionTests.empty(member.getReturnType());
    }));return HeroUpgradeMissionTests.empty(method.getReturnType());
   });return m.invoke(sector,a);
  }));
  magic[0]=false;HeroLiveries.onGameLoad();check(!MagicPaintjobManager.unlocked.contains(id(22,1)),"Absent MagicLib skips unlock");
  magic[0]=true;HeroLiveries.onGameLoad();check(MagicPaintjobManager.unlocked.contains(id(22,1)),"Storage-owned custom hull is backfilled when MagicLib is available");
  String preexisting=id(7,1);MagicPaintjobManager.unlocked.add(preexisting);HeroLiveries.onGameLoad();check(MagicPaintjobManager.unlocked.contains(preexisting),"Previously unlocked liveries are never revoked");
  System.out.println("PASS: "+checks+" upgrade livery receipt, stage, ownership, storage, optional-library and persistence checks.");
 }
}
