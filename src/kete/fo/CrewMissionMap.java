package kete.fo;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin.ArrowData;
/** Publish mission locations through the visible hub, rather than relying on hidden cards. */
final class CrewMissionMap {
 static SectorEntityToken location(BaseIntelPlugin card){if(card==null||card.isEnded())return null;SectorEntityToken target=card.getMapLocation(null);return target==null||target.isExpired()?null:target;}
 static SectorEntityToken sector(SectorEntityToken target){if(target==null)return null;if(target.getStarSystem()!=null&&target.getStarSystem().getHyperspaceAnchor()!=null)return target.getStarSystem().getHyperspaceAnchor();return target;}
 static List<SectorEntityToken> objectives(){List<SectorEntityToken> result=new ArrayList<SectorEntityToken>();Set<SectorEntityToken> seen=Collections.newSetFromMap(new IdentityHashMap<SectorEntityToken,Boolean>());for(BaseIntelPlugin card:CrewIntelView.records().values()){Set<String> tags=card.getIntelTags(null);if(tags==null||!(tags.contains("Missions")||tags.contains("Accepted")))continue;SectorEntityToken target=location(card);if(target!=null&&seen.add(target))result.add(target);}return result;}
 static List<ArrowData> routes(){List<ArrowData> result=new ArrayList<ArrowData>();if(Global.getSector()==null||Global.getSector().getPlayerFleet()==null)return result;for(SectorEntityToken target:objectives())result.add(new ArrowData(sector(Global.getSector().getPlayerFleet()),sector(target)));return result;}
 private CrewMissionMap(){}
}
