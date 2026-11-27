package legendaryhulls;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.fleet.*;
import com.fs.starfarer.api.impl.campaign.fleets.FleetFactoryV3;
import com.fs.starfarer.api.util.Misc;
public final class GroupMissions {
 private GroupMissions(){}
 static void line(InteractionDialogAPI d,int who,String text){if(d.getVisualPanel()!=null)d.getVisualPanel().showPersonInfo(LegendRecruitment.person(who),true);d.getTextPanel().addPara(CaptainRoster.NAMES[who]+": "+text);}
 static void opt(InteractionDialogAPI d,String label,String id){d.getOptionPanel().addOption(label,id);}
 static void msg(String s){Global.getSector().getCampaignUI().addMessage(s);}
 public static boolean show(int i,LegendState s,InteractionDialogAPI d,boolean port){
  if(HeroGroups.group(i)<0)return false;
  if(s.phase==LegendState.RETURN&&port)s.phase=LegendState.READY;
  if(s.phase==LegendState.AVAILABLE){
   if(i==41){line(d,41,"Our employer issued a bounty and a kill order for the same five ships.");line(d,44,"I am the one they found first. Help me get the others out.");}

   d.getTextPanel().addPara(CaptainRoster.INTRO[i]);
   if(i==29){line(d,29,"We stole the black ledger. Then we found our own names in it.");line(d,30,"The archive is an identification register. Destroying it will not erase the mining corporation's financial evidence.");line(d,31,"Three ships. One job. Everyone gets a way out.");if(LegendRecruitment.recruited(2)){line(d,2,"Your authorisation code was on the order to kill my survivors.");line(d,29,"Yes. I refused it. That is why they are hunting us too.");}}
   if(i==32){line(d,32,"We lost the campaign. We do not have to lose these people.");line(d,33,"I can keep one transport standing. Help me keep the rest.");line(d,34,"My wings will cover the evacuation. Three attack waves, not one clean fight.");}
   if(i==35){line(d,35,"Routine freight. We would appreciate a routine escort.");line(d,36,"The manifest is accurate in all legally convenient respects.");line(d,37,"There are children in the cargo section. Stop calling it freight.");line(d,38,"And a device in hold four. We should discuss that before anyone inspects us.");}
   if(i==39){line(d,39,"Please listen to both of us. The station has learned to imitate my voice.");line(d,40,"I can distinguish her. Most of the time.");line(d,39,"Keep both ships intact. We do not yet know what losing one would do to the other.");}
   MissionDifficulty.show(d.getTextPanel(),i);d.getTextPanel().addPara(HeroGroups.reward(i));opt(d,"Accept the shared commission (no deadline)","accept");
  }else if(s.phase>=LegendState.READY){
   if(HeroGroups.allRecruited(i))d.getTextPanel().addPara("Every surviving member of "+HeroGroups.name(i)+" has joined your fleet.");
   else{d.getTextPanel().addPara("The shared commission is complete. Each captain can join now and adds an officer slot. No additional mission is required.");for(int member:HeroGroups.members(i))if(!LegendRecruitment.recruited(member)&&!LegendRecruitment.state(member).departed&&!(i==41&&LegendRecruitment.state(member).betrayed))opt(d,"Recruit "+CaptainRoster.NAMES[member]+" with "+HeroCampaign.NAME[member],"group_recruit_"+member);}
  }else d.getTextPanel().addPara(LegendRecruitment.instructions(i));
  opt(d,"Leave; keep the group contact available","leave");return true;
 }
 public static boolean objective(int i,LegendState s,InteractionDialogAPI d){
  if(HeroGroups.group(i)<0)return false;
  if(s.phase!=LegendState.ACTIVE)return false;
  if(i==41)return CrowsMission.objective(s,d);
  if(s.opposition!=null){d.getTextPanel().addPara("The marked opposition still controls this stage. Retreat does not complete it.");if(i==32)d.getTextPanel().addPara("Deploy at least one named evacuation transport and keep a deployed transport alive.");if(i==39)d.getTextPanel().addPara("Deploy both First Voice and Second Voice. Neither may be disabled or destroyed.");opt(d,"Engage the marked fleet","engage");}
  else if(i==29){if(s.records==0)opt(d,"Decode the corporate contract and trace the archive","group_decode");else if(s.records==1){line(d,30,"Archive located. The recovery fleet is waiting outside.");opt(d,"Attack the corporate data facility with the Ledger team","fight");}else if(s.records==2){line(d,31,"The guns are quiet. Let us finish the paperwork.");opt(d,"Destroy the identification archive and its local backups","group_purge");}}
  else if(i==32){if(s.records==0){line(d,32,"The first wave is approaching. Our transports must deploy with us.");opt(d,"Prepare two evacuation transports and defend against wave one","group_evac_begin");}else if(s.records<4){line(d,33,"Still here. They are coming around again.");opt(d,"Defend against pirate wave "+s.records,"fight");}else opt(d,"Authorise the surviving transports to evacuate","group_evac_finish");}
  else if(i==35){if(s.records==0){line(d,38,"The device is unpowered, but its owners can trace the containment unit.");opt(d,"Keep the device under seal and begin escorting the convoy","group_convoy_keep");opt(d,"Jettison the device and begin escorting the convoy","group_convoy_drop");}else if(!together(s)){d.getTextPanel().addPara("Bring the convoy here. Both fleets must be in this location and within 1000 units of the marked rendezvous.");}else if(s.records==1){line(d,35,"A patrol sweep. We can drift past on emergency manoeuvring fuel.");opt(d,"Run the dark approach (20 fuel)","group_patrol");}else if(s.records==2){line(d,36,"The inspector wants a bond. Thirty thousand credits, and nobody opens a passenger compartment.");opt(d,"Pay the inspection bond (30000 credits)","group_customs");}else if(s.records==3){line(d,37,"Drive signatures behind us. This is not a routine escort anymore.");opt(d,"Hold off the pursuit while the convoy stays clear","fight");}else if(s.records==4)opt(d,"Confirm safe passage and release the convoy to its destination","group_safe");}
  else if(i==39){if(s.records==0){line(d,40,"The diagnostic is real. The silence after it is not.");opt(d,"Recover the neural diagnostic","group_diagnostic");}else if(s.records==1){line(d,39,"Both of us must fly. Please keep us together.");opt(d,"Deploy both experimental vessels and break the quarantine","fight");}else if(s.records==2){line(d,39,"We can disconnect the station. Not each other.");line(d,40,"For the first time, that distinction is ours to make.");opt(d,"Sever the station's coercive uplink","group_unlink");}}
  opt(d,"Leave for now","leave");return true;
 }
 public static boolean act(String id,int i,LegendState s,InteractionDialogAPI d){
  if(i==41&&CrowsMission.act(id,s,d))return true;
  if(HeroGroups.group(i)<0||!id.startsWith("group_"))return false;
  if(id.startsWith("group_recruit_")){int who;try{who=Integer.parseInt(id.substring(14));}catch(NumberFormatException ex){return true;}if(HeroGroups.lead(who)!=i||s.phase<LegendState.READY)return true;if(!LegendRecruitment.recruit(who))d.getTextPanel().addPara(LegendRecruitment.atHeroLimit()&&!LegendRecruitment.recruited(who)?"You already command the maximum number of notable captains your settings allow ("+LegendRecruitment.heroLimit()+").":"This captain has already joined or is not ready to join.");else{line(d,who,LegendRecruitment.state(who).joinedUnassigned?"My ship and I are ready. Let us make this work.":"My ship and I are ready. Let us make this work.");ledgerMeeting(d);LegendReturnBarEvent.refresh();}return true;}
  if(s.phase!=LegendState.ACTIVE||s.opposition!=null)return true;
  CargoAPI cargo=Global.getSector().getPlayerFleet().getCargo();
  if(i==29&&id.equals("group_decode")&&s.records==0){s.records=1;move(s,i,"Corporate Identification Archive");line(d,30,"Recovered the address. Their recovery fleet has the same one.");}
  else if(i==29&&id.equals("group_purge")&&s.records==2){s.records=3;line(d,29,"No more names in their book. Keep Rook's financial evidence; it was never stored here.");LegendRecruitment.returned(i);}
  else if(i==32&&id.equals("group_evac_begin")&&s.records==0){s.records=1;s.convoyAlive=2;line(d,34,"Two transports ready. Fight the first wave, then return here for the next.");}
  else if(i==32&&id.equals("group_evac_finish")&&s.records==4){line(d,33,"Last transport clear. Now we can leave.");LegendRecruitment.returned(i);}
  else if(i==35&&(id.equals("group_convoy_keep")||id.equals("group_convoy_drop"))&&s.records==0){s.deviceKept=id.equals("group_convoy_keep");s.records=1;makeConvoy(s);move(s,i,"Patrol Evasion Checkpoint");line(d,35,"Convoy moving. Stay with us through the checkpoints.");}
  else if(i==35&&id.equals("group_patrol")&&s.records==1&&together(s)){if(cargo.getFuel()<20){d.getTextPanel().addPara("You need 20 fuel. Nothing is taken.");return true;}cargo.removeFuel(20);s.records=2;move(s,i,"Customs Inspection Rendezvous");line(d,36,"The patrol never acquired us. Customs will be less accommodating.");}
  else if(i==35&&id.equals("group_customs")&&s.records==2&&together(s)){if(cargo.getCredits().get()<30000){d.getTextPanel().addPara("You need 30000 credits. Nothing is paid.");return true;}cargo.getCredits().subtract(30000);s.records=3;SectorEntityToken old=s.objective;SectorEntityToken marker=MissionMarkers.create(Global.getSector().getHyperspace(),i,"Ghost Convoy Hyperspace Exit",false);marker.setFixedLocation(old.getStarSystem().getLocation().x+500,old.getStarSystem().getLocation().y+300);marker.getMemoryWithoutUpdate().set(LegendRecruitment.ENTITY,i);marker.addTag("lh_captain_objective");Misc.makeImportant(marker,"lh_job_35");s.objective=marker;LegendRecruitment.remove(old);line(d,38,s.deviceKept?"The containment beacon has attracted a heavier pursuit fleet. We kept it; now we cover the consequences.":"Jettisoning the device weakened their interest, not their orders. We still have pursuers.");}
  else if(i==35&&id.equals("group_safe")&&s.records==4&&together(s)){removeConvoy(s);s.records=5;LegendRecruitment.returned(i);}
  else if(i==39&&id.equals("group_diagnostic")&&s.records==0){s.records=1;line(d,39,"The diagnostic confirms the station is controlling the connection. We need to get through its guards.");}
  else if(i==39&&id.equals("group_unlink")&&s.records==2){s.records=3;LegendRecruitment.returned(i);}
  return true;
 }
 static void move(LegendState s,int i,String name){SectorEntityToken old=s.objective;s.objective=LegendRecruitment.beacon(old.getStarSystem(),i,name,false);LegendRecruitment.remove(old);LegendRecruitment.discover(i);}
 static boolean together(LegendState s){CampaignFleetAPI p=Global.getSector().getPlayerFleet();return s.escort!=null&&FinalEscort.close(p,s.objective,1000)&&FinalEscort.close(s.escort,s.objective,1000);}
 static void makeConvoy(LegendState s){
  removeConvoy(s);CampaignFleetAPI fleet=FleetFactoryV3.createEmptyFleet("independent","The Ghost Convoy",null);
  for(int m:HeroGroups.members(35)){FleetMemberAPI ship=Global.getFactory().createFleetMember(FleetMemberType.SHIP,HeroCampaign.HERO[m]+"_Standard");ship.setShipName(HeroCampaign.NAME[m]);ship.setCaptain(LegendRecruitment.person(m));ship.getRepairTracker().setCR(0.7f);ship.getCrewComposition().setCrew(ship.getMaxCrew());fleet.getFleetData().addFleetMember(ship);}
  fleet.getMemoryWithoutUpdate().set("$lh_checked_v1",true);fleet.getMemoryWithoutUpdate().set("$ignoreOtherFleets",true);fleet.getMemoryWithoutUpdate().set("$ignoredByOtherFleets",true);s.objective.getContainingLocation().addEntity(fleet);fleet.setLocation(s.objective.getLocation().x+100,s.objective.getLocation().y);fleet.addAssignment(FleetAssignment.FOLLOW,Global.getSector().getPlayerFleet(),100000,"following the convoy escort");s.escort=fleet;
 }
 static void removeConvoy(LegendState s){if(s.escort!=null){for(FleetMemberAPI m:s.escort.getFleetData().getMembersListCopy())m.setCaptain(null);LegendRecruitment.remove(s.escort);s.escort=null;}}
 public static void advance(){LegendState s=LegendRecruitment.state(35);if(s.phase==LegendState.ACTIVE&&s.records>0&&(s.escort==null||s.escort.isExpired()||s.escort.getFleetData().getMembersListCopy().isEmpty())){s.records=0;LegendRecruitment.remove(s.opposition);s.opposition=null;removeConvoy(s);if(s.objective!=null&&s.objective.getStarSystem()==null){StarSystemAPI sys=LegendRecruitment.chooseSystem();if(sys!=null){LegendRecruitment.remove(s.objective);s.objective=LegendRecruitment.beacon(sys,35,"Replacement Convoy Rendezvous",false);}}msg("The Ghost Convoy was lost. The commission remains open; return to the rendezvous to organise another attempt.");}}
 static Set<String> ids(List<FleetMemberAPI> list){Set<String> out=new HashSet<String>();if(list!=null)for(FleetMemberAPI m:list)out.add(m.getId());return out;}
 public static boolean won(int i,EngagementResultAPI result){
  if(i==41)return CrowsMission.won(result);
  if(HeroGroups.group(i)<0)return false;LegendState s=LegendRecruitment.state(i);
  if(i==32||i==39){EngagementResultForFleetAPI own=result.getWinnerResult();Set<String> lost=ids(own.getDestroyed());lost.addAll(ids(own.getDisabled()));Set<String> deployed=ids(own.getDeployed());deployed.addAll(ids(own.getRetreated()));deployed.addAll(lost);
   if(i==32){int living=0,fielded=0;try{Global.getLogger(GroupMissions.class).info("Ironbound wave "+s.records+" result: transports="+(s.groupTransports==null?"none":""+s.groupTransports.size())+", deployed="+deployed.size()+", lost="+lost.size());}catch(Throwable ignored){}if(s.groupTransports!=null)for(FleetMemberAPI m:s.groupTransports){if(!lost.contains(m.getId()))living++;if(deployed.contains(m.getId())&&!lost.contains(m.getId()))fielded++;}if(living==0||fielded==0){s.records=0;s.convoyAlive=2;msg("Evacuation attempt failed: a deployed civilian transport must survive each wave. The commission remains open for a new attempt.");return true;}s.convoyAlive=living;s.records++;}
   else{boolean safe=s.groupGuests!=null&&s.groupGuests.size()==2; if(s.groupGuests!=null)for(FleetMemberAPI m:s.groupGuests)if(lost.contains(m.getId())||!deployed.contains(m.getId()))safe=false;if(!safe){s.records=1;msg("Quarantine attempt incomplete: both experimental ships must deploy and survive without being disabled. Return to the station to retry.");return true;}s.records=2;}
  }else s.records=i==29?2:4;
  msg(HeroGroups.name(i)+": battle stage complete. Return to the marked objective for the next step.");LegendRecruitment.discover(i);return true;
 }
 public static String instructions(int i,LegendState s){String t=CaptainText.TASK[i].replace("{where}",LegendRecruitment.where(i,s));return t+" Current stage: "+s.records+".";}
 public static String[][] slots(int i){
  if(i==41)return CrowsMission.slots();
  int stage=LegendRecruitment.state(i).records;
  if(i==29)return new String[][]{{"eagle_Balanced"},{"medusa_Attack","hammerhead_Balanced"},{"hammerhead_Balanced"},{"wolf_Assault"},{"wolf_Assault"}};
  if(i==32){if(stage==1)return new String[][]{{"enforcer_Balanced"},{"hammerhead_Balanced"},{"lasher_Assault"},{"lasher_Assault"}};if(stage==2)return new String[][]{{"eagle_Balanced"},{"enforcer_Balanced"},{"wolf_Assault"},{"lasher_Assault"}};return new String[][]{{"dominator_Assault"},{"eagle_Balanced"},{"enforcer_Balanced"},{"hammerhead_Balanced"},{"lasher_Assault"}};}
  if(i==35)return LegendRecruitment.state(i).deviceKept?new String[][]{{"eagle_Balanced"},{"hammerhead_Balanced"},{"wolf_Assault"},{"wolf_Assault"}}:new String[][]{{"hammerhead_Balanced"},{"enforcer_Balanced"},{"wolf_Assault"}};
  return new String[][]{{"brilliant_Standard"},{"fulgent_Standard"},{"fulgent_Standard"},{"lumen_Standard"},{"lumen_Standard"}};
 }
 public static void ledgerMeeting(InteractionDialogAPI d){Map<String,Object> data=Global.getSector().getPersistentData();if(!LegendRecruitment.recruited(2)||!LegendRecruitment.recruited(29)||Boolean.TRUE.equals(data.get("lh_ledgers_reconciled")))return;line(d,2,"You still owe those people.");line(d,29,"I know. Keep the account open.");data.put("lh_ledgers_reconciled",true);}
}
