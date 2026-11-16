package kete.fo;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CustomUIPanelPlugin;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.input.InputEventAPI;
import org.lwjgl.opengl.GL11;
import java.util.List;
/** Department border around an ordinary game portrait image. */
public class DepartmentPortrait implements CustomUIPanelPlugin {
 private Role role;private boolean aligned;private com.fs.starfarer.api.graphics.SpriteAPI sprite;
 private PositionAPI position;private UIComponentAPI portrait;private final java.awt.Color color;
 public DepartmentPortrait(Role role){this.role=role;color=Department.of(role).color;}
 public static CustomPanelAPI create(Plugin.Officer o,float size){DepartmentPortrait border=new DepartmentPortrait(o.role);CustomPanelAPI panel=Global.getSettings().createCustom(size+4,size+4,border);TooltipMakerAPI image=panel.createUIElement(size,size,false);image.addImage(o.person.getPortraitSprite(),size,size,0);panel.addUIElement(image).inTL(2,2);border.portrait=image.getPrev();return panel;}
 /** Board slots use one exact outer square: no tooltip-image padding or nested border offset. */
 public static CustomPanelAPI createAligned(Plugin.Officer o,float outer){DepartmentPortrait border=new DepartmentPortrait(o.role);border.aligned=true;border.sprite=Global.getSettings().getSprite(o.person.getPortraitSprite());return Global.getSettings().createCustom(outer,outer,border);}
 PositionAPI imagePosition(){return portrait==null?position:portrait.getPosition();}
 public void positionChanged(PositionAPI p){position=p;}public void advance(float a){}public void renderBelow(float alpha){if(!aligned||position==null||sprite==null)return;float w=sprite.getWidth(),h=sprite.getHeight(),a=sprite.getAlphaMult();try{sprite.setSize(Math.max(1,position.getWidth()-4),Math.max(1,position.getHeight()-4));sprite.setAlphaMult(alpha);sprite.renderAtCenter(position.getX()+position.getWidth()/2,position.getY()+position.getHeight()/2);}finally{sprite.setSize(w,h);sprite.setAlphaMult(a);}}public void render(float alpha){if(position==null)return;PositionAPI bounds=imagePosition();float x=bounds.getX()-(aligned?0:2),y=bounds.getY()-(aligned?0:2),w=bounds.getWidth()+(aligned?0:4),h=bounds.getHeight()+(aligned?0:4);GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);try{GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glColor4f(color.getRed()/255f,color.getGreen()/255f,color.getBlue()/255f,alpha);GL11.glLineWidth(4);GL11.glBegin(GL11.GL_LINE_LOOP);GL11.glVertex2f(x+1,y+1);GL11.glVertex2f(x+w-1,y+1);GL11.glVertex2f(x+w-1,y+h-1);GL11.glVertex2f(x+1,y+h-1);GL11.glEnd();}finally{GL11.glPopAttrib();}if(aligned){float badge=Math.max(10,Math.min(16,w*.38f));Icons.draw(Icons.role(role),x+w-badge/2-2,y+badge/2+2,badge,color,alpha);}}
 public void processInput(List<InputEventAPI> e){}public void buttonPressed(Object id){}
}
