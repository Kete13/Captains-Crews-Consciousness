package legendaryhulls;
import kete.fo.Safe;

import com.fs.starfarer.api.BaseModPlugin;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.PluginPick;
import com.fs.starfarer.api.combat.ShipAIPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;

public class HeroPlugin extends BaseModPlugin {
    public void onApplicationLoad() throws Exception {ExternalHeroes.define(SeveredSkills.KEY,SeveredSkills.INDEX,"convergence",true);LegendaryCaptains.preloadPortraits();kete.fo.DossierCrew.load();kete.fo.AiVariety.load();kete.fo.AiChatter.load();new kete.fo.Plugin().onApplicationLoad();FiveVariants.install();HeroLiveries.loadLighting();kete.fo.Safe.run("HeroPlugin.voicePlayback",VoicePlayback::install);}
    /** Each feature installs on its own: one failing step is logged and skipped instead of stopping the game loading (or leaving the later features uninstalled). */
    public void onGameLoad(boolean newGame) {
        Safe.run("HeroPlugin.onGameLoad:0",()->{

        MissionMarkers.migrateLegacyHyperspaceRelays();
        });
        Safe.run("HeroPlugin.onGameLoad:markerArt",()->{
        MissionMarkers.preload();MissionMarkers.migrateArt();
        });
        Safe.run("HeroPlugin.onGameLoad:groups",()->{
        CaptainGroups.sync();
        });
        Safe.run("HeroPlugin.onGameLoad:cards",()->{
        RecruitmentIntel.sync(true);
        });
        Safe.run("HeroPlugin.onGameLoad:1",()->{
        LegendaryCaptains.preloadPortraits();
        });
        Safe.run("HeroPlugin.onGameLoad:2",()->{
        new kete.fo.Plugin().onGameLoad(newGame);
        });
        Safe.run("HeroPlugin.onGameLoad:3",()->{
        kete.fo.NamedCrew.install();
        });
        Safe.run("HeroPlugin.onGameLoad:4",()->{
        kete.fo.DossierCrew.install();
        });
        Safe.run("HeroPlugin.onGameLoad:5",()->{
        kete.fo.NpcCrew.install();
        });
        Safe.run("HeroPlugin.onGameLoad:6",()->{
        kete.fo.AiVariety.install();
        });
        Safe.run("HeroPlugin.onGameLoad:7",()->{
        Global.getSector().removeTransientScriptsOfClass(HeroCampaign.class);
        Global.getSector().addTransientScript(new HeroCampaign());
        });
        Safe.run("HeroPlugin.onGameLoad:9",()->{
        for (com.fs.starfarer.api.campaign.CampaignEventListener old : new java.util.ArrayList<com.fs.starfarer.api.campaign.CampaignEventListener>(Global.getSector().getAllListeners()))
            if (old instanceof HeroOwnership || old instanceof LegendRecruitment || old instanceof SixSalvage || old instanceof GroupCampaign || old instanceof ConversationCampaign) Global.getSector().removeListener(old);
        });
        Safe.run("HeroPlugin.onGameLoad:10",()->{
        Global.getSector().getListenerManager().removeListenerOfClass(HeroOwnership.class);
        });
        Safe.run("HeroPlugin.onGameLoad:11",()->{
        Global.getSector().removeTransientScriptsOfClass(LegendRecruitment.class);
        });
        Safe.run("HeroPlugin.onGameLoad:12",()->{
        LegendRecruitment.syncLimit();
        });
        Safe.run("HeroPlugin.onGameLoad:13",()->{
        HeroUpgrades.install();
        });
        Safe.run("HeroPlugin.onGameLoad:14",()->{
        HeroLiveries.onGameLoad();
        });
        Safe.run("HeroPlugin.onGameLoad:15",()->{
        LegendRecruitment recruitment=new LegendRecruitment();
        Global.getSector().addTransientScript(recruitment);
        Global.getSector().addTransientListener(recruitment);
        });
        Safe.run("HeroPlugin.onGameLoad:18",()->{
        Global.getSector().unregisterPlugin("lh_recruitment_interactions");
        });
        Safe.run("HeroPlugin.onGameLoad:19",()->{
        Global.getSector().registerPlugin(new LegendCampaignPlugin());
        });
        Safe.run("HeroPlugin.onGameLoad:20",()->{
        com.fs.starfarer.api.impl.campaign.intel.bar.events.BarEventManager bars=com.fs.starfarer.api.impl.campaign.intel.bar.events.BarEventManager.getInstance();
        for(java.util.Iterator<com.fs.starfarer.api.impl.campaign.intel.bar.events.BarEventManager.GenericBarEventCreator> it=bars.getCreators().iterator();it.hasNext();)if(it.next() instanceof LegendBarEvent.Creator)it.remove();
        });
        Safe.run("HeroPlugin.onGameLoad:22",()->{
        LegendSettings.install();
        });
        Safe.run("HeroPlugin.onGameLoad:23",()->{
        LegendBarEvent.resetOnLoad();
        });
        Safe.run("HeroPlugin.onGameLoad:24",()->{
        LegendDebugBarEvent.install();
        });
        Safe.run("HeroPlugin.onGameLoad:25",()->{
        LegendReturnBarEvent.refresh();
        });
        Safe.run("HeroPlugin.onGameLoad:26",()->{
        NinthThroneCaptains.install();
        });
        Safe.run("HeroPlugin.onGameLoad:27",()->{
        if(Global.getSector().getEconomy()!=null)
            for(com.fs.starfarer.api.campaign.econ.MarketAPI market:Global.getSector().getEconomy().getMarketsCopy())LegendDebugBarEvent.ensureMarket(market);
        });
        Safe.run("HeroPlugin.onGameLoad:28",()->{
        Global.getSector().addTransientListener(new SixSalvage());
        });
        Safe.run("HeroPlugin.onGameLoad:29",()->{
        Global.getSector().removeTransientScriptsOfClass(GroupCampaign.class);GroupCampaign groups=new GroupCampaign();Global.getSector().addTransientScript(groups);Global.getSector().addTransientListener(groups);
        });
        Safe.run("HeroPlugin.onGameLoad:30",()->{
        Global.getSector().removeTransientScriptsOfClass(ConversationCampaign.class);
        ConversationCampaign conversations=new ConversationCampaign();Global.getSector().addTransientScript(conversations);Global.getSector().addTransientListener(conversations);
        });
        Safe.run("HeroPlugin.onGameLoad:32",()->{
        CaptainConversations.refresh();
        });
        Safe.run("HeroPlugin.onGameLoad:33",()->{
        HeroOwnership ownership=new HeroOwnership();
        Global.getSector().addTransientListener(ownership);
        Global.getSector().getListenerManager().addListener(ownership,true);
        });
    }
    public PluginPick<ShipAIPlugin> pickShipAI(FleetMemberAPI member, ShipAPI ship){kete.fo.AiChatter.ensure();return kete.fo.AiVariety.pickShipAI(member,ship);}
}


