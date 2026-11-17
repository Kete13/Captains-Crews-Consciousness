package kete.fo;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
/** Existing persistent Intel data rendered inside the Command Crew hub. */
public interface CrewIntelContent {
 String getName();
 void describeInHub(TooltipMakerAPI tooltip,float width,float height,CrewButtons buttons);
}
