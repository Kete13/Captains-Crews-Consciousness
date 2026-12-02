# Ninth Throne ships and liveries

Seven custom hulls and seven cosmetic vanilla-hull liveries are prepared for the
approved Valeria/Cassian progression. Story recruitment, upgrade missions, Jack
and Jill's crew roles and succession are still separate implementation work.

| Captain / stage | Custom skin ID | Donor hull |
| --- | --- | --- |
| Valeria, initial | ccc_nt_valeria_enforcer | enforcer |
| Cassian, initial | ccc_nt_cassian_hammerhead | hammerhead |
| Valeria, first upgrade | ccc_nt_valeria_dominator | dominator |
| Cassian, first upgrade | ccc_nt_cassian_eagle | eagle |
| Valeria, shared progression | ccc_nt_valeria_retribution | retribution |
| Cassian, shared progression | ccc_nt_cassian_onslaught | onslaught |
| Joint final command | ccc_nt_joint_invictus | invictus |

Each skin has a private `_frame` hull and a refit-ready `_Hull` variant. Its
cosmetic MagicLib paintjob ID is the skin ID plus `_paintjob`, and applies only
to the corresponding vanilla hull. The alternative elongated Onslaught remains
a reference only. The approved compact Eagle and Onslaught are the production
custom art sources.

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
