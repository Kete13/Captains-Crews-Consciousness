# Ninth Throne ships and liveries

Seven custom hulls and seven cosmetic vanilla-hull liveries are prepared for the
approved Valeria/Aurelian progression. Story recruitment, upgrade missions, Jack
and Jill's crew roles and succession are still separate implementation work.

## Native-size corrections after visual review

The first exported Invictus livery had bent structural beams from correspondence
warping, and the Retribution livery retained too much fine texture at native size.
Their replacement production sources are in
`assets/concepts/ninth_throne/production_corrections`. Both now use one uniform
scale/translation with area filtering, followed by native alpha/hardware
restoration. The piecewise interpolator is never called for these two skins.
Retribution's custom export also uses area filtering to reduce subpixel ringing.

Eagle and Onslaught custom sources were redrawn against native hull silhouettes,
rather than stretching the previous concepts. Source width/length ratios are
0.795 and 0.754 versus native opaque-bounds ratios 0.774 and 0.771 respectively.
The generator and tests reject future deviations over 5%. Their private geometry,
collision outlines and lighting were rebuilt against the corrected art; IDs and
donor statistics are unchanged. Earlier compact concepts remain as references.

`reviews/ninth_throne/corrections_before_after.png` compares the actual old and
new exports. Seven automated asset suites pass, including new independent native
aspect checks and a test that forbids invoking the old warper on the two repaired
skins. In-game acceptance is still pending.

| Captain / stage | Custom skin ID | Donor hull |
| --- | --- | --- |
| Valeria, initial | ccc_nt_valeria_enforcer | enforcer |
| Aurelian, initial | ccc_nt_aurelian_hammerhead | hammerhead |
| Valeria, first upgrade | ccc_nt_valeria_dominator | dominator |
| Aurelian, first upgrade | ccc_nt_aurelian_eagle | eagle |
| Valeria, shared progression | ccc_nt_valeria_retribution | retribution |
| Aurelian, shared progression | ccc_nt_aurelian_onslaught | onslaught |
| Joint final command | ccc_nt_joint_invictus | invictus |

Each skin has a private `_frame` hull and a refit-ready `_Hull` variant. Its
cosmetic MagicLib paintjob ID is the skin ID plus `_paintjob`, and applies only
to the corresponding vanilla hull. The alternative elongated Onslaught remains
a reference only. The approved compact Eagle and Onslaught are the production
concept references; corrected production sources override the Eagle and Onslaught
as described above.

## Custom hull preparation

`tools/prepare_ninth_throne.py` uniformly resizes each cropped approved custom
master and adds transparent padding. It does not warp custom pixels, impose the
stock alpha or paste stock hull fragments into custom artwork. Opaque-area
matching keeps the visual scale close to the donor without forcing the new
silhouette into an old canvas.

Measured correspondences in `tools/ninth_throne_inputs/registration.json` remap
the geometry instead. All donor weapon slot IDs, types, sizes, arcs, firing
angles and built-in weapons remain intact. All donor engine emitters, including
auxiliary emitters, remain present with their styles, sizes and angles. The
custom positions use measured artwork coordinates. Two interpolated Enforcer
missile slots are moved less than three output pixels to supported armour;
these adjustments are recorded in the generated manifest.

Collision polygons follow each output silhouette, with interior holes filled
for collision purposes. Winding follows the donor; collision/shield radii cover
the custom artwork. Combat and logistics statistics are copied unchanged from
the committed donor snapshots. No signature combat bonuses are invented here.

Both normal and height companions match the sprite canvas and alpha. Only normal
maps are registered in the existing GraphicsLib CSV, matching the project's
runtime contract. There are no phase hulls or phase glow dependencies in this set.

## Standard paintjobs

Standard liveries use measured surface fitting on the native canvas. They retain
the donor's exact alpha, weapon pads and exhaust hardware. Unsupported concept
padding is repaired with donor hull detail, rather than being exposed through a
copied alpha channel. This is separate from the custom, source-only path.
The paintjob masters contain no lettering requiring stretching. Hammerhead
decorative shoulder circles are not forced onto unrelated native central pads.
Invictus and Retribution instead use the non-warping uniform native fit described
above.

