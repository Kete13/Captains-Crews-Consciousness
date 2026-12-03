# Eight hero sprite redraws — 3 December 2026

- Widow's Wake, Afterimage, Headsman: coherent redraws to remove mismatched pasted-looking details and ragged artifacts.
- Iron Oath II, Last Bastion II, Last Bastion III, Broken Spear II: rounded armour shells and recessed mechanical details, referencing the Legion, Enforcer, Dominator and Heron respectively, retaining their established palettes.
- The Last Meridian: full Broken Bearing design, with open segmented astrolabe ring, copper supports, navy compass-pointer spine and bone armour.

![Before and after](review.jpg)

## Integration

Eight native runtime PNGs and their sixteen height/normal maps are replaced. Art was generated individually using the built-in image tool. `2026-12-03.json` records the source output IDs and final sprite hashes. `tools/prepare_sprite_repairs.py --source-dir <generated-source-directory>` exports the source files proportionally with ImageMagick and uses the existing lighting builder. No stock RGB regions are pasted over the new paintings and no non-uniform warp is used.

Existing native canvases, hull IDs, stats, weapon-slot and engine coordinates, hull bounds, variants, abilities and missions are unchanged. This is artwork integration, not proof that every painted socket coincides with its inherited functional location. The earlier fixed-region pixel-restoration claims no longer apply to the four redrawn original hero sprites; the validation metadata now says so.

The four upgrade paintjob rewards for ordinary vanilla hulls are separate assets and are unchanged; these replacements are the unique hero ships shown in the wiki. Other hero stages are untouched.

## Checks and acceptance

All eight exports decode as RGBA, have transparent backgrounds, retain their previous canvas dimensions and differ from the old artwork. All sixteen maps have exactly matching dimensions and alpha. No Java or gameplay data changed; no JAR rebuild is needed. See `validation.json`.

Starsector was not launched. Before final acceptance, inspect each ship in refit and combat for weapon-pivot/socket alignment, engine flame/nozzle alignment, shield/collision outline and optional GraphicsLib lighting. In particular inspect Last Meridian's new open-ring gap against its inherited Apogee collision geometry. If a painted mount needs moving, adjust the artwork or verified hull geometry rather than pasting old hull fragments over it.

Proposed release: 0.81.1 (art maintenance); version metadata is unchanged pending maintainer approval. The wiki uses commit-pinned artwork and can preview this revision before the PR is merged.
