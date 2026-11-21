package kete.fo;

import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.HullMods;
import com.fs.starfarer.api.loading.VariantSource;
import com.fs.starfarer.api.util.Misc;
import java.util.List;

/** Refits edit a separate variant. Never replace that variant or call fleet sync here. */
public final class RefitAssignments {
    private RefitAssignments() {}

    public static String validate(Plugin.Officer officer, FleetMemberAPI member, ShipVariantAPI edited) {
        if (Plugin.state() == null || officer == null || !Plugin.state().roster.contains(officer))
            return "Officer is no longer on your roster.";
        if (member == null || Plugin.member(member.getId()) == null || edited == null)
            return "Choose a ship in your active fleet.";
        if (member.getCaptain() == null || member.getCaptain().isDefault() || member.getCaptain().isAICore() || Misc.isAutomated(edited))
            return "Assign a captain.";
        if (member.isMothballed()) return "Reactivate this ship before assigning Command Crew.";
        if (officer.role.phaseRole() && !edited.getHullSpec().isPhase()) return "This role requires a phase ship.";
        if (member.getId().equals(officer.ship)) return "Already assigned here.";
        if (officer.role.carrierRole()) {
            int bays = edited.getHullSpec().getFighterBays();
            if (edited.hasHullMod(HullMods.CONVERTED_HANGAR)) bays++;
            // Honour mod-added bays on an otherwise unchanged hullmod set.
            if (edited.getHullMods().equals(member.getVariant().getHullMods()))
                bays = Math.max(bays, (int) member.getStats().getNumFighterBays().getModifiedValue());
            if (bays <= 0) return "This role requires fighter bays.";
        }
        List<Plugin.Officer> crew = Plugin.assigned(member.getId());
        for (Plugin.Officer other : crew)
            if (Department.of(other.role) == Department.of(officer.role)) return "This officer category (border colour) is already filled.";
        if (crew.size() >= Role.slots(edited.getHullSpec().getHullSize())) return "All three officer positions are filled. Unassign an officer first.";
        return null;
    }

    public static String assign(Plugin.Officer officer, FleetMemberAPI member, ShipVariantAPI edited) {
        String error = validate(officer, member, edited);
        if (error != null) return error;
        String previous = officer.ship;
        officer.ship = member.getId();
        CaptainCrew.bind(officer, member);
        align(member, edited);
        refreshPreviousShip(previous, member.getId());
        return null;
    }

    public static String unassign(Plugin.Officer officer, FleetMemberAPI member, ShipVariantAPI edited) {
        if (Plugin.state() == null || officer == null || !Plugin.state().roster.contains(officer) || member == null || edited == null || !member.getId().equals(officer.ship))
            return "This officer is no longer assigned to this ship.";
        CaptainCrew.unassign(officer);
        align(member, edited);
        return null;
    }

    public static void align(FleetMemberAPI member, ShipVariantAPI edited) {
        if (Plugin.assigned(member.getId()).isEmpty() && FleetSupport.leaders().isEmpty() && AiSub.count(member) == 0) edited.removePermaMod(Plugin.MOD);
        else edited.addPermaMod(Plugin.MOD);
    }

    private static void refreshPreviousShip(String previousId, String currentId) {
        if (previousId == null || previousId.equals(currentId)) return;
        FleetMemberAPI previous = Plugin.member(previousId);
        if (previous == null) return;
        if (Plugin.assigned(previousId).isEmpty() && FleetSupport.leaders().isEmpty() && AiSub.count(previous) == 0 && previous.getVariant().hasHullMod(Plugin.MOD)) {
            ShipVariantAPI copy = previous.getVariant().clone();
            copy.setSource(VariantSource.REFIT);
            copy.removePermaMod(Plugin.MOD);
            previous.setVariant(copy, false, false);
        }
        Role.clear(previous.getStats());
        previous.updateStats();
        Plugin.Sync.signatures.remove(previousId);
    }
}
