# Issue #48 - AI Subroutines for AI-captained ships

Refs #48. No version bump is included: 0.23.0 is proposed (new feature), pending approval.

## What it does

AI Subroutines are the AI-core counterpart of Command Crew. A gamma, beta or alpha core captaining a ship
can develop up to **3** fixed subroutines for that exact core-and-ship pairing.

| Rule | Behaviour |
| --- | --- |
| Binding | A record is keyed by the core person's id **and** the ship's fleet-member id. If either changes, the record is destroyed. |
| Core removed, replaced or moved | All subroutines are destroyed at once. Putting the same core back restores nothing. Moving a core never moves subroutines. |
| Ship lost | Subroutines are destroyed even if the core is recovered. A ship must be missing for 3 consecutive checks first, so one bad frame cannot cause a loss. |
| Storage | Preserved only while the ship sits in storage with the **same core still installed**. An unreadable storage state never destroys anything. |
| Development cancelled | Removing the core during development cancels it with no refund. |
| Eligibility | 60 active days of service on that ship (maintainer decision; the issue text said a provisional 90). The counter resets each time development is authorised. |
| Costs | 15,000 credits + 1 gamma core / 30,000 + 1 gamma core / 60,000 + 1 beta core, paid up front. 30 / 60 / 90 days. All tunable. |
| Generation | Chosen when development **completes**, weighted by hull and core, never repeating, never incompatible. |
| Bonuses | Fixed, no levelling. Core grade scales strength (gamma 1.0, beta 1.25, alpha 1.5) but never the 3-slot cap. |

## Specialisations

Tactical Coordination (autofire accuracy, weapon turn rate), Predictive Navigation (acceleration, turning),
Autonomous Repair (combat repair time, campaign repair rate, EMP damage taken), Fighter Coordination (fighter
replacement time), Phase Synchronisation (phase cloak upkeep), Resource Optimisation (supply and fuel use),
Sensor Analysis (sensor strength), Electronic Warfare (ECM rating).

Weights come from the hull and the core: civilian hulls never roll Tactical; Fighter needs bays; Phase needs a
phase hull; Electronic Warfare needs an ECM hullmod; Sensors and Resource need survey, fuel or cargo capacity;
aggressive/reckless cores favour Tactical; cautious/steady/timid cores favour Repair; fast hulls favour Navigation.

## Automation trade-off

Verified against the installed API's `Automated` hullmod (bytecode): the penalty is
`MAX_CR_PENALTY`, applied as a flat negative max-CR modifier when
`inPlayerFleet ? (!noPenalty || penalty) : penalty`.

- The vanilla Automation penalty and the ship's automation status are **never altered**.
- Each subroutine adds a separate positive max-CR offset of `10% x Automated.MAX_CR_PENALTY`, total capped at 30%.
  The offset is only added when vanilla applies the penalty, and is clamped at zero so it cannot become a bonus.
- Each subroutine adds +10% supply upkeep, up to +30%.
- **Both effects apply to automated hulls only** (your decision). On ordinary hulls a subroutine gives its
  specialisation bonus and no upkeep or mitigation.
- Own stat keys (`kete_ai_*`) are cleared and reapplied on every sync, so nothing stacks.

## NPC AI ships

Generated on first sight and stored on the core's own memory (stable across encounters and saves), not simulated:
gamma 0-1, beta 1-2, alpha 2-3, flagships take the better of two rolls. Same compatibility, uniqueness, cap and
effects as the player. NPC fleets with subroutines get the Command Crew link hullmod so the effects apply.

## Where it lives

- `AiSub.java` - model, rules, generation, effects, save data. Own versioned blob `nc_ai_subroutines_v1`;
  Command Crew's save data is untouched, so existing saves load unchanged.
- `AiOfferDialog.java` - offer when a core becomes eligible (shown once; later available on the Crew Board).
- `Plugin.java` - 0.5 s tick advances service and development; paused screens also reconcile, so a core swapped on
  the Fleet or Refit screen is caught immediately. Link hullmod and sync signature include subroutines.
