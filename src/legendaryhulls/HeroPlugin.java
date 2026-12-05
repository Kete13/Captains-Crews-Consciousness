package legendaryhulls;

import com.fs.starfarer.api.BaseModPlugin;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.PluginPick;
import com.fs.starfarer.api.combat.ShipAIPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;

public class HeroPlugin extends BaseModPlugin {
    public void onApplicationLoad() throws Exception {ExternalHeroes.define(SeveredSkills.KEY,SeveredSkills.INDEX,"convergence",true);LegendaryCaptains.preloadPortraits();kete.fo.DossierCrew.load();kete.fo.AiVariety.load();kete.fo.AiChatter.load();new kete.fo.Plugin().onApplicationLoad();FiveVariants.install();HeroLiveries.loadLighting();}
    public void onGameLoad(boolean newGame) {
        MissionMarkers.migrateLegacyHyperspaceRelays();
        LegendaryCaptains.preloadPortraits();
        new kete.fo.Plugin().onGameLoad(newGame);
        kete.fo.NamedCrew.install();
        kete.fo.DossierCrew.install();
        kete.fo.NpcCrew.install();
        kete.fo.AiVariety.install();
        Global.getSector().removeTransientScriptsOfClass(HeroCampaign.class);
        Global.getSector().addTransientScript(new HeroCampaign());
        for (com.fs.starfarer.api.campaign.CampaignEventListener old : new java.util.ArrayList<com.fs.starfarer.api.campaign.CampaignEventListener>(Global.getSector().getAllListeners()))
            if (old instanceof HeroOwnership || old instanceof LegendRecruitment || old instanceof SixSalvage || old instanceof GroupCampaign || old instanceof ConversationCampaign) Global.getSector().removeListener(old);
        Global.getSector().getListenerManager().removeListenerOfClass(HeroOwnership.class);
        Global.getSector().removeTransientScriptsOfClass(LegendRecruitment.class);
        LegendRecruitment.syncLimit();
        HeroUpgrades.install();
        HeroLiveries.onGameLoad();
        LegendRecruitment recruitment=new LegendRecruitment();
        Global.getSector().addTransientScript(recruitment);
        Global.getSector().addTransientListener(recruitment);
        Global.getSector().unregisterPlugin("lh_recruitment_interactions");
        Global.getSector().registerPlugin(new LegendCampaignPlugin());
        com.fs.starfarer.api.impl.campaign.intel.bar.events.BarEventManager bars=com.fs.starfarer.api.impl.campaign.intel.bar.events.BarEventManager.getInstance();
        for(java.util.Iterator<com.fs.starfarer.api.impl.campaign.intel.bar.events.BarEventManager.GenericBarEventCreator> it=bars.getCreators().iterator();it.hasNext();)if(it.next() instanceof LegendBarEvent.Creator)it.remove();
        LegendSettings.install();
        LegendBarEvent.resetOnLoad();
        LegendDebugBarEvent.install();
        LegendReturnBarEvent.refresh();
        NinthThroneCaptains.install();
        if(Global.getSector().getEconomy()!=null)
            for(com.fs.starfarer.api.campaign.econ.MarketAPI market:Global.getSector().getEconomy().getMarketsCopy())LegendDebugBarEvent.ensureMarket(market);
        Global.getSector().addTransientListener(new SixSalvage());
        Global.getSector().removeTransientScriptsOfClass(GroupCampaign.class);GroupCampaign groups=new GroupCampaign();Global.getSector().addTransientScript(groups);Global.getSector().addTransientListener(groups);
        Global.getSector().removeTransientScriptsOfClass(ConversationCampaign.class);
        ConversationCampaign conversations=new ConversationCampaign();Global.getSector().addTransientScript(conversations);Global.getSector().addTransientListener(conversations);
        CaptainConversations.refresh();
        HeroOwnership ownership=new HeroOwnership();
        Global.getSector().addTransientListener(ownership);
        Global.getSector().getListenerManager().addListener(ownership,true);
    }
    public PluginPick<ShipAIPlugin> pickShipAI(FleetMemberAPI member, ShipAPI ship){kete.fo.AiChatter.ensure();return kete.fo.AiVariety.pickShipAI(member,ship);}
}


