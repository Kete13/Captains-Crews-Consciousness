package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.ui.*;
import java.awt.Color;
import java.util.*;
public class UiHotfixTests extends BridgeCrewTests {
 public static void main(String[] args){init();reset();Plugin.Officer o=officer(Role.DAMAGE_CONTROL);o.affinity=null;ok(Affinity.trainingLine(o).isEmpty(),"no empty training line");ok(!Affinity.description(o).toLowerCase(Locale.ROOT).contains("no specialisation"),"no empty training disclaimer");o.affinity="";ok(Affinity.description(o).equals(Affinity.backgroundLine(o)),"empty and null training treated equally");
  final List<String> tokens=new ArrayList<String>();final List<Color> colors=new ArrayList<Color>();LabelAPI label=proxy(LabelAPI.class,(n,t,a)->{if(n.equals("setHighlight"))tokens.addAll(Arrays.asList((String[])a[0]));if(n.equals("setHighlightColors"))colors.addAll(Arrays.asList((Color[])a[0]));return null;});TooltipMakerAPI tip=proxy(TooltipMakerAPI.class,(n,t,a)->{if(n.equals("addPara")){ok(a.length==2,"literal percent-safe addPara overload");return label;}return null;});OfficerRow.text(tip,"Active | Inactive | +3% armour | -5% supplies",0);ok(tokens.equals(Arrays.asList("Active","Inactive","+3%","-5%")),"whole duty tokens and bonus values highlighted");ok(colors.equals(Arrays.asList(OfficerRow.ACTIVE,OfficerRow.INACTIVE,OfficerRow.BONUS,OfficerRow.BONUS)),"green active red inactive yellow bonus");
  Ship member=new Ship("hotfix_flagship",HullSize.CRUISER);o.ship=member.id;ok(OfficerRow.duty(o).equals("Active"),"assigned active duty");member.mothballed=true;ok(OfficerRow.duty(o).equals("Inactive"),"suspended inactive duty");member.mothballed=false;
  FleetMemberAPI copy=proxy(FleetMemberAPI.class,(n,t,a)->n.equals("getId")?member.id:null);ShipAPI ship=proxy(ShipAPI.class,(n,t,a)->{if(n.equals("getFleetMember"))return copy;if(n.equals("getFleetMemberId"))return member.id;if(n.equals("getMutableStats"))return member.api.getStats();return null;});
  List<EveryFrameCombatPlugin> plugins=new ArrayList<EveryFrameCombatPlugin>();List<String> statuses=new ArrayList<String>();Map<String,Object> data=new HashMap<String,Object>();data.put("kete_bridge_portraits",Boolean.TRUE);CombatEngineAPI engine=proxy(CombatEngineAPI.class,(n,t,a)->{if(n.equals("getCustomData"))return data;if(n.equals("addPlugin")){plugins.add((EveryFrameCombatPlugin)a[0]);return null;}if(n.equals("getShips"))return Collections.emptyList();if(n.equals("getPlayerShip"))return ship;if(n.equals("isUIShowingHUD"))return true;if(n.equals("maintainStatusForPlayerShip")){statuses.add((String)a[2]);return null;}return null;});
  Global.setCombatEngine(null);Link link=new Link();link.applyEffectsAfterShipCreation(ship,"test");ok(plugins.isEmpty(),"creation can occur before engine exists");Global.setCombatEngine(engine);link.advanceInCombat(ship,0);link.advanceInCombat(ship,0);ok(plugins.size()==1,"combat updates install exactly one plugin even with old boolean marker");Global.setCombatEngine(null);plugins.get(0).advance(0,Collections.emptyList());ok(Portraits.officer(ship)==o,"combat copy resolves campaign officer despite lacking captain");System.out.println("PASS: "+checks+" UI hotfix and combat registration checks");
 }
}

