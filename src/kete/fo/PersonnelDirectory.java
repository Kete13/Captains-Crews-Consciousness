package kete.fo;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.ui.*;
import java.util.*;

/** A separate portrait-based NPC recruitment directory, leaving station comms intact. */
public class PersonnelDirectory implements CustomDialogDelegate,CustomUIPanelPlugin {
    private final InteractionDialogAPI dialog;private final List<Plugin.Officer> candidates;private final String title;
    private final Runnable onRecruit,onClose;
    private CustomPanelAPI panel;private TooltipMakerAPI header,body;private OfficerScrollList list;
    private Runnable debugRefresh;private CustomDialogCallback callback;
    private String pending,message="";private boolean closed;
    public PersonnelDirectory(InteractionDialogAPI dialog,List<Plugin.Officer> candidates,String title,Runnable onRecruit,Runnable onClose){this.dialog=dialog;this.candidates=candidates;this.title=title;this.onRecruit=onRecruit;this.onClose=onClose;}
    public static void open(InteractionDialogAPI dialog,List<Plugin.Officer> pool,String title,Runnable onRecruit,Runnable onClose){
        dialog.showCustomDialog(Math.min(920,Global.getSettings().getScreenWidth()-160),Math.min(650,Global.getSettings().getScreenHeight()-180),new PersonnelDirectory(dialog,pool,title,onRecruit,onClose));
    }
    public static void openDebug(InteractionDialogAPI dialog,List<Plugin.Officer> pool,String title,Runnable onRecruit,Runnable onClose,Runnable refresh){PersonnelDirectory directory=new PersonnelDirectory(dialog,pool,title,onRecruit,onClose);directory.debugRefresh=refresh;dialog.showCustomDialog(Math.min(920,Global.getSettings().getScreenWidth()-160),Math.min(650,Global.getSettings().getScreenHeight()-180),directory);}
    public void createCustomDialog(CustomPanelAPI panel,CustomDialogCallback callback){this.panel=panel;this.callback=callback;rebuild();}
    private void rebuild(){if(closed||panel==null)return;int first=list==null?0:list.first();if(list!=null)list.dispose();if(header!=null)panel.removeComponent(header);if(body!=null)panel.removeComponent(body);
        float width=panel.getPosition().getWidth(),height=panel.getPosition().getHeight();
        float offset=debugRefresh==null?88:124;
        header=panel.createUIElement(width-24,offset-12,false);header.addSectionHeading(title,Alignment.MID,0);header.setParaFontVictor14();header.addPara("Candidates: "+candidates.size()+" | Salary: "+(int)Plugin.salary+" credits/month | No signing fee",5);header.addPara(message.isEmpty()?"Scroll to browse. Background and specialisation are shown below each bonus.":message,4);if(debugRefresh!=null)new RefitClickButton(header,"Refresh test candidates","debugRefresh",240,true,id->{if(!closed)pending=id;});panel.addUIElement(header).inTL(12,12);
        body=panel.createUIElement(width-24,height-offset-6,false);if(candidates.isEmpty())body.addPara("No candidates remaining. Market and contact listings refresh monthly.",5);
        list=new OfficerScrollList(body,width-24,Math.max(80,height-offset-12),candidates,first,(parent,o,w)->OfficerRow.add(parent,o,w,"Available","Recruit","hire:"+o.person.getId(),null,id->{if(!closed)pending=id;}));panel.addUIElement(body).inTL(12,offset);
    }
    public void advance(float amount){
 try{if(closed||pending==null)return;String id=pending;pending=null;if(id.equals("debugRefresh")&&debugRefresh!=null){debugRefresh.run();message="Fresh test candidates generated.";rebuild();return;}if(!id.startsWith("hire:"))return;
        for(Plugin.Officer o:new ArrayList<Plugin.Officer>(candidates))if(o.person.getId().equals(id.substring(5))){Plugin.recruit(o,candidates);message=o.person.getNameString()+" recruited. Assign through Refit or Intel > Command Crew.";dialog.getTextPanel().addPara(message);if(onRecruit!=null)onRecruit.run();break;}rebuild();
    
 }catch(Throwable lhFail){Safe.fail("PersonnelDirectory.advance:28",lhFail);}
}
    private void close(){if(closed)return;closed=true;if(list!=null)list.dispose();if(onClose!=null)onClose.run();}
    public boolean hasCancelButton(){return false;}public String getConfirmText(){return "Close directory";}public String getCancelText(){return "Cancel";}
    public void customDialogConfirm(){close();}public void customDialogCancel(){close();}public CustomUIPanelPlugin getCustomPanelPlugin(){return this;}
    public void positionChanged(PositionAPI p){}public void renderBelow(float a){}public void render(float a){}public void processInput(List<InputEventAPI> events){if(debugRefresh==null||closed)return;for(InputEventAPI event:events)if(!event.isConsumed()&&event.isKeyDownEvent()&&event.getEventValue()==org.lwjgl.input.Keyboard.KEY_ESCAPE){event.consume();if(callback!=null)callback.dismissCustomDialog(0);close();break;}}public void buttonPressed(Object id){}
    public static void preview(InteractionDialogAPI dialog,List<Plugin.Officer> officers){if(officers.isEmpty())return;TooltipMakerAPI t=dialog.getTextPanel().beginTooltip();for(Plugin.Officer o:officers)OfficerRow.describe(t,o,48);dialog.getTextPanel().addTooltip();}
}
