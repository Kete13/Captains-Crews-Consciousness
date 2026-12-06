package legendaryhulls;
import kete.fo.Safe;
import org.lwjgl.util.vector.Vector2f;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.listeners.DamageDealtModifier;

/** Weapon type and actual shield impact decide the bonus, not selected-target state. */
public class HunterWeapons extends BaseHullMod {
    public boolean isApplicableToShip(ShipAPI ship){return false;}
    public String getUnapplicableReason(ShipAPI ship){return "Unique to the Broken Chain hunting pair.";}
    public void applyEffectsAfterShipCreation(ShipAPI ship,String id){
 try{
        if(!ship.hasListenerOfClass(HitBonus.class))ship.addListener(new HitBonus(ship));
    
 }catch(Throwable lhFail){Safe.fail("HunterWeapons.applyEffectsAfterShipCreation:10",lhFail);}
}
    public static class HitBonus implements DamageDealtModifier {
        private final ShipAPI ship;
        public HitBonus(ShipAPI ship){this.ship=ship;}
        public String modifyDamageDealt(Object param,CombatEntityAPI target,DamageAPI damage,Vector2f point,boolean shieldHit){
            int index=HeroCampaign.heroIndex(ship.getHullSpec().getHullId());
            if(index!=7 && index!=8)return null;
            if((index==7 && !shieldHit)||(index==8 && shieldHit))return null;
            if(!(target instanceof ShipAPI) || target.getOwner()==ship.getOwner())return null;
            WeaponAPI weapon=null;
            if(param instanceof DamagingProjectileAPI)weapon=((DamagingProjectileAPI)param).getWeapon();
            else if(param instanceof BeamAPI)weapon=((BeamAPI)param).getWeapon();
            if(weapon==null || weapon.getShip()!=ship || weapon.getType()!=WeaponAPI.WeaponType.ENERGY)return null;
            damage.getModifier().modifyPercent("lh_hunter_hit",index==7?20f:15f);
            return "lh_hunter_hit";
        }
    }
}
