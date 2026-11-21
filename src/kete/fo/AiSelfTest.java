package kete.fo;

import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.econ.SubmarketAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.combat.MutableStat;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.impl.campaign.ids.Submarkets;
import com.fs.starfarer.api.graphics.SpriteAPI;
import java.util.*;
import org.lwjgl.input.Keyboard;

/**
 * In-game self-test for AI Subroutines (issue #48). Off by default. Enable the Luna setting "AI Subroutines self-test",
 * load a THROWAWAY save, and press Ctrl+Shift+F9 on the campaign map with no dialog open. It adds one temporary
 * ship to the fleet, exercises the real engine objects (portrait pool, icons, authorise, the real Sync tick, stat
 * effects, the Automated hullmod, core swap, storage), removes everything it added and restores credits and cores,
 * then writes a PASS/FAIL/INFO report to starsector.log, to saves/common/kete_ai_selftest.txt and to the message log.
 */
public class AiSelfTest implements EveryFrameScript {
 public static final String FILE="kete_ai_selftest.txt";
 private boolean down;
 public boolean isDone(){return false;}
 public boolean runWhilePaused(){return false;}
 public static boolean enabled(){try{Boolean b=lunalib.lunaSettings.LunaSettings.getBoolean("legendary_hero_hulls","kete_ai_selftest");return b!=null&&b;}catch(Throwable t){return false;}}
 public void advance(float amount){
  boolean now=false;try{now=Keyboard.isCreated()&&Keyboard.isKeyDown(Keyboard.KEY_F9)&&(Keyboard.isKeyDown(Keyboard.KEY_LCONTROL)||Keyboard.isKeyDown(Keyboard.KEY_RCONTROL))&&(Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)||Keyboard.isKeyDown(Keyboard.KEY_RSHIFT));}catch(Throwable ignored){}
  boolean press=now&&!down;down=now;if(!press)return;
  try{if(Global.getSector().getCampaignUI().isShowingDialog()||Global.getSector().getCampaignUI().isShowingMenu())return;}catch(Throwable ignored){}
  run();
 }

 // ---- report ----------------------------------------------------------------------------------
 static final class Report{
  final List<String> lines=new ArrayList<String>();int pass,fail;
  void pass(String s){pass++;lines.add("PASS  "+s);}
  void fail(String s){fail++;lines.add("FAIL  "+s);}
  void info(String s){lines.add("INFO  "+s);}
  void check(boolean ok,String s){if(ok)pass(s);else fail(s);}
 }

 /** Runs every check. Never throws. Returns the report text. */
 public static String run(){
  Report r=new Report();r.info("AI Subroutines self-test, mod version 0.23.0. Use a throwaway save.");
  FleetMemberAPI ship=null;CargoAPI cargo=null;float credits=0;int gamma=0,beta=0;SubmarketAPI storage=null;
  try{
   CampaignFleetAPI fleet=Global.getSector().getPlayerFleet();cargo=fleet.getCargo();
   credits=cargo.getCredits().get();gamma=(int)cargo.getCommodityQuantity("gamma_core");beta=(int)cargo.getCommodityQuantity("beta_core");
   portraitsAndIcons(r);
   ship=Global.getFactory().createFleetMember(FleetMemberType.SHIP,"hound_Assault");ship.setShipName("Self-Test Hound");
   fleet.getFleetData().addFleetMember(ship);
   PersonAPI gammaOne=person("gamma_core");ship.setCaptain(gammaOne);Plugin.Sync.signatures.remove(ship.getId());
   AiSub.reconcile();
   AiSub.Record rec=AiSub.find(ship);
   r.check(AiSub.eligibleShip(ship),"a Gamma core captain makes the ship eligible");
   AiSub.advance(1f);rec=AiSub.find(ship);r.check(rec!=null&&rec.active,"the real tick creates an active record for the ship");
   if(rec==null)throw new IllegalStateException("no record, stopping");
   rec.service=AiSub.eligibleDays();
   r.check(AiSub.pendingOffer()==rec,"an eligible ship produces an offer");
   cargo.getCredits().add(200000f);cargo.addCommodity("gamma_core",2f);
   float c0=cargo.getCredits().get(),g0=cargo.getCommodityQuantity("gamma_core");String err=AiSub.authorise(ship);
   r.check(err==null,"authorise succeeds"+(err==null?"":": "+err));
   r.check(Math.abs((c0-cargo.getCredits().get())-AiSub.credits(0))<1f&&Math.abs(g0-cargo.getCommodityQuantity("gamma_core")-1f)<.01f,"authorise charges exactly the listed credits and one Gamma core");
   r.check(rec.dev!=null,"development started");
   // The real, unpaused Sync tick completes development.
   rec.dev.left=0.001f;
   try{new Plugin.Sync().advance(1f);r.pass("the real unpaused Sync tick ran without an exception");}catch(Throwable t){r.fail("the real unpaused Sync tick threw "+t);}
   try{for(int i=0;i<4&&rec.subs.isEmpty();i++)new Plugin.Sync().advance(1f);}catch(Throwable ignored){}
   r.check(rec.dev==null&&rec.subs.size()==1,"development completed through the real tick and produced one subroutine ("+rec.subs+")");
   if(!rec.subs.isEmpty()){
    String path=AiPortraits.portrait(rec,rec.subs.get(0));SpriteAPI sp=AiPortraits.sprite(path);
    r.check(path!=null&&sp!=null&&sp.getWidth()>1,"the new subroutine has a loadable portrait: "+path);
    r.check(path==null||path.equals(AiPortraits.portrait(rec,rec.subs.get(0))),"the portrait is stable");
   }
   // Effects through the real hullmod pipeline.
   rec.subs.clear();rec.subs.add("sensors");rec.subs.add("tactical");rec.portraits.clear();
   Plugin.Sync.signatures.remove(ship.getId());try{new Plugin.Sync().advance(1f);}catch(Throwable ignored){}
   ship.updateStats();
   MutableStat sensors=ship.getStats().getSensorStrength();
   r.check(sensors.getPercentMods().containsKey("kete_ai_sensors"),"Sensor Analysis reaches the ship's real stats (percent mod present)");
   r.check(ship.getStats().getAutofireAimAccuracy().getFlatMods().containsKey("kete_ai_tactical"),"Tactical Coordination reaches the ship's real stats");
   r.check(ship.getVariant().hasHullMod(Plugin.MOD),"the Command Crew link hullmod is on the ship");
   // Automated hullmod interaction.
   try{
    ship.getVariant().addPermaMod("automated");ship.updateStats();
    MutableStat cr=ship.getStats().getMaxCombatReadiness();
    StringBuilder mods=new StringBuilder();for(Map.Entry<String,MutableStat.StatMod> e:cr.getFlatMods().entrySet())mods.append(e.getKey()).append('=').append(e.getValue().getValue()).append(' ');
    r.info("max CR flat mods on the automated test ship: "+mods);
    boolean mitigation=cr.getFlatMods().containsKey(AiSub.AUTOMATION),penalty=false;for(Map.Entry<String,MutableStat.StatMod> e:cr.getFlatMods().entrySet())if(!e.getKey().equals(AiSub.AUTOMATION)&&e.getValue().getValue()<0)penalty=true;
    r.check(penalty,"the vanilla Automated penalty is still present");
    r.check(mitigation&&cr.getFlatMods().get(AiSub.AUTOMATION).getValue()>0,"the AI offset is present and positive on an automated hull");
    r.check(ship.getStats().getSuppliesPerMonth().getPercentMods().containsKey(AiSub.UPKEEP),"upkeep is raised on an automated hull");
    ship.getVariant().removePermaMod("automated");ship.updateStats();
    r.check(!ship.getStats().getMaxCombatReadiness().getFlatMods().containsKey(AiSub.AUTOMATION)&&!ship.getStats().getSuppliesPerMonth().getPercentMods().containsKey(AiSub.UPKEEP),"neither upkeep nor the offset apply once the hull is not automated");
   }catch(Throwable t){r.fail("Automated hullmod check threw "+t);}
   // Core swap: deactivate, preserve, reactivate.
   int kept=rec.subs.size();ship.setCaptain(person("beta_core"));AiSub.reconcile();
   r.check(!rec.active&&rec.subs.size()==kept,"swapping to a Beta core deactivates the Gamma set and keeps it");
   ship.updateStats();r.check(!ship.getStats().getSensorStrength().getPercentMods().containsKey("kete_ai_sensors"),"inactive subroutines have no effect on real stats");
   AiSub.Record other=AiSub.find(ship);r.check(other!=null&&other!=rec&&other.subs.isEmpty(),"the Beta core starts its own empty set");
   ship.setCaptain(person("gamma_core"));AiSub.reconcile();
   r.check(rec.active&&AiSub.find(ship)==rec&&rec.subs.size()==kept,"a different Gamma core reactivates the original set");
   // Storage and loss, with the real storage lookup.
   storage=anyStorage();
   if(storage==null)r.info("no storage submarket found; storage checks skipped");
   else{
    fleet.getFleetData().removeFleetMember(ship);storage.getCargo().initMothballedShips("player");storage.getCargo().getMothballedShips().addFleetMember(ship);
    for(int i=0;i<4;i++)AiSub.reconcile();
    r.check(AiSub.state().records.contains(rec)&&rec.subs.size()==kept,"a ship in real storage keeps its subroutines (real storage lookup)");
    storage.getCargo().getMothballedShips().removeFleetMember(ship);
    for(int i=0;i<4;i++)AiSub.reconcile();
    r.check(!AiSub.state().records.contains(rec),"a ship that is in neither fleet nor storage loses its sets after repeated checks");
   }
  }catch(Throwable t){r.fail("self-test stopped early: "+t);for(StackTraceElement e:t.getStackTrace()){r.info("  at "+e);if(r.lines.size()>400)break;}}
  finally{cleanup(r,ship,cargo,credits,gamma,beta,storage);}
  r.info("Result: "+r.pass+" passed, "+r.fail+" failed.");
  StringBuilder out=new StringBuilder();for(String l:r.lines)out.append(l).append('\n');
  publish(out.toString(),r);return out.toString();
 }

 static void portraitsAndIcons(Report r){
  try{
   List<String> pool=AiPortraits.pool();r.check(pool.size()>=3,"the Gamma portrait pool resolved to "+pool.size()+" loadable portraits");
   int shown=0;for(String p:pool){if(shown++>=6)break;SpriteAPI s=AiPortraits.sprite(p);r.info("  portrait "+p+(s!=null&&s.getWidth()>1?" (loads)":" (DOES NOT LOAD)"));}
   int bad=0;for(String p:pool){SpriteAPI s=AiPortraits.sprite(p);if(s==null||s.getWidth()<=1)bad++;}
   r.check(bad==0,"every pooled portrait loads");
  }catch(Throwable t){r.fail("portrait pool threw "+t);}
  try{for(AiSub.Spec s:AiSub.Spec.values()){SpriteAPI sp=AiIcons.sprite(s);r.check(sp!=null&&sp.getWidth()>1,"icon kete_ic_ai_"+s.id()+" is registered and loads");}}catch(Throwable t){r.fail("icon check threw "+t);}
 }
 static PersonAPI person(String core){return new com.fs.starfarer.api.impl.campaign.AICoreOfficerPluginImpl().createPerson(core,"player",new Random());}
 static SubmarketAPI anyStorage(){try{for(MarketAPI m:Global.getSector().getEconomy().getMarketsCopy()){SubmarketAPI s=m.getSubmarket(Submarkets.SUBMARKET_STORAGE);if(s!=null&&s.getCargo()!=null)return s;}}catch(Throwable ignored){}return null;}

 static void cleanup(Report r,FleetMemberAPI ship,CargoAPI cargo,float credits,int gamma,int beta,SubmarketAPI storage){
  try{
   if(ship!=null){
    try{Global.getSector().getPlayerFleet().getFleetData().removeFleetMember(ship);}catch(Throwable ignored){}
    try{if(storage!=null)storage.getCargo().getMothballedShips().removeFleetMember(ship);}catch(Throwable ignored){}
    AiSub.State s=AiSub.state();if(s!=null){Iterator<AiSub.Record> it=s.records.iterator();while(it.hasNext())if(ship.getId().equals(it.next().ship))it.remove();}
    Plugin.Sync.signatures.remove(ship.getId());
   }
   if(cargo!=null){
    cargo.getCredits().set(credits);
    float g=cargo.getCommodityQuantity("gamma_core");if(g>gamma)cargo.removeCommodity("gamma_core",g-gamma);else if(g<gamma)cargo.addCommodity("gamma_core",gamma-g);
    float b=cargo.getCommodityQuantity("beta_core");if(b>beta)cargo.removeCommodity("beta_core",b-beta);else if(b<beta)cargo.addCommodity("beta_core",beta-b);
    r.check(Math.abs(cargo.getCredits().get()-credits)<1f&&Math.abs(cargo.getCommodityQuantity("gamma_core")-gamma)<.01f&&Math.abs(cargo.getCommodityQuantity("beta_core")-beta)<.01f,"cleanup restored credits and cores");
   }
  }catch(Throwable t){r.fail("cleanup threw "+t+": remove the 'Self-Test Hound' from your fleet by hand");}
 }

 static void publish(String text,Report r){
  try{Global.getLogger(AiSelfTest.class).info("[AiSelfTest]\n"+text);}catch(Throwable ignored){}
  try{Global.getSettings().writeTextFileToCommon(FILE,text);}catch(Throwable ignored){}
  try{Global.getSector().getCampaignUI().addMessage("AI Subroutines self-test: "+r.pass+" passed, "+r.fail+" failed. Details in starsector.log and saves/common/"+FILE+".");}catch(Throwable ignored){}
 }
}
