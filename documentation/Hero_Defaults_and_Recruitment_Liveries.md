# Hero defaults and recruitment liveries

The approved character redesigns are now the native sprites of their unique hero hulls. The captain's former sprite becomes a recruitment reward paintjob for the corresponding **ordinary base hull**, not the hero hull. Combat stats, slots, engines, collision bounds, missions and ship rewards are unchanged.

## Assets

39 approved redesigns have been prepared on their original canvas sizes. `Hero_Default_Validation.json` lists each. The seven still-unreviewed concepts (Ghost Convoy's four ships, Drowned Choir's two, and The Gallows) keep their existing native sprites. Last Meridian also keeps its existing approved native sprite; no unapproved alternative is promoted. All 47 roster members have original-livery reward entries ready.

Original sprite files remain unchanged under `graphics/ships/legendaryhulls/`. New defaults live under `redesigns/`. The previous 20 redesign-as-paintjob rows are replaced by 47 locked base-hull livery rows. Original livery rewards have stable `ccc_legacy_<heroHullId>` IDs. Existing redesign paintjob tags are removed from player fleet and storage variants on load; unrelated paintjobs are retained.

Newly prepared sprites restore selected original functional regions, recorded in `Hero_Fixed_Regions.json`; the first 20 use their previously prepared native assets. These checks prove source pixel preservation within the selected regions, not complete weapon alignment or collision-to-outline agreement. Review the native contact sheets and refit view before release.

## Height and normal maps

Each approved default has a grayscale RGBA heightmap and derived RGBA normal map with identical dimensions and alpha. Maps use a conservative rounded envelope following the actual new silhouette and panel regions, including ring gaps. They are **procedural starting maps**, not hand-sculpted geometry and not luminance-as-height conversions. Painted stripes, highlights and numbers are not intentionally treated as relief. They need dynamic-light inspection and likely per-hull artistic tuning.

GraphicsLib consumes the normal maps registered by hero hull ID in `data/lights/ccc_hero_texture_data.csv`. `HeroLiveries.loadLighting()` loads that table when GraphicsLib (`shaderLib`) is present; no mandatory dependency is added. Without GraphicsLib the painted sprites still work. Heightmaps are retained as editable sources. `python tools/regenerate_hero_lighting.py` regenerates both maps from the committed native sprites (Pillow, NumPy and SciPy required). `prepare_hero_defaults.py` additionally requires the original art staging inputs referenced by the provenance manifests; it is not the standalone map regeneration command.

## Recruitment and saves

After a successful individual recruitment, `HeroLiveries.syncUnlocks()` unlocks that captain's old livery through MagicLib. Both recruitment and a granted/already-owned hero ship are required. Group partners unlock independently, not when only the leader joins. Existing saves are checked on load and periodically, including prior grants whose ships were later lost. The existing `shipGranted` flag is the historical evidence; an already-owned ship covers recruit/grant deduplication. No encounter-only, mission-acceptance or ordinary ownership unlock.

MagicLib remains optional. Unlocks follow its existing install-wide persistence, so starting a new save does not relock an earned livery. The sync retries if MagicLib is later enabled. No library classes are linked at compile time. The 47 rewards refer only to base hull IDs and retain ordinary removable paintjob behavior.

## Validation and remaining checks

- Asset validator: 39 native canvases, matching sprite/height/normal alpha, normalized normal vectors, lighting table paths, 47 unique locked base-hull rewards, lifecycle hooks.
- Focused JVM harness: 17 checks covering eligibility, missing optional libraries, previous-save catch-up, group member independence, idempotency/reload, lighting registration and old-tag cleanup.
- Full source compile attempted against the local SDK: blocked by pre-existing SDK mismatches in `AiSub` (`Automated.isAutomatedPenalty`) and `AiVariety` (`ShipAIConfig(ShipAPI)`). Focused tests compile the changed bridge/current hero roster against available API jars and a previous mod build for unchanged dependencies. This is not a clean target-game build. Test-only MagicLib/GraphicsLib fixtures are outside `src`; no fixture or partial-build jar is shipped.
- Starsector has **not** been launched. Verify target 0.98.5a-RC8 build, each refit alignment, phase rendering, dynamic light direction/strength, new and old-save recruitment, fleet/storage tag cleanup, and paintjob display on base ships. Check base-hull livery lighting separately; original sprites have not received new geometry maps.

Suggested release version: **0.25.0**, from current 0.24.0. No version bump applied without release approval.

## Prepared native sprites

![Prepared defaults 1](hero_defaults/prepared_1.jpg)
![Prepared defaults 2](hero_defaults/prepared_2.jpg)
![Prepared defaults 3](hero_defaults/prepared_3.jpg)
![Prepared defaults 4](hero_defaults/prepared_4.jpg)
![Prepared defaults 5](hero_defaults/prepared_5.jpg)

## Phase companion resource fix

Starsector also requests phase glow textures implicitly beside each selected phase sprite, using `_glow1.png` and `_glow2.png`. Moving the three phase hero sprites into `redesigns/` omitted these dependencies and caused a startup failure at `lh_last_laugh_glow1.png`. The existing six Last Laugh, Dead Reckoning and Last Witness companion files are now copied unchanged into the new sprite directory. Their canvases match their respective ship sprites. No Java rebuild is needed for this asset correction.

The preparation tool retains companions on regeneration. `check_phase_glows.py`, also invoked by `check_hero_liveries.py`, checks all six expected files, PNG decoding, RGBA format, matching canvas dimensions and unchanged source effects. It additionally discovers other companion files when new hulls are redesigned. A negative test removing Last Laugh's first glow correctly reproduces a validator failure. This fixes the missing-resource omission; actual phase-effect appearance still requires an in-game check.
