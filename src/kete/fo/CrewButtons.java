package kete.fo;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import com.fs.starfarer.api.campaign.CustomUIPanelPlugin;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.ui.*;

/** Custom Intel panels poll native button state; they do not inherit Intel action dispatch. */
public final class CrewButtons implements CustomUIPanelPlugin {
 private final List<ButtonAPI> buttons=new ArrayList<ButtonAPI>();
 private final List<String> actions=new ArrayList<String>();
 private final BooleanSupplier current;
 private final Consumer<String> handler;
 CrewButtons(BooleanSupplier current,Consumer<String> handler){this.current=current;this.handler=handler;}
 ButtonAPI add(TooltipMakerAPI tooltip,String label,String action,float width,float height,float pad){
  ButtonAPI button=tooltip.addButton(label,action,width,height,pad);
  return watch(button,action);
 }
 public ButtonAPI watch(ButtonAPI button,String action){buttons.add(button);actions.add(action);return button;}
 public static ButtonAPI add(CrewButtons registry,TooltipMakerAPI tooltip,String label,Object action,float width,float height,float pad){ButtonAPI button=tooltip.addButton(label,action,width,height,pad);return registry==null?button:registry.watch(button,String.valueOf(action));}
 void attach(CustomPanelAPI panel){panel.addComponent(panel.createCustomPanel(1,1,this)).inTL(0,0);}
 public void advance(float amount){
 try{
  if(!current.getAsBoolean())return;
  for(int i=0;i<buttons.size();i++){ButtonAPI button=buttons.get(i);if(!button.isChecked())continue;
   button.setChecked(false);if(!button.isEnabled())continue;
   handler.accept(actions.get(i));return;
  }
 
 }catch(Throwable lhFail){Safe.fail("CrewButtons.advance:25",lhFail);}
}
 public void positionChanged(PositionAPI position){}
 public void renderBelow(float alpha){}
 public void render(float alpha){}
 public void processInput(List<InputEventAPI> events){}
 public void buttonPressed(Object id){}
}
