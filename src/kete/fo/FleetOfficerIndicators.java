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
 *  - Fleet tab: small department shapes on each captain portrait, one per assigned officer.
 *  - Refit tab: the same department shapes on each ship entry in the left-hand ship list.
 * Starsector forbids java.lang.reflect in mod code, so every lookup goes through RefitCrewBox.call
 * (LunaLib's ReflectionUtils). Nothing here may import or touch java.lang.reflect.
 */
public class FleetOfficerIndicators implements EveryFrameScript {
 private static final String[] MEMBER_METHODS={"getMember","getShip"};
 private static final String[] PERSON_METHODS={"getPerson","getOfficer","getCaptain"};
 private static final String[] ROOT_METHODS={"getCore","getScreenPanel","getCoreUI"};
 private static final String[] DUMP_METHODS={"getMember","getFleetMember","getShip","getPerson","getOfficer","getCaptain","getPortrait","getCaptainPortrait","getOfficerPortrait","getFleet","getFleetData"};
 private final Map<UIComponentAPI,Attached> attached=new IdentityHashMap<UIComponentAPI,Attached>(),chips=new IdentityHashMap<UIComponentAPI,Attached>();
 private CoreUITabId lastTab;private int scansOnTab,frames;
 private final Set<CoreUITabId> dumped=EnumSet.noneOf(CoreUITabId.class),announced=EnumSet.noneOf(CoreUITabId.class);
 static class Attached {UIPanelAPI parent;CustomPanelAPI panel;String memberId;Attached(UIPanelAPI p,CustomPanelAPI c,String id){parent=p;panel=c;memberId=id;}}
 public FleetOfficerIndicators(){}
 public boolean isDone(){return false;}public boolean runWhilePaused(){return true;}

 /** Department colours of the assigned command crew, up to the board limit. */
 static List<Department> departments(FleetMemberAPI ship){List<Department> result=new ArrayList<Department>();if(ship!=null)for(Plugin.Officer officer:Plugin.assigned(ship.getId()))if(officer.role!=null&&result.size()<Role.BOARD_SLOTS){Department department=Department.of(officer.role);if(!result.contains(department))result.add(department);}return result;}
 public static List<Color> colours(FleetMemberAPI ship){List<Color> result=new ArrayList<Color>();for(Department department:departments(ship))result.add(department.color);return result;}

 /** Command Crew pips, or the distinct AI Subroutine marker for an AI-captained ship. */
 static boolean marked(FleetMemberAPI ship){return !departments(ship).isEmpty()||AiSub.view(ship)!=null||AiCores.automated(ship);}
 /** The ship whose AI core button was clicked on the fleet screen; opened from this script's advance, never from inside the click. */
 static FleetMemberAPI pendingCoreWindow;
 /** The widest root panel found on the last scan: the AI core window is added there so it sits over the whole screen. */
 private UIPanelAPI popupRoot(){
  // The core panel, as on the Refit screen, is the layer the Fleet tab itself lives on; take the first root that covers most of the screen.
  UIPanelAPI best=null;float area=0,screen=Global.getSettings().getScreenWidth()*Global.getSettings().getScreenHeight();
  List<Object> list=roots();
  for(Object o:list)if(o instanceof UIPanelAPI){PositionAPI p=((UIPanelAPI)o).getPosition();if(p==null)continue;float a=p.getWidth()*p.getHeight();if(a>=screen*.6f)return (UIPanelAPI)o;if(a>area){area=a;best=(UIPanelAPI)o;}}
  return best;
 }
 private void clear(){for(Attached a:attached.values())try{a.parent.removeComponent(a.panel);}catch(RuntimeException ignored){}attached.clear();for(Attached a:chips.values())try{a.parent.removeComponent(a.panel);}catch(RuntimeException ignored){}chips.clear();}

 public void advance(float amount){
 try{
  try{step();}catch(Throwable failure){
   // Never let a UI-lookup problem reach the game loop.
   if(announced.add(CoreUITabId.CHARACTER))Global.getLogger(FleetOfficerIndicators.class).warn("Crew markers disabled after an error",failure);
  }
 
 }catch(Throwable lhFail){Safe.fail("FleetOfficerIndicators.advance:39",lhFail);}
}
 private int wait;private List<Object> rootCache;private int rootAge;
 private void step(){
  CoreUITabId tab=Global.getSector().getCampaignUI().getCurrentCoreTab();
  if(!Plugin.fleetReady()||tab!=CoreUITabId.FLEET){clear();lastTab=null;rootCache=null;pendingCoreWindow=null;return;}
  if(pendingCoreWindow!=null){FleetMemberAPI request=pendingCoreWindow;pendingCoreWindow=null;if(!AiCorePopup.isOpen())AiCorePopup.open(popupRoot(),request,new Runnable(){public void run(){}});}
  if(tab!=lastTab){clear();lastTab=tab;scansOnTab=0;rootCache=null;wait=0;}
  // Cheap, every frame: keep existing markers glued to their portraits (the grid scrolls).
  reposition();
  // The campaign is paused while a core tab is open, so "amount" is 0 there; count frames. Full scans are
  // frequent until something is found and then only once a second, because walking the UI tree is expensive.
  if(--wait>0)return;
  wait=attached.isEmpty()?20:60;
  if(rootCache==null||++rootAge>6){rootCache=roots();rootAge=0;}
  List<Object> roots=rootCache;
  Set<UIComponentAPI> seen=Collections.newSetFromMap(new IdentityHashMap<UIComponentAPI,Boolean>());
  Set<Object> visited=Collections.newSetFromMap(new IdentityHashMap<Object,Boolean>());
  int[] matches={0};
  if(announced.add(tab))Global.getLogger(FleetOfficerIndicators.class).info("Crew markers running on "+tab+" tab; UI roots found: "+roots.size());
  if(tab==CoreUITabId.FLEET)for(Object root:roots)scan(root,null,tab,seen,visited,matches);
  Iterator<Map.Entry<UIComponentAPI,Attached>> it=attached.entrySet().iterator();
  while(it.hasNext()){Map.Entry<UIComponentAPI,Attached> e=it.next();if(!seen.contains(e.getKey())){try{e.getValue().parent.removeComponent(e.getValue().panel);}catch(RuntimeException ignored){}it.remove();}}
  Iterator<Map.Entry<UIComponentAPI,Attached>> ci=chips.entrySet().iterator();
  while(ci.hasNext()){Map.Entry<UIComponentAPI,Attached> e=ci.next();if(!seen.contains(e.getKey())){try{e.getValue().parent.removeComponent(e.getValue().panel);}catch(RuntimeException ignored){}ci.remove();}}
  // If nothing was recognised after a few scans, leave a one-off description of the UI in starsector.log.
  if(matches[0]==0&&++scansOnTab==8&&dumped.add(tab))dump(roots,tab);
 }
 private void reposition(){
  for(Map.Entry<UIComponentAPI,Attached> e:chips.entrySet()){
   Attached a=e.getValue();PositionAPI pos=e.getKey().getPosition(),pp=a.parent.getPosition();if(pos==null||pp==null)continue;
   a.panel.getPosition().inTL(pos.getX()-pp.getX()+pos.getWidth()-CoreChip.SIZE-4,pp.getY()+pp.getHeight()-pos.getY()-pos.getHeight()+4);
  }
  for(Map.Entry<UIComponentAPI,Attached> e:attached.entrySet()){
   Attached a=e.getValue();PositionAPI pos=e.getKey().getPosition(),pp=a.parent.getPosition();if(pos==null||pp==null)continue;
   a.panel.getPosition().inTL(pos.getX()-pp.getX(),pp.getY()+pp.getHeight()-pos.getY()-pos.getHeight());
  }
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

 /** Fleet tab: find ship tiles by size, then ask only those for their ship. Tiles are not descended into. */
 private void scan(Object node,UIPanelAPI parent,CoreUITabId tab,Set<UIComponentAPI> seen,Set<Object> visited,int[] matches){
  if(node==null||!visited.add(node)||visited.size()>2500)return;
  if(parent!=null&&node instanceof UIComponentAPI&&isFleetTile((UIComponentAPI)node)&&!node.getClass().getName().endsWith("FleetMemberView")){
   FleetMemberAPI member=memberOf(node);
   if(member!=null){
    if(AiCores.automated(member)){seen.add((UIComponentAPI)node);attachChip(parent,(UIComponentAPI)node,member);}
    if(marked(member)){
     Object[] found=findPortrait((UIPanelAPI)node,0,seen);
     if(found!=null&&attach((UIPanelAPI)found[0],(UIComponentAPI)found[1],member,true,seen))matches[0]++;
    }
    return;
   }
  }
  if(node instanceof UIPanelAPI)for(Object child:RefitCrewBox.children(node))scan(child,(UIPanelAPI)node,tab,seen,visited,matches);
 }
 private boolean looksLikePortrait(UIComponentAPI c){PositionAPI p=c.getPosition();return p!=null&&p.getWidth()>=50&&p.getWidth()<=90&&Math.abs(p.getWidth()-p.getHeight())<=3;}
 private boolean isFleetTile(UIComponentAPI c){PositionAPI p=c.getPosition();return c instanceof UIPanelAPI&&p!=null&&p.getWidth()>=150&&p.getWidth()<=400&&p.getHeight()>=150&&p.getHeight()<=500;}
 /** [0]=parent panel, [1]=component of the first portrait-shaped square found within three levels. */
 private Object[] findPortrait(UIPanelAPI panel,int depth,Set<UIComponentAPI> seen){
  for(Object child:RefitCrewBox.children(panel)){
   if(child instanceof UIComponentAPI&&looksLikePortrait((UIComponentAPI)child))return new Object[]{panel,child};
  }
  if(depth<3)for(Object child:RefitCrewBox.children(panel))if(child instanceof UIPanelAPI){Object[] r=findPortrait((UIPanelAPI)child,depth+1,seen);if(r!=null)return r;}
  return null;
 }

 private static class Entry{UIPanelAPI parent;UIComponentAPI comp;Entry(UIPanelAPI p,UIComponentAPI c){parent=p;comp=c;}}
 private boolean reportedList;
 /** The refit screen's ship list is a tall, narrow panel on the left; its entries are shown in fleet order. */
 private UIPanelAPI findList(List<Object> roots){
  float limit=Global.getSettings().getScreenWidth()*.25f;
  Set<Object> visited=Collections.newSetFromMap(new IdentityHashMap<Object,Boolean>());
  Deque<Object> queue=new ArrayDeque<Object>(roots);
  while(!queue.isEmpty()&&visited.size()<6000){
   Object node=queue.removeFirst();if(!visited.add(node))continue;
   if(node instanceof UIPanelAPI){PositionAPI p=((UIPanelAPI)node).getPosition();
    if(p!=null&&p.getWidth()>=150&&p.getWidth()<=260&&p.getHeight()>=500&&p.getX()<limit)return (UIPanelAPI)node;}
   if(node instanceof UIPanelAPI)for(Object child:RefitCrewBox.children(node))queue.addLast(child);
  }
  return null;
 }
 private void collectEntries(UIPanelAPI list,UIPanelAPI node,int depth,List<Entry> out){
  PositionAPI lp=list.getPosition();
  for(Object child:RefitCrewBox.children(node)){
   if(!(child instanceof UIComponentAPI))continue;
   UIComponentAPI c=(UIComponentAPI)child;PositionAPI p=c.getPosition();if(p==null)continue;
   boolean entry=p.getWidth()>=lp.getWidth()*.7f&&p.getWidth()<=lp.getWidth()+4&&p.getHeight()>=30&&p.getHeight()<=220;
   if(entry)out.add(new Entry(node,c));
   else if(child instanceof UIPanelAPI&&depth<4)collectEntries(list,(UIPanelAPI)child,depth+1,out);
  }
 }
 private void scanRefitList(List<Object> roots,Set<UIComponentAPI> seen,int[] matches){
  UIPanelAPI list=findList(roots);if(list==null)return;
  List<Entry> entries=new ArrayList<Entry>();collectEntries(list,list,0,entries);
  PositionAPI lp=list.getPosition();
  Iterator<Entry> it=entries.iterator();
  while(it.hasNext()){PositionAPI p=it.next().comp.getPosition();if(p.getY()+p.getHeight()<lp.getY()||p.getY()>lp.getY()+lp.getHeight())it.remove();}
  List<FleetMemberAPI> members=Plugin.members();
  Collections.sort(entries,new Comparator<Entry>(){public int compare(Entry a,Entry b){return Float.compare(b.comp.getPosition().getY(),a.comp.getPosition().getY());}});
  if(entries.size()!=members.size()){
   if(!reportedList){reportedList=true;Global.getLogger(FleetOfficerIndicators.class).warn("Refit ship list: found "+entries.size()+" entries for "+members.size()+" ships; markers skipped. List panel: "+list.getClass().getName()+" "+Math.round(lp.getWidth())+"x"+Math.round(lp.getHeight()));}
   return;
  }
  for(int i=0;i<entries.size();i++)if(marked(members.get(i))&&attach(entries.get(i).parent,entries.get(i).comp,members.get(i),false,seen))matches[0]++;
 }

 /** Refit tab (older approach): a ship in the left-hand list is a smallish member-bearing component in the left part of the screen. */
 private boolean isShipListEntry(UIComponentAPI c){
  PositionAPI p=c.getPosition();if(p==null)return false;
  float w=p.getWidth(),h=p.getHeight();
  if(w<28||h<28||w>260||h>260)return false;
  float screenW=Global.getSettings().getScreenWidth();
  return p.getX()+w*.5f<screenW*.3f;
 }

 /** Puts (or moves) the core chip in the top-right corner of the ship tile. */
 private void attachChip(UIPanelAPI parent,UIComponentAPI tile,FleetMemberAPI member){
  PositionAPI pos=tile.getPosition(),pp=parent.getPosition();if(pos==null||pp==null)return;
  float x=pos.getX()-pp.getX()+pos.getWidth()-CoreChip.SIZE-4,y=pp.getY()+pp.getHeight()-pos.getY()-pos.getHeight()+4;
  Attached old=chips.get(tile);
  if(old!=null&&(!member.getId().equals(old.memberId)||old.parent!=parent)){try{old.parent.removeComponent(old.panel);}catch(RuntimeException ignored){}chips.remove(tile);old=null;}
  if(old!=null){old.panel.getPosition().inTL(x,y);return;}
  CustomPanelAPI panel=Global.getSettings().createCustom(CoreChip.SIZE,CoreChip.SIZE,new CoreChip(new Runnable(){public void run(){pendingCoreWindow=member;}}));
  parent.addComponent(panel).inTL(x,y);parent.bringComponentToTop(panel);
  chips.put(tile,new Attached(parent,panel,member.getId()));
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
  if(tab==CoreUITabId.REFIT){
   UIPanelAPI list=findList(roots);
   if(list==null)out.append("  Refit ship list panel: not found\n");
   else{out.append("  Refit ship list panel: ").append(list.getClass().getName()).append(" ").append(Math.round(list.getPosition().getWidth())).append('x').append(Math.round(list.getPosition().getHeight())).append('\n');
    Deque<Object[]> q2=new ArrayDeque<Object[]>();q2.add(new Object[]{list,0});int n=0;
    while(!q2.isEmpty()&&n<120){Object[] it2=q2.removeFirst();Object node=it2[0];int d=(Integer)it2[1];
     if(d>0){StringBuilder has=new StringBuilder();for(String m:DUMP_METHODS)if(RefitCrewBox.hasMethod(node,m))has.append(has.length()==0?"":",").append(m);PositionAPI p=node instanceof UIComponentAPI?((UIComponentAPI)node).getPosition():null;
      out.append("    L");for(int i=0;i<d;i++)out.append('.');out.append(node.getClass().getName());if(p!=null)out.append(' ').append(Math.round(p.getWidth())).append('x').append(Math.round(p.getHeight())).append(" @").append(Math.round(p.getX())).append(',').append(Math.round(p.getY()));if(has.length()>0)out.append(" has[").append(has).append(']');out.append('\n');n++;}
     if(node instanceof UIPanelAPI&&d<5)for(Object child:RefitCrewBox.children(node))q2.addLast(new Object[]{child,d+1});}
   }
  }
  Global.getLogger(FleetOfficerIndicators.class).warn(out.toString());
 }

 /** The AI core chip: a small button in the top-right corner of an automated ship's tile (the ship sprite), not on the captain slot. */
 static final class CoreChip implements CustomUIPanelPlugin{
  static final float SIZE=22f;
  final Runnable click;PositionAPI position;boolean hover;
  CoreChip(Runnable click){this.click=click;}
  public void positionChanged(PositionAPI p){position=p;}public void advance(float a){}public void renderBelow(float a){}public void buttonPressed(Object id){}
  private boolean over(com.fs.starfarer.api.input.InputEventAPI e){return position!=null&&e.getX()>=position.getX()&&e.getX()<=position.getX()+position.getWidth()&&e.getY()>=position.getY()&&e.getY()<=position.getY()+position.getHeight();}
  public void processInput(List<com.fs.starfarer.api.input.InputEventAPI> events){
   if(position==null||AiCorePopup.isOpen())return;
   for(com.fs.starfarer.api.input.InputEventAPI e:events){
    if(e.isConsumed())continue;
    if(e.isMouseMoveEvent())hover=over(e);
    else if(e.isLMBDownEvent()&&over(e)){click.run();e.consume();return;}
   }
  }
  /** A small core: a square with pins and a centre, brighter under the mouse. */
  public void render(float alpha){
   if(position==null)return;
   float x=position.getX(),y=position.getY(),S=SIZE,pin=3f,inset=6f,a=hover?1f:.8f;
   GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
   try{
    GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);
    GL11.glColor4f(.02f,.04f,.05f,.92f*alpha);GL11.glRectf(x,y,x+S,y+S);
    GL11.glColor4f(.35f,.85f,.95f,a*alpha);GL11.glLineWidth(1.5f);
    GL11.glBegin(GL11.GL_LINE_LOOP);GL11.glVertex2f(x,y);GL11.glVertex2f(x+S,y);GL11.glVertex2f(x+S,y+S);GL11.glVertex2f(x,y+S);GL11.glEnd();
    GL11.glBegin(GL11.GL_LINE_LOOP);GL11.glVertex2f(x+inset,y+inset);GL11.glVertex2f(x+S-inset,y+inset);GL11.glVertex2f(x+S-inset,y+S-inset);GL11.glVertex2f(x+inset,y+S-inset);GL11.glEnd();
    GL11.glBegin(GL11.GL_LINES);
    for(float t:new float[]{S/3f,S*2f/3f}){
     GL11.glVertex2f(x+t,y);GL11.glVertex2f(x+t,y+pin);GL11.glVertex2f(x+t,y+S);GL11.glVertex2f(x+t,y+S-pin);
     GL11.glVertex2f(x,y+t);GL11.glVertex2f(x+pin,y+t);GL11.glVertex2f(x+S,y+t);GL11.glVertex2f(x+S-pin,y+t);
    }
    GL11.glEnd();
   }finally{GL11.glPopAttrib();}
  }
 }
 static class Badges implements CustomUIPanelPlugin {
  final FleetMemberAPI ship;PositionAPI position;List<Department> cached=new ArrayList<Department>();int tick=0;AiSub.View aiView;boolean attuned;Badges(FleetMemberAPI ship){this.ship=ship;}
  public void positionChanged(PositionAPI p){position=p;}public void advance(float a){}public void renderBelow(float a){}public void buttonPressed(Object id){}public void processInput(List<com.fs.starfarer.api.input.InputEventAPI> events){}
  /** Specialisation silhouettes per developed subroutine plus empty slots; dim grey when the set is preserved but inactive. */
  void renderAi(float alpha){
   float radius=Math.max(3f,Math.min(5f,position.getWidth()*.07f)),spacing=radius*2.6f;
   float x=position.getX()+position.getWidth()-4-radius-(AiSub.MAX_SUBS-1)*spacing,y=position.getY()+4+radius;
   if(attuned){
    x-=spacing;
    float cx=x+AiSub.MAX_SUBS*spacing;
    GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
    try{
     GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);
     GL11.glColor4f(1f,.8f,.3f,alpha);GL11.glLineWidth(2f);
     GL11.glBegin(GL11.GL_LINE_LOOP);
     GL11.glVertex2f(cx-radius,y);GL11.glVertex2f(cx,y+radius);GL11.glVertex2f(cx+radius,y);GL11.glVertex2f(cx,y-radius);GL11.glEnd();
    }finally{GL11.glPopAttrib();}
   }
   AiIcons.row(aiView.specs,AiSub.MAX_SUBS,x,y,radius,spacing,aiView.active?AiIcons.ACTIVE:AiIcons.INACTIVE,aiView.active?alpha:alpha*.7f);
  }
  public void render(float alpha){
   if(position==null)return;if(tick++%30==0){cached=departments(ship);aiView=AiSub.view(ship);attuned=aiView!=null && HullAffinity.active(ship);}List<Department> departments=cached;if(departments.isEmpty()){if(aiView!=null)renderAi(alpha);return;}
   float size=Math.max(5,Math.min(9,Math.min(position.getWidth()*.14f,(position.getWidth()-4)/departments.size()-2)));
   GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
   try{
    GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);
    for(int i=0;i<departments.size();i++){
     float x=position.getX()+position.getWidth()-2-(departments.size()-i)*(size+2),y=position.getY()+2;
     float[] shape=CombatCrewPips.shape(departments.get(i));float cx=x+size/2,cy=y+size/2;
     GL11.glLineWidth(3f);GL11.glColor4f(0,0,0,alpha);CombatCrewPips.outline(shape,cx,cy,size/2);
     Color c=departments.get(i).color;GL11.glLineWidth(1.25f);GL11.glColor4f(c.getRed()/255f,c.getGreen()/255f,c.getBlue()/255f,alpha);CombatCrewPips.outline(shape,cx,cy,size/2);
    }
   }finally{GL11.glPopAttrib();}
  }
 }
}

