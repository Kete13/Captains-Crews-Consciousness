package kete.fo;
import java.lang.reflect.Field;
import java.util.*;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.converters.*;
import com.thoughtworks.xstream.io.*;
import com.thoughtworks.xstream.io.xml.DomDriver;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
/** Runs the real shipped bar class through XStream; no game UI or native graphics required. */
public class BarSaveSerializationTests {
 static int checks,traversals;
 static void check(boolean condition,String message){checks++;if(!condition)throw new AssertionError(message);}
 public static class CampaignFixture {
  public List<Object> barEvents=new ArrayList<Object>();
  public DossierCrew.State commissions=new DossierCrew.State();
  public Plugin.State crew=new Plugin.State();
 }
 static Field encounter()throws Exception{Field f=DossierBar.class.getDeclaredField("encounter");f.setAccessible(true);return f;}
 static XStream serializer(){
  XStream x=new XStream(new DomDriver());
  x.allowTypesByWildcard(new String[]{"kete.fo.**","java.util.**","java.lang.**"});
  // A live encounter must never be visited. The baseline build hits this converter.
  x.registerConverter(new Converter(){
   public boolean canConvert(Class type){return DossierDialog.class.isAssignableFrom(type);}
   public void marshal(Object value,HierarchicalStreamWriter writer,MarshallingContext context){traversals++;throw new AssertionError("Save traversed live DossierDialog: runtime UI can enter the campaign");}
   public Object unmarshal(HierarchicalStreamReader reader,UnmarshallingContext context){throw new AssertionError("Save attempted to restore a live encounter");}
  },XStream.PRIORITY_VERY_HIGH);
  return x;
 }
 public static void main(String[] args)throws Exception{
  DossierBar used=new DossierBar();DossierDialog live=new DossierDialog("unit_k47_patch",false);
  // A proxy represents the renderer-facing dialog; invoking it would require a running game.
  live.dialog=(InteractionDialogAPI)java.lang.reflect.Proxy.newProxyInstance(InteractionDialogAPI.class.getClassLoader(),new Class[]{InteractionDialogAPI.class},(p,m,a)->{throw new AssertionError("Renderer-facing UI accessed during save");});
  live.barExit=()->{throw new AssertionError("UI callback accessed during save");};
  encounter().set(used,live);
  CampaignFixture fixture=new CampaignFixture();fixture.barEvents.add(used);
  DossierCrew.Record mission=new DossierCrew.Record();mission.accepted=true;mission.stage=1;mission.recruitLine=3;mission.battleWon=true;
  fixture.commissions.records.put("unit_k47_patch",mission);fixture.commissions.barOffers.put("test-market","month:unit_k47_patch");
  Plugin.Officer officer=new Plugin.Officer();officer.role=Role.REPAIRS;officer.ship="retained-ship-id";officer.crewCaptain="retained-captain-id";officer.advancement=2;officer.familiarityModel=1;officer.serviceDays=new HashMap<String,Float>();officer.serviceDays.put("retained-captain-id",150f);fixture.crew.roster.add(officer);
  XStream x=serializer();String xml=x.toXML(fixture);
  check(traversals==0,"serializer skips live encounter");
  check(!xml.contains("encounter")&&!xml.contains("DossierDialog")&&!xml.contains("barExit")&&!xml.contains("proxy"),"no encounter, dialog or callback graph serialized");
  check(xml.contains("unit_k47_patch")&&xml.contains("retained-ship-id"),"legitimate mission and assignment data retained");
  CampaignFixture restored=(CampaignFixture)x.fromXML(xml);DossierBar restoredBar=(DossierBar)restored.barEvents.get(0);
  check(encounter().get(restoredBar)==null,"loaded bar has no live encounter");
  check(DossierBar.ID.equals(restoredBar.getBarEventId())&&restoredBar.isAlwaysShow(),"loaded bar identity and availability preserved");
  restoredBar.optionSelected("stale click","leave");check(!restoredBar.isDialogFinished(),"stale click without encounter is harmless");
  DossierCrew.Record active=restored.commissions.records.get("unit_k47_patch");
  check(active.accepted&&active.stage==1&&active.recruitLine==3&&active.battleWon,"active mission progress survives round trip");
  check("month:unit_k47_patch".equals(restored.commissions.barOffers.get("test-market")),"stable bar offer retained");
  Plugin.Officer retained=restored.crew.roster.get(0);
  check(retained.role==Role.REPAIRS&&retained.advancement==2&&retained.familiarityModel==1,"crew role and advancement retained");
  check("retained-ship-id".equals(retained.ship)&&"retained-captain-id".equals(retained.crewCaptain),"crew assignment retained");
  check(retained.serviceDays.get("retained-captain-id")==150f,"familiarity retained");
  used.finishEncounter();check(used.isDialogFinished()&&encounter().get(used)==null,"bar exit releases live encounter and ends event");
  check(!x.toXML(used).contains("encounter"),"completed encounter remains absent from saves");
  System.out.println("PASS: "+checks+" bar serialization and lifecycle checks");
 }
}
