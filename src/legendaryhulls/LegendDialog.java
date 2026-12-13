package legendaryhulls;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;
import com.fs.starfarer.api.impl.campaign.FleetInteractionDialogPluginImpl;
public class LegendDialog implements InteractionDialogPlugin {
 protected final int index;protected final boolean objective;protected InteractionDialogAPI dialog;private Runnable close;
 public LegendDialog(int i,boolean obj){index=LegendRecruitment.job(i);objective=obj;}
 public void setClose(Runnable r){close=r;}
 /** For dialogs opened from Intel: leaving must close the dialog itself, then refresh the page behind it (it never closed before, a softlock). */
 public void setClose(Runnable r,boolean dismiss){close=r;dismissOnClose=dismiss;}
 private boolean dismissOnClose;
 public void init(InteractionDialogAPI d){dialog=d;try{LegendRecruitment.discover(index);show();}catch(RuntimeException ex){kete.fo.Safe.fail("LegendDialog.init",ex);}ensureExit();}
 /** A dialog must never be left without an option: any failure above still gives a way out. */
 private boolean closed;
 private void ensureExit(){try{if(!closed&&dialog!=null&&dialog.getPlugin()==this&&!dialog.getOptionPanel().hasOptions())option("Leave","leave");}catch(RuntimeException ignored){}}
 private void say(String s){dialog.getTextPanel().addPara(s);}private void option(String s,String id){dialog.getOptionPanel().addOption(s,id);}
 private boolean atPort(){
  SectorEntityToken t=dialog.getInteractionTarget();if(t==null||t.getMarket()==null)return false;CampaignFleetAPI player=Global.getSector().getPlayerFleet();
  if(player.getContainingLocation()!=t.getContainingLocation())return false;float x=player.getLocation().x-t.getLocation().x,y=player.getLocation().y-t.getLocation().y;if(x*x+y*y>1000000f)return false;
  return !t.getMarket().isHidden()||LegendDebugBarEvent.enabledAt(t.getMarket());
 }
 private String reward(){
  String r="Reward: "+CaptainRoster.NAMES[index]+" joins your fleet, bringing "+HeroCampaign.NAME[index]+".";
  if(index==7)r="Reward: Esme Kade and Darius Holt join your fleet together, bringing "+HeroCampaign.NAME[7]+" and "+HeroCampaign.NAME[8]+".";
  return r;
 }
 protected void show(){
  LegendState s=LegendRecruitment.state(index);dialog.getOptionPanel().clearOptions();dialog.getVisualPanel().showPersonInfo(LegendRecruitment.person(index),true);
  if(objective){objective(s);return;}
  if(s.phase==LegendState.AVAILABLE)for(int n=0;n<5;n++)if(kete.fo.NamedCrew.CAPTAIN[n]==index&&kete.fo.Plugin.state()!=null&&kete.fo.NamedCrew.memo().phase[n]!=2)say("Additional crew: "+kete.fo.NamedCrew.NAME[n]+" will join as a freely assignable Command Crew member, earning "+(int)kete.fo.Plugin.salary+" credits per month.");
  if(index==7&&s.phase==LegendState.AVAILABLE){say("Esme Kade: They have our crews. We hunt this one together.");say("Darius Holt: One contract. Both ships. Nobody left in their cells.");}
  if(HeroGroups.group(index)>=0&&GroupMissions.show(index,s,dialog,atPort()))return;
  if(s.betrayed){say(index==17?"You accepted the consortium salvage payment. Sol has settled the agreement and will not join this fleet.":"Thorne surrendered under your guarantee. He will never serve under your flag.");option("Leave","leave");return;}
  if(s.rescued&&s.phase==LegendState.AVAILABLE)say("The captain survived, but their people and unfinished business still need help. They will not join anyone until that debt is settled.");
  if(s.phase==LegendState.RETURN&&atPort())s.phase=LegendState.READY;
  if(s.phase==LegendState.AVAILABLE&&LegendRecruitment.locked(index)){say(CaptainRoster.NAMES[index]+" has gone to ground. There is no answer, for now.");}
  else if(s.phase==LegendState.AVAILABLE&&index==2){say(CaptainRoster.INTRO[index]);MissionDifficulty.show(dialog.getTextPanel(),index);say(reward());say(CaptainText.ROOK_CHOICE);if(LegendRecruitment.recruited(29)){say("Octavian Rehn: That courier carries the corporation's financial evidence. I was ordered to kill its witnesses. I refused.");say("Mateo Rook: Then help me make that refusal count.");}option("Help Rook intercept the courier","accept");option("Take the corporation's payment (15000 credits; Rook's offer closes for a time)","betray");}
  else if(s.phase==LegendState.AVAILABLE){say(CaptainRoster.INTRO[index]);MissionDifficulty.show(dialog.getTextPanel(),index);say(reward());option("Take the job (no deadline)","accept");}
  else if(s.phase==LegendState.ACTIVE){say(LegendRecruitment.instructions(index));}
  else if(s.phase==LegendState.RETURN){say(LegendRecruitment.instructions(index));}
  else if(index==17&&s.phase==LegendState.READY&&!s.archiveResolved){say("Sol offers a choice: accept 100000 credits for the salvage claim, or take her and Carrion Saint into your fleet. Taking the money permanently closes recruitment.");option("Accept Sol and Carrion Saint as partners","sol_partner");option("Take 100000 credits instead of recruitment","sol_cash");}
  else if(index==14&&s.phase>=LegendState.READY&&!s.archiveResolved){say("Marr places the archive on the table. Destroy the records, or sell them to a surviving buyer for 50000 credits. She will join you either way.");option("Destroy the archive","archive_destroy");option("Sell the archive (50000 credits)","archive_sell");}
  else if(s.phase>=LegendState.READY&&CaptainText.hasItem(index)&&s.dataCore){say(CaptainText.PORT[index]);option(CaptainText.handoverOption(index),"handover");}
  else if(s.phase>=LegendState.READY){
   if(!LegendRecruitment.recruited(index)||(index==7&&!LegendRecruitment.recruited(8)))say(CaptainText.offer(index));
   if(!LegendRecruitment.recruited(index)&&!s.departed)option(index==7&&!LegendRecruitment.recruited(8)?"Ask Esme Kade and Darius Holt to join you":"Ask "+CaptainRoster.NAMES[index]+" to join you","recruit");
   if(index==7&&LegendRecruitment.recruited(7)&&!LegendRecruitment.recruited(8))option("Ask Darius Holt to join you","recruit_pair");
   if(LegendRecruitment.recruited(index)&&(index!=7||LegendRecruitment.recruited(8)))say(CaptainRoster.NAMES[index]+" is already serving in your fleet.");
  }
  option("Leave; keep the contact available","leave");
 }
 private void objective(LegendState s){
  if(s.phase!=LegendState.ACTIVE){say("This relay has nothing more for you. The captain remains available through your intel.");option("Leave","leave");return;}
  if(GroupMissions.objective(index,s,dialog))return;
  if(FiveMissions.show(index,s,dialog))return;
  if(VossMission.show(index,s,dialog))return;
  if(NinthThroneMissions.show(index,s,dialog))return;
  if(!s.dataCore)say(CaptainText.SITE[index]);
  if(index==21){if(s.records==0)option("Begin escorting Paper Tiger to the escape rendezvous","begin_escort");else say(LegendRecruitment.instructions(index));option("Leave for now","leave");return;}
  if(index==22&&!s.dataCore){option("Recover the research data core (activates the guardians)","wren_core");option("Leave for now","leave");return;}
  if(index==18&&s.records==2){say("The guards are defeated. The executive is hiding in the relay's docked shuttle.");option("Capture the executive alive","capture_executive");option("Leave for now","leave");return;}
  if(index==20&&s.records==2){say("The screening ships are gone. Korr's guns can now hold their solution on Orpheus.");option("Authorise the fortress bombardment","bombard_orpheus");option("Leave for now","leave");return;}
  if(index==19&&s.records==0){option("Recover the experimental capacitor","take_capacitor");option("Leave for now","leave");return;}
  if(index==19&&s.records==1){say("The recovery team demands 40000 credits for the capacitor.");option("Pay 40000 credits and keep the capacitor","pay_capacitor");option("Fight the recovery team","fight");option("Leave for now","leave");return;}
  if(index==12&&!s.betrayed)option("Surrender Thorne for 75000 credits (permanently forfeits recruitment)","surrender_thorne");
  if(index==6&&s.dataCore&&s.opposition==null){LegendRecruitment.spawnEnemy(6);say("The lockdown is still active. Security ships are forming up again outside the hangars.");option("Face the security fleet","engage");option("Leave for now","leave");return;}
  if(index==6&&s.opposition==null){option("Access the archive terminal (triggers the facility's security fleet)","access");option("Leave for now","leave");return;}
  if(s.opposition!=null){say("Armed ships still hold this place and must be dealt with first.");option("Engage the marked fleet","engage");option("Leave for now","leave");return;}
  if(LegendRecruitment.battleJob(index)){int cost=LegendRecruitment.settlement(index);if(cost>0)option(index==11?"Bribe the customs official ("+cost+" credits)":index==23?"Buy the armour components ("+cost+" credits)":"Pay the settlement ("+cost+" credits)","pay");option(index==0?"Take position beside Voss and engage the blockade (starts a battle)":index==1?"Break the blockade (starts a battle)":index==2?"Intercept the courier (starts a battle)":index==3?"Intercept the prison transport (starts a battle)":index==4?"Engage the automated defenders (starts a battle)":index==5?"Take position beside Valcourt and engage the rival fleet (starts a battle)":index==11?"Take the records by force (starts a battle)":index==10?"Take position beside The Ark and break the blockade (starts a battle)":index==9?"Open fire on the phase squadron (starts a battle)":index==7?"Take position beside Bloodhound and Headsman and engage (starts a battle)":"Confront them (starts a battle)","fight");}
  else if(index==4)option("Hand over 30 supplies and 10 heavy machinery","deliver");
  else if(index==10)option("Hand over 100 supplies and take the refugees aboard","deliver");
  else if(index==9)option("Retrieve the navigation record","record");
  else option("Search the debris for the missing pilots","recover");option("Leave for now","leave");
 }
 /** Puts the player straight into combat with the job's hostile fleet, as with an ordinary fleet encounter. */
 /** Opposition in a hero mission fights to the end: the AI never pulls ships out, so the objective cannot be dodged by waiting for them to flee. */
 public static FleetInteractionDialogPluginImpl.FIDDelegate noRetreat(){
  return new FleetInteractionDialogPluginImpl.BaseFIDDelegate(){
   public void battleContextCreated(InteractionDialogAPI d,com.fs.starfarer.api.combat.BattleCreationContext bcc){if(bcc!=null)bcc.aiRetreatAllowed=false;}
  };
 }
 private void beginBattle(){
  LegendState s=LegendRecruitment.state(index);
  if(s.opposition==null)LegendRecruitment.spawnEnemy(index);else if(LegendRecruitment.replenishOpposition(index))say("More ships have joined the opposition while you were away.");
  if(s.opposition==null){say("There is nothing left here to fight.");show();return;}
  if(LegendRecruitment.guestJob(index))LegendRecruitment.addGuestShip(index);
  FleetInteractionDialogPluginImpl.FIDConfig cfg=new FleetInteractionDialogPluginImpl.FIDConfig();
  cfg.showCommLinkOption=false;cfg.showEngageText=false;cfg.alwaysAttackVsAttack=true;cfg.straightToEngage=true;cfg.dismissOnLeave=true;
  cfg.pullInAllies=false;cfg.pullInEnemies=false;cfg.noSalvageLeaveOptionText="Continue";
  cfg.delegate=noRetreat();
  dialog.setInteractionTarget(s.opposition);
  FleetInteractionDialogPluginImpl plugin=new FleetInteractionDialogPluginImpl(cfg);
  dialog.setPlugin(plugin);plugin.init(dialog);
  if(LegendRecruitment.guestJob(index))LegendRecruitment.refreshGuest(index);
 }
 public void optionSelected(String text,Object value){try{handle(text,value);}catch(RuntimeException ex){kete.fo.Safe.fail("LegendDialog.optionSelected",ex);}ensureExit();}
 private void handle(String text,Object value){
  String id=String.valueOf(value);LegendState s=LegendRecruitment.state(index);CargoAPI cargo=Global.getSector().getPlayerFleet().getCargo();
  if("leave".equals(id)){closed=true;if(dismissOnClose||close==null)dialog.dismiss();if(close!=null)try{close.run();}catch(RuntimeException ex){kete.fo.Safe.fail("LegendDialog.close",ex);}return;}
  if(GroupMissions.act(id,index,s,dialog)){show();return;}
  if("surrender_thorne".equals(id)&&index==12&&objective&&s.phase==LegendState.ACTIVE){s.betrayed=true;s.phase=LegendState.READY;cargo.getCredits().add(75000f);LegendRecruitment.remove(s.opposition);s.opposition=null;LegendRecruitment.remove(s.objective);s.objective=null;say("The expedition accepts the surrender and transfers 75000 credits. Thorne will not be recruited.");show();return;}
  if(("archive_destroy".equals(id)||"archive_sell".equals(id))&&index==14&&s.phase==LegendState.READY&&!s.archiveResolved){s.archiveResolved=true;if("archive_sell".equals(id)){cargo.getCredits().add(50000f);say("The buyer pays 50000 credits. Marr burns her last copy and closes the account.");}else say("The archive burns. Marr watches until the last copy is gone.");show();return;}
  if("sol_cash".equals(id)&&index==17&&s.phase==LegendState.READY&&!s.archiveResolved){s.archiveResolved=true;s.betrayed=true;cargo.getCredits().add(100000);say("Sol transfers 100000 credits. You part on agreed terms; recruitment is closed.");show();return;}
  if("sol_partner".equals(id)&&index==17&&s.phase==LegendState.READY&&!s.archiveResolved){s.archiveResolved=true;say("You agree to a permanent partnership. Sol can join in reserve if no command is available.");show();return;}
  if("handover".equals(id)){s.dataCore=false;say(CaptainText.handoverText(index));show();return;}
  if("betray".equals(id)){cargo.getCredits().add(15000f);s.lockStamp=Global.getSector().getClock().getTimestamp();say(CaptainText.ROOK_BETRAY);Global.getSector().getCampaignUI().addMessage("You took the corporation's payment (15000 credits). Mateo Rook has gone to ground.");dialog.getOptionPanel().clearOptions();option("Continue","leave");return;}
  if("accept".equals(id)){if(!LegendRecruitment.start(index,dialog.getInteractionTarget()))say("No reachable rendezvous is available yet. Try again later.");show();return;}
  if("recruit".equals(id)||"recruit_pair".equals(id)){int who="recruit_pair".equals(id)?8:index;
   if(index==7&&who==7&&!LegendRecruitment.recruited(7)&&!LegendRecruitment.recruited(8)){
    boolean a=LegendRecruitment.recruit(7),b=LegendRecruitment.recruit(8);
    if(a||b){String both="Esme Kade and Darius Holt have joined with Bloodhound and Headsman. Each captain adds an officer slot.";say(both);say("Signature abilities: "+CaptainRoster.SIGNATURE[7]+" and "+CaptainRoster.SIGNATURE[8]+".");Global.getSector().getCampaignUI().addMessage(both);dialog.getOptionPanel().clearOptions();option("Continue","leave");return;}
    say("They cannot join right now.");show();return;
   }
   boolean ok=LegendRecruitment.recruit(who);
   if(!ok){say(LegendRecruitment.atHeroLimit()&&!LegendRecruitment.recruited(who)?"You already command the maximum number of notable captains your settings allow ("+LegendRecruitment.heroLimit()+").":"This captain has already joined, or their recruitment conditions are not yet fulfilled.");show();return;}
   String joined=LegendRecruitment.state(who).shipGranted?CaptainRoster.NAMES[who]+" has joined your fleet and taken command of "+HeroCampaign.NAME[who]+" ("+CaptainText.CLASS[who]+").":CaptainRoster.NAMES[who]+" has joined your fleet. You already own "+HeroCampaign.NAME[who]+", so no second hull is issued.";
   if(LegendRecruitment.state(who).joinedUnassigned)joined=CaptainRoster.NAMES[who]+" has joined as an unassigned captain. Their ship is available, but your captain roster is full; assign a command later.";
   {String associates=CaptainGroups.associates(who);if(associates!=null)joined+=" "+associates;}
   say(joined);{String nt=NinthThroneScenes.acceptance(who);if(nt!=null)say(nt);}GroupMissions.ledgerMeeting(dialog);say("Signature ability: "+CaptainRoster.SIGNATURE[who]+". "+CaptainRoster.EFFECT[who]);Global.getSector().getCampaignUI().addMessage(joined);
   dialog.getOptionPanel().clearOptions();
   if(index==7&&!LegendRecruitment.recruited(8))option("Ask Darius Holt to join you","recruit_pair");
   option("Continue","leave");return;}
  if(s.phase!=LegendState.ACTIVE||!objective){show();return;}
  if(FiveMissions.act(id,index,s,dialog)){show();return;}
  if(VossMission.act(id,index,s,dialog)){show();return;}
  if(NinthThroneMissions.act(id,index,s,dialog)){show();return;}
  if("begin_escort".equals(id)&&index==21){if(!FinalEscort.begin())say("The escape route cannot be established here yet. Try again later.");else say("Paper Tiger falls in behind your fleet, out of the way of the pirates. The escape rendezvous is marked in your intel; fly there and she will slip away through the jump point.");}
  else if("wren_core".equals(id)&&index==22&&!s.dataCore){s.dataCore=true;say("The core is recovered. Its final log records the loss of the entire crew. Automated guardians activate around the wreck.");LegendRecruitment.spawnEnemy(index);}
  else if("capture_executive".equals(id)&&index==18&&s.records==2){s.dataCore=true;say("The executive surrenders alive. Their testimony reveals that the employer who ordered Rask's execution is already dead. She has been chasing an empty name.");LegendRecruitment.returned(index);}
  else if("bombard_orpheus".equals(id)&&index==20&&s.records==2){s.records=3;say("Undertow fires a measured bombardment. The fortress's weapons fall silent and its garrison abandons the station. Orpheus is disabled.");LegendRecruitment.returned(index);}
  else if("take_capacitor".equals(id)&&index==19&&s.records==0){s.records=1;s.dataCore=true;say("The experimental capacitor is secured. A corporate recovery squadron arrives to contest the claim.");LegendRecruitment.spawnEnemy(index);}
  else if("pay_capacitor".equals(id)&&index==19&&s.records==1){if(cargo.getCredits().get()<40000){say("You need 40000 credits. Nothing is paid.");show();return;}cargo.getCredits().subtract(40000);LegendRecruitment.remove(s.opposition);s.opposition=null;say("The recovery team accepts payment and releases its claim.");LegendRecruitment.returned(index);}
  else if("access".equals(id)){s.dataCore=true;say(CaptainText.GHOST_ACCESS);Global.getSector().getCampaignUI().addMessage("Encrypted data core acquired. The facility's security fleet is active.");LegendRecruitment.spawnEnemy(6);}
  else if("engage".equals(id)){beginBattle();return;}
  else if("pay".equals(id)){int cost=LegendRecruitment.settlement(index);if(cost<=0||cargo.getCredits().get()<cost){say("Insufficient credits. Nothing has been paid.");show();return;}cargo.getCredits().subtract(cost);if(index==11||index==23)s.dataCore=true;say(index==11?CaptainText.QUILL_BRIBE+" "+CaptainText.DONE[index]:"The settlement is paid. "+CaptainText.DONE[index]);LegendRecruitment.returned(index);}
  else if("fight".equals(id)){LegendRecruitment.spawnEnemy(index);beginBattle();return;}
  else if("deliver".equals(id)){float supplies=index==4?30:100,machinery=index==4?10:0;
   if(cargo.getSupplies()<supplies||cargo.getCommodityQuantity("heavy_machinery")<machinery){say("The required materials are not aboard. Nothing has been taken.");show();return;}
   cargo.removeSupplies(supplies);if(machinery>0)cargo.removeCommodity("heavy_machinery",machinery);say(CaptainText.DONE[index]);LegendRecruitment.returned(index);
  }else if("record".equals(id)){s.records++;if(s.records>=3){say(CaptainText.DONE[index]);LegendRecruitment.returned(index);}else{SectorEntityToken old=s.objective;s.objective=LegendRecruitment.beacon(old.getStarSystem(),index,"Navigation relay "+(s.records+1),false);LegendRecruitment.remove(old);say("The record points to another relay in this system. Its position is now marked on your map.");}}
  else if("recover".equals(id)){say(CaptainText.DONE[index]);LegendRecruitment.returned(index);}show();
 }
 public void advance(float a){}public void optionMousedOver(String t,Object d){}public void backFromEngagement(EngagementResultAPI r){}public Object getContext(){return null;}public Map<String,MemoryAPI> getMemoryMap(){return new HashMap<String,MemoryAPI>();}
}
