package kete.fo;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import java.util.*;
import java.util.regex.*;

/** Two small improvements to a fixed specialisation, independent of recruitment. */
public final class Progression {
 private Progression(){}
 public static float factor(int stage){return 1+.1f*Math.max(0,Math.min(2,stage));}
 public static String rank(Plugin.Officer o){return o.advancement>=2?"Distinguished":o.advancement==1?"Veteran":"Experienced";}
 public static float roleFactor(FleetMemberAPI m,Role role){for(Plugin.Officer o:Plugin.active(m))if(o.role==role)return Affinity.factor(o,m);return 1;}
 private static String scaled(String text,float factor){if(factor==1)return text;Matcher matcher=Pattern.compile("\\d+(?:\\.\\d+)?").matcher(text);StringBuffer result=new StringBuffer();while(matcher.find()){float value=Float.parseFloat(matcher.group())*factor;String number=String.format(Locale.ROOT,"%.2f",value).replaceAll("0+$", "").replaceAll("\\.$","");matcher.appendReplacement(result,number);}matcher.appendTail(result);return result.toString();}
 public static String bonusAt(Plugin.Officer o,float factor){return scaled(o.role.bonus,factor);}
 public static String bonus(Plugin.Officer o){return scaled(o.role.bonus,Affinity.factor(o,Familiarity.member(o))*Familiarity.factor(o,Familiarity.member(o)));}
 public static String shortBonusAt(Plugin.Officer o,float factor){return scaled(OfficerRow.shortBonus(o.role),factor);}
 public static String shortBonus(Plugin.Officer o){return scaled(OfficerRow.shortBonus(o.role),Affinity.factor(o,Familiarity.member(o))*Familiarity.factor(o,Familiarity.member(o)));}
 static boolean relevant(Role role,String activity){
  if("battle".equals(activity))return true;
  if("survey".equals(activity)||"exploration".equals(activity))return role==Role.SCIENCE||role==Role.JUMP||role==Role.SIGNALS||role==Role.SENSORS;
  if("salvage".equals(activity))return role==Role.DAMAGE_CONTROL_CHIEF||role==Role.SHIELD_TECHNICIAN||role==Role.REACTOR_SPECIALIST||role==Role.PROPULSION_ENGINEER||role==Role.SALVAGE||role==Role.ENGINEERING||role==Role.QUARTERMASTER||role==Role.DAMAGE_CONTROL||role==Role.REPAIRS||role==Role.CHIEF_ENGINEER||role==Role.CARGO;
  return false;
 }
 static void advance(String key,String activity,List<String> sourceIds){
  Plugin.State s=Plugin.state();boolean changed=false;int eligible=0,advanced=0;
  for(FleetMemberAPI member:Plugin.members()){
   if(sourceIds!=null&&!sourceIds.contains(member.getId()))continue;
   if(Plugin.active(member).isEmpty())EventDebug.detail("Advancement / "+member.getShipName()+": no active assigned officer.");
   for(Plugin.Officer o:Plugin.active(member)){
    if(o.advancement>=2||!relevant(o.role,activity)){EventDebug.message("Advancement / "+o.person.getNameString()+": skipped; "+(o.advancement>=2?"maximum rank":"role not eligible for "+activity));continue;}eligible++;
    Random random=new Random(Events.rollSeed(s.recruitmentSeed,"advancement:"+key+":"+o.person.getId()));
    float chance=o.advancement==0?Plugin.firstAdvancementChance:Plugin.secondAdvancementChance;
    float roll=random.nextFloat();EventDebug.roll("Advancement",o.person.getNameString()+" aboard "+member.getShipName(),roll,chance);if(roll>=chance)continue;advanced++;
    o.advancement++;Trait.onAdvance(o,random);changed=true;String message=o.person.getNameString()+" - "+o.role.title+" aboard "+member.getShipName()+" advanced to "+rank(o)+" after "+activity+". "+bonus(o);
    CrewHistory.record(o,"advancement","Advanced to "+rank(o),message,"advancement:"+o.person.getId()+":"+key+":"+o.advancement);s.advancementHistory.add(0,message);while(s.advancementHistory.size()>30)s.advancementHistory.remove(s.advancementHistory.size()-1);
    Global.getSector().getCampaignUI().addMessage("Command Crew: "+message);
   }
  }
  EventDebug.message("Advancement result: "+eligible+" eligible officers, "+advanced+" advanced after "+activity+".");if(changed)Plugin.sync(true);
 }
}

