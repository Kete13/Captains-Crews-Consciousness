package kete.fo;
import com.fs.starfarer.api.characters.*;
import com.fs.starfarer.api.combat.*;
/** Signatures are visible skills, independent of the two ordinary advancement traits. */
public class DossierSkills {
 public static abstract class Signature implements ShipSkillEffect {
  protected abstract String who();public void apply(MutableShipStatsAPI s,ShipAPI.HullSize size,String id,float level){}public void unapply(MutableShipStatsAPI s,ShipAPI.HullSize size,String id){}
  public String getEffectDescription(float level){DossierCrew.Definition d=DossierCrew.def(who());return d==null?"Unique Command Crew signature.":d.effect.replace("%"," percent")+" Requires active Command Crew assignment. Signature values do not scale with captain familiarity.";}
  public String getEffectPerLevelDescription(){return null;}public LevelBasedEffect.ScopeDescription getScopeDescription(){return LevelBasedEffect.ScopeDescription.PILOTED_SHIP;}
 }
 public static class Iona extends Signature{protected String who(){return "iona_vey";}}
 public static class Garrick extends Signature{protected String who(){return "garrick_holt";}}
 public static class Nyra extends Signature{protected String who(){return "nyra_sable";}}
 public static class Malach extends Signature{protected String who(){return "brother_malach";}}
 public static class Kira extends Signature{protected String who(){return "kira_voss";}}
 public static class Patch extends Signature{protected String who(){return "unit_k47_patch";}}
 public static class Sol extends Signature{protected String who(){return "sol_renn";}}
 public static class Tamsin extends Signature{protected String who(){return "tamsin_cole";}}
 public static class Selka extends Signature{protected String who(){return "selka_marr";}}
 public static class Jax extends Signature{protected String who(){return "jax_moreno";}}
 public static class Wexler extends Signature{protected String who(){return "barnaby_wexler";}}
 public static class Marigold extends Signature{protected String who(){return "marigold_finch";}}
 public static class Zadie extends Signature{protected String who(){return "zadie_kwon";}}
 public static class Lyssara extends Signature{protected String who(){return "lyssara_venn";}}
 public static class Mei extends Signature{protected String who(){return "mei_lin_tan";}}
 public static class Calders extends Signature{protected String who(){return "calder_duo";}}
}
