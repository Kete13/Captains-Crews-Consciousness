# Issue #3 — mission markers and Captain's Log

## Confirmed source-level trigger

`GroupMissions.act("group_customs", 35, ...)` advanced the Ghost Convoy to
stage 3 and called `getHyperspace().addCustomEntity(..., "comm_relay", ...)`.
The object was a rendezvous marker, but its vanilla type registered it as a
real communications relay. An entity in hyperspace has no star system.
The reported Captain's Log exception dereferences
`entity.getStarSystem().isInConstellation()` without a null check.

The Notable Crews placement is confirmed in source; the supplied stack trace
identifies the failing Captain's Log assumption. The complete combined-mod
crash has not been reproduced in the game in this environment.

## Changes

- Register `lh_mission_marker` as a separate, inert, interactable custom entity,
  using the existing mod icon and the API's empty `BaseCustomEntityPlugin`.
  It has neither the comm-relay plugin nor campaign-objective tags.
- Use it for the Ghost Convoy hyperspace exit, ordinary mission/contact beacons
  and the Paper Tiger escape rendezvous. Research-station objectives remain
  research stations (superseded: all objectives now use the marker types below). Mission IDs, routing tags and important markers remain.
- On load, replace only legacy `comm_relay` entities outside star systems that
  have both our objective/contact tag and a valid `$lh_story_index`.
- Preserve the marker's location, name and discovery flag; repoint objective,
  contact and escort-start references. Preserve stage, device choice and convoy.
  Rebind an existing mission opposition fleet to the replacement objective.
  Redirect a plotted course only if it pointed at the replaced marker.
- Leave real relays, other mods' relays, untagged objects and existing in-system
  relays alone. Repeating the migration makes no further replacements.
- No Captain's Log code or Intel entries are modified. No persistent state
  fields or keys are renamed. Rebuilt `jars/HeroHulls.jar` accompanies the source.

## Verification performed

- All production Java sources compiled targeting Java 8 against the available
  Starsector API (0.98a-RC7) and LunaLib libraries. The mod's declared target
  remains 0.98.5a-RC4; exact-version engine playtesting is still required.
- `MissionMarkerTests`: 17 assertions covering inert marker/contact creation,
  ordinary beacon creation, the real Ghostrunner customs action, retained
  coordinates, migration reference repair, unchanged progress, excluded relays
  and repeated-load idempotence.
- Existing GroupTests, FiveHeroTests, FiveVariantTests, GroupCombatTests,
  CrowsTests, NotableTests, FrequencyTests, ReserveDebugTests and
  ConversationTests passed.
- New JSON parsed; sprite/icon path verified against the repository tree.
- A combined compile of legacy validation sources encountered pre-existing
  missing `HeroTests` support for ReturnBarTests and a missing engine-only
  script-loader class for ScriptLoaderCheck. Those two checks were excluded;
  the remaining validation/test sources compiled. No game engine was launched.

To repeat the focused tests after building the mod:

```sh
STARSECTOR_CORE=/path/to/starsector-core LUNALIB_JAR=/path/to/LunaLib.jar \
  sh validation/run_mission_marker_tests.sh
```

## In-game acceptance checklist

1. Back up a save. Enable Notable Crews and Captain's Log on 0.98.5a-RC4.
2. Start Ghostrunner's Nothing to Declare commission. Escort the convoy through
   the patrol and customs stages; pay the 30,000-credit inspection bond.
3. Verify the hyperspace exit has its name, map marker and mission interaction;
   travel there with the convoy, fight the pursuit and confirm safe passage.
   Verify no comm-relay discovery/functional relay Intel is generated for it.
4. Load a pre-fix save at stage 3 or 4 with a legacy hyperspace relay. Verify the
   marker is replaced at the same coordinates, the stage and device choice are
   retained, the convoy remains, and any course/opposition targets still work.
5. Save/reload twice. Confirm no duplicate markers, no progress resets and no
   repeated replacement log messages. Check nearby normal relays are unchanged.
6. Exercise an ordinary beacon/contact, a research-station objective and the
   Paper Tiger escape rendezvous to check visibility and interaction routing.
7. Inspect starsector.log for Captain's Log errors and missing entity resources.

## Remaining compatibility limit

The new type prevents this mod from generating more hyperspace *comm relays*.
It does not repair another mod's saved Intel references to already removed
entities. If Captain's Log has cached an Intel entry referring to the original
relay, its null-unsafe validity check may still fail even after migration.
Reproduce this case with the actual save and Captain's Log version before
claiming full recovery. An upstream null guard remains appropriate for that
mod's support of arbitrary hyperspace entities. Do not modify its code as part
of this PR, and do not mark #3 Done before maintainer acceptance.

## Objective artwork (added after #3)

`lh_mission_marker` is now the rendezvous beacon sprite, with five more inert marker types
(`lh_marker_probe`, `_listening`, `_depot`, `_cache`, `_wreck`) chosen per mission by
`MissionMarkers.typeFor`. Objectives that used a vanilla research station now use a marker too.
Sprites are 288 px copies of the previews in `assets/recruitment_objectives` on branch
`art/recruitment-campaign-objectives`. Saves swap their own plain-beacon objectives on load.
