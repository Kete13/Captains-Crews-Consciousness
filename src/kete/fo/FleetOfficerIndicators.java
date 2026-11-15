package kete.fo;
import java.awt.Color;
import java.util.*;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.ui.*;
import lunalib.backend.ui.refit.RefitButtonAdder;
import org.lwjgl.opengl.GL11;

/**
 * Transient bridge-crew markers, attached only while the Fleet or Refit tab is open.
 *  - Fleet tab: small coloured squares on each captain portrait, one per assigned officer.
 *  - Refit tab: the same squares on each ship entry in the left-hand ship list.
 * Starsector forbids java.lang.reflect in mod code, so every lookup goes through RefitCrewBox.call
 * (LunaLib's ReflectionUtils). Nothing here may import or touch java.lang.reflect.
 */
public class FleetOfficerIndicators implements EveryFrameScript {
 private static final String[] MEMBER_METHODS={"getMember","getFleetMember","getShip"};
 private static final String[] PERSON_METHODS={"getPerson","getOfficer","getCaptain"};
 private static final String[] ROOT_METHODS={"getCore","getScreenPanel","getCoreUI"};
 private static final String[] DUMP_METHODS={"getMember","getFleetMember","getShip","getPerson","getOfficer","getCaptain","getPortrait","getCaptainPortrait","getOfficerPortrait","getFleet","getFleetData"};
 private final Map<UIComponentAPI,Attached> attached=new IdentityHashMap<UIComponentAPI,Attached>();
 private CoreUITabId lastTab;private int scansOnTab,frames;
 private final Set<CoreUITabId> dumped=EnumSet.noneOf(CoreUITabId.class),announced=EnumSet.noneOf(CoreUITabId.class);
 static class Attached {UIPanelAPI parent;CustomPanelAPI panel;String memberId;Attached(UIPanelAPI p,CustomPanelAPI c,String id){parent=p;panel=c;memberId=id;}}
 public FleetOfficerIndicators(){Global.getLogger(FleetOfficerIndicators.class).info("Crew markers script created (0.18.5)");}
 public boolean isDone(){return false;}public boolean runWhilePaused(){return true;}

 /** Colours of the assigned bridge officers, in a fixed order, at most three. */
 public static List<Color> colours(FleetMemberAPI ship){List<Color> result=new ArrayList<Color>();if(ship!=null)for(Plugin.Officer officer:Plugin.assigned(ship.getId()))if(officer.role!=null&&result.size()<3)result.add(Department.of(officer.role).color);return result;}

 private void clear(){for(Attached a:attached.values())try{a.parent.removeComponent(a.panel);}catch(RuntimeException ignored){}attached.clear();}

 public void advance(float amount){
  try{step();}catch(Throwable failure){
   // Never let a UI-lookup problem reach the game loop.
   if(announced.add(CoreUITabId.CHARACTER))Global.getLogger(FleetOfficerIndicators.class).warn("Crew markers disabled after an error",failure);
  }
 }
 private void step(){
  CoreUITabId tab=Global.getSector().getCampaignUI().getCurrentCoreTab();
  if(!Plugin.fleetReady()||(tab!=CoreUITabId.FLEET&&tab!=CoreUITabId.REFIT)){clear();lastTab=null;return;}
  if(tab!=lastTab){clear();lastTab=tab;scansOnTab=0;}
  // The campaign is paused while a core tab is open, so "amount" is 0 there. Count frames instead.
  if(frames++%15!=0)return;
  List<Object> roots=roots();
  Set<UIComponentAPI> seen=Collections.newSetFromMap(new IdentityHashMap<UIComponentAPI,Boolean>());
  Set<Object> visited=Collections.newSetFromMap(new IdentityHashMap<Object,Boolean>());
  int[] matches={0};
  if(announced.add(tab))Global.getLogger(FleetOfficerIndicators.class).info("Crew markers running on "+tab+" tab; UI roots found: "+roots.size());
  for(Object root:roots)scan(root,null,null,tab,seen,visited,matches);
  Iterator<Map.Entry<UIComponentAPI,Attached>> it=attached.entrySet().iterator();
  while(it.hasNext()){Map.Entry<UIComponentAPI,Attached> e=it.next();if(!seen.contains(e.getKey())){try{e.getValue().parent.removeComponent(e.getValue().panel);}catch(RuntimeException ignored){}it.remove();}}
  // If nothing was recognised after a few scans, leave a one-off description of the UI in starsector.log.
  if(matches[0]==0&&++scansOnTab==8&&dumped.add(tab))dump(roots,tab);
 }

