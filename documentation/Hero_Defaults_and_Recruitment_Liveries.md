# Hero defaults and recruitment liveries

The approved character redesigns are now the native sprites of their unique hero hulls. The captain's former sprite becomes a recruitment reward paintjob for the corresponding **ordinary base hull**, not the hero hull. Combat stats, slots, engines, collision bounds, missions and ship rewards are unchanged.

## Assets

All 44 numbered concepts, Red Ledger and Far Horizon are approved and prepared on their original native canvases. Last Meridian retains its previously approved sprite unchanged and now receives matching lighting maps too: **47 native hero sprites and 47 height/normal pairs** in total. `Hero_Default_Validation.json` lists every hull.

The final choices are Ghostrunner's swept/scalloped revision, False Manifest's staggered-pod revision, the approved Needle's Eye and Dead Drop, First Voice, colour-matched Second Voice, and the **earlier restrained Gallows** (not the later exaggerated feather version). `Approved_Hero_Defaults.json` pins the generated source IDs.

Original sprite files remain unchanged under `graphics/ships/legendaryhulls/`. New defaults live under `redesigns/`. The previous 20 redesign-as-paintjob rows are replaced by 47 locked base-hull livery rows. Original livery rewards have stable `ccc_legacy_<heroHullId>` IDs. Existing redesign paintjob tags are removed from player fleet and storage variants on load; unrelated paintjobs are retained.

Newly prepared sprites restore selected original functional regions, recorded in `Hero_Fixed_Regions.json`; the original 20 use their previously prepared native assets and Last Meridian uses its already-approved native sprite. These checks prove source pixel preservation within the selected regions, not complete weapon alignment or collision-to-outline agreement. Review the native contact sheets and refit view before release.

## Height and normal maps

Each approved default has a grayscale RGBA heightmap and derived RGBA normal map with identical dimensions and alpha. Maps use a conservative rounded envelope following the actual new silhouette and panel regions, including ring gaps. They are **procedural starting maps**, not hand-sculpted geometry and not luminance-as-height conversions. Painted stripes, highlights and numbers are not intentionally treated as relief. They need dynamic-light inspection and likely per-hull artistic tuning.

GraphicsLib consumes the normal maps registered by hero hull ID in `data/lights/ccc_hero_texture_data.csv`. `HeroLiveries.loadLighting()` loads that table when GraphicsLib (`shaderLib`) is present; no mandatory dependency is added. Without GraphicsLib the painted sprites still work. Heightmaps are retained as editable sources. `python tools/regenerate_hero_lighting.py` regenerates both maps from the committed native sprites (Pillow, NumPy and SciPy required). `prepare_hero_defaults.py` additionally requires the original art staging inputs referenced by the provenance manifests; it is not the standalone map regeneration command.

## Recruitment and saves

After a successful individual recruitment, `HeroLiveries.syncUnlocks()` unlocks that captain's old livery through MagicLib. Both recruitment and a granted/already-owned hero ship are required. Group partners unlock independently, not when only the leader joins. Existing saves are checked on load and periodically, including prior grants whose ships were later lost. The existing `shipGranted` flag is the historical evidence; an already-owned ship covers recruit/grant deduplication. The normal ongoing rule does not unlock from encounters, mission acceptance or ownership alone. The temporary load-only backfill below is an explicit exception for the existing save.

MagicLib remains optional. Unlocks follow its existing install-wide persistence, so starting a new save does not relock an earned livery. The sync retries if MagicLib is later enabled. Direct API calls are isolated in lazy adapter classes, so disabled runtime libraries are not resolved; rebuilding requires their API jars. The 47 rewards refer only to base hull IDs and retain ordinary removable paintjob behavior.

## Validation and remaining checks

