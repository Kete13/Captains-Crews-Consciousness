package legendaryhulls;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
public class LegendState {
 public static final int AVAILABLE=0,ACTIVE=1,RETURN=2,READY=3,RECRUITED=4;
 public java.util.List<FleetMemberAPI> groupGuests,groupTransports;public int convoyAlive;public boolean deviceKept;
 public CampaignFleetAPI escort;public SectorEntityToken escortStart;
 public String rendezvous;public boolean debriefPending,presentAtEnd;public boolean betrayed,archiveResolved,joinedUnassigned,departed; public int phase=AVAILABLE,records;public boolean known,rescued,shipGranted,dataCore;public int guestCrew;
 public PersonAPI person;public SectorEntityToken objective,origin,contact;public CampaignFleetAPI opposition;public FleetMemberAPI guest,guest2;public long lockStamp;public LegendIntel intel;public RecruitmentIntel card;
}
