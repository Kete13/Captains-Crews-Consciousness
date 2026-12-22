package kete.fo;

import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.ui.*;
import lunalib.backend.ui.refit.RefitButtonAdder;
import lunalib.backend.util.ReflectionUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import java.awt.Color;
import java.util.*;

/** A clickable crew portrait beside the vanilla captain portrait. Transient UI only. */
public class RefitCrewBox implements EveryFrameScript {
    private UIPanelAPI attachedTo, popupParent;
    private UIComponentAPI captain;
    private CustomPanelAPI box, popup;
    private FleetMemberAPI member;
    private ShipVariantAPI variant;
    private CrewRefitPanel picker;
    private boolean openRequested, closeRequested, logged, coreWindowRequested, ownsCoreWindow;
    /** The explicit AI core button beside the box, and the live captain portrait drawn over the vanilla slot (which only refreshes when the ship is re-selected). */
    private CustomPanelAPI chip, portraitOverlay;
    private int frame, missedAnchorFrames;
    private float size=79;

    @Override public boolean isDone(){return false;}
    @Override public boolean runWhilePaused(){return true;}

    static Object call(Object object,String name){
        if(object==null)return null;
        try{return ReflectionUtils.invoke(name,object,new Object[0],null,0);}catch(RuntimeException failure){return null;}
    }
    static List<?> children(Object panel){Object result=call(panel,"getChildrenCopy");return result instanceof List?(List<?>)result:Collections.emptyList();}
    static boolean hasMethod(Object object,String name){return ReflectionUtils.INSTANCE.hasMethodOfName(name,object);}
    static Object findRefit(Object root,String memberId){
        Set<Object> visited=Collections.newSetFromMap(new IdentityHashMap<Object,Boolean>());
        Deque<Object> queue=new ArrayDeque<Object>();if(root!=null)queue.add(root);
        while(!queue.isEmpty()&&visited.size()<600){Object node=queue.removeFirst();if(!visited.add(node))continue;
            if(hasMethod(node,"getOfficerAndCRDisplay")){Object value=call(node,"getMember");if(value instanceof FleetMemberAPI&&memberId.equals(((FleetMemberAPI)value).getId()))return node;}
            for(Object child:children(node))if(child instanceof UIPanelAPI)queue.addLast(child);
        }
        return null;
    }
    static UIComponentAPI findCaptain(Object officerPanel){
        for(Object child:children(officerPanel))if(child instanceof ButtonAPI){UIComponentAPI c=(UIComponentAPI)child;PositionAPI p=c.getPosition();
            // Vanilla 0.98a's captain picker button is 99x99. Avoid CR/name controls.
            if(p.getWidth()>=90&&p.getWidth()<=110&&Math.abs(p.getWidth()-p.getHeight())<2)return c;
        }
        return null;
    }
    private RefitButtonAdder refitAdder(){
        for(EveryFrameScript script:Global.getSector().getTransientScripts())if(script instanceof RefitButtonAdder)return (RefitButtonAdder)script;
        return null;
    }
    @Override public void advance(float amount){
 try{
        if(Plugin.state()==null||Global.getSector().getCampaignUI().getCurrentCoreTab()!=CoreUITabId.REFIT){detach();return;}
        RefitButtonAdder adder=refitAdder();
        if(adder==null||adder.getMember()==null||adder.getVariant()==null||adder.getCorePanel()==null){detach();return;}
        FleetMemberAPI current=adder.getMember();
        if(Plugin.member(current.getId())==null){detach();return;}
        if(member!=null&&!member.getId().equals(current.getId()))detach();
        member=current;variant=adder.getVariant();
        boolean needsCrewLink=!Plugin.assigned(member.getId()).isEmpty()||!FleetSupport.leaders().isEmpty()||AiSub.count(member)>0;
        if(variant.hasHullMod(Plugin.MOD)!=needsCrewLink)RefitAssignments.align(member,variant);
        if(picker!=null)picker.observeRefit(member,variant);
        if(closeRequested){closePopup();closeRequested=false;}
        try{
            if(box==null||frame++%10==0){
                Object refit=findRefit(adder.getCorePanel(),member.getId());
                Object panel=call(refit,"getOfficerAndCRDisplay");UIComponentAPI portrait=findCaptain(panel);
                if(panel instanceof UIPanelAPI&&portrait!=null){
                    missedAnchorFrames=0;
                    if(panel!=attachedTo||captain!=portrait||!children(panel).contains(box))attach((UIPanelAPI)panel,portrait);
                }else if(++missedAnchorFrames==120){Global.getLogger(RefitCrewBox.class).warn("Command Crew portrait anchor not found: refit="+(refit==null?"missing":refit.getClass().getName())+", officerPanel="+(panel==null?"missing":panel.getClass().getName()));}
            }
            if(box!=null&&captain!=null)box.getPosition().rightOfTop(captain,8);
            if(chip!=null&&box!=null)chip.getPosition().rightOfTop(box,6);
            if(portraitOverlay!=null&&captain!=null&&attachedTo!=null){PositionAPI cp=captain.getPosition(),pp=attachedTo.getPosition();if(cp!=null&&pp!=null)portraitOverlay.getPosition().inTL(cp.getX()-pp.getX(),pp.getY()+pp.getHeight()-cp.getY()-cp.getHeight());}
            if(coreWindowRequested){coreWindowRequested=false;if(AiCores.automated(member)&&!AiCorePopup.isOpen())ownsCoreWindow=AiCorePopup.open(adder.getCorePanel(),member,new Runnable(){public void run(){RefitButtonAdder.setRequiresVariantUpdate(true);}});}
            if(openRequested){openRequested=false;openPicker(adder.getCorePanel());}
        }catch(RuntimeException failure){
            if(!logged){Global.getLogger(RefitCrewBox.class).warn("Could not attach captain-side Command Crew box; Additional Options remains available",failure);logged=true;}
            detach();
        }
    
 }catch(Throwable lhFail){Safe.fail("RefitCrewBox.advance:57",lhFail);}
}
    private void attach(UIPanelAPI panel,UIComponentAPI portrait){
        removeExtras();if(box!=null&&attachedTo!=null)attachedTo.removeComponent(box);
        attachedTo=panel;captain=portrait;size=portrait.getPosition().getWidth()*.8f;
        BoxPlugin plugin=new BoxPlugin();box=Global.getSettings().createCustom(size,size+20,plugin);
        attachedTo.addComponent(box).rightOfTop(portrait,8);
        TooltipMakerAPI label=box.createUIElement(size,size+20,false);label.addSpacer(size+2);
        plugin.label=label.addPara(""+Plugin.assigned(member.getId()).size()+"/"+Plugin.slots(member),0);plugin.label.setAlignment(Alignment.MID);
        box.addUIElement(label).inTL(0,0);
        if(AiCores.automated(member)){
            chip=Global.getSettings().createCustom(FleetOfficerIndicators.CoreChip.SIZE,FleetOfficerIndicators.CoreChip.SIZE,new FleetOfficerIndicators.CoreChip(new Runnable(){public void run(){coreWindowRequested=true;}}));
            attachedTo.addComponent(chip).rightOfTop(box,6);
            portraitOverlay=Global.getSettings().createCustom(portrait.getPosition().getWidth(),portrait.getPosition().getHeight(),new PortraitOverlay());
            attachedTo.addComponent(portraitOverlay).inTL(0,0);attachedTo.bringComponentToTop(box);attachedTo.bringComponentToTop(chip);
        }
        label.addTooltipToPrevious(new TooltipMakerAPI.TooltipCreator(){
            public boolean isTooltipExpandable(Object data){return false;}
            public float getTooltipWidth(Object data){return 360;}
            public void createTooltip(TooltipMakerAPI t,boolean expanded,Object data){if(aiMode()){t.addPara("AI Subroutines",0);for(String line:AiSub.describe(member))t.addPara(line,3);return;}t.addPara("Command Crew - click to select officers",0);for(Plugin.Officer o:Plugin.assigned(member.getId()))CrewRefitPanel.describe(t,o,36);}
        },TooltipMakerAPI.TooltipLocation.RIGHT);
    }
    private void openPicker(UIPanelAPI parent){
        if(popup!=null)return;
        // Automated ships: the box opens the AI core window (cores and personalities) instead of the human crew picker.
        if(AiCores.automated(member)){ownsCoreWindow=AiCorePopup.open(parent,member,new Runnable(){public void run(){RefitButtonAdder.setRequiresVariantUpdate(true);}});return;}
        float width=Math.min(820,Global.getSettings().getScreenWidth()-80),height=Math.min(660,Global.getSettings().getScreenHeight()-120);
        PopupPlugin backdrop=new PopupPlugin();popup=Global.getSettings().createCustom(width,height,backdrop);popupParent=parent;
        parent.addComponent(popup).inMid();parent.bringComponentToTop(popup);
        picker=new CrewRefitPanel(new RefitControls(){
            public void closePanel(){closeRequested=true;}
            public void applyChanges(){RefitButtonAdder.setRequiresVariantUpdate(true);}
        },popup,member,variant);
        picker.initialise();
    }
    private void closePopup(){if(picker!=null)picker.dispose();if(popup!=null&&popupParent!=null)popupParent.removeComponent(popup);picker=null;popup=null;popupParent=null;}
    private void removeExtras(){if(attachedTo!=null){if(chip!=null)attachedTo.removeComponent(chip);if(portraitOverlay!=null)attachedTo.removeComponent(portraitOverlay);}chip=null;portraitOverlay=null;}
    /** detach() runs every frame on every tab but Refit, so it may only close a window this box opened, never one opened from the Fleet screen. */
    private void detach(){if(ownsCoreWindow){ownsCoreWindow=false;AiCorePopup.closeCurrent();}closePopup();removeExtras();if(box!=null&&attachedTo!=null)attachedTo.removeComponent(box);box=null;attachedTo=null;captain=null;member=null;variant=null;openRequested=false;closeRequested=false;}