Paintjobs are registered once in CCC's existing MagicLib CSV, with no duplicate
registrations in another mod. They are locked by default. Acquiring the matching
custom ship in the player fleet or storage unlocks its livery through the
existing optional-library bridge. Ordinary donor ships and open-market stock
do not unlock them. Existing owned copies and default D-hulls catch up on load
or the normal campaign sync. MagicLib persists earned unlocks after sale/loss.
Without MagicLib the custom native hulls remain usable and the optional unlock
path does not resolve the absent library.

## Reproduction and verification

Run `python tools/prepare_ninth_throne.py`, then
`python -m unittest discover -s validation -p test_ninth_throne.py -v`.
Dependencies match the established asset tooling: Pillow, NumPy, SciPy and
Matplotlib. `data/config/ccc_ninth_throne_ships.json` records identities, sources,
output hashes, canvas sizes and placement adjustments. Review sheets in
`reviews/ninth_throne` show custom artwork, custom coordinates and native livery
coordinates against a contrasting background (green mounts, cyan engines).

Automated asset checks cover all seven pairs: unique registrations, donor stat
equality, preserved slot/engine contracts, built-ins, finite geometry, supported
mount centers, exhaust proximity, non-crossing collision outlines, radius
coverage, exact native paintjob alpha/hardware and same-canvas lighting. A
stock-RGB contamination test proves custom exports do not use donor RGB.

The changed livery bridge was compiled for Java 8 against the actual Starsector
API and MagicLib 1.6.2; the existing GraphicsLib compile fixture was isolated and
not packaged. The runtime jar was updated with only the changed integration
classes; this was an incremental rebuild, not a clean full-source build. Tests
pass 32 existing hero-livery checks and seven Ninth Throne ownership/unlock
checks. The MagicLib fixture now matches 1.6.2's `Set` return type.

No Starsector launch, save load or combat playtest has been performed. Numeric
placement and reviewed overlays do not replace final in-game verification.

## In-game acceptance

1. Restart Starsector with CCC and optionally MagicLib/GraphicsLib. Check all
   seven refit-ready variants load without missing textures or hull errors.
2. Fit every weapon slot; inspect large/medium guns, missiles, built-in TPCs,
   Retribution's pusher plate and Invictus's lidar/launch hardware.
3. Simulate each hull. Check every exhaust emitter, firing origin/arc, collision
   silhouette and shield coverage, especially the expanded fang armour.
4. Acquire a custom hull, then check its vanilla-hull cosmetic livery unlocks.
   Repeat with storage and a damaged hull; reload after selling the ship and
   confirm the livery remains earned. Open-market stock must not unlock it.
5. Apply/remove each paintjob on its donor hull and inspect visible plating,
   empty mounts and exhausts. Check native custom rendering without optional
   libraries and lighting with GraphicsLib enabled.

Proposed next version: **0.81.0**, a compatible feature addition over 0.80.1.
No version bump is applied without an approved release plan. Target remains
Starsector **0.98.5a-RC8**, author **Kete**.

## Detailed production sprite refresh — 2 December 2026

The approved detailed Eagle, Onslaught, Retribution and joint Invictus masters now drive their custom runtime sprites. Each uses uniform area-filtered downsampling, transparent padding, remapped geometry and regenerated lighting. Native paintjob sources and the original Hammerhead remain unchanged. See `reviews/ninth_throne/detailed_production_sprites.png` for the four exports at native pixel size and the individual review overlays for hardware positions.

The approved Eagle width/length ratio is 5.75% wider than the donor alpha bounds; its explicit allowance is now 6%. Onslaught remains within 5%. No nonuniform artwork scaling was introduced. All seven Python asset checks pass. In-game refit/combat validation remains outstanding.
