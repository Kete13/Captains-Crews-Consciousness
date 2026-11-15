package kete.fo;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.input.InputEventAPI;
import java.util.*;

public class SeniorOfficerTests extends RefitIntegrationTests {
 static InputEventAPI wheel(int direction){return proxy(InputEventAPI.class,(n,t,a)->{if(n.equals("isMouseScrollEvent"))return true;if(n.equals("getEventValue"))return direction;if(n.equals("getX")||n.equals("getY"))return 5;return null;});}
 static void scrolling(){
  reset();UI ui=new UI();installUI(ui);List<Plugin.Officer> officers=new ArrayList<Plugin.Officer>();for(int i=0;i<20;i++)officers.add(officer(Role.values()[i%16]));
  List<String> drawn=new ArrayList<String>();OfficerScrollList list=new OfficerScrollList(ui.tooltip(),400,OfficerRow.STEP*5,officers,0,(parent,o,w)->drawn.add(o.person.getId()));
  ok(list.visibleRows()==5&&drawn.size()==5,"five compact rows visible in a 400 pixel viewport");
  list.processInput(Collections.singletonList(wheel(-1)));list.advance(0);ok(list.first()==1&&drawn.get(drawn.size()-1).equals(officers.get(5).person.getId()),"wheel scroll exposes next officer without pagination");
  list.scrollRows(100);list.advance(0);ok(list.first()==15&&drawn.get(drawn.size()-1).equals(officers.get(19).person.getId()),"scroll reaches last roster entry");
  list.processInput(Collections.singletonList(wheel(1)));list.advance(0);ok(list.first()==14,"wheel scrolls back up");
  InputEventAPI drag=proxy(InputEventAPI.class,(n,t,a)->{if(n.equals("isLMBDownEvent"))return true;if(n.equals("getX"))return 395;if(n.equals("getY"))return (int)(OfficerRow.STEP*5);return null;});
  list.processInput(Collections.singletonList(drag));list.advance(0);ok(list.first()==0,"scrollbar jump reaches top");
  list.dispose();list.processInput(Collections.singletonList(wheel(-1)));ok(list.first()==0,"disposed scroll list ignores input");
  ok(!ui.scrollers.contains(true),"scrolling does not add a native input-trapping scroller");
 }
 static SectorEntityToken entity(String id){return proxy(SectorEntityToken.class,(n,t,a)->n.equals("getId")||n.equals("getName")?id:n.equals("hasSalvageXP")?true:null);}
 static void recruitment(){
  reset();new Ship("explorer",HullSize.CRUISER);Plugin.migrate(Plugin.state());Events events=new Events();Plugin.promotionChance=1;
  SectorEntityToken wreck=entity("wreck");CargoAPI loot=proxy(CargoAPI.class,(n,t,a)->null);InteractionDialogAPI dialog=proxy(InteractionDialogAPI.class,(n,t,a)->n.equals("getInteractionTarget")?wreck:null);
  events.reportAboutToShowLootToPlayer(loot,dialog);events.reportExtraSalvageShown(wreck);events.reportSpecialCargoGainedFromRecoveredDerelict(loot,dialog);
  ok(Plugin.state().promotions.size()==1,"overlapping salvage hooks generate only one offer");
  events.reportEntityDiscovered(wreck);events.reportEntityDiscovered(wreck);ok(Plugin.state().promotions.size()==2,"discovery rolls once separately from salvage");
  PlanetAPI planet=proxy(PlanetAPI.class,(n,t,a)->n.equals("getId")||n.equals("getName")?"planet":null);events.reportPlayerSurveyedPlanet(planet);events.reportPlayerSurveyedPlanet(planet);ok(Plugin.state().promotions.size()==3,"completed survey rolls only once");
  CampaignFleetAPI otherFleet=proxy(CampaignFleetAPI.class,(n,t,a)->n.equals("getId")?"enemy":null);events.reportExtraSalvageShown(otherFleet);ok(Plugin.state().promotions.size()==3,"battle fleet loot excluded from salvage roll");
  Plugin.promotionChance=0;events.reportExtraSalvageShown(entity("failed"));Plugin.promotionChance=1;events.reportExtraSalvageShown(entity("failed"));ok(Plugin.state().promotions.size()==3,"failed roll persists and cannot be retried");
  events.reportExtraSalvageShown(entity("four"));events.reportExtraSalvageShown(entity("five"));events.reportExtraSalvageShown(entity("six"));ok(Plugin.state().promotions.size()==6,"independent event recommendations are not discarded by a five-offer cap");
  Plugin.state().promotions.clear();events.reportExtraSalvageShown(entity("six"));ok(Plugin.state().promotions.isEmpty(),"completed activities do not become repeatable after offers are cleared");
  Plugin.promotionChance=.0625f;int successes=0;for(int i=0;i<16000;i++)if(new Random(Events.rollSeed(91821,"salvage:"+i)).nextFloat()<Plugin.promotionChance)successes++;
  ok(successes>850&&successes<1150,"deterministic recruitment distribution is near one in sixteen: "+successes+"/16000");
  long seed=Plugin.state().recruitmentSeed;Plugin.migrate(Plugin.state());ok(seed==Plugin.state().recruitmentSeed,"reload migration preserves recruitment randomness");
 }
 static void directory(){
  reset();UI ui=new UI();installUI(ui);List<Plugin.Officer> candidates=new ArrayList<Plugin.Officer>();Plugin.Officer candidate=officer(Role.SCIENCE);Plugin.state().roster.clear();candidates.add(candidate);
  List<String> messages=new ArrayList<String>();TextPanelAPI text=proxy(TextPanelAPI.class,(n,t,a)->{if(n.equals("addPara"))messages.add(String.valueOf(a[0]));return null;});InteractionDialogAPI dialog=proxy(InteractionDialogAPI.class,(n,t,a)->n.equals("getTextPanel")?text:null);
  PersonnelDirectory directory=new PersonnelDirectory(dialog,candidates,"Senior officers",null,null);directory.createCustomDialog(ui.panel(directory),null);
  ok(ui.images.contains(candidate.person.getPortraitSprite()),"recruitment directory displays candidate portrait");
  realClick(ui,lastLuna(ui,"Recruit"));directory.advance(0);ok(Plugin.state().roster.contains(candidate)&&candidates.isEmpty(),"directory recruitment moves candidate into roster");
  ok(!messages.isEmpty(),"recruitment confirmation survives closing directory");directory.customDialogConfirm();
 }
 public static void main(String[] args){init();scrolling();recruitment();directory();System.out.println("PASS: "+checks+" scrolling, event and recruitment-directory checks");}
}
