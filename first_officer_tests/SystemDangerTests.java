package kete.fo;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.EconomyAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.impl.campaign.ids.Tags;
import java.lang.reflect.*;
import java.util.*;

/** Run against the game API and the bundled mod jar; no running campaign needed. */
public class SystemDangerTests {
    interface Answer { Object get(String method, Object[] args); }
    static int checks;
    static <T> T proxy(Class<T> type, final Answer answer) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
            (p, m, a) -> answer.get(m.getName(), a)));
    }
    static void check(boolean value, String message) {
        checks++;
        if (!value) throw new AssertionError(message);
    }
    static StarSystemAPI system(final int rating, final String tag, final int beacon) {
        final MemoryAPI memory = proxy(MemoryAPI.class, (m, a) -> m.equals("getInt") ? rating : null);
        final SectorEntityToken warning = proxy(SectorEntityToken.class, (m, a) -> {
            if (m.equals("hasTag")) return beacon == 3 && Tags.BEACON_HIGH.equals(a[0])
                || beacon == 2 && Tags.BEACON_MEDIUM.equals(a[0]);
            if (m.equals("getCustomEntityType")) return "warning_beacon";
            return null;
        });
        return proxy(StarSystemAPI.class, (m, a) -> {
            if (m.equals("hasTag")) return a[0].equals(tag);
            if (m.equals("getMemoryWithoutUpdate")) return memory;
            if (m.equals("getEntitiesWithTag") || m.equals("getAllEntities"))
                return beacon > 0 ? Arrays.asList(warning) : Collections.emptyList();
            return null;
        });
    }
    public static void main(String[] args) {
        SectorAPI previous = Global.getSector();
        EconomyAPI economy = proxy(EconomyAPI.class, (m, a) -> Collections.emptyList());
        Global.setSector(proxy(SectorAPI.class, (m, a) -> m.equals("getEconomy") ? economy : null));
        try {
            String[] themes = {"", Tags.THEME_REMNANT_DESTROYED, Tags.THEME_REMNANT_SUPPRESSED, Tags.THEME_REMNANT_RESURGENT};
            for (int level = 1; level <= 3; level++) {
                for (String tag : new String[]{"conv_system", themes[level]}) {
                    for (int beacon = 0; beacon <= 3; beacon++) {
                        StarSystemAPI sys = system(level, tag, beacon);
                        check(SystemDanger.level(sys) == level, "system rating overrides missing/stale beacon");
                        for (SystemDanger.Role role : SystemDanger.Role.values()) {
                            for (float fp : new float[]{149, 150, 200}) {
                                boolean expected = level == 3 || role != SystemDanger.Role.PRIVATEER || level == 2 && fp < 150;
                                check(SystemDanger.avoid(sys, role, fp, null) == expected, "existing role policy at level " + level);
                                check(!SystemDanger.avoid(sys, role, fp, sys), "home exemption");
                            }
                        }
                    }
                }
            }
            for (int beacon = 0; beacon <= 3; beacon++)
                check(SystemDanger.level(system(3, "unrelated", beacon)) == beacon, "unrated system uses beacon fallback; ignores stale memory");
            check(!SystemDanger.avoid(system(0, "", 0), SystemDanger.Role.EXPLORER, 1, null), "unrated safe system allowed");
            check(SystemDanger.level(null) == 0, "null system safe");
            System.out.println("PASS SystemDangerTests (" + checks + " checks)");
        } finally { Global.setSector(previous); }
    }
}
