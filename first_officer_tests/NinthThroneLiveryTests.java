package legendaryhulls;

import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.SettingsAPI;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.*;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import org.magiclib.paintjobs.MagicPaintjobManager;

/** Fleet and storage recovery without changing existing hero recruitment rules. */
public class NinthThroneLiveryTests {
    static int checks;
    static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
        checks++;
    }
    static boolean magic=true;
    static List<FleetMemberAPI> active=new ArrayList<FleetMemberAPI>();
    static List<FleetMemberAPI> stored=new ArrayList<FleetMemberAPI>();
    public static void main(String[] args) throws Exception {
        Object manager=HeroLiveryTests.proxy(SettingsAPI.class.getMethod("getModManager").getReturnType(),
            (m,a)->m.getName().equals("isModEnabled") ? ("MagicLib".equals(a[0]) && magic) : null);
        Global.setSettings(HeroLiveryTests.proxy(SettingsAPI.class,
            (m,a)->m.getName().equals("getModManager") ? manager : null));
        FleetDataAPI fleetData=HeroLiveryTests.proxy(FleetDataAPI.class,
            (m,a)->m.getName().equals("getMembersListCopy") ? active : null);
        FleetDataAPI storageData=HeroLiveryTests.proxy(FleetDataAPI.class,
            (m,a)->m.getName().equals("getMembersListCopy") ? stored : null);
        CampaignFleetAPI fleet=HeroLiveryTests.proxy(CampaignFleetAPI.class,
            (m,a)->m.getName().equals("getFleetData") ? fleetData : null);
        CargoAPI cargo=HeroLiveryTests.proxy(CargoAPI.class,
            (m,a)->m.getName().equals("getMothballedShips") ? storageData : null);
        SubmarketAPI storage=HeroLiveryTests.proxy(SubmarketAPI.class,
            (m,a)->m.getName().equals("getSpecId") ? "storage" : m.getName().equals("getCargo") ? cargo : null);
        FleetDataAPI saleData=HeroLiveryTests.proxy(FleetDataAPI.class,
            (m,a)->m.getName().equals("getMembersListCopy") ? Arrays.asList(HeroLiveryTests.ship("ccc_nt_joint_invictus")) : null);
        CargoAPI saleCargo=HeroLiveryTests.proxy(CargoAPI.class,
            (m,a)->m.getName().equals("getMothballedShips") ? saleData : null);
        SubmarketAPI sale=HeroLiveryTests.proxy(SubmarketAPI.class,
            (m,a)->m.getName().equals("getSpecId") ? "open_market" : m.getName().equals("getCargo") ? saleCargo : null);
        MarketAPI market=HeroLiveryTests.proxy(MarketAPI.class,
            (m,a)->m.getName().equals("getSubmarketsCopy") ? Arrays.asList(storage,sale) : null);
        EconomyAPI economy=HeroLiveryTests.proxy(EconomyAPI.class,
            (m,a)->m.getName().equals("getMarketsCopy") ? Arrays.asList(market) : null);
        final Map<String,Object> data=new HashMap<String,Object>();
        Global.setSector(HeroLiveryTests.proxy(SectorAPI.class,(m,a)->
            m.getName().equals("getPersistentData") ? data : m.getName().equals("getPlayerFleet") ? fleet :
            m.getName().equals("getEconomy") ? economy : null));
        MagicPaintjobManager.unlocked.clear();MagicPaintjobManager.calls=0;
        active.add(HeroLiveryTests.ship("enforcer"));
        HeroLiveries.onGameLoad();
        check(MagicPaintjobManager.calls==0,"vanilla hull and market stock cannot unlock the set");
        active.add(HeroLiveryTests.ship("ccc_nt_valeria_enforcer"));
        stored.add(HeroLiveryTests.ship("ccc_nt_aurelian_eagle_default_D"));
        HeroLiveries.syncUnlocks();
        check(MagicPaintjobManager.unlocked.contains("ccc_nt_valeria_enforcer_paintjob"),"fleet acquisition unlocks correct livery");
        check(MagicPaintjobManager.unlocked.contains("ccc_nt_aurelian_eagle_paintjob"),"stored D-hull catches up");
        check(MagicPaintjobManager.calls==2,"no unrelated stage unlocked");
        active.clear();stored.clear();HeroLiveries.onGameLoad();HeroLiveries.syncUnlocks();
        check(MagicPaintjobManager.calls==2,"sale/loss and reload preserve unlocks without duplicate calls");
        active.add(HeroLiveryTests.ship("ccc_nt_joint_invictus_frame"));magic=false;
        HeroLiveries.onGameLoad();check(MagicPaintjobManager.calls==2,"optional MagicLib absence");
        magic=true;HeroLiveries.syncUnlocks();
        check(MagicPaintjobManager.unlocked.contains("ccc_nt_joint_invictus_paintjob"),"frame identity recovery");
        System.out.println("PASS: "+checks+" Ninth Throne livery checks");
    }
}
