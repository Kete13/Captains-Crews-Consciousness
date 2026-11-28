# Expanded Needle II and upgrade class names (#141)

Needle II now retains the full forked prow and blade edges on a 160 × 336 canvas. Its save-facing `lh_needle_ii` skin ID and weapon slot IDs are unchanged. The skin uses a private `ccc_needle_ii_frame` hull definition with copied vanilla Aurora combat/logistics statistics. The committed source fixture comes from the uploaded vanilla hull archive; the frame is excluded from blueprint discovery.

The stock sprite's top-left moves to (16, 52), and the hull centre changes from (70, 123) on 128 × 280 to (86, 127) on 160 × 336. Starsector mount locations are relative to that centre, so **all weapon and engine world-space locations, spacing, arcs and angles remain unchanged**. The artwork is registered to those hardware anchors, then original protected hardware pixels are restored at their new canvas offset. No new sockets or fitting conversions are introduced.

Collision bounds follow the expanded alpha silhouette, including the forked prow and side blades. Collision and shield radii enclose the new outline; shield centre and other shield stats retain the Aurora values. Height and normal maps match the expanded alpha. The standard Aurora paintjob remains on its original canvas.

All 36 upgrade class names now retain the original hero hull's descriptor and replace only the donor class: Spatial Aurora, Executioner Harbinger/Doom, Crow Falcon/Fury, and so on. Their personal ship names (Needle II, Last Laugh III, etc.), hull IDs, mission records and paintjob names are unchanged. `hullClassName` in the manifest records the class separately from `shipName`.

Rebuild the expanded hull with `python tools/prepare_needle_expanded.py`. The full asset-preparation entry point invokes that finalisation too. It preserves other frame statistics rows if more custom frames are added.

Validation:

- `python first_officer_tests/check_hero_upgrades.py`: all 36 upgrades, stock paintjobs, protected hardware, naming and lighting pairs.
- `python first_officer_tests/check_expanded_needle.py`: world-space invariance for all 14 slots (including the hidden system slot) and 15 engines; exact stock frame statistics; new outline/radii; no crossing collision edges; all 36 class names.
- Regeneration produces identical sprite, lighting and geometry output.

No Starsector launch or real save migration test was performed. Existing save IDs and fitted slot IDs are retained; verify an already owned Needle II in refit, simulation and collision/shield display after a full restart. Check that its personal name remains Needle II and its class reads Spatial Aurora. Verify another upgrade class such as Executioner Doom. Leave #141 open for acceptance.

Version remains unchanged under the pending combined release plan; this belongs in the pending 0.26.0 release. Projects tools were unavailable; no Project status was changed.
