# Issue #7 — familiarity stopped after combat/simulator use

## Cause and reproduction

Both `Plugin.Sync.advance` and `NpcCrew.advance` returned immediately whenever
`Global.getCombatEngine()` was non-null. The API implements that getter as a
stored engine reference; the active state is separately available through
`Global.getCurrentState()`. Engine existence is therefore not a reliable
campaign-versus-combat check.

At the original growth rate, the focused regression ran the actual `Plugin.Sync` in `GameState.CAMPAIGN`
with a retained engine reference. Before the fix, 30 simulated campaign days
left progress at **0 days**. The original fix recorded **30 days**. The final fixed schedule below counts those **30 calendar service days**
but leaves the effective tier at x0.5 until day 50.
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

## Final owner-approved timing: 0.5 per 50 active service days

This fixed schedule supersedes the earlier request for tenfold slower growth
and diminishing-return timing. A new ordinary pairing has these effective
multipliers: day 0 x0.5; day 50 x1.0; day 100 x1.5; day 150 x2.0; day 200
x2.5; day 250 x3.0. Partial progress has no partial bonus. Player and NPC crews
use the same schedule. Existing named established partnerships remain x3.

Previous 100-day linear-model saves keep their recorded service days, now
evaluated against the 50-day thresholds. The serviceDays map is retained,
with a per-officer familiarityModel flag.
Old officers (flag 0, including previous saves and the earlier development
iteration) convert lazily and once: the old exponential curve is evaluated,
then mapped to the equivalent position on the new linear schedule. This
preserves earned raw familiarity, although the effective multiplier rounds
down to the completed tier. Newly generated histories use flag 1. No pairing
is reset or given retroactive extra progress. Converted historical offsets
represent equivalent progress, not a claim about actual calendar days served.
Future eligible service accrues normal calendar days up to the 250-day cap.

The UI shows the effective multiplier, next threshold and percentage progress,
and explicitly explains the 50-day schedule. Transfer/reassignment and saved
pair identities are retained. FamiliarityTierTests covers all days from 0 to
250, exact and below-threshold boundaries, legacy conversion, idempotent
conversion, live tier activation and established partners. The campaign and
NPC service tests use the final schedule, and parity tests cross a tier.
No engine save-file round-trip or in-game playtest of this balance change
occurred; verify an old save converts once and each 50 eligible days grants
exactly one tier. The same three baseline suite failures remain.

## Release and sign-off

Based on the checked default branch's `0.20.0`, the proposed release is
**0.20.1** (compatible bug fix). The version has not been changed without an
explicitly approved release bump. Reconcile with any newer release before
merging. Leave issue #7 open until maintainer in-game acceptance. Project
status could not be updated through the available connector.
