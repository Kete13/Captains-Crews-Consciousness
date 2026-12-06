package legendaryhulls;
import kete.fo.Safe;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.listeners.ShipRecoveryListener;
import com.fs.starfarer.api.fleet.FleetMemberAPI;

/** Record acquisition at the transaction, not a later periodic census. */
public class HeroOwnership extends BaseCampaignEventListener implements ShipRecoveryListener {
    public HeroOwnership() { super(false); }
    @SuppressWarnings("unchecked")
    public static Set<String> claimed() {
        Object value=Global.getSector().getPersistentData().get("lh_claimed_v2");
        if (!(value instanceof Set)) { value=new HashSet<String>(); Global.getSector().getPersistentData().put("lh_claimed_v2",value); }
        return (Set<String>)value;
    }
    public static void mark(FleetMemberAPI member) {
        if (member==null || member.getHullSpec()==null) return;
        int i=HeroCampaign.heroIndex(member.getHullSpec().getHullId());
        if (i>=0) {ShipOfLegend.protect(member.getVariant());claimed().add(HeroCampaign.HERO[i]);}
        else if (NinthThroneShips.isShip(member.getHullSpec().getHullId())) ShipOfLegend.protect(member.getVariant());
    }
    public void reportShipsRecovered(List<FleetMemberAPI> ships,InteractionDialogAPI dialog) {
 try{
        for (FleetMemberAPI member:ships){mark(member);int i=HeroCampaign.heroIndex(member.getHullSpec().getHullId());if(i>=0)LegendRecruitment.discover(i);}
    
 }catch(Throwable lhFail){Safe.fail("HeroOwnership.reportShipsRecovered:23",lhFail);}
}
    public void reportPlayerMarketTransaction(PlayerMarketTransaction transaction) {
 try{
        for (PlayerMarketTransaction.ShipSaleInfo info:transaction.getShipsBought()) mark(info.getMember());
        // A sale is also proof of prior player ownership, including an immediate sale after upgrading.
        for (PlayerMarketTransaction.ShipSaleInfo info:transaction.getShipsSold()) mark(info.getMember());
    
 }catch(Throwable lhFail){Safe.fail("HeroOwnership.reportPlayerMarketTransaction:26",lhFail);}
}
}
