package kete.fo;

import java.util.*;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.comm.*;
import legendaryhulls.*;

/** Exercise the root Intel callback used by the engine, without any button polling. */
public class NativeUpgradeCallbackTests extends CrewHubTests {
 static void nativeCallback(){
  resetHub();SectorAPI before=Global.getSector();SettingsAPI settings=Global.getSettings();
  IntelManagerAPI manager=proxy(IntelManagerAPI.class,(n,t,a)->{
   if(n.equals("getIntel")){List<IntelInfoPlugin> result=new ArrayList<IntelInfoPlugin>();for(IntelInfoPlugin card:cards)if(((Class)a[0]).isInstance(card))result.add(card);return result;}
   if(n.equals("addIntel")){cards.add((IntelInfoPlugin)a[0]);return null;}return null;
  });
  Global.setSector(proxy(SectorAPI.class,(n,t,a)->n.equals("getIntelManager")?manager:DossierRecruitmentTests.invoke(before,n,t,a)));
  Global.setSettings(proxy(SettingsAPI.class,(n,t,a)->n.equals("createCustom")?panel(((Number)a[0]).floatValue(),((Number)a[1]).floatValue(),(CustomUIPanelPlugin)a[2],null):DossierRecruitmentTests.invoke(settings,n,t,a)));
  try{
   HeroUpgrades.Record pending=new HeroUpgrades.Record(2);pending.phase=HeroUpgradeProgress.REQUEST;pending.requestPresented=true;pending.intel=new HeroUpgradeIntel(2);HeroUpgrades.records().put(2,pending);cards.add(pending.intel);
   CrewBoard board=CrewHub.ensure();board.openReport(pending.intel);
   board.createLargeDescription(panel(1200,800,null),1200,800);
   ok(nativeButtons.containsKey("contact"),"Selected upgrade exposes the native contact action");
   // This is the engine's BaseIntelPlugin callback, NOT clickNative/advance.
   board.buttonPressConfirmed("contact",ui);
   buttons.clear();nativeButtons.clear();plugins.clear();labels.clear();
   board.createLargeDescription(panel(1200,800,null),1200,800);
   ok(nativeButtons.containsKey("upgrade:later"),"Root native contact callback reaches the selected upgrade conversation");
   ok(labels.stream().anyMatch(s->s.contains("No matching donor")),"Conversation is actually displayed after the callback");
   board.buttonPressConfirmed("upgrade:later",ui);
   buttons.clear();nativeButtons.clear();plugins.clear();labels.clear();
   board.createLargeDescription(panel(1200,800,null),1200,800);
   ok(nativeButtons.containsKey("contact")&&!nativeButtons.containsKey("upgrade:later"),"Native follow-up actions reach the same selected report");
   ok(pending.phase==HeroUpgradeProgress.REQUEST&&pending.requestPresented,"Native callback roundtrip preserves existing mission state");
  }finally{Global.setSector(before);Global.setSettings(settings);cards.clear();}
 }
 public static void main(String[] args){try{setup();nativeCallback();System.out.println("PASS: "+checks+" native root-Intel upgrade callback checks");}catch(Exception ex){throw new RuntimeException(ex);}}
}
