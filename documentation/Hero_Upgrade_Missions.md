# Timed hero ship upgrade missions

Refs #122; depends on the 36 hull stages registered in #121. Proposed combined
release: **0.26.0**, without changing `mod_info.json` pending release approval.

## Player flow

1. A recruited captain accumulates **45–75 days in the player's officer roster**.
   The threshold is rolled once per upgrade stage and saved. Unassigned roster
   service counts; time away with Fleet Command, dismissal, or a refit does not.
   Existing saves begin accumulating on installation; no service is guessed
   retroactively. Octavian's timer starts only after both Chen and Mercer have
   returned from their first upgrades.
2. The captain initiates a portrait conversation when campaign UI is free. It
   names the required standard vanilla hull and proposed II/III ship. Multiple
   eligible captains queue instead of opening overlapping conversations.
3. The request remains in **Command Crew → Recruitment & Missions → Missions**.
   Missing the hull or choosing to wait takes nothing and has no deadline.
   Acquire it and reopen **Contact captain / hand over donor** in that card.
   This opens the portrait conversation inside Intel, where donor selection and
   confirmation work without launching a second game dialog.
4. Select a particular ship and explicitly confirm. **The cost is that donor
   ship and this captain's 30-day absence. There is no credit fee.** Other
   officers and Command Crew stay; the old hero ship is left in the fleet.
5. The actual donor is held outside the fleet and converted. Its member ID,
   weapons, wings, fitted/permanent/S-mods, D-mods, hull condition and CR persist.
   The captain's original OfficerData/person persist, including skills and XP.
   Stock MagicLib livery-selection tags are removed so they cannot override the
   new approved custom sprite. Unrelated variant tags remain.
6. After **30 campaign days**, the captain contacts the player with the nearest
   non-hostile, visible market. Intel shows the destination and map button.
   If the market disappears or turns hostile, the destination is relocated.
   If no safe market exists, the completed refit waits until one is available.
7. Travel to the indicated market and use **Contact captain / collect upgraded
   ship**. The fleet must be in its location and within docking/communications
   proximity (500 units or the market entity's radius plus 200). The same
   captain returns commanding the converted donor. Collection also unlocks the
   matching standard-hull paintjob in MagicLib. Collection has no deadline.
8. If another stage exists, roll a fresh 45–75-day service period from return.
   The 36 approved plans are finite; no extra cruiser/capital stages are invented.

## Donors and retained personnel

The hull ID must be the exact requested stock hull or its generated
`_default_D` damaged form. Faction skins, other custom hulls, the player's
flagship and player/AI-core-piloted ships do not qualify. Assign another
flagship and remove an AI core first. Bring stored ships into the active fleet.
Weapons and all fitting travel with the donated ship for the refit period;
they are not refunded or newly generated. Generic crew cargo is not taken.

Removing the hero from the officer list prevents normal assignment during the
absence. Their regular roster allowance remains reserved. Recruitment's
dismissal checks explicitly account for upgrade absences, preventing a second
recruitment or accidental dismissal. Existing captain-to-Command-Crew
associations put specialists into reserve while their captain has no ship and
allow them to follow on return, subject to ordinary compatibility rules.

## Persistence and transaction safety

`ccc_hero_upgrades_v1` holds per-captain progress, the real held ship and officer,
the destination ID, presentation flags, history and Intel reference. The
campaign driver is transient and reinstalled on load without resetting data.
Intel is indexed directly from saved records if the manager omits hidden cards.
Completed upgrade cards/history remain readable. Portrait notifications point
to the consolidated hub, not an inaccessible hidden standalone entry.

Requirements are checked at the final confirmation, including captain presence,
exact donor identity and stage. Failed handovers/collections roll back their
fleet/roster edits. Repeated or stale callbacks cannot take a second donor or
grant another ship. The automatic dialog's UI reference/callback and the inline Intel conversation
selection are transient, so
the persistent state does not serialize an Intel panel/lambda graph.

## Verification performed

- Clean Java 8 compilation of all new/changed classes against the existing mod
  jar and **real Starsector API/LunaLib dependencies**, without compile stubs.
- Executed lifecycle checks for threshold boundaries, paused service,
  prerequisites, no deadlines, 30-day refits, all 36 stages and repeat delays.
- SDK-backed in-memory integration tests exercise automatic requests,
  missing-hull Intel reopening/indexing, selected-donor handover, retained
  identities/fittings/condition, reserved officer capacity, departure exemption,
  failed-transaction rollback, safe-market relocation and duplicate prevention.
- XStream round trips for request/refit progress, presentation flags, Intel and
  history; checks exclude transient dialog callbacks from serialization.
- Existing regression suites: **29 captain-departure checks and 99 crew-hub
  checks passed**.

Reproduce focused tests with `first_officer_tests/run_hero_upgrade_tests.sh`
and `STARSECTOR_CORE`/`LUNALIB_JAR`. On modern JDKs pass the necessary old-XStream
module opens through `HERO_UPGRADE_TEST_JAVA_OPTS`; this is a test-runner setting,
not a change to the game's VM arguments. Check plan/asset consistency with
`python first_officer_tests/check_hero_upgrade_plans.py`.

The bundled jar contains the freshly compiled mission/changed classes and keeps
unrelated entries unchanged. No SDK interfaces, test doubles or test classes
are included. This is an incremental SDK build, not a clean build of every
unmodified mod source. No Starsector renderer or campaign playtest was run.

## In-game acceptance still required

- Existing save/new game: wait for a request, decline without a hull, save/load,
  acquire a donor, reopen its Intel card, choose/confirm exactly one ship.
- Verify only the chosen donor and hero depart; old hero ship and all personnel
  remain, with Command Crew associations retained and regular officer capacity
  unaffected. Save/load while the real ship/officer are held during refit.
- Refit 30 days, verify portraits/destination/map, hostile/destroyed-market
  relocation, indefinite collection, physical rendezvous and original fitting.
- Save/load at READY, collect once, confirm skills/XP/S-mods/D-mods and custom
  appearance, then test an eligible III stage and the Ledger leader dependency.

Keep #122 open until acceptance. GitHub Project status was not changed because
Projects tooling is unavailable in this session.
