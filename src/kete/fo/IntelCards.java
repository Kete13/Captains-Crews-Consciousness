package kete.fo;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CustomUIPanelPlugin;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.ui.*;
import java.util.*;
import org.lwjgl.opengl.GL11;
import java.util.function.Consumer;
/** Width-aware Intel roster rows and direct-click ship tiles. */
public final class IntelCards {
 private IntelCards(){}
 public static String captain(FleetMemberAPI member){return member==null||member.getCaptain()==null||member.getCaptain().isDefault()?"No captain":member.getCaptain().getNameString();}
 static class Click implements CustomUIPanelPlugin {
  private PositionAPI position;private final Runnable action;CustomPanelAPI visual;final boolean border;boolean hovered;
  Click(Runnable action){this(action,false);}Click(Runnable action,boolean border){this.action=action;this.border=border;}
  public void positionChanged(PositionAPI p){position=p;}public void advance(float a){
 try{if(org.lwjgl.input.Mouse.isCreated()){float scale=Math.max(.01f,Global.getSettings().getScreenScaleMult());hovered=inside(org.lwjgl.input.Mouse.getX()/scale,org.lwjgl.input.Mouse.getY()/scale);}
 }catch(Throwable lhFail){Safe.fail("IntelCards.advance:17",lhFail);}
}public void renderBelow(float a){}public void buttonPressed(Object id){}
  PositionAPI bounds(){return visual!=null&&visual.getPlugin() instanceof DepartmentPortrait?((DepartmentPortrait)visual.getPlugin()).imagePosition():position;}
  boolean inside(float x,float y){PositionAPI p=bounds();return p!=null&&x>=p.getX()&&x<=p.getX()+p.getWidth()&&y>=p.getY()&&y<=p.getY()+p.getHeight();}
  public void render(float alpha){if(position==null||(!border&&!hovered))return;PositionAPI p=bounds();if(p==null)return;float x=p.getX(),y=p.getY(),w=p.getWidth(),h=p.getHeight();if(visual!=null){x-=2;y-=2;w+=4;h+=4;}GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);try{GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);if(hovered){GL11.glColor4f(.35f,.85f,.75f,.16f*alpha);GL11.glRectf(x,y,x+w,y+h);}GL11.glColor4f(hovered?.85f:.25f,hovered?1:action==null?.35f:.65f,hovered?.9f:action==null?.4f:.7f,alpha);GL11.glLineWidth(hovered?3:1);GL11.glBegin(GL11.GL_LINE_LOOP);GL11.glVertex2f(x+1,y+1);GL11.glVertex2f(x+w-1,y+1);GL11.glVertex2f(x+w-1,y+h-1);GL11.glVertex2f(x+1,y+h-1);GL11.glEnd();}finally{GL11.glPopAttrib();}}
  public void processInput(List<InputEventAPI> events){if(position==null)return;for(InputEventAPI event:events){if(event.isMouseEvent()||event.isMouseMoveEvent()||event.isLMBDownEvent())hovered=inside(event.getX(),event.getY());if(action!=null&&event.isLMBDownEvent()&&inside(event.getX(),event.getY())){event.consume();action.run();break;}}}
 }
 public static void roster(TooltipMakerAPI parent,Plugin.Officer officer,float width,Runnable manage){
  float split=Math.max(240,width*.53f);CustomPanelAPI row=Global.getSettings().createCustom(width,126,null);Click portraitClick=new Click(manage);CustomPanelAPI face=Global.getSettings().createCustom(64,64,portraitClick);CustomPanelAPI portrait=DepartmentPortrait.create(officer,58);portraitClick.visual=portrait;face.addComponent(portrait).inTL(0,0);row.addComponent(face).inTL(0,4);
  TooltipMakerAPI left=row.createUIElement(split-76,0,false);left.setParaFontVictor14();OfficerRow.text(left,officer.person.getNameString(),0);OfficerRow.text(left,officer.role.title+" | "+Progression.rank(officer),2);OfficerRow.bonus(left,"Ship: ",Progression.shortBonus(officer),3);OfficerRow.bonus(left,"Fleet: ",FleetSupport.shortBonus(officer),2);OfficerRow.traits(left,officer,3,false);row.addUIElement(left).inTL(74,0);
  TooltipMakerAPI right=row.createUIElement(Math.max(180,width-split-8),0,false);right.setParaFontVictor14();OfficerRow.text(right,Affinity.backgroundLine(officer),0);FleetMemberAPI member=Plugin.member(officer.ship);OfficerRow.text(right,member==null?"Ship: In reserve":"Ship: "+member.getShipName(),3);OfficerRow.text(right,"Captain: "+captain(member),2);if(!Affinity.trainingLine(officer).isEmpty())OfficerRow.text(right,Affinity.trainingLine(officer),3);if(!Affinity.conditionLine(officer).isEmpty())OfficerRow.text(right,Affinity.conditionLine(officer),2);row.addUIElement(right).inTL(split,0);row.getPosition().setSize(width,Math.max(82,Math.max(left.getHeightSoFar(),right.getHeightSoFar())+8));parent.addCustom(row,6);
 }
 public static int columns(float width){return Math.max(1,Math.min(4,(int)(width/220)));}
 public static void ships(TooltipMakerAPI parent,Plugin.Officer officer,float width,Consumer<String> choose){
  List<FleetMemberAPI> ships=new ArrayList<FleetMemberAPI>();for(FleetMemberAPI ship:Plugin.members())if(!ship.isFighterWing())ships.add(ship);int columns=columns(width);float tileWidth=(width-(columns-1)*10)/columns;int rows=(ships.size()+columns-1)/columns;float gridHeight=Math.max(1,rows)*460;CustomPanelAPI grid=Global.getSettings().createCustom(width,gridHeight,null);
  for(int i=0;i<ships.size();i++){FleetMemberAPI ship=ships.get(i);String error=Plugin.validateAssignment(officer,ship);CustomPanelAPI tile=Global.getSettings().createCustom(tileWidth,450,new Click(error==null?()->choose.accept("ship:"+ship.getId()):null,true));
   TooltipMakerAPI picture=tile.createUIElement(84,76,false);String path=ship.getHullSpec().getSpriteName();if(path!=null){com.fs.starfarer.api.graphics.SpriteAPI sprite=Global.getSettings().getSprite(path);float sw=sprite==null?64:sprite.getWidth(),sh=sprite==null?64:sprite.getHeight();float scale=64/Math.max(1,Math.max(sw,sh));picture.addImage(path,sw*scale,sh*scale,0);}tile.addUIElement(picture).inTL(8,8);
   List<Plugin.Officer> assigned=Plugin.assigned(ship.getId());if(ship.getCaptain()!=null&&!ship.getCaptain().isDefault()){TooltipMakerAPI captainPortrait=tile.createUIElement(60,60,false);captainPortrait.addImage(ship.getCaptain().getPortraitSprite(),56,56,0);tile.addUIElement(captainPortrait).inTL(tileWidth-74,8);}if(!assigned.isEmpty()){for(int j=0;j<assigned.size();j++)tile.addComponent(DepartmentPortrait.create(assigned.get(j),30)).inTL(8+j*36,80);}
   TooltipMakerAPI text=tile.createUIElement(tileWidth-16,320,false);text.setParaFontVictor14();OfficerRow.text(text,ship.getShipName(),0);OfficerRow.text(text,"Captain: "+captain(ship),2);OfficerRow.text(text,"Officers: "+assigned.size()+" / 3",2);for(Plugin.Officer serving:assigned){OfficerRow.text(text,serving.person.getNameString()+" - "+serving.role.title,2);OfficerRow.traits(text,serving,2,true);}OfficerRow.text(text,error==null?"Click card to assign":error.length()>48?error.substring(0,45)+"...":error,3);tile.addUIElement(text).inTL(8,120);grid.addComponent(tile).inTL((i%columns)*(tileWidth+10),(i/columns)*460);}
  float top=parent.getHeightSoFar()+6;parent.addCustom(grid,6).getPosition().inTL(0,top);parent.setHeightSoFar(top+gridHeight);
 }
}
