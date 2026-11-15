package kete.fo;

import com.fs.starfarer.api.*;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.fleet.*;
import com.fs.starfarer.api.impl.campaign.ids.HullMods;
import com.fs.starfarer.api.ui.*;
import java.util.*;
import lunalib.lunaRefit.LunaRefitManager;
import lunalib.backend.ui.refit.RefitButtonAdder;

/** Headless refit integration checks using the installed LunaLib API. */
public class RefitIntegrationTests extends BridgeCrewTests {
    static class Edited {
        Set<String> mods = new HashSet<String>();
        Map<String,String> weapons = new HashMap<String,String>();
        HullSize size; int bays;
        ShipHullSpecAPI hull;
        ShipVariantAPI api;
        Edited(HullSize size) {
            this.size = size;
            hull = proxy(ShipHullSpecAPI.class,(n,t,a)->n.equals("getHullSize")?this.size:n.equals("getFighterBays")?bays:null);
            api = proxy(ShipVariantAPI.class,(n,t,a)-> {
                if (n.equals("getHullSpec")) return hull;
                if (n.equals("getHullMods")) return new HashSet<String>(mods);
                if (n.equals("hasHullMod")) return mods.contains(a[0]);
                if (n.equals("addPermaMod") || n.equals("addMod")) {mods.add((String)a[0]);return null;}
                if (n.equals("removePermaMod")) {mods.remove(a[0]);return null;}
                if (n.equals("addWeapon")) {weapons.put((String)a[0],(String)a[1]);return null;}
                if (n.equals("getWeaponId")) return weapons.get(a[0]);
                return null;
            });
        }
    }
    static void editedVariant() {
        reset(); Ship target = new Ship("target",HullSize.DESTROYER); Edited edit = new Edited(HullSize.DESTROYER);
        edit.api.addMod("heavyarmor"); edit.api.addWeapon("WS0001","pending_laser");
        ShipVariantAPI original = target.api.getVariant(); Plugin.Officer helm = officer(Role.HELM);
        ok(RefitAssignments.assign(helm,target.api,edit.api)==null,"assignment succeeds in refit");
        ok(target.id.equals(helm.ship),"refit stores assignment");
        ok(edit.api.hasHullMod(Plugin.MOD),"assignment hullmod added to edited variant");
        ok(target.api.getVariant()==original&&!original.hasHullMod(Plugin.MOD),"live variant not replaced while refit edits are pending");
        ok(edit.api.hasHullMod("heavyarmor")&&"pending_laser".equals(edit.api.getWeaponId("WS0001")),"pending hullmod and weapon edits preserved");
        Plugin.Officer duplicate = officer(Role.HELM);
        ok(RefitAssignments.assign(duplicate,target.api,edit.api)!=null&&duplicate.ship==null,"duplicate blocked without changing assignment");
        Plugin.Officer gunner=officer(Role.GUNNERY);ok(RefitAssignments.assign(gunner,target.api,edit.api)==null,"second distinct crew member");
        Plugin.Officer scientist=officer(Role.SCIENCE);ok(RefitAssignments.assign(scientist,target.api,edit.api)!=null,"refit hull limit enforced");
        ok(RefitAssignments.unassign(helm,target.api,edit.api)==null&&edit.api.hasHullMod(Plugin.MOD),"unassign retains hullmod while others serve");
        ok(RefitAssignments.unassign(gunner,target.api,edit.api)==null&&!edit.api.hasHullMod(Plugin.MOD),"last unassignment removes hullmod from edited variant");
        ok(edit.api.hasHullMod("heavyarmor")&&edit.weapons.size()==1,"unassign preserves equipment edits");
        ok(RefitAssignments.unassign(gunner,target.api,edit.api)!=null,"stale unassign rejected");
        target.captain=person(true);ok(RefitAssignments.validate(scientist,target.api,edit.api)!=null,"captain required in refit");
        target.captain=person(false);target.mothballed=true;ok(RefitAssignments.validate(scientist,target.api,edit.api)!=null,"mothballed refit assignment blocked");
        target.mothballed=false;edit.mods.add(HullMods.AUTOMATED);ok(RefitAssignments.validate(scientist,target.api,edit.api)!=null,"edited automated variant rejected");
    }
    static void transfer() {
        reset();Ship source = new Ship("source",HullSize.CRUISER),target=new Ship("target",HullSize.CRUISER);Edited edit=new Edited(HullSize.CRUISER);
        Plugin.Officer helm=officer(Role.HELM);Plugin.assign(helm,source.api);
        close(source.stats.api.getMaxSpeed().getModifiedValue(),103,"source bonus before transfer");
        ok(RefitAssignments.assign(helm,target.api,edit.api)==null,"transfer succeeds");
        ok(Plugin.assigned(source.id).isEmpty()&&Plugin.assigned(target.id).size()==1,"transfer clears source assignment");
        ok(!source.mods.contains(Plugin.MOD),"last source officer transfer removes source hullmod");
        close(source.stats.api.getMaxSpeed().getModifiedValue(),100,"source stats refreshed immediately");
        Plugin.Officer gunner=officer(Role.GUNNERY),engineer=officer(Role.ENGINEERING);Plugin.assign(gunner,source.api);Plugin.assign(engineer,source.api);
        ok(RefitAssignments.assign(gunner,target.api,edit.api)==null,"transfer with remaining source crew");
        ok(source.mods.contains(Plugin.MOD)&&Plugin.assigned(source.id).size()==1,"remaining source crew retained");
        close(source.stats.api.getBallisticWeaponDamageMult().getModifiedValue(),100,"transferred bonus removed from source");
        close(source.stats.api.getFluxDissipation().getModifiedValue(),103,"remaining source bonus preserved");
    }
    static void flightBays() {
        reset();Ship target=new Ship("destroyer",HullSize.DESTROYER);target.stats.api.getNumFighterBays().setBaseValue(0);Edited edit=new Edited(HullSize.DESTROYER);edit.mods.add("pending_other_mod");Plugin.Officer flight=officer(Role.FLIGHT);
        ok(RefitAssignments.validate(flight,target.api,edit.api)!=null,"no bays blocks flight officer");
        edit.mods.add(HullMods.CONVERTED_HANGAR);ok(RefitAssignments.validate(flight,target.api,edit.api)==null,"pending converted hangar enables flight role");
        edit.mods.remove(HullMods.CONVERTED_HANGAR);ok(RefitAssignments.validate(flight,target.api,edit.api)!=null,"removed pending hangar disables flight role");
        edit.bays=1;ok(RefitAssignments.validate(flight,target.api,edit.api)==null,"built-in flight bays accepted");
    }
    static class UI {
        IntelUIAPI intel;List<String> paragraphs=new ArrayList<String>();List<Float> widths=new ArrayList<Float>();
        List<Boolean> scrollers=new ArrayList<Boolean>();List<NativeButton> buttons=new ArrayList<NativeButton>();List<CustomUIPanelPlugin> plugins=new ArrayList<CustomUIPanelPlugin>();List<String> images=new ArrayList<String>();
        PositionAPI position=proxy(PositionAPI.class,(n,t,a)->{if(n.equals("getWidth"))return 820f;if(n.equals("getHeight"))return 660f;return null;});
        CustomPanelAPI panel(CustomUIPanelPlugin plugin) {
            if(plugin!=null)plugins.add(plugin);
            return proxy(CustomPanelAPI.class,(n,t,a)->n.equals("getPosition")||n.equals("addComponent")||n.equals("addUIElement")?position:n.equals("createUIElement")?recordTooltip(a):n.equals("getIntelUI")?intel:null);
        }
        TooltipMakerAPI recordTooltip(Object[] args){scrollers.add((Boolean)args[2]);widths.add((Float)args[0]);return tooltip();}
        TooltipMakerAPI tooltip() {
            final TooltipMakerAPI.ActionListenerDelegate[] listener={null};
            return proxy(TooltipMakerAPI.class,(n,t,a)->{
                if(n.equals("setActionListenerDelegate")){listener[0]=(TooltipMakerAPI.ActionListenerDelegate)a[0];return null;}
                if(n.equals("addButton")){NativeButton b=new NativeButton(String.valueOf(a[0]));b.action=a[1];b.listener=listener[0];buttons.add(b);return b.api;}
                if(n.equals("addCustom"))return a[0];
                if(n.equals("addPara")||n.equals("addSectionHeading")){paragraphs.add((String)a[0]);return proxy(LabelAPI.class,(name,type,args)->{if(name.equals("getPosition"))return position;if(name.equals("computeTextWidth")||name.equals("computeTextHeight"))return 10f;return null;});}
                if(n.equals("addImage")){images.add(String.valueOf(a[0]));return null;}
                if(n.equals("beginImageWithText")){images.add(String.valueOf(a[0]));return tooltip();}
                if(n.equals("getPosition"))return position;
                return null;
            });
        }
        NativeButton last(String label) {NativeButton found=null;for(NativeButton b:buttons)if(b.label.equals(label))found=b;return found;}
    }
    static class NativeButton {
        String label;boolean checked,enabled=true;Object action;TooltipMakerAPI.ActionListenerDelegate listener;
        ButtonAPI api;
        NativeButton(String label){this.label=label;api=proxy(ButtonAPI.class,(n,t,a)->{if(n.equals("getPosition"))return proxy(PositionAPI.class,(method,type,args)->null);if(n.equals("isChecked"))return checked;if(n.equals("isEnabled"))return enabled;if(n.equals("setChecked")){checked=(Boolean)a[0];return null;}if(n.equals("setEnabled")){enabled=(Boolean)a[0];return null;}return null;});}
    }
    static RefitClickButton lastLuna(UI ui,String label){RefitClickButton found=null;for(CustomUIPanelPlugin plugin:ui.plugins)if(plugin instanceof RefitClickButton&&((RefitClickButton)plugin).label.equals(label))found=(RefitClickButton)plugin;return found;}
    static com.fs.starfarer.api.input.InputEventAPI mouse(boolean[] consumed){return proxy(com.fs.starfarer.api.input.InputEventAPI.class,(n,t,a)->{
        if(n.equals("getX")||n.equals("getY"))return 5;
        if(n.equals("isConsumed"))return consumed[0];
        if(n.equals("consume")){consumed[0]=true;return null;}
        if(n.equals("isMouseEvent")||n.equals("isMouseDownEvent")||n.equals("isLMBEvent")||n.equals("isLMBDownEvent"))return true;
        return null;
    });}
    static void realClick(UI ui,RefitClickButton button){
        boolean[] consumed={false};com.fs.starfarer.api.input.InputEventAPI event=mouse(consumed);
        lunalib.backend.ui.refit.RefitPanelBackgroundPlugin modal=new lunalib.backend.ui.refit.RefitPanelBackgroundPlugin(ui.panel(null),true);
        modal.setPanel(ui.panel(null));modal.processInput(Collections.singletonList(event));
        ok(consumed[0],"real Luna refit modal consumes mouse-down before native buttons");
        button.processInput(Collections.singletonList(event));
    }
    static void installUI(UI ui){Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->{if(n.equals("getColor"))return java.awt.Color.CYAN;if(n.equals("createCustom"))return ui.panel((CustomUIPanelPlugin)a[2]);if(n.equals("getScreenWidth"))return 1920f;if(n.equals("getScreenHeight"))return 1080f;if(n.equals("getFloat"))return 3f;return null;}));}
    static void panel() throws Exception {
        reset();Ship target=new Ship("ui_target",HullSize.CRUISER);Edited edit=new Edited(HullSize.CRUISER);Plugin.Officer scientist=officer(Role.SCIENCE);UI ui=new UI();installUI(ui);
        RefitButton owner=new RefitButton();owner.initPanel(ui.panel(null),target.api,edit.api,null);
        ok(ui.images.contains(scientist.person.getPortraitSprite()),"reserve portrait displayed in refit panel");
        RefitClickButton assign=lastLuna(ui,"Assign");ok(assign!=null&&assign.enabled,"Luna assignment control enabled");
        realClick(ui,assign);ui.plugins.get(0).advance(0);
        ok(target.id.equals(scientist.ship),"raw mouse event through actual Luna modal assigns while paused");
        ok(RefitButtonAdder.getRequiresVariantUpdate(),"crew change requests refit variant save/refresh");
        RefitClickButton remove=lastLuna(ui,"Unassign");ok(remove!=null,"assigned officer shown with unassign control");
        realClick(ui,remove);ui.plugins.get(0).advance(0);ok(scientist.ship==null,"raw mouse event unassigns while paused");
        Edited newer=new Edited(HullSize.CRUISER);newer.api.addWeapon("WS0001","new_preview_weapon");owner.advance(target.api,newer.api,0f,null);ui.plugins.get(0).advance(0);
        realClick(ui,lastLuna(ui,"Assign"));ui.plugins.get(0).advance(0);
        ok(newer.api.hasHullMod(Plugin.MOD)&&"new_preview_weapon".equals(newer.api.getWeaponId("WS0001")),"panel follows refreshed preview without discarding edits");
        owner.onPanelClose(target.api,newer.api,null);realClick(ui,lastLuna(ui,"Unassign"));ui.plugins.get(0).advance(0);ok(target.id.equals(scientist.ship),"closed panel cannot mutate roster");ok(lastLuna(ui,"Close")!=null,"explicit close control present");
        RefitButton.register();Object registered=LunaRefitManager.getFirstButtonOfClass(RefitButton.class);RefitButton.register();ok(registered==LunaRefitManager.getFirstButtonOfClass(RefitButton.class),"registration does not duplicate buttons on reload");
        ok(owner.getButtonName(target.api,newer.api).equals("First officers (1/3)"),"fallback refit menu shows occupied slots");
    }
    static void assignedPages(){
        reset();Ship target=new Ship("full_capital",HullSize.CAPITAL_SHIP);Edited edited=new Edited(HullSize.CAPITAL_SHIP);
        Plugin.Officer[] crew={officer(Role.HELM),officer(Role.GUNNERY),officer(Role.ENGINEERING),officer(Role.SCIENCE)};
        for(Plugin.Officer o:crew)o.ship=target.id;
        UI ui=new UI();installUI(ui);RefitButton owner=new RefitButton();owner.initPanel(ui.panel(null),target.api,edited.api,null);
        ok(!ui.scrollers.contains(Boolean.TRUE),"assigned and reserve panes both avoid native input-trapping scrollers");
        ok(lastLuna(ui,"More assigned officers")==null,"assignment list has no pagination controls");
        for(CustomUIPanelPlugin plugin:ui.plugins)if(plugin instanceof OfficerScrollList&&((OfficerScrollList)plugin).count()==4){((OfficerScrollList)plugin).scrollRows(1);plugin.advance(0);break;}
        realClick(ui,lastLuna(ui,"Unassign"));ui.plugins.get(0).advance(0);
        ok(crew[3].ship==null&&target.id.equals(crew[0].ship),"compact list unassigns selected fourth officer");
        realClick(ui,lastLuna(ui,"Unassign"));ui.plugins.get(0).advance(0);
        ok(crew[2].ship==null&&Plugin.assigned(target.id).size()==2,"compact list updates after removal");
        owner.onPanelClose(target.api,edited.api,null);
    }
    public static void main(String[] args)throws Exception {init();editedVariant();transfer();flightBays();panel();assignedPages();System.out.println("PASS: "+checks+" refit integration checks");}
}



