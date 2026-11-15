package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.ui.*;
import lunalib.backend.ui.refit.RefitButtonAdder;
import java.util.*;

public class RefitCrewBoxTests extends RefitIntegrationTests {
    public static class Panel implements UIPanelAPI {
        public List<UIComponentAPI> list=new ArrayList<UIComponentAPI>();
        public PositionAPI position;
        public Panel(PositionAPI position){this.position=position;}
        public List<UIComponentAPI> getChildrenCopy(){return new ArrayList<UIComponentAPI>(list);}
        public PositionAPI getPosition(){return position;}
        public PositionAPI addComponent(UIComponentAPI c){list.add(c);return position;}
        public void removeComponent(UIComponentAPI c){list.remove(c);}
        public void bringComponentToTop(UIComponentAPI c){}
        public void sendToBottom(UIComponentAPI c){}
        public void render(float a){} public void advance(float a){}public void processInput(List<InputEventAPI> events){}
        public void setOpacity(float a){}public float getOpacity(){return 1;}
    }
    public static class Refit extends Panel {
        public Panel officerPanel;public FleetMemberAPI member;
        public Refit(PositionAPI position,Panel officerPanel,FleetMemberAPI member){super(position);this.officerPanel=officerPanel;this.member=member;}
        public Panel getOfficerAndCRDisplay(){return officerPanel;}
        public FleetMemberAPI getMember(){return member;}
    }
    static PositionAPI position(float width,float height){return proxy(PositionAPI.class,(n,t,a)->{
        if(n.equals("getWidth"))return width;if(n.equals("getHeight"))return height;if(n.equals("containsEvent"))return true;return null;
    });}
    static CustomUIPanelPlugin plugin(UI ui,String suffix){CustomUIPanelPlugin found=null;for(CustomUIPanelPlugin p:ui.plugins)if(p.getClass().getName().endsWith(suffix))found=p;return found;}
    public static void main(String[] args)throws Exception {
        init();UI ui=new UI();installUI(ui);Ship ship=new Ship("portrait_ship",HullSize.CRUISER);Edited edited=new Edited(HullSize.CRUISER);Plugin.Officer science=officer(Role.SCIENCE);
        Panel root=new Panel(ui.position),officers=new Panel(ui.position);Refit refit=new Refit(ui.position,officers,ship.api);root.list.add(refit);
        ButtonAPI cr=proxy(ButtonAPI.class,(n,t,a)->n.equals("getPosition")?position(350,20):null);
        ButtonAPI captain=proxy(ButtonAPI.class,(n,t,a)->n.equals("getPosition")?position(99,99):null);officers.list.add(cr);officers.list.add(captain);
        ok(RefitCrewBox.findRefit(root,ship.id)==refit,"locates selected refit through public method names");
        ok(RefitCrewBox.findRefit(root,"other")==null,"ignores unselected refit ships");
        ok(RefitCrewBox.findCaptain(officers)==captain,"anchors to captain portrait rather than CR control");
        RefitButtonAdder adder=new RefitButtonAdder();adder.setMember(ship.api);adder.setVariant(edited.api);adder.setCorePanel(root);
        SectorAPI old=Global.getSector();boolean[] isRefit={true};CampaignUIAPI campaign=proxy(CampaignUIAPI.class,(n,t,a)->n.equals("getCurrentCoreTab")?(isRefit[0]?CoreUITabId.REFIT:CoreUITabId.FLEET):null);
        Global.setSector(proxy(SectorAPI.class,(n,t,a)->{
            if(n.equals("getTransientScripts"))return Arrays.<EveryFrameScript>asList(adder);
            if(n.equals("getCampaignUI"))return campaign;
            try{return SectorAPI.class.getMethod(n).invoke(old);}catch(ReflectiveOperationException ex){return null;}
        }));
        RefitCrewBox script=new RefitCrewBox();script.advance(0);
        ok(script.runWhilePaused(),"portrait widget advances while refit is paused");
        ok(officers.list.size()==3,"crew box inserted alongside captain and CR controls");
        CustomUIPanelPlugin box=plugin(ui,"$BoxPlugin");ok(box!=null,"clickable portrait plugin attached");box.positionChanged(position(79,99));
        boolean[] consumed={false};box.processInput(Collections.singletonList(mouse(consumed)));ok(consumed[0],"empty portrait consumes click");script.advance(0);
        ok(root.list.size()==2,"portrait click opens picker directly in refit");
        CustomUIPanelPlugin body=plugin(ui,"CrewRefitPanel");ok(body!=null,"direct picker uses assignment list");
        realClick(ui,lastLuna(ui,"Assign"));body.advance(0);
        ok(ship.id.equals(science.ship),"officer selected from direct portrait picker is assigned");
        ok(RefitButtonAdder.getRequiresVariantUpdate(),"direct picker requests preview refresh");
        realClick(ui,lastLuna(ui,"Close"));body.advance(0);script.advance(0);ok(root.list.size()==1,"close button removes direct picker");
        officers.list.remove(officers.list.size()-1);for(int i=0;i<12;i++)script.advance(0);ok(officers.list.size()==3,"crew box reattaches after vanilla officer UI rebuild");
        box=plugin(ui,"$BoxPlugin");box.positionChanged(position(79,99));box.processInput(Collections.singletonList(mouse(new boolean[]{false})));script.advance(0);
        CustomUIPanelPlugin backdrop=plugin(ui,"$PopupPlugin");backdrop.positionChanged(ui.position);
        InputEventAPI escape=proxy(InputEventAPI.class,(n,t,a)->{if(n.equals("isKeyUpEvent")||n.equals("isKeyboardEvent"))return true;if(n.equals("getEventValue"))return 1;return null;});backdrop.processInput(Collections.singletonList(escape));script.advance(0);ok(root.list.size()==1,"Escape closes direct picker");
        isRefit[0]=false;script.advance(0);ok(officers.list.size()==2,"leaving refit removes the portrait widget");
        ok(ship.id.equals(science.ship),"UI teardown preserves crew assignment");
        System.out.println("PASS: "+checks+" captain-side portrait picker checks");
    }
}

