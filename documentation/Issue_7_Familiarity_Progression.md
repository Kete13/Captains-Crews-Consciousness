# Issue #7 — familiarity stopped after combat/simulator use

## Cause and reproduction

Both `Plugin.Sync.advance` and `NpcCrew.advance` returned immediately whenever
`Global.getCombatEngine()` was non-null. The API implements that getter as a
stored engine reference; the active state is separately available through
`Global.getCurrentState()`. Engine existence is therefore not a reliable
campaign-versus-combat check.

At the original growth rate, the focused regression ran the actual `Plugin.Sync` in `GameState.CAMPAIGN`
with a retained engine reference. Before the fix, 30 simulated campaign days
left progress at **0 days**. The original fix recorded **30 days**. Following
the approved tenfold slowdown below, that same service duration now adds
**3 legacy progress units**; the test uses the new expected value.
The equivalent NPC service path is covered as well.

## Changes and compatibility

- Replace only the two engine-existence guards with an explicit
  `GameState.COMBAT` check.
- Continue suspending player and NPC service during actual combat; retained
  engines no longer block subsequent campaign updates.
- Retain the underlying diminishing-return curve, active-service rules, named
  established pairings, update intervals, salary, role bonuses and saved
  keys/fields. The later owner-approved tier/rate change is described below. This does not implement automatic captain/crew moves.
- Keep the default debug setting off. No historical time is backfilled: a
  frozen save resumes from its saved relationship histories after updating.
- Include a rebuilt `jars/HeroHulls.jar` from the production source.

## Validation

- The new retained-engine regression was run before the production fix and
  failed with `0.0 expected 30.0`; it passes after the change.
- `FamiliarityCampaignTests`: 24 assertions exercising actual player/NPC update
  services, retained engine, actual combat pause/resume, UI/stat refresh,
  captain/crew transfers, separate histories, restored captain identity and
  on-load migration, reserves, mothballing and interval accounting.
- The restored-identity test models loading through fresh captain objects and
  the existing migration function; it is not an engine save-file round-trip.
- Production and available test sources compiled targeting Java 8 against the
  local 0.98a-RC7 API and LunaLib. Declared compatibility remains 0.98.5a-RC4.
- Broader run: 31 of 34 suites passed. Three failures also reproduce on the
  unmodified production baseline: RoadmapTests/ThreeOfficerTests still assert
  fixed three-slot capacity despite configurable capacity, and NotesUpdateTests
  expects an older Fleet-badge UI hook. They are not fixed in this scoped PR.
  NotesUpdateTests' combat fixture was updated to explicitly set COMBAT rather
  than treating engine existence as combat; its later badge failure remains.
- As previously documented, the legacy ReturnBarTests references missing
  HeroTests support, and ScriptLoaderCheck needs an unavailable engine loader
  class; those checks were excluded from local compilation.
- No Starsector game launch or in-game playtest was performed.

Repeat the focused checks after building the JAR:

```sh
STARSECTOR_CORE=/path/to/starsector-core LUNALIB_JAR=/path/to/LunaLib.jar \
  sh first_officer_tests/run_familiarity_campaign_tests.sh
```

## In-game acceptance checklist

1. Assign an ordinary Command Crew officer to a human captain. Record their
   familiarity multiplier and service days in Intel. Use a pairing below the
   cap; an intentionally established named pairing can already be at x3.
2. Open and close a combat simulator, then advance 10–30 campaign days.
   Verify service days, multiplier and ordinary ship talent increase.
3. Fight a real battle, return to campaign and repeat. Confirm growth resumes
   without gaining the battle's elapsed time as campaign service.
4. Move both captain and officer manually to another ship. Confirm their
   relationship is preserved. Use another captain briefly, then switch back;
   confirm separate histories and restoration of the original pairing.
5. Save/reload, advance more campaign days and verify continued growth. Check
   reserve and mothballed officers do not gain active service time.
6. Check staff in an NPC fleet while it remains in the player's current
   campaign location, including after a battle. Off-screen service remains
   outside this system's existing scope.

## Campaign judder follow-up

The supplied starsector(9).log has no repeating runtime error in the latest
session that establishes the cause of the map judder. No in-game frame timings
or profiler samples are available, so the visible symptom is not claimed fixed.

A headless operation-count test identified avoidable work in the now-resumed
half-second synchronisation path: a 30-ship forced refresh materialised the
player fleet list **1,052 times**. A snapshot scoped to the synchronous refresh
reduces that to **one** list copy and provides indexed member lookups. It is
released in a finally block, including on an exception, and never saved or
reused by a later update.

Familiarity-only changes previously also triggered full updateStats calls,
rerunning installed hullmods. Separate structural and talent signatures now
let this path update only ordinary role modifiers. Captain, crew identity,
role, advancement, traits, affinity and fleet-support changes still trigger the
full rebuild; explicit force refreshes still rebuild too. The same talent
rounding and update interval are retained, and no campaign progress is paused.

CampaignSyncWorkTests verifies the operation counts, zero full rebuilds on a
familiarity-only refresh, cache cleanup and new/unassigned member visibility.
It compares direct versus forced full-refresh stat values for every current
recruitable role. For in-game testing, use the same fleet and route before and
after this PR update, at normal and accelerated time, and verify familiarity
continues to grow. If the map still judders, actual frame-time profiling is
needed to separate remaining work here from other mods.

## Owner-approved tier and growth-rate update

- Ordinary talent now uses completed 0.5 familiarity tiers: x0.5, x1.0, x1.5,
  x2.0, x2.5 and the existing x3.0 cap. Partial progress never grants a partial
  tier (for example, 1.27 gives x1.0). The underlying diminishing-return curve
  and cap behavior are retained; higher tiers continue taking longer.
- Each future calendar day of eligible service adds **0.1 legacy progress
  units**, so future progress accrual is ten times slower for player and NPC
  crews. Existing saved history values are not reset or rescaled. The saved
  field remains named serviceDays for compatibility; after this change it is
  a progress accumulator, not a literal count of calendar service days.
- The UI therefore replaces the old day count with the effective multiplier,
  next threshold and percentage towards it. Established named partnerships
  still start at x3.0. Other ordinary/signature/fleet-support rules are unchanged.
- daysFor remains an inverse-progress helper for NPC seeds/tests. It rounds the
  inverse result upward by a float ULP if needed so an exact seeded threshold
  is not accidentally placed below that threshold due to floating-point error.
- Existing progress is retained, but ordinary bonuses round down to the last
  completed tier. New x0.5 pairings reach x1.0 after about 268 calendar service
  days. Time to later tiers still has diminishing returns.
- FamiliarityTierTests covers exact thresholds, below-threshold behavior,
  tenfold future progress, saved-history retention, stable interim bonuses,
  live tier activation and established named partners. Performance parity tests
  deliberately cross a tier, and the actual player/NPC campaign tests use the
  slower expected accrual. No in-game playtest of this balance change occurred.

## Release and sign-off

Based on the checked default branch's `0.20.0`, the proposed release is
**0.20.1** (compatible bug fix). The version has not been changed without an
explicitly approved release bump. Reconcile with any newer release before
merging. Leave issue #7 open until maintainer in-game acceptance. Project
status could not be updated through the available connector.
