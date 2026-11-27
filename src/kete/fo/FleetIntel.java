package kete.fo;

import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;

/** One active fleet: its details and orders, and a map marker at the fleet's position showing its commander's portrait. */
public class FleetIntel extends BaseIntelPlugin{
 final String fleetId;private final Set<String> fullHistory=new HashSet<String>();
 FleetIntel(String fleetId){this.fleetId=fleetId;}
 FleetCommand.Fleet fleet(){return FleetCommand.get(fleetId);}
 public boolean isHidden(){return !FleetCommand.enabled()||fleet()==null||!fleet().shownActive();}
 public boolean hasSmallDescription(){return true;}
 public boolean hasLargeDescription(){return false;}
 public boolean isEnded(){return false;}
 public boolean isEnding(){return false;}
 /** Prefixed so the fleets sort together in the Intel list rather than among everything else alphabetically. */
 public String getName(){FleetCommand.Fleet f=fleet();return prefix(f)+": "+(f==null?"unknown":f.name);}
 /** "Active explorer fleet", and later "Active trader fleet" and so on, so each kind of fleet groups together. A fleet you direct yourself is just "Active fleet". */
 static String prefix(FleetCommand.Fleet f){return f!=null&&f.auto()&&f.role!=null&&!f.role.isEmpty()?"Active "+f.role.toLowerCase()+" fleet":"Active fleet";}
 /** The commander's portrait, so the map marker and list entry show who leads the fleet. */
 public String getIcon(){FleetCommand.Fleet f=fleet();return f!=null&&f.commanderPortrait!=null&&!f.commanderPortrait.isEmpty()?f.commanderPortrait:FleetCommandIntel.defaultIcon();}
 public Set<String> getIntelTags(SectorMapAPI map){Set<String> tags=super.getIntelTags(map);tags.add(FleetCommandIntel.SECTION);return tags;}
 /** Where the fleet is right now; the map marks this. */
 public SectorEntityToken getMapLocation(SectorMapAPI map){
  try{
   FleetCommand.Fleet f=fleet();if(f==null)return null;
   // In contact the marker follows the fleet; otherwise it sits where the fleet was last reported, never at its real position.
   if(FleetComms.CONNECTED.equals(f.link)||!f.known.any){FleetCommand.Handle h=FleetCommand.world.find(fleetId);return h!=null&&h.alive()?h.token():null;}
   return f.known.locId==null?null:FleetCommand.world.markerAt(f.known.locId,f.known.x,f.known.y);
  }catch(RuntimeException e){return null;}
 }
 public void createIntelInfo(TooltipMakerAPI info,ListInfoMode mode){
  FleetCommand.Fleet f=fleet();info.addPara(getName(),Misc.getBasePlayerColor(),0f);
  if(f!=null)info.addPara(FleetCommandIntel.statusText(f)+" - "+f.commanderName,Misc.getGrayColor(),2f);
 }
 public void createSmallDescription(TooltipMakerAPI t,float w,float h){
  FleetCommand.Fleet f=fleet();if(f==null){t.addPara("This fleet no longer exists.",Misc.getGrayColor(),6f);return;}
  FleetCommandIntel.describe(t,f,f.shownActive(),fullHistory);
 }
 public void buttonPressConfirmed(Object id,IntelUIAPI ui){
  if(FleetCommandIntel.press(id,ui,this,fullHistory,null))ui.updateUIForItem(this);
 }
}
