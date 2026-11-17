package kete.fo;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;

/** Historical origin snapshots contain IDs and names only, never live faction/market references. */
public final class OfficerOrigin {
 private OfficerOrigin(){}
 static boolean player(FactionAPI faction){return faction!=null&&(faction.isPlayerFaction()||"player".equals(faction.getId())||(Global.getSector()!=null&&Global.getSector().getPlayerFaction()!=null&&Objects.equals(faction.getId(),Global.getSector().getPlayerFaction().getId())));}
 public static void prepare(Plugin.Officer officer,FactionAPI faction){
  if(officer==null||officer.originResolved)return;
  if(officer.originPendingPlayer||"player".equals(officer.background)||player(faction)||Affinity.eventRecruit(officer)){
   officer.originPendingPlayer=true;officer.background="independent";
  }
 }
 public static void freeze(Plugin.Officer officer){
  Plugin.State state=Plugin.state();String id=officer==null||officer.person==null?"unknown":officer.person.getId();
  freeze(officer,new Random(Events.rollSeed(state==null?0:state.recruitmentSeed,"officer-origin:"+id)));
 }
 static void freeze(Plugin.Officer officer,Random random){
  if(officer==null||officer.originResolved)return;
  FactionAPI original=Global.getSector()==null?null:Global.getSector().getFaction(officer.background);
  prepare(officer,original);
  if(!officer.originPendingPlayer){
   officer.originFactionId=officer.background==null?"independent":officer.background;
   officer.originFactionName=original!=null?name(original):Affinity.labels.containsKey(officer.originFactionId)?Affinity.labels.get(officer.originFactionId):officer.originFactionId;
   officer.originResolved=true;return;
  }
  Map<String,List<MarketAPI>> markets=markets(false);
  List<MarketAPI> independent=markets.get("independent");
  List<String> friendly=new ArrayList<String>();
  FactionAPI player=Global.getSector()==null?null:Global.getSector().getPlayerFaction();
  for(String id:markets.keySet()){
   FactionAPI faction=Global.getSector().getFaction(id);
   if(!"independent".equals(id)&&faction!=null&&player!=null&&faction.isAtWorst(player,RepLevel.FRIENDLY))friendly.add(id);
  }
  Collections.sort(friendly);
  boolean hasIndependent=independent!=null&&!independent.isEmpty();String chosen=null;
  if(hasIndependent&&!friendly.isEmpty())chosen=random.nextInt(100)<25?"independent":friendly.get(random.nextInt(friendly.size()));
  else if(hasIndependent)chosen="independent";
  else if(!friendly.isEmpty())chosen=friendly.get(random.nextInt(friendly.size()));
  else if(!markets.isEmpty())chosen=pickFaction(markets,random);
  if(chosen==null){markets=markets(true);if(!markets.isEmpty())chosen=pickFaction(markets,random);}
  if(chosen!=null){
   List<MarketAPI> choices=markets.get(chosen);MarketAPI market=choices.get(random.nextInt(choices.size()));
   officer.originFactionId=chosen;officer.originFactionName=name(market.getFaction());
   officer.originMarketId=market.getId();officer.originMarketName=market.getName();
  }else{
   // Some custom starts have no non-player markets. Never invent an extant market or a Player origin.
   officer.originFactionId="independent";officer.originFactionName="Independent";officer.originMarketName="Unrecorded port";
  }
  officer.background=officer.originFactionId;if(officer.person!=null)officer.person.setFaction(officer.originFactionId);officer.originPendingPlayer=false;officer.originResolved=true;
  CrewHistory.created(officer);
 }
 static String pickFaction(Map<String,List<MarketAPI>> markets,Random random){List<String> ids=new ArrayList<String>(markets.keySet());Collections.sort(ids);return ids.get(random.nextInt(ids.size()));}
 static String name(FactionAPI faction){if(faction==null)return "Independent";if("independent".equals(faction.getId()))return "Independent";String name=faction.getDisplayName();return name==null||name.trim().isEmpty()?faction.getId():name;}
 static Map<String,List<MarketAPI>> markets(boolean fallback){
  Map<String,List<MarketAPI>> result=new TreeMap<String,List<MarketAPI>>();
  if(Global.getSector()==null||Global.getSector().getEconomy()==null)return result;
  for(MarketAPI market:Global.getSector().getEconomy().getMarketsCopy()){
   if(market==null||market.getFaction()==null||market.getId()==null||market.getName()==null||player(market.getFaction())||market.isPlanetConditionMarketOnly())continue;
   if(!fallback&&!Plugin.marketAllowed(market))continue;
   String id=market.getFaction().getId();if(id==null||id.trim().isEmpty())continue;
   List<MarketAPI> choices=result.get(id);if(choices==null){choices=new ArrayList<MarketAPI>();result.put(id,choices);}choices.add(market);
  }
  for(List<MarketAPI> choices:result.values())Collections.sort(choices,(a,b)->a.getId().compareTo(b.getId()));
  return result;
 }
 public static String display(Plugin.Officer officer){
  if(officer.originResolved){String faction=officer.originFactionName==null?"Independent":officer.originFactionName;return officer.originMarketName==null?faction:faction+" ("+officer.originMarketName+")";}
  return officer.originPendingPlayer||"player".equals(officer.background)?"Origin confirmed on recruitment":null;
 }
}
