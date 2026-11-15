package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.impl.campaign.rulecmd.PaginatedOptions;
import com.fs.starfarer.api.impl.campaign.rulecmd.FireAll;
import java.util.*;
public class RecruitDialog extends PaginatedOptions {
 private List<Plugin.Officer> pool;private String title;private Plugin.Officer selected;
 public RecruitDialog(List<Plugin.Officer> pool,String title,InteractionDialogPlugin previous,Map<String,MemoryAPI> memory){this.pool=pool;this.title=title;this.originalPlugin=previous;this.memoryMap=memory;}
 public void init(InteractionDialogAPI d){dialog=d;dialog.getTextPanel().addPara(title+". Bridge specialists earn "+(int)Plugin.salary+" credits per month. No signing fee.");list();}
 private void list(){PersonnelDirectory.preview(dialog,pool);options.clear();optionsAllPages.clear();for(Plugin.Officer o:pool)addOption(o.person.getNameString()+" - "+o.role.title,"person:"+o.person.getId());addOptionAllPages("Return","return");showOptions();}
 public void optionSelected(String text,Object value){String id=String.valueOf(value);if(OPTION_NEXT_PAGE.equals(id)||OPTION_PREV_PAGE.equals(id)){super.optionSelected(text,value);return;}
  if("return".equals(id)){dialog.setPlugin(originalPlugin);dialog.getOptionPanel().clearOptions();FireAll.fire(null,dialog,memoryMap,"PopulateOptions");return;}
  if("list".equals(id)){list();return;}
  if("hire".equals(id)&&selected!=null){Plugin.recruit(selected,pool);dialog.getTextPanel().addPara(selected.person.getNameString()+" joins your first officers roster. Assign them through Intel > First officers.");selected=null;list();return;}
  if(id.startsWith("person:")){for(Plugin.Officer o:pool)if(o.person.getId().equals(id.substring(7))){selected=o;dialog.getVisualPanel().showPersonInfo(o.person,true);dialog.getTextPanel().addPara(o.story);dialog.getTextPanel().addPara("Traits: "+Trait.describe(o));dialog.getTextPanel().addPara(o.role.title+": "+o.role.bonus);dialog.getOptionPanel().clearOptions();dialog.getOptionPanel().addOption("Recruit - "+(int)Plugin.salary+" credits/month","hire");dialog.getOptionPanel().addOption("Back to candidates","list");break;}}
 }
}
