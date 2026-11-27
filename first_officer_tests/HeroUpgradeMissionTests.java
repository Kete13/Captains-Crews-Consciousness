package legendaryhulls;

import java.lang.reflect.*;
import java.util.*;
import org.lwjgl.util.vector.Vector2f;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.*;
import com.fs.starfarer.api.characters.*;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.fleet.*;
import com.fs.starfarer.api.ui.*;

/** In-memory doubles implement the real SDK interfaces; no API classes are shipped. */
public final class HeroUpgradeMissionTests {
    interface Call {Object call(Object proxy,Method method,Object[] args) throws Throwable;}
    static Object empty(Class<?> type) {
        if(type==boolean.class)return false;if(type==float.class)return 0f;if(type==double.class)return 0d;
        if(type==int.class)return 0;if(type==long.class)return 0L;return null;
    }
    @SuppressWarnings("unchecked")
    static <T>T proxy(Class<T> type,Call call) {
        return (T)Proxy.newProxyInstance(type.getClassLoader(),new Class[]{type},(p,m,a)->{
            if(m.getDeclaringClass()==Object.class) {
                if(m.getName().equals("hashCode"))return System.identityHashCode(p);
                if(m.getName().equals("equals"))return p==a[0];
                return type.getSimpleName()+" double";
            }
            return call.call(p,m,a==null?new Object[0]:a);
        });
    }
    static void check(boolean value,String text){if(!value)throw new AssertionError(text);}
    static PersonAPI person(final int index) {
        return proxy(PersonAPI.class,(p,m,a)->{
            if(m.getName().equals("getId"))return "captain-"+index;
            if(m.getName().equals("hasTag"))return (CaptainRoster.TAG+index).equals(a[0]);
            return empty(m.getReturnType());
        });
    }
    static class Variant implements Call {
        ShipHullSpecAPI hull;
        Set<String> mods=new LinkedHashSet<String>(),perma=new LinkedHashSet<String>(),tags=new LinkedHashSet<String>();
        LinkedHashSet<String> smods=new LinkedHashSet<String>();
        Map<String,String> weapons=new LinkedHashMap<String,String>();
        List<String> wings=new ArrayList<String>();
        String id;
        Variant(String hull){this.hull=spec(hull);id=hull+"_standard";}
        static ShipHullSpecAPI spec(String id){return proxy(ShipHullSpecAPI.class,(p,m,a)->{
            if(m.getName().equals("getHullId")||m.getName().equals("getHullName"))return id;
            if(m.getName().equals("getBuiltInMods"))return id.startsWith("lh_")?Arrays.asList("lh_ledger","lh_ship_of_legend"):Collections.emptyList();
            if(m.getName().equals("getHullSize"))return ShipAPI.HullSize.CRUISER;
            return empty(m.getReturnType());
        });}
        ShipVariantAPI api(){return proxy(ShipVariantAPI.class,this);}
        public Object call(Object p,Method m,Object[] a) {
            String n=m.getName();
            if(n.equals("clone")){Variant copy=new Variant(hull.getHullId());copy.mods.addAll(mods);copy.perma.addAll(perma);copy.tags.addAll(tags);copy.smods.addAll(smods);copy.weapons.putAll(weapons);copy.wings.addAll(wings);return copy.api();}
            if(n.equals("getHullSpec"))return hull;
            if(n.equals("setHullSpecAPI")){hull=(ShipHullSpecAPI)a[0];return null;}
            if(n.equals("setHullVariantId")){id=(String)a[0];return null;}
            if(n.equals("getHullVariantId"))return id;
            if(n.equals("addPermaMod")){perma.add((String)a[0]);return null;}
            if(n.equals("getPermaMods"))return perma;
            if(n.equals("getHullMods"))return mods;
            if(n.equals("getSMods"))return smods;
            if(n.equals("hasHullMod"))return mods.contains(a[0])||perma.contains(a[0]);
            if(n.equals("getTags"))return tags;
            if(n.equals("addTag")){tags.add((String)a[0]);return null;}
            if(n.equals("removeTag")){tags.remove(a[0]);return null;}
            if(n.equals("getWeaponId"))return weapons.get(a[0]);
            if(n.equals("getWings"))return wings;
            return empty(m.getReturnType());
        }
    }
    static class Ship implements Call {
        final String id;
        String name;
        boolean flagship,failVariant;
        PersonAPI captain;
        ShipVariantAPI variant;
        float hull=.63f,cr=.41f;
        final FleetMemberAPI api=proxy(FleetMemberAPI.class,this);
        Ship(String id,String hull,PersonAPI captain){this.id=id;this.name=id;variant=new Variant(hull).api();this.captain=captain;}
        public Object call(Object p,Method m,Object[] a) {
            String n=m.getName();
            if(n.equals("getId"))return id;
            if(n.equals("getShipName"))return name;
            if(n.equals("setShipName")){name=(String)a[0];return null;}
            if(n.equals("getCaptain"))return captain;
            if(n.equals("setCaptain")){captain=(PersonAPI)a[0];return null;}
            if(n.equals("getHullSpec"))return variant.getHullSpec();
            if(n.equals("getVariant"))return variant;
            if(n.equals("setVariant")){if(failVariant){failVariant=false;throw new IllegalStateException("Injected variant failure");}variant=(ShipVariantAPI)a[0];return null;}
            if(n.equals("isFlagship"))return flagship;
            if(n.equals("getStatus"))return proxy(m.getReturnType(),(q,method,args)->{
                if(method.getName().equals("getHullFraction"))return hull;
                if(method.getName().equals("setHullFraction")){hull=(Float)args[0];return null;}
                return empty(method.getReturnType());
            });
            if(n.equals("getRepairTracker"))return proxy(m.getReturnType(),(q,method,args)->{
                if(method.getName().equals("getCR"))return cr;
                if(method.getName().equals("setCR")){cr=(Float)args[0];return null;}
                return empty(method.getReturnType());
            });
            if(n.equals("getStats"))return proxy(MutableShipStatsAPI.class,(q,method,args)->method.getName().equals("getSuppliesPerMonth")?new MutableStat(0):empty(method.getReturnType()));
            return empty(m.getReturnType());
        }
    }
    static class Port {
        final String id;boolean hostile,hidden,expired;Vector2f location;
        final SectorEntityToken entity;
        final MarketAPI api;
        Port(String id,float distance,LocationAPI containing) {
            this.id=id;location=new Vector2f(distance,0);
            FactionAPI faction=proxy(FactionAPI.class,(p,m,a)->m.getName().equals("isHostileTo")?hostile:empty(m.getReturnType()));
            entity=proxy(SectorEntityToken.class,(p,m,a)->{
                if(m.getName().equals("getId"))return id;
                if(m.getName().equals("getContainingLocation"))return containing;
                if(m.getName().equals("getLocation")||m.getName().equals("getLocationInHyperspace"))return location;
                if(m.getName().equals("isExpired"))return expired;
                return empty(m.getReturnType());
            });
            api=proxy(MarketAPI.class,(p,m,a)->{
                if(m.getName().equals("getId")||m.getName().equals("getName"))return id;
                if(m.getName().equals("getPrimaryEntity"))return entity;
                if(m.getName().equals("getSubmarketsCopy"))return Collections.emptyList();
                if(m.getName().equals("getFaction"))return faction;
                if(m.getName().equals("isHidden"))return hidden;
                return empty(m.getReturnType());
            });
        }
    }
    static class World {
        final Map<String,Object> data=new HashMap<String,Object>();
        final List<FleetMemberAPI> ships=new ArrayList<FleetMemberAPI>();
        final List<OfficerDataAPI> officers=new ArrayList<OfficerDataAPI>();
        final List<Object> cards=new ArrayList<Object>();
        final Map<String,MarketAPI> ports=new LinkedHashMap<String,MarketAPI>();
        final LocationAPI location=proxy(LocationAPI.class,(p,m,a)->empty(m.getReturnType()));
        Vector2f position=new Vector2f();boolean failAdd;int notifications,dialogs;
        final PersonAPI hero=person(2),other=person(-2);
        final OfficerDataAPI heroOfficer=officer(hero),otherOfficer=officer(other);
        final Ship original=new Ship("original-hero","lh_red_ledger",hero),donor=new Ship("donor","eagle",other);
        final MutableStat capacity=new MutableStat(8);
        final CampaignFleetAPI player;
        World() {
            final FleetDataAPI fleet=proxy(FleetDataAPI.class,(p,m,a)->{
                String n=m.getName();
                if(n.equals("getMembersListCopy"))return new ArrayList<FleetMemberAPI>(ships);
                if(n.equals("getOfficersCopy"))return new ArrayList<OfficerDataAPI>(officers);
                if(n.equals("getOfficerData")){for(OfficerDataAPI o:officers)if(o.getPerson()==a[0])return o;return null;}
                if(n.equals("removeFleetMember")){ships.remove(a[0]);return null;}
                if(n.equals("addFleetMember")){if(failAdd){failAdd=false;throw new IllegalStateException("Injected add failure");}ships.add((FleetMemberAPI)a[0]);return null;}
                if(n.equals("removeOfficer")){officers.removeIf(o->o.getPerson()==a[0]);return null;}
                if(n.equals("addOfficer")){officers.add(a[0] instanceof OfficerDataAPI?(OfficerDataAPI)a[0]:officer((PersonAPI)a[0]));return null;}
                return empty(m.getReturnType());
            });
            player=proxy(CampaignFleetAPI.class,(p,m,a)->{
                if(m.getName().equals("getFleetData"))return fleet;
                if(m.getName().equals("getContainingLocation"))return location;
                if(m.getName().equals("getLocation")||m.getName().equals("getLocationInHyperspace"))return position;
                return empty(m.getReturnType());
            });
            final MutableCharacterStatsAPI stats=proxy(MutableCharacterStatsAPI.class,(p,m,a)->m.getName().equals("getOfficerNumber")?capacity:empty(m.getReturnType()));
            final PersonAPI playerPerson=proxy(PersonAPI.class,(p,m,a)->m.getName().equals("getStats")?stats:empty(m.getReturnType()));
            SectorAPI sector=proxy(SectorAPI.class,(p,m,a)->{
                String n=m.getName();
                if(n.equals("getPersistentData"))return data;
                if(n.equals("getPlayerFleet"))return player;
                if(n.equals("getPlayerPerson"))return playerPerson;
                if(n.equals("getClock"))return proxy(m.getReturnType(),(q,method,args)->method.getName().equals("convertToDays")?args[0]:empty(method.getReturnType()));
                if(n.equals("getEconomy"))return proxy(EconomyAPI.class,(q,method,args)->{
                    if(method.getName().equals("getMarket"))return ports.get(args[0]);
                    if(method.getName().equals("getMarketsCopy"))return new ArrayList<MarketAPI>(ports.values());
                    return empty(method.getReturnType());
                });
                if(n.equals("getIntelManager"))return proxy(m.getReturnType(),(q,method,args)->{
                    if(method.getName().equals("getIntel")){List<Object> out=new ArrayList<Object>();for(Object c:cards)if(((Class<?>)args[0]).isInstance(c))out.add(c);return out;}
                    if(method.getName().equals("addIntel")){cards.add(args[0]);return null;}
                    return empty(method.getReturnType());
                });
                if(n.equals("getCampaignUI"))return proxy(CampaignUIAPI.class,(q,method,args)->{
                    if(method.getName().equals("addMessage")){notifications++;return null;}
                    if(method.getName().equals("showInteractionDialog")){dialogs++;return true;}
                    return empty(method.getReturnType());
                });
                return empty(m.getReturnType());
            });
            Global.setSector(sector);
            Global.setSettings(proxy(SettingsAPI.class,(p,m,a)->{
                if(m.getName().equals("getHullSpec"))return Variant.spec((String)a[0]);
                if(m.getName().equals("getModManager"))return proxy(m.getReturnType(),(q,method,args)->empty(method.getReturnType()));
                if(m.getName().equals("getFloat"))return 2000f;
                return empty(m.getReturnType());
            }));
            original.flagship=true;ships.add(original.api);ships.add(donor.api);officers.add(heroOfficer);officers.add(otherOfficer);
            LegendState recruited=LegendRecruitment.state(2);recruited.phase=LegendState.RECRUITED;recruited.person=hero;
            HeroUpgrades.Record r=new HeroUpgrades.Record(2);r.phase=HeroUpgradeProgress.REQUEST;HeroUpgrades.records().put(2,r);
        }
        OfficerDataAPI officer(PersonAPI person){return proxy(OfficerDataAPI.class,(p,m,a)->m.getName().equals("getPerson")?person:empty(m.getReturnType()));}
    }
    public static void main(String[] args) {
        World pending=new World();HeroUpgrades.Record deferred=HeroUpgrades.record(2);
        deferred.phase=HeroUpgradeProgress.WAITING;deferred.requestAfterDays=45;
        new HeroUpgrades().advance(44);check(deferred.phase==HeroUpgradeProgress.WAITING&&pending.dialogs==0,"No early conversation");
        new HeroUpgrades().advance(1);check(deferred.phase==HeroUpgradeProgress.REQUEST&&pending.dialogs==1&&deferred.requestPresented,"Captain initiates request");
        new HeroUpgrades().advance(1);check(pending.dialogs==1,"No repeated forced conversation");
        pending.ships.remove(pending.donor.api);new HeroUpgrades().advance(1000);
        check(deferred.phase==HeroUpgradeProgress.REQUEST&&pending.officers.contains(pending.heroOfficer),"Missing hull/postponement does not take captain or expire");
        List<String> labels=new ArrayList<String>();
        TooltipMakerAPI tooltip=proxy(TooltipMakerAPI.class,(p,m,a)->{if(a.length>0&&a[0] instanceof String)labels.add((String)a[0]);return empty(m.getReturnType());});
        deferred.intel.describeInHub(tooltip,600,800,null);
        check(labels.contains("Contact captain / hand over donor"),"Deferred request has actionable Intel button");
        final List<Object> reopened=new ArrayList<Object>();final int[] refreshes={0};
        IntelUIAPI ui=proxy(IntelUIAPI.class,(p,m,a)->{if(m.getName().equals("showDialog"))reopened.add(a[1]);if(m.getName().equals("updateUIForItem"))refreshes[0]++;return empty(m.getReturnType());});
        deferred.intel.buttonPressConfirmed("contact",ui);
        check(reopened.isEmpty()&&refreshes[0]>0,"Intel contact opens an inline conversation without a nested modal");
        try {
            Method index=Class.forName("kete.fo.CrewIntelView").getDeclaredMethod("records");index.setAccessible(true);
            pending.cards.clear();Map<?,?> hub=(Map<?,?>)index.invoke(null);
            check(hub.containsValue(deferred.intel),"Saved upgrade card included in Recruitment & Missions even when hidden manager omits it");
        } catch(Exception ex){throw new AssertionError("Hub integration",ex);}
        World w=new World();HeroUpgrades.Record r=HeroUpgrades.record(2);
        Variant donorVariant=new Variant("eagle");donorVariant.mods.add("damaged_mounts");donorVariant.smods.add("heavyarmor");donorVariant.perma.add("heavyarmor");donorVariant.weapons.put("WS0001","lightmg");donorVariant.wings.add("broadsword_wing");donorVariant.tags.add("ML_paintjob-stock_livery");donorVariant.tags.add("other_mod_state");w.donor.variant=donorVariant.api();
        check(HeroUpgrades.handover(2,2,"missing")!=null&&w.ships.size()==2,"Missing hull consumes nothing");
        check(HeroUpgrades.handover(2,3,"donor")!=null&&w.officers.size()==2,"Stale stage consumes nothing");
        w.donor.flagship=true;check(HeroUpgrades.handover(2,2,"donor")!=null,"No flagship donation");w.donor.flagship=false;
        w.donor.failVariant=true;check(HeroUpgrades.handover(2,2,"donor")!=null,"Rollback injected conversion failure");
        check(w.ships.size()==2&&w.officers.size()==2&&w.original.captain==w.hero&&w.donor.captain==w.other&&r.phase==HeroUpgradeProgress.REQUEST,"Rollback restores all identities/assignments");
        check(HeroUpgrades.handover(2,2,"donor")==null,"Confirmed handover");
        check(w.ships.size()==1&&w.ships.contains(w.original.api)&&w.original.captain==null,"Old hero hull stays");
        check(w.officers.size()==1&&w.officers.contains(w.otherOfficer)&&HeroUpgrades.away(2),"Only hero officer leaves");
        check(r.officer==w.heroOfficer&&r.ship==w.donor.api&&w.donor.captain==null,"Move same objects, no cloning ships/officers");
        check(w.donor.api.getHullSpec().getHullId().equals("lh_red_ledger_ii")&&w.donor.name.equals("Red Ledger II"),"Custom hull/name");
        check(!w.donor.variant.getTags().contains("ML_paintjob-stock_livery")&&w.donor.variant.getTags().contains("other_mod_state")&&donorVariant.tags.contains("ML_paintjob-stock_livery"),"Custom art replaces stock livery; unrelated tags/template preserved");
        check(w.donor.variant.getSMods().contains("heavyarmor")&&w.donor.variant.getPermaMods().contains("heavyarmor")&&w.donor.variant.hasHullMod("damaged_mounts"),"S-mod/D-mod preservation");
        check(w.donor.variant.getWeaponId("WS0001").equals("lightmg")&&w.donor.variant.getWings().contains("broadsword_wing")&&w.donor.hull==.63f&&w.donor.cr==.41f,"Weapons/wings/condition preserved");
        check(w.capacity.getModifiedValue()==9,"Reserve hero officer slot while away");
        for(int n=0;n<4;n++)LegendRecruitment.checkDepartures();
        check(LegendRecruitment.recruited(2)&&!LegendRecruitment.state(2).departed,"No false dismissal/rehire after multiple days");
        check(HeroUpgrades.handover(2,2,"donor")!=null&&w.ships.size()==1,"Cannot donate twice");
        Port nearest=new Port("nearby",1000,w.location),farther=new Port("further",2000,w.location);w.ports.put(nearest.id,nearest.api);w.ports.put(farther.id,farther.api);
        new HeroUpgrades().advance(29);check(r.phase==HeroUpgradeProgress.REFIT,"Not ready early");
        new HeroUpgrades().advance(1);check(r.phase==HeroUpgradeProgress.READY&&r.marketId.equals("nearby"),"Ready after 30 days at nearest safe market");
        check(HeroUpgrades.collect(2,2)!=null&&w.ships.size()==1,"No remote collection");
        nearest.hostile=true;new HeroUpgrades().advance(0);check(r.marketId.equals("further"),"Hostile rendezvous relocates");
        w.ports.remove("further");new HeroUpgrades().advance(0);check(r.marketId==null,"Removed market waits safely");
        w.ports.put(farther.id,farther.api);new HeroUpgrades().advance(1000);check(r.phase==HeroUpgradeProgress.READY,"Indefinite safe collection");
        w.position=new Vector2f(2000,0);w.failAdd=true;check(HeroUpgrades.collect(2,2)!=null,"Rollback failed collection");
        check(r.ship==w.donor.api&&r.officer==w.heroOfficer&&r.phase==HeroUpgradeProgress.READY&&w.ships.size()==1&&w.officers.size()==1,"No loss/duplicate after collection failure");
        check(HeroUpgrades.collect(2,2)==null,"Collection at safe market");
        check(w.ships.size()==2&&w.officers.size()==2&&w.donor.captain==w.hero&&w.officers.contains(w.heroOfficer),"Same captain returns with same donated/converted ship");
        check(r.phase==HeroUpgradeProgress.DONE&&r.completedStage==2&&r.ship==null&&!r.history.isEmpty(),"Complete progression/history");
        check(HeroUpgrades.collect(2,2)!=null&&w.ships.size()==2&&w.officers.size()==2,"Return exactly once");
        check(w.capacity.getModifiedValue()==9,"No duplicated officer allowance");
        System.out.println("PASS: SDK-backed handover/return, exact identities/fittings/condition, officer allowance, rollback, dismissal exemption, 30-day refit, safe relocation and duplicate prevention.");
        Global.setSector(null);Global.setSettings(null);
    }
}
