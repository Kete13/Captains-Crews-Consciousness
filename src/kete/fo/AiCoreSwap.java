package kete.fo;

import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import java.util.*;

/**
 * What the AI core window does, without any screen code: which cores and personalities to list for a ship, and the install,
 * swap and remove rules. Everything goes through the existing AiCores and AiPersonality actions, so the same checks apply as in Intel.
 */
final class AiCoreSwap {
    private AiCoreSwap() {}

    /** One core type in the left column. */
    static final class CoreRow {
        String id, name;
        int cargo, people, free;
        boolean installed;
    }

    /** One personality in the right column. */
    static final class PersonRow {
        AiPersonality.Person person;
        String temperament, favourite, shipName;
        boolean attuned;
        /** "here" (on this ship), "free" (in the roster) or "elsewhere" (on another ship, not available). */
        String state;
    }

    static String installedCoreId(FleetMemberAPI m) {
        PersonAPI captain = m == null ? null : m.getCaptain();
        return captain != null && AiSub.eligibleCore(captain) ? captain.getAICoreId() : null;
    }

    /** Core types worth showing for this ship: ones in cargo, and the one already installed. */
    static List<CoreRow> cores(FleetMemberAPI m) {
        List<CoreRow> out = new ArrayList<CoreRow>();
        String installed = installedCoreId(m);
        for (String id : AiCores.knownIds.get()) {
            CoreRow row = new CoreRow();
            row.id = id;
            row.name = AiSub.coreName(id);
            row.cargo = AiCores.count(id);
            row.installed = id.equals(installed);
            for (AiPersonality.Person p : AiPersonality.compatible(id)) {
                row.people++;
                if (AiPersonality.ROSTER.equals(p.status)) row.free++;
            }
            if (row.cargo > 0 || row.installed) out.add(row);
        }
        return out;
    }

    /** The personalities for one core type: the one on this ship first, then free ones, then those on other ships. */
    static List<PersonRow> personalities(String coreId, FleetMemberAPI m) {
        List<PersonRow> out = new ArrayList<PersonRow>();
        for (AiPersonality.Person p : AiPersonality.compatible(coreId)) {
            PersonRow row = new PersonRow();
            row.person = p;
            row.temperament = p.temperament == null ? "own temperament" : p.temperament;
            HullAffinity.Pref pref = HullAffinity.pref(p);
            row.favourite = pref == null ? null : pref.cls.title;
            row.attuned = pref != null && HullAffinity.attuned(p);
            if (AiPersonality.ACTIVE.equals(p.status)) {
                boolean here = m != null && m.getId().equals(p.shipId);
                row.state = here ? "here" : "elsewhere";
                row.shipName = here ? m.getShipName() : p.shipName;
            } else row.state = "free";
            out.add(row);
        }
        Collections.sort(out, new Comparator<PersonRow>() {
            public int compare(PersonRow a, PersonRow b) {
                int byState = rank(a.state) - rank(b.state);
                return byState != 0 ? byState : String.valueOf(a.person.name).compareToIgnoreCase(String.valueOf(b.person.name));
            }
            int rank(String s) { return "here".equals(s) ? 0 : "free".equals(s) ? 1 : 2; }
        });
        return out;
    }

    /**
     * Puts the chosen core on the ship, with the chosen personality or with none (personalityId null: a blank core).
     * If the ship already has a core of the same type only the personality changes; a different core is taken off first
     * and returned to cargo. Returns an error text, or null on success.
     */
    static String apply(FleetMemberAPI m, String coreId, String personalityId) {
        if (m == null || coreId == null) return "Choose a ship and a core.";
        String current = installedCoreId(m);
        AiPersonality.Person want = personalityId == null ? null : AiPersonality.get(personalityId);
        if (personalityId != null) {
            if (want == null) return "That personality no longer exists.";
            if (!coreId.equals(want.coreType)) return want.name + " needs a " + AiSub.coreName(want.coreType) + ".";
            if (AiPersonality.ACTIVE.equals(want.status) && !m.getId().equals(want.shipId))
                return want.name + " is already active on " + (want.shipName == null ? "another ship" : want.shipName) + ".";
        }
        AiPersonality.Person on = AiPersonality.on(m);
        if (coreId.equals(current)) {
            if (on == want) return want == null ? "This ship already has a blank " + AiSub.coreName(coreId) + "." : want.name + " is already in command.";
            if (on != null) { String error = AiPersonality.detach(m); if (error != null) return error; }
            return want == null ? null : AiPersonality.invoke(want.id, m);
        }
        if (AiCores.count(coreId) < 1) return "You have no " + AiSub.coreName(coreId) + " in cargo.";
        if (current != null) { String error = AiCores.remove(m); if (error != null) return error; }
        String error = AiCores.install(m, coreId);
        if (error != null) {
            if (current != null) AiCores.install(m, current); // put the old core back
            return error;
        }
        return want == null ? null : AiPersonality.invoke(want.id, m);
    }

    /** Takes the installed core off and back into cargo. */
    static String remove(FleetMemberAPI m) { return AiCores.remove(m); }
}
