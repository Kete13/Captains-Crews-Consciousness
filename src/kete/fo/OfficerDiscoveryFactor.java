package kete.fo;
import com.fs.starfarer.api.impl.campaign.intel.events.*;
/** Uses the game's supported one-time event-factor API. */
public class OfficerDiscoveryFactor extends BaseOneTimeFactor {
 private final String title;
 public OfficerDiscoveryFactor(int points,String title){super(points);this.title=title;}
 public String getDesc(BaseEventIntel intel){return title;}
}
