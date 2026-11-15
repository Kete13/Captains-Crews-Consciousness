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
  if("canMarket".equals(mode))return Plugin.marketAllowed(market)&&person==null;
  if("canContact".equals(mode))return Plugin.marketAllowed(market)&&Plugin.military(person);
  if("market".equals(mode)||"contact".equals(mode)){boolean contact="contact".equals(mode);if(!Plugin.marketAllowed(market)||contact&&!Plugin.military(person))return false;String key=contact?"contact:"+person.getId():"market:"+market.getId();List<Plugin.Officer> pool=Plugin.pool(key,contact&&person.getFaction()!=null?person.getFaction():market.getFaction(),contact?3:6);PersonnelDirectory.open(dialog,pool,contact?"Military officer recommendations":"First Officer directory",null,null);return true;}
  return false;
 }
}
