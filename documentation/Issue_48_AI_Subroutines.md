# Issue #48 - AI Subroutines for AI-captained ships

Refs #48. Version bumped 0.22.1 -> 0.23.0 (approved by the maintainer). `gameVersion` stays `0.98.5a-RC8`.
This document follows the issue as rewritten on 2026-11-21 19:34 (preserve-on-removal model).

## What it does

AI Subroutines are the AI-core counterpart of Command Crew. An AI core captaining a ship can develop up to **3**
fixed subroutines for that ship and that core **type**.

| Rule | Behaviour |
| --- | --- |
| Binding | A set is keyed by ship id and core TYPE id (e.g. `gamma_core`). Two cores of the same type are interchangeable. |
| Core removed or replaced | The set is **deactivated, not deleted**. Its bonuses stop. Putting any core of that type back reactivates it. A different core type gets its own, separate set on the same ship. |
| Development | Pauses when the core is removed (no refund, nothing lost) and resumes with the remaining days when the type returns. |
| Storage | Sets are preserved. A ship in storage keeps every set. |
| Ship destroyed or lost | Its sets are destroyed. A ship must be missing from fleet and storage for 3 consecutive checks first, so one bad frame cannot cause a loss. |
| Warnings | The UI shows inactive and paused state. There is no irreversible-loss warning, because nothing is irreversibly lost by removing a core. |
| Eligibility | 60 active days of service on that ship (maintainer decision; the issue text said a provisional 90). The counter resets each time development is authorised. |
| Costs | 15,000 credits + 1 gamma core / 30,000 + 1 gamma core / 60,000 + 1 beta core, paid up front. 30 / 60 / 90 days. All tunable. |
| Affordability | If you cannot pay, the offer dialog says exactly what is missing and disables Authorise. |
| Generation | Chosen when development **completes**, weighted by hull and core, never repeating, never incompatible. |
| Bonuses | Fixed, no levelling. Core grade scales strength (gamma 1.0, beta 1.25, alpha 1.5) but never the 3-slot cap. |

## Portraits

Each completed subroutine gets a portrait drawn from the Gamma AI core portrait pool (the gamma core commodity
icon, the portraits listed in the faction file(s) named in `data/config/kete_ai_subroutine_portraits.json`, and any
explicit entries there). The choice is stored with the subroutine and never rerolled. Portraits already used on
that set are avoided while unused ones remain. Records without a stored portrait get a deterministic one on first
display. Missing image files are filtered out.

## Surfaces

| Surface | What is shown |
| --- | --- |
| Intel (Crew Board) | Per-ship "AI n/3" or "AI off"; panel with a portrait row per subroutine, inactive and paused state, Authorise button. |
| Refit | Three portrait slots with specialisation pips, dim empty slots, development progress bar, tooltip. Clicking does not open the human crew picker. |
| Fleet screen | Pip row per AI ship (grey when inactive). |
| Combat | Pip row beside the Command Crew pips, in the side colour (player, ally, enemy). |

All four use `AiIcons`: eight distinct pip silhouettes (octagon, slant, bracket, wing, hourglass, steps, sweep,
bolt), none equal to a Command Crew department shape. An optional sprite `kete_ic_ai_<id>` in the `kete_icons`
category is used when registered; otherwise the silhouette.

**Assets.** The preview sheet was approved. The eight 64x64 white-on-transparent icons are
`graphics/notablecrews/icons/ai_<id>.png`, registered as `kete_ic_ai_<id>` in `data/config/settings.json`. The pip
silhouettes are coded in `AiIcons`. Icons are drawn tinted in place of a portrait on the Refit slots and used as the row
image on the Crew Board when a portrait cannot be loaded.

## Specialisations

Tactical Coordination (autofire accuracy, weapon turn rate), Predictive Navigation (acceleration, turning),
Autonomous Repair (combat repair time, campaign repair rate, EMP damage taken), Fighter Coordination (fighter
replacement time), Phase Synchronisation (phase cloak upkeep), Resource Optimisation (supply and fuel use),
Sensor Analysis (sensor strength), Electronic Warfare (ECM rating).