- Asset validator: 47 native canvases, matching sprite/height/normal alpha, normalized normal vectors, lighting table paths, 47 unique locked base-hull rewards, lifecycle hooks.
- Focused JVM harness: 31 checks covering eligibility, missing optional libraries, previous-save catch-up, group member independence, idempotency/reload, lighting registration and old-tag cleanup.
- Full source compile attempted against the local SDK: blocked by pre-existing SDK mismatches in `AiSub` (`Automated.isAutomatedPenalty`) and `AiVariety` (`ShipAIConfig(ShipAPI)`). Focused tests compile the changed bridge/current hero roster against available API jars and a previous mod build for unchanged dependencies. This is not a clean target-game build. Test-only MagicLib/GraphicsLib fixtures are outside `src`. The packaged runtime update described below incrementally compiles the four changed runtime sources and preserves other shipped jar entries unchanged.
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


## Temporary ownership backfill on load

For the current old-save migration, `onGameLoad()` calls the isolated `backfillOwnedShipsOnLoad()` helper after ordinary recruitment sync. It scans hero hull IDs in the player fleet and market storage and unlocks each original livery even when `LegendState` has no recruitment/grant record. Ordinary base ships and ships for sale are excluded. Duplicate copies and repeated loads are idempotent. It does not modify captain recruitment, missions, rewards or ownership. MagicLib retains the earned unlocks install-wide. No completion flag is written when MagicLib is absent.

This ownership exception runs **only on load**, not during periodic campaign updates. Once the player's existing save has received the unlocks, remove the marked temporary call, helper and its private `unlockOwnedHero` adapter; keep the normal recruitment unlock path.

Focused JVM harness now passes 31 checks, including fleet/storage ownership without recruitment records, ordinary hull and market-stock exclusion, duplicate copies, absent-library retry, reload persistence and no recruitment-state mutation.


## Final approved batch

![Final approved group sprites and existing Last Meridian](hero_defaults/prepared_final.jpg)

The final preparation run validates all 47 source canvas dimensions, sprite/height/normal alpha, normal vectors and lighting paths. All seven newly prepared sprites restore the selected original hardware regions listed in `Hero_Fixed_Regions.json`; assertion checks compare those regions byte-for-byte before saving. As with the earlier batch, this does not replace a complete in-game weapon-alignment and lighting review. The temporary load-time ownership unlock and six phase companion assets remain included.


## Bundled runtime correction

The initial branch contained updated Java source but the unchanged main-branch `HeroHulls.jar`, which lacked `HeroLiveries.class`. Copying those files without compiling therefore did not activate ownership/recruitment unlocks. The corrected jar now contains the four changed runtime classes plus the recruitment comparator class, compiled for Java 8 against the shipped baseline jar and available API. All other existing jar entries are preserved byte-for-byte. This is an incremental runtime build, not a clean full target-SDK build. `Hero_Livery_Runtime_Build.json` records the baseline blob, replaced classes and output digest.

The 31 focused tests now compile only test fixtures/harness and run the actual packaged runtime classes, rather than compiling livery sources over the jar during the test. `check_hero_runtime_jar.py` verifies that the bundled jar contains the load, recruitment and ownership hooks and no packaged API/test fixtures; it rejects the original stale jar. Apply the updated branch including **jars/HeroHulls.jar**, fully restart the game and load the existing save. No local compilation is required for this packaged update. Phase appearance, lighting and actual save behavior still need in-game verification.


## Script-sandbox compatibility

The reflection-based library bridge was rejected by Starsector's script loader at `HeroLiveries.loadLighting()`. Both integrations now use public direct API calls in isolated static adapter classes: GraphicsLib `TextureData.readTextureDataCSV`, and MagicLib 1.6.1 `MagicPaintjobManager.getInstance()`, `isPaintjobUnlocked`, and `unlockPaintjob`. Enabled-mod checks run before adapters are called. There are no reflection references in the changed runtime classes.

The rebuilt bundled jar passes 31 focused tests, including child-loaded integration calls under a loader that explicitly rejects `java.lang.reflect` and missing disabled libraries. The packaging validator rejects reflection references as well as stale jars. No game launch is claimed. For full source builds, set `MAGICLIB_JAR` and `GRAPHICSLIB_JAR` alongside the existing SDK/LunaLib paths; these remain optional runtime dependencies.
