package legendaryhulls;
import kete.fo.Safe;

import java.util.*;
import org.lwjgl.util.vector.Vector2f;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.combat.listeners.*;

/** Built-in only. All transient state belongs to the combat ship, never this shared plugin. */
public class HeroHullmod extends BaseHullMod {
    private static final String KEY = "lh_state";
    public boolean isApplicableToShip(ShipAPI ship) { return false; }
    public String getUnapplicableReason(ShipAPI ship) { return "Unique to its named custom hull."; }

    public void applyEffectsBeforeShipCreation(HullSize size, MutableShipStatsAPI stats, String id) {
 try{
        if ("lh_horizon".equals(id)) {
            stats.getPeakCRDuration().modifyPercent(id, 50f);
            // 25% faster repairs means repair duration / 1.25.
            stats.getCombatEngineRepairTimeMult().modifyMult(id, 0.8f);
            stats.getCombatWeaponRepairTimeMult().modifyMult(id, 0.8f);
        } else if ("lh_tides".equals(id)) {
            stats.getMaxTurnRate().modifyPercent(id, 25f);
            stats.getTurnAcceleration().modifyPercent(id, 25f);
            stats.getAcceleration().modifyPercent(id, 20f);
            stats.getDeceleration().modifyPercent(id, 20f);
        }
    
 }catch(Throwable lhFail){Safe.fail("HeroHullmod.applyEffectsBeforeShipCreation:16",lhFail);}
}

    public void applyEffectsAfterShipCreation(ShipAPI ship, String id) {
 try{
        if ("lh_ledger".equals(id) && !ship.hasListenerOfClass(Ledger.class)) {
            Ledger ledger = new Ledger(ship);
            ship.addListener(ledger);
            ship.setCustomData(KEY, ledger);
        }
        if ("lh_widow".equals(id) && !ship.hasListenerOfClass(EmpBonus.class)) {
            ship.addListener(new EmpBonus(ship));
        }
    
 }catch(Throwable lhFail){Safe.fail("HeroHullmod.applyEffectsAfterShipCreation:30",lhFail);}
}

    public void advanceInCombat(ShipAPI ship, float amount) {
 try{
        if (Global.getCombatEngine() == null || Global.getCombatEngine().isPaused()) return;
        int index=HeroCampaign.heroIndex(ship.getHullSpec().getHullId());
        String hull=index<0?"":HeroCampaign.HERO[index];
        if ("lh_unbroken".equals(hull)) {
            float level = Math.min(1f, Math.max(0f, (1f-ship.getHullLevel())*2f));
            MutableShipStatsAPI s = ship.getMutableStats();
            s.getArmorDamageTakenMult().modifyMult("lh_scars", 1f-0.15f*level);
            s.getHullDamageTakenMult().modifyMult("lh_scars", 1f-0.15f*level);
            s.getBallisticRoFMult().modifyPercent("lh_scars", 10f*level);
            status(ship, "lh_scars", "Scars of Defiance", Math.round(15f*level)+"% damage reduction; +"+Math.round(10f*level)+"% ballistic fire rate");
        } else if ("lh_widows_wake".equals(hull)) {
            ShipAPI target = ship.getShipTarget();
            boolean active = validEnemy(ship, target) && target.getFluxTracker().isOverloaded() && within(ship,target,1000f);
            if (active) ship.getMutableStats().getMaxSpeed().modifyPercent("lh_widow",20f);
            else ship.getMutableStats().getMaxSpeed().unmodify("lh_widow");
            status(ship,"lh_widow","Predatory Discharge",active ? "+20% speed: overloaded prey" : "Select an overloaded enemy within 1000 units");
        } else if ("lh_red_ledger".equals(hull)) {
            Object data = ship.getCustomData().get(KEY);
            if (data instanceof Ledger) {
                Ledger ledger = (Ledger)data;
                ledger.advance(amount);
                status(ship,"lh_ledger","Unsettled Accounts", "+"+Math.round(ledger.bonus()*100f)+"% ballistic damage against marked target");
            }
        } else if ("lh_lamplighter".equals(hull)) {
            Object data = ship.getCustomData().get(KEY);
            if (!(data instanceof Guidance)) { data = new Guidance(); ship.setCustomData(KEY,data); }
            ((Guidance)data).advance(ship,Global.getCombatEngine().getShips());
        }
    
 }catch(Throwable lhFail){Safe.fail("HeroHullmod.advanceInCombat:41",lhFail);}
}