- `Link.java`, `NpcCrew.java` - effect hooks.
- `CrewBoard.java` - per-ship "AI n/3" count, AI Subroutines panel and **Authorise development** button.
- `FleetOfficerIndicators.java` - three square marks (filled per subroutine) in a distinct cyan.
- `data/config/LunaSettings.csv` - `kete_ai_*` settings (Command Crew tab).

## Not met or not possible - please read

1. **Core-removal confirmation prompt.** The issue asks for a confirmation before removing a core. Core removal
   happens in the vanilla Fleet/Refit officer UI, which the mod API gives no hook to intercept. The exact warning
   text is shown in the offer dialog and in the Crew Board panel on every AI ship that has subroutines or
   development in progress, but **nothing blocks or prompts at the moment of removal**. This acceptance criterion
   is not met.
2. Development pauses while a ship is mothballed (service also stops). The issue did not say either way.
3. The committed `jars/HeroHulls.jar` contained 14 copies of Starsector API classes that `build.sh` never
   produces. The rebuilt jar is a plain `build.sh` output without them.

## Verification performed

- Built with `build.sh` against the supplied `starfarer.api.jar`, LunaLib, lwjgl, json, log4j, jinput and
  XStream 1.4.10. Also compiles with `javac --release 8`. Class files are Java 8 (major 52).
- New `AiSubroutineTests`: 3,831 assertions (many repeat inside randomised loops) covering eligibility, service
  and development timing and costs, resource refusal, weighting and compatibility, uniqueness and the cap,
  replacement/removal/transfer/ship-loss/storage rules, the missing-ship debounce, cancelled development with no
  refund, XStream save/load of exact bindings and in-progress development, repair of missing or partial save
  data, upkeep and mitigation (cap, stacking, no-penalty hulls, ordinary hulls, inversion guard), every
  specialisation's effect and clean removal, NPC ranges and stability, NPC hullmod linking, sync integration, and
  core swaps on paused screens.
- Mutation-checked: breaking the replacement rule, the mitigation cap and the uniqueness rule each made the suite fail.
- Baseline before the change: DossierCore 333, DossierRecruitment 298, DossierStory 497, CrewHub 99,
  BarSerialization 13 all pass; after the change they still pass.
- A full sweep of `first_officer_tests/` gives the same 18 failures on `main` and on this branch (older suites that
  expect different constants or files). The only difference is the new suite passing.
- XStream suites need `--add-opens java.base/java.util=ALL-UNNAMED` (and java.lang, java.lang.reflect, java.text,
  java.desktop/java.awt.font) on Java 21.

## Not verified (no game engine was launched)

Everything that needs Starsector itself: the offer dialog, Crew Board layout and button, Fleet-screen marks,
LunaLib settings display, the real storage lookup, real AI-core captain behaviour, the real Automated hullmod
interaction, other mods' effects, and the unpaused Sync tick (its test fixture lacks a repair tracker, so it is
covered only by calling the pieces directly). `gameVersion` was left at `0.98.5a-RC8` as in `mod_info.json`;
`AGENTS.md` says RC4, which looks stale.

## In-game test checklist

1. Install an AI core (gamma) on a ship. Open Intel > Command Crew: the ship's row shows "AI 0/3".
2. Wait 60 days (or lower `Service days` in settings). An offer dialog appears once. Check cost and duration shown.
3. Authorise: credits and one gamma core are removed immediately. Click **Authorise development** on the Crew Board
   if you declined the dialog.
4. After the development time, a message names the new subroutine; the ship row shows "AI 1/3", and the Fleet screen
   shows one filled cyan square.
5. On an automated hull: confirm supply upkeep rose 10% per subroutine and max CR penalty shrank by 10% of its original
   amount per subroutine. On a normal hull: only the specialisation bonus, no upkeep change.
6. Swap in a different AI core, then swap the original back. Subroutines must be gone and not return.
7. Move the core to another ship: nothing transfers.
8. Put the ship into storage with its core in; take it out: subroutines intact. Remove the core while in storage: lost.
9. Remove the core while development is running: development cancelled, credits not refunded.
10. Save and reload mid-development and with subroutines installed.
11. Meet an NPC fleet with AI cores (e.g. remnants): confirm their ships have extra capability and no errors appear.
12. Check `starsector.log` for exceptions mentioning `AiSub`.
