package legendaryhulls;

import java.util.*;
import kete.fo.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;

/** Persistent card in the existing Recruitment & Missions hub, not a second tab. */
public class HeroUpgradeIntel extends BaseIntelPlugin implements CrewIntelContent {
    public final int captain;
    // Intel conversation presentation only; the saved mission remains authoritative.
    private transient boolean talking;
    private transient int conversationStage,page;
    private transient String selectedDonor,message;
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
        if(r.phase==HeroUpgradeProgress.REQUEST)return "Obtain a "+plan.baseHull+" (or a faction or modded version) for "+plan.shipName+". Contact the captain to hand it over.";
        return "Serving together before the next upgrade request.";
    }
    public void createIntelInfo(TooltipMakerAPI t,ListInfoMode mode){t.addPara(getName(),0);t.addPara(status(),5);}
    public void createSmallDescription(TooltipMakerAPI t,float width,float height){describeInHub(t,width,height,null);}
    public void describeInHub(TooltipMakerAPI t,float width,float height,CrewButtons buttons) {
        HeroUpgrades.Record r=HeroUpgrades.record(captain);if(r==null)return;
        HeroUpgradePlans.Plan plan=HeroUpgrades.plan(r);
        if(message!=null)t.addPara(message,8);
        if(talking&&plan!=null&&plan.stage==conversationStage
            &&(r.phase==HeroUpgradeProgress.REQUEST||r.phase==HeroUpgradeProgress.READY)) {
            describeConversation(t,width,height,buttons,r,plan);return;
        }
        talking=false;
        t.addSectionHeading("Ship upgrade",Alignment.MID,5);t.addPara(status(),5);
        if(plan!=null) {
            t.addPara("Requested donor: a standard "+plan.baseHull+", or any faction or modded version of it. New ship: "+plan.shipName+".",8);
            t.addPara("No credit fee. Only the selected donor ship and this captain leave. Your original hero ship, other captains and Command Crew remain in your fleet. The donor's complete fitting, hullmods and condition are retained.",8);
        }
        if(r.phase==HeroUpgradeProgress.REQUEST) {
            t.addPara("The request waits indefinitely. If you did not have the hull during the conversation, acquire it, bring it into your fleet and return here. Handover requires your captain to be aboard; select the donor and confirm it in the conversation.",8);
            t.addPara("Available matching donors: "+HeroUpgrades.donors(r).size()+". Faction skins/custom hulls, flagships and AI-piloted hulls do not qualify. Stock damaged hulls do.",5);
            CrewButtons.add(buttons,t,"Discuss refit / choose donor","contact",width,26,10);
        } else if(r.phase==HeroUpgradeProgress.READY) {
            t.addPara("Travel to the marked market and contact the captain below to collect the ship. No deadline. If the market becomes hostile or disappears, the rendezvous moves to a nearby safe port.",8);
            if(getMapLocation(null)!=null)CrewButtons.add(buttons,t,"Show rendezvous on map","map",width,26,8);
            CrewButtons.add(buttons,t,"Contact captain / collect upgraded ship","contact",width,26,8);
        }
        if(!r.history.isEmpty()){t.addSectionHeading("Upgrade history",Alignment.MID,10);for(String entry:r.history)t.addPara(entry,5);}
    }
    private void describeConversation(TooltipMakerAPI t,float width,float height,CrewButtons buttons,
                                      HeroUpgrades.Record r,HeroUpgradePlans.Plan plan) {
        t.beginImageWithText(getIcon(),64).addPara(CaptainRoster.NAMES[captain],0);
        t.addImageWithText(5);
        if(r.phase==HeroUpgradeProgress.READY) {
            t.addPara("The refit is finished. "+(HeroUpgrades.market(r)==null?"I'm waiting for a safe port.":"I'm at "+HeroUpgrades.market(r).getName()+" with "+plan.shipName+"."),8);
            if(HeroUpgrades.atRendezvous(r))CrewButtons.add(buttons,t,"Welcome back / collect "+plan.shipName,"upgrade:collect",width,28,8);
            else t.addPara("Travel to the marked rendezvous before collecting the captain and ship. There is no deadline.",8);
        } else {
            t.addPara(HeroUpgradeText.reason(captain),8);
            t.addPara("Find me a standard "+plan.baseHull+", or any faction or modded version of one, and I'll take it in for conversion into "+plan.shipName+". I'll be away for thirty days. Keep my present ship.",8);
            t.addPara("No credits are charged. The selected donor's fitting, S-mods, D-mods and condition stay with it. Other officers and Command Crew remain in your fleet.",8);
            FleetMemberAPI selected=HeroUpgrades.member(selectedDonor);
            if(selectedDonor!=null&&!HeroUpgrades.donor(plan,selected))selectedDonor=null;
            if(selectedDonor!=null) {
                t.addSectionHeading("Confirm donor handover",Alignment.MID,10);
                t.addPara(selected.getShipName()+" ["+selected.getId()+"] will leave with this captain for thirty days. The original hero ship stays with you.",5);
                CrewButtons.add(buttons,t,"Confirm handover of "+selected.getShipName(),"upgrade:confirm",width,28,8);
                CrewButtons.add(buttons,t,"Choose another donor","upgrade:back",width,26,5);
            } else {
                List<FleetMemberAPI> donors=HeroUpgrades.donors(r);
                if(donors.isEmpty())t.addPara("No matching donor is available. Bring the exact standard hull into your fleet, use a different flagship and remove any AI core, then return here. Stock damaged hulls qualify. The request will wait.",8);
                int pages=Math.max(1,(donors.size()+5)/6);page=Math.max(0,Math.min(page,pages-1));
                for(int n=page*6;n<Math.min(donors.size(),(page+1)*6);n++) {
                    FleetMemberAPI donor=donors.get(n);
                    CrewButtons.add(buttons,t,"Use "+donor.getShipName()+" ("+donor.getHullSpec().getHullName()+")","upgrade:donor:"+donor.getId(),width,28,6);
                }
                if(page>0)CrewButtons.add(buttons,t,"Previous ships","upgrade:previous",width,26,5);
                if(page+1<pages)CrewButtons.add(buttons,t,"More ships","upgrade:next",width,26,5);
            }
        }
        CrewButtons.add(buttons,t,"Continue this conversation later","upgrade:later",width,26,10);
    }
    public void buttonPressConfirmed(Object id,IntelUIAPI ui) {
        if(ui==null)return;
        if("map".equals(id)){SectorEntityToken destination=getMapLocation(null);if(destination!=null)ui.showOnMap(destination);return;}
        HeroUpgrades.Record r=HeroUpgrades.record(captain);HeroUpgradePlans.Plan plan=HeroUpgrades.plan(r);
        if("upgrade:later".equals(id)){talking=false;selectedDonor=null;message=null;ui.updateUIForItem(CrewHub.ensure());return;}
        if(r==null||plan==null||!(r.phase==HeroUpgradeProgress.REQUEST||r.phase==HeroUpgradeProgress.READY)) {
            talking=false;selectedDonor=null;ui.updateUIForItem(CrewHub.ensure());return;
        }
        CampaignFleetAPI player=Global.getSector().getPlayerFleet();if(player==null||player.getBattle()!=null)return;
        String action=String.valueOf(id);
        if("contact".equals(action)) {
            talking=true;conversationStage=plan.stage;page=0;selectedDonor=null;message=null;
        } else if(talking&&conversationStage==plan.stage) {
            if("upgrade:next".equals(action)){page++;}
            else if("upgrade:previous".equals(action)){page--;}
            else if("upgrade:back".equals(action)){selectedDonor=null;message=null;}
            else if(r.phase==HeroUpgradeProgress.REQUEST&&action.startsWith("upgrade:donor:")) {
                String candidate=action.substring("upgrade:donor:".length());
                if(HeroUpgrades.donor(plan,HeroUpgrades.member(candidate))){selectedDonor=candidate;message=null;}
                else message="That donor is no longer available. Choose another ship.";
            } else if(r.phase==HeroUpgradeProgress.REQUEST&&"upgrade:confirm".equals(action)&&selectedDonor!=null) {
                message=HeroUpgrades.handover(captain,conversationStage,selectedDonor);
                if(message==null){talking=false;message="The captain has left with the donor for the thirty-day refit. Your original hero ship remains in the fleet.";}
                selectedDonor=null;
            } else if(r.phase==HeroUpgradeProgress.READY&&"upgrade:collect".equals(action)) {
                message=HeroUpgrades.collect(captain,conversationStage);
                if(message==null){talking=false;message="The captain has returned with "+plan.shipName+".";}
            } else return;
        } else return;
        // Render in the existing Intel panel. No nested modal game dialog is needed.
        ui.updateUIForItem(CrewHub.ensure());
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

