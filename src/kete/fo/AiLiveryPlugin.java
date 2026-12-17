package kete.fo;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.EveryFrameScript;
import java.util.*;

/** Retain HeroPlugin's startup, save handling and AI selection. */
public final class AiLiveryPlugin extends legendaryhulls.HeroPlugin {
    static final List<String> AI_SCHEMES = Collections.unmodifiableList(Arrays.asList(
            "alpha_01","alpha_12","beta_01","beta_15","gamma_01"));
    static final List<String> AI_HULLS = Collections.unmodifiableList(Arrays.asList(
            "glimmer","lumen","fulgent","scintilla","apex","brilliant","nova","radiant"));
    static String aiId(String hull,String scheme) { return "ccc_ai_"+hull+"_"+scheme; }

    static String match(String portrait) {
        return AiLiveryThemes.match(portrait);
    }

    // The string IDs are historical artwork IDs, independent of the installed core.
    static String baseScheme(String core) {
        if ("gamma_core".equals(core)) return "gamma_01";
        if ("beta_core".equals(core)) return "alpha_12";
        if ("alpha_core".equals(core)) return "beta_15";
        if ("omega_core".equals(core)) return "alpha_01";
        return null;
    }

    static Set<String> earned(Object data) {
        Set<String> result = new HashSet<String>();
        if (!(data instanceof AiPersonality.State)) return result;
        List<AiPersonality.Person> people = ((AiPersonality.State)data).people;
        if (people != null) for (AiPersonality.Person p : people) {
            if (p == null) continue;
            String scheme = baseScheme(p.coreType);
            if (scheme == null) scheme = match(p.portrait);
            if ("beta_core".equals(p.coreType)) result.add("beta_01");
            if (scheme != null) result.add(scheme);
        }
        return result;
    }

    @Override public void onGameLoad(boolean newGame) {
        super.onGameLoad(newGame);
        Global.getSector().removeTransientScriptsOfClass(Sync.class);
        if (!Global.getSettings().getModManager().isModEnabled("MagicLib")) return;
        Sync sync = new Sync();
        Global.getSector().addTransientScript(sync);
        sync.advance(0);
    }

    /** MagicLib stores unlocks globally. Reconcile only our forty IDs against the loaded save. */
    static final class Sync implements EveryFrameScript {
        private float delay;
        public boolean isDone(){return false;}
        public boolean runWhilePaused(){return true;}
        public void advance(float amount) {
            if ((delay -= amount)>0) return;
            delay = 1f;
            if (Bridge.enabled()) Bridge.sync(earned(Global.getSector().getPersistentData().get(AiPersonality.KEY)));
        }
    }

    private static final class Bridge {
        static boolean enabled(){return org.magiclib.paintjobs.MagicPaintjobManager.isEnabled();}
        static void sync(Set<String> earned) {
            Set<String> current = new HashSet<String>();
            for (org.magiclib.paintjobs.MagicPaintjobSpec spec : org.magiclib.paintjobs.MagicPaintjobManager.getUnlockedPaintjobs())
                current.add(spec.getId());
            for (String scheme : AI_SCHEMES) for (String hull : AI_HULLS) {
                String id = aiId(hull,scheme);
                if (earned.contains(scheme) == current.contains(id)) continue;
                if (earned.contains(scheme)) org.magiclib.paintjobs.MagicPaintjobManager.unlockPaintjob(id);
                else org.magiclib.paintjobs.MagicPaintjobManager.lockPaintjob(id);
            }
        }
    }
}
