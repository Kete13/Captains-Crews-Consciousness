package legendaryhulls;
import kete.fo.Safe;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.listeners.AdvanceableListener;
public class FinalCaptainSkills {
 public static class Arakawa extends CaptainSkills.Sig {protected int idx(){return 21;}protected void onShip(ShipAPI s){if(!s.hasListenerOfClass(Survivor.class))s.addListener(new Survivor(s,21));}}
 public static class Wren extends CaptainSkills.Sig {protected int idx(){return 22;}protected void onShip(ShipAPI s){if(!s.hasListenerOfClass(Arrival.class))s.addListener(new Arrival(s));}}
 public static class Black extends CaptainSkills.Sig {protected int idx(){return 23;}protected void mod(MutableShipStatsAPI s,String id){s.getSuppliesToRecover().modifyMult(id,0.85f);}protected void unmod(MutableShipStatsAPI s,String id){s.getSuppliesToRecover().unmodify(id);}protected void onShip(ShipAPI s){if(!s.hasListenerOfClass(Survivor.class))s.addListener(new Survivor(s,23));}}
 public static class Survivor implements AdvanceableListener {
  private final ShipAPI ship;private final int who;private boolean used;private float left;
  public Survivor(ShipAPI s,int i){ship=s;who=i;}
  public void advance(float a){
 try{MutableShipStatsAPI s=ship.getMutableStats();if(who==21){if(ship.getShield()!=null&&ship.getShield().isOn())SixCaptainSkills.resistance(s,"lh_survival_instinct",0.95f);else SixCaptainSkills.clear(s,"lh_survival_instinct");}if(!used&&ship.getHullLevel()<(who==21?0.25f:0.4f)){used=true;left=who==21?6:10;}String id="lh_final_survival";if(left>0){SixCaptainSkills.resistance(s,id,who==21?0.8f:0.85f);if(who==21)s.getMaxSpeed().modifyPercent(id,40);left=Math.max(0,left-a);}else{SixCaptainSkills.clear(s,id);s.getMaxSpeed().unmodify(id);}
 }catch(Throwable lhFail){Safe.fail("FinalCaptainSkills.advance:11",lhFail);}
}
 }
 public static class Arrival implements AdvanceableListener {
  private final ShipAPI ship;private boolean was;private float resist,damage;
  public Arrival(ShipAPI s){ship=s;}
  public void advance(float a){
 try{ShipSystemAPI sys=ship.getSystem();if(sys==null)return;String type=sys.getId();boolean teleport=type!=null&&(type.contains("teleport")||type.contains("phase_skimmer"));boolean active=teleport&&sys.isActive();if(was&&!active){resist=2;damage=4;}was=active;MutableShipStatsAPI s=ship.getMutableStats();String id="lh_spatial_arrival";if(resist>0){SixCaptainSkills.resistance(s,id,0.8f);resist=Math.max(0,resist-a);}else SixCaptainSkills.clear(s,id);if(damage>0){s.getBallisticWeaponDamageMult().modifyPercent(id,10);s.getEnergyWeaponDamageMult().modifyPercent(id,10);s.getMissileWeaponDamageMult().modifyPercent(id,10);s.getMaxRecoilMult().modifyMult(id,0.9f);s.getRecoilPerShotMult().modifyMult(id,0.9f);damage=Math.max(0,damage-a);}else{s.getBallisticWeaponDamageMult().unmodify(id);s.getEnergyWeaponDamageMult().unmodify(id);s.getMissileWeaponDamageMult().unmodify(id);s.getMaxRecoilMult().unmodify(id);s.getRecoilPerShotMult().unmodify(id);}
 }catch(Throwable lhFail){Safe.fail("FinalCaptainSkills.advance:16",lhFail);}
}
 }
}
