# Familiarity, NPC first officers and reserve recruitment — 0.16.0

## Captain familiarity

Each first officer stores active service days separately for every captain they serve. Moving both people to another ship preserves their relationship. Switching captains starts or resumes that particular pairing. Time apart does not decay familiarity.

The multiplier is `0.5 + 2.5 × (1 − exp(−activeDays / 120))`:

| Active service together | Ordinary ship-role talent |
|---|---:|
| New pairing | ×0.50 |
| 30 days | ×1.05 |
| 90 days | ×1.82 |
| 180 days | ×2.44 |
| 270 days | ×2.74 |
| 360 days | ×2.88 |
| 540 days | ×2.97 |

Only active service under a human captain on a non-mothballed ship in the player's active fleet accrues time. Reserves, storage, mothballing, absent captains and AI-core commands do not. Campaign time conversion follows the game clock. Existing ordinary officers start with no recorded service because earlier builds did not track it.

Nadia–Corvin, Oren–Selene and Bram–Roland start at ×3 as established crews. Their other pairings start at ×0.5. This is associated with the two people, not a permanent bonus attached to a particular hull.

Ordinary ship-role benefits, including the role's carrier fighter bonuses, are multiplied after advancement and hull affinity. Named signature skills, traits, fleet-support benefits, and contextual event rewards retain their existing scaling. The assignment/refit lists and officer tooltips show familiarity, service time and the resulting ship-role bonus. Familiarity has no additional salary cost.

## NPC crews

Approximately one in three eligible human-captained NPC ships receive a first officer. Default/unnamed captains, AI-core commands, automated ships, fighter wings and stations are excluded. A captain/ship's first yes/no roll is saved, preventing repeated inflation or encounters from rerolling it. The officer's identity, portrait, role, advancement and familiarity are retained in that captain's saved memory.

Initial familiarity spans ×0.5–×3. Pirates, Independents and the Luddic Path use a high-weighted distribution. The Hegemony, Tri-Tachyon, Persean League, Sindrian Diktat and Luddic Church use a low-weighted distribution; unknown/modded factions use a balanced distribution. All three groups can draw values throughout the range. Active NPC fleets in the current location continue accruing service; initial values represent their prior service.

NPC officers apply ordinary ship-role bonuses and appear beside their ships in combat. They do not enter the player's roster or payroll. Player fleet-support auras are explicitly excluded from NPC ships. NPC combat copies resolve the original campaign officer and familiarity rather than getting a fresh random crew.

## Debug Escape navigation

Escape returns to the parent in the captain instant-recruitment and conversation-debug submenus, leaves the root debug console for the bar, returns through the first-officer debug faction/role hierarchy, and closes the debug recruitment directory back to its parent. Directory Escape is consumed and processed once.

## Full captain roster

Notable captains can complete recruitment even when the captain roster is at or over its limit. They enter the officer roster unassigned; their unique ship is still granted, with no named captain forced into command. The normal command limit is unchanged. This also works for the hunting duo, larger groups and instant debug recruitment. Previously joined captains are not unassigned by this update.

## Validation

28 headless suites pass. Coverage includes growth and inverse curves, active-service gating, pair transfers and returns, lazy migration of old officers, unchanged fleet-support scaling, faction-weighted NPC distributions, saved yes/no rolls, combat-copy resolution, player/NPC isolation, full-roster paired/group recruitment, unique rewards, command assignment and actual Escape callbacks. Tests of previous flat bonuses use explicit ×1 familiarity fixtures; new-pair displays are checked at ×0.5. All 33 mission resource checks remain enabled. No in-game playtest was available.
