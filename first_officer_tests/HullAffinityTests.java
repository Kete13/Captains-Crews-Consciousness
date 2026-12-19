package kete.fo;

import java.util.*;

public class HullAffinityTests {
    static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
    public static void main(String[] args) {
        check(HullAffinity.BY_PORTRAIT.size() == 488);
        Set<String> sprites = new HashSet<>();
        Map<String,Integer> counts = new HashMap<>();
        for (List<HullAffinity> pair : HullAffinity.BY_PORTRAIT.values()) {
            check(pair.size() == 2);
            HullAffinity x = pair.get(0), y = pair.get(1);
            check(HullAffinity.small(x.hull) && !HullAffinity.small(y.hull));
            check(x.theme.equals(y.theme) && x.original != y.original);
            check((x.original ? x : y).progressKey("p").equals(HullAffinity.KEY + ":p"));
            check(!x.progressKey("p").equals(y.progressKey("p")));
            for (HullAffinity a : pair) {
            check(AiLiveryPlugin.AI_HULLS.contains(a.hull));
            check(!a.bonus().isEmpty());
            counts.merge(a.hull, 1, Integer::sum);
                sprites.add(a.sprite());
            }
        }
        check(sprites.size() == 48);
        for (String hull : AiLiveryPlugin.AI_HULLS) check(counts.get(hull) == 122);
        check(HullAffinity.accrue(0,90,false,3) == 0);
        check(HullAffinity.accrue(45,90,true,2) == 45);
        check(HullAffinity.accrue(45,44,true,3) == 89);
        check(HullAffinity.accrue(89,2,true,3) == 90);
        check(HullAffinity.accrue(90,1,false,0) == 90);
        AiPersonality.Candidate c = new AiPersonality.Candidate();
        c.portrait = "graphics/portraits/rat_core_variety/neuro/neuro_19.png";
        c.description = "Reckless.";
        HullAffinity.describeChoices(Collections.singletonList(c));
        check(c.description.contains(" and "));
        check(c.description.contains("Apex (bestial)"));
    }
}
