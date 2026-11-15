package kete.fo;
import com.fs.starfarer.api.Global;
import java.util.Locale;
/** Observes existing decisions; never makes rolls or changes event state. */
public final class EventDebug {
 private EventDebug(){}
 public static boolean enabled=false,screen=false;
 static String percent(float value){return String.format(Locale.ROOT,"%.3f%%",100*value);}
 static void detail(String text){if(enabled)Global.getLogger(EventDebug.class).info("[FO DEBUG] "+text);}
 static void message(String text){if(!enabled)return;detail(text);if(screen&&Global.getSector()!=null&&Global.getSector().getCampaignUI()!=null)Global.getSector().getCampaignUI().addMessage("[FO DEBUG] "+text);}
 static void roll(String type,String subject,float roll,float chance){message(type+" / "+subject+": roll "+percent(roll)+" < "+percent(chance)+" -> "+(roll<chance?"SUCCESS":"failed"));}
 static String entity(com.fs.starfarer.api.campaign.SectorEntityToken entity){return entity==null?"no target":entity.getName()+" ["+entity.getId()+"]";}
}
