# Source-only custom upgrade sprites (#143)

Needle II is approved and remains byte-for-byte unchanged, including its lighting. The other 35 custom sprites are rebuilt from their existing approved concept masters using resizing and piecewise registration. No stock hull, turret pad, gun, nozzle or engine pixels are composited into those outputs. Standard paintjobs retain their already approved sprites and are also unchanged.

`prepare_custom_upgrade_assets.py` reads only stock canvas dimensions and alpha bounds. The committed `Upgrade_Custom_Registration.json` records source-art to target mount correspondences, initially located using shape matching and reviewed at concept scale. Rendering samples only the concept master. The controls move surrounding artwork with its mounting point. Registration meshes reject folds; border anchors retain the concept outline. Some concept sockets and fittings are visually ambiguous, so actual weapons fitted in-game remain the required final alignment check. No Starsector renderer was launched.

Dead Drop's approved transport artwork needs a wider canvas to avoid shearing its shoulder panels. It now uses a private Colossus-stat frame (`ccc_dead_drop_ii_frame`) with a 336 × 256 canvas, translated centre and silhouette-derived collision bounds. Its existing `lh_dead_drop_ii` skin, loadout slot IDs, weapon/engine world coordinates, stats and Network Colossus class name are retained. All pixels still come from the custom concept. This frame is pending art and gameplay acceptance along with the batch.

The production entry point `prepare_source_only_upgrades.py` regenerates the 35 sprites and lighting pairs, updates output hashes, and rebuilds Dead Drop geometry. The full upgrade-preparation entry point invokes it after the separately approved Needle II preparation. `fixedRegionPixels` is zero for these 35 custom assets. The old stock patch requirement no longer applies to them.

Validation:

- All 36 upgrade registrations, names, paintjobs and lighting pairs pass their asset checks.
- Randomising every stock RGB pixel produces exactly the same 35 custom sprites. This catches accidental stock compositing independently of visual review.
- All 35 registration meshes preserve triangle orientation.
- Dead Drop preserves every Colossus weapon/engine definition and stock CSV statistic, with translated sprite coordinates and expanded collision/shield radii.
- Approved Needle II and all 36 standard paintjobs remain byte-identical to the pre-change files.

Review sheets are in `reviews/issue-143/upgrades-1.png` through `upgrades-4.png`. They show the production sprites, not new concept art. Keep the PR in review until the user approves this batch and verifies hardpoints/exhausts in refit and simulation. Hull IDs, personal ship names, class descriptors, mission state and unlocks are unchanged. No jar changes or version bump; pending 0.26.0 remains the release target. Projects tools are unavailable.
