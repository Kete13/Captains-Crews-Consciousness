# Issue 16 — NPC crew counts and combat pips

## Behaviour

New eligible NPC ships retain the existing one-in-three crew prevalence. For selected ships, choose a count from 1 through the configured ship capacity with descending integer weights `capacity, capacity-1, ..., 1`. This favours smaller crews while allowing every count. The current default capacity is six, with a LunaLib setting from one to six; NPC generation and active bonuses now respect the same capacity as player assignments.

At capacity three, the unconditional probabilities for counts 0, 1, 2, 3 are 66.67%, 16.67%, 11.11%, 5.56%. At capacity six they are 66.67%, 9.52%, 7.94%, 6.35%, 4.76%, 3.17%, 1.59%. Count selection runs once, before role selection, using the existing stable fleet/ship/captain seed.

The previous generator filled every selected ship to three and topped partial saved crews up to three on subsequent inflation. It also replaced the faction-weighted generated role with an unrestricted uniform role choice. The replacement filters eligible roles and used departments before applying the existing faction role preference weights. Faction familiarity weighting and the one-third selection gate are retained.

Saved zero, empty, partial and full decisions are preserved. A legacy single officer is wrapped in a list without adding companions. Existing full crews therefore stay full; newly generated ships demonstrate the new distribution. Lowering the capacity suspends excess active officers without deleting their saved records; increasing it restores eligible saved officers but does not top up an old crew. A ship still cannot activate duplicate departments or roles requiring unavailable phase/carrier equipment. NPC officers do not enter the player roster or payroll.

## Combat indicator

One small outline mark per active crew department, in department order, to the right of the captain portrait in the upper-right ship-info fanout, aligned with its vertical centre. Eight screen pixels per mark and twelve pixels between centres keep the indicator readable at different camera zoom levels. No portrait textures or department colours are used.

| Department | Shape |
| --- | --- |
| Command and Tactics | Triangle |
| Engineering | Square |
| Science and Intelligence | Diamond |
| Navigation | Chevron |
| Operations and Logistics | Hexagon |
| Medical and Personnel | Cross |

All marks on a ship share its allegiance colour: green for the player side, yellow for allied ships, red for enemies. Original bright allegiance colours with 55% opacity reduce brightness; opacity also follows the viewport fade. A subdued black outline separates them from backgrounds. Neutral entities, fighters, station modules, hulks, removed ships and contacts outside player fog-of-war visibility are excluded. Hide the marks with the HUD or while an interaction dialog is showing. Paused visible battles retain the marks.

Rendering uses the existing combat plugin and its battle-scoped crew cache. No new campaign polling, portrait loading or per-frame crew generation is added. Existing progression observation remains intact.

## Refit portrait display

The shared portrait mosaic previously clamped its layout to four cells. Five and six crew now use a centred three-column, two-row grid, with a centred final row for five. Existing layouts for one through four are retained. Every cell draws the actual assigned officer portrait in roster order; the refit tooltip and picker behaviour are unchanged.

## Validation

Production source compiles for Java 8 against the available Starsector API and LunaLib dependencies. This is not an in-game Starsector 0.98.5a-RC4 playtest.

`NpcCrewCountTests` samples 120,000 decisions for each capacity from zero through six (840,000 decisions total), verifies the expected weighted distribution, deterministic seeds and constrained faction preferences. `NpcCrewTests` checks real decoration through proxy fleets, persistent decisions and identities, department uniqueness, eligibility, legacy single officers, combat copies and player fleet isolation. `CombatCrewPipTests` checks distinct geometry, stable category ordering, allegiance colours, visibility and HUD/lifecycle exclusions without invoking OpenGL.

The existing `FamiliarityCampaignTests` clock mock throws a NullPointerException from its unhandled `getTimestamp` method. Recompiling the unchanged main versions of all three modified existing production classes reproduces the same failure. This fixture limitation is recorded separately from passing tests.

## In-game acceptance

1. Back up a save. Inspect several newly spawned pirate, independent and major-faction fleets. Existing generated fleets retain their saved crews, so use fresh fleets to assess count variation.
2. Test capacities one, three and six through LunaLib. New eligible ships should include zero and intermediate counts, never exceeding the cap or repeating a department. Revisit and reload the same fleet to check counts and identities remain stable.
3. Fight with player and allied ships against enemies. Check green/yellow/red marks above visible ships, matching their active crew counts. Verify department shapes remain readable when zooming and pausing, sit just to the right of the captain portrait and have the reduced brightness. Inspect a refit ship with six assigned crew and confirm all six actual portraits appear in the mosaic.
4. Check hidden enemies do not reveal marks through fog of war. Destroy a crewed ship, deploy fighters, hide the HUD, open a dialog and test retreat/removal. Marks should disappear in each applicable case.
5. Check player assignments and NPC familiarity bonuses, including a non-carrier and a phase ship. No portrait overlays should appear.

Proposed release: **0.23.0**, because this adds combat UI alongside the NPC count fix, based on main 0.22.1. Metadata is unchanged pending version approval. Author Kete; compatibility 0.98.5a-RC4. Issue 16 remains open pending maintainer testing. GitHub Project status is unavailable through the current connector and has not been changed.

Follow-up verification: full production compilation and five targeted suites pass after the positioning, brightness and six-portrait changes. GroupPortraitTests validates non-overlapping layouts and actual drawing of all six portraits; CombatCrewPipTests covers fanout positioning across zoom scales and reduced/fading opacity. ShipPortraitTests confirms no combat crew portrait drawing. NPC persistence and count-sampling regressions also pass. In-game positioning and visual readability still require maintainer testing.
