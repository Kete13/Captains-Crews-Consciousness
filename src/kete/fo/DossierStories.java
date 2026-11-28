package kete.fo;
import java.util.*;
import org.json.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
/** Choices resolve once and record their outcome; reopening a transcript never grants rewards. */
public final class DossierStories {
 public static JSONObject event(String who,String id){DossierCrew.Definition d=DossierCrew.def(who);if(d==null)return new JSONObject();for(int i=0;i<d.events.length();i++){JSONObject e=d.events.optJSONObject(i);if(id.equals(e.optString("id")))return e;}return new JSONObject();}
 static boolean buffActive(DossierCrew.Record r){return r.buff!=null&&Global.getSector().getClock().getElapsedDaysSince(r.buffStarted)<r.buffDays;}
 public static String resolve(DossierCrew.Story story,String choice){if(story==null||!DossierCrew.state().stories.contains(story)||!story.read||DossierCrew.officer(story.who)==null)return "This proposal is not available.";if(!Arrays.asList("safe","risk","decline").contains(choice))return "Choose one of the offered decisions.";if("risk".equals(choice)&&!event(story.who,story.event).optString("effect").equals("modification"))return "That choice is not available.";if(story.resolved)return "This decision has already been recorded.";DossierCrew.Record r=DossierCrew.record(story.who);JSONObject event=event(story.who,story.event);String effect=event.optString("effect");if(choice.equals("decline")){return finish(story,effect.equals("dispute")?"The disputed devices are handed back; no credits are paid.":"You decline the proposal. No resources are spent.");}
  CargoAPI cargo=Global.getSector().getPlayerFleet().getCargo();int fee=effect.equals("overclock")?1500:effect.equals("dispute")?2000:effect.equals("hand")||effect.equals("licence")?1000:effect.equals("bargain")?500:0;int supplies=effect.equals("medical")?10:effect.equals("vent")?5:0;
  if(cargo.getCredits().get()<fee||cargo.getSupplies()<supplies)return "You lack the required resources. The proposal remains open.";
  if(effect.equals("quest")){if(!DossierQuests.start(story.who,story.event))return "No expedition destination is available, or another expedition is already active. The proposal remains open.";return finish(story,"Personal expedition added to Command Crew > Recruit / promote. Three destinations, no deadline.");}
  if(fee>0)cargo.getCredits().subtract(fee);if(supplies>0)cargo.removeSupplies(supplies);Random random=DossierActivity.random(story.event);
  switch(effect){
   case "modification":r.modification=choice.equals("risk")?"risky":"tested";break;
   case "overclock":case "dissipation":buff(r,"dissipation",15);break;
   case "weapons":buff(r,"weapons",15);break;case "accuracy":buff(r,"accuracy",15);break;case "sensors":buff(r,"sensors",15);break;
   case "fuel":buff(r,"fuel",30);if(random.nextFloat()<.25f)cargo.removeFuel(Math.min(cargo.getFuel(),10));break;
   case "forgery":if(random.nextBoolean())buff(r,"sensors",15);else cargo.removeFuel(Math.min(cargo.getFuel(),10));break;
   case "topography":DossierActivity.topography(DossierCrew.def(story.who).name+" - "+event.optString("title"),5);break;
   case "lead":boolean located=(story.who.equals("nyra_sable")||story.who.equals("mei_lin_tan"))&&DossierActivity.fleetIntelligence(story.who);if(!located)located=DossierActivity.reveal(story.who,Global.getSector().getPlayerFleet(),0,random);if(!located)return finish(story,"The intelligence was examined, but no eligible undiscovered site or current hostile fleet could be located. No coordinates were invented.");break;
   case "cache":cargo.addSupplies(10);cargo.getCredits().add(500);if(random.nextFloat()<.25f)cargo.removeSupplies(Math.min(cargo.getSupplies(),5));break;
   case "materials":cargo.addCommodity("rare_metals",5);break;case "organics":cargo.addCommodity("organics",10);break;
   case "bargain":cargo.addSupplies(20);break;case "supplies":cargo.addSupplies(5);break;
   case "medical":case "morale":buff(r,"morale",15);break;default:break;
  }
  Plugin.sync(true);return finish(story,"Decision recorded. "+outcome(effect,r));
 }
 static void buff(DossierCrew.Record r,String kind,int days){r.buff=kind;r.buffStarted=Global.getSector().getClock().getTimestamp();r.buffDays=days;}
 static String outcome(String effect,DossierCrew.Record r){if(effect.equals("modification"))return "The chosen regulator configuration is active on the Calders' assigned ship.";if(Arrays.asList("overclock","dissipation","weapons","accuracy","sensors","fuel","medical","morale","forgery").contains(effect)&&buffActive(r))return "Temporary "+r.buff+" benefit active for "+r.buffDays+" days. See the signature tooltip and crew journal.";return "Resources and any coordinates are recorded in your cargo and Intel.";}
 static String finish(DossierCrew.Story story,String outcome){story.resolved=true;story.outcome=outcome;record(story);return outcome;}
 public static void record(DossierCrew.Story story){JSONObject e=event(story.who,story.event);Plugin.Officer officer=DossierCrew.officer(story.who);if(officer==null)return;JSONArray lines=e.optJSONArray("lines");if(lines==null)return;List<String> text=new ArrayList<String>(),portraits=new ArrayList<String>();for(int i=0;i<lines.length();i++){String line=lines.optString(i);text.add(line);portraits.add(DossierStoryDialog.speakerPortrait(story.who,line));}List<String> people=CrewHistory.participants(text,CrewHistory.id(officer));Plugin.Officer other=DossierCrew.officer(e.optString("requires"));if(other!=null&&!people.contains(CrewHistory.id(other)))people.add(CrewHistory.id(other));CrewHistory.Entry entry=CrewHistory.add("dossier-conversation:"+story.event,"conversation",e.optString("title"),people,text,portraits,true);if(entry!=null&&story.resolved&&story.outcome!=null&&!entry.lines.contains(story.outcome)){entry.lines.add(story.outcome);entry.portraits.add(DossierCrew.portrait(story.who));}}
 public static void describe(com.fs.starfarer.api.ui.TooltipMakerAPI t,Plugin.Officer officer,float width,CrewButtons buttons){String who=DossierCrew.id(officer);if(officer!=null&&who==null)return;for(int i=0;i<DossierCrew.state().stories.size();i++){DossierCrew.Story story=DossierCrew.state().stories.get(i);if(legendaryhulls.CaptainConversations.intelVisible()&&DossierCrew.officer(story.who)!=null&&(who==null||who.equals(story.who)||who.equals(event(story.who,story.event).optString("requires")))&&(!story.read||!story.resolved))CrewButtons.add(buttons,t,(story.read?"Open proposal: ":"NEW: ")+event(story.who,story.event).optString("title"),"roster:dossierStory:"+i,width-14,24,5);}if(who!=null){DossierCrew.Record r=DossierCrew.record(who);if(DossierCrew.buffActive(r))OfficerRow.text(t,"Personal benefit: "+r.buff+" for "+Math.max(0,r.buffDays-(int)Global.getSector().getClock().getElapsedDaysSince(r.buffStarted))+" more days.",5);if(r.modification!=null)OfficerRow.text(t,"Calder regulator configuration: "+r.modification,5);if(r.safeguard)OfficerRow.text(t,"Mara's Safeguard is active.",5);if(r.quest!=null)OfficerRow.text(t,"Active personal quest: "+event(who,r.quest).optString("title")+". Objective and map are under Recruit / promote.",5);}}
 private DossierStories(){}
}

