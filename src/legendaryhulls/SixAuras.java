package legendaryhulls;
import kete.fo.Safe;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.listeners.AdvanceableListener;
/** Recipient-owned listeners clear their own bonuses when a source dies, retreats or leaves range. */
public class SixAuras implements AdvanceableListener {
 private final ShipAPI ship;private float clock;
 public SixAuras(ShipAPI s){ship=s;}
 public static void install(ShipAPI source){if(Global.getCombatEngine()==null)return;for(ShipAPI s:Global.getCombatEngine().getShips())if(!s.isFighter()&&!s.hasListenerOfClass(SixAuras.class))s.addListener(new SixAuras(s));if(!source.hasListenerOfClass(SixAuras.class))source.addListener(new SixAuras(source));}
 public static boolean near(ShipAPI a,ShipAPI b,float range){float x=a.getLocation().x-b.getLocation().x,y=a.getLocation().y-b.getLocation().y;return x*x+y*y<=range*range;}
 public void advance(float amount){
 try{
  clock+=amount;if(clock<0.2f)return;clock=0;if(Global.getCombatEngine()==null)return;
  boolean royal=false,guard=false;float command=0;
  for(ShipAPI s:Global.getCombatEngine().getShips()){
   if(!s.isAlive()||s.isHulk()||s.isFighter()||s.getOwner()!=ship.getOwner()||!near(s,ship,1200))continue;
   if(s.getVariant().hasHullMod("lh_prerogative")){royal=true;Object power=s.getCustomData().get("lh_sovereign_power");if(power instanceof Number)command=Math.max(command,((Number)power).floatValue());}
   if(CaptainRoster.index(s.getCaptain())==16)guard=true;
  }
  MutableShipStatsAPI st=ship.getMutableStats();boolean small=ship.getHullSize()!=ShipAPI.HullSize.CAPITAL_SHIP&&!ship.isFighter();boolean mid=ship.getHullSize()==ShipAPI.HullSize.CRUISER||ship.getHullSize()==ShipAPI.HullSize.DESTROYER;
  st.getBallisticWeaponRangeBonus().unmodify("lh_royal_aura");st.getEnergyWeaponRangeBonus().unmodify("lh_royal_aura");if(royal&&small){st.getBallisticWeaponRangeBonus().modifyPercent("lh_royal_aura",5);st.getEnergyWeaponRangeBonus().modifyPercent("lh_royal_aura",5);}
  st.getArmorDamageTakenMult().unmodify("lh_kings_guard");if(guard&&mid)st.getArmorDamageTakenMult().modifyMult("lh_kings_guard",0.9f);
  String id="lh_sovereign_aura";st.getHullDamageTakenMult().unmodify(id);st.getArmorDamageTakenMult().unmodify(id);st.getShieldDamageTakenMult().unmodify(id);st.getBallisticWeaponFluxCostMod().unmodify(id);st.getEnergyWeaponFluxCostMod().unmodify(id);st.getMissileWeaponFluxCostMod().unmodify(id);
  if(command>0){st.getHullDamageTakenMult().modifyMult(id,1f-0.1f*command);st.getArmorDamageTakenMult().modifyMult(id,1f-0.1f*command);st.getShieldDamageTakenMult().modifyMult(id,1f-0.1f*command);st.getBallisticWeaponFluxCostMod().modifyMult(id,1f-0.15f*command);st.getEnergyWeaponFluxCostMod().modifyMult(id,1f-0.15f*command);st.getMissileWeaponFluxCostMod().modifyMult(id,1f-0.15f*command);}
  // Newly deployed reinforcements receive their own cleanup listener as well.
  if(ship.getVariant().hasHullMod("lh_prerogative")||CaptainRoster.index(ship.getCaptain())==16)install(ship);
 
 }catch(Throwable lhFail){Safe.fail("SixAuras.advance:11",lhFail);}
}
}
