package kete.fo;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;

/** Historical origin snapshots contain IDs and names only, never live faction/market references. */
public final class OfficerOrigin {
 private OfficerOrigin(){}
 static boolean player(FactionAPI faction){return faction!=null&&(faction.isPlayerFaction()||"player".equals(faction.getId())||(Global.getSector()!=null&&Global.getSector().getPlayerFaction()!=null&&Objects.equals(faction.getId(),Global.getSector().getPlayerFaction().getId())));}
 static boolean placeholder(String value){if(value==null||value.trim().isEmpty())return true;String name=value.trim().toLowerCase(Locale.ROOT);return name.equals("player")||name.equals("player faction")||name.equals("the player faction")||name.equals("player's faction")||name.equals("your faction")||name.equals("player fleet");}
 static String playerName(FactionAPI faction){String full=faction.getDisplayNameLong();if(!placeholder(full))return full;String shortName=faction.getDisplayName();return placeholder(shortName)?null:shortName;}
 static boolean needsResolution(Plugin.Officer officer){return !officer.originResolved||placeholder(officer.originFactionName);}
 public static void prepare(Plugin.Officer officer,FactionAPI faction){
  if(officer==null||officer.originResolved)return;
  if(officer.originPendingPlayer||(officer.background!=null&&placeholder(officer.background))||player(faction)||Affinity.eventRecruit(officer)){
   officer.originPendingPlayer=true;officer.background="independent";
  }
 }
 public static void freeze(Plugin.Officer officer){
  Plugin.State state=Plugin.state();String id=officer==null||officer.person==null?"unknown":officer.person.getId();
  freeze(officer,new Random(Events.rollSeed(state==null?0:state.recruitmentSeed,"officer-origin:"+id)));
 }
 static void freeze(Plugin.Officer officer,Random random){
  if(officer==null)return;if(officer.originResolved){if(!needsResolution(officer))return;FactionAPI stored=Global.getSector()==null?null:Global.getSector().getFaction(officer.originFactionId);if(player(stored)&&playerName(stored)!=null){officer.originFactionName=playerName(stored);CrewHistory.created(officer);return;}officer.originResolved=false;officer.originPendingPlayer=true;officer.background="independent";officer.originMarketId=null;officer.originMarketName=null;}
  FactionAPI original=Global.getSector()==null?null:Global.getSector().getFaction(officer.background);
  prepare(officer,original);
  if(!officer.originPendingPlayer){
   officer.originFactionId=officer.background==null?"independent":officer.background;
   officer.originFactionName=original!=null?name(original):Affinity.labels.containsKey(officer.originFactionId)?Affinity.labels.get(officer.originFactionId):officer.originFactionId;
   List<MarketAPI> ports=markets(false).get(officer.originFactionId);if(ports!=null&&!ports.isEmpty()){MarketAPI port=ports.get(random.nextInt(ports.size()));officer.originMarketId=port.getId();officer.originMarketName=port.getName();}
   officer.originResolved=true;return;
  }
  Map<String,List<MarketAPI>> markets=markets(false);
  String chosen=choose(markets,random);
  if(chosen==null){markets=markets(true);chosen=choose(markets,random);}
  if(chosen!=null){
   List<MarketAPI> choices=markets.get(chosen);MarketAPI market=choices.get(random.nextInt(choices.size()));
   officer.originFactionId=chosen;officer.originFactionName=name(market.getFaction());
   officer.originMarketId=market.getId();officer.originMarketName=market.getName();
  }else{
   // Some custom starts have no populated markets. Never invent an extant market.
   officer.originFactionId="independent";officer.originFactionName="Independent";officer.originMarketName="Unrecorded port";
  }
  officer.background=officer.originFactionId;if(officer.person!=null)officer.person.setFaction(officer.originFactionId);officer.originPendingPlayer=false;officer.originResolved=true;
  CrewHistory.created(officer);
 }
 static String choose(Map<String,List<MarketAPI>> markets,Random random){
  List<String> eligible=new ArrayList<String>();FactionAPI player=Global.getSector()==null?null:Global.getSector().getPlayerFaction();
  for(String id:markets.keySet()){FactionAPI faction=Global.getSector().getFaction(id);if(!"independent".equals(id)&&faction!=null&&player!=null&&(OfficerOrigin.player(faction)||faction.getRelationship(player.getId())>-.20f))eligible.add(id);}
  Collections.sort(eligible);boolean independent=markets.containsKey("independent")&&!markets.get("independent").isEmpty();
  if(independent&&!eligible.isEmpty())return random.nextInt(100)<25?"independent":eligible.get(random.nextInt(eligible.size()));
  if(independent)return "independent";return eligible.isEmpty()?null:eligible.get(random.nextInt(eligible.size()));
 }
 static String name(FactionAPI faction){if(faction==null)return "Independent";if(player(faction)){String configured=playerName(faction);return configured==null?"Independent":configured;}String name=faction.getDisplayNameLong();if(name==null||name.trim().isEmpty())name=faction.getDisplayName();return name==null||name.trim().isEmpty()?faction.getId():name;}
 static Map<String,List<MarketAPI>> markets(boolean fallback){
  Map<String,List<MarketAPI>> result=new TreeMap<String,List<MarketAPI>>();
  if(Global.getSector()==null||Global.getSector().getEconomy()==null)return result;
  for(MarketAPI market:Global.getSector().getEconomy().getMarketsCopy()){
   if(market==null||market.getFaction()==null||market.getId()==null||market.getName()==null||market.isPlanetConditionMarketOnly())continue;
   if(player(market.getFaction())&&playerName(market.getFaction())==null)continue;
   if(!fallback&&!Plugin.marketAllowed(market))continue;
   String id=market.getFaction().getId();if(id==null||id.trim().isEmpty())continue;
   List<MarketAPI> choices=result.get(id);if(choices==null){choices=new ArrayList<MarketAPI>();result.put(id,choices);}choices.add(market);
  }
  for(List<MarketAPI> choices:result.values())Collections.sort(choices,(a,b)->a.getId().compareTo(b.getId()));
  return result;
 }
 public static String display(Plugin.Officer officer){
  if(officer.originResolved){String faction=officer.originFactionName==null?"Independent":officer.originFactionName;return officer.originMarketName==null?faction:officer.originMarketName+" ("+faction+")";}
  return null;
 }
}
