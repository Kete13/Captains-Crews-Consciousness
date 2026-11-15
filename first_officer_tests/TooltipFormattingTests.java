package kete.fo;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import lunalib.backend.ui.components.util.TooltipHelper;
import java.util.*;

/** Exercise installed LunaLib's formatter path, then real registered officer tooltips. */
public class TooltipFormattingTests extends RefitIntegrationTests {
 static class HoverUI extends UI {
  List<TooltipMakerAPI.TooltipCreator> creators=new ArrayList<TooltipMakerAPI.TooltipCreator>();List<String> rendered=new ArrayList<String>();
  @Override TooltipMakerAPI tooltip(){TooltipMakerAPI base=super.tooltip();return proxy(TooltipMakerAPI.class,(n,t,a)->{
   if(n.equals("addTooltipToPrevious")){creators.add((TooltipMakerAPI.TooltipCreator)a[0]);return null;}
   if(n.equals("addPara")){
    String text=(String)a[0];if(a.length>2){String[] args=a[a.length-1] instanceof String[]?(String[])a[a.length-1]:new String[0];text=String.format(text,(Object[])args);}rendered.add(text);
   }
   if(n.equals("addPara"))return base.addPara((String)a[0],0);
   if(n.equals("addCustom"))return a[0];
   if(n.equals("getPosition"))return position;
   return null;
  });}
 }
 static void oldPath(){HoverUI ui=new HoverUI();installUI(ui);boolean reproduced=false;try{new TooltipHelper("-5% supply maintenance",360,new String[0]).createTooltip(ui.tooltip(),false,null);}catch(FormatFlagsConversionMismatchException expected){reproduced=true;}ok(reproduced,"installed LunaLib reproduces logged % s conversion mismatch");}
 static void rows(){
  reset();HoverUI ui=new HoverUI();installUI(ui);new Ship("ship_100%_ready",HullSize.CRUISER);
  for(Role role:Role.recruitable())for(int stage=0;stage<=2;stage++){
   Plugin.Officer o=officer(role);o.advancement=stage;o.affinity="heavy";o.background="hegemony";
   for(String label:new String[]{"Recruit","Assign","Transfer","Unassign"}){
    OfficerRow.add(ui.tooltip(),o,400,"Reserve",label,"test",null,id->{});TooltipMakerAPI.TooltipCreator creator=ui.creators.get(ui.creators.size()-1);String expected=Progression.bonus(o)+"\n"+Affinity.description(o)+"\n"+FleetSupport.description(o)+"\n"+Trait.describe(o)+"\n"+Familiarity.description(o,Familiarity.member(o));
    creator.createTooltip(ui.tooltip(),false,null);ok(ui.rendered.get(ui.rendered.size()-1).equals(expected),role+" "+stage+" "+label+" hover preserves literal percentage text");ok(creator.getTooltipWidth(null)==360,"tooltip keeps requested width");
   }
   ok(ui.rendered.stream().anyMatch(text->text.toLowerCase(java.util.Locale.ROOT).startsWith("background: hegemony")),"faction background is visible in row paragraphs");ok(ui.rendered.contains("Heavy-ship specialist: +10% base bonus"),"specialisation is visible without hovering");
   OfficerRow.add(ui.tooltip(),o,400,"Reserve","Assign","test","Ship 100% unavailable: %s is literal",id->{});ui.creators.get(ui.creators.size()-1).createTooltip(ui.tooltip(),false,null);ok(ui.rendered.get(ui.rendered.size()-1).startsWith("Ship 100% unavailable: %s is literal"),"disabled action tooltip is literal too");
  }
 }
 static void afterHiring(){
  reset();HoverUI ui=new HoverUI();installUI(ui);Plugin.Officer o=officer(Role.QUARTERMASTER);Plugin.state().roster.clear();List<Plugin.Officer> pool=new ArrayList<Plugin.Officer>();pool.add(o);
  OfficerRow.add(ui.tooltip(),o,400,"Available","Recruit","hire",null,id->{});TooltipMakerAPI.TooltipCreator before=ui.creators.get(ui.creators.size()-1);before.createTooltip(ui.tooltip(),false,null);Plugin.recruit(o,pool);before.createTooltip(ui.tooltip(),false,null);
  ok(Plugin.state().roster.contains(o)&&pool.isEmpty(),"hire still moves officer into roster");ok(ui.rendered.get(ui.rendered.size()-1).contains("-2.5% monthly supply maintenance"),"hover after hiring remains safe and retains percent sign");
 }
 public static void main(String[] args){init();oldPath();rows();afterHiring();System.out.println("PASS: "+checks+" real LunaLib formatter and literal officer-hover checks");}
}

