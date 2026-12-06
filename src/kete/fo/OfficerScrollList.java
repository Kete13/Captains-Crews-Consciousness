package kete.fo;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.ui.*;
import lunalib.lunaUI.elements.LunaElement;
import org.lwjgl.opengl.GL11;
import java.util.*;

/** Row-by-row wheel scrolling and a draggable thumb; no native scroller input layer. */
@SuppressWarnings("this-escape")
public class OfficerScrollList extends LunaElement {
    public interface RowMaker {void add(TooltipMakerAPI parent,Plugin.Officer officer,float width);}
    private final List<Plugin.Officer> officers;
    private final RowMaker rows;
    private int first, generation;
    private boolean dirty=true,dragging,disposed;
    public OfficerScrollList(TooltipMakerAPI parent,float width,float height,List<Plugin.Officer> officers,int first,RowMaker rows){
        super(parent,width,height);this.officers=new ArrayList<Plugin.Officer>(officers);this.rows=rows;setRenderBackground(false);setRenderBorder(false);this.first=clamp(first);rebuild();
    }
    public int first(){return first;}
    public int visibleRows(){return Math.max(1,(int)(getHeight()/OfficerRow.STEP));}
    public int maxFirst(){return Math.max(0,officers.size()-visibleRows());}
    public int count(){return officers.size();}
    public void dispose(){disposed=true;generation++;}
    public boolean active(){return !disposed;}
    private int clamp(int index){return Math.max(0,Math.min(index,maxFirst()));}
    public void scrollRows(int delta){int next=clamp(first+delta);if(next!=first){first=next;dirty=true;}}
    private void rebuild(){
        if(disposed)return;generation++;
        getElementPanel().removeComponent(getInnerElement());
        TooltipMakerAPI content=getElementPanel().createUIElement(getWidth()-16,getHeight(),false);setInnerElement(content);getElementPanel().addUIElement(content).inTL(0,0);
        for(int i=first;i<Math.min(officers.size(),first+visibleRows());i++)rows.add(content,officers.get(i),getWidth()-18);
        dirty=false;
    }
    @Override public void advance(float amount){
 try{if(dirty)rebuild();
 }catch(Throwable lhFail){Safe.fail("OfficerScrollList.advance:34",lhFail);}
}
    private boolean inside(InputEventAPI e){PositionAPI p=getPosition();return e.getX()>=p.getX()&&e.getX()<=p.getX()+getWidth()&&e.getY()>=p.getY()&&e.getY()<=p.getY()+getHeight();}
    private void drag(InputEventAPI e){float y=getPosition().getY();float fraction=1-(e.getY()-y)/getHeight();int next=clamp(Math.round(fraction*maxFirst()));if(next!=first){first=next;dirty=true;}}
    @Override public void processInput(List<InputEventAPI> events){if(disposed)return;for(InputEventAPI e:events){
        if(e.isMouseUpEvent())dragging=false;
        if(e.isMouseScrollEvent()&&inside(e)){int direction=e.getEventValue();if(direction==0)direction=e.getDY();if(direction!=0)scrollRows(direction>0?-1:1);e.consume();}
        else if(e.isLMBDownEvent()&&inside(e)&&e.getX()>=getPosition().getX()+getWidth()-12&&maxFirst()>0){dragging=true;drag(e);e.consume();}
        else if(dragging&&e.isMouseMoveEvent()){drag(e);e.consume();}
    }}
    @Override public void renderBelow(float alpha){}
    @Override public void render(float alpha){if(disposed||maxFirst()==0)return;
        PositionAPI p=getPosition();float x=p.getX()+getWidth()-10,y=p.getY(),h=getHeight();float thumb=Math.max(24,h*visibleRows()/Math.max(1,officers.size()));float top=(h-thumb)*first/(float)maxFirst();
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);try{GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);GL11.glColor4f(.08f,.14f,.16f,alpha);GL11.glRectf(x,y,x+8,y+h);GL11.glColor4f(.3f,.65f,.7f,alpha);GL11.glRectf(x,y+h-top-thumb,x+8,y+h-top);}finally{GL11.glPopAttrib();}
    }
}
