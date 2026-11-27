package kete.fo;

import java.util.*;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.comm.*;
import com.fs.starfarer.api.ui.*;
import legendaryhulls.*;

/** Render the full CrewBoard, including its detached recruitment content panes. */
public class RecruitmentPaneInputTests extends CrewHubTests {
 static void registeredClick(String id){
  ok(buttons.containsKey(id),"Visible native control exists: "+id);
  ok(inputPanels.contains(buttons.get(id).api),"Its containing tooltip processes mouse input: "+id);
  // Unlike the old tests, a control on an unregistered pane is never toggled.
  clickNative(id);
 }
 static void fullBoard(){
  resetHub();SectorAPI previous=Global.getSector();SettingsAPI settings=Global.getSettings();
  IntelManagerAPI manager=proxy(IntelManagerAPI.class,(n,t,a)->{
   if(n.equals("getIntel")){List<IntelInfoPlugin> result=new ArrayList<IntelInfoPlugin>();for(IntelInfoPlugin card:cards)if(((Class)a[0]).isInstance(card))result.add(card);return result;}
   if(n.equals("addIntel")){cards.add((IntelInfoPlugin)a[0]);return null;}return null;
  });
  Global.setSector(proxy(SectorAPI.class,(n,t,a)->n.equals("getIntelManager")?manager:DossierRecruitmentTests.invoke(previous,n,t,a)));
  Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->n.equals("createCustom")?panel(((Number)a[0]).floatValue(),((Number)a[1]).floatValue(),(CustomUIPanelPlugin)a[2],null):DossierRecruitmentTests.invoke(settings,n,t,a)));
  try{
   HeroUpgrades.Record record=new HeroUpgrades.Record(2);record.phase=HeroUpgradeProgress.REQUEST;record.requestPresented=true;record.intel=new HeroUpgradeIntel(2);HeroUpgrades.records().put(2,record);cards.add(record.intel);
   CrewBoard board=CrewHub.ensure();board.openReport(record.intel);
   buttons.clear();plugins.clear();inputPanels.clear();
   board.createLargeDescription(panel(1200,800,null),1200,800);
   String index=null;for(String id:buttons.keySet())if(id.startsWith("roster:report:")&&id.contains("HeroUpgradeIntel"))index=id;
   ok(index!=null&&inputPanels.contains(buttons.get(index).api),"Recruitment index pane is registered as well as the detail pane");
   int before=updates;registeredClick("contact");ok(updates==before+1,"Visible contact dispatch refreshes the root Intel owner");
   buttons.clear();plugins.clear();inputPanels.clear();
   board.createLargeDescription(panel(1200,800,null),1200,800);
   ok(labels.stream().anyMatch(s->s.contains("No matching donor")),"Contact reveals the inline missing-donor conversation");
   registeredClick("upgrade:later");ok(record.phase==HeroUpgradeProgress.REQUEST&&record.requestPresented,"Closing conversation preserves the original request");
  }finally{Global.setSettings(settings);Global.setSector(previous);cards.clear();}
 }
 public static void main(String[] args){try{setup();fullBoard();System.out.println("PASS: "+checks+" full-board recruitment pane input checks");}catch(Exception ex){throw new RuntimeException(ex);}}
}
