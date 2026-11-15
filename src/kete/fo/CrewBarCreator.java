package kete.fo;
import com.fs.starfarer.api.impl.campaign.intel.bar.events.BaseBarEventCreator;
import com.fs.starfarer.api.impl.campaign.intel.bar.PortsideBarEvent;
public class CrewBarCreator extends BaseBarEventCreator {
 public PortsideBarEvent createBarEvent(){return new CrewBarEvent();}
 public float getBarEventFrequencyWeight(){return 12;}
 public float getBarEventActiveDuration(){return 30;}
 public float getBarEventTimeoutDuration(){return 5;}
 public float getBarEventAcceptedTimeoutDuration(){return 10;}
}
