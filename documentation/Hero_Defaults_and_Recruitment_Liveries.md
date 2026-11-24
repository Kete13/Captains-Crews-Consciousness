# Approved hero defaults and recruitment liveries

All 44 numbered redesigns, Red Ledger and Far Horizon are native hero sprites. Last Meridian retains its previously approved sprite unchanged and has matching lighting maps too: **47 native hero sprites and 47 height/normal pairs**. `Hero_Default_Validation.json` lists every hull. The maintainer approved the final set and requested merge on 24 November 2026.

## Final artwork choices

The final batch uses the swept/scalloped Ghostrunner, staggered-pod False Manifest, Needle's Eye, Dead Drop, First Voice, colour-matched Second Voice and the **earlier restrained Gallows**. The later exaggerated feather Gallows is not used. `Approved_Hero_Defaults.json` pins generated source IDs. Selected original functional regions are recorded in `Hero_Fixed_Regions.json`; the first 20 use previously prepared native assets and Last Meridian uses its approved native sprite.

Original sprite files remain intact under `graphics/ships/legendaryhulls/`. Native defaults live under `redesigns/`. Only sprite paths change in the skin definitions; stats, slots, engines, loadouts, collision bounds, missions and ship rewards are unchanged. Pixel checks verify the selected restored hardware regions; they are not a complete geometric proof of all in-game alignment.

## Recruitment liveries

Each captain's former sprite is a removable MagicLib paintjob for the corresponding **ordinary base hull**, not the hero hull. The 47 entries use stable `ccc_legacy_<heroHullId>` IDs and start locked. Recruitment unlocks each member independently, including group partners. The normal rule requires a recruited captain plus a granted or already-owned hero ship. Ordinary ownership alone does not unlock a livery. Existing qualifying recruitment records are synchronized on load and during normal campaign updates.

The **temporary ownership-only load migration has been removed**, as requested after the player's save was updated. Previously earned unlocks remain in MagicLib's install-wide unlock data; removing the migration does not relock them. No recruitment progress or ship reward is changed. Obsolete redesign-as-paintjob selections are cleared from player fleet and storage variants while unrelated paintjobs are retained.

## Lighting and phase effects

Each native default has a grayscale RGBA heightmap and derived RGBA normal map with matching canvas and alpha. The conservative procedural heightmaps follow the new silhouettes and panel regions; they are not brightness-to-height conversions or hand-sculpted geometry. GraphicsLib consumes normal maps registered by unique hero hull ID in `data/lights/ccc_hero_texture_data.csv`. Heightmaps remain editable sources. `python tools/regenerate_hero_lighting.py` regenerates map pairs from committed native sprites (Pillow, NumPy and SciPy required). Full sprite preparation additionally needs the original art staging inputs referenced by the manifests.

Last Laugh, Dead Reckoning and Last Witness include their six original `_glow1.png` / `_glow2.png` companion files beside the new sprites, as required by Starsector's implicit filename lookup. The effects are preserved byte-for-byte. The preparation tool retains them and the validator checks their presence, decoding, alpha format and canvas dimensions.

MagicLib and GraphicsLib remain optional at runtime. Public direct API calls live in isolated lazy adapter classes, invoked only after enabled-mod checks. No reflection is used by the changed runtime classes. Full source builds require the target SDK and compile-time `LUNALIB_JAR`, `MAGICLIB_JAR` and `GRAPHICSLIB_JAR` paths.

## Packaged runtime and validation

`jars/HeroHulls.jar` includes the updated Java 8 runtime. This was incrementally compiled against the shipped baseline jar, available API and verified public library signatures; all untouched baseline entries are preserved byte-for-byte. API/signature/test-fixture classes are not shipped. `Hero_Livery_Runtime_Build.json` records the baseline, changed classes and digest. Copying the whole mod, including its jar, requires no local compilation.

Validation passed:

- 47 native canvases; matching sprite/height/normal alpha; normalized normal vectors and valid lighting paths; 47 unique locked base-hull rewards.
- Six phase companion assets; a negative test detects the previously missing Last Laugh glow.
- Visible source pixels inside selected hardware regions on 26 newly prepared hulls are unchanged after final PNG export.
- Every non-sprite property of all 47 skin definitions matches the original main-branch definition.
- 32 focused JVM checks run the packaged runtime, including recruitment eligibility, independent group unlocks, optional/absent libraries, repeat loads, saved unlock preservation, rejection of ownership-only unlocks, migration cleanup and a reflection-blocking child loader.
- Packaging checks require the load/recruitment/library hooks and reject stale jars, forbidden reflection, API/test fixtures and any remaining temporary ownership migration.

The maintainer approved the change; Starsector was not launched in this workspace. A clean full source build against the available local SDK remains blocked by existing API differences in `AiSub` and `AiVariety`; the modified runtime classes compile and their packaged checks pass. Suggested release version remains **0.25.0** from 0.24.0; no version bump was applied.

## Native sprite review sheets

![Prepared defaults 1](hero_defaults/prepared_1.jpg)
![Prepared defaults 2](hero_defaults/prepared_2.jpg)
![Prepared defaults 3](hero_defaults/prepared_3.jpg)
![Prepared defaults 4](hero_defaults/prepared_4.jpg)
![Prepared defaults 5](hero_defaults/prepared_5.jpg)
![Final groups and approved Last Meridian](hero_defaults/prepared_final.jpg)
