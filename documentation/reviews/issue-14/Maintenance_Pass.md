# Maintenance pass (issue #14)

A focused clean-up: no features, no rewrites. Done from source and tests only; there is no game in the build environment, so nothing here has had a measured in-game profile.

## Changes
- 22 unused imports removed (compiler-checked).
- 6 methods nothing calls removed: `LegendBarEvent.passesRoll`, `LegendDebugBarEvent.includeCachedEvent`, `Progression.roleFactor`, `Affinity.eventBackground`, `AiSub.penaltyApplies`, `FleetCommandWorld.iconOf` (each appeared once in `src` and tests).
- 3 leftover log lines removed: the Ironbound "opposition after engagement" debug line, "Command Crew box attached" (written on every Refit screen open) and the stale "Crew markers script created (0.18.7)".

## Reviewed, no change needed
- **Per-frame and campaign scripts.** Every `EveryFrameScript` (`HeroCampaign`, `GroupCampaign`, `ConversationCampaign`, `DossierActivity`, `Plugin.Sync`, `NpcCrew`, `AiVariety.Updater`, `FleetOfficerIndicators`, `RefitCrewBox`) is throttled (0.25 s to 2 s), skips combat where it should, or does a one-off scan guarded by a flag. No unbounded per-frame scans were found. With no measured problem, nothing was "optimised".
- **Static caches.** `FleetCommandWorld.cache` (weak references, cleared on despawn), `FleetRecovery.live` (reset on load, removed on rejoin), `NpcCrew.originals` (weak, capped at 2048), and the `Plugin.Sync` signature maps (bounded by the player's fleet) cannot grow without limit.
- **Saves.** No save-format changes in this pass; all removed code was unreferenced.
- **Tests.** Full sweep: 51 pass, 26 fail. The 26 are the same environment failures as on `main` before this pass (missing Kotlin runtime, missing `Bridge_Crew` data folder, classes that need the game), plus nothing new.

## Debt deferred (no follow-up issue raised; none is urgent)
- `FleetCommandWorld` (1,200 lines) and `FleetCommand` (1,200 lines) are the biggest classes and mix rules with game access; the rules already sit behind the `Handle` interface and are tested, so splitting is optional.
- Many files use very long lines, which makes review harder; a formatter pass would touch most of the code and was left out on purpose.
- The 26 environment test failures hide real regressions if they ever change; a stubbed Kotlin runtime and the data folder in CI would fix that.

## In-game playtest checklist
- [ ] Load an existing save: no errors in `starsector.log` at load.
- [ ] Open the Refit screen on a ship with Command Crew: the crew box appears.
- [ ] Open Intel > Fleet log and an officer's page: no errors.
- [ ] Open a bar and a recruitment mission conversation: options and rolls behave as before.
- [ ] Fight one battle with an AI-core captain on each side: personalities and subroutines apply.
