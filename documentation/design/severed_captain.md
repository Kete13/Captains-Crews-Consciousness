# The severed captain (with Convergence)

Status: draft for maintainer approval. Nothing here is implemented. Written after reading both repos (Notable Crews at main, Convergence at 4e55d3f).

## Decisions already made
- **Convergence only.** She exists only when the `convergence` mod is enabled. Nothing changes without it.
- **One fixed character**, written by us, not rolled from freed captains.
- **Portrait supplied by the maintainer.** No placeholder art ships. Until the file exists she cannot be offered.
- **Ships: three Convergence "Severed" hulls** (the existing `conv_*_hybrid` skins), no new hull art.
- **Joins as a reward from the Galatia Academy.**

## Premise (draft, for editing)
A captain the Convergence took and the Academy cut free, not whole. She remembers the lattice more than she remembers herself, and she stays with the player because severed hulls are the only ships that do not feel like cages to her. Working name and voice are open (see questions). The draft assumes a woman, matching the existing severed pool; this depends on the portrait supplied.

## How she is offered
The reward belongs to Convergence's Academy dialog (`research/AcademyDialog.java`), so the trigger lives there and calls into us:

1. Convergence tracks freed captains (`FreedCaptains.free`). Once the Academy has freed **N** captains (proposed 3, a Convergence setting), the next Academy visit adds an option: one patient will not be released to anyone but the player.
2. Accepting runs a Convergence-authored scene, then calls `kete.fo.CrewApi.recruitHero(key)` through a method handle, exactly as `SeveredCrew` already reaches `CrewApi`.
3. Our `recruitHero` adds her through the normal hero recruitment path (`LegendRecruitment`), so slots, departures, rehire and the Fallen fleets record work as for every hero.
4. If either mod is missing or old, the option simply does not appear.

This needs `CrewApi.VERSION` 2 (new method `recruitHero`, plus `heroAvailable(key)`). `VERSION` is already exposed for exactly this check.

## Ships
Hero variants must be loaded only when Convergence is present, because a variant naming a missing hull breaks loading. So the three variants (`_Hull` stage ships) are shipped **inside Convergence**, next to the skins they use, and our stage plan refers to them by id only at runtime when Convergence is enabled.

Proposed line, rising by hull size (all have severed skins today):
| Stage | Hull | Size |
|---|---|---|
| 1 | Wolf (Severed) | frigate |
| 2 | Medusa (Severed) | destroyer |
| 3 | Odyssey (Severed) | cruiser |

Severed ships carry ordinary mounts (Convergence rule), so each stage ship has a normal weapon loadout by default. Upgrades use the standard hero refit (`HeroUpgradePlans`).

## Mechanics
- Normal hero captain: unique signature skill, personality, ship-of-legend hullmod, upgrade stages, service record.
- **Signature skill (proposal): Lattice Rapport carried over.** Convergence already gives freed captains "Lattice Rapport" on severed and Convergence ships. As a hero she gets a signature skill themed on it. Exact numbers to be agreed, kept modest next to the other heroes.
- She counts as an `convergence_severed` tagged crew member so Convergence's severed fleet benefits treat her consistently. To confirm, since she is a captain and not command crew.

## Work, in order
1. **Notable Crews:** hero definition and data file; `CrewApi.recruitHero` / `heroAvailable` (version 2); tests against fakes.
2. **Convergence:** the three stage variants; the Academy option and scene text; the call into `CrewApi`; a setting for N.
3. **Both:** changelog, jar, and an in-game test script. I cannot launch Starsector, so everything is verified against fakes only until you playtest.

## Answered
- Threshold: **3 freed captains** before she is offered (confirmed).
- She **does count as severed crew** for Convergence's fleet benefits, as well as being a hero (confirmed).

## The API (built first, PR on `feat/crewapi-hero`)
`CrewApi.VERSION` 2. Convergence calls, through method handles:
- `registerHeroStages(key, hullIds, variantIds, shipNames)` at load: element 0 is her starting ship, then each upgrade stage. The variants live in Convergence.
- `heroStatus(key)` / `heroAvailable(key)`: UNKNOWN, MOD_MISSING, NO_SHIPS, AVAILABLE, LIMIT, DEPARTED, BETRAYED, RECRUITED.
- `recruitHero(key)`: RECRUITED or the reason. Respects the hero limit and grants the starting ship; upgrades, rehire and departures then behave as for any hero.
- Her key will be `convergence_severed`. This mod defines it (roster index) once her name, portrait and skill are agreed; until then `heroStatus` is UNKNOWN.

## Open questions for the maintainer
1. Her name and gender, and the portrait file (path and size).
2. The three hulls above, or other severed skins?
5. Save compatibility: new hero indexes extend the hero list; safe for existing saves as in the Ninth Throne release.
