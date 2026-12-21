package legendaryhulls;
import kete.fo.Safe;

import java.util.*;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.characters.*;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.loading.VariantSource;
import com.fs.starfarer.api.util.Misc;

/** Transient campaign driver; every mission, held ship and officer lives in saved state. */
public final class HeroUpgrades implements EveryFrameScript {
    public static final String KEY="ccc_hero_upgrades_v1";
    public static class Record extends HeroUpgradeProgress {
        public int captain;
        public FleetMemberAPI ship;
        public OfficerDataAPI officer;
        public String marketId;
        public HeroUpgradeIntel intel;
        public List<String> history=new ArrayList<String>();
        public Record(int captain){this.captain=captain;requestAfterDays=threshold(new Random().nextFloat());}
    }
    @SuppressWarnings("unchecked")
    public static Map<Integer,Record> records() {
        Map<String,Object> data=Global.getSector().getPersistentData();
        Object old=data.get(KEY);
        if(!(old instanceof Map)){old=new LinkedHashMap<Integer,Record>();data.put(KEY,old);}
        return (Map<Integer,Record>)old;
    }
    public static Record record(int captain){return records().get(captain);}
    /** Read-only and safe during recruitment/load; never creates a mission. */
    public static boolean away(int captain) {
        if(captain<0||Global.getSector()==null)return false;
        Object old=Global.getSector().getPersistentData().get(KEY);
        if(!(old instanceof Map))return false;
        Object item=((Map<?,?>)old).get(captain);
        return item instanceof Record && ((Record)item).away();
    }
    public static void install() {
        Global.getSector().removeTransientScriptsOfClass(HeroUpgrades.class);
        Global.getSector().addTransientScript(new HeroUpgrades());
        for(Record r:records().values())if(r.phase!=HeroUpgradeProgress.WAITING||r.completedStage>1)ensureIntel(r);
    }
    static OfficerDataAPI serving(int captain) {
        CampaignFleetAPI player=Global.getSector().getPlayerFleet();
        if(player==null||!LegendRecruitment.recruited(captain))return null;
        for(OfficerDataAPI officer:player.getFleetData().getOfficersCopy())
            if(CaptainRoster.index(officer.getPerson())==captain)return officer;
        return null;
    }
    static int completed(int captain){Record r=record(captain);return r==null?1:r.completedStage;}
    static boolean prerequisites(int captain){return HeroUpgradePlans.prerequisites(captain,completed(30),completed(31))&&NinthThroneCaptains.prerequisites(captain,completed(captain));}
    static HeroUpgradePlans.Plan plan(Record r){return r==null?null:HeroUpgradePlans.next(r.captain,r.completedStage);}
    static void ensureIntel(Record r) {
        if(r.intel==null)r.intel=new HeroUpgradeIntel(r.captain);
        if(!Global.getSector().getIntelManager().getIntel(HeroUpgradeIntel.class).contains(r.intel))
            Global.getSector().getIntelManager().addIntel(r.intel,true);
    }
    static void notify(Record r) {
        ensureIntel(r);
        kete.fo.CrewBoard board=kete.fo.CrewHub.ensure();
        if(board!=null)board.openReport(r.intel);
        Global.getSector().getCampaignUI().addMessage(r.intel,
            com.fs.starfarer.api.campaign.comm.CommMessageAPI.MessageClickAction.INTEL_TAB,board);
    }
    public boolean isDone(){return false;}
    public boolean runWhilePaused(){return false;}
    public void advance(float amount) {
 try{
        if(Global.getSector().getPlayerFleet()==null)return;
        float days=Global.getSector().getClock().convertToDays(amount);
        Set<Integer> seen=new HashSet<Integer>();
        for(HeroUpgradePlans.Plan definition:HeroUpgradePlans.ALL) {
            int captain=definition.captain;if(!seen.add(captain))continue;
            OfficerDataAPI officer=serving(captain);Record r=record(captain);
            if(r==null){if(officer==null)continue;r=new Record(captain);records().put(captain,r);}
            if(captain==NinthThroneCaptains.AURELIAN)NinthThroneCaptains.settleAurelian();
            if(r.phase==HeroUpgradeProgress.DONE)continue;
            if(r.advance(days,officer!=null,prerequisites(captain))) {
                if(r.phase==HeroUpgradeProgress.REQUEST)notify(r);
                else if(r.phase==HeroUpgradeProgress.READY){relocate(r);notify(r);LegendReturnBarEvent.refresh();}
            }
            if(r.phase==HeroUpgradeProgress.READY)relocate(r);
        }
        CampaignFleetAPI player=Global.getSector().getPlayerFleet();
        if(player.getBattle()!=null||Global.getSector().getCampaignUI().isShowingDialog()
            ||Global.getSector().getCampaignUI().getCurrentCoreTab()!=null
            ||Global.getSector().getCampaignUI().isShowingMenu())return;
        for(Record r:records().values()) {
            boolean request=r.phase==HeroUpgradeProgress.REQUEST&&!r.requestPresented&&serving(r.captain)!=null;
            boolean ready=r.phase==HeroUpgradeProgress.READY&&!r.returnPresented&&market(r)!=null;
            if(!request&&!ready)continue;
            HeroUpgradePlans.Plan next=plan(r);if(next==null)continue;
            if(Global.getSector().getCampaignUI().showInteractionDialog(new HeroUpgradeDialog(r.captain,next.stage,ready),player)) {
                if(request)r.requestPresented=true;else r.returnPresented=true;
            }
            break; // Never stack multiple unsolicited conversations in one frame.
        }
    
 }catch(Throwable lhFail){Safe.fail("HeroUpgrades.advance:70",lhFail);}
}
    static boolean safe(MarketAPI market) {
        CampaignFleetAPI player=Global.getSector().getPlayerFleet();
        SectorEntityToken entity=market==null?null:market.getPrimaryEntity();
        return player!=null&&market!=null&&!market.isHidden()&&entity!=null&&!entity.isExpired()
            &&entity.getContainingLocation()!=null&&!market.getFaction().isHostileTo(player.getFaction());
    }
    public static MarketAPI market(Record r) {
        if(r==null||r.marketId==null||Global.getSector().getEconomy()==null)return null;
        MarketAPI market=Global.getSector().getEconomy().getMarket(r.marketId);
        return safe(market)?market:null;
    }
    /** A market that can convert and refit ships: a working Heavy Industry or Orbital Works. */
    public static boolean shipyard(MarketAPI market) {
        if(market==null)return false;
        try{
            for(String id:new String[]{com.fs.starfarer.api.impl.campaign.ids.Industries.HEAVYINDUSTRY,com.fs.starfarer.api.impl.campaign.ids.Industries.ORBITALWORKS}) {
                com.fs.starfarer.api.campaign.econ.Industry industry=market.getIndustry(id);
                if(industry!=null&&industry.isFunctional())return true;
            }
            return false;
        }catch(RuntimeException ex){return false;}
    }
    static void relocate(Record r) {
        if(market(r)!=null||Global.getSector().getEconomy()==null)return;
        String previous=r.marketId;r.marketId=null;
        MarketAPI closest=null;float distance=Float.MAX_VALUE;
        // The rendezvous is the nearest safe market with a shipyard (the ship is converted there); any safe market only when none is open to the player.
        for(int pass=0;pass<2&&closest==null;pass++)
        for(MarketAPI market:Global.getSector().getEconomy().getMarketsCopy())if(safe(market)&&(pass==1||shipyard(market))) {
            float candidate=Misc.getDistanceLY(Global.getSector().getPlayerFleet(),market.getPrimaryEntity());
            if(candidate<distance){distance=candidate;closest=market;}
        }
        if(closest!=null)r.marketId=closest.getId();
        if(previous!=null&&!Objects.equals(previous,r.marketId)) {
            r.returnPresented=false;notify(r);LegendReturnBarEvent.refresh();
        }
    }
    public static boolean atRendezvous(Record r) {
        MarketAPI market=market(r);if(market==null)return false;
        CampaignFleetAPI player=Global.getSector().getPlayerFleet();SectorEntityToken entity=market.getPrimaryEntity();
        return player.getContainingLocation()==entity.getContainingLocation()
            &&Misc.getDistance(player,entity)<=Math.max(500f,entity.getRadius()+200f);
    }
    static FleetMemberAPI member(String id) {
        CampaignFleetAPI player=Global.getSector().getPlayerFleet();if(player==null)return null;
        for(FleetMemberAPI member:player.getFleetData().getMembersListCopy())if(member.getId().equals(id))return member;
        return null;
    }
    public static boolean donor(HeroUpgradePlans.Plan plan,FleetMemberAPI member) {
        if(plan==null||member==null||member.isFighterWing()||member.isFlagship())return false;
        PersonAPI captain=member.getCaptain();
        if(captain!=null&&(captain.isPlayer()||captain.isAICore()))return false;
        return DonorHulls.matches(plan.baseHull,member.getHullSpec().getHullId());
    }
    /**
     * A faction or modded donor can have weapon slots or fighter bays the hero hull lacks. Whatever sat in them goes
     * to the player's cargo instead of staying fitted to a slot that no longer exists.
     */
    static void returnOrphans(ShipVariantAPI variant,CampaignFleetAPI player) {
        try {
            com.fs.starfarer.api.combat.ShipHullSpecAPI spec=variant.getHullSpec();
            for(String slot:new ArrayList<String>(variant.getNonBuiltInWeaponSlots())) {
                if(spec.getWeaponSlotAPI(slot)!=null)continue;
                String weapon=variant.getWeaponId(slot);variant.clearSlot(slot);
                if(weapon!=null&&player!=null)player.getCargo().addWeapons(weapon,1);
            }
            for(int bay=spec.getFighterBays();bay<variant.getWings().size();bay++) {
                String wing=variant.getWingId(bay);if(wing==null)continue;
                variant.setWingId(bay,null);
                if(player!=null)player.getCargo().addFighters(wing,1);
            }
        } catch(RuntimeException keep) { /* the handover itself still succeeds with the fit as it was */ }
    }
    public static List<FleetMemberAPI> donors(Record r) {
        List<FleetMemberAPI> out=new ArrayList<FleetMemberAPI>();
        CampaignFleetAPI player=Global.getSector().getPlayerFleet();if(player==null)return out;
        for(FleetMemberAPI member:player.getFleetData().getMembersListCopy())if(donor(plan(r),member))out.add(member);
        return out;
    }
    /** Validate first, then move one real ship and one real officer; rollback on failure. */
    public static String handover(int captain,int stage,String memberId) {
        Record r=record(captain);HeroUpgradePlans.Plan plan=plan(r);CampaignFleetAPI player=Global.getSector().getPlayerFleet();
        OfficerDataAPI officer=serving(captain);FleetMemberAPI ship=member(memberId);
        if(r==null||r.phase!=HeroUpgradeProgress.REQUEST||plan==null||plan.stage!=stage)return "This upgrade request has changed. Reopen it from Intel.";
        if(player==null||player.getBattle()!=null||officer==null)return "The captain must be present in your fleet before handover.";
        if(!donor(plan,ship)||player.getFleetData().getMembersListCopy().size()<=1)return "Bring the requested standard hull in your fleet, with another ship as flagship. Unassign any AI core first.";
        String arc=NinthThroneCaptains.handoverBlocked(captain,stage);if(arc!=null)return arc;
        ShipVariantAPI old=ship.getVariant();ShipVariantAPI converted;
        try {
            converted=old.clone();converted.setSource(VariantSource.REFIT);
            converted.setHullSpecAPI(Global.getSettings().getHullSpec(plan.hullId));
            returnOrphans(converted,player);
            converted.setHullVariantId(plan.hullId+"_refit_"+UUID.randomUUID().toString());
            // MagicLib stores the selected stock livery in variant tags. Keeping
            // that selection would paint over the newly converted custom hull.
            // This is the same prefix used by its removePaintjobFromShip method;
            // touching only data keeps MagicLib optional at runtime.
            for(String tag:new ArrayList<String>(converted.getTags()))
                if(tag.startsWith("ML_paintjob-"))converted.removeTag(tag);
            for(String builtIn:converted.getHullSpec().getBuiltInMods())converted.addPermaMod(builtIn);
            ShipOfLegend.protect(converted);
        } catch(RuntimeException ex) {
            Global.getLogger(HeroUpgrades.class).warn("Could not prepare hero conversion; no handover occurred",ex);
            return "The refit could not be prepared. Your ship and captain remain with you.";
        }
        PersonAPI person=officer.getPerson(),donorCaptain=ship.getCaptain();
        Map<FleetMemberAPI,PersonAPI> assignments=new LinkedHashMap<FleetMemberAPI,PersonAPI>();
        for(FleetMemberAPI m:player.getFleetData().getMembersListCopy())if(m.getCaptain()==person)assignments.put(m,person);
        String oldName=ship.getShipName();float hull=ship.getStatus().getHullFraction(),cr=ship.getRepairTracker().getCR();
        try {
            kete.fo.CaptainCrew.reconcile();
            ship.setCaptain(null);player.getFleetData().removeFleetMember(ship);
            for(FleetMemberAPI m:assignments.keySet()){m.setCaptain(null);CaptainTransfer.update(m);}
            player.getFleetData().removeOfficer(person);person.setFleet(null);
            ship.setVariant(converted,false,true);ship.setShipName(plan.shipName);
            ship.getStatus().setHullFraction(hull);ship.getRepairTracker().setCR(cr);
            r.ship=ship;r.officer=officer;r.marketId=null;
            if(!r.begin())throw new IllegalStateException("Upgrade phase changed during handover");
            relocate(r);// the rendezvous is the nearest qualifying market to where the captain leaves
        } catch(RuntimeException ex) {
            ship.setVariant(old,false,true);ship.setShipName(oldName);ship.getStatus().setHullFraction(hull);ship.getRepairTracker().setCR(cr);
            if(member(memberId)==null)player.getFleetData().addFleetMember(ship);
            ship.setCaptain(donorCaptain);
            for(Map.Entry<FleetMemberAPI,PersonAPI> entry:assignments.entrySet())entry.getKey().setCaptain(entry.getValue());
            if(player.getFleetData().getOfficerData(person)==null)player.getFleetData().addOfficer(officer);
            person.setFleet(player);r.ship=null;r.officer=null;r.phase=HeroUpgradeProgress.REQUEST;
            Global.getLogger(HeroUpgrades.class).warn("Rolled back failed upgrade handover",ex);
            return "The handover was cancelled. Your ship and captain remain with you.";
        }
        LegendRecruitment.syncLimit();kete.fo.Plugin.sync(true);notify(r);
        NinthThroneCaptains.finalHandover(captain,stage);
        return null;
    }
    public static String collect(int captain,int stage) {
        Record r=record(captain);HeroUpgradePlans.Plan plan=plan(r);CampaignFleetAPI player=Global.getSector().getPlayerFleet();
        if(r==null||r.phase!=HeroUpgradeProgress.READY||plan==null||plan.stage!=stage)return "This return has already been completed or is not ready.";
        relocate(r);
        if(player==null||player.getBattle()!=null||!atRendezvous(r))return "Meet the captain at the marked non-hostile market first.";
        if(r.ship==null||r.officer==null)return "The saved refit record is incomplete. Nothing has been granted; keep this save for diagnosis.";
        if(NinthThroneCaptains.finalStage(captain,stage)){OfficerDataAPI throne=NinthThroneCaptains.combinedOfficer(player);if(throne==null)return "The Ninth Throne could not be prepared. Nothing has been granted.";r.officer=throne;}
        PersonAPI person=r.officer.getPerson();FleetMemberAPI ship=r.ship;
        OfficerDataAPI existing=player.getFleetData().getOfficerData(person);
        boolean addedShip=member(ship.getId())==null;
        try {
            if(existing==null)player.getFleetData().addOfficer(r.officer);
            person.setFleet(player);
            if(addedShip)player.getFleetData().addFleetMember(ship);
            ship.setCaptain(person);CaptainTransfer.update(ship);
        } catch(RuntimeException ex) {
            ship.setCaptain(null);
            if(addedShip&&member(ship.getId())!=null)player.getFleetData().removeFleetMember(ship);
            if(existing==null)player.getFleetData().removeOfficer(person);
            person.setFleet(null);
            Global.getLogger(HeroUpgrades.class).warn("Rolled back failed upgrade return",ex);
            return "The reunion could not be completed. The captain and ship are still waiting here.";
        }
        r.history.add(plan.shipName+" collected at "+market(r).getName()+".");
        boolean more=HeroUpgradePlans.next(captain,plan.stage)!=null;
        r.returned(more,HeroUpgradeProgress.threshold(new Random().nextFloat()));
        NinthThroneCaptains.settleAurelian();
        r.ship=null;r.officer=null;r.marketId=null;
        HeroLiveries.syncUnlocks();
        LegendRecruitment.syncLimit();kete.fo.Plugin.sync(true);
        // The Ninth Throne's return plays as its own scene instead of the generic report.
        if(NinthThroneCaptains.finalStage(captain,plan.stage))ensureIntel(r);else notify(r);
        NinthThroneCaptains.collected(captain,plan.stage);
        return null;
    }
}

