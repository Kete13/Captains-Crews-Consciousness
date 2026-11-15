# Hero Hulls 0.9.0 — Kete

Completes the twelve additions in the detailed written catalogue. The mod now contains 24 captains and named ships, with 25 standalone test missions (the existing hunting duo has an additional combined test).

## New additions
| Captain | Ship | Hull | Recruitment |
|---|---|---|---|
| Mei Arakawa | Paper Tiger | Monitor | Meet her at a distress relay, begin the escort, and lead her fleet to a marked rendezvous beside a real system jump point. Both fleets must reach within 1000 units. Defeating pursuers is optional. |
| Dr. Silas Wren | Needle | Hyperion | Recover the research data core, triggering an automated destroyer/frigate defence fleet. Defeat it and bring the core's account of the lost crew to Wren at port. |
| Orin Black | Wretched | Enforcer | Buy armour components from the salvage gang for 50000 credits or defeat its guards. Return to Black at port. |

The three commissions are available through the guaranteed hero terminal in player-owned bars while debugPlayerBars is enabled. They remain unsigned-off for ordinary bar rotation until in-game playtesting, preserving the existing workflow. Captain and ship rewards use the existing officer-slot and unique-ship checks. These ships join the existing very rare Independent/pirate and persistent derelict pools. All carry Ship of Legend. Captains start at level 6 and retain the individual level-10 experience progression mechanism.

## Assets
Approved repaints exported onto the native canvas and alpha mask, retaining weapon mount/nozzle anchor pixels and native mechanical detail. Portraits are prepared at 256x256 on black. All earlier assets are retained.

## Mechanics and first-pass values
- Paper Tiger: Defensive Obsession gives 15% lower shield damage and 20% lower shield upkeep, at the cost of 20% weapon damage. Guardian Field replaces native Fortress Shield: 10% lower shield/armour/hull damage for allied nonfighter ships within 500 range for 8 seconds, cooldown 25. Duplicate fields do not stack. Mei's Survival Instinct reduces incoming damage by 5% while her shields are on. Not Today triggers once below 25% hull: +40% speed and 20% damage reduction for 6 seconds.
- Needle: Spatial Instability reduces initial teleport activation flux by 20%, increases range by 25%, reduces cooldown by 20%, improves acceleration/deceleration/turning by 15%, and reduces maximum hull by 15%. Needlepoint Jump enhances the native Teleport system rather than replacing its proven teleportation script; the system retains its native UI name. Each activation adds one heat stack, capped at three. The next jump costs an additional 50% of the reduced base cost per stack. Heat clears after 10 seconds without jumping. Thus cold cost is 80% of vanilla, and maximum hot cost is 200% of vanilla. Wren's Spatial Intuition grants 20% damage reduction for 2 seconds after a teleport or Phase Skimmer completion; Precision Arrival grants 10% weapon damage and reduced recoil for 4 seconds. Those signature effects follow him when assigned to another teleport-capable hull.
- Wretched: Patchwork Engineering grants +25% armour and 10% less hull damage taken at 15% less maximum speed. Emergency Reinforcement grants 30% less armour damage and 50% lower weapon malfunction chance for 10 seconds, cooldown 35. Black's Improvised Engineering reduces the native recovery-supply stat by 15%, covering both repair and deployment recovery (no upkeep discount). Jury-Rigged Survival triggers once below 40% hull for 15% damage resistance over 10 seconds.

## Escort behaviour
Paper Tiger is an actual allied campaign fleet following the player. A pirate pursuit fleet starts at the distress location and intercepts the escorting player. Reaching the rendezvous with Paper Tiger alive completes the commission without a kill requirement. If Paper Tiger is lost, no recruitment reward is issued; the route resets for a retry. Native jump-point entities are never modified or removed: the rendezvous is a separate mission marker nearby. On success, the temporary escort leaves, pursuers abandon the chase, and recruitment is collected at port. It has no deadline.

The new Paper Tiger standalone combat test uses FleetGoal.ESCAPE with defeat on losing Paper Tiger; the other two are asymmetrical attack tests. Standalone tests do not award campaign progress.

## Catalogue status
These are the last three of the 12 detailed written concepts. Eight earlier image-only concepts remain outside the implemented roster: Vicar Helene d'Aubre, Dr. Mina Sato, Jessa Kade, Sorin Imai, Rena Vex Morrell, Sister Mariel Vos, Dr. Arlen Moss and Lian Zhou. They still lack complete recruitment designs and, in several cases, confirmed hull choices. The superseded Rafe Calder version of Gilded Lie is not an outstanding addition; Seraphine Marr is the implemented captain.

## Compatibility and validation
Author: Kete. Stable mod id and original hero indexes preserved. The user-supplied working systems remain byte-for-byte unchanged; all stat-script definitions use STAT_MOD, and all system descriptions use SHIP_SYSTEM. Description types are checked against the real public API enum.

Production source compiled successfully. 128 assertions cover roster arrays, description types, new combat modifiers and cleanup, teleport heat/costs, auras and escort distance/location boundaries, completion without kills and retry after escort loss. The asset/data audit checks every registered mission, local icons, compiled scripts, native sprite alpha/dimensions, weapon slots, the supplied type corrections and original assets. Full Starsector 0.98a runtime loading, campaign AI/escort routing and balance require in-game testing.

Install by replacing the existing HeroHulls folder with the one in this archive. Keep a backup save and do not install multiple copies of the same mod.
