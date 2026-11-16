package legendaryhulls;

import java.util.*;
import com.fs.starfarer.api.campaign.*;
import org.lwjgl.util.vector.Vector2f;

/** Run with the game API and compiled production classes; no campaign engine is emulated. */
public class MissionMarkerTests extends GroupTests {
 static class Place extends Mock {
  final List<SectorEntityToken> entities=new ArrayList<SectorEntityToken>();
  final List<String> types=new ArrayList<String>();final boolean system;
  Place(boolean system){super(system?StarSystemAPI.class:LocationAPI.class);this.system=system;
   put("getAllEntities",entities);put("getLocation",new Vector2f(100,100));
   put("addCustomEntity",new Call(){public Object run(Object[] a){types.add((String)a[2]);return add((String)a[2],(String)a[1]).proxy;}});
   put("removeEntity",new Call(){public Object run(Object[] a){entities.remove(a[0]);return null;}});
   if(system){Mock star=new Mock(PlanetAPI.class);star.put("getLocation",new Vector2f());put("getStar",star.proxy);}
  }
  Marker add(String type,String name){Marker m=new Marker(this,type,name);entities.add((SectorEntityToken)m.proxy);return m;}
 }
 static class Marker extends Mock {
  final Mem memory=new Mem();final Set<String> tags=new HashSet<String>();final Vector2f pos=new Vector2f(34,56);boolean discoverable;
  Marker(final Place place,String type,String name){super(CustomCampaignEntityAPI.class);
   put("getCustomEntityType",type);put("getName",name);put("getLocation",pos);put("getContainingLocation",place.proxy);if(place.system)put("getStarSystem",place.proxy);
   put("getMemoryWithoutUpdate",memory.proxy);put("hasTag",new Call(){public Object run(Object[] a){return tags.contains(a[0]);}});
   put("addTag",new Call(){public Object run(Object[] a){tags.add((String)a[0]);return null;}});
   put("setFixedLocation",new Call(){public Object run(Object[] a){pos.set((Float)a[0],(Float)a[1]);return null;}});
   put("isDiscoverable",new Call(){public Object run(Object[] a){return discoverable;}});put("setDiscoverable",new Call(){public Object run(Object[] a){discoverable=(Boolean)a[0];return null;}});
  }
  Marker owned(int index,boolean contact){memory.map.put(LegendRecruitment.ENTITY,index);tags.add(contact?"lh_captain_contact":"lh_captain_objective");return this;}
 }
 public static void main(String[] args){
  setup();people();Place hyper=new Place(false),sys=new Place(true);sector.put("getHyperspace",hyper.proxy).put("getAllLocations",Arrays.asList(hyper.proxy,sys.proxy));
  SectorEntityToken marker=MissionMarkers.create((LocationAPI)hyper.proxy,35,"Exit",false);
  yes(MissionMarkers.TYPE.equals(marker.getCustomEntityType())&&marker.getStarSystem()==null,"inert custom marker is valid in hyperspace");
  yes(marker.hasTag("lh_captain_objective")&&marker.getMemoryWithoutUpdate().getInt(LegendRecruitment.ENTITY)==35,"mission routing and objective tags retained");
  yes(!marker.isDiscoverable(),"accepted objective visible without discovery");
  SectorEntityToken contact=MissionMarkers.create((LocationAPI)hyper.proxy,35,"Contact",true);yes(contact.isDiscoverable()&&contact.hasTag("lh_captain_contact"),"hidden contact semantics retained");
  SectorEntityToken beacon=LegendRecruitment.beacon((StarSystemAPI)sys.proxy,35,"Rendezvous",false);yes(MissionMarkers.TYPE.equals(beacon.getCustomEntityType()),"ordinary beacon no longer creates functional comm relay");
  LegendState ghost=LegendRecruitment.state(35);ghost.phase=LegendState.ACTIVE;ghost.records=2;ghost.objective=beacon;Mock escort=new Mock(CampaignFleetAPI.class);escort.put("getLocation",beacon.getLocation()).put("getContainingLocation",sys.proxy);ghost.escort=(CampaignFleetAPI)escort.proxy;player.put("getLocation",beacon.getLocation()).put("getContainingLocation",sys.proxy);credits.set(30000);
  action(35,"group_customs");yes(ghost.records==3&&credits.get()==0,"customs advances stage and charges once");yes(ghost.objective.getContainingLocation()==hyper.proxy&&MissionMarkers.TYPE.equals(ghost.objective.getCustomEntityType()),"real Ghostrunner customs path creates inert hyperspace objective");yes(ghost.objective.getLocation().equals(new Vector2f(600,400)),"exit coordinates remain near originating system");yes(!sys.entities.contains(beacon),"old rendezvous removed on stage transition");
  Marker legacy=hyper.add("comm_relay","Legacy Ghost Exit").owned(35,false);legacy.discoverable=true;Marker unrelated=hyper.add("comm_relay","Other mod's relay");Marker missingTag=hyper.add("comm_relay","Index only");missingTag.memory.map.put(LegendRecruitment.ENTITY,35);Marker invalid=hyper.add("comm_relay","Invalid index").owned(999,false);Marker inSystem=sys.add("comm_relay","Existing system relay").owned(35,false);
  ghost.objective=(SectorEntityToken)legacy.proxy;ghost.escortStart=(SectorEntityToken)legacy.proxy;ghost.contact=(SectorEntityToken)legacy.proxy;ghost.records=4;ghost.deviceKept=true;
  yes(MissionMarkers.migrateLegacyHyperspaceRelays()==1,"only owned valid-index tagged hyperspace relay migrated");
  yes(ghost.objective!=legacy.proxy&&ghost.objective==ghost.escortStart&&ghost.contact==ghost.objective,"all stored mission references repointed consistently");
  yes(ghost.records==4&&ghost.phase==LegendState.ACTIVE&&ghost.deviceKept&&ghost.escort==escort.proxy,"mission progress, choice and convoy preserved");
  yes(ghost.objective.getLocation().equals(legacy.pos)&&ghost.objective.isDiscoverable()&&"Legacy Ghost Exit".equals(ghost.objective.getName()),"migration preserves coordinates, name and discovery flag");
  yes(!hyper.entities.contains(legacy.proxy)&&hyper.entities.contains(unrelated.proxy)&&hyper.entities.contains(missingTag.proxy)&&hyper.entities.contains(invalid.proxy)&&sys.entities.contains(inSystem.proxy),"migration neither deletes unrelated relays nor rewrites system relays");
  yes(MissionMarkers.migrateLegacyHyperspaceRelays()==0,"migration idempotent on subsequent load");
  yes(!hyper.types.contains("comm_relay")&&!sys.types.contains("comm_relay"),"no production path requested functional relay entity");
  System.out.println("PASS: "+checks+" mission marker creation, customs and migration checks");
 }
}
