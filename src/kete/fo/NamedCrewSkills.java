package kete.fo;
import com.fs.starfarer.api.characters.*;
import com.fs.starfarer.api.combat.*;
/** Visible person-sheet skills; assignment effects are applied by Link, not captain stats. */
public class NamedCrewSkills {
 public static abstract class Signature implements ShipSkillEffect {
  protected abstract int who();
  public void apply(MutableShipStatsAPI s,ShipAPI.HullSize size,String id,float level){}
  public void unapply(MutableShipStatsAPI s,ShipAPI.HullSize size,String id){}
  public String getEffectDescription(float level){return NamedCrew.EFFECT[who()]+" Requires assignment as this ship's first officer.";}
  public String getEffectPerLevelDescription(){return null;}
  public LevelBasedEffect.ScopeDescription getScopeDescription(){return LevelBasedEffect.ScopeDescription.PILOTED_SHIP;}
 }
 public static class Nadia extends Signature{protected int who(){return 0;}}
 public static class Oren extends Signature{protected int who(){return 1;}}
 public static class Yara extends Signature{protected int who(){return 2;}}
 public static class Bram extends Signature{protected int who(){return 3;}}
 public static class Celia extends Signature{protected int who(){return 4;}}
}
