package kete.fo;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CustomUIPanelPlugin;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.ui.*;
import java.util.*;

public class CrewRefitPanel implements CustomUIPanelPlugin {
    private final RefitControls owner;private final CustomPanelAPI background;private final FleetMemberAPI member;
    private ShipVariantAPI edited;private CustomPanelAPI content;
    private String message="",filter="reserve",signature="",pendingAction;
    private boolean disposed,needsRebuild;private float elapsed;
    private TooltipMakerAPI header,bodyLeft,bodyRight,footer;
    private OfficerScrollList assignedList,reserveList;
    public CrewRefitPanel(RefitControls owner,CustomPanelAPI background,FleetMemberAPI member,ShipVariantAPI edited){this.owner=owner;this.background=background;this.member=member;this.edited=edited;}
    public void initialise(){content=Global.getSettings().createCustom(background.getPosition().getWidth(),background.getPosition().getHeight(),this);background.addComponent(content).inTL(0,0);rebuild();}
    public void observeRefit(FleetMemberAPI current,ShipVariantAPI variant){if(disposed)return;if(current==null||!member.getId().equals(current.getId())){dispose();owner.closePanel();return;}if(variant!=null&&variant!=edited){edited=variant;needsRebuild=true;}}
    public void dispose(){disposed=true;pendingAction=null;if(assignedList!=null)assignedList.dispose();if(reserveList!=null)reserveList.dispose();}
    public static void describe(TooltipMakerAPI t,Plugin.Officer o,float size){OfficerRow.describe(t,o,size);}
    private void queue(String action){if(!disposed)pendingAction=action;}
    private void button(TooltipMakerAPI t,String label,String action,float width){t.addSpacer(4);new RefitClickButton(t,label,action,width,true,this::queue);}
    private String signature(){String result=filter+":"+(member.getCaptain()==null?"":member.getCaptain().getId())+":"+member.isMothballed();for(Plugin.Officer o:Plugin.state().roster)result+=":"+o.person.getId()+":"+o.ship+":"+o.advancement+":"+o.affinity+":"+o.person.getPortraitSprite()+":"+Trait.list(o);return result;}
    private void rebuild(){if(disposed)return;
        int left=assignedList==null?0:assignedList.first(),right=reserveList==null?0:reserveList.first();
        if(assignedList!=null)assignedList.dispose();if(reserveList!=null)reserveList.dispose();
        if(header!=null)content.removeComponent(header);if(bodyLeft!=null)content.removeComponent(bodyLeft);if(bodyRight!=null)content.removeComponent(bodyRight);if(footer!=null)content.removeComponent(footer);
        float width=content.getPosition().getWidth(),height=content.getPosition().getHeight(),half=(width-48)/2,bodyHeight=height-152;
        header=content.createUIElement(width-24,96,false);header.addSectionHeading("Command Crew - "+member.getShipName(),Alignment.MID,0);
        header.setParaFontVictor14();header.addPara("Changes save the current refit, including pending equipment edits.",5);header.addPara((int)Plugin.salary+" credits/month per officer. Background and specialisation are shown in each listing.",3);if(!message.isEmpty())header.addPara(message,4);content.addUIElement(header).inTL(12,12);
        bodyLeft=content.createUIElement(half,bodyHeight,false);List<Plugin.Officer> assigned=Plugin.assigned(member.getId());bodyLeft.addSectionHeading("Assigned "+assigned.size()+" / "+Role.slots(edited.getHullSpec().getHullSize()),Alignment.MID,0);
        boolean captain=Plugin.captain(member);if(!captain)bodyLeft.addPara("Assign a captain to activate bonuses.",4);
        if(assigned.isEmpty())bodyLeft.addPara("No Command Crew assigned.",8);
        assignedList=new OfficerScrollList(bodyLeft,half,Math.max(80,bodyHeight-(captain?30:58)),assigned,left,(parent,o,w)->OfficerRow.add(parent,o,w,"Assigned","Unassign","remove:"+o.person.getId(),null,this::queue));
        content.addUIElement(bodyLeft).inTL(12,116);
        bodyRight=content.createUIElement(half,bodyHeight,false);bodyRight.addSectionHeading("Officer roster - scroll to browse",Alignment.MID,0);
        button(bodyRight,filter.equals("reserve")?"Show all officers":"Show reserve officers only","filter",half-10);
        List<Plugin.Officer> available=new ArrayList<Plugin.Officer>();for(Plugin.Officer o:Plugin.state().roster)if(!member.getId().equals(o.ship)&&(!filter.equals("reserve")||Plugin.member(o.ship)==null))available.add(o);
        if(available.isEmpty())bodyRight.addPara("No officers available in this view.",5);
        reserveList=new OfficerScrollList(bodyRight,half,Math.max(80,bodyHeight-66),available,right,(parent,o,w)->{FleetMemberAPI source=Plugin.member(o.ship);OfficerRow.add(parent,o,w,source==null?"Reserve":"On "+source.getShipName(),source==null?"Assign":"Transfer","assign:"+o.person.getId(),RefitAssignments.validate(o,member,edited),this::queue);});
        content.addUIElement(bodyRight).inTL(half+36,116);
        footer=content.createUIElement(width-24,28,false);button(footer,"Close","close",120);content.addUIElement(footer).inTL(12,height-32);signature=signature();needsRebuild=false;
    }
    private void act(String action){if(action.equals("close")){owner.closePanel();return;}if(action.equals("filter")){filter=filter.equals("reserve")?"all":"reserve";if(reserveList!=null)reserveList.scrollRows(-reserveList.first());needsRebuild=true;return;}
        int colon=action.indexOf(':');if(colon<0)return;String command=action.substring(0,colon),id=action.substring(colon+1);Plugin.Officer selected=null;for(Plugin.Officer o:Plugin.state().roster)if(o.person.getId().equals(id)){selected=o;break;}
        String error=command.equals("assign")?RefitAssignments.assign(selected,member,edited):RefitAssignments.unassign(selected,member,edited);Global.getLogger(CrewRefitPanel.class).info("Command Crew refit "+command+" on "+member.getShipName()+": "+(error==null?"success":error));message=error==null?(command.equals("assign")?"Officer assigned.":"Officer returned to reserve."):error;if(error==null)owner.applyChanges();needsRebuild=true;
    }
    public void advance(float amount){
 try{if(disposed||content==null)return;if(pendingAction!=null){String action=pendingAction;pendingAction=null;act(action);}elapsed+=amount;if(elapsed>.25f){elapsed=0;if(!signature.equals(signature()))needsRebuild=true;}if(needsRebuild)rebuild();
 }catch(Throwable lhFail){Safe.fail("CrewRefitPanel.advance:49",lhFail);}
}
    public void positionChanged(PositionAPI p){}public void renderBelow(float a){}public void render(float a){}public void processInput(List<InputEventAPI> events){}public void buttonPressed(Object id){}
}