Weights come from the hull and the core: civilian hulls never roll Tactical; Fighter needs bays; Phase needs a
phase hull; Electronic Warfare needs an ECM hullmod; Sensors and Resource need survey, fuel or cargo capacity;
aggressive/reckless cores favour Tactical; cautious/steady/timid cores favour Repair; fast hulls favour Navigation.

## Automation trade-off

Verified against the installed API's `Automated` hullmod (bytecode): the penalty is `MAX_CR_PENALTY`, applied as a
flat negative max-CR modifier when `inPlayerFleet ? (!noPenalty || penalty) : penalty`.

- The vanilla Automation penalty and the ship's automation status are **never altered**.
- Each subroutine adds a separate positive max-CR offset of `10% x Automated.MAX_CR_PENALTY`, total capped at 30%,
  only when vanilla applies the penalty, clamped at zero.
- Each subroutine adds +10% supply upkeep, up to +30%.
- **Both effects apply to automated hulls only** (maintainer decision). On ordinary hulls a subroutine gives its
  specialisation bonus and no upkeep or mitigation. The issue text says a plain +10% upkeep; this differs.
- Only **active** sets have any effect. Own stat keys (`kete_ai_*`) are cleared and reapplied on every sync.

## Command Crew coexistence

AI ships use the same link hullmod as Command Crew. `RefitAssignments` previously removed that hullmod from any
ship without human crew, which would have stripped it from AI ships with subroutines; that is fixed. Command Crew
save data is untouched. The issue mentions "Junior Captains"; no such system exists in this repository, so nothing
was done for it.

## NPC AI ships

Generated on first sight and stored on the core's own memory, not simulated: gamma 0-1, beta 1-2, alpha 2-3,
flagships take the better of two rolls; other AI core types use the top tier. Same compatibility, uniqueness, cap
and effects as the player.

## Where it lives

- `AiSub.java` - model, rules, generation, effects, save data (blob `nc_ai_subroutines_v1`; old records load and are
  repaired, the legacy `core` field is unused).
- `AiPortraits.java`, `AiIcons.java` - portrait pool and shared pip/icon mapping.
- `AiOfferDialog.java` - offer when a core becomes eligible.
- `Plugin.java` - 0.5 s tick advances service and development; paused screens reconcile every 10th frame.
- `Link.java`, `NpcCrew.java`, `RefitAssignments.java`, `RefitCrewBox.java`, `CrewBoard.java`,
  `FleetOfficerIndicators.java`, `CombatCrewPips.java`, `Portraits.java` - hooks and surfaces.
- `data/config/LunaSettings.csv` - `kete_ai_*` settings (Command Crew tab).

## Judgement calls to confirm

1. Any AI core type with an id is eligible; strength is 1.0 unless beta (1.25) or alpha (1.5).
2. Development and service pause while a ship is mothballed (the issue is silent).
3. A ship sold or transferred away loses its sets after 3 missing checks. This prevents duplicating sets by
   selling and rebuying; say if you would rather keep them.
4. The `ai_all.faction` portrait source is a guess at the Gamma pool (see Not verified).

## Verification performed

- Built with `build.sh` against the supplied `starfarer.api.jar`, LunaLib, lwjgl, json, log4j, jinput and XStream
  1.4.10; also compiles with `javac --release 8`. Class files are Java 8 (major 52).
- `AiSubroutineTests`: 4,049 assertions (many repeat in randomised loops) covering eligibility, service and
  development timing, resource refusal and the affordability dialog, weighting, uniqueness and cap, binding by ship
  and core type, deactivation and reactivation, paused development (including a different core type installed),
  storage, the missing-ship debounce and ship destruction, XStream save/load, portraits (pool, no reroll, legacy
  records), the four surfaces' data (not their drawing), effects and clean removal, upkeep and mitigation, NPCs,
  and paused-screen core swaps.