    private static void status(ShipAPI ship, String key, String title, String text) {
        if (ship == Global.getCombatEngine().getPlayerShip())
            Global.getCombatEngine().maintainStatusForPlayerShip(key, "graphics/hullmods/"+key+".png", title, text, false);
    }
    static boolean validEnemy(ShipAPI ship, ShipAPI target) {
        return target != null && target.isAlive() && !target.isHulk() && target.getOwner()!=ship.getOwner() && !target.isFighter();
    }
    static boolean within(ShipAPI a, ShipAPI b, float range) {
        float dx=a.getLocation().x-b.getLocation().x, dy=a.getLocation().y-b.getLocation().y;
        return dx*dx+dy*dy <= range*range;
    }

    public static class Ledger implements DamageDealtModifier {
        private final ShipAPI ship;
        private ShipAPI target;
        private final Map<ShipAPI,Float> progress=new HashMap<ShipAPI,Float>();
        public Ledger(ShipAPI ship) { this.ship=ship; }
        public float bonus() {
            Float value=progress.get(target);
            return value==null?0f:Math.min(3f,value)*0.05f;
        }
        public void advance(float amount) {
 try{
            float dt=Math.max(0f,amount);
            target=ship.getShipTarget();
            float range=0f;
            for (WeaponAPI weapon:ship.getAllWeapons()) {
                if (weapon.getType()==WeaponAPI.WeaponType.BALLISTIC && !weapon.isDecorative() && !weapon.isPermanentlyDisabled())
                    range=Math.max(range,weapon.getRange());
            }
            boolean building=validEnemy(ship,target) && range>0f && within(ship,target,range+target.getCollisionRadius());
            // Each opponent retains its own solution. Inactive solutions take eight seconds
            // to fade from full strength; changing targets cannot transfer the bonus.
            for (Iterator<Map.Entry<ShipAPI,Float>> it=progress.entrySet().iterator();it.hasNext();) {
                Map.Entry<ShipAPI,Float> entry=it.next();
                if (!validEnemy(ship,entry.getKey())) {it.remove();continue;}
                if (building && entry.getKey()==target) continue;
                float left=Math.max(0f,entry.getValue()-dt*3f/8f);
                if(left<=0f)it.remove();else entry.setValue(left);
            }
            if(building){
                Float value=progress.get(target);
                progress.put(target,Math.min(3f,(value==null?0f:value)+dt));
            }
        
 }catch(Throwable lhFail){Safe.fail("HeroHullmod.advance:93",lhFail);}
}
        public String modifyDamageDealt(Object param, CombatEntityAPI hit, DamageAPI damage, Vector2f point, boolean shieldHit) {
            if (hit!=target || ship.getShipTarget()!=target || bonus()<=0f || !validEnemy(ship,target)) return null;
            WeaponAPI weapon=null;
            if (param instanceof DamagingProjectileAPI) weapon=((DamagingProjectileAPI)param).getWeapon();
            else if (param instanceof BeamAPI) weapon=((BeamAPI)param).getWeapon();
            if (weapon==null || weapon.getShip()!=ship || weapon.getType()!=WeaponAPI.WeaponType.BALLISTIC) return null;
            damage.getModifier().modifyMult("lh_ledger",1f+bonus());
            return "lh_ledger";
        }
    }

