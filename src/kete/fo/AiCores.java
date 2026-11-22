package kete.fo;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.campaign.econ.CommoditySpecAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import java.util.*;

/**
 * Issue #62 follow-up: install and remove physical AI cores from the Intel screen. Installing takes one core from the player's
 * cargo and makes a core captain (through the same plugin the game uses for cores, so portrait variety and modded cores apply).
 * Removing returns the core to cargo. Only automated hulls take a core: AI cores cannot captain human-crewed ships.
 */
public final class AiCores {
 private AiCores(){}
 public static class Core{public String id,name;public int count;}
 static final String[] VANILLA={"gamma_core","beta_core","alpha_core","omega_core"};

 /** Replaceable in tests. Builds the captain for a core, as the game does when you assign a core. */
 static java.util.function.Function<String,PersonAPI> factory=new java.util.function.Function<String,PersonAPI>(){
  public PersonAPI apply(String coreId){
   return com.fs.starfarer.api.util.Misc.getAICoreOfficerPlugin(coreId).createPerson(coreId,com.fs.starfarer.api.impl.campaign.ids.Factions.PLAYER,new Random());
  }
 };
 /** Replaceable in tests. Every commodity id that may be an AI core: the vanilla four, anything tagged ai_core, modded "*_core" commodities. */
 static java.util.function.Supplier<List<String>> knownIds=new java.util.function.Supplier<List<String>>(){
  public List<String> get(){
   Set<String> ids=new LinkedHashSet<String>(Arrays.asList(VANILLA));
   try{for(CommoditySpecAPI spec:Global.getSettings().getAllCommoditySpecs())if(spec.hasTag("ai_core")||spec.getId().endsWith("_core"))ids.add(spec.getId());}catch(Throwable ignored){}
   return new ArrayList<String>(ids);
  }
 };

 static CargoAPI cargo(){CampaignFleetAPI f=Global.getSector()==null?null:Global.getSector().getPlayerFleet();return f==null?null:f.getCargo();}

 /** AI cores in the player's cargo, best known first. */
 public static List<Core> available(){
  List<Core> out=new ArrayList<Core>();CargoAPI cargo=cargo();if(cargo==null)return out;
  for(String id:knownIds.get()){int n=(int)Math.floor(cargo.getCommodityQuantity(id));if(n<=0)continue;Core c=new Core();c.id=id;c.name=AiSub.coreName(id);c.count=n;out.add(c);}
  return out;
 }
 public static int count(String coreId){CargoAPI cargo=cargo();return cargo==null?0:(int)Math.floor(cargo.getCommodityQuantity(coreId));}

 static boolean automated(FleetMemberAPI m){try{return com.fs.starfarer.api.util.Misc.isAutomated(m);}catch(Throwable t){return false;}}

 /** Puts a core from cargo on the ship. Returns an error text, or null. */
 public static String install(FleetMemberAPI m,String coreId){
  if(m==null||m.isFighterWing()||m.isStation())return "Choose a ship.";
  if(coreId==null||!knownIds.get().contains(coreId))return "That is not an AI core.";
  PersonAPI current=m.getCaptain();
  if(AiSub.eligibleCore(current))return "Remove the installed "+AiSub.coreName(current.getAICoreId())+" first.";
  if(current!=null&&!current.isDefault())return "Reassign the ship's officer first: AI cores cannot captain a human-crewed ship.";
  if(!automated(m))return "Only automated ships can take an AI core.";
  CargoAPI cargo=cargo();if(cargo==null)return "No fleet.";
  if(cargo.getCommodityQuantity(coreId)<1f)return "You have no "+AiSub.coreName(coreId)+" in cargo.";
  PersonAPI person;
  try{person=factory.apply(coreId);}catch(RuntimeException e){return "That core could not be installed.";}
  if(person==null||!AiSub.eligibleCore(person))return "That core could not be installed.";
  m.setCaptain(person);cargo.removeCommodity(coreId,1f);
  syncFleet();Plugin.Sync.signatures.remove(m.getId());
  AiSub.tell("AI core: "+AiSub.coreName(coreId)+" installed on "+m.getShipName()+".");
  return null;
 }
 /** Takes the core off the ship and back into cargo. Its personality (if any) returns to the roster; subroutines are preserved. */
 public static String remove(FleetMemberAPI m){
  if(m==null||!AiSub.eligibleShip(m))return "This ship has no AI core.";
  CargoAPI cargo=cargo();if(cargo==null)return "No fleet.";
  String id=m.getCaptain().getAICoreId();
  if(AiPersonality.on(m)!=null)AiPersonality.detach(m);
  m.setCaptain(null);cargo.addCommodity(id,1f);
  syncFleet();Plugin.Sync.signatures.remove(m.getId());
  AiSub.tell("AI core: "+AiSub.coreName(id)+" removed from "+m.getShipName()+" and returned to cargo.");
  return null;
 }
 static void syncFleet(){try{Global.getSector().getPlayerFleet().getFleetData().setSyncNeeded();}catch(Throwable ignored){}}
}