- Mutation-checked: removal deleting the set, reinstall not reactivating, paused development advancing, ship loss
  keeping the set, and removing the debounce each make the suite fail.
- Baseline suites still pass; a full sweep of `first_officer_tests/` gives the same 18 failures on `main` and on
  this branch (older suites expecting other constants, files or Kotlin classes).
- XStream suites need `--add-opens java.base/java.util=ALL-UNNAMED` (and java.lang, java.lang.reflect, java.text,
  java.desktop/java.awt.font) on Java 21.

## Not verified (no game engine was launched)

All OpenGL drawing and UI layout, including how the new icons look (dialog, Crew Board, Refit box, Fleet marks, combat pips); whether the portrait
pool resolves to real images; the real storage lookup; LunaLib settings display; real AI-core captain behaviour;
the real Automated hullmod interaction; other mods' effects; and the unpaused Sync tick (its fixture lacks a repair
tracker, so it is covered only by calling the pieces directly).

`gameVersion` is `0.98.5a-RC8` (confirmed by the maintainer); the stale RC4 in `AGENTS.md` was updated to match.
The committed `jars/HeroHulls.jar` previously held 14 Starsector API classes that `build.sh` never produces; the
rebuilt jar is a plain `build.sh` output without them.

## In-game self-test (optional testing aid)

`AiSelfTest` runs the checks that could not be made without the game. It is **off by default**.

1. Use a **throwaway save**. Enable Luna setting *AI Subroutines self-test* (Command Crew tab) and reload the save.
2. On the campaign map with no dialog open, press **Ctrl+Shift+F9**.
3. It adds one temporary "Self-Test Hound", grants itself credits and Gamma cores, runs the checks, then removes the
   ship and its records and restores credits and cores (it reports whether the restore matched).
4. Read the report in `starsector.log` (lines starting `[AiSelfTest]`) or `saves/common/kete_ai_selftest.txt`. A
   short summary also appears in the message log.

It checks: portrait pool resolves and every portrait loads; the eight icons load; the real unpaused Sync tick; authorise
charging exactly; development completing; effects reaching real ship stats; the Automated hullmod (vanilla penalty kept,
AI offset and upkeep only on automated hulls); core swap deactivate/preserve/reactivate; real storage lookup; ship loss.
It does **not** test any drawing or layout; those still need eyes (checklist below). Outside the game, a smoke test only
proves it does not throw and cleans up when no engine is present, so the checks themselves are untested until run.

## In-game test checklist

1. Install a gamma core on a ship. Intel > Command Crew shows "AI 0/3" for it.
2. After 60 days (or lower `Service days`) the offer dialog appears once. With too little money or no core it says
   what is missing and Authorise is disabled.
3. Authorise: credits and one gamma core are removed. The Crew Board button works if you dismissed the dialog.
4. When development ends a message names the subroutine; the row shows "AI 1/3", Refit shows a portrait with a pip,
   Fleet screen and combat show one pip.
5. Automated hull: supply upkeep +10% and the CR penalty reduced per subroutine. Ordinary hull: only the bonus.
6. Remove the core: pips go grey, bonuses stop, a message says "inactive but preserved". Put any gamma core back:
   everything returns. Put a beta core in: a separate empty set; the gamma set stays preserved.
7. Remove the core during development: it pauses with the days shown; reinstalling resumes it. No refund, no loss.
8. Put the ship in storage and out: sets intact. Scrap or lose the ship: sets gone.
9. Check the portraits look right, stay the same after reload, and are not duplicated within a set.
10. Allegiance colours: your ship, an ally and an enemy AI ship in combat.
11. Save and reload mid-development and with sets installed, including an inactive set.
12. Meet an NPC AI fleet: capabilities apply, no errors. Check `starsector.log` for `AiSub` exceptions.
