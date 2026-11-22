package kete.fo;

import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;

/** A paged grid of mission tiles (picture, name, a line of detail, a Choose button), in the style of the portrait pickers. */
final class MissionGrid implements CustomDialogDelegate,CustomUIPanelPlugin{
 /** One choice. The icon is an optional sprite path. */
 static final class Tile{
  final String id,title,detail,icon;
  Tile(String id,String title,String detail,String icon){this.id=id;this.title=title;this.detail=detail;this.icon=icon;}
 }
 interface Result{void picked(String id);void cancelled();}
 static final int COLUMNS=3,ROWS=3,PER_PAGE=COLUMNS*ROWS;
 private final String heading;private final List<Tile> tiles;private final Result result;
 private CustomPanelAPI panel;private CustomDialogCallback callback;private CrewButtons buttons;
 private final List<UIComponentAPI> shown=new ArrayList<UIComponentAPI>();
 private int page;private boolean closed;private String pending;
 private MissionGrid(String heading,List<Tile> tiles,Result result){this.heading=heading;this.tiles=tiles;this.result=result;}
 static void open(InteractionDialogAPI dialog,String heading,List<Tile> tiles,Result result){
  float w=Math.min(900f,Global.getSettings().getScreenWidth()-160f),h=Math.min(640f,Global.getSettings().getScreenHeight()-180f);
  dialog.showCustomDialog(w,h,new MissionGrid(heading,tiles,result));
 }
 public void createCustomDialog(CustomPanelAPI panel,CustomDialogCallback callback){
  this.panel=panel;this.callback=callback;
  buttons=new CrewButtons(new java.util.function.BooleanSupplier(){public boolean getAsBoolean(){return !closed;}},new java.util.function.Consumer<String>(){public void accept(String id){pending=id;}});
  buttons.attach(panel);draw();
 }
 private void draw(){
  for(UIComponentAPI c:shown)panel.removeComponent(c);shown.clear();
  float width=panel.getPosition().getWidth(),height=panel.getPosition().getHeight();
  int pages=Math.max(1,(tiles.size()+PER_PAGE-1)/PER_PAGE);page=Math.max(0,Math.min(page,pages-1));
  TooltipMakerAPI head=panel.createUIElement(width-24,40,false);head.addSectionHeading(heading+(pages>1?" (page "+(page+1)+" of "+pages+")":""),Alignment.MID,0);
  panel.addUIElement(head).inTL(12,4);shown.add(head);
  float gap=10,tileW=(width-24-gap*(COLUMNS-1))/COLUMNS,tileH=(height-110-gap*(ROWS-1))/ROWS,top=48;
  int start=page*PER_PAGE;
  for(int i=start;i<Math.min(tiles.size(),start+PER_PAGE);i++){
   int slot=i-start,col=slot%COLUMNS,row=slot/COLUMNS;Tile tile=tiles.get(i);
   TooltipMakerAPI el=panel.createUIElement(tileW,tileH,false);
   boolean drawn=false;
   if(tile.icon!=null){try{el.beginImageWithText(tile.icon,Math.min(56f,tileH-50f));el.addPara(tile.title,Misc.getHighlightColor(),0);el.addImageWithText(2);drawn=true;}catch(Throwable ignored){drawn=false;}}
   if(!drawn)el.addPara(tile.title,Misc.getHighlightColor(),4);
   if(tile.detail!=null)el.addPara(tile.detail,Misc.getGrayColor(),3);
   buttons.add(el,"Choose","pick:"+i,tileW-14,24,6);
   panel.addUIElement(el).inTL(12+col*(tileW+gap),top+row*(tileH+gap));shown.add(el);
  }
  if(tiles.isEmpty()){TooltipMakerAPI none=panel.createUIElement(width-24,40,false);none.addPara("Nothing here yet.",Misc.getGrayColor(),4);panel.addUIElement(none).inTL(12,top);shown.add(none);}
  if(pages>1){
   TooltipMakerAPI nav=panel.createUIElement(width-24,30,false);
   if(page>0)buttons.add(nav,"Previous page","prev",150,24,0);
   if(page<pages-1){ButtonAPI next=buttons.add(nav,"Next page","next",150,24,0);if(page>0)next.getPosition().inTL(160,0);}
   panel.addUIElement(nav).inBL(12,10);shown.add(nav);
  }
 }
 public void advance(float amount){
  if(closed||pending==null)return;String id=pending;pending=null;
  if("prev".equals(id)){page--;draw();return;}
  if("next".equals(id)){page++;draw();return;}
  if(id.startsWith("pick:")){int i=Integer.parseInt(id.substring(5));if(i>=0&&i<tiles.size()){closed=true;String chosen=tiles.get(i).id;callback.dismissCustomDialog(0);result.picked(chosen);}}
 }
 public boolean hasCancelButton(){return false;}public String getConfirmText(){return "Back";}public String getCancelText(){return "Back";}
 public void customDialogConfirm(){if(!closed){closed=true;result.cancelled();}}public void customDialogCancel(){customDialogConfirm();}
 public CustomUIPanelPlugin getCustomPanelPlugin(){return this;}
 public void positionChanged(PositionAPI p){}public void renderBelow(float a){}public void render(float a){}public void processInput(List<InputEventAPI> events){}public void buttonPressed(Object id){}
}
