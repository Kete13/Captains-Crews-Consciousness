# Commander Elian Voss and The Last Meridian

Implements the approved visual assets from the root design document for issue #78. This is an asset and hull-skin increment; Voss's recruitment mission, roster entry, command crew and proposed Dead Reckoning ability remain unimplemented under #78.

## Runtime assets

- Portrait: `graphics/portraits/legendaryhulls/elian_voss.png`, the approved 128 × 128 embedded image copied byte-for-byte. Registered as `graphics.characters.lh_portrait_elian_voss` in settings.json; it is not added to random portrait pools or assigned to an unrelated captain.
- Hull sprite: `graphics/ships/legendaryhulls/lh_last_meridian.png`, a geometry-preserving repaint of embedded `word/media/image3.png` (140 × 280). Deep survey blue, warmed bone-white armour and a small broken compass marking on the central spine follow the larger livery concept.
- Hull skin: `lh_last_meridian`, based on the vanilla Apogee; usable with `lh_last_meridian_Standard` or `lh_last_meridian_Hull`. The Survey variant reuses the existing Apogee fitting layout. No unapproved ability or custom stat bonus is introduced.

## Source provenance

`Elian_Voss_Notable_Crews_Design.docx` at the repository root, Git blob `ad30563006545eb045595ce5692f6227110e00a2`. The matching saved copy was materialized and its Git blob hash verified before extraction, because the repository file reader could not download this large binary.

Embedded image mapping: image1 = portrait master; image2 = livery concept (not authoritative geometry); image3 = original Apogee reference; image4 = compass emblem study; image5 = approved 128px portrait. Master artwork remains in the original document.

## Validation

- Original source canvas and alpha channel are exactly preserved; no silhouette or structural resampling was used for the runtime repaint.
- Six mount areas, the central sensor and four bow/antenna/aft hardware regions were restored and checked byte-for-byte against the source.
- Portrait bytes match embedded image5 exactly.
- Skin/variant/settings JSON and CSV are checked for consistent IDs and paths.
- No Java edits or jar rebuild. Starsector has not been launched; check the ship in refit/combat for weapon pivots and engine flames, and check the portrait through its registered graphics ID or when #78's captain factory is implemented.

## Test access

With a developer console capable of spawning variants, use variant `lh_last_meridian_Standard` (or the empty `_Hull` variant). The portrait may be loaded by `Global.getSettings().getSpriteName("characters", "lh_portrait_elian_voss")`; captain code should assign that path explicitly when implementing #78. This does not make Voss recruitable yet.

Release proposal: include with the next feature release (0.25.0 after current 0.24.0). No version bump in this asset PR. Issue #78 remains open.

## Alternative concept — Broken Bearing

![Sprite and portrait review](review.jpg)

The alternative develops Voss's navigational obsession through a segmented astrolabe-like survey ring, exposed ring supports, parallel instrument rails and a compass-pointer spine. It retains navy/bone-white/copper identity and differs from Far Horizon's more improvised salvage-workshop silhouette.

- [Full-resolution concept](last_meridian_broken_bearing_master.png)
- [Native-size concept preview](last_meridian_broken_bearing_concept.png)

Generated with the built-in image generator from the implemented sprite as geometry reference and the document's livery concept as paint reference. Prompt direction: segmented navigational ring, missing ring wedge, copper bearing lines, parallel survey rails and slender compass-pointer spine, fixed original mounts/engines/sensor. The result is visual concept art: generation does not certify exact mount/engine registration. It is deliberately not referenced by the runtime skin or MagicLib until reviewed and aligned.
