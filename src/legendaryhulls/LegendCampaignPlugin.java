package legendaryhulls;
import com.fs.starfarer.api.PluginPick;
import com.fs.starfarer.api.campaign.*;
public class LegendCampaignPlugin extends BaseCampaignPlugin {
 public String getId(){return "lh_recruitment_interactions";}public boolean isTransient(){return true;}
 public PluginPick<InteractionDialogPlugin> pickInteractionDialogPlugin(SectorEntityToken t){
  if(t!=null&&t.getMemoryWithoutUpdate().contains(kete.fo.DossierQuests.TARGET))return new PluginPick<InteractionDialogPlugin>(new kete.fo.DossierQuestDialog(t.getMemoryWithoutUpdate().getString(kete.fo.DossierQuests.TARGET)),PickPriority.MOD_SPECIFIC);
  if(t!=null&&t.getMemoryWithoutUpdate().contains(kete.fo.DossierCrew.TARGET))return new PluginPick<InteractionDialogPlugin>(new kete.fo.DossierDialog(t.getMemoryWithoutUpdate().getString(kete.fo.DossierCrew.TARGET),true),PickPriority.MOD_SPECIFIC);
  if(t!=null&&t.getMemoryWithoutUpdate().contains(kete.fo.NamedCrew.TARGET))return new PluginPick<InteractionDialogPlugin>(new kete.fo.CrewSiteDialog(),PickPriority.MOD_SPECIFIC);
  if(t!=null&&t.getMemoryWithoutUpdate().contains(LegendRecruitment.ENTITY))return new PluginPick<InteractionDialogPlugin>(new LegendDialog(t.getMemoryWithoutUpdate().getInt(LegendRecruitment.ENTITY),t.hasTag("lh_captain_objective")),PickPriority.MOD_SPECIFIC);return null;
 }
}

