# Issue 34 — additional Medical roles

Approved on the issue after review: three new roles in the existing Medical and Personnel category. Trauma Surgeon was skipped (same stat as the Ship's surgeon), Xenobiologist skipped (no game hook), Rehabilitation Specialist dropped.

| Role / enum | Scope | Effect at base strength | Game hook |
|---|---|---|---|
| Epidemiologist / `EPIDEMIOLOGIST` | Fleet; strongest active officer provides it | -10% crew lost in non-combat events | Player fleet stat `overall_crew_loss_mult` |
| Combat medic / `COMBAT_MEDIC` | Fleet; strongest active officer provides it | -10% marine casualties in planetary raids | Player fleet stat `ground_attack_casualties_mult` |
| Flight surgeon / `FLIGHT_SURGEON` | Ship only, carriers only | -20% crew losses among the assigned carrier's fighter wings; no ship-crew effect | `FIGHTER_CREW_LOSS_MULT` on the carrier and on its spawned wings |

- All three use the existing Medical and Personnel colour and border, the standard recruitment pool, hull-size slot rules, advancement scaling and the one-officer-per-department rule. Enum values are appended, so saved officers keep their roles.
- The game reads the two fleet effects from the fleet's stats, not from ship stats. `FleetSupport.applyFleet()` applies them with one stable id per role every half second of unpaused campaign time: replaced in place, never stacked, removed when no active provider remains. The fleet value is `max(0.1, 1 - 0.1 x strength)`.
- Reserve officers do nothing. The Ship's surgeon and Chief steward are unchanged.
- No role icons were added; like the roles from issue 6 they show the department icon.

Tests: `MedicalRolesTests` (63 checks: scope and category, scaling and cleanup, spawned wings, no stacking, provider removal, reserve officers, fleet-stat application, UI text) and the existing role suites.

In-game checks: recruit or debug-assign each role; confirm the Intel and refit text; with an Epidemiologist, check the Crew Bonus Summary fleet line and crew losses from a hazardous salvage; with a Combat medic, check marine losses on a raid against the same raid without one; with a Flight surgeon on a carrier, check fighter crew losses; confirm a ship cannot hold two Medical officers; save and reload.
