package kete.fo;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.ui.CustomPanelAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import lunalib.lunaRefit.BaseRefitButton;
import lunalib.lunaRefit.LunaRefitManager;

/** Uses LunaLib's public refit extension rather than reflecting into the game UI. */
public class RefitButton extends BaseRefitButton implements RefitControls {
    private CrewRefitPanel opened;

    public static void register() {
        BaseRefitButton existing = LunaRefitManager.getFirstButtonOfClass(RefitButton.class);
        if (existing == null) LunaRefitManager.addRefitButton(new RefitButton());
        else if (existing instanceof RefitButton) ((RefitButton) existing).onPanelClose(null, null, null);
    }

    @Override public String getButtonName(FleetMemberAPI member, ShipVariantAPI variant) {
        return "First officers (" + Plugin.assigned(member.getId()).size() + "/" + Role.slots(variant.getHullSpec().getHullSize()) + ")";
    }
    @Override public String getIconName(FleetMemberAPI member, ShipVariantAPI variant) {
        return "graphics/hullmods/operations_center.png";
    }
    @Override public int getOrder(FleetMemberAPI member, ShipVariantAPI variant) { return 20; }
    @Override public boolean shouldShow(FleetMemberAPI member, ShipVariantAPI variant, MarketAPI market) {
        return Plugin.state() != null && member != null && variant != null && !member.isFighterWing() && Plugin.member(member.getId()) != null;
    }
    @Override public boolean hasTooltip(FleetMemberAPI member, ShipVariantAPI variant, MarketAPI market) { return true; }
    @Override public float getToolipWidth(FleetMemberAPI member, ShipVariantAPI variant, MarketAPI market) { return 380; }
    @Override public void addTooltip(TooltipMakerAPI tooltip, FleetMemberAPI member, ShipVariantAPI variant, MarketAPI market) {
        tooltip.addPara(getButtonName(member, variant), 0);
        tooltip.addPara("View this ship's first officers or assign officers from your roster.", 5);
        if (Plugin.assigned(member.getId()).isEmpty()) tooltip.addPara("No first officers assigned.", 8);
        for (Plugin.Officer officer : Plugin.assigned(member.getId())) CrewRefitPanel.describe(tooltip, officer, 36);
        if (!Plugin.captain(member)) tooltip.addPara("Bridge bonuses are suspended until a captain is assigned.", 8);
    }
    @Override public boolean hasPanel(FleetMemberAPI member, ShipVariantAPI variant, MarketAPI market) { return true; }
    @Override public float getPanelWidth(FleetMemberAPI member, ShipVariantAPI variant) {
        return Math.min(820, Global.getSettings().getScreenWidth() - 80);
    }
    @Override public float getPanelHeight(FleetMemberAPI member, ShipVariantAPI variant) {
        return Math.min(660, Global.getSettings().getScreenHeight() - 120);
    }
    @Override public void initPanel(CustomPanelAPI background, FleetMemberAPI member, ShipVariantAPI variant, MarketAPI market) {
        opened = new CrewRefitPanel(this, background, member, variant);
        opened.initialise();
    }
    @Override public void onPanelClose(FleetMemberAPI member, ShipVariantAPI variant, MarketAPI market) {
        if (opened != null) opened.dispose();
        opened = null;
    }
    @Override public void advance(FleetMemberAPI member, ShipVariantAPI variant, Float amount, MarketAPI market) {
        if (opened != null) opened.observeRefit(member, variant);
    }
    @Override public void applyChanges() {
        // LunaLib saves the supplied edited variant and rebuilds its preview.
        refreshVariant();
        refreshButtonList();
    }
}
