package legendaryhulls;

import java.util.*;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.loading.VariantSource;
import com.fs.starfarer.api.campaign.econ.*;
import com.fs.starfarer.api.impl.campaign.DerelictShipEntityPlugin;
import com.fs.starfarer.api.impl.campaign.DerelictShipEntityPlugin.DerelictShipData;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.special.ShipRecoverySpecial.*;
import com.fs.starfarer.api.impl.campaign.procgen.themes.BaseThemeGenerator;
import com.fs.starfarer.api.impl.campaign.ids.*;
import com.fs.starfarer.api.util.Misc;

/** Reconcile live copies before spawning. Only acquisition permanently retires a hero. */
public class HeroCampaign implements EveryFrameScript {
    public static final String[] BASE={"onslaught","omen","hammerhead","heron","apogee","conquest","medusa","wolf","sunder","doom","astral","atlas","dominator","paragon","odyssey","retribution","executor","legion","afflictor","tempest","manticore","monitor","hyperion","enforcer", "harbinger", "eradicator", "venture", "shrike", "vanguard","fury","scarab","brawler","mora","centurion","condor","falcon","mule","kite","buffalo","aurora","manticore","eagle","wolf","wolf","wolf","wolf"};
    public static final String[] HERO={"lh_unbroken","lh_widows_wake","lh_red_ledger","lh_lamplighter","lh_far_horizon","lh_crown_of_tides","lh_afterimage","lh_bloodhound","lh_headsman","lh_dead_reckoning","lh_the_ark","lh_kings_ransom","lh_iron_testament","lh_pale_equation","lh_gilded_lie","lh_penitent","lh_hollow_crown","lh_carrion_saint","lh_last_laugh","lh_saint_elmo","lh_undertow","lh_paper_tiger","lh_needle","lh_wretched", "lh_last_witness", "lh_widowmaker", "lh_carrion_king", "lh_quietus", "lh_saint_of_ashes","lh_black_ledger","lh_redacted","lh_final_notice","lh_iron_oath","lh_last_bastion","lh_broken_spear","lh_ghostrunner","lh_false_manifest","lh_needles_eye","lh_dead_drop","lh_first_voice","lh_second_voice","lh_gallows","lh_carrion","lh_raven","lh_jackdaw","lh_magpie"};
    public static final String[] NAME={"The Unbroken","Widow's Wake","Red Ledger","Lamplighter","Far Horizon","Crown of Tides","Afterimage","Bloodhound","Headsman","Dead Reckoning","The Ark","King's Ransom","Iron Testament","Pale Equation","Gilded Lie","Penitent","Hollow Crown","Carrion Saint","Last Laugh","Saint Elmo","Undertow","Paper Tiger","Needle","Wretched", "The Last Witness", "Widowmaker", "The Carrion King", "The Quietus", "Saint of Ashes","Black Ledger","Redacted","Final Notice","Iron Oath","Last Bastion","Broken Spear","Ghostrunner","False Manifest","Needle's Eye","Dead Drop","First Voice","Second Voice","The Gallows","Carrion","Raven","Jackdaw","Magpie"};
    private static final String CHECKED="$lh_checked_v1";
    private float elapsed=1f;
    private float chance=0.01f, derelictChance=0.002f;
    public HeroCampaign() {
        try {
            org.json.JSONObject config=Global.getSettings().getMergedJSONForMod("data/config/hero_hulls.json","legendary_hero_hulls");
            chance=(float)config.optDouble("fleetChance",0.01);
            derelictChance=(float)config.optDouble("derelictChancePerDay",0.002);
        } catch(Exception ignored) { }
        chance=Math.max(0f,Math.min(1f,chance));
        derelictChance=Math.max(0f,Math.min(1f,derelictChance));
    }
    public static int heroIndex(String hull) {
        if (hull==null) return -1;
        if (hull.endsWith("_default_D")) hull=hull.substring(0,hull.length()-10);
        for(int i=0;i<HERO.length;i++) if(HERO[i].equals(hull)) return i;
        return -1;
    }
    public boolean isDone(){return false;}
    public boolean runWhilePaused(){return true;}
    private void recordPlayerFleet() {
        CampaignFleetAPI player=Global.getSector().getPlayerFleet();
        if(player!=null) for(FleetMemberAPI member:player.getFleetData().getMembersListCopy()) HeroOwnership.mark(member);
    }
    private void recordMembers(List<FleetMemberAPI> members,Set<String> occupied,boolean owned) {
        for(FleetMemberAPI member:members) {
            int i=heroIndex(member.getHullSpec().getHullId());
            if(i<0) continue;
            ShipOfLegend.protect(member.getVariant());
            occupied.add(HERO[i]);
            if(!owned) LegendaryCaptains.assign(member,i);
            if(owned) HeroOwnership.mark(member);
        }
    }
    private void recordWreck(PerShipData data,Set<String> occupied) {
        if(data==null || data.getVariant()==null) return;
        int i=heroIndex(data.getVariant().getHullSpec().getHullId());
        if(i>=0) {ShipOfLegend.protect(data.getVariant());occupied.add(HERO[i]);}
    }
    public void advance(float amount) {
        recordPlayerFleet(); // Also while paused; no gap between recovery and later fleet management.
        elapsed+=Global.getSector().getClock().convertToDays(amount);
        if(elapsed<0.5f) return;
        elapsed=0f;
        Set<String> occupied=new HashSet<String>(HeroOwnership.claimed());
        List<LocationAPI> locations=Global.getSector().getAllLocations();
        // Complete census first: a ship in a later location must block spawning in an earlier one.
        for(LocationAPI location:locations) {
            for(CampaignFleetAPI fleet:location.getFleets())
                recordMembers(fleet.getFleetData().getMembersListCopy(),occupied,fleet.isPlayerFleet() || fleet==Global.getSector().getPlayerFleet() || fleet.getMemoryWithoutUpdate().contains("$kete_fc_id")); // a Fleet Command fleet is the player's: its hero ships keep their captains
            List<CustomCampaignEntityAPI> entities=location.getCustomEntities();
            if(entities!=null) for(CustomCampaignEntityAPI entity:entities) {
                if(entity.getCustomPlugin() instanceof DerelictShipEntityPlugin) {
                    DerelictShipData wreck=((DerelictShipEntityPlugin)entity.getCustomPlugin()).getData();
                    recordWreck(wreck.ship,occupied);
                    if(wreck.ship!=null && wreck.ship.getVariant()!=null
                        && heroIndex(wreck.ship.getVariant().getHullSpec().getHullId())>=0) {
                        // Also preserve vanilla-generated battle wrecks of hero ships.
                        wreck.durationDays=Float.MAX_VALUE;
                        entity.removeTag(Tags.EXPIRES);
                    }
                }
                Object special=entity.getMemoryWithoutUpdate().get(MemFlags.SALVAGE_SPECIAL_DATA);
                if(special instanceof ShipRecoverySpecialData)
                    for(PerShipData ship:((ShipRecoverySpecialData)special).ships) recordWreck(ship,occupied);
            }
        }
        // Include ships in storage and ship markets, rather than assuming fleets are the whole world.
        if(Global.getSector().getEconomy()!=null) for(MarketAPI market:Global.getSector().getEconomy().getMarketsCopy())
            for(SubmarketAPI submarket:market.getSubmarketsCopy()) {
                CargoAPI cargo=submarket.getCargo();
                if(cargo!=null && cargo.getMothballedShips()!=null)
                    recordMembers(cargo.getMothballedShips().getMembersListCopy(),occupied,"storage".equals(submarket.getSpecId()));
            }
        occupied.addAll(HeroOwnership.claimed());
        for(LocationAPI location:locations)
            for(CampaignFleetAPI fleet:new ArrayList<CampaignFleetAPI>(location.getFleets())) consider(fleet,occupied);
        rollDerelicts(occupied);
    }
    protected void rollDerelicts(Set<String> occupied) {
        Map<String,Object> persistent=Global.getSector().getPersistentData();
        Object previous=persistent.get("lh_derelict_roll_timestamp_v2");
        long now=Global.getSector().getClock().getTimestamp();
        if(previous==null) {persistent.put("lh_derelict_roll_timestamp_v2",now);return;}
        if(Global.getSector().getClock().getElapsedDaysSince(((Number)previous).longValue())<1f) return;
        // At most one daily trial, without catch-up bursts after time skips or reloads.
        persistent.put("lh_derelict_roll_timestamp_v2",now);
        Number count=(Number)persistent.get("lh_derelict_roll_count_v2");
        long tick=count==null?1L:count.longValue()+1L;
        persistent.put("lh_derelict_roll_count_v2",tick);
        Random random=new Random(937L*tick+Global.getSector().getSeedString().hashCode());
        List<Integer> candidates=new ArrayList<Integer>();
        for(int i=0;i<HERO.length;i++) if(!occupied.contains(HERO[i])) candidates.add(i);
        Collections.shuffle(candidates,random);
        for(int i:candidates) if(random.nextFloat()<derelictChance && spawnDerelict(i,random)) {
            occupied.add(HERO[i]);break;
        }
    }
    protected boolean spawnDerelict(int i,Random random) {
        List<StarSystemAPI> choices=new ArrayList<StarSystemAPI>();
        for(StarSystemAPI system:Global.getSector().getStarSystems()) {
            if(system.getStar()==null || system.isCurrentLocation() || system.hasTag(Tags.THEME_HIDDEN)
                || system.hasTag("theme_special") || system.hasTag(Tags.SYSTEM_CUT_OFF_FROM_HYPER)
                || system.hasTag(Tags.THEME_CORE_POPULATED)) continue;
            choices.add(system);
        }
        if(choices.isEmpty()) return false;
        StarSystemAPI system=choices.get(random.nextInt(choices.size()));
        BaseThemeGenerator.EntityLocation loc=BaseThemeGenerator.pickCommonLocation(random,system,2000f,true,null);
        if(loc==null) return false;
        PerShipData ship=new PerShipData(HERO[i]+"_Standard",ShipCondition.AVERAGE,0f);
        ship.shipName=NAME[i];ship.nameAlwaysKnown=true;
        DerelictShipData params=new DerelictShipData(ship,false);
        params.durationDays=Float.MAX_VALUE;
        SectorEntityToken entity=BaseThemeGenerator.addSalvageEntity(random,system,Entities.WRECK,Factions.NEUTRAL,params);
        BaseThemeGenerator.setEntityLocation(entity,loc,Entities.WRECK);
        entity.setDiscoverable(true);
        entity.addTag("lh_persistent_hero_wreck");
        ShipRecoverySpecialData special=new ShipRecoverySpecialData("An unusually modified warship drifts silently here. Its old insignia can still be made out beneath the scars.");
        special.addShip(ship);special.storyPointRecovery=false;special.notNowOptionExits=true;
        Misc.setSalvageSpecial(entity,special);
        return true;
    }
    private void consider(CampaignFleetAPI fleet,Set<String> used) {
        if (fleet==Global.getSector().getPlayerFleet() || fleet.isPlayerFleet() || fleet.isStationMode() || fleet.getBattle()!=null) return;
        String faction=fleet.getFaction().getId();
        if (!"independent".equals(faction) && !"pirates".equals(faction)) return;
        if (fleet.getMemoryWithoutUpdate().getBoolean(CHECKED)) return;
        List<FleetMemberAPI> members=fleet.getFleetData().getMembersListCopy();
        if (members.isEmpty()) return; // A freshly created, not yet populated fleet may be scanned next time.
        List<FleetMemberAPI> choices=new ArrayList<FleetMemberAPI>();
        List<Integer> types=new ArrayList<Integer>();
        for (FleetMemberAPI member:members) {
            if (member.isFighterWing() || member.isStation() || member.getVariant()==null) continue;
            String id=member.getHullSpec().getHullId();
            if (id.startsWith("lh_")) { fleet.getMemoryWithoutUpdate().set(CHECKED,true); return; }
            // Exact vanilla and its degraded skin only: do not replace other mods' special refits.
            for (int i=0;i<BASE.length;i++) if (!used.contains(HERO[i]) && (BASE[i].equals(id) || (BASE[i]+"_d").equals(id))) {
                choices.add(member); types.add(i); break;
            }
        }
        fleet.getMemoryWithoutUpdate().set(CHECKED,true);
        if (choices.isEmpty()) return;
        // Per-fleet seed means reloads don't reroll encounters; no changes to the fleet-generation RNG.
        long seed=31L*fleet.getId().hashCode()+Global.getSector().getSeedString().hashCode();
        Random random=new Random(seed);
        if (random.nextFloat()>=chance) return;
        int pick=random.nextInt(choices.size()), i=types.get(pick);
        FleetMemberAPI member=choices.get(pick);
        ShipVariantAPI variant=member.getVariant().clone();
        variant.setHullSpecAPI(Global.getSettings().getHullSpec(HERO[i]));
        variant.setHullVariantId(HERO[i]+"_encounter_"+member.getId());
        ShipOfLegend.protect(variant);
        variant.setSource(VariantSource.REFIT);
        variant.setOriginalVariant(HERO[i]+"_Standard");
        // Same member: weapons, hullmods, captain, CR and hull damage are retained.
        member.setVariant(variant,false,true);
        member.setShipName(NAME[i]);
        LegendaryCaptains.assign(member,i);
        used.add(HERO[i]);
        fleet.getFleetData().setSyncNeeded();
        Global.getLogger(HeroCampaign.class).info("Hero hull encountered: "+NAME[i]+" in "+faction+" fleet "+fleet.getId());
    }
}
