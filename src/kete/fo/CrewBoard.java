package kete.fo;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CustomUIPanelPlugin;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.ui.Alignment;
import com.fs.starfarer.api.util.Misc;
import org.lwjgl.opengl.GL11;
import java.awt.Color;
import java.util.*;

/** Intel page: one row per ship with a slot for each department, plus a pool of unassigned officers. */
public class CrewBoard extends BaseIntelPlugin {
 private boolean missionMap;private BaseIntelPlugin mapMission;
 private int generation;private transient int viewGeneration;private int activeTab;private CrewRosterView.State rosterState;private transient CrewRosterView rosterView;
 CrewRosterView.State rosterState(){if(rosterState==null)rosterState=new CrewRosterView.State();return rosterState;}
 public void openRecruitment(){missionMap=false;mapMission=null;activeTab=2;CrewRosterView.State state=rosterState();state.recruitment=true;state.selectedReport=null;state.portraits=state.fleetHistory=state.reference=false;state.recruitmentScroll=0;}
 public void openRoster(){missionMap=false;activeTab=1;rosterState().recruitment=false;}
 public void openReport(BaseIntelPlugin report){missionMap=false;mapMission=report;activeTab=2;CrewRosterView.State state=rosterState();state.recruitment=true;state.fleetHistory=state.reference=state.portraits=false;state.recruitmentScroll=0;state.selectedReport=null;for(Map.Entry<String,BaseIntelPlugin> entry:CrewIntelView.records().entrySet())if(entry.getValue()==report){state.selectedReport=entry.getKey();break;}}
 public void openOfficer(String id){missionMap=false;activeTab=1;rosterState().selected=id;rosterState().detail=0;rosterState().fleetHistory=rosterState().recruitment=rosterState().reference=false;}
 private transient TooltipMakerAPI shipList,officerList;private transient boolean scrollCaptured;
 private float shipScroll,officerScroll;
 private void rememberScroll(){scrollCaptured=true;if(shipList!=null&&shipList.getExternalScroller()!=null)shipScroll=shipList.getExternalScroller().getYOffset();if(officerList!=null&&officerList.getExternalScroller()!=null)officerScroll=officerList.getExternalScroller().getYOffset();}
 private void restoreScroll(){if(shipList!=null&&shipList.getExternalScroller()!=null)shipList.getExternalScroller().setYOffset(shipScroll);if(officerList!=null&&officerList.getExternalScroller()!=null)officerList.getExternalScroller().setYOffset(officerScroll);}

 private String message="",selectedOfficer,pickShip,summaryShip;private Department pickDept;
 private String aiShip;private int aiMode;private boolean aiConfirm;private transient List<AiPersonality.Candidate> aiCandidates;private boolean expandedSummaries;private boolean freeOnly;private int sizeFilter;private boolean sortBySize=true;
 private static final String[] SIZES={"All sizes","Frigates","Destroyers","Cruisers","Capitals"};

 public String getName(){return "Command Crew"+(Plugin.state()!=null&&!Plugin.state().promotions.isEmpty()?" ["+Plugin.state().promotions.size()+" recommendations]":"");}
 public String getIcon(){return Global.getSettings().getSkillSpec("helmsmanship").getSpriteName();}
 public boolean hasLargeDescription(){return !missionMap;}
 public com.fs.starfarer.api.campaign.SectorEntityToken getMapLocation(SectorMapAPI map){BaseIntelPlugin card=selectedMapMission();com.fs.starfarer.api.campaign.SectorEntityToken selected=CrewMissionMap.location(card);if(card!=null||rosterState().selectedReport!=null)return CrewMissionMap.sector(selected);List<com.fs.starfarer.api.campaign.SectorEntityToken> targets=CrewMissionMap.objectives();return targets.isEmpty()?null:CrewMissionMap.sector(targets.get(0));}
 BaseIntelPlugin selectedMapMission(){if(missionMap)return mapMission;String key=rosterState().selectedReport;return key==null?null:CrewIntelView.records().get(key);}
 public List<com.fs.starfarer.api.campaign.comm.IntelInfoPlugin.ArrowData> getArrowData(SectorMapAPI map){return CrewMissionMap.routes();}
 public void locateMission(BaseIntelPlugin card,IntelUIAPI ui){com.fs.starfarer.api.campaign.SectorEntityToken target=CrewMissionMap.location(card);if(ui==null||target==null)return;if(rosterView!=null)rosterView.suspend();generation++;missionMap=true;mapMission=card;ui.recreateIntelUI();ui.selectItem(this);ui.showOnMap(CrewMissionMap.sector(target));}

 public boolean isHidden(){return false;}
 public Set<String> getIntelTags(SectorMapAPI map){Set<String> tags=super.getIntelTags(map);tags.add(FleetCommandIntel.SECTION);if(!CrewMissionMap.objectives().isEmpty())tags.add("Missions");return tags;}
 public void createSmallDescription(TooltipMakerAPI t,float w,float h){
  if(missionMap){final int mapView=++viewGeneration;CrewButtons controls=new CrewButtons(()->missionMap&&viewGeneration==mapView,id->buttonPressConfirmed(id,t.getIntelUI()));CustomPanelAPI input=Global.getSettings().createCustom(1,1,controls);t.addCustom(input,0);controls.add(t,"Back to crew","mission-map:back",Math.max(100,w-10),26,0);if(mapMission instanceof CrewIntelContent)OfficerRow.text(t,((CrewIntelContent)mapMission).getName(),6);OfficerRow.text(t,"Selected objective is marked on the map; routes show other active crew missions.",5);if(mapMission instanceof CrewIntelContent)((CrewIntelContent)mapMission).describeInHub(t,w,h,controls);return;}

  if(!Plugin.fleetReady()||Plugin.state()==null){OfficerRow.text(t,"Crew board unavailable.",0);return;}
  int idle=0;for(Plugin.Officer o:Plugin.state().roster)if((o.ship==null||Plugin.member(o.ship)==null)&&!Plugin.away(o))idle++;
  OfficerRow.text(t,"Assign Command Crew to ships by department. "+idle+" officer(s) unassigned.",0);
 }

 private Plugin.Officer find(String id){if(id!=null&&Plugin.state()!=null)for(Plugin.Officer o:Plugin.state().roster)if(id.equals(o.person.getId()))return o;return null;}
 private boolean idle(Plugin.Officer o){return (o.ship==null||Plugin.member(o.ship)==null)&&!Plugin.away(o);}
 private List<FleetMemberAPI> allShips(){List<FleetMemberAPI> l=new ArrayList<FleetMemberAPI>();for(FleetMemberAPI m:Plugin.members())if(!m.isFighterWing()&&Role.hullScale(m.getHullSpec().getHullSize())>0)l.add(m);Collections.sort(l,(a,b)->{int c=Role.hullScale(b.getHullSpec().getHullSize())-Role.hullScale(a.getHullSpec().getHullSize());return c!=0?c:a.getShipName().compareToIgnoreCase(b.getShipName());});return l;}
 private List<FleetMemberAPI> ships(){
  List<FleetMemberAPI> list=new ArrayList<FleetMemberAPI>();
  for(FleetMemberAPI m:Plugin.members()){if(m.isFighterWing())continue;int scale=Role.hullScale(m.getHullSpec().getHullSize());if(scale==0||AiPersonality.isAiShip(m))continue;if(sizeFilter>0&&scale!=sizeFilter)continue;
   if(freeOnly&&Plugin.assigned(m.getId()).size()>=Plugin.slots(m))continue;list.add(m);}
  if(sortBySize)Collections.sort(list,(a,b)->{int c=Role.hullScale(b.getHullSpec().getHullSize())-Role.hullScale(a.getHullSpec().getHullSize());return c!=0?c:a.getShipName().compareToIgnoreCase(b.getShipName());});
  else Collections.sort(list,(a,b)->a.getShipName().compareToIgnoreCase(b.getShipName()));
  return list;
 }

