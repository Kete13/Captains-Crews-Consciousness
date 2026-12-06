package legendaryhulls;
import kete.fo.Safe;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.listeners.AdvanceableListener;
import com.fs.starfarer.api.impl.combat.BaseShipSystemScript;
public class FinalSystems {
 public static void install(ShipAPI s){if(!s.hasListenerOfClass(Field.class))s.addListener(new Field(s));}
 public static class Guardian extends BaseShipSystemScript {
  public void apply(MutableShipStatsAPI s,String id,State state,float level){ShipAPI ship=SixSystems.ship(s);if(ship!=null){ship.setCustomData("lh_guardian_power",level);install(ship);}}
  public void unapply(MutableShipStatsAPI s,String id){ShipAPI ship=SixSystems.ship(s);if(ship!=null)ship.setCustomData("lh_guardian_power",0f);}
 }
 public static class Reinforcement extends BaseShipSystemScript {
  public void apply(MutableShipStatsAPI s,String id,State state,float level){s.getArmorDamageTakenMult().modifyMult(id,1f-0.3f*level);s.getWeaponMalfunctionChance().modifyMult(id,1f-0.5f*level);}
  public void unapply(MutableShipStatsAPI s,String id){s.getArmorDamageTakenMult().unmodify(id);s.getWeaponMalfunctionChance().unmodify(id);}
 }
 public static class Field implements AdvanceableListener {
  private final ShipAPI ship;private float clock;public Field(ShipAPI s){ship=s;}
  public void advance(float a){
 try{clock+=a;if(clock<0.1f||Global.getCombatEngine()==null)return;clock=0;float power=0;for(ShipAPI s:Global.getCombatEngine().getShips()){if(!s.isAlive()||s.isHulk()||s.getOwner()!=ship.getOwner()||!SixAuras.near(s,ship,500))continue;Object value=s.getCustomData().get("lh_guardian_power");if(value instanceof Number)power=Math.max(power,((Number)value).floatValue());}String id="lh_guardian_aura";if(power>0)SixCaptainSkills.resistance(ship.getMutableStats(),id,1f-0.1f*power);else SixCaptainSkills.clear(ship.getMutableStats(),id);if(ship.getVariant().hasHullMod("lh_defensive_obsession")&&ship.isAlive()&&!ship.isHulk())for(ShipAPI s:Global.getCombatEngine().getShips())if(!s.isFighter())install(s);
 }catch(Throwable lhFail){Safe.fail("FinalSystems.advance:18",lhFail);}
}
 }
}
