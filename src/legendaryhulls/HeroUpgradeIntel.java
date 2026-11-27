package legendaryhulls;

import java.util.*;
import kete.fo.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;

/** Persistent card in the existing Recruitment & Missions hub, not a second tab. */
public class HeroUpgradeIntel extends BaseIntelPlugin implements CrewIntelContent {
    public final int captain;
    public HeroUpgradeIntel(int captain){this.captain=captain;}
    public boolean isHidden(){return true;}
    public String getName(){return CaptainRoster.NAMES[captain]+" - ship upgrades";}
    public String getIcon(){LegendaryCaptains.loadPortrait(captain);return LegendaryCaptains.portrait(captain);}
    public boolean hasSmallDescription(){return true;}
    public String status() {
        HeroUpgrades.Record r=HeroUpgrades.record(captain);HeroUpgradePlans.Plan plan=HeroUpgrades.plan(r);
        if(r==null)return "No upgrade request.";
        if(r.phase==HeroUpgradeProgress.DONE)return "All planned upgrades complete.";
        if(r.phase==HeroUpgradeProgress.REFIT)return "Captain away: "+Math.max(0,(int)Math.ceil(30-r.refitDays))+" days until refit completion.";
        if(r.phase==HeroUpgradeProgress.READY)return HeroUpgrades.market(r)==null?"Refit complete; waiting for a safe rendezvous market.":"Ready to return: meet at "+HeroUpgrades.market(r).getName()+".";
        if(r.phase==HeroUpgradeProgress.REQUEST)return "Obtain a standard "+plan.baseHull+" for "+plan.shipName+". Contact the captain to hand it over.";
        return "Serving together before the next upgrade request.";
    }
    public void createIntelInfo(TooltipMakerAPI t,ListInfoMode mode){t.addPara(getName(),0);t.addPara(status(),5);}
    public void createSmallDescription(TooltipMakerAPI t,float width,float height){describeInHub(t,width,height,null);}
    public void describeInHub(TooltipMakerAPI t,float width,float height,CrewButtons buttons) {
        HeroUpgrades.Record r=HeroUpgrades.record(captain);if(r==null)return;
        HeroUpgradePlans.Plan plan=HeroUpgrades.plan(r);
        t.addSectionHeading("Ship upgrade",Alignment.MID,5);t.addPara(status(),5);
        if(plan!=null) {
            t.addPara("Requested donor: standard vanilla "+plan.baseHull+". New ship: "+plan.shipName+".",8);
            t.addPara("No credit fee. Only the selected donor ship and this captain leave. Your original hero ship, other captains and Command Crew remain in your fleet. The donor's complete fitting, hullmods and condition are retained.",8);
        }
        if(r.phase==HeroUpgradeProgress.REQUEST) {
            t.addPara("The request waits indefinitely. If you did not have the hull during the conversation, acquire it, bring it into your fleet and return here. Handover requires your captain to be aboard; select the donor and confirm it in the conversation.",8);
            t.addPara("Available matching donors: "+HeroUpgrades.donors(r).size()+". Faction skins/custom hulls, flagships and AI-piloted hulls do not qualify. Stock damaged hulls do.",5);
            CrewButtons.add(buttons,t,"Contact captain / hand over donor","contact",width,26,10);
        } else if(r.phase==HeroUpgradeProgress.READY) {
            t.addPara("Travel to the marked market and contact the captain below to collect the ship. No deadline. If the market becomes hostile or disappears, the rendezvous moves to a nearby safe port.",8);
            if(getMapLocation(null)!=null)CrewButtons.add(buttons,t,"Show rendezvous on map","map",width,26,8);
            CrewButtons.add(buttons,t,"Contact captain / collect upgraded ship","contact",width,26,8);
        }
        if(!r.history.isEmpty()){t.addSectionHeading("Upgrade history",Alignment.MID,10);for(String entry:r.history)t.addPara(entry,5);}
    }
    public void buttonPressConfirmed(Object id,IntelUIAPI ui) {
        if(ui==null)return;
        if("map".equals(id)){SectorEntityToken destination=getMapLocation(null);if(destination!=null)ui.showOnMap(destination);return;}
        if(!"contact".equals(id))return;
        HeroUpgrades.Record r=HeroUpgrades.record(captain);HeroUpgradePlans.Plan plan=HeroUpgrades.plan(r);
        if(r==null||plan==null||!(r.phase==HeroUpgradeProgress.REQUEST||r.phase==HeroUpgradeProgress.READY))return;
        CampaignFleetAPI player=Global.getSector().getPlayerFleet();if(player==null||player.getBattle()!=null)return;
        HeroUpgradeDialog dialog=new HeroUpgradeDialog(captain,plan.stage,r.phase==HeroUpgradeProgress.READY);
        dialog.setClose(()->ui.updateUIForItem(CrewHub.ensure()));ui.showDialog(player,dialog);
    }
    public SectorEntityToken getMapLocation(SectorMapAPI map) {
        HeroUpgrades.Record r=HeroUpgrades.record(captain);
        return r!=null&&r.phase==HeroUpgradeProgress.READY&&HeroUpgrades.market(r)!=null?HeroUpgrades.market(r).getPrimaryEntity():null;
    }
    public Set<String> getIntelTags(SectorMapAPI map) {
        Set<String> tags=new HashSet<String>();HeroUpgrades.Record r=HeroUpgrades.record(captain);
        if(r!=null&&r.phase==HeroUpgradeProgress.DONE)tags.add("Completed");
        else{tags.add("Missions");tags.add("Accepted");}return tags;
    }
}
