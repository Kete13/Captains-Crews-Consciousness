package legendaryhulls;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
/** Ninth Throne captain signatures. Each is given only to its captain (npc_only in skill_data.csv). */
public final class NinthThroneSkills {
 private NinthThroneSkills(){}
 /** Valeria, Venom First: missile weapons deal 10 percent more damage. */
 public static class S47 extends CaptainSkills.Sig{protected int idx(){return NinthThroneCaptains.VALERIA;}
  protected void mod(MutableShipStatsAPI s,String id){s.getMissileWeaponDamageMult().modifyPercent(id,10f);}
  protected void unmod(MutableShipStatsAPI s,String id){s.getMissileWeaponDamageMult().unmodify(id);}}
 /** Aurelian, Count the Cost: shields take 5 percent less damage. */
 public static class S48 extends CaptainSkills.Sig{protected int idx(){return NinthThroneCaptains.AURELIAN;}
  protected void mod(MutableShipStatsAPI s,String id){s.getShieldDamageTakenMult().modifyMult(id,0.95f);}
  protected void unmod(MutableShipStatsAPI s,String id){s.getShieldDamageTakenMult().unmodify(id);}}
}
