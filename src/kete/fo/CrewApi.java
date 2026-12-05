package kete.fo;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.Factions;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/**
 * Stable entry points for other mods, using only standard Java types so they can be
 * called by reflection without a compile-time dependency on this mod.
 *
 * Tagged crew: another mod can add command crew carrying its own tag. They are
 * ordinary crew in every way (role, odds, ship bonus, traits, advancement), except
 * that they don't provide this mod's fleet-wide role benefits. The tagging mod
 * provides its own fleet benefit instead, usually one per department, and registers
 * the text shown for it with {@link #registerTag}.
 *
 * Notable captains (version 2): a mod can hand the player one of this mod's fixed notable captains whose ship line it
 * supplies, with {@link #registerHeroStages} at load and {@link #recruitHero} when its own story says so. Results are
 * the status strings of {@code legendaryhulls.ExternalHeroes} (UNKNOWN, MOD_MISSING, NO_SHIPS, AVAILABLE, LIMIT,
 * DEPARTED, BETRAYED, RECRUITED, FAILED). A mod should check {@link #VERSION} first (at least 2).
 */
public final class CrewApi {
    /** Bumped when these signatures change. */
    public static final int VERSION = 2;

    private static final class TagInfo {
        String label;
        Map<String, String> shortText = new HashMap<String, String>();
        Map<String, String> longText = new HashMap<String, String>();
    }

    private static final Map<String, TagInfo> tags = new HashMap<String, TagInfo>();

    private CrewApi() {}

    /**
     * Registers the fleet-benefit text for a tag. Keys are Department names
     * (COMMAND, ENGINEERING, SCIENCE, NAVIGATION, OPERATIONS, PERSONNEL).
     * Call it at application load; it is kept in memory only.
     */
    public static void registerTag(String tag, String label, Map<String, String> shortByDepartment,
                                   Map<String, String> longByDepartment) {
        TagInfo t = new TagInfo();
        t.label = label;
        if (shortByDepartment != null) t.shortText.putAll(shortByDepartment);
        if (longByDepartment != null) t.longText.putAll(longByDepartment);
        tags.put(tag, t);
    }

    /**
     * Generates a new command crew member exactly like a regular recruit (role odds,
     * abilities and history from this mod) and adds them to the player's roster.
     *
     * @param factionId faction they're generated from (null: independent)
     * @param source    shown as their recruitment source
     * @param portraitMale   portrait to use if they're generated male (null: keep the generated one)
     * @param portraitFemale portrait to use if they're generated female (null: keep the generated one)
     * @return "name|role title|department", or null if the roster isn't available
     */
    public static String addCrew(String tag, String factionId, String source, String portraitMale,
                                 String portraitFemale, long seed) {
        Plugin.State s = Plugin.state();
        if (s == null || Global.getSector() == null) return null;
        FactionAPI faction = Global.getSector().getFaction(factionId != null ? factionId : Factions.INDEPENDENT);
        if (faction == null) faction = Global.getSector().getFaction(Factions.INDEPENDENT);
        Plugin.Officer o = Plugin.generate(faction, new Random(seed), source != null ? source : "Unknown");
        o.tag = tag;
        String portrait = o.person.getGender() == com.fs.starfarer.api.characters.FullName.Gender.FEMALE
                ? portraitFemale : portraitMale;
        if (portrait != null && !portrait.isEmpty()) o.person.setPortraitSprite(portrait);
        s.roster.add(o);
        CrewHistory.recruited(o);
        Plugin.sync(true);
        return o.person.getNameString() + "|" + o.role.title + "|" + Department.of(o.role).name();
    }

    /** Crew in the roster with this tag. */
    public static int count(String tag) {
        Plugin.State s = Plugin.state();
        if (s == null || tag == null) return 0;
        int n = 0;
        for (Plugin.Officer o : s.roster) if (tag.equals(o.tag)) n++;
        return n;
    }

    /**
     * The strongest active crew member with this tag in each department, as their
     * fleet-benefit strength (same scale as this mod's own fleet benefits).
     * Keys are Department names; departments with nobody active are absent.
     */
    public static Map<String, Float> leaders(String tag) {
        Map<String, Float> out = new LinkedHashMap<String, Float>();
        if (Plugin.state() == null || tag == null) return out;
        for (FleetMemberAPI member : Plugin.members()) {
            for (Plugin.Officer o : Plugin.active(member)) {
                if (!tag.equals(o.tag)) continue;
                String d = Department.of(o.role).name();
                float str = FleetSupport.strength(o);
                Float old = out.get(d);
                if (old == null || str > old) out.put(d, str);
            }
        }
        return out;
    }

    // ---- notable captains (version 2)

    /**
     * Supplies the ship line of a notable captain this mod defines for the caller. Element 0 is the starting ship, then
     * each upgrade stage in order. Call it at application load; it is kept in memory only.
     *
     * @return false if the key is unknown or the lists are unusable (different lengths, empty, null entries)
     */
    public static boolean registerHeroStages(String heroKey, java.util.List<String> hullIds,
                                             java.util.List<String> variantIds, java.util.List<String> shipNames) {
        return legendaryhulls.ExternalHeroes.registerStages(heroKey, hullIds, variantIds, shipNames);
    }

    /** Where this notable captain stands; AVAILABLE means {@link #recruitHero} would go ahead. */
    public static String heroStatus(String heroKey) {
        if (Global.getSector() == null || heroKey == null) return legendaryhulls.ExternalHeroes.UNKNOWN;
        return legendaryhulls.ExternalHeroes.status(heroKey);
    }

    public static boolean heroAvailable(String heroKey) {
        return legendaryhulls.ExternalHeroes.AVAILABLE.equals(heroStatus(heroKey));
    }

    /**
     * Recruits this notable captain into the player's fleet (their starting ship comes with them) if she is AVAILABLE.
     * Counts against the notable captain limit like any other.
     *
     * @return RECRUITED on success, otherwise the reason (see the class comment)
     */
    public static String recruitHero(String heroKey) {
        if (Global.getSector() == null || heroKey == null) return legendaryhulls.ExternalHeroes.UNKNOWN;
        return legendaryhulls.ExternalHeroes.recruit(heroKey);
    }

    // ---- used by this mod's UI

    static boolean tagged(Plugin.Officer o) {
        return o != null && o.tag != null;
    }

    static String shortBonus(Plugin.Officer o) {
        TagInfo t = tags.get(o.tag);
        String s = t == null ? null : t.shortText.get(Department.of(o.role).name());
        return s != null ? s : "No standard fleetwide bonus";
    }

    static String bonus(Plugin.Officer o) {
        TagInfo t = tags.get(o.tag);
        String s = t == null ? null : t.longText.get(Department.of(o.role).name());
        if (s == null) s = shortBonus(o);
        return t != null && t.label != null ? t.label + ": " + s : s;
    }

    static String description(Plugin.Officer o) {
        return "Fleet benefit: " + bonus(o) + ". Provided by the strongest active "
                + (tags.get(o.tag) != null && tags.get(o.tag).label != null ? tags.get(o.tag).label : o.tag)
                + " crew member of each department; does not provide the standard role fleet benefit.";
    }
}