 /** Every UI root the Fleet/Refit tabs might hang from. */
 private List<Object> roots(){
  List<Object> out=new ArrayList<Object>();
  CampaignUIAPI ui=Global.getSector().getCampaignUI();
  for(String name:ROOT_METHODS){Object v=RefitCrewBox.call(ui,name);if(v instanceof UIPanelAPI)addRoot(out,v);}
  InteractionDialogAPI d=ui.getCurrentInteractionDialog();
  if(d!=null){Object core=RefitCrewBox.call(d,"getCoreUI");if(core instanceof UIPanelAPI)addRoot(out,core);}
  try{
   Class<?> driver=Class.forName("com.fs.state.AppDriver");
   Object instance=RefitCrewBox.call(driver,"getInstance");
   Object state=RefitCrewBox.call(instance,"getCurrentState");
   if(state!=null)for(String name:ROOT_METHODS){Object v=RefitCrewBox.call(state,name);if(v instanceof UIPanelAPI)addRoot(out,v);}
  }catch(Throwable notAvailable){}
  for(EveryFrameScript script:Global.getSector().getTransientScripts())if(script instanceof RefitButtonAdder){Object panel=((RefitButtonAdder)script).getCorePanel();if(panel instanceof UIPanelAPI)addRoot(out,panel);break;}
  return out;
 }
 private static void addRoot(List<Object> out,Object o){for(Object e:out)if(e==o)return;out.add(o);}

 private FleetMemberAPI memberOf(Object node){for(String name:MEMBER_METHODS){Object v=RefitCrewBox.call(node,name);if(v instanceof FleetMemberAPI)return (FleetMemberAPI)v;}return null;}
 private PersonAPI personOf(Object node){for(String name:PERSON_METHODS){Object v=RefitCrewBox.call(node,name);if(v instanceof PersonAPI)return (PersonAPI)v;}return null;}

 private void scan(Object node,UIPanelAPI parent,FleetMemberAPI inherited,CoreUITabId tab,Set<UIComponentAPI> seen,Set<Object> visited,int[] matches){
  if(node==null||!visited.add(node)||visited.size()>6000)return;
  FleetMemberAPI own=memberOf(node);FleetMemberAPI member=own!=null?own:inherited;
  if(member!=null&&parent!=null&&node instanceof UIComponentAPI){
   UIComponentAPI component=(UIComponentAPI)node;
   if(tab==CoreUITabId.FLEET){
    PersonAPI person=personOf(node);PersonAPI captain=member.getCaptain();
    if(person!=null&&captain!=null&&person.getId()!=null&&person.getId().equals(captain.getId())&&attach(parent,component,member,true,seen))matches[0]++;
   }else if(own!=null&&isShipListEntry(component)){
    if(attach(parent,component,member,false,seen)){matches[0]++;return;} // the entry is marked; its children need no marks
   }
  }
  // Fleet tab fallback: a ship tile whose portrait component is not identifiable by name. Its captain portrait is the
  // one roughly 70-120px square child (the other squares in a tile are small status and ability icons).
  if(tab==CoreUITabId.FLEET&&own!=null&&node instanceof UIPanelAPI&&member.getCaptain()!=null&&!member.getCaptain().isDefault()){
   UIPanelAPI panel=(UIPanelAPI)node;
   for(Object child:RefitCrewBox.children(panel))if(child instanceof UIComponentAPI&&looksLikePortrait((UIComponentAPI)child)&&!seen.contains(child)){if(attach(panel,(UIComponentAPI)child,member,true,seen)){matches[0]++;break;}}
  }
  if(node instanceof UIPanelAPI)for(Object child:RefitCrewBox.children(node))scan(child,(UIPanelAPI)node,member,tab,seen,visited,matches);
 }
 private boolean looksLikePortrait(UIComponentAPI c){PositionAPI p=c.getPosition();return p!=null&&p.getWidth()>=70&&p.getWidth()<=120&&Math.abs(p.getWidth()-p.getHeight())<=3;}

