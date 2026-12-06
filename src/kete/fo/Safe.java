package kete.fo;

import com.fs.starfarer.api.Global;

import java.util.HashMap;
import java.util.Map;

/**
 * Safety net for code the game calls into every frame or on every event (campaign listeners, scripts, hullmod and combat hooks).
 * One unexpected null or bad index there must not take the whole game down, and must not make a script throw again on every frame.
 * A failure is logged (first few times per place, with the stack) and the callback is skipped; nothing is rethrown except OutOfMemoryError.
 */
public final class Safe {
    private Safe() {}

    private static final int LOG_LIMIT = 3;
    private static final Map<String, Integer> seen = new HashMap<String, Integer>();

    public static void fail(String where, Throwable t) {
        if (t instanceof OutOfMemoryError) throw (OutOfMemoryError) t;
        Integer n = seen.get(where);
        n = n == null ? 1 : n + 1;
        seen.put(where, n);
        try {
            if (n <= LOG_LIMIT) Global.getLogger(Safe.class).error("Captains, Crews & Consciousness: " + where + " failed and was skipped" + (n == LOG_LIMIT ? " (further failures here will not be logged)" : ""), t);
        } catch (Throwable ignored) {
            // logging must never be the thing that fails
        }
    }

    /** Runs one step on its own so a failure in it doesn't stop the steps after it. */
    public static void run(String where, Runnable step) {
        try {
            step.run();
        } catch (Throwable t) {
            fail(where, t);
        }
    }
}
