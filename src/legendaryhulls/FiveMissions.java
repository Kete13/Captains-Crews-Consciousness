package legendaryhulls;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
/** Explicit stages on persisted records; never completes on a retreat or a relay revisit. */
public final class FiveMissions {
 private FiveMissions(){}
 public static boolean isNew(int i){return i>=24&&i<29;}
 private static void para(InteractionDialogAPI d,String t){d.getTextPanel().addPara(t);}
 private static void opt(InteractionDialogAPI d,String t,String id){d.getOptionPanel().addOption(t,id);}
 public static boolean show(int i,LegendState s,InteractionDialogAPI d){
  if(!isNew(i))return false;
  para(d,CaptainText.SITE[i]);
  if(s.opposition!=null){para(d,"Hostile ships still control the approach. A retreat leaves the commission active.");opt(d,"Engage the marked opposition","engage");}
  else if(i==24){if(s.records==0)opt(d,"Recover the sealed log (awakens the custodians)","five_log");else if(s.records==2){para(d,"The custodians are gone. The record identifies every victim. Publish their names, or preserve their families' privacy by sealing the archive. Reznik accepts either decision.");opt(d,"Publish the victims' names","five_publish");opt(d,"Seal the identities in Reznik's custody","five_seal");}}
  else if(i==25){if(s.records==2)opt(d,"Open the transport and free Flint's bonded crew","five_free");else opt(d,"Fight beside Widowmaker","fight");}
  else if(i==26){if(s.records==0){opt(d,"Buy out the salvage claim (45000 credits)","five_buy_claim");opt(d,"Fight beside The Carrion King","fight");}else if(s.records==2)opt(d,"Supply rescue crews (30 supplies, 10 heavy machinery)","five_rescue");}
  else if(i==27){if(s.records<3)opt(d,"Silence this transmitter and trace the next uplink","five_silence");else if(s.records==4)opt(d,"Erase the pursuit network's tracking archive","five_erase");else opt(d,"Fight beside The Quietus","fight");}
  else if(i==28){if(s.records==2)opt(d,"Fuel the evacuation shuttles (20 fuel)","five_evacuate");else opt(d,"Break the prison convoy with Saint of Ashes","fight");}
  opt(d,"Leave for now","leave");return true;
 }
 /** Only this hook moves new battle jobs beyond the battle phase. */
 public static boolean won(int i){
  if(!isNew(i))return false;LegendState s=LegendRecruitment.state(i);
  s.records=i==27?4:2;
  Global.getSector().getCampaignUI().addMessage(CaptainRoster.NAMES[i]+": opposition defeated. Return to the marked relay to finish the objective.");LegendRecruitment.discover(i);return true;
 }
 public static String instructions(int i,LegendState s){
  if(s.records==2){if(i==24)return "Return to "+LegendRecruitment.where(i,s)+" and choose whether to publish or seal the recovered log.";if(i==25)return "Return to "+LegendRecruitment.where(i,s)+" and free the bonded crew.";if(i==26)return "Return to "+LegendRecruitment.where(i,s)+" with 30 supplies and 10 heavy machinery to finish the rescue.";if(i==28)return "Return to "+LegendRecruitment.where(i,s)+" with 20 fuel to evacuate the prisoners.";}
  if(i==27&&s.records==4)return "Return to "+LegendRecruitment.where(i,s)+" and erase the tracking archive.";
  return CaptainText.TASK[i].replace("{where}",LegendRecruitment.where(i,s));
 }
 public static boolean act(String id,int i,LegendState s,InteractionDialogAPI d){
  if(!isNew(i)||!id.startsWith("five_")||s.phase!=LegendState.ACTIVE)return false;
  CargoAPI cargo=Global.getSector().getPlayerFleet().getCargo();
  if(id.equals("five_log")&&i==24&&s.records==0&&s.opposition==null){s.dataCore=true;s.records=1;para(d,"The recovered log describes a failed crew-memory experiment. Machine custodians power up to prevent its removal.");LegendRecruitment.spawnEnemy(i);}
  else if((id.equals("five_publish")||id.equals("five_seal"))&&i==24&&s.records==2&&s.opposition==null){s.archiveResolved=true;s.dataCore=false;s.records=id.equals("five_publish")?3:4;para(d,s.records==3?"You transmit the names to independent public archives. The dead can finally be identified.":"You seal the record for the victims' families. Reznik takes responsibility for its safekeeping.");LegendRecruitment.returned(i);}
  else if(id.equals("five_free")&&i==25&&s.records==2&&s.opposition==null){s.records=3;para(d,"The transport opens. Flint checks every survivor against her roster and gives them passage out of bonded service.");LegendRecruitment.returned(i);}
  else if(id.equals("five_buy_claim")&&i==26&&s.records==0&&s.opposition==null){if(cargo.getCredits().get()<45000){para(d,"You need 45000 credits. Nothing is paid.");return true;}cargo.getCredits().subtract(45000);s.records=2;para(d,"The gang signs away its claim. Pike's rescue crews can approach the wrecks, but still need cutting equipment and supplies.");}
  else if(id.equals("five_rescue")&&i==26&&s.records==2&&s.opposition==null){if(cargo.getSupplies()<30||cargo.getCommodityQuantity("heavy_machinery")<10){para(d,"You need 30 supplies and 10 heavy machinery. Nothing is taken.");return true;}cargo.removeSupplies(30);cargo.removeCommodity("heavy_machinery",10);s.records=3;para(d,"Cutters reach the sealed compartments. The last survivors come out wrapped in Pike's spare pressure blankets.");LegendRecruitment.returned(i);}
  else if(id.equals("five_silence")&&i==27&&s.records<3&&s.opposition==null){s.records++;if(s.records<3){SectorEntityToken old=s.objective;s.objective=LegendRecruitment.beacon(old.getStarSystem(),i,"Tracking Relay "+(s.records+1),false);LegendRecruitment.remove(old);para(d,"Transmitter silenced. The next relay is marked on your map.");}else{para(d,"The final transmitter goes quiet. A pursuit squadron arrives to protect the stored signatures. Dacre is ready to fight beside you.");LegendRecruitment.spawnEnemy(i);}LegendRecruitment.discover(i);}
  else if(id.equals("five_erase")&&i==27&&s.records==4&&s.opposition==null){s.records=5;para(d,"You erase the tracking signature and destroy its local backups. Dacre's engines are hers again.");LegendRecruitment.returned(i);}
  else if(id.equals("five_evacuate")&&i==28&&s.records==2&&s.opposition==null){if(cargo.getFuel()<20){para(d,"You need 20 fuel. Nothing is taken.");return true;}cargo.removeFuel(20);s.records=3;para(d,"Evacuation shuttles carry the prisoners to Ysabet's safe convoy. She stays until the last child is aboard.");LegendRecruitment.returned(i);}
  return true;
 }
}
