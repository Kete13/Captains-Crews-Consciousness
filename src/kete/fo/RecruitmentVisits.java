package kete.fo;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.listeners.ColonyInteractionListener;
import com.fs.starfarer.api.util.Misc;
/** All generic station/bar/contact/hub channels share one persistent offer. UI reads never roll. */
public class RecruitmentVisits implements ColonyInteractionListener {
 public static void install(){ActivityRecruitment.migrate();Global.getSector().getListenerManager().removeListenerOfClass(RecruitmentVisits.class);Global.getSector().getListenerManager().addListener(new RecruitmentVisits(),true);}
 static boolean physical(MarketAPI market){return physical(market,Global.getSector().getCampaignUI().getCurrentInteractionDialog());}
 static boolean physical(MarketAPI market,InteractionDialogAPI dialog){if(!Plugin.marketAllowed(market)||!Plugin.fleetReady())return false;CampaignFleetAPI fleet=Global.getSector().getPlayerFleet();SectorEntityToken entity=market.getPrimaryEntity();if(entity==null||dialog==null||dialog.getInteractionTarget()==null||dialog.getInteractionTarget().getActivePerson()!=null||dialog.getInteractionTarget().getMarket()!=market||entity.getContainingLocation()!=fleet.getContainingLocation())return false;return Misc.getDistance(fleet,entity)<=Math.max(250,entity.getRadius()+fleet.getRadius()+100);}
 public static void onDialog(InteractionDialogAPI dialog){MarketAPI market=dialog==null||dialog.getInteractionTarget()==null?null:dialog.getInteractionTarget().getMarket();if(physical(market,dialog))visit(market);}
 public void reportPlayerOpenedMarket(MarketAPI market){
 try{if(physical(market))visit(market);
 }catch(Throwable lhFail){Safe.fail("RecruitmentVisits.reportPlayerOpenedMarket:14",lhFail);}
}
 static RecruitmentData.Visit visit(MarketAPI market){if(!Plugin.marketAllowed(market))return null;RecruitmentData.State state=RecruitmentData.state();RecruitmentData.Visit old=state.visits.get(market.getId());if(old!=null&&(!old.people.isEmpty()||Global.getSector().getClock().getElapsedDaysSince(old.timestamp)<RecruitmentSettings.revisit()))return old;
  RecruitmentData.Visit next=new RecruitmentData.Visit();next.sequence=old==null?1:old.sequence+1;next.timestamp=Global.getSector().getClock().getTimestamp();state.visits.put(market.getId(),next);state.qualifyingVisits++;Random random=new Random(Events.rollSeed(Plugin.state().recruitmentSeed,"station-visit:"+market.getId()+":"+next.sequence));if(random.nextDouble()<RecruitmentSettings.stationChance()){next.bar=true;next.people.add(Plugin.generate(market.getFaction(),random,"bar:"+market.getId()));state.stationOffers++;}return next;
 }
 public static List<Plugin.Officer> pool(MarketAPI market){if(market==null)return Collections.emptyList();RecruitmentData.Visit visit=RecruitmentData.state().visits.get(market.getId());return visit==null?Collections.emptyList():visit.people;}
 static List<Plugin.Officer> channelPool(String key){MarketAPI market=null;if(key.startsWith("market:")||key.startsWith("bar:")){if(Global.getSector().getEconomy()!=null)market=Global.getSector().getEconomy().getMarket(key.substring(key.indexOf(':')+1));}else market=Plugin.currentMarket();return pool(market);}
 public static boolean bar(MarketAPI market){RecruitmentData.Visit visit=market==null?null:RecruitmentData.state().visits.get(market.getId());return visit!=null&&!visit.people.isEmpty();}
 public static List<Plugin.Officer> offers(){List<Plugin.Officer> result=new ArrayList<Plugin.Officer>();for(RecruitmentData.Visit visit:RecruitmentData.state().visits.values())result.addAll(visit.people);return result;}
 public static List<Plugin.Officer> legacy(){List<Plugin.Officer> result=new ArrayList<Plugin.Officer>();Set<String> ids=new HashSet<String>();for(Map.Entry<String,Plugin.Pool> entry:Plugin.state().pools.entrySet())if(generic(entry.getKey()))for(Plugin.Officer officer:entry.getValue().people)if(ids.add(officer.person.getId()))result.add(officer);return result;}
 static boolean generic(String key){return key.startsWith("market:")||key.startsWith("bar:")||key.startsWith("contact:");}
 public static void accept(String id,boolean decline){for(RecruitmentData.Visit visit:RecruitmentData.state().visits.values())for(Plugin.Officer officer:new ArrayList<Plugin.Officer>(visit.people))if(id.equals(officer.person.getId())){if(decline)visit.people.remove(officer);else Plugin.recruit(officer,visit.people);return;}for(Map.Entry<String,Plugin.Pool> entry:Plugin.state().pools.entrySet())if(generic(entry.getKey()))for(Plugin.Officer officer:new ArrayList<Plugin.Officer>(entry.getValue().people))if(id.equals(officer.person.getId())){if(decline)entry.getValue().people.remove(officer);else Plugin.recruit(officer,entry.getValue().people);return;}}
 public void reportPlayerClosedMarket(MarketAPI market){}public void reportPlayerOpenedMarketAndCargoUpdated(MarketAPI market){}public void reportPlayerMarketTransaction(PlayerMarketTransaction transaction){}
}
