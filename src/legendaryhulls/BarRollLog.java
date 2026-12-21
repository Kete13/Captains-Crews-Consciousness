package legendaryhulls;

import java.util.HashSet;
import java.util.Set;

/**
 * Counts the monthly bar rolls for debug mode: each market rolls once per month for a hero offer, and the log shows
 * how many rolls have happened and how many became offers, so the real rate can be compared with the configured one.
 * Counts are per game session. Pure logic; {@link LegendBarEvent} writes the line.
 */
public final class BarRollLog {
    private final Set<String> seen = new HashSet<String>();
    private int rolls, offers, empty;

    /** @return the log line, or null if this market has already been counted this month. */
    public synchronized String record(String market, long bucket, float roll, float chance, int eligible, boolean offer, String offered) {
        if (!seen.add(market + "@" + bucket)) return null;
        if (eligible <= 0) { empty++; return "Bar roll: " + market + " month " + bucket + ": no captain available to offer (" + empty + " such markets so far)."; }
        rolls++;
        if (offer) offers++;
        return String.format(java.util.Locale.ROOT, "Bar roll: %s month %d: rolled %.3f against %.3f -> %s (%d captains eligible). This session: %d rolls, %d offers (%.1f%%; expected %.1f%%).",
            market, bucket, roll, chance, offer ? "OFFER " + offered : "no offer", eligible, rolls, offers,
            100f * offers / rolls, 100f * chance);
    }

    public synchronized int rolls() { return rolls; }
    public synchronized int offers() { return offers; }
}
