# Approved Omega portraits

Refs #99. All 22 approved ivory-and-gold portraits; 256×256 RGB PNGs with black backgrounds. The rejected simple three-light sentinel is excluded; its intricate replacement is entry 11. The first four concept temperaments are assigned by their visual character; later entries retain the temperament requested during generation.

| Portrait | Form | Temperament |
| --- | --- | --- |
| [01](/graphics/portraits/omega_core/omega_01_female_steady.png) | female | steady |
| [02](/graphics/portraits/omega_core/omega_02_male_steady.png) | male | steady |
| [03](/graphics/portraits/omega_core/omega_03_robotic_steady.png) | robotic | steady |
| [04](/graphics/portraits/omega_core/omega_04_animalistic_cautious.png) | animalistic | cautious |
| [05](/graphics/portraits/omega_core/omega_05_female_reckless.png) | female | reckless |
| [06](/graphics/portraits/omega_core/omega_06_animalistic_aggressive.png) | animalistic | aggressive |
| [07](/graphics/portraits/omega_core/omega_07_male_steady.png) | male | steady |
| [08](/graphics/portraits/omega_core/omega_08_animalistic_cautious.png) | animalistic | cautious |
| [09](/graphics/portraits/omega_core/omega_09_male_reckless.png) | male | reckless |
| [10](/graphics/portraits/omega_core/omega_10_female_aggressive.png) | female | aggressive |
| [11](/graphics/portraits/omega_core/omega_11_robotic_steady.png) | robotic | steady |
| [12](/graphics/portraits/omega_core/omega_12_animalistic_cautious.png) | animalistic | cautious |
| [13](/graphics/portraits/omega_core/omega_13_female_reckless.png) | female | reckless |
| [14](/graphics/portraits/omega_core/omega_14_robotic_aggressive.png) | robotic | aggressive |
| [15](/graphics/portraits/omega_core/omega_15_animalistic_steady.png) | animalistic | steady |
| [16](/graphics/portraits/omega_core/omega_16_male_cautious.png) | male | cautious |
| [17](/graphics/portraits/omega_core/omega_17_animalistic_reckless.png) | animalistic | reckless |
| [18](/graphics/portraits/omega_core/omega_18_male_aggressive.png) | male | aggressive |
| [19](/graphics/portraits/omega_core/omega_19_female_steady.png) | female | steady |
| [20](/graphics/portraits/omega_core/omega_20_female_cautious.png) | female | cautious |
| [21](/graphics/portraits/omega_core/omega_21_robotic_reckless.png) | robotic | reckless |
| [22](/graphics/portraits/omega_core/omega_22_robotic_cautious.png) | robotic | cautious |

All 16 form–temperament combinations are covered. Source filenames and SHA-256 hashes are retained in `omega_portrait_manifest.json`; original full-resolution artwork remains in the approved image collection.

Integration uses `omega_core` → `omega` in `data/config/kete_ai_core_portraits.json`. Paths intentionally live outside `graphics/portraits/ai_variety/`, because `AiVariety.temperamentOf` resolves paths in that prefix through the separate vanilla-tier table. The existing pool loader, preloader, player development candidates and NPC assignment paths therefore work without Java changes. No existing saved identity is rerolled, no player human portrait pool is changed, and subroutines continue using Gamma portraits.

Validation: 22 unique loadable 256×256 RGB PNGs; 16 combinations; all pool paths have exactly one valid fixed temperament; existing core mappings, pools and temperament entries preserved. In-game verification pending: restart, develop Omega personalities across four temperaments, inspect NPC Omega identities, then save/reload and check portraits persist. Named characters must retain their own identities. Combat temperament application still respects existing settings and special-ship exclusions.

No release version changed. Proposed release classification: minor, coordinated with the next approved release.