 public void createLargeDescription(CustomPanelAPI panel,float w,float h){
  final IntelUIAPI intel=panel.getIntelUI();final int view=++viewGeneration;
  CrewButtons tabButtons=new CrewButtons(()->viewGeneration==view,id->buttonPressConfirmed(id,intel));tabButtons.attach(panel);
  TooltipMakerAPI tabs=panel.createUIElement(w-8,36,false);
  if(activeTab==1&&rosterState().recruitment)activeTab=2;
  String[] titles={"Fleet & crew","Officer roster","Missions","AI personalities"};String[] ids={"tab:fleet","tab:roster","tab:recruitment","tab:ai"};int[] tabIndex={0,1,2,3};float tabWidth=(w-32)/4;
  for(int i=0;i<titles.length;i++)tabButtons.add(tabs,activeTab==tabIndex[i]?"[ "+titles[i]+" ]":titles[i],ids[i],tabWidth,30,0).getPosition().inTL(i*(tabWidth+8),0);
  panel.addUIElement(tabs).inTL(0,0);panel.updateUIElementSizeAndMakeItProcessInput(tabs);
  CustomPanelAPI body=panel.createCustomPanel(w,h-42,null);panel.addComponent(body).inTL(0,42);
  if(!Plugin.fleetReady()||Plugin.state()==null){TooltipMakerAPI t=body.createUIElement(w-8,60,false);OfficerRow.text(t,"Command Crew is available once the campaign has loaded.",5);body.addUIElement(t).inTL(0,0);return;}
  if(activeTab==1||activeTab==2){generation++;Plugin.sync(false);if(rosterView==null)rosterView=new CrewRosterView(this,rosterState());if(activeTab==2)rosterView.createRecruitment(body,w,h-42,intel);else rosterView.create(body,w,h-42,intel);}else if(activeTab==3)createAiDescription(body,w,h-42,intel);else createFleetDescription(body,w,h-42,intel);
 }
 private void createFleetDescription(CustomPanelAPI panel,float w,float h,final IntelUIAPI intel){
  if(!scrollCaptured)rememberScroll();scrollCaptured=false;
  final int current=++generation;
  final java.util.function.Consumer<String> act=id->{if(intel!=null&&generation==current)buttonPressConfirmed(id,intel);};
  CrewButtons buttons=new CrewButtons(()->generation==current,act);buttons.attach(panel);
  TooltipMakerAPI top=panel.createUIElement(w-8,64,false);top.addSectionHeading("Crew board",Alignment.MID,0);
  if(!Plugin.fleetReady()||Plugin.state()==null){OfficerRow.text(top,"The crew board is available once the campaign has loaded.",6);panel.addUIElement(top).inTL(0,0);return;}
  Plugin.sync(false);
  Plugin.State s=Plugin.state();
  float bx=0;TooltipMakerAPI bar=panel.createUIElement(w-8,56,false);
  buttons.add(bar,"Auto-assign idle officers","auto",190,24,0).getPosition().inTL(0,4);
  buttons.add(bar,freeOnly?"Free slots: ON":"Free slots: off","free",130,24,0).getPosition().inTL(198,4);
  buttons.add(bar,SIZES[sizeFilter],"size",110,24,0).getPosition().inTL(336,4);
  buttons.add(bar,sortBySize?"Sort: size":"Sort: name","sort",100,24,0).getPosition().inTL(454,4);
  buttons.add(bar,"Unassign all","unassignAll",130,24,0).getPosition().inTL(0,30);
  panel.addUIElement(top).inTL(0,0);panel.addUIElement(bar).inTL(0,24);panel.updateUIElementSizeAndMakeItProcessInput(bar);
  float bodyY=84,bodyH=h-bodyY-30;
  float leftW=Math.min(w-300,700),rightW=w-leftW-16;
  final Plugin.Officer sel=find(selectedOfficer);
  final FleetMemberAPI pickedShip=pickShip==null?null:Plugin.member(pickShip);

  // ---- left: ships ----
  TooltipMakerAPI left=panel.createUIElement(leftW,bodyH,true);shipList=left;
  float captainX=Math.max(160,Math.min(262,leftW*.38f)),slotsX=captainX+50;
  float slot=Math.max(16,Math.min(44,(leftW-slotsX-86)/6f));
  if(message!=null&&!message.isEmpty())OfficerRow.text(left,message,2);
  OfficerRow.text(left,sel!=null?"Click a highlighted slot to assign "+sel.person.getNameString()+".":"Click a slot to assign an officer, or select an officer first.",2);
  {CustomPanelAPI head=Global.getSettings().createCustom(leftW-14,22,null);String[] names={"Ship","Captain","Officer slots","Crew"};float[] xs={58,captainX,slotsX,slotsX+6*(slot+4)+4};
   for(int i=0;i<names.length;i++){TooltipMakerAPI hl=head.createUIElement(150,20,false);hl.setParaFontVictor14();hl.addPara(names[i],Misc.getGrayColor(),0);head.addUIElement(hl).inTL(xs[i],2);}
   left.addCustom(head,2);}
  List<FleetMemberAPI> list=ships();int fleetShips=0,filled=0,total=0;
  for(FleetMemberAPI m:Plugin.members()){if(m.isFighterWing()||Role.hullScale(m.getHullSpec().getHullSize())==0||AiPersonality.isAiShip(m))continue;fleetShips++;}
  if(Plugin.member(summaryShip)==null){if(pickedShip!=null)summaryShip=pickedShip.getId();else if(sel!=null&&Plugin.member(sel.ship)!=null)summaryShip=sel.ship;else if(!list.isEmpty())summaryShip=list.get(0).getId();}
  for(FleetMemberAPI m:list){
   List<Plugin.Officer> crew=Plugin.assigned(m.getId());filled+=crew.size();total+=Plugin.slots(m);
   CustomPanelAPI row=Global.getSettings().createCustom(leftW-14,56,new ShipRow(m.getId().equals(summaryShip),slotsX,slot,()->act.accept("ship:"+m.getId())));
   TooltipMakerAPI pic=row.createUIElement(52,52,false);String path=m.getHullSpec().getSpriteName();
   if(path!=null){com.fs.starfarer.api.graphics.SpriteAPI sp=Global.getSettings().getSprite(path);float sw=sp==null?48:sp.getWidth(),sh=sp==null?48:sp.getHeight();float k=48/Math.max(1,Math.max(sw,sh));pic.addImage(path,sw*k,sh*k,0);}
   row.addUIElement(pic).inTL(2,4);
   TooltipMakerAPI txt=row.createUIElement(captainX-66,52,false);txt.setParaFontVictor14();OfficerRow.text(txt,m.getShipName(),0);OfficerRow.text(txt,m.getHullSpec().getHullNameWithDashClass()+" ("+m.getHullSpec().getHullSize().toString().replace('_',' ').toLowerCase(Locale.ROOT)+")",1);row.addUIElement(txt).inTL(58,2);
   if(m.getCaptain()!=null&&!m.getCaptain().isDefault()){TooltipMakerAPI cp=row.createUIElement(46,46,false);cp.addImage(m.getCaptain().getPortraitSprite(),44,44,0);row.addUIElement(cp).inTL(captainX,6);}
   boolean hasCaptain=Plugin.captain(m);
   float x=slotsX;
   for(Department d:Department.values()){
    Plugin.Officer here=null;for(Plugin.Officer o:crew)if(Department.of(o.role)==d)here=o;
    final Plugin.Officer fo=here;final String sid=m.getId();final Department fd=d;
    boolean ok=sel!=null&&fo==null&&Department.of(sel.role)==d&&Plugin.validateAssignment(sel,m)==null;
    boolean picked=pickedShip!=null&&pickedShip.getId().equals(sid)&&pickDept==d;
    SlotPlugin plug=new SlotPlugin(d,fo==null?null:fo.role,ok||picked,fo!=null&&sel==fo,()->{if(fo!=null)act.accept("pick:"+fo.person.getId());else act.accept("slot:"+sid+":"+fd.name());});
    CustomPanelAPI cell=Global.getSettings().createCustom(slot,slot,plug);
    if(fo!=null){cell.addComponent(DepartmentPortrait.createAligned(fo,slot)).inTL(0,0);}
    row.addComponent(cell).inTL(x,(56-slot)/2);x+=slot+4;
   }
   TooltipMakerAPI cnt=row.createUIElement(44,24,false);cnt.setParaFontVictor14();OfficerRow.text(cnt,AiSub.eligibleShip(m)?"AI "+AiSub.count(m)+"/"+AiSub.MAX_SUBS:AiSub.hasSets(m)&&crew.isEmpty()?"AI off":crew.size()+"/"+Plugin.slots(m)+(hasCaptain?"":" !"),0);row.addUIElement(cnt).inTL(x+4,18);
   left.addCustom(row,3);
  }
  if(list.isEmpty())OfficerRow.text(left,"No ships match the current filters.",8);
  panel.addUIElement(left).inTL(0,bodyY);

  // ---- right: pick list or unassigned officers, plus legend ----
  TooltipMakerAPI right=panel.createUIElement(rightW,bodyH,true);officerList=right;
  FleetMemberAPI summary=Plugin.member(summaryShip);
  if(summary==null&&pickedShip!=null)summary=pickedShip;
  if(summary==null&&sel!=null)summary=Plugin.member(sel.ship);
  if(summary==null&&!list.isEmpty())summary=list.get(0);
  if(summary!=null){summaryShip=summary.getId();right.addSectionHeading("Ship bonuses: "+summary.getShipName(),Alignment.MID,0);OfficerRow.text(right,"Total crew bonus (local bonus in brackets). Click a ship row to inspect.",3);summaryLines(right,CrewBonusSummary.ship(summary));for(String condition:CrewBonusSummary.conditions(summary))OfficerRow.text(right,condition,3);}
  right.addSectionHeading("Fleet support bonuses",Alignment.MID,8);OfficerRow.text(right,"Strongest active provider per role; ship counts show scope, not stacking.",3);summaryLines(right,CrewBonusSummary.fleet());OfficerRow.text(right,"Crew modifiers only; game caps, minimums and rounding still apply. Triggered effects are listed separately.",4);buttons.add(right,expandedSummaries?"Compact bonuses":"Expand bonuses","bonuses",150,22,4);
  final String initialSummary=CrewBonusSummary.signature();
  CustomPanelAPI watcher=Global.getSettings().createCustom(1,1,new CustomUIPanelPlugin(){int frames;boolean restore=true;public void advance(float a){
 try{if(generation!=current)return;if(restore){restore=false;restoreScroll();}if(++frames%30==0&&generation==current&&intel!=null&&!initialSummary.equals(CrewBonusSummary.signature())){rememberScroll();intel.updateUIForItem(CrewBoard.this);}
 }catch(Throwable lhFail){Safe.fail("CrewBoard.advance:142",lhFail);}
}public void positionChanged(PositionAPI p){}public void renderBelow(float a){}public void render(float a){}public void processInput(List<InputEventAPI> e){}public void buttonPressed(Object id){}});panel.addComponent(watcher).inTL(0,0);
  if(pickedShip!=null&&pickDept!=null){
   right.addSectionHeading("Choose "+pickDept.title+" officer for "+pickedShip.getShipName(),Alignment.MID,0);
   int n=0;List<Plugin.Officer> cand=new ArrayList<Plugin.Officer>();
   for(Plugin.Officer o:s.roster)if(Department.of(o.role)==pickDept&&Plugin.validateAssignment(o,pickedShip)==null)cand.add(o);
   Collections.sort(cand,(a,b)->(idle(b)?1:0)-(idle(a)?1:0));
   for(Plugin.Officer o:cand){n++;officerCard(right,o,rightW,idle(o)?"Assign":"Move here","assign:"+o.person.getId(),act);}
   if(n==0)OfficerRow.text(right,"No eligible officers in this department.",6);
   buttons.add(right,"Cancel","cancel",100,22,6);
  }else{
   int idleCount=0;for(Plugin.Officer o:s.roster)if(idle(o))idleCount++;
   right.addSectionHeading("Unassigned officers ("+idleCount+")",Alignment.MID,0);
   for(Plugin.Officer o:s.roster){if(!idle(o))continue;officerCard(right,o,rightW,o==sel?"Selected":"Select","pick:"+o.person.getId(),act);}
   if(idleCount==0)OfficerRow.text(right,"All officers are assigned.",6);
   if(sel!=null&&!idle(sel)){right.addSectionHeading("Selected: "+sel.person.getNameString(),Alignment.MID,8);OfficerRow.text(right,sel.role.title+" - on "+(Plugin.member(sel.ship)==null?"?":Plugin.member(sel.ship).getShipName()),3);buttons.add(right,"Unassign","unassign",110,22,4);}
   if(sel!=null)buttons.add(right,"View officer profile","profile:"+sel.person.getId(),Math.max(120,rightW-20),24,5);
   if(sel!=null)buttons.add(right,"Deselect","cancel",110,22,4);
  }
  right.addSectionHeading("Departments ("+Department.values().length+")",Alignment.MID,10);
  for(Department d:Department.values()){LabelAPI l=right.addPara(d.title,d.color,3);}
  panel.addUIElement(right).inTL(leftW+8,bodyY);

  TooltipMakerAPI foot=panel.createUIElement(w-8,26,false);foot.setParaFontVictor14();
  int idleAll=0;for(Plugin.Officer o:s.roster)if(idle(o))idleAll++;
  OfficerRow.text(foot,"Fleet ships: "+fleetShips+"   |   Assigned: "+filled+"/"+total+" positions (shown ships)   |   Unassigned officers: "+idleAll+"   |   Each ship has one slot per department; limit: "+Role.maxOfficers()+" officers per ship (mod settings).",0);
  panel.addUIElement(foot).inTL(0,h-26);
 }


