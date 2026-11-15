package kete.fo;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.ui.*;
import lunalib.lunaUI.elements.LunaElement;
import org.lwjgl.opengl.GL11;
import java.util.*;
import java.util.function.*;
/** Continuous, virtualised portrait grid; visible cells alone can receive clicks. */
@SuppressWarnings("this-escape")
public class PortraitGrid extends LunaElement {
 public static final float CELL=88,FACE=76;
 private final List<String> portraits;private final Supplier<String> current;private final Consumer<String> choose;
 private int hovered=-1;private int first;private boolean disposed,dragging;
 public PortraitGrid(TooltipMakerAPI parent,float width,float height,List<String> portraits,Supplier<String> current,Consumer<String> choose){super(parent,width,height);this.portraits=new ArrayList<String>(portraits);this.current=current;this.choose=choose;setRenderBackground(false);setRenderBorder(false);int index=this.portraits.indexOf(current.get());first=Math.max(0,Math.min(maxFirst(),index<0?0:index/columns()));}
 public int columns(){return Math.max(1,(int)((getWidth()-18)/CELL));}public int visibleRows(){return Math.max(1,(int)(getHeight()/CELL));}public int maxFirst(){return Math.max(0,(portraits.size()+columns()-1)/columns()-visibleRows());}public int first(){return first;}
 public void dispose(){disposed=true;}public void scrollRows(int amount){if(!disposed)first=Math.max(0,Math.min(maxFirst(),first+amount));}
 public int hit(float x,float y){if(x<0||x>=getWidth()-18||y<0||y>=visibleRows()*CELL)return -1;int col=(int)(x/CELL),row=(int)(y/CELL);if(col>=columns()||x%CELL>=FACE+4||y%CELL>=FACE+4)return -1;int index=(first+row)*columns()+col;return index<portraits.size()?index:-1;}
 private boolean inside(InputEventAPI e){PositionAPI p=getPosition();return e.getX()>=p.getX()&&e.getX()<p.getX()+getWidth()&&e.getY()>=p.getY()&&e.getY()<p.getY()+getHeight();}
 private void drag(InputEventAPI e){float fraction=1-(e.getY()-getPosition().getY())/getHeight();first=Math.max(0,Math.min(maxFirst(),Math.round(fraction*maxFirst())));}
 public void processInput(List<InputEventAPI> events){if(disposed)return;for(InputEventAPI e:events){if(e.isMouseMoveEvent())hovered=inside(e)?hit(e.getX()-getPosition().getX(),getPosition().getY()+getHeight()-e.getY()):-1;if(e.isMouseUpEvent())dragging=false;if(e.isMouseScrollEvent()&&inside(e)){int delta=e.getEventValue();if(delta==0)delta=e.getDY();if(delta!=0)scrollRows(delta>0?-1:1);e.consume();}else if(e.isLMBDownEvent()&&inside(e)){if(e.getX()>=getPosition().getX()+getWidth()-14){dragging=true;drag(e);}else{int index=hit(e.getX()-getPosition().getX(),getPosition().getY()+getHeight()-e.getY());if(index>=0)choose.accept(portraits.get(index));}e.consume();}else if(dragging&&e.isMouseMoveEvent()){drag(e);e.consume();}}}
 public void renderBelow(float alpha){}
 public void render(float alpha){if(disposed)return;PositionAPI p=getPosition();GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);try{GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);
  int start=first*columns(),end=Math.min(portraits.size(),start+visibleRows()*columns());for(int i=start;i<end;i++){int slot=i-start;float x=p.getX()+(slot%columns())*CELL+2,y=p.getY()+getHeight()-(slot/columns())*CELL-FACE-2;boolean selected=portraits.get(i).equals(current.get())||i==hovered;GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glColor4f(selected?.4f:.1f,selected?.95f:.25f,selected?.6f:.3f,alpha);GL11.glRectf(x-2,y-2,x+FACE+2,y+FACE+2);GL11.glEnable(GL11.GL_TEXTURE_2D);GroupPortrait.drawSprite(portraits.get(i),x,y,FACE,alpha);}
  if(maxFirst()>0){float x=p.getX()+getWidth()-10,h=getHeight(),thumb=Math.max(24,h*visibleRows()/((portraits.size()+columns()-1)/columns())),top=(h-thumb)*first/maxFirst();GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glColor4f(.08f,.14f,.16f,alpha);GL11.glRectf(x,p.getY(),x+8,p.getY()+h);GL11.glColor4f(.3f,.65f,.7f,alpha);GL11.glRectf(x,p.getY()+h-top-thumb,x+8,p.getY()+h-top);}
 }finally{GL11.glPopAttrib();}}
}
