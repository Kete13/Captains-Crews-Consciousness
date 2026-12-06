package legendaryhulls;
import kete.fo.Safe;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;

/** A short energy overcharge after a completed Phase Skimmer cycle; no time dilation. */
public class PhaseEcho extends BaseHullMod {
    private static final String KEY="lh_phase_echo_state", ID="lh_phase_echo";
    public static class State { boolean skimming; float remaining; }
    public boolean isApplicableToShip(ShipAPI ship){return false;}
    public String getUnapplicableReason(ShipAPI ship){return "Unique to Afterimage.";}
    public void advanceInCombat(ShipAPI ship,float amount){
 try{
        if(Global.getCombatEngine()==null || Global.getCombatEngine().isPaused())return;
        update(ship,amount);
        if(ship==Global.getCombatEngine().getPlayerShip()) {
            State state=(State)ship.getCustomData().get(KEY);
            Global.getCombatEngine().maintainStatusForPlayerShip(ID,"graphics/hullmods/lh_phase_echo.png","Phase Echo",
                state.remaining>0f?"+20% energy damage and flux cost ("+Math.ceil(state.remaining)+"s)":"Completing a Phase Skimmer jump primes the weapons",false);
        }
    
 }catch(Throwable lhFail){Safe.fail("PhaseEcho.advanceInCombat:11",lhFail);}
}
    public static float update(ShipAPI ship,float amount){
        Object object=ship.getCustomData().get(KEY);
        if(!(object instanceof State)){object=new State();ship.setCustomData(KEY,object);}
        State state=(State)object;
        boolean active=ship.getSystem()!=null && ship.getSystem().isActive();
        state.remaining=Math.max(0f,state.remaining-Math.max(0f,amount));
        if(state.skimming && !active) state.remaining=3f;
        state.skimming=active;
        if(!ship.isAlive() || ship.isHulk())state.remaining=0f;
        MutableShipStatsAPI stats=ship.getMutableStats();
        if(state.remaining>0f){
            stats.getEnergyWeaponDamageMult().modifyPercent(ID,20f);
            stats.getEnergyWeaponFluxCostMod().modifyPercent(ID,20f);
        }else{
            stats.getEnergyWeaponDamageMult().unmodify(ID);
            stats.getEnergyWeaponFluxCostMod().unmodify(ID);
        }
        return state.remaining;
    }
}
