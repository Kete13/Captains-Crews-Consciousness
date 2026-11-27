package legendaryhulls;

import java.lang.reflect.*;
import java.util.*;
import java.util.function.*;
import org.lwjgl.util.vector.Vector2f;
import kete.fo.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.ui.*;

/** Drives real CrewIntelView/CrewButtons and upgrade actions through SDK UI doubles. */
public final class HeroUpgradeIntelTests {
    static int checks;
    static void check(boolean test,String text){checks++;if(!test)throw new AssertionError(text);}
    static class Button {
        boolean checked,enabled=true;
        final ButtonAPI api=HeroUpgradeMissionTests.proxy(ButtonAPI.class,(p,m,a)->{
            if(m.getName().equals("isChecked"))return checked;
            if(m.getName().equals("setChecked")){checked=(Boolean)a[0];return null;}
            if(m.getName().equals("isEnabled"))return enabled;
            if(m.getName().equals("setEnabled")){enabled=(Boolean)a[0];return null;}
            if(m.getName().equals("getPosition"))return position();
            return HeroUpgradeMissionTests.empty(m.getReturnType());
        });
    }
    static PositionAPI position(){return HeroUpgradeMissionTests.proxy(PositionAPI.class,(p,m,a)->m.getReturnType()==PositionAPI.class?p:HeroUpgradeMissionTests.empty(m.getReturnType()));}
    static class View {
        int generation,refreshes,modals;
        final Map<String,Button> buttons=new LinkedHashMap<String,Button>();
        final List<String> text=new ArrayList<String>();
        final List<CustomUIPanelPlugin> listeners=new ArrayList<CustomUIPanelPlugin>();
        final CrewBoard board=new CrewBoard();
        final IntelUIAPI ui=HeroUpgradeMissionTests.proxy(IntelUIAPI.class,(p,m,a)->{
            // Reproduce the failing context: a modal request is silently ignored.
            if(m.getName().equals("showDialog"))modals++;
            if(m.getName().equals("updateUIForItem"))refreshes++;
            return HeroUpgradeMissionTests.empty(m.getReturnType());
        });
        TooltipMakerAPI tooltip(){return HeroUpgradeMissionTests.proxy(TooltipMakerAPI.class,(p,m,a)->{
            if(a.length>0&&a[0] instanceof String)text.add((String)a[0]);
            if(m.getName().equals("addButton")){Button button=new Button();buttons.put(String.valueOf(a[1]),button);return button.api;}
            if(m.getName().equals("beginImageWithText"))return p;
            return HeroUpgradeMissionTests.empty(m.getReturnType());
        });}
        CustomPanelAPI panel(){return HeroUpgradeMissionTests.proxy(CustomPanelAPI.class,(p,m,a)->{
            if(m.getName().equals("createCustomPanel")){if(a[2] instanceof CustomUIPanelPlugin)listeners.add((CustomUIPanelPlugin)a[2]);return panel();}
            if(m.getReturnType()==PositionAPI.class)return position();
            return HeroUpgradeMissionTests.empty(m.getReturnType());
        });}
        void render(HeroUpgradeIntel card)throws Exception {
            int current=++generation;buttons.clear();listeners.clear();text.clear();
            BooleanSupplier active=()->current==generation;
            Class<?> view=Class.forName("kete.fo.CrewIntelView");
            Method records=view.getDeclaredMethod("records");records.setAccessible(true);
            Map<?,?> indexed=(Map<?,?>)records.invoke(null);String key=null;
            for(Map.Entry<?,?> entry:indexed.entrySet())if(entry.getValue()==card)key=(String)entry.getKey();
            check(key!=null,"Saved upgrade request is accessible through the actual hub index");
            Constructor<CrewButtons> constructor=CrewButtons.class.getDeclaredConstructor(BooleanSupplier.class,Consumer.class);constructor.setAccessible(true);
            CrewButtons navigation=constructor.newInstance(active,(Consumer<String>)id->{});
            Method detail=view.getDeclaredMethod("detail",String.class,TooltipMakerAPI.class,float.class,float.class,CustomPanelAPI.class,BooleanSupplier.class,IntelUIAPI.class,CrewBoard.class,CrewButtons.class);
            detail.setAccessible(true);
            check((Boolean)detail.invoke(null,key,tooltip(),600f,900f,panel(),active,ui,board,navigation),"Actual Intel detail renders");
        }
        void click(String id) {
            Button button=buttons.get(id);check(button!=null,"Rendered native action exists: "+id);
            button.checked=true;
            for(CustomUIPanelPlugin listener:new ArrayList<CustomUIPanelPlugin>(listeners))listener.advance(.1f);
            check(!button.checked,"Native button is consumed by CrewButtons: "+id);
        }
    }
    public static void main(String[] args)throws Exception {
        HeroUpgradeMissionTests.World world=new HeroUpgradeMissionTests.World();
        HeroUpgrades.Record request=HeroUpgrades.record(2);request.requestPresented=true;
        world.ships.remove(world.donor.api);HeroUpgrades.ensureIntel(request);
        View view=new View();view.render(request.intel);view.click("contact");view.render(request.intel);
        check(view.modals==0&&view.refreshes>0,"Reopen works when Intel modal showDialog is a no-op");
        check(view.text.stream().anyMatch(s->s.contains("No matching donor")),"Missing-donor explanation appears in conversation");
        view.click("upgrade:later");check(request.phase==HeroUpgradeProgress.REQUEST&&world.officers.contains(world.heroOfficer),"Postponing leaves existing request and captain intact");
        world.ships.add(world.donor.api);
        view.render(request.intel);view.click("contact");view.render(request.intel);
        check(view.buttons.containsKey("upgrade:donor:donor"),"Newly acquired donor appears after reopening the old request");
        view.click("upgrade:donor:donor");view.render(request.intel);
        check(request.phase==HeroUpgradeProgress.REQUEST&&world.ships.size()==2,"Donor selection alone consumes nothing");
        view.click("upgrade:confirm");
        check(request.phase==HeroUpgradeProgress.REFIT&&world.ships.size()==1&&world.ships.contains(world.original.api),"Native Intel confirmation starts refit and preserves old hero ship");
        view.render(request.intel);check(view.text.stream().anyMatch(s->s.contains("Captain away")),"Countdown replaces conversation after handover");
        request.advance(30,false,false);
        HeroUpgradeMissionTests.Port port=new HeroUpgradeMissionTests.Port("safe_port",2000,world.location);world.ports.put(port.id,port.api);HeroUpgrades.relocate(request);
        view.render(request.intel);view.click("contact");view.render(request.intel);
        check(!view.buttons.containsKey("upgrade:collect"),"Remote Intel contact does not bypass physical rendezvous");
        world.position=new Vector2f(2000,0);view.render(request.intel);
        view.click("upgrade:collect");
        check(request.phase==HeroUpgradeProgress.DONE&&world.ships.size()==2&&world.donor.captain==world.hero,"Native Intel return restores the same captain and converted ship");
        request.intel.buttonPressConfirmed("upgrade:collect",view.ui);
        check(world.ships.size()==2&&world.officers.size()==2,"Repeated stale return cannot duplicate anything");
        check(view.modals==0,"No upgrade Intel step depends on a nested modal dialog");
        System.out.println("PASS: "+checks+" actual Intel/native-button reopen, postponement, donor selection, confirmation and rendezvous checks.");
    }
}
