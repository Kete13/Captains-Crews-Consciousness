package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.impl.campaign.ids.*;
import com.fs.starfarer.api.graphics.SpriteAPI;
import java.util.*;

public class AdvancementTests extends BridgeCrewTests {
 static void bonuses(){
  StatsMock s=new StatsMock();for(Role r:Role.values())r.apply(s.api,HullSize.CAPITAL_SHIP,2);
  close(s.api.getMaxSpeed().getModifiedValue(),103.6f,"elite speed");close(s.api.getMaxTurnRate().getModifiedValue(),106,"elite manoeuvrability");
  close(s.api.getBallisticWeaponDamageMult().getModifiedValue(),103.6f,"elite weapons");close(s.api.getFluxDissipation().getModifiedValue(),103.6f,"elite flux");close(s.api.getArmorBonus().computeEffective(100),103.6f,"elite armour");
  close(s.api.getBeamPDWeaponRangeBonus().computeEffective(100),112,"elite point defence");
  close(s.api.getDynamic().getMod(Stats.getSurveyCostReductionId(Commodities.HEAVY_MACHINERY)).computeEffective(0),24,"elite survey");
  close(s.api.getDynamic().getMod(Stats.SALVAGE_VALUE_MULT_MOD).computeEffective(0),.06f,"elite salvage");close(s.api.getSuppliesPerMonth().getModifiedValue(),94,"elite upkeep");close(s.api.getSensorProfile().getModifiedValue(),94,"elite sensors");close(s.api.getDynamic().getMod(Stats.FLEET_GROUND_SUPPORT).computeEffective(0),12,"elite raids");close(s.api.getFighterRefitTimeMult().getModifiedValue(),94,"elite flight deck");close(s.api.getFuelUseMod().computeEffective(100),94,"elite fuel");close(s.api.getCrewLossMult().getModifiedValue(),88,"elite crew safety");close(s.api.getBaseCRRecoveryRatePercentPerDay().getModifiedValue(),106,"elite readiness");
  reset();Plugin.Officer officer=officer(Role.SCIENCE);officer.advancement=1;ok(Progression.bonus(officer).contains("2.75/-5.5/-8.25/-11"),"survey description scales all hull sizes");
  officer.role=Role.GUNNERY;ok(Progression.bonus(officer).contains("1.65%"),"displayed bonus matches fractional stat");
 }
 static void events(){
  reset();Ship deployed=new Ship("deployed",HullSize.CRUISER),reserveShip=new Ship("undeployed",HullSize.CRUISER);Plugin.migrate(Plugin.state());
  Plugin.Officer gunner=officer(Role.GUNNERY),scientist=officer(Role.SCIENCE),reserve=officer(Role.HELM),other=officer(Role.ENGINEERING);gunner.ship=scientist.ship=deployed.id;other.ship=reserveShip.id;
  Plugin.firstAdvancementChance=1;Plugin.secondAdvancementChance=1;Plugin.promotionChance=0;Events events=new Events();
  events.attempt("battle:a","battle",null,Arrays.asList(deployed.id));ok(gunner.advancement==1&&scientist.advancement==1,"participating officers advance once after battle");ok(reserve.advancement==0&&other.advancement==0,"reserves and undeployed ships excluded");
  events.attempt("battle:a","battle",null,Arrays.asList(deployed.id));ok(gunner.advancement==1,"same activity cannot advance twice");
  events.attempt("survey:a","survey","planet",null);ok(scientist.advancement==2&&gunner.advancement==1,"only relevant role advances after survey");
  events.attempt("battle:b","battle",null,Arrays.asList(deployed.id));events.attempt("battle:c","battle",null,Arrays.asList(deployed.id));ok(gunner.advancement==2&&scientist.advancement==2,"two advancements maximum");
  ok(gunner.role==Role.GUNNERY&&Plugin.salary==50,"specialisation and salary preserved");close(deployed.stats.api.getBallisticWeaponDamageMult().getModifiedValue(),103.6f,"advancement refreshes live ship stats");
  ok(Plugin.state().advancementHistory.size()==4,"advancements recorded in Intel history");
  other.advancement=0;reserveShip.mothballed=true;events.attempt("salvage:a","salvage","wreck",null);ok(other.advancement==0,"suspended officer cannot advance");
  reserveShip.mothballed=false;for(int i=0;i<5;i++)Plugin.state().promotions.add(new Plugin.Officer());events.attempt("salvage:b","salvage","wreck",null);ok(other.advancement==1,"pending recruitment cap does not prevent existing officer advancement");
  Plugin.firstAdvancementChance=.125f;Plugin.secondAdvancementChance=.03125f;
  int first=0,second=0;for(int i=0;i<16000;i++){float roll=new Random(Events.rollSeed(91821,"advancement:battle:"+i+":officer")).nextFloat();if(roll<Plugin.firstAdvancementChance)first++;if(roll<Plugin.secondAdvancementChance)second++;}ok(first>1800&&first<2200&&second>400&&second<600,"advancement distribution near 1/8 then 1/32");
 }
 static void portraits(){
  reset();List<String> drawn=new ArrayList<String>();Map<String,float[]> state=new HashMap<String,float[]>();
  Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->{if(!n.equals("getSprite"))return null;String path=(String)a[0];float[] values=new float[]{256,256,1,7};state.put(path,values);return proxy(SpriteAPI.class,(name,type,args)->{
   if(name.equals("getWidth"))return values[0];if(name.equals("getHeight"))return values[1];if(name.equals("getAlphaMult"))return values[2];if(name.equals("getAngle"))return values[3];if(name.equals("getColor"))return java.awt.Color.RED;
   if(name.equals("setSize")){values[0]=(Float)args[0];values[1]=(Float)args[1];}if(name.equals("setAlphaMult"))values[2]=(Float)args[0];if(name.equals("setAngle"))values[3]=(Float)args[0];if(name.equals("render"))drawn.add(path);return null;});}));
  List<Plugin.Officer> officers=new ArrayList<Plugin.Officer>();for(int count=1;count<=4;count++){
   Plugin.Officer officer=officer(Role.values()[count]);officer.person.setPortraitSprite("portrait"+count);officers.add(officer);drawn.clear();GroupPortrait.draw(officers,0,0,80,1);
   ok(drawn.size()==count&&drawn.get(count-1).equals("portrait"+count),"composite contains all "+count+" actual officers");
   float[][] cells=GroupPortrait.layout(count,80);for(float[] cell:cells)ok(cell[0]>=0&&cell[1]>=0&&cell[0]+cell[2]<=80&&cell[1]+cell[2]<=80,"portrait fits shared square");
  }
  for(float[] values:state.values())ok(values[0]==256&&values[1]==256&&values[2]==1&&values[3]==7,"shared sprite render state restored");
  drawn.clear();officers.get(0).person.setPortraitSprite("changed_portrait");GroupPortrait.draw(officers,0,0,80,1);ok(drawn.get(0).equals("changed_portrait"),"portrait change immediately reflected in composite");
 }
 public static void main(String[] args){init();bonuses();events();portraits();System.out.println("PASS: "+checks+" advancement and actual-portrait composite checks");}
}
