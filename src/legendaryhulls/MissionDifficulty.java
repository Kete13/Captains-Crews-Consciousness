package legendaryhulls;
import java.awt.Color;
import com.fs.starfarer.api.campaign.TextPanelAPI;
/** Fixed estimates based on the existing mission ratings; independent of player fleet size. */
public final class MissionDifficulty {
 private MissionDifficulty(){}
 private static float rating(int index){return CaptainRoster.DIFFICULTY[LegendRecruitment.job(index)];}
 public static String label(int index){float value=rating(index);if(value<=3f)return "Easy";if(value<=4f)return "Moderate";if(value<6f)return "Hard";if(value<7f)return "Very hard";return "Extreme";}
 public static Color color(int index){float value=rating(index);if(value<=3f)return new Color(100,220,130);if(value<=4f)return new Color(255,200,80);if(value<6f)return new Color(255,120,100);if(value<7f)return new Color(255,85,85);return new Color(255,65,65);}
 public static void show(TextPanelAPI text,int index){text.addPara("Estimated difficulty: "+label(index),color(index));}
}
