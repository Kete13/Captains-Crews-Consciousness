# Command Crew auto-assignment

Refs #13. Replaces the Crew Board's roster-order, least-populated-first action. Runs only on clicking **Auto-assign idle officers**, never on a recurring campaign tick. Visible filters do not restrict the fleet search.

## Preserved rules

Existing assignments remain fixed. The existing captain-transfer reconciliation runs first, so transfers requested by moving captains are honoured. Unplaced officers with a retained captain association are not reassigned to another captain; manually unassign them to release that association. Captainless, AI/automated, mothballed and fighter-wing recipients cannot receive crew. All live validation, configured slot limits, carrier/phase requirements and department restrictions apply. No save fields or role mechanics change. Affinity and remembered familiarity use the existing production functions, including established named pairings and 50-day tiers.

## Objective and search

Use a bounded beam search over complete alternative fleet plans, including leaving an officer in reserve. Retain the best 128 partial plans after considering each officer. This allows an earlier officer to take a second-best ship to leave a scarce match for someone else. It is a deterministic heuristic, not a proof of the global optimum on large fleets. Small test fleets are checked against exhaustive enumeration.

Ships and officers are sorted by their persistent IDs. Each candidate placement adds useful direct talent, the change in strongest-provider fleet support, and a small coverage reward. Exact score ties prefer more useful placements, then lexicographic ship placements for sorted officer IDs (reserve last). Existing assignments are not candidates for relocation. Repeated clicks cannot reshuffle them.

### Reviewable scoring policy

These are assignment estimates, not new game bonuses. One fully useful standard ship-role talent is one utility unit. For each role, normalise the capability metric by the highest value in the active fleet. Multiply by `(advancement + applicable affinity) × captain familiarity`, using production functions. Cross-role utility is intentionally normalised; unlike raw percentage addition this does not automatically value a 10% repair bonus above a 3% weapon bonus.

| Roles | Capability estimate |
| --- | --- |
| Weapons, PD, projectile, missiles, missile magazine | Fitted relevant weapon count; finite non-regenerating missile magazines for ammo |
| Fire control | Fitted weapons and available aiming-accuracy headroom; cap talent contribution to remaining headroom |
| Flight, flight-deck, hangar | Modified fighter bays |
| Strike coordinator | Fitted bomber wings |
| Shields / shield technician | Shield presence and shield efficiency / modified upkeep |
| Armour, hull, flux | Relevant hull armour, integrity, dissipation or capacity |
| Logistics, fuel, cargo, sensors | Modified maintenance, fuel cost, cargo or sensor stat |
| Chief engineer | Existing weapon/engine malfunction risk; zero risk has zero direct value |
| Science | Actual hull-size survey reduction scale |
| Phase systems | Phase hull only |
| Other broadly applicable roles | Equal baseline usefulness |

Fleet support follows the actual strongest-active-officer rule (including advancement, Mentor, and persistent-ID tie-breaks). Ship-only specialisations contribute none. Duplicates replace rather than sum; baseline providers are included. The fixed +1 burn is counted once, regardless of advancement. Ordinary support uses its production 20% talent scale. The four provider-only roles apply support value only on the selected provider's hull; ordinary shared support evaluates all active ships, including ships ineligible to receive crew. Special fleet repair/hull/weapon-turn benefits are represented as baseline shared utility, not their ordinary ship talent. Affinity/familiarity do not multiply fleet support, matching the implementation.

Coverage adds `0.15 / (1 + existing or planned crew count)` for a useful placement. An empty ship gets 0.15, a second officer 0.075, and so on; substantial talent gains can outweigh coverage. No primary-search coverage reward is given when a placement adds no direct or incremental support utility. After that search, an exact maximum-flow pass fills all remaining legally compatible slots, regardless of zero or capped current benefit. It can reroute flexible reserve officers to leave scarce compatible slots for others. Productive placements remain fixed; existing assignments and captain-linked reserves remain protected. A final idle unlinked officer has no legal free placement left. This maximises additional placements given the fixed productive plan; it does not rebalance that plan or existing crew. Salvage direct value uses a concave `2 × sqrt(1 + total)` utility curve, including existing providers, to discourage overvaluing repeated salvage contributions.

These metrics estimate fit from the current loadout. They do not simulate battles or predict future refits, survey targets, salvage loot or third-party stacking formulas. The salvage curve is an assignment heuristic, not a replacement or exact reproduction of vanilla's salvage formula. Ammo integer rounding, target-specific survey minimums, ECM deployment composition and third-party caps are still applied by the game; the search does not claim to predict them exactly. Balance weights are isolated constants for review.

## Result and verification

The board reports officers assigned, destination ships, affinity matches, familiar pairings, officers left idle and preserved captain-linked reserve crew. Assignments are revalidated before a batched commit and one stat refresh. The reported counts reflect actual placements, not planned placements.

Tests cover a scarce competing match that first-fit wastes, strong versus weak matches, fair coverage, substantial-bonus concentration, existing department locks, full ships, deterministic ties, strongest-provider overlap/replacement, diminishing salvage estimates, actual faction and hull-size affinity, captain familiarity/history, linked reserves, captainless/mothballed ships, phase/carrier restrictions, fitted weapons/shields/bombers and repeated actions. Random small fleet plans are compared with exhaustive search; a 30-ship/45-officer case checks scale and input-order independence.

In game: load a copy of a save, compare assignments with your current loadouts; confirm existing crew and reserve captain associations stay intact; click Auto-assign twice; try carrier/phase specialists; compare a familiar captain against a new captain; inspect reported counts and resulting role/fleet bonuses. No in-game playtest is claimed.

Proposed release: 0.21.0 (substantial compatible improvement), based on main 0.20.1. Version metadata remains unchanged pending approval. Keep #13 open for owner acceptance. GitHub Project status was not updated because that capability is unavailable.

## Owner follow-up: fill remaining slots and unassign all

The Crew Board now has an **Unassign all** button on a second toolbar row. It clears placements and captain associations for the entire roster, including linked reserves, then refreshes once. Remembered familiarity, advancement and all officer records are retained. Auto-assign can then build fresh pairings. The final matching pass includes fire-control officers at the accuracy cap and other legally eligible zero-current-benefit roles; only validation, department/capacity constraints or protected captain associations can leave them idle. Tests exercise capped fire control, the actual board action, familiarity retention, reserve release, scarce-slot rerouting and the no-legal-free-slot invariant across all recruitable roles.