    /** AI-captained ships, and ships holding only a preserved AI set, show the subroutine strip instead of the human crew box. */
    private boolean aiMode(){if(member==null)return false;AiSub.View v=AiSub.view(member);return v!=null&&(v.active||!Plugin.captain(member));}
    private String aiLabel(){AiSub.View v=AiSub.view(member);if(v==null)return "";return "AI "+v.specs.size()+"/"+AiSub.MAX_SUBS+(v.active?"":" off");}
    /** Three slots across the box: portrait with the specialisation silhouette for each subroutine, dim outline when empty, and a thin bar for development in progress. */
    private void renderAi(float x,float y,float alpha){
        AiSub.View v=AiSub.view(member);if(v==null)return;
        float gap=3f,slot=(size-4-2*gap)/AiSub.MAX_SUBS,left=x+2,bottom=y+(size-slot)/2f;
        java.awt.Color tint=v.active?java.awt.Color.WHITE:new java.awt.Color(110,120,125),line=v.active?AiIcons.ACTIVE:AiIcons.INACTIVE;
        for(int i=0;i<AiSub.MAX_SUBS;i++){
            float sx=left+i*(slot+gap);
            if(i<v.specs.size()){
                GL11.glEnable(GL11.GL_TEXTURE_2D);boolean drawn=AiIcons.portrait(i<v.portraits.size()?v.portraits.get(i):null,sx,bottom,slot,alpha*(v.active?1f:.55f),tint);GL11.glDisable(GL11.GL_TEXTURE_2D);
                AiIcons.pip(v.specs.get(i),sx+slot-5,bottom+5,3.2f,line,alpha);
                GL11.glColor4f(line.getRed()/255f,line.getGreen()/255f,line.getBlue()/255f,alpha);GL11.glLineWidth(1.5f);GL11.glBegin(GL11.GL_LINE_LOOP);GL11.glVertex2f(sx,bottom);GL11.glVertex2f(sx+slot,bottom);GL11.glVertex2f(sx+slot,bottom+slot);GL11.glVertex2f(sx,bottom+slot);GL11.glEnd();
                if(!drawn)AiIcons.glyph(v.specs.get(i),sx+slot/2,bottom+slot/2,slot*.64f,line,alpha);
            }else AiIcons.emptySlot(sx+slot/2,bottom+slot/2,slot/2,line,alpha);
        }
        AiSub.Record r=v.record;
        if(r!=null&&r.dev!=null&&r.dev.total>0){float done=Math.max(0,Math.min(1,1-r.dev.left/r.dev.total));float by=bottom-6;
            GL11.glColor4f(.1f,.14f,.16f,alpha);GL11.glRectf(left,by,left+size-4,by+3);
            if(v.active)GL11.glColor4f(AiIcons.ACTIVE.getRed()/255f,AiIcons.ACTIVE.getGreen()/255f,AiIcons.ACTIVE.getBlue()/255f,alpha);else GL11.glColor4f(.55f,.6f,.62f,alpha);
            GL11.glRectf(left,by,left+(size-4)*done,by+3);}
    }

