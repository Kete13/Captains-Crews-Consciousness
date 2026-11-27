package kete.fo;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin;
/** Consolidate navigation without deleting underlying mission, diary or conversation state. */
public final class CrewHub {
 private CrewHub(){}
 public static CrewBoard ensure(){if(Global.getSector()==null||Global.getSector().getIntelManager()==null)return null;PoiIntel.ensure();List<IntelInfoPlugin> boards=Global.getSector().getIntelManager().getIntel(CrewBoard.class);CrewBoard keep=boards.isEmpty()?null:(CrewBoard)boards.get(0);if(keep==null){keep=new CrewBoard();Global.getSector().getIntelManager().addIntel(keep,true);}for(IntelInfoPlugin board:new ArrayList<IntelInfoPlugin>(boards))if(board!=keep)Global.getSector().getIntelManager().removeIntel(board);for(Class type:new Class[]{Manager.class,CrewJournal.class,DossierRecruitmentBoard.class})for(IntelInfoPlugin old:new ArrayList<IntelInfoPlugin>(Global.getSector().getIntelManager().getIntel(type)))Global.getSector().getIntelManager().removeIntel(old);return keep;}
}