    /** The custom EMP emitter handles its own +25%; this listener covers weapon EMP only. */
    public static class EmpBonus implements DamageDealtModifier {
        private final ShipAPI ship;
        public EmpBonus(ShipAPI ship) { this.ship=ship; }
        public String modifyDamageDealt(Object param, CombatEntityAPI target, DamageAPI damage, Vector2f point, boolean shieldHit) {
            if (param instanceof DamagingProjectileAPI || param instanceof BeamAPI || param instanceof EmpArcEntityAPI) {
                // A separate, marked EMP-only application avoids mutating a beam/projectile's
                // reusable DamageAPI and compounding its payload on later ticks or impacts.
                float extra=damage.getFluxComponent()*0.25f;
                if (damage.isDps()) extra*=damage.getDpsDuration();
                if (extra>0f && target!=null && point!=null && Global.getCombatEngine()!=null)
                    Global.getCombatEngine().applyDamage("lh_emp_bonus",target,point,0f,damage.getType(),extra,!shieldHit,false,ship,false);
            }
            return null;
        }
    }

    public static class Guidance {
        private final Set<ShipAPI> affected = new HashSet<ShipAPI>();
        public void advance(ShipAPI carrier, List<ShipAPI> ships) {
            Set<ShipAPI> now = new HashSet<ShipAPI>();
            if (carrier.isAlive() && !carrier.isHulk()) for (ShipAPI fighter:ships) {
                if (!fighter.isFighter() || !fighter.isAlive() || fighter.isHulk()) continue;
                FighterWingAPI wing=fighter.getWing();
                if (wing==null || wing.getSourceShip()!=carrier || !wing.isReturning(fighter) || !within(carrier,fighter,1000f)) continue;
                now.add(fighter);
                if (!fighter.hasListenerOfClass(ReturnWatch.class)) fighter.addListener(new ReturnWatch(fighter));
                MutableShipStatsAPI s=fighter.getMutableStats();
                s.getMaxSpeed().modifyPercent("lh_guidance",30f);
                s.getAcceleration().modifyPercent("lh_guidance",30f);
                s.getHullDamageTakenMult().modifyMult("lh_guidance",0.8f);
                s.getArmorDamageTakenMult().modifyMult("lh_guidance",0.8f);
                s.getShieldDamageTakenMult().modifyMult("lh_guidance",0.8f);
            }
            for (ShipAPI old:affected) if (!now.contains(old)) clear(old);
            affected.clear(); affected.addAll(now);
        }
        private void clear(ShipAPI fighter) {
            MutableShipStatsAPI s=fighter.getMutableStats();
            s.getMaxSpeed().unmodify("lh_guidance"); s.getAcceleration().unmodify("lh_guidance");
            s.getHullDamageTakenMult().unmodify("lh_guidance"); s.getArmorDamageTakenMult().unmodify("lh_guidance");
            s.getShieldDamageTakenMult().unmodify("lh_guidance");
        }
    }

    /** Runs on the fighter even if the carrier's hullmod stops advancing after destruction. */
    public static class ReturnWatch implements AdvanceableListener {
        private final ShipAPI fighter;
        public ReturnWatch(ShipAPI fighter) { this.fighter=fighter; }
        public void advance(float amount) {
 try{
            FighterWingAPI wing=fighter.getWing();
            ShipAPI source=wing==null?null:wing.getSourceShip();
            boolean active=source!=null && source.isAlive() && !source.isHulk()
                && HeroCampaign.heroIndex(source.getHullSpec().getHullId())==3
                && wing.isReturning(fighter) && within(source,fighter,1000f);
            if (!active) {
                MutableShipStatsAPI s=fighter.getMutableStats();
                s.getMaxSpeed().unmodify("lh_guidance");s.getAcceleration().unmodify("lh_guidance");
                s.getHullDamageTakenMult().unmodify("lh_guidance");s.getArmorDamageTakenMult().unmodify("lh_guidance");
                s.getShieldDamageTakenMult().unmodify("lh_guidance");
            }
        
 }catch(Throwable lhFail){Safe.fail("HeroHullmod.advance:176",lhFail);}
}
    }
}
