package kete.fo;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.*;
/** Index of known commissions; undiscovered specialists are exposed only in debug mode. */
public class DossierRecruitmentBoard extends BaseIntelPlugin {
 public String getName(){return "Command Crew commissions";}
 public String getIcon(){return "graphics/ui/nc_mod_icon.png";}
 public Set<String> getIntelTags(SectorMapAPI map){Set<String> tags=super.getIntelTags(map);tags.add("Missions");return tags;}
 public boolean hasLargeDescription(){return true;}
 public void createSmallDescription(TooltipMakerAPI t,float w,float h){OfficerRow.text(t,"Open this index to view known specialist commissions and their status.",0);}
 public void createLargeDescription(CustomPanelAPI panel,float w,float h){TooltipMakerAPI t=panel.createUIElement(w-12,h,true);describe(t,w-12);panel.addUIElement(t).inTL(0,0);}
 void describe(TooltipMakerAPI t,float w){describe(t,w,null);}
 void describe(TooltipMakerAPI t,float w,CrewButtons buttons){OfficerRow.text(t,"Accepted specialist commissions stay here until resolved. Open an entry for objectives, coordinates or the final recruitment conversation.",0);int count=0;boolean debug=legendaryhulls.LegendSettings.debugMode();for(DossierCrew.Definition d:DossierCrew.DEFINITIONS){DossierCrew.Record r=DossierCrew.record(d.id);if(r.accepted){count++;OfficerRow.text(t,d.name+" - "+DossierMissionIntel.status(r),8);commissionButton(t,d.title,"open:"+d.id,w,buttons);}else if(debug&&!r.joined&&!r.refused){OfficerRow.text(t,"Debug: "+d.name,8);commissionButton(t,"Offer "+d.title,"offer:"+d.id,w,buttons);}}if(count==0)OfficerRow.text(t,"No accepted specialist commissions. Look for personal commissions in portside bars.",8);}
 private void commissionButton(TooltipMakerAPI t,String label,String id,float w,CrewButtons buttons){ButtonAPI button=t.addButton(label,id,w-10,24,3);if(buttons!=null)buttons.watch(button,id);}
 public boolean doesButtonHaveConfirmDialog(Object id){return false;}
 public void buttonPressConfirmed(Object value,final IntelUIAPI ui){String key=String.valueOf(value);int split=key.indexOf(':');if(split<0)return;String id=key.substring(split+1);if(DossierCrew.def(id)==null)return;DossierCrew.Record r=DossierCrew.record(id);if(key.startsWith("open:")&&r.accepted){DossierMissions.ensureIntel(id);CrewBoard hub=CrewHub.ensure();if(hub!=null){hub.openReport(r.intel);ui.selectItem(hub);ui.updateUIForItem(hub);}}else if(key.startsWith("offer:")&&legendaryhulls.LegendSettings.debugMode()&&!r.accepted&&!r.joined&&!r.refused&&Global.getSector().getPlayerFleet().getBattle()==null){DossierDialog encounter=new DossierDialog(id,false);encounter.closed=()->ui.updateUIForItem(CrewHub.ensure());ui.showDialog(Global.getSector().getPlayerFleet(),encounter);}}
}