 /** Refit tab: a ship in the left-hand list is a smallish member-bearing component in the left part of the screen. */
 private boolean isShipListEntry(UIComponentAPI c){
  PositionAPI p=c.getPosition();if(p==null)return false;
  float w=p.getWidth(),h=p.getHeight();
  if(w<28||h<28||w>260||h>260)return false;
  float screenW=Global.getSettings().getScreenWidth();
  return p.getX()+w*.5f<screenW*.3f;
 }

 private boolean attach(UIPanelAPI parent,UIComponentAPI target,FleetMemberAPI member,boolean square,Set<UIComponentAPI> seen){
  PositionAPI pos=target.getPosition();
  if(pos==null||pos.getWidth()<24||pos.getHeight()<24)return false;
  if(square&&Math.abs(pos.getWidth()-pos.getHeight())>3)return false;
  seen.add(target);
  float x=pos.getX()-parent.getPosition().getX(),y=parent.getPosition().getY()+parent.getPosition().getHeight()-pos.getY()-pos.getHeight();
  Attached old=attached.get(target);
  if(old!=null&&(!member.getId().equals(old.memberId)||old.parent!=parent)){try{old.parent.removeComponent(old.panel);}catch(RuntimeException ignored){}attached.remove(target);old=null;}
  if(old!=null){old.panel.getPosition().inTL(x,y);return true;}
  CustomPanelAPI panel=Global.getSettings().createCustom(pos.getWidth(),pos.getHeight(),new Badges(member));
  parent.addComponent(panel).inTL(x,y);
  attached.put(target,new Attached(parent,panel,member.getId()));
  return true;
 }

 private void dump(List<Object> roots,CoreUITabId tab){
  StringBuilder out=new StringBuilder("Notable Crews UI dump for tab "+tab+" (nothing recognised). Please send this part of the log.\n");
  if(roots.isEmpty())out.append("  No UI root could be found at all.\n");else for(Object r:roots)out.append("  root: ").append(r.getClass().getName()).append('\n');
  Set<Object> visited=Collections.newSetFromMap(new IdentityHashMap<Object,Boolean>());
  Deque<Object[]> queue=new ArrayDeque<Object[]>();for(Object r:roots)queue.add(new Object[]{r,0});
  int lines=0;
  while(!queue.isEmpty()&&lines<260){
   Object[] item=queue.removeFirst();Object node=item[0];int depth=(Integer)item[1];if(!visited.add(node))continue;
   StringBuilder has=new StringBuilder();for(String m:DUMP_METHODS)if(RefitCrewBox.hasMethod(node,m))has.append(has.length()==0?"":",").append(m);
   String size="";if(node instanceof UIComponentAPI){PositionAPI p=((UIComponentAPI)node).getPosition();if(p!=null)size=" "+Math.round(p.getWidth())+"x"+Math.round(p.getHeight())+" @"+Math.round(p.getX())+","+Math.round(p.getY());}
   if(has.length()>0||depth<=3){out.append("  ");for(int i=0;i<depth;i++)out.append('.');out.append(node.getClass().getName()).append(size);if(has.length()>0)out.append(" has[").append(has).append(']');out.append('\n');lines++;}
   if(node instanceof UIPanelAPI)for(Object child:RefitCrewBox.children(node))queue.addLast(new Object[]{child,depth+1});
  }
  Global.getLogger(FleetOfficerIndicators.class).warn(out.toString());
 }

 static class Badges implements CustomUIPanelPlugin {
  final FleetMemberAPI ship;PositionAPI position;Badges(FleetMemberAPI ship){this.ship=ship;}
  public void positionChanged(PositionAPI p){position=p;}public void advance(float a){}public void renderBelow(float a){}public void processInput(List<com.fs.starfarer.api.input.InputEventAPI> events){}public void buttonPressed(Object id){}
  public void render(float alpha){
   if(position==null)return;List<Color> colours=colours(ship);if(colours.isEmpty())return;
   float size=Math.max(5,Math.min(9,position.getWidth()*.14f));
   GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
   try{
    GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);
    for(int i=0;i<colours.size();i++){
     float x=position.getX()+position.getWidth()-2-(colours.size()-i)*(size+2),y=position.getY()+2;
     GL11.glColor4f(0,0,0,alpha);GL11.glRectf(x-1,y-1,x+size+1,y+size+1);
     Color c=colours.get(i);GL11.glColor4f(c.getRed()/255f,c.getGreen()/255f,c.getBlue()/255f,alpha);GL11.glRectf(x,y,x+size,y+size);
    }
   }finally{GL11.glPopAttrib();}
  }
 }
}
