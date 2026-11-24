# Approved hero paintjobs

Registers the 18 designs approved from the numbered PR #107 review as automatically unlocked, removable MagicLib paintjobs. Only the matching unique hero hull gets each option. Defaults, weapons, engines, stats, collision bounds and recruitment are unchanged.

| Review no. | Hero | Paintjob | Hull ID |
|---:|---|---|---|
| 1 | The Unbroken | Survivor's Plate | `lh_unbroken` |
| 2 | Widow's Wake | Silver Web | `lh_widows_wake` |
| 3 | Lamplighter | Homeward Lights | `lh_lamplighter` |
| 6 | Bloodhound | Pursuit Rig | `lh_bloodhound` |
| 7 | Headsman | Final Cut | `lh_headsman` |
| 8 | Dead Reckoning | False Bearings | `lh_dead_reckoning` |
| 13 | Gilded Lie | Golden Entrance | `lh_gilded_lie` |
| 15 | Hollow Crown | Exile's Regalia | `lh_hollow_crown` |
| 17 | Last Laugh | Last Exit | `lh_last_laugh` |
| 18 | Saint Elmo | Copper Storm | `lh_saint_elmo` |
| 21 | Needle | Spatial Frame | `lh_needle` |
| 28 | Black Ledger | Director's Correction | `lh_black_ledger` |
| 29 | Redacted | Blank Record | `lh_redacted` |
| 30 | Final Notice | Firm Delivery | `lh_final_notice` |
| 41 | Carrion | Carrion Pattern | `lh_carrion` |
| 42 | Raven | Raven Pattern | `lh_raven` |
| 43 | Jackdaw | Jackdaw Pattern | `lh_jackdaw` |
| 44 | Magpie | Magpie Pattern | `lh_magpie` |

## Installation and use

Install the updated CCC files with MagicLib enabled and fully restart Starsector. MagicLib reads paintjob CSV files at application startup; loading another save alone is insufficient. Select the named hero ship in refit and open its MagicLib paintjob selector. These are paintjobs, not separate hulls or Autofit loadouts. All 18 have `unlockedAutomatically=true`, with no hidden, shiny or permanent tags.

## Asset preparation and checks

The approved concepts were prepared at their source sprite dimensions with RGBA transparency. Selected fixed mount, engine/nozzle, sensor and bay regions were restored from the original hero sprites at original coordinates; the Crow Wolves share the original Wolf hardware layout. Every restored region was checked byte-for-byte, and the prepared sprites were visually compared with the approved concepts. The region definitions and pixel/hash reports are recorded alongside this document.

The new silhouette is retained outside restored hardware regions. Low-alpha generation noise was removed before restoring original hardware. The default ship PNGs and hull definitions were not edited.

The CSV was checked against MagicLib's current loader and hull-skin matching: each registration uses the unique hero hull ID, an existing PNG path and a unique paintjob ID. Existing Red Ledger and Far Horizon entries are preserved.

## In-game acceptance remains pending

Starsector was not launched. Verify refit selection, weapon pivots, engine flames, carrier launch/recovery presentation, save/reload, switching to the default skin and exclusion from ordinary base hulls. For Dead Reckoning and Last Laugh, specifically check phase-cloak transitions and any inherited glow/deco presentation; this data-only change does not replace the engine's phase rendering. Collision bounds remain those of the original hull.

No Java changes or jar rebuild. Proposed release inclusion: next minor release (0.25.0 after current 0.24.0); no version bump included.

## Prepared sprite comparisons

![Approved concepts and prepared paintjobs 1](images/approved_hero_paintjobs_1.jpg)

![Approved concepts and prepared paintjobs 2](images/approved_hero_paintjobs_2.jpg)

![Approved concepts and prepared paintjobs 3](images/approved_hero_paintjobs_3.jpg)

