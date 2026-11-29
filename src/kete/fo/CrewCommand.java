package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.impl.campaign.rulecmd.BaseCommandPlugin;
import com.fs.starfarer.api.util.Misc.Token;
import java.util.*;
public class CrewCommand extends BaseCommandPlugin {
 public boolean execute(String rule,InteractionDialogAPI dialog,List<Token> params,Map<String,MemoryAPI> memory){if(dialog==null||params.isEmpty())return false;String mode=params.get(0).getString(memory);SectorEntityToken target=dialog.getInteractionTarget();MarketAPI market=target==null?null:target.getMarket();PersonAPI person=target==null?null:target.getActivePerson();
  if("canDebug".equals(mode))return Plugin.debugOfficerRecruitment&&market!=null;
  if("debug".equals(mode)&&Plugin.debugOfficerRecruitment&&market!=null){DebugRecruitment debug=new DebugRecruitment(dialog.getPlugin(),memory);dialog.setPlugin(debug);debug.init(dialog);return true;}
  if("canContact".equals(mode))return Plugin.marketAllowed(market)&&Plugin.military(person);
  if("contact".equals(mode)){if(!Plugin.marketAllowed(market)||!Plugin.military(person))return false;List<Plugin.Officer> pool=Plugin.pool("contact:"+person.getId(),person.getFaction()!=null?person.getFaction():market.getFaction(),3);PersonnelDirectory.open(dialog,pool,"Military officer recommendations",null,null);return true;}
  return false;
 }
}
