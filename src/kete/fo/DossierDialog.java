package kete.fo;
import java.util.*;
import org.json.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.ui.*;
import java.awt.Color;
import org.lwjgl.input.Keyboard;
/** Shared by the bar delegate, objective marker and Intel return encounter. */
public class DossierDialog implements InteractionDialogPlugin {
 final String who;final boolean atSite;InteractionDialogAPI dialog;DossierTrial trial;String lastError="";boolean confirmSurrender;MarketAPI origin;Runnable closed,barExit;
 public DossierDialog(String who,boolean atSite){this.who=who;this.atSite=atSite;}
 public void init(InteractionDialogAPI d){dialog=d;show();}
 void line(String text){dialog.getTextPanel().addPara(text);}void option(String label,String id){dialog.getOptionPanel().addOption(label,id);}
 boolean here(){DossierCrew.Record r=DossierCrew.record(who);return atSite&&r.site!=null&&!r.site.isExpired()&&dialog.getInteractionTarget()==r.site;}
 void show(){DossierCrew.Definition d=DossierCrew.def(who);DossierCrew.Record r=DossierCrew.record(who);dialog.getOptionPanel().clearOptions();dialog.getVisualPanel().showPersonInfo(DossierCrew.officer(who)==null?DossierCrew.create(who).person:DossierCrew.officer(who).person,true);
  if(!lastError.isEmpty()){line(lastError);lastError="";}
  if(confirmSurrender){line("Handing Zadie over ends this recruitment permanently. She will not join your crew.");option("Hand Zadie over","confirmSurrender");option("Keep protecting her","cancelSurrender");}
  else if(r.refused)line("This recruitment was declined. The commission is closed.");
  else if(r.joined)line("This specialist is already in your Command Crew roster.");
  else if(DossierMissions.ready(who)){JSONArray lines=d.data.optJSONArray("recruitLines");if(r.recruitLine<lines.length()){line(lines.optString(r.recruitLine));option("Continue","talk");}else{line("Signature: "+d.signature+". "+d.effect);line("Normal advancement and salary apply. Assign the officer from reserve through Command Crew."+(who.equals("calder_duo")?" Darius and Rhea always serve together in one Engineering position.":""));option("Welcome them aboard","join");}}
  else if(!r.accepted){line(d.intro);line("Signature: "+d.signature+". "+d.effect);boolean combat=hasCombat(d);dialog.getTextPanel().addPara("Difficulty: "+(combat?"Moderate - combat or a simulator trial":"Easy - exploration and assistance"),combat?new Color(235,185,70):new Color(100,235,125));int supplies=0;for(int i=0;i<d.stages.length();i++)supplies+=d.stages.optJSONObject(i).optInt("supplies",0);line(d.stages.length()+" stage(s); no deadline. Required operation supplies: "+supplies+(combat&&!who.equals("selka_marr")&&!who.equals("kira_voss")?". Optional safe passage costs 5,000 credits.":"."));option("Accept the commission","start");}
  else if(here()){JSONObject step=DossierMissions.stage(who);if(step==null)line("This objective is already complete. Check its mission Intel.");else{line(step.optString("title"));line(step.optString("objective"));String action=step.optString("action");if(action.equals("trial")&&!r.battleWon)option("Begin the simulator trial","trial");else if(action.equals("battle")&&!r.battleWon){option("Approach the opposing fleet","battle");if(DossierMissions.canNegotiate(who))option("Arrange safe passage - 5,000 credits","pay");if(who.equals("zadie_kwon")){if(!r.clientFeeAsked)option("Protect Zadie for a 2,000-credit fee on joining","charge");option("Consider surrendering Zadie","surrender");}}else option("Carry out this stage"+(step.optInt("supplies",0)>0?" - "+step.optInt("supplies")+" supplies":""),"complete");}}
  else line("Continue at the marked destination. This commission's Intel entry has its current objective and map button.");
  option("Leave / continue later","leave");dialog.getOptionPanel().setShortcut("leave",Keyboard.KEY_ESCAPE,false,false,false,true);
 }
 static boolean hasCombat(DossierCrew.Definition d){for(int i=0;i<d.stages.length();i++){String a=d.stages.optJSONObject(i).optString("action");if(a.equals("battle")||a.equals("trial"))return true;}return false;}
 public void optionSelected(String label,Object value){String id=String.valueOf(value);DossierCrew.Record r=DossierCrew.record(who);
  if(id.equals("leave")){if(trial!=null){trial.cleanup();trial=null;}if(barExit!=null)barExit.run();else dialog.dismiss();if(closed!=null)closed.run();return;}
  if(id.equals("cancelSurrender"))confirmSurrender=false;
  else if(id.equals("confirmSurrender")&&confirmSurrender&&here()){confirmSurrender=false;DossierMissions.surrender(who);}
  else if(id.equals("start")&&!r.accepted){if(!DossierMissions.start(who,origin))lastError="No suitable destination is available. The offer remains open.";}
  else if(id.equals("talk")&&DossierMissions.ready(who)){r.recruitLine=Math.min(r.recruitLine+1,DossierCrew.def(who).data.optJSONArray("recruitLines").length());}
  else if(id.equals("join"))DossierMissions.recruit(who);
  else if(id.equals("complete")&&here()){if(!DossierMissions.completeStage(who,dialog.getInteractionTarget()))lastError="The stage is not ready, or you lack its supplies. No resources or progress were lost.";}
  else if(id.equals("pay")&&here()){if(!DossierMissions.negotiate(who))lastError="Safe passage is unavailable or you lack 5,000 credits.";}
  else if(id.equals("charge")&&here()&&who.equals("zadie_kwon")&&DossierMissions.canNegotiate(who)){r.clientFeeAsked=true;lastError="Zadie agrees to pay 2,000 credits once she reaches safety and joins.";}
  else if(id.equals("surrender")&&here()&&who.equals("zadie_kwon")&&DossierMissions.canNegotiate(who))confirmSurrender=true;
  else if(id.equals("battle")&&here()){CampaignFleetAPI enemy=DossierMissions.opposition(who);if(enemy==null)lastError="The intercept cannot be prepared yet. Your commission remains open.";else{dialog.dismiss();if(closed!=null)closed.run();Global.getSector().getCampaignUI().showInteractionDialog(enemy);return;}}
  else if(id.equals("trial")&&here()&&DossierMissions.stage(who)!=null&&"trial".equals(DossierMissions.stage(who).optString("action"))&&!r.battleWon){DossierTrial attempt=new DossierTrial();BattleCreationContext context=attempt.prepare(r.site);if(context!=null){trial=attempt;dialog.startBattle(context);return;}attempt.cleanup();lastError="The simulator cannot prepare its combatants yet. The trial remains open.";}
  show();
 }
 public void backFromEngagement(EngagementResultAPI result){if(trial==null)return;trial.cleanup();trial=null;if(result!=null&&result.didPlayerWin()){DossierCrew.record(who).battleWon=true;lastError="Kira accepts the completed trial. Continue the objective to receive her offer.";}else lastError="Kira offers another attempt. No campaign ships were used in the trial.";show();}
 public void optionMousedOver(String s,Object o){}public void advance(float a){}public Object getContext(){return null;}public Map<String,MemoryAPI> getMemoryMap(){return null;}
}
