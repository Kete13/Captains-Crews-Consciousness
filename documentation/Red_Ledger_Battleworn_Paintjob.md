# Red Ledger — Battle-Worn paintjob

Adds the approved oxblood hero-hull redesign as an optional MagicLib paintjob for `lh_red_ledger` only. It is unlocked automatically and removable; the default sprite and ship statistics remain unchanged. MagicLib must be enabled to use the paintjob. Without MagicLib this data-only addition has no gameplay effect.

The RGBA sprite uses the original 108 × 164 canvas. Surrounding armour has a new transparent silhouette; the original weapon-mount details and bow/aft hardware have been restored at their original sprite coordinates. Collision bounds remain those of the Hammerhead.

## Validation

- Checked the CSV against MagicLib's current template and hull-skin matching code.
- Confirmed the target skin and sprite path exist; paintjob IDs and paths are unique.
- Confirmed RGBA dimensions and original mount/engine hardware at the restored coordinates; inspected the reduced sprite enlarged with nearest-neighbour scaling.
- Starsector was not launched. In-game acceptance remains pending.

## Playtest

1. Enable MagicLib and CCC, then load a save containing Red Ledger (or the Red Ledger test mission).
2. Open MagicLib's paintjob selector in refit; confirm Battle-Worn is available without an unlock requirement.
3. Apply it and inspect weapon pivot positions and engine flames in combat, plus shields and damage rendering around the altered silhouette.
4. Save/reload and confirm selection persists; switch back to the original paintjob.
5. Confirm ordinary Hammerheads and other hero hulls do not receive this paintjob.

Release proposal: include in the next minor release (0.24.0); no version bump is included here.
