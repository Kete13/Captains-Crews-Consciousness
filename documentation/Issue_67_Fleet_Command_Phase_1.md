# Issue 67 – Fleet Command phase 1: persistent autonomous fleets and Intel

Part of the Fleet Command epic (#66). This phase builds the foundation only: no communications delays, threat judgement, missions or rescue yet (#68–#71).

## Switching it on
LunaLib, tab **Command Crew**: `kete_fc_enabled` (default **off**; the minimum-budget setting was removed with directed fleets). Off hides the Intel page and stops all simulation, orders and spending. Nothing is deleted: fleets and records are kept and resume if it is switched back on.

## Where it lives
A new Intel section (filter) called **Fleet management** holds both **Command Crew** and **Fleet Command**. Command Crew no longer appears under "Fleet log" or "Personal"; it keeps "Missions" while mission objectives exist. Other mod items are unchanged.

## What you can do (Intel > Fleet management > Fleet Command)
- **Create a fleet:** pick ships from your fleet (not the flagship, fighter wings or ships already in a fleet), pick a commander, pick a prepaid budget. A commander must be a human officer captaining one of the chosen ships (not an AI core, not you). The ships and their officers *move* into a real campaign fleet next to you; nothing is copied.
- **Send to…** any friendly (non-hostile, non-hidden) market, nearest first (12 shown). The fleet travels, then holds position there.
- **Recall…** to its home place (nearest friendly market at creation) or another, then holds there.
- **Add 10,000 credits** to the budget.
- **Rejoin my fleet:** when the fleet is holding position and you are next to it, all ships return to you and unspent budget is refunded.
- **Per-fleet entries and map markers:** each active fleet has its own entry in the Fleet management section, with its commander's portrait as the icon and a marker at the fleet's position on the sector map. Selecting an entry shows its details and orders. The Fleet Command overview lists all fleets and holds the Create button and past fleets.
- **History:** every event with its in-game date, latest 8 or the full list; past fleets (rejoined or lost) stay listed.

## Rules
- The budget is a prepaid pool. Running cost is each ship's monthly supply upkeep at base supply price, per day. At zero the fleet is recalled once; the trip home after that is not charged.
- A ship is in at most one fleet. A failed creation leaves no record, no charge and no missing ships.
- Ships that disappear from a fleet are recorded as lost (ids and names kept for the later recovery phase). A fleet with no ships is marked lost. A fleet that cannot be found is only marked lost after three consecutive failed lookups.
- AI Subroutines and AI Personalities treat ships in an active fleet as safe, not lost, so their records survive the ship being away.
- Saved data (`nc_fleet_command_v1`) is ids, names and numbers only; the campaign fleet is found again by an id stored in its memory.

## Known limits of this phase
- Command Crew (first officers) assigned to a ship that is away show as unassigned and give no bonuses until it returns; assignments are kept.
- The fleet uses the game's own fleet AI for movement and encounters; it can fight and lose ships. There is no threat avoidance yet (#68) and no wreck/rescue handling yet (#70).
- Orders take effect at once (no communications model yet).
- Creating happens beside you, not at a remote market.

## Verified
`FleetCommandTests` (118 checks, game replaced by a fake): creation rules, rollback, orders, budget, arrival, loss tracking, rejoin, save round-trip, switching off, AI record safety, wiring. Mutation-checked (16 mutants, all caught). Full sweep: 36 pass, same 18 baseline failures as main. `--release 8` clean.

## Not verified in game – playtest checklist
1. Enable `kete_fc_enabled`; Intel shows **Fleet Command**. Disabled: it is hidden.
2. Create a fleet of 2+ ships with a human commander. The ships leave your fleet list and appear as a fleet beside you with the commander's name.
3. Officers/captains of those ships are not duplicated and still show on the ships (check the Command Crew roster and AI Ships tab).
4. Send it to a market in another system; watch it travel on the map and arrive; the Intel history logs it.
5. Leave it, travel elsewhere, save, quit, load: still exactly one fleet, same ships and commander, budget unchanged apart from time passed.
6. Let the budget run out: it recalls once and holds at home.
7. Rejoin: ships return, the budget remainder is refunded, no duplicates.
8. Let it meet hostiles: any lost ship appears in the history as lost.
9. AI-core ships in a fleet keep their subroutines and personality after save/load.
10. Create a fleet: its entry appears in Intel straight away, without leaving and reopening Intel. Send, recall and rejoin also update the list at once.
11. With two fleets out, the map shows each at its position with the commander's portrait; selecting an entry highlights that one. (If the portraits show on the list but not the map, tell me.)
12. Switch the module off mid-campaign and load: no errors, fleets keep existing as normal fleets.
