package kete.fo;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import legendaryhulls.*;
/** Mission lifecycle checks are shared by list, saved detail selection and restart dispatch. */
final class CrewMissionActions {
 static boolean accepted(BaseIntelPlugin card){if(card instanceof LegendIntel)return LegendRecruitment.state(((LegendIntel)card).missionIndex()).phase>LegendState.AVAILABLE;if(card instanceof DossierMissionIntel)return DossierCrew.record(((DossierMissionIntel)card).who).accepted;if(card instanceof NamedCrewMissionIntel)return NamedCrew.memo().phase[2]>0;return true;}
 static boolean canRestart(BaseIntelPlugin card){if(card==null||card.isEnded())return false;if(card instanceof LegendIntel)return LegendRecruitment.canRestart(((LegendIntel)card).missionIndex());if(card instanceof DossierMissionIntel){DossierCrew.Record r=DossierCrew.record(((DossierMissionIntel)card).who);return r.accepted&&!r.joined&&!r.refused;}if(card instanceof NamedCrewMissionIntel)return NamedCrew.memo().phase[2]==1&&NamedCrew.officer(2)==null;if(card instanceof DossierQuestIntel){String who=((DossierQuestIntel)card).who;return DossierCrew.record(who).quest!=null&&DossierCrew.officer(who)!=null;}return false;}
 static boolean restart(BaseIntelPlugin card){if(!canRestart(card)||Global.getSector().getPlayerFleet()==null||Global.getSector().getPlayerFleet().getBattle()!=null)return false;if(card instanceof LegendIntel)return LegendRecruitment.restart(((LegendIntel)card).missionIndex());if(card instanceof DossierMissionIntel)return DossierMissions.restart(((DossierMissionIntel)card).who);if(card instanceof NamedCrewMissionIntel)return NamedCrew.restartYara();if(card instanceof DossierQuestIntel)return DossierQuests.restart(((DossierQuestIntel)card).who);return false;}
 private CrewMissionActions(){}
}