    /**
     * Draws the ship captain's current portrait over the vanilla captain slot of an AI ship. The vanilla slot only redraws when the
     * ship is selected again, so after a personality is fitted it would keep showing the old face. Drawing only; clicks pass through.
     */
    private class PortraitOverlay implements CustomUIPanelPlugin {
        PositionAPI position;
        public void positionChanged(PositionAPI p){position=p;}public void advance(float a){}public void renderBelow(float a){}public void buttonPressed(Object id){}public void processInput(List<InputEventAPI> events){}
        public void render(float alpha){
            try{
                if(position==null||member==null||!AiCores.automated(member)||member.getCaptain()==null||!member.getCaptain().isAICore())return;
                String path=member.getCaptain().getPortraitSprite();if(path==null)return;
                com.fs.starfarer.api.graphics.SpriteAPI sprite=Global.getSettings().getSprite(path);if(sprite==null)return;
                float inset=3f;sprite.setSize(position.getWidth()-2*inset,position.getHeight()-2*inset);sprite.setAlphaMult(alpha);sprite.setColor(java.awt.Color.WHITE);
                sprite.render(position.getX()+inset,position.getY()+inset);
            }catch(Throwable failure){Safe.fail("RefitCrewBox.PortraitOverlay",failure);}
        }
    }

