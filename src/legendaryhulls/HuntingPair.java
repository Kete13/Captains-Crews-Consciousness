package legendaryhulls;
import kete.fo.Safe;
import java.util.List;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;

public class HuntingPair extends BaseHullMod {
    public boolean isApplicableToShip(ShipAPI ship){return false;}
    public String getUnapplicableReason(ShipAPI ship){return "Unique to Bloodhound and Headsman.";}
    public void advanceInCombat(ShipAPI ship,float amount){
 try{
        if(Global.getCombatEngine()==null || Global.getCombatEngine().isPaused())return;
        boolean active=update(ship,Global.getCombatEngine().getShips());
        if(ship==Global.getCombatEngine().getPlayerShip())Global.getCombatEngine().maintainStatusForPlayerShip(
            "lh_hunting_pair","graphics/hullmods/lh_hunting_pair.png","Hunting Pair",
            active?"Partner nearby: +10% flux dissipation":"Bring the partner within 1200 units",false);
    
 }catch(Throwable lhFail){Safe.fail("HuntingPair.advanceInCombat:9",lhFail);}
}
    public static boolean update(ShipAPI ship,List<ShipAPI> ships){
        int index=HeroCampaign.heroIndex(ship.getHullSpec().getHullId());
        int partner=index==7?8:index==8?7:-1;
        boolean active=false;
        if(partner>=0 && ship.isAlive() && !ship.isHulk() && ships!=null)for(ShipAPI other:ships){
            if(other==ship || !other.isAlive() || other.isHulk() || other.getOwner()!=ship.getOwner())continue;
            if(HeroCampaign.heroIndex(other.getHullSpec().getHullId())==partner && HeroHullmod.within(ship,other,1200f)){
                active=true;break;
            }
        }
        if(active)ship.getMutableStats().getFluxDissipation().modifyPercent("lh_hunting_pair",10f);
        else ship.getMutableStats().getFluxDissipation().unmodify("lh_hunting_pair");
        return active;
    }
}
