package kete.fo;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.impl.campaign.intel.bar.events.*;
import java.util.*;
public class CrewBarEvent extends BaseBarEvent {
 private List<Plugin.Officer> people;private Plugin.Officer selected;private boolean hired,previewsShown;
 public boolean shouldShowAtMarket(MarketAPI m){if(!super.shouldShowAtMarket(m)||!Plugin.marketAllowed(m))return false;people=Plugin.pool("bar:"+m.getId(),m.getFaction(),2);return !people.isEmpty();}
 public void addPromptAndOption(InteractionDialogAPI d,Map<String,MemoryAPI> m){d.getTextPanel().addPara("A couple of off-duty bridge specialists compare contracts over a quiet drink.");d.getOptionPanel().addOption("Speak with the bridge specialists",this);}
 public void init(InteractionDialogAPI d,Map<String,MemoryAPI> m){super.init(d,m);done=false;previewsShown=false;list();}
 private void list(){options.clearOptions();if(!previewsShown&&!people.isEmpty()){PersonnelDirectory.preview(dialog,people);dialog.getVisualPanel().showPersonInfo(people.get(0).person,true);previewsShown=true;}options.addOption("Browse the first officer directory","directory");text.addPara("The specialists are looking for a berth. Each earns "+(int)Plugin.salary+" credits per month; there is no signing fee.");for(Plugin.Officer o:people)options.addOption(o.person.getNameString()+" - "+o.role.title,o);options.addOption("Leave the specialists to their drinks","leave");}
 public void optionSelected(String text,Object id){if("directory".equals(id)){PersonnelDirectory.open(dialog,people,"First officers seeking a berth",()->{hired=true;if(BarEventManager.getInstance()!=null)BarEventManager.getInstance().notifyWasInteractedWith(this);},this::list);return;}if(id==this){list();return;}if(id instanceof Plugin.Officer){selected=(Plugin.Officer)id;dialog.getVisualPanel().showPersonInfo(selected.person,true);this.text.addPara(selected.story);if(!Affinity.backgroundLine(selected).isEmpty())this.text.addPara(Affinity.backgroundLine(selected));if(!Affinity.trainingLine(selected).isEmpty())this.text.addPara(Affinity.trainingLine(selected));if(!Affinity.conditionLine(selected).isEmpty())this.text.addPara(Affinity.conditionLine(selected));this.text.addPara(selected.role.title+": "+selected.role.bonus);this.text.addPara("Traits: "+Trait.describe(selected));options.clearOptions();options.addOption("Offer a berth - "+(int)Plugin.salary+" credits/month","hire");options.addOption("Ask about the other specialists","back");return;}
 if("hire".equals(id)&&selected!=null){Plugin.recruit(selected,people);hired=true;this.text.addPara(selected.person.getNameString()+" joins your first officers roster. Assign them through Intel > First officers.");BarEventManager.getInstance().notifyWasInteractedWith(this);selected=null;list();}else if("back".equals(id))list();else if("leave".equals(id))done=true;
 }
 public boolean shouldRemoveEvent(){return hired&&people!=null&&people.isEmpty();}
}
