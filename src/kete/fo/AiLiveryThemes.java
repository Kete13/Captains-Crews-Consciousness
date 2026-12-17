package kete.fo;

import java.util.HashMap;
import java.util.Map;

/** Portrait artwork determines the theme independently of core tier or temperament. */
final class AiLiveryThemes {
    private static final Map<String,String> THEMES = new HashMap<>();
    private AiLiveryThemes() {}

    static String match(String path) { return THEMES.get(path); }

    private static void add(String scheme, String pool, int... numbers) {
        String prefix = pool + "/" + pool.substring(pool.lastIndexOf('/') + 1) + "_";
        for (int n : numbers) put(scheme, prefix + (n < 10 ? "0" : "") + n + ".png");
    }

    private static void put(String scheme, String file) {
        if (THEMES.put("graphics/portraits/" + file, scheme) != null)
            throw new IllegalStateException("Duplicate AI livery portrait " + file);
    }

    static {

        // Ivory and gold
        add("alpha_01", "ai_variety/alpha", 1, 10, 14, 16, 17, 30, 31, 32, 33, 34);
        add("alpha_01", "ai_variety/beta", 13, 30);
        put("alpha_01", "omega_core/omega_01_female_steady.png");
        put("alpha_01", "omega_core/omega_02_male_steady.png");
        put("alpha_01", "omega_core/omega_03_robotic_steady.png");
        put("alpha_01", "omega_core/omega_04_animalistic_cautious.png");
        put("alpha_01", "omega_core/omega_05_female_reckless.png");
        put("alpha_01", "omega_core/omega_06_animalistic_aggressive.png");
        put("alpha_01", "omega_core/omega_07_male_steady.png");
        put("alpha_01", "omega_core/omega_08_animalistic_cautious.png");
        put("alpha_01", "omega_core/omega_09_male_reckless.png");
        put("alpha_01", "omega_core/omega_10_female_aggressive.png");
        put("alpha_01", "omega_core/omega_11_robotic_steady.png");
        put("alpha_01", "omega_core/omega_12_animalistic_cautious.png");
        put("alpha_01", "omega_core/omega_13_female_reckless.png");
        put("alpha_01", "omega_core/omega_14_robotic_aggressive.png");
        put("alpha_01", "omega_core/omega_15_animalistic_steady.png");
        put("alpha_01", "omega_core/omega_16_male_cautious.png");
        put("alpha_01", "omega_core/omega_17_animalistic_reckless.png");
        put("alpha_01", "omega_core/omega_18_male_aggressive.png");
        put("alpha_01", "omega_core/omega_19_female_steady.png");
        put("alpha_01", "omega_core/omega_20_female_cautious.png");
        put("alpha_01", "omega_core/omega_21_robotic_reckless.png");
        put("alpha_01", "omega_core/omega_22_robotic_cautious.png");
        add("alpha_01", "rat_core_variety/chronos", 12);
        add("alpha_01", "rat_core_variety/neuro", 9);
        add("alpha_01", "rat_core_variety/primordial", 9);
        add("alpha_01", "rat_core_variety/seraph", 5, 7);

        // Midnight navy and silver
        add("alpha_12", "ai_variety/alpha", 11, 12, 13);
        add("alpha_12", "ai_variety/beta", 3, 5, 12, 19, 21, 22, 23, 24, 25, 26, 27, 28, 29, 31, 32);
        add("alpha_12", "mpv/annex", 2, 4, 6, 8, 10);
        add("alpha_12", "mpv/sliver", 1, 3, 5, 6, 8, 9);
        add("alpha_12", "rat_core_variety/chronos", 5);
        add("alpha_12", "rat_core_variety/cosmos", 1, 3, 5, 6, 8, 11);
        add("alpha_12", "rat_core_variety/exo", 1, 4, 8, 10);

        // Violet and indigo
        add("beta_01", "ai_variety/alpha", 3, 4, 5, 6, 7, 8, 15);
        add("beta_01", "ai_variety/beta", 1, 6, 7, 8, 16, 17);
        add("beta_01", "ai_variety/gamma", 9, 13, 15, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41);
        add("beta_01", "mpv/echo", 2, 4, 6, 8, 10);
        add("beta_01", "mpv/heart_voidsinger", 1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        add("beta_01", "rat_core_variety/chronos", 8);
        add("beta_01", "rat_core_variety/cosmos", 2, 7, 10);
        add("beta_01", "rat_core_variety/exo", 2, 3, 5, 7, 11);
        add("beta_01", "rat_core_variety/neuro", 6);

        // Brass, bronze and crimson
        add("beta_15", "ai_variety/alpha", 9, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29);
        add("beta_15", "ai_variety/beta", 11, 15, 20);
        add("beta_15", "ai_variety/gamma", 17, 19, 20);
        add("beta_15", "mpv/annex", 1, 3, 5, 7, 9);
        add("beta_15", "mpv/celestial_prison", 1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        add("beta_15", "mpv/imperfect_unity", 1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        add("beta_15", "rat_core_variety/chronos", 2, 3, 4, 6, 9, 10);
        add("beta_15", "rat_core_variety/cosmos", 9);
        add("beta_15", "rat_core_variety/exo", 9);
        add("beta_15", "rat_core_variety/primordial", 1, 2, 3, 4, 5, 6, 7, 8, 10, 11, 12);
        add("beta_15", "rat_core_variety/seraph", 1, 2, 3, 4, 6, 8, 9, 11, 12);

        // White or graphite with orange accents
        add("gamma_01", "ai_variety/alpha", 35);
        add("gamma_01", "ai_variety/beta", 2, 9, 10, 14);
        add("gamma_01", "ai_variety/gamma", 1, 2, 3, 4, 5, 6, 7, 8, 11, 12, 14, 16, 18);
        add("gamma_01", "rat_core_variety/cosmos", 4, 12);
        add("gamma_01", "rat_core_variety/neuro", 5);
        add("gamma_01", "rat_core_variety/seraph", 10);

        // Approved extension, by portrait palette.
        add("alpha_01", "ai_variety/alpha", 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53, 54, 55);
        add("alpha_12", "ai_variety/beta", 36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53, 54, 55, 56, 57, 58, 59, 60, 61, 62);
        add("gamma_01", "ai_variety/gamma", 45, 46, 47, 48, 49, 50, 51, 52, 53, 54, 55, 56, 57, 58, 59, 60);
        put("alpha_01", "omega_core/omega_23_animal_cautious.png");
        put("alpha_01", "omega_core/omega_24_alien_cautious.png");
        put("alpha_01", "omega_core/omega_25_female_steady.png");
        put("alpha_01", "omega_core/omega_26_alien_steady.png");
        put("alpha_01", "omega_core/omega_27_animal_aggressive.png");
        put("alpha_01", "omega_core/omega_28_animal_aggressive.png");
        put("alpha_01", "omega_core/omega_29_male_aggressive.png");
        put("alpha_01", "omega_core/omega_30_alien_reckless.png");
        add("alpha_01", "rat_core_variety/chronos", 13, 14);
    }
}
