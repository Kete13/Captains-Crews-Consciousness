# Issues 68, 69 and 70 – Fleet Command phases 2, 3 and 4: autonomy, communications, missions, loss and rescue

Part of the Fleet Command epic (#66). Builds on phase 1 (#67). Phase 3 (#69, missions) and phase 4 (#70, loss and rescue) are in the same change; their sections are at the end. Phase 5 (#71) is not.

## What changed for the player
Intel > Fleet management > Fleet Command (and each fleet's own entry):
- **Go to…** a friendly market: travel there, then follow the standing order.
- **Patrol a system…**: visits the friendly markets in that system in turn (inner to outer), dwelling a day at each, looping until you give another order or the budget runs out.
- **Recall**: ends the current objective and returns the fleet to its home place.
- **When done: hold / return home (change)**: the standing order for when a "go to" objective is complete.
- **Send 10,000 credits**: the money leaves you now and joins the fleet's budget when the order is delivered.
- Each fleet page shows the **comm link**, the **objective**, **orders on their way** (with arrival time or "waiting for contact"), and **history lines that show both when something happened and when you received the report**.

## Communications (existing game mechanics only)
- **Connected** (instant): the fleet is beside you, or in a system that has a comm relay of a non-hostile faction (yours or anyone else's).
- **Delayed**: otherwise within 18 light years of you; one-way delay = distance in LY x 0.5 days (minimum 0.25 day). Orders and reports each take that long.
- **Disconnected**: beyond 18 LY with no relay. Orders and reports wait. When contact returns they travel with the usual delay and "Contact restored" is noted.
- The player sees only what was reported: when not connected the Intel page and the map marker show the **last-known** position, status, budget and ship count, labelled with how old it is ("last reported ...").
- A fleet that is lost is only *known* to be lost when the news arrives: at once in contact, after the delay when delayed, after 10 days of silence when disconnected. Until then it is still listed and still accepts orders; funding sent to it is refunded when the loss is found out.

## Commander decisions (same whatever the link)
Every day the fleet compares hostile strength nearby (within 2,500 units, summed fleet points) with its own, and checks hull, combat readiness, supplies and fuel.
- Personality sets the retreat threshold (hostile/own strength): cautious 0.6, steady 1.0, aggressive 1.4, reckless 2.0 (timid counts as cautious, unknown as steady), soft hull limits (0.6 / 0.45 / 0.3 / 0.2) and when to resupply (supplies or fuel below 0.45 / 0.3 / 0.2 / 0.05 of capacity).
- **Hard limits always win**: ratio 1.75, hulls under 35%, combat readiness under 30%, supplies or fuel under 10%. When a hard limit forces something the personality would not choose, it is reported as **"Survival override: ..."**.
- Retreat: fall back to the nearest friendly market and avoid combat. It resumes after a full day with the threat below 70% of the retreat threshold (so it does not flap), or goes to resupply if hulls are low.
- Resupply: go to the nearest friendly market, buy supplies and fuel and repair there using the fleet's own budget (price = base price x 1.3; repairs cost a share of ship value), then resume the objective. **Spending is limited**: a fleet keeps about a month of its supply upkeep aboard (never more than 70% of its cargo capacity) and a quarter of its fuel tanks, and only tops up to that, not to full. One stop spends at most 25% of the remaining budget, and the fleet will not stop again for 10 days. A new fleet is **provisioned from your own cargo** up to those amounts (nothing is created from nothing; leftovers come back when it rejoins). Without that, a new fleet starts empty and its first resupply stop would be expensive.
- Being out of contact never changes any of this: the same inputs give the same decisions.
- **Funds.** Intel shows an estimate of how long the funds last (budget / daily running cost; from the last report when out of contact). At 10 days left the fleet sends a one-off low-funds warning.
- **When the budget runs out** there is a **30-day grace period**: the fleet goes to the nearest friendly market (its safe place), keeps its objective, stops spending and sends a message that it needs funds, repeated every 5 days with the days left. Funds that cover at least 5 days of running costs make it resume its objective. If none arrive within 30 days it is recalled home (the trip is free) and the objective ends. You can also meet it and rejoin while it waits. Messages and top-ups follow the normal comm delays.

## Settings
No new settings. Fleet Command was off by default when this was written; it is now on by default (`kete_fc_enabled`).

## Saves
State version 2 (`nc_fleet_command_v1`): adds orders in flight, held reports, last-known snapshot, objective, standing order and a day counter. Phase 1 saves load with defaults. Still ids, names and numbers only.

## Known limits
- "Connected" needs a relay in the fleet's system; the player's own position is not checked for a relay.
- Threat uses fleet points of hostile fleets near the fleet, including ones that may not be heading for it; it is a judgement, not a prediction.
- Patrol loops until changed; it does not end after a set number of laps.
- Orders already delivered cannot be cancelled except by sending a newer order. Pending orders are applied in the order they arrive.
- The game's own fleet AI still handles actual combat. Posture only sets the "avoid combat" flag.
- Resupply is abstract (credits for stock and repairs at a friendly market; no cargo trade). The running cost shown in Intel is the ships' supply upkeep per day; the resupply purchases come on top of it.

## Verified
`FleetCommandTests` (259 checks, game replaced by a fake): link classification; connected/delayed/disconnected orders and reports with both timestamps; a recall sent into silence is not applied early and is applied after contact returns; reports held while cut off are synchronised; last-known status and map marker never show live data when not connected; personality thresholds, hard-limit overrides and their logging; identical decisions connected and disconnected; hysteresis; resupply from budget; patrol loop; standing orders; loss discovery by link; refunds; save round-trip and phase 1 save upgrade. Mutation-checked (key mutants of delivery, delay, release, received time, override flag, hard limits, marker and status omniscience all caught). Full sweep: 37 pass, same 18 baseline failures as main. `--release 8` clean.

## Not verified in game – playtest checklist
1. Enable Fleet Command, create a fleet, keep it beside you: "in contact"; orders act at once.
2. Send it to a system 5+ LY away with no relay: link shows delayed; the order shows "on its way" with days; the acknowledgement appears later with a "(received ...)" date.
3. Send it beyond ~18 LY: "no contact"; order waits; the fleet page and map marker show last-known, not live, data. Travel back in range: "Contact restored", the held order and held reports arrive.
4. Build or find a comm relay in the fleet's system: link becomes in contact there.
5. Patrol a system with 2-3 markets: it visits each, dwells, loops.
6. Put the fleet near a much stronger hostile fleet: it falls back; a reckless commander still falls back past ratio 1.75 and the history says "Survival override".
7. Let supplies drop low (or hurt the ships): it goes to a market, resupplies, repairs and returns to its objective.
8. Save/load mid-order: orders in flight, last-known data and objective survive.
9. Use a small budget: Intel shows days of funds left; a low-funds warning appears at ~10 days; at zero the fleet goes to a market and waits, reminders arrive, a top-up resumes it, 30 days of nothing recalls it.
10. Let a fleet be destroyed while out of contact: it keeps showing for a while, then is reported lost after a silence.


# Issue 69 – Fleet Command phase 3: missions

## What you can do
Fleet page > **Mission...** lists the available objectives:
- **Salvage: <target>** – a known derelict, cache or similar. The fleet travels there and recovers it only if it is plain and unguarded (see below). The rewards are carried **in the fleet's own cargo until it rejoins you**, then handed over (logged). A lost fleet loses its cargo.
- **Scout: <target>** – known probes, caches, stations and anything that cannot be salvaged. The fleet visits, reports and leaves it exactly as it was.
- **Hunt in <system>** – patrols the system for up to 10 days actively looking for hostile fleets, taking fights a plain patrol would not seek (it engages below the personality's retreat threshold instead of 60% of it). The safety rules still win: retreat, survival overrides, resupply and the budget grace period all apply. It then follows the standing order.
After a salvage or scout visit the fleet follows the standing order (hold or return home). Patrol is unchanged (#68).

## Targets and the one-time rule
- Only targets in systems you have entered and that are no longer undiscovered are offered; nothing hidden is revealed.
- **Salvaged** only if the entity is a vanilla salvage entity with a salvage spec, not story-critical, with no defenders (`$hasDefenders`, `$defenderFleet`, defender override) and no salvage special data, and the fleet carries the machinery and crew vanilla requires. Rewards are generated with vanilla's own `SalvageEntity.generateSalvage` from the entity's drop tables and seed.
- The target is flagged done (`$kete_fc_done`) *before* any reward is added, so it can never pay out twice, is never offered again, and is removed the way vanilla removes salvaged entities (unless vanilla marks it "no remove").
- Everything else (story-critical, defended, special, unknown or unsupported) is **scouted only**: flagged as scouted, nothing taken, nothing changed.
- Orders and reports follow the same comm link rules as #68 (delay, held while out of contact).
- Risk and engagement policy is the commander's personality plus the hard limits; the mission budget is the fleet's budget; completion rule is arrival (salvage/scout) or 10 days (hunt).

## Not in this change
Ship wrecks as recoverable ships (that is rescue/recovery, #70), debris fields, multiple queued objectives, dispatch buttons on vanilla Intel entries (the Mission list on the fleet page is the companion action), modded target adapters.

## Known limits / unverified
- Salvaging does not consume machinery or crew and skips vanilla's salvage hazards; the fleet only needs to carry what vanilla requires.
- Vanilla Intel entries for a salvaged entity are expected to expire with the entity; this has not been checked in game.
- "Known" uses `isDiscoverable()` and `isEnteredByPlayer()`; edge cases (e.g. entities revealed by other means) are not tested.
- Cargo transferred on rejoin follows `CargoAPI.addAll`; capacity is not checked.

## Verified
`FleetCommandTests` now 298 checks (the phase 3 tests: salvage visit once, reward carried and handed over, scout only, unsupported salvage degrades to scouting, standing orders, refusals, hunt posture/seek/retreat/override/expiry, order held out of contact, save round-trip, plus source checks that the done flag precedes rewards, unsupported targets are guarded before loot generation, hidden and story-critical targets are excluded). Mutation-checked (9 mutants caught). Full sweep: same 18 baseline failures as main. `--release 8` clean.

## Playtest checklist (phase 3)
1. Fleet page > Mission...: known derelicts/caches are listed as Salvage or Scout; unexplored systems offer nothing.
2. Send a fleet to salvage a plain derelict/cache: it arrives, the report lists the haul, the entity disappears, the fleet page shows "Carrying ...". Rejoin: the items appear in your cargo, once.
3. Send another fleet to the same (gone) target: it is not offered.
4. Scout a defended or special target: it is visited and left exactly as it was (still salvageable by you in person).
5. Hunt in a system with hostiles: it seeks them for up to 10 days, falls back when outmatched.
6. Out of contact: the mission order waits; the haul is reported late.


# Issue 70 – Fleet Command phase 4: losses, wrecks, missing captains, search and rescue

## What happens when a fleet loses a ship
- **Protected ships** (carrying the engine's always-recoverable flag, or one of the legendary hulls) are never lost for good. At the defeat site they become a **persistent, discoverable derelict** built the same way the legendary hull wrecks already are (never expires, vanilla recovery dialog, `lh_persistent_hero_wreck` tag for legendary hulls). The real variant is used when known; after a reload the stored variant id is used.
- **Every other ship** is lost as the game decides (no wreck), respecting normal hull recoverability.
- **Captains** of lost ships go **missing** where the ship fell: an escape pod (most likely), a planetary shelter (not in hyperspace) or a drifting damaged vessel. Ordinary captains survive 80% of the time; the captain of a protected ship always survives. The loss report says only that the captain is unaccounted for, and gives no position.
- The wreck and the captain exist in the world immediately, before the player knows anything. Each is one record with one state, so it can be recovered or rescued **exactly once**, by the player or by one of the player's fleets, whichever gets there first.

## How the player finds out (any order)
- **Finding the wreck** by flying to it: noted in the fleet's history and Intel.
- **Distress call**: a missing captain transmits for a short while. Passing within 2,500 units of an escape pod, 4,000 of a damaged vessel or 6,000 of a planetary shelter gives a distress call (once) and an Intel marker at that spot. Flying within 300 units rescues them: the captain joins your fleet as an officer.
- **Captain returns**: after 3 to 6 days the captain sets off for friendly space on their own (about 4 days per light year, minimum 3). On arrival they rejoin your fleet and bring the **tracking codes** for every unrecovered ship of their fleet; those wrecks become known, with their positions. A wreck already recovered or gone is not listed. If your fleet has no officer berth, the captain waits and joins when there is room.
- Captains speak differently by personality (cautious, steady, aggressive, reckless) and by circumstance (pod, shelter, damaged vessel).

## Recovery by your own fleets
Fleet page > **Mission...** now offers **Recover: the wreck of X** and **Rescue: <captain>** for what you know about. The fleet travels to the wreck, or to the captain's last known position, and does the job once on arrival: a recovered ship joins that fleet (flagged so it can never be recovered again); a rescued captain is carried and handed over when the fleet rejoins you. If hostile forces are close, the fleet falls back like any other and tries again when it is safe. If a fleet is lost while carrying a rescued captain, the captain is missing again at the fleet's last position. A second fleet arriving after the job is done finds nothing and does not duplicate anything.

## Intel
New map-marked items for each known wreck and each known missing captain (in Fleet management), and a "Lost ships and missing captains" list on the Fleet Command overview. Items disappear once resolved.

## Saves
State version 3 adds wrecks, captains, per-ship records (hull, variant, captain, protected) and the last seen position of each fleet. Captains are kept as real people in their own persistent map (`nc_fleet_people_v1`) so they can be handed back; they are not added to Important People, so no vanilla mission or bar can pick them. Older saves load with defaults.

## Known limits / unverified
- A recovered ship is a new fleet member (new id), so per-ship records keyed to the old id (AI subroutines, personalities) do not follow it; the legendary hull ownership record does.
- Wrecks are built from the stored variant; damage state and d-mods are not kept (recovered ships come back at average condition and low combat readiness).
- Distress detection uses simple ranges, not the game's sensor model; there is no transmitter equipment check.
- Search by "last known route" is the last reported position of the fleet's marker (phase 2) and each captain's marker once known; there is no separate route line.
- Other fleets only do search and rescue when you send them; none do it on their own.
- Not run in game: placing a derelict by code, vanilla recovery of the wreck, the officer hand-over, and the `Intel` markers all need a playtest.

## Verified (phase 4)
`FleetCommandTests`: 380 checks in total. The phase 4 tests cover wreck creation for protected ships only, failed wreck placement, no leak of positions or survival in the loss report, the captain's lie-low and return with tracking codes (including the codes excluding recovered wrecks and a captain waiting for a berth), finding the wreck first, distress calls and rescue by the player (ranges, once only, wrong system, already returning), recovery and rescue by fleets (once only, second fleet finds nothing, withdrawal when unsafe, hand-over on rejoin, fleet lost with captain aboard), survival odds, dialogue, Intel items and markers, saves and upgrades, and source checks that the game side flags a wreck done before adding its ship. Mutation-checked (14 mutants, all caught after adding the missing tests). Full sweep: same 18 baseline failures as main. `--release 8` clean.

## Playtest checklist (phase 4)
1. Enable Fleet Command, send a fleet with a legendary hull ship under a human captain somewhere hostile and let it be destroyed. The report says the ship was lost and the captain unaccounted for, nothing more.
2. Fly to where the fleet was last reported: a wreck of the hull is there (discoverable) and a vanilla recovery dialog works. After recovering, nothing is left and the registry marks it recovered.
3. Pass near the captain (within a few thousand units): a distress call appears; fly close and they join you.
4. Instead, wait: after several days the captain rejoins your fleet with tracking codes and the wreck shows up in Intel with its position.
5. Send a second fleet from Mission... > Recover or Rescue: it recovers or picks up once; sending two fleets to the same target gives one result.
6. Save and load at each step: wreck, captain and Intel items stay consistent, no duplicate ship or officer.

## Playtest round 2 changes
- **Destinations**: the Go/Patrol/Recall/Set home dialogs page through every place, nearest first, and show the chosen place on the map before you confirm. (The game offers no click-to-pick map to dialogs.)
- **Home** is the nearest friendly market to you when the fleet was created. It is shown on the fleet page and can be changed with "Set home...". Recall and the "when done: return home" order use it.
- **Reabsorb**: "Rejoin my fleet" works whenever the fleet is beside you, whatever it is doing (its objective is cancelled). Interacting with a fleet in space opens a dialog with a "Reabsorb the fleet into mine" option.
- **Comms delay** halved: 0.25 day per light year (range limit unchanged at 18 LY).
- **Salvage**: new fleets are provisioned with crew (their ships' minimum) and up to 20 heavy machinery from your cargo, which salvage needs. Salvage pays out cargo only (supplies, fuel, commodities, items); it never yields ships. Ships come back only from the Recover mission for your own lost ships.
- **Flagship portrait**: the flagship is set before the commander, and its captain is assigned explicitly. Unverified in game; applies to newly created fleets.

## Whole-ship salvage and the Sweep mission
- **Salvage takes intact derelict ships.** A derelict with no defenders and no story-point condition is recovered whole into the fleet (all ships it holds). Condition sets D-mods (pristine 0, good 1, average 2, battered 3, wrecked 4) and CR starts at 30%. Flagged done before the ships are added, so it can only happen once. The ships register with the fleet and come back to you on rejoin.
- **Sweep a system** (Mission... > "Sweep: <system>", the six nearest systems): the fleet goes to the system and visits everything salvageable in it, nearest the centre first. Hidden salvage is found by the visit (and announced). Unguarded targets are salvaged as above. Anything defended, story-related, holding a special, or a station is only scouted and listed as **"Needs you"** on the fleet page and in its report, for you to handle or send a dedicated mission. Story-critical hidden things are never revealed. At the end the fleet surveys unsurveyed planets using its own supplies and heavy machinery (mod rule: 5 supplies and 2 heavy machinery per planet; it reports any it could not afford). If hostile forces close in, normal doctrine makes it fall back and the sweep resumes at the same leg.
- Unverified in game: which derelicts qualify in a real save, D-mod application, hidden-entity reveal, planet survey level change.

## Playtest round 3 changes
- **Missions are chosen by kind**: Mission... first lists the kinds (Salvage, Sweep, Scout, Hunt, Recover, Rescue, with counts); picking one opens a 3x3 tile grid (picture, name, detail, Choose; paged). If the grid cannot open, a plain list is used. The grid is unverified in game.
- **Sweeps start at a jump point** (the system's jump point nearest you in hyperspace, i.e. where a fleet arrives from outside; a gate, then the star, only if there is none). Targets are visited nearest that point first.
- **Vanished targets**: when a target no longer exists, the report and the game log (starsector.log, "Fleet Command: target gone") now say why (no entity registered / expired / already dealt with). A fleet whose order fails while in hyperspace now heads for the nearest safe place instead of idling there. The cause of the vanishing derelicts is not yet known; the log line should identify it.

## Playtest round 4 changes
- Fleet history is shown latest first.
- The mission picker is now three compact columns of one-line buttons (more per page), no pictures.
- Each "Needs you" item names its system and has a **Show on map** button on the fleet page; wrecks in the overview have one too.

## Commander assertion
The chosen commander is set as fleet commander and flagship captain at creation and re-asserted on every tick if the game has changed it (officer record added too), because a fleet created in play showed no commander in its tooltip or in battle. Cause inside the game not confirmed.
- Playtest log showed a human commander already missing from their ship at rejoin (AI-core captains were fine, since they need no officer record). The world now keeps its own copy of the chosen commander and, if the game has dropped them from the ship they were chosen on, puts them back (log: "was missing from ...; putting them back"), at creation, every tick, and just before rejoin so they return to you aboard their ship.
- A playtest with four human captains lost two of them (the commander was restored by the previous fix, a third survived untouched, two defaulted). The fleet now records every human captain by ship at creation, keeps its own copy of each person, and puts any that the game has dropped back on their ship (creation, every tick, before rejoin). Log: "captain X was missing from Y ... putting them back".
- **Root cause of the lost captains**: the hero census (HeroCampaign) treats every non-player fleet as somewhere hero ships were "found" and calls LegendaryCaptains.assign on them, which strips a recruited hero's captaincy from such ships. Fleet Command fleets are separate fleets, so their hero captains were stripped (generic captains were untouched, matching the playtest). Fleet Command fleets now count as the player's for that census. The restore logic from earlier fixes stays as a safety net.
- At the maintainer's request the hero census and both random hero spawns were removed instead of exempting Fleet Command fleets (HeroCampaign now only marks the player's hero ships and keeps hero battle wrecks recoverable; LegendaryCaptains.assign and the fleetChance/derelictChancePerDay settings are gone). documentation/HeroTests.java and RecruitmentTests.java were adjusted but were already not compiling before this change (CaptainSignature.apply no longer exists); they are not part of the test sweep.