 private List<FleetMemberAPI> aiShips(){
  List<FleetMemberAPI> list=new ArrayList<FleetMemberAPI>();
  for(FleetMemberAPI m:Plugin.members())if(AiPersonality.isAiShip(m))list.add(m);
  Collections.sort(list,(a,b)->a.getShipName().compareToIgnoreCase(b.getShipName()));
  return list;
 }
 /** AI Ships tab: the same layout as Fleet & Crew for automated ships and AI core captains. */
 private void createAiDescription(CustomPanelAPI panel,float w,float h,final IntelUIAPI intel){
  final int current=++generation;
  final java.util.function.Consumer<String> act=id->{if(intel!=null&&generation==current)buttonPressConfirmed(id,intel);};
  CrewButtons buttons=new CrewButtons(()->generation==current,act);buttons.attach(panel);
  Plugin.sync(false);
  TooltipMakerAPI top=panel.createUIElement(w-8,28,false);top.addSectionHeading("AI ships",Alignment.MID,0);panel.addUIElement(top).inTL(0,0);
  float bodyY=30,bodyH=h-bodyY-30;float leftW=Math.min(w-300,700),rightW=w-leftW-16;cardWidth=rightW-26;
  List<FleetMemberAPI> list=aiShips();
  if(Plugin.member(aiShip)==null||!list.contains(Plugin.member(aiShip)))aiShip=list.isEmpty()?null:list.get(0).getId();
  TooltipMakerAPI left=panel.createUIElement(leftW,bodyH,true);
  if(message!=null&&!message.isEmpty())OfficerRow.text(left,message,2);
  OfficerRow.text(left,"Automated ships and ships captained by an AI core. Select a ship to manage its personality and subroutines.",2);
  for(FleetMemberAPI m:list){
   final float rowH=FACE_LIST+12;
   CustomPanelAPI row=Global.getSettings().createCustom(leftW-14,rowH,new ShipRow(m.getId().equals(aiShip),100000,0,()->act.accept("aship:"+m.getId())));
   AiPersonality.Person pers=AiPersonality.on(m);boolean core=AiSub.eligibleShip(m);
   String face=core?(pers!=null&&pers.portrait!=null?pers.portrait:m.getCaptain().getPortraitSprite()):null;
   if(face!=null){try{TooltipMakerAPI cp=row.createUIElement(FACE_LIST,FACE_LIST,false);cp.addImage(face,FACE_LIST,FACE_LIST,0);row.addUIElement(cp).inTL(4,6);}catch(RuntimeException unloadable){/* no portrait: row still works */}}
   float textX=FACE_LIST+14;
   TooltipMakerAPI txt=row.createUIElement(leftW-textX-90,rowH-8,false);txt.setParaFontVictor14();
   OfficerRow.text(txt,pers!=null?pers.name:core?(AiPersonality.named(m)?m.getCaptain().getNameString():"Unbound "+AiSub.coreName(m.getCaptain().getAICoreId())):"No core",0);
   OfficerRow.text(txt,m.getShipName()+" - "+m.getHullSpec().getHullNameWithDashClass()+(HullAffinity.classNames(m).isEmpty()?"":" ("+HullAffinity.classNames(m)+")"),1);
   int wait=AiPersonality.daysLeft(m);
   OfficerRow.text(txt,pers!=null?(pers.temperament==null?"":pers.temperament):wait>0?"Personality in "+wait+" d":wait==0?"Personality ready":AiPersonality.named(m)?"Named character":"",1);
   row.addUIElement(txt).inTL(textX,4);
   TooltipMakerAPI cnt=row.createUIElement(80,24,false);cnt.setParaFontVictor14();OfficerRow.text(cnt,core?"AI "+AiSub.count(m)+"/"+AiSub.MAX_SUBS:AiSub.hasSets(m)?"AI off":"",0);row.addUIElement(cnt).inTL(leftW-100,rowH/2-10);
   left.addCustom(row,3);
  }
  if(list.isEmpty())OfficerRow.text(left,"No automated ships or AI core captains in your fleet.",8);
  panel.addUIElement(left).inTL(0,bodyY);

  TooltipMakerAPI right=panel.createUIElement(rightW,bodyH,true);
  FleetMemberAPI ship=Plugin.member(aiShip);
  if(ship!=null)personalityPanel(right,ship,rightW,buttons);
  List<AiPersonality.Person> invoked=new ArrayList<AiPersonality.Person>(),available=new ArrayList<AiPersonality.Person>();
  for(AiPersonality.Person p:AiPersonality.all())(AiPersonality.ACTIVE.equals(p.status)?invoked:available).add(p);
  sortByCore(invoked);sortByCore(available);
  right.addSectionHeading("Invoked personalities ("+invoked.size()+")",Alignment.MID,10);
  if(invoked.isEmpty())OfficerRow.text(right,"None invoked. Select a ship with an AI core and choose Invoke personality.",3);
  for(AiPersonality.Person p:invoked){
   FleetMemberAPI at=Plugin.member(p.shipId);
   boolean other=at!=null&&!at.getId().equals(aiShip);
   personalityLine(right,p,"Captain of "+(at==null?(p.shipName==null?"a ship":p.shipName):at.getShipName())+" | "+AiSub.coreName(p.coreType)+(p.temperament==null?"":" | "+p.temperament),other?buttons:null,other?"Show "+at.getShipName():null,other?"aship:"+at.getId():null);
  }
  right.addSectionHeading("Available personalities ("+available.size()+")",Alignment.MID,10);
  if(available.isEmpty())OfficerRow.text(right,"None available. Generate one when invoking.",3);
  String group=null;
  for(int i=0;i<available.size();i++){
   AiPersonality.Person p=available.get(i);
   if(!String.valueOf(p.coreType).equals(group)){group=String.valueOf(p.coreType);int n=0;for(AiPersonality.Person q:available)if(String.valueOf(q.coreType).equals(group))n++;coreHeader(right,p.coreType,n);}
   personalityLine(right,p,"Available"+(p.shipName==null?"":" (last: "+p.shipName+")")+(p.temperament==null?"":" | "+p.temperament));
  }
  panel.addUIElement(right).inTL(leftW+8,bodyY);
  TooltipMakerAPI foot=panel.createUIElement(w-8,26,false);foot.setParaFontVictor14();
  OfficerRow.text(foot,"AI ships: "+list.size()+"   |   Personalities: "+AiPersonality.all().size()+" (a personality can be active on one ship at a time; no inventory item).",0);
  panel.addUIElement(foot).inTL(0,h-26);
 }
 /** Faces are the point of these pages, so portraits are large. */
 static final int FACE_LIST=96,FACE_MAIN=140;
 /** Tier order for grouping: gamma, beta, alpha, omega, then modded cores by id. */
 static int coreRank(String coreId){
  String[] order={"gamma_core","beta_core","alpha_core","omega_core"};
  for(int i=0;i<order.length;i++)if(order[i].equals(coreId))return i;
  return order.length;
 }
 static void sortByCore(List<AiPersonality.Person> list){
  Collections.sort(list,(a,b)->{int r=coreRank(a.coreType)-coreRank(b.coreType);if(r!=0)return r;r=String.valueOf(a.coreType).compareTo(String.valueOf(b.coreType));return r!=0?r:String.valueOf(a.name).compareToIgnoreCase(String.valueOf(b.name));});
 }
 /** The cargo icon of a core type, or null. */
 static String coreIcon(String coreId){
  try{com.fs.starfarer.api.campaign.econ.CommoditySpecAPI spec=Global.getSettings().getCommoditySpec(coreId);return spec==null?null:spec.getIconName();}catch(RuntimeException e){return null;}
 }
 /** A small header for a group of personalities that share a core type, with that core's picture. */
 private void coreHeader(TooltipMakerAPI t,String coreId,int count){
  float width=Math.max(260,cardWidth),height=40;
  CustomPanelAPI row=Global.getSettings().createCustom(width,height,null);
  String icon=coreIcon(coreId);
  if(icon!=null){try{TooltipMakerAPI image=row.createUIElement(32,32,false);image.addImage(icon,32,32,0);row.addUIElement(image).inTL(4,4);}catch(RuntimeException unloadable){/* no icon: text only */}}
  TooltipMakerAPI text=row.createUIElement(width-48,height-8,false);text.setParaFontVictor14();
  LabelAPI l=OfficerRow.text(text,AiSub.coreName(coreId)+" ("+count+")",0);if(l!=null){l.setHighlight(AiSub.coreName(coreId));l.setHighlightColors(Misc.getHighlightColor());}
  row.addUIElement(text).inTL(44,10);
  t.addCustom(row,8);
 }
 /** Core picture shown in the corner of a personality card; set only while a card is built. */
 private String cardBadge;
 /** Width available to the cards on the AI Ships right-hand side; set when the page is built. */
 private float cardWidth=520;
 /** Draws the frame of a personality card: dark fill and an outline, so each portrait and its text read as one unit. */
 static final class CardFrame implements CustomUIPanelPlugin{
  private PositionAPI pos;private final Color edge;
  CardFrame(Color edge){this.edge=edge;}
  public void positionChanged(PositionAPI p){pos=p;}public void advance(float a){}public void buttonPressed(Object id){}public void processInput(List<InputEventAPI> events){}public void render(float alpha){}
  public void renderBelow(float alpha){
   if(pos==null)return;float x=pos.getX(),y=pos.getY(),w=pos.getWidth(),h=pos.getHeight();
   GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
   try{
    GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);
    GL11.glColor4f(.05f,.13f,.16f,.75f*alpha);GL11.glRectf(x,y,x+w,y+h);
    GL11.glColor4f(edge.getRed()/255f,edge.getGreen()/255f,edge.getBlue()/255f,alpha);GL11.glLineWidth(2f);
    GL11.glBegin(GL11.GL_LINE_LOOP);GL11.glVertex2f(x,y);GL11.glVertex2f(x+w,y);GL11.glVertex2f(x+w,y+h);GL11.glVertex2f(x,y+h);GL11.glEnd();
   }finally{GL11.glPopAttrib();}
  }
 }
 /**
  * One framed card: the portrait on the left, and on the right its name, then its details, all inside the same outline with
  * a gap between cards, so it is clear which text belongs to which portrait.
  */
 private void face(TooltipMakerAPI t,String portrait,int size,String title,String text){face(t,portrait,size,title,text,null,null,null);}
 /** As above, with an optional action button inside the card so it clearly belongs to this personality. */
 private void face(TooltipMakerAPI t,String portrait,int size,String title,String text,CrewButtons buttons,String buttonLabel,String buttonId){face(t,portrait,size,title,text,buttons,buttonLabel,buttonId,null);}
 /** Rough height of wrapped text in the card, so a card with extra lines grows to hold them instead of overflowing its outline. */
 static float wrapped(String s,float width){return Math.max(1,(int)Math.ceil(s.length()*7.5f/Math.max(80f,width)))*17f;}
 /** As above, with extra lines inside the card under the text (the card grows to fit them). */
 private void face(TooltipMakerAPI t,String portrait,int size,String title,String text,CrewButtons buttons,String buttonLabel,String buttonId,List<String> more){
  float width=Math.max(260,cardWidth),height=size+14,textX=size+18;
  if(more!=null&&!more.isEmpty()){float inner=width-textX-8,need=14+22+wrapped(text,inner)+8;for(String m:more)need+=wrapped(m,inner)+2;height=Math.max(height,need);}
  CustomPanelAPI card=Global.getSettings().createCustom(width,height,new CardFrame(new Color(70,140,150)));
  if(portrait!=null){try{TooltipMakerAPI image=card.createUIElement(size,size,false);image.addImage(portrait,size,size,0);card.addUIElement(image).inTL(7,7);}catch(RuntimeException unloadable){/* portrait missing: text only */}}
  TooltipMakerAPI body=card.createUIElement(width-textX-8,height-10,false);body.setParaFontVictor14();
  LabelAPI name=OfficerRow.text(body,title,0);if(name!=null){name.setHighlight(title);name.setHighlightColors(Misc.getBasePlayerColor());}
  OfficerRow.text(body,text,4);
  if(more!=null)for(String line:more)OfficerRow.text(body,line,2);
  if(buttons!=null&&buttonLabel!=null)buttons.add(body,buttonLabel,buttonId,Math.min(220,width-textX-20),22,6);
  card.addUIElement(body).inTL(textX,5);
  if(cardBadge!=null){try{TooltipMakerAPI badge=card.createUIElement(28,28,false);badge.addImage(cardBadge,28,28,0);card.addUIElement(badge).inTL(width-36,6);}catch(RuntimeException unloadable){/* no badge */}}
  t.addCustom(card,10);
 }
 private void personalityLine(TooltipMakerAPI t,AiPersonality.Person p,String text){personalityLine(t,p,text,null,null,null);}
 private void personalityLine(TooltipMakerAPI t,AiPersonality.Person p,String text,CrewButtons buttons,String buttonLabel,String buttonId){String quirks=AiChatter.traitNames(AiPersonality.traitsOf(p));cardBadge=coreIcon(p.coreType);try{face(t,p.portrait,FACE_LIST,p.name,quirks.isEmpty()?text:text+" | "+quirks,buttons,buttonLabel,buttonId,HullAffinity.lines(p,null));}finally{cardBadge=null;}}
 private void personalityPanel(TooltipMakerAPI right,FleetMemberAPI ship,float rightW,CrewButtons buttons){
  right.addSectionHeading("AI captain: "+ship.getShipName(),Alignment.MID,0);
  AiPersonality.Person p=AiPersonality.on(ship);
  List<AiCores.Core> cores=AiCores.available();
  StringBuilder cargoLine=new StringBuilder("AI cores in cargo: ");for(int i=0;i<cores.size();i++)cargoLine.append(i>0?", ":"").append(cores.get(i).name).append(" x").append(cores.get(i).count);if(cores.isEmpty())cargoLine.append("none");
  OfficerRow.text(right,cargoLine.toString(),3);
  if(!AiSub.eligibleShip(ship)){
   OfficerRow.text(right,"No AI core is installed. Install one from cargo; after "+AiPersonality.developDays()+" days of service a personality can develop, or invoke one you already have.",3);
   if(cores.isEmpty())OfficerRow.text(right,"You have no AI cores to install.",3);
   for(AiCores.Core c:cores)buttons.add(right,"Install "+c.name+" (x"+c.count+")","aic:install:"+c.id,Math.min(rightW-20,240),24,3);
   aiPanel(right,ship,buttons);return;
  }
  String type=ship.getCaptain().getAICoreId(),core=AiSub.coreName(type);
  if(p!=null){
   List<String> inside=new ArrayList<String>(AiChatter.traitLines(AiPersonality.traitsOf(p)));inside.addAll(HullAffinity.lines(p,ship));
   face(right,p.portrait!=null?p.portrait:ship.getCaptain().getPortraitSprite(),FACE_MAIN,p.name,core+" | "+(p.temperament==null?"own temperament":p.temperament)+" | "+AiPersonality.flavour(p.temperament),null,null,null,inside);
   buttons.add(right,"Detach personality","aip:detach",160,24,4);
  }else if(AiPersonality.named(ship)){
   face(right,ship.getCaptain().getPortraitSprite(),FACE_MAIN,ship.getCaptain().getNameString(),core+" | named character: keeps its own personality. Subroutines develop as for any AI core.");
  }else{
   face(right,ship.getCaptain().getPortraitSprite(),FACE_MAIN,"Unbound "+core,"This core wears its default captain portrait until a personality is invoked or develops.");
   int left=AiPersonality.daysLeft(ship);
   if(left>0)OfficerRow.text(right,"A personality is developing: "+left+" more day"+(left==1?"":"s")+" of service.",3);
   if(left==0)buttons.add(right,"Develop a personality...","aip:develop",220,26,4);
   if(!AiPersonality.compatible(type).isEmpty())buttons.add(right,"Invoke an existing personality...","aip:choose",260,24,4);
   else if(left>0)OfficerRow.text(right,"No personality of this core type exists yet to invoke.",3);
  }
  if(p==null&&aiMode==1){
   right.addSectionHeading("Invoke a personality ("+core+")",Alignment.MID,6);
   for(AiPersonality.Person c:AiPersonality.compatible(type)){
    boolean free=AiPersonality.ROSTER.equals(c.status);FleetMemberAPI at=free?null:Plugin.member(c.shipId);
    personalityLine(right,c,(free?"Available":"Active on "+(at==null?"another ship":at.getShipName()))+(c.temperament==null?"":" | "+c.temperament));
    if(free)buttons.add(right,"Invoke "+c.name,"aip:invoke:"+c.id,Math.min(rightW-20,200),22,3);
   }
   buttons.add(right,"Cancel","aip:cancel",100,22,4);
  }
  if(p==null&&aiMode==2&&AiPersonality.ready(ship)){
   if(aiCandidates==null)aiCandidates=AiPersonality.candidates(type,new Random());
   right.addSectionHeading("Steer its development - choose a direction",Alignment.MID,6);
   OfficerRow.text(right,"The "+core+" has served long enough for a personality to emerge. Each direction gives a different temperament and face; the choice is permanent for that personality.",3);
   for(int i=0;i<aiCandidates.size();i++){AiPersonality.Candidate c=aiCandidates.get(i);
    face(right,c.portrait,FACE_MAIN,c.name+" - "+c.temperament,c.description);buttons.add(right,"Choose "+c.name,"aip:pick:"+i,Math.min(rightW-20,200),24,3);}
   buttons.add(right,"Decide later","aip:cancel",120,22,4);
  }
  buttons.add(right,"Remove "+core+" (return to cargo)","aic:remove",Math.min(rightW-20,260),22,4);
  aiPanel(right,ship,buttons);
 }

 /** Label for a slot state, in a colour that reads without the words: green developed, gold developing, white available, grey locked. */
 private static java.awt.Color slotColour(String state){
  if(AiSub.DEVELOPED.equals(state))return com.fs.starfarer.api.util.Misc.getPositiveHighlightColor();
  if(AiSub.DEVELOPING.equals(state))return com.fs.starfarer.api.util.Misc.getHighlightColor();
  if(AiSub.AVAILABLE.equals(state))return java.awt.Color.WHITE;
  return com.fs.starfarer.api.util.Misc.getGrayColor();
 }
 private static void tagged(TooltipMakerAPI t,String tag,String text,java.awt.Color colour,float pad){
  LabelAPI l=OfficerRow.text(t,"["+tag+"] "+text,pad);if(l!=null){l.setHighlight("["+tag+"]");l.setHighlightColors(colour);}
 }
 /**
  * AI Subroutines (issue #52): what this is, which core and ship, one line per slot with a state, then one clear action.
  * The Begin button is always shown when a core is installed and slots remain; when it cannot be used it is disabled and the
  * reason sits beside it. Starting is two steps: the first press shows the price and consequences, the second pays.
  */
 private void aiPanel(TooltipMakerAPI right,FleetMemberAPI ship,CrewButtons buttons){
  AiSub.Record r=AiSub.find(ship);List<String> lines=AiSub.describe(ship);if(lines.isEmpty())return;
  right.addSectionHeading("AI Subroutines: "+ship.getShipName(),Alignment.MID,8);
  if(r!=null){
   OfficerRow.text(right,"Core: "+AiSub.owner(r)+" on "+ship.getShipName()+"  |  "+r.subs.size()+" of "+AiSub.MAX_SUBS+" slots developed"+(r.dev!=null?", 1 in development":""),3);
   List<AiSub.Slot> slots=AiSub.slots(ship);
   for(AiSub.Slot sl:slots){
    boolean shown=false;
    if(AiSub.DEVELOPED.equals(sl.state)&&sl.index-1<r.subs.size()){
     AiSub.Spec spec=AiSub.Spec.of(r.subs.get(sl.index-1));String icon=spec==null?null:AiIcons.iconPath(spec);
     for(String image:new String[]{AiPortraits.portrait(r,r.subs.get(sl.index-1)),icon}){
      if(shown||image==null)continue;
      try{right.beginImageWithText(image,40);tagged(right,sl.state,"Slot "+sl.index+": "+sl.title+" - "+sl.detail,slotColour(sl.state),2);right.addImageWithText(4);shown=true;}catch(RuntimeException unloadable){/* image missing: text only */}
     }
    }
    if(!shown)tagged(right,sl.state,"Slot "+sl.index+": "+sl.title+" - "+sl.detail,slotColour(sl.state),3);
   }
  }else for(String line:lines)OfficerRow.text(right,line,2);
  for(String line:lines)if(line.startsWith("Inactive:")||line.startsWith("Upkeep")||line.startsWith("Supply upkeep"))OfficerRow.text(right,line,3);
  List<String> bonus=AiSub.bonusSummary(ship);
  if(!bonus.isEmpty()){
   right.addSectionHeading("Combined bonuses: "+ship.getShipName(),Alignment.MID,8);
   for(String line:bonus)OfficerRow.text(right,line,1);
  }
  if(r!=null&&r.subs.size()<AiSub.MAX_SUBS){
   right.addSectionHeading("Develop a subroutine",Alignment.MID,8);
   String block=r.dev!=null?null:AiSub.initiationBlock(ship),verb="Begin development: slot "+(r.subs.size()+1);
   if(r.dev!=null)OfficerRow.text(right,"Slot "+(r.dev.slot+1)+" is already in development; the next one can start once it finishes.",3);
   else if(aiConfirm&&block==null){
    int slot=r.subs.size();
    OfficerRow.text(right,"This will charge "+AiSub.credits(slot)+" credits and consume 1 "+AiSub.coreName(AiSub.coreCost(slot))+" now. Development takes "+AiSub.devDays(slot)+" days.",3);
    OfficerRow.text(right,"Its specialisation is picked by weighted chance from this ship's hull and role, not by you, and cannot be rerolled.",3);
    OfficerRow.text(right,"If the core is removed the subroutines go inactive and development pauses; they come back with the same core on this ship. Losing the ship destroys them.",3);
    buttons.add(right,"Confirm: pay and begin","ai:authorise",230,24,4);buttons.add(right,"Cancel","ai:authoriseCancel",100,22,4);
   }else{
    ButtonAPI go=buttons.add(right,verb,"ai:authoriseAsk",230,26,4);
    if(block!=null){go.setEnabled(false);OfficerRow.text(right,"Unavailable: "+block,3);}
    else OfficerRow.text(right,"Cost: "+AiSub.credits(r.subs.size())+" credits + 1 "+AiSub.coreName(AiSub.coreCost(r.subs.size()))+", "+AiSub.devDays(r.subs.size())+" days. You will confirm before anything is spent.",3);
   }
   OfficerRow.text(right,"How it works: up to "+AiSub.MAX_SUBS+" subroutines per core on a ship. Each is developed in order and its specialisation is a weighted random pick that favours what suits the hull. Bonuses scale with the core's grade.",2);
  }else if(r!=null)OfficerRow.text(right,"All "+AiSub.MAX_SUBS+" subroutine slots are developed.",3);
 }
 private void summaryLines(TooltipMakerAPI t,List<String> lines){if(lines.isEmpty()){OfficerRow.text(t,"No active bonuses.",3);return;}int count=expandedSummaries?lines.size():Math.min(6,lines.size());for(int i=0;i<count;i++)OfficerRow.text(t,lines.get(i),2);if(count<lines.size())OfficerRow.text(t,(lines.size()-count)+" more effect(s); use Expand bonuses.",2);}

 private void officerCard(TooltipMakerAPI t,Plugin.Officer o,float width,String label,String id,java.util.function.Consumer<String> act){
  CustomPanelAPI card=Global.getSettings().createCustom(width-14,52,null);
  card.addComponent(DepartmentPortrait.createAligned(o,48)).inTL(2,2);
  TooltipMakerAPI txt=card.createUIElement(width-150,50,false);txt.setParaFontVictor14();OfficerRow.text(txt,o.person.getNameString(),0);OfficerRow.text(txt,o.role.title+" | "+Progression.rank(o),1);card.addUIElement(txt).inTL(54,2);
  TooltipMakerAPI b=card.createUIElement(80,26,false);RefitClickButton btn=new RefitClickButton(b,label,id,76,true,act);card.addUIElement(b).inTL(width-96,12);
  t.addCustom(card,3);
 }

 public void buttonPressConfirmed(Object data,IntelUIAPI ui){
  String id=String.valueOf(data);
  if(id.equals("mission-map:back")){missionMap=false;if(ui!=null){ui.recreateIntelUI();ui.selectItem(this);}return;}
  if(!missionMap&&(id.equals("map")||id.equals("nc_yara_map")||id.equals("hub:map"))){locateMission(selectedMapMission(),ui);return;}
  if(missionMap&&mapMission!=null){if(id.equals("map")||id.equals("nc_yara_map")||id.equals("hub:map"))locateMission(mapMission,ui);else{viewGeneration++;mapMission.buttonPressConfirmed(data,ui);}return;}
  // Native tooltip buttons call the owning Intel item directly. Report actions
  // must reach the selected card even when no checked-state poll is delivered.
  if(activeTab==2&&(id.equals("contact")||id.startsWith("upgrade:"))){
   BaseIntelPlugin selected=selectedMapMission();
   if(selected!=null){selected.buttonPressConfirmed(data,ui);return;}
  }

  if(id.startsWith("tab:")||id.startsWith("profile:")){if(activeTab==0){rememberScroll();shipList=null;officerList=null;scrollCaptured=true;}else if(rosterView!=null)rosterView.suspend();if(id.startsWith("profile:"))openOfficer(id.substring(8));else{activeTab=id.equals("tab:recruitment")?2:id.equals("tab:roster")?1:id.equals("tab:ai")?3:0;rosterState().recruitment=activeTab==2;}if(ui!=null)ui.updateUIForItem(this);return;}
  if(id.startsWith("roster:")){if(rosterView==null)rosterView=new CrewRosterView(this,rosterState());rosterView.action(id,ui);return;}
  if(id.startsWith("open:")||id.startsWith("offer:")){new DossierRecruitmentBoard().buttonPressConfirmed(id,ui);return;}
  message="";Plugin.State s=Plugin.state();
  if(s!=null){
   if(id.equals("bonuses")){expandedSummaries=!expandedSummaries;}
   else if(id.startsWith("ship:")){summaryShip=id.substring(5);}
   else if(id.equals("auto"))message=CrewAutoAssign.assignIdle();
   else if(id.equals("unassignAll")){message=CrewAutoAssign.unassignAll();selectedOfficer=null;pickShip=null;pickDept=null;}
   else if(id.startsWith("aship:")){aiShip=id.substring(6);aiMode=0;aiConfirm=false;aiCandidates=null;}
   else if(id.equals("aip:choose"))aiMode=1;
   else if(id.equals("aip:cancel")){aiMode=0;aiCandidates=null;}
   else if(id.equals("aip:develop")){aiCandidates=null;aiMode=2;}
   else if(id.startsWith("aip:invoke:")){String error=AiPersonality.invoke(id.substring(11),Plugin.member(aiShip));message=error==null?"Personality invoked.":error;if(error==null){aiMode=0;aiCandidates=null;}Plugin.sync(true);}
   else if(id.startsWith("aip:pick:")){int i=Integer.parseInt(id.substring(9));String error=aiCandidates!=null&&i>=0&&i<aiCandidates.size()?AiPersonality.develop(aiCandidates.get(i),Plugin.member(aiShip)):"Choose a direction first.";message=error==null?"A personality has developed and taken command.":error;if(error==null){aiMode=0;aiCandidates=null;}Plugin.sync(true);}
   else if(id.startsWith("aic:install:")){String error=AiCores.install(Plugin.member(aiShip),id.substring(12));message=error==null?"AI core installed.":error;if(error==null){aiMode=0;aiCandidates=null;}Plugin.sync(true);}
   else if(id.equals("aic:remove")){String error=AiCores.remove(Plugin.member(aiShip));message=error==null?"AI core returned to cargo.":error;aiMode=0;aiCandidates=null;Plugin.sync(true);}
   else if(id.equals("aip:detach")){String error=AiPersonality.detach(Plugin.member(aiShip));message=error==null?"Personality returned to the roster.":error;aiMode=0;Plugin.sync(true);}
   else if(id.equals("ai:authoriseAsk"))aiConfirm=true;
   else if(id.equals("ai:authoriseCancel"))aiConfirm=false;
   else if(id.equals("ai:authorise")){aiConfirm=false;String error=AiSub.authorise(Plugin.member(activeTab==3?aiShip:summaryShip));message=error==null?"AI subroutine development authorised.":error;Plugin.sync(true);}
   else if(id.equals("free"))freeOnly=!freeOnly;
   else if(id.equals("size"))sizeFilter=(sizeFilter+1)%SIZES.length;else if(id.equals("sort"))sortBySize=!sortBySize;
   else if(id.equals("cancel")){selectedOfficer=null;pickShip=null;pickDept=null;}
   else if(id.equals("unassign")){Plugin.Officer o=find(selectedOfficer);if(o!=null){CaptainCrew.unassign(o);Plugin.sync(true);message=o.person.getNameString()+" unassigned.";}selectedOfficer=null;}
   else if(id.startsWith("pick:")){String key=id.substring(5);selectedOfficer=key.equals(selectedOfficer)?null:key;Plugin.Officer chosen=find(selectedOfficer);if(chosen!=null&&chosen.ship!=null)summaryShip=chosen.ship;pickShip=null;pickDept=null;}
   else if(id.startsWith("slot:")){String[] p=id.split(":");FleetMemberAPI m=Plugin.member(p[1]);summaryShip=p[1];Department d=Department.valueOf(p[2]);Plugin.Officer sel=find(selectedOfficer);
    if(sel!=null){String err=Plugin.validateAssignment(sel,m);if(err==null&&Department.of(sel.role)!=d)err="That officer belongs to a different department.";if(err==null){Plugin.assign(sel,m);message=sel.person.getNameString()+" assigned to "+m.getShipName()+".";selectedOfficer=null;}else message=err;}
    else if(p[1].equals(pickShip)&&pickDept==d){pickShip=null;pickDept=null;}else{pickShip=p[1];pickDept=d;}}
   else if(id.startsWith("assign:")){Plugin.Officer o=find(id.substring(7));FleetMemberAPI m=Plugin.member(pickShip);if(o!=null&&m!=null){String err=Plugin.assign(o,m);message=err==null?o.person.getNameString()+" assigned to "+m.getShipName()+".":err;}pickShip=null;pickDept=null;}
  }
  if(ui!=null){rememberScroll();ui.updateUIForItem(this);}
 }

 /** Full row selection, with slot hit areas delegated to their assignment controls. */
 static class ShipRow implements CustomUIPanelPlugin {
  PositionAPI pos;final boolean selected;final float slotsX,slot;final Runnable select;
  ShipRow(boolean selected,float slotsX,float slot,Runnable select){this.selected=selected;this.slotsX=slotsX;this.slot=slot;this.select=select;}
  public void positionChanged(PositionAPI p){pos=p;}public void advance(float a){}public void buttonPressed(Object id){}
  public void renderBelow(float alpha){if(!selected||pos==null)return;GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);try{GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);GL11.glColor4f(.3f,.8f,.7f,.2f*alpha);GL11.glRectf(pos.getX(),pos.getY(),pos.getX()+pos.getWidth(),pos.getY()+pos.getHeight());}finally{GL11.glPopAttrib();}}
  public void render(float alpha){}
  boolean slotAt(float x,float y){if(pos==null)return false;float localX=x-pos.getX(),localY=y-pos.getY(),bottom=(pos.getHeight()-slot)/2;for(int i=0;i<Department.values().length;i++){float start=slotsX+i*(slot+4);if(localX>=start&&localX<=start+slot&&localY>=bottom&&localY<=bottom+slot)return true;}return false;}
  public void processInput(List<InputEventAPI> events){if(pos==null)return;for(InputEventAPI e:events)if(e.isLMBDownEvent()&&e.getX()>=pos.getX()&&e.getX()<=pos.getX()+pos.getWidth()&&e.getY()>=pos.getY()&&e.getY()<=pos.getY()+pos.getHeight()&&!slotAt(e.getX(),e.getY())){e.consume();select.run();break;}}
 }

 /** One department slot: coloured outline, "+" when empty, white outline when it is a valid target. */
 static class SlotPlugin implements CustomUIPanelPlugin {
  private PositionAPI pos;private final Color color;private final Department dept;private final Role role;private final boolean empty,target,selected;private final Runnable click;
  SlotPlugin(Department d,Role r,boolean target,boolean selected,Runnable click){dept=d;role=r;color=d.color;this.empty=r==null;this.target=target;this.selected=selected;this.click=click;}
  public void positionChanged(PositionAPI p){pos=p;}public void advance(float a){}public void renderBelow(float a){}public void buttonPressed(Object id){}
  public void render(float alpha){if(pos==null)return;float x=pos.getX(),y=pos.getY(),w=pos.getWidth(),h=pos.getHeight();
   GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);try{GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);
    if(empty){GL11.glColor4f(color.getRed()/255f,color.getGreen()/255f,color.getBlue()/255f,.14f*alpha);GL11.glRectf(x,y,x+w,y+h);}
    GL11.glColor4f(color.getRed()/255f,color.getGreen()/255f,color.getBlue()/255f,(empty?.55f:1f)*alpha);GL11.glLineWidth(2f);GL11.glBegin(GL11.GL_LINE_LOOP);GL11.glVertex2f(x,y);GL11.glVertex2f(x+w,y);GL11.glVertex2f(x+w,y+h);GL11.glVertex2f(x,y+h);GL11.glEnd();
    
    if(target||selected){GL11.glColor4f(1f,1f,1f,alpha);GL11.glLineWidth(3f);GL11.glBegin(GL11.GL_LINE_LOOP);GL11.glVertex2f(x-2,y-2);GL11.glVertex2f(x+w+2,y-2);GL11.glVertex2f(x+w+2,y+h+2);GL11.glVertex2f(x-2,y+h+2);GL11.glEnd();}
   }finally{GL11.glPopAttrib();}
   if(empty)Icons.draw(Icons.dept(dept),x+w/2,y+h/2,w*.58f,color,.6f*alpha);
   }

  public void processInput(List<InputEventAPI> events){if(pos==null)return;for(InputEventAPI e:events){if(e.isLMBDownEvent()&&e.getX()>=pos.getX()&&e.getX()<=pos.getX()+pos.getWidth()&&e.getY()>=pos.getY()&&e.getY()<=pos.getY()+pos.getHeight()){e.consume();click.run();break;}}}
 }
}