    private class BoxPlugin implements CustomUIPanelPlugin {
        PositionAPI position;LabelAPI label;
        public void positionChanged(PositionAPI p){position=p;}
        public void advance(float amount){
 try{if(label!=null&&member!=null)label.setText(aiMode()?aiLabel():""+Plugin.assigned(member.getId()).size()+"/"+Plugin.slots(member));
 }catch(Throwable lhFail){Safe.fail("RefitCrewBox.advance:140",lhFail);}
}
        public void renderBelow(float alpha){if(position==null||member==null)return;
            float x=position.getX(),y=position.getY()+position.getHeight()-size;
            GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
            try{
                GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);
                GL11.glColor4f(.02f,.04f,.05f,.95f*alpha);GL11.glRectf(x,y,x+size,y+size);
                if(aiMode()){renderAi(x,y,alpha);return;}
                List<Plugin.Officer> crew=Plugin.assigned(member.getId());
                if(crew.isEmpty()){
                    GL11.glColor4f(.3f,.65f,.7f,alpha);GL11.glLineWidth(4);GL11.glBegin(GL11.GL_LINES);GL11.glVertex2f(x+size*.3f,y+size*.5f);GL11.glVertex2f(x+size*.7f,y+size*.5f);GL11.glVertex2f(x+size*.5f,y+size*.3f);GL11.glVertex2f(x+size*.5f,y+size*.7f);GL11.glEnd();
                }else{
                    GL11.glEnable(GL11.GL_TEXTURE_2D);
                    GroupPortrait.draw(crew,x+2,y+2,size-4,alpha);
                }
                GL11.glDisable(GL11.GL_TEXTURE_2D);java.awt.Color department=Plugin.assigned(member.getId()).isEmpty()?java.awt.Color.GRAY:Department.of(Plugin.assigned(member.getId()).get(0).role).color;GL11.glColor4f(department.getRed()/255f,department.getGreen()/255f,department.getBlue()/255f,alpha);GL11.glLineWidth(4);GL11.glBegin(GL11.GL_LINE_LOOP);GL11.glVertex2f(x,y);GL11.glVertex2f(x+size,y);GL11.glVertex2f(x+size,y+size);GL11.glVertex2f(x,y+size);GL11.glEnd();
            }finally{GL11.glPopAttrib();}
        }
        public void render(float alpha){}
        public void processInput(List<InputEventAPI> events){if(position==null||popup!=null||AiCorePopup.isOpen())return;for(InputEventAPI event:events){if(event.isConsumed())continue;if(event.isLMBDownEvent()&&position.containsEvent(event)){if(!aiMode())openRequested=true;event.consume();break;}}}
        public void buttonPressed(Object data){}
    }
    private class PopupPlugin implements CustomUIPanelPlugin {
        PositionAPI position;
        public void positionChanged(PositionAPI p){position=p;}
        public void advance(float amount){}
        public void renderBelow(float alpha){if(position==null)return;GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);try{GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);GL11.glColor4f(0,0,0,.55f*alpha);GL11.glRectf(0,0,Global.getSettings().getScreenWidth(),Global.getSettings().getScreenHeight());GL11.glColor4f(.015f,.025f,.03f,.98f*alpha);GL11.glRectf(position.getX(),position.getY(),position.getX()+position.getWidth(),position.getY()+position.getHeight());}finally{GL11.glPopAttrib();}}
        public void render(float alpha){}
        public void processInput(List<InputEventAPI> events){for(InputEventAPI event:events){if(event.isConsumed())continue;if(event.isKeyUpEvent()&&event.getEventValue()==Keyboard.KEY_ESCAPE){closeRequested=true;event.consume();continue;}if(event.isKeyboardEvent())event.consume();else if(event.isMouseDownEvent()){if(position!=null&&!position.containsEvent(event))closeRequested=true;event.consume();}else if(event.isMouseMoveEvent()||event.isMouseScrollEvent())event.consume();}}
        public void buttonPressed(Object data){}
    }
}
