# Playtest checklist for PR #82 (Fleet Command phases 2–4: #68, #69, #70)

Tick each box as you go. "FC" = Fleet Command. Everything here is new in this PR and has only been tested against a fake game, so please report anything that looks wrong, even if small.

## 0. Setup
- [ ] Luna settings > Command Crew: **Fleet Command enabled** is on (it is off by default); minimum budget is 10,000.
- [ ] Load an existing save (a Phase 1 save): it loads with no errors, existing fleets are intact.
- [ ] Start a new campaign too, if you can: FC works from a clean start.
- [ ] Intel > Fleet management shows Fleet Command and Command Crew.
- [ ] Create a fleet from a few ships with a human officer as commander (a mix with some ordinary ships is useful, plus one legendary/hero hull if you have one).

## 1. Communications (#68)
- [ ] Fleet beside you: its page says in contact; an order (Go to...) is carried out at once.
- [ ] Fleet in a system with a **comm relay** (any non-hostile faction's): link says in contact even far from you.
- [ ] Fleet in a system without a relay, within about 18 LY of you: link says delayed, with a number of days. An order shows under "Order on its way" with an arrival time. The fleet only moves when the order arrives.
- [ ] The fleet's acknowledgement ("Order received...") arrives later, and the history line shows when it happened and "(received <date>)".
- [ ] Fleet more than about 18 LY away with no relay: "no contact". The order shows "waiting for contact" and the fleet does not move.
- [ ] A **recall** sent while out of contact is not applied early: the fleet keeps going on its mission.
- [ ] Fly back into range: "Contact restored" appears, the held order and held reports then arrive, with event time and received time.
- [ ] Out of contact, the fleet page and the map marker show **last-known** information ("last reported ... N days ago"), not the live position. In contact again, the marker follows the fleet.
- [ ] Send funds while delayed: your credits drop at once; the fleet's budget rises only when the order arrives.
- [ ] Send a few orders in a row (go, recall, go): they are applied in the order they arrive.

## 2. Objectives and standing orders (#68)
- [ ] **Go to...** a friendly market: fleet travels, arrives, reports "Objective complete", then holds.
- [ ] **When done: hold / return home (change)** toggles. With "return home" the fleet goes home by itself after arriving.
- [ ] **Patrol a system...**: pick a system; the fleet visits each friendly market in turn (inner to outer), waits about a day at each, and loops.
- [ ] A patrol that has nothing left to patrol ends and holds.
- [ ] **Recall** ends any objective and sends the fleet home.
- [ ] Sending a new objective replaces the old one.

## 3. Risk, retreat and resupply (#68)
Test each personality if you can (cautious, steady, aggressive, reckless officers).
- [ ] Put a fleet near a hostile fleet stronger than it is: a cautious commander falls back sooner than a steady one; aggressive and reckless later. The history says "Retreating: ...".
- [ ] A **reckless** commander facing a much stronger enemy (about 1.75x) is still forced back, and the history says **"Survival override"**.
- [ ] Heavily damaged ships (hulls under about 35%) force a retreat or repair trip regardless of personality, logged as a survival override.
- [ ] After a retreat the fleet waits about a day of calm, then resumes its objective. It does not flap back and forth.
- [ ] A new fleet is provisioned from your cargo (a message says how much). With plenty of supplies and fuel in your cargo, its first days cost only the running cost: the budget does **not** drop sharply.
- [ ] A fleet with an empty cargo stops at a market once, buys about a month of supplies and a quarter tank, spends at most a quarter of its budget, and does not go back for 10 days.
- [ ] Low supplies or fuel: the fleet heads to a friendly market, buys supplies and fuel and repairs there (paid from its budget), then returns to its objective.
- [ ] Behaviour is the same in contact and out of contact (the same enemy gives the same decision).

## 4. Funds, estimate and grace period (#68)
- [ ] The fleet page and overview show an estimate: budget and "about N days of running costs".
- [ ] When about 10 days are left, a one-off "Funds are low" message arrives.
- [ ] When the budget reaches zero: the fleet goes to the nearest safe friendly market and waits. It keeps its objective. It stops spending. A message says it has 30 days.
- [ ] While it waits, a reminder arrives about every 5 days with the days left.
- [ ] Send funds covering at least about 5 days: it resumes its objective. A tiny top-up does not restart it.
- [ ] Do nothing for 30 days: it is recalled home and the objective ends.
- [ ] You can meet it and rejoin while it waits.
- [ ] Out of contact: the reminder and the news that funds ran out arrive late, and the countdown is not shown from live data.

## 5. Missions (#69)
Fleet page > **Mission...**
- [ ] The list shows only things you have already found, in systems you have entered. Undiscovered objects never appear.
- [ ] **Salvage** a plain derelict or cache (no defenders): fleet goes there, the report lists the haul, the object disappears, and the fleet page shows "Carrying ...".
- [ ] Rejoin your fleet: the items appear in your cargo exactly once.
- [ ] The salvaged target is no longer offered, and a second fleet sent there finds nothing.
- [ ] **Scout** a defended, special or story-critical target: visited and reported, left exactly as it was (you can still do it yourself afterwards).
- [ ] A salvage on something that cannot be salvaged by a fleet turns into a scout and says so.
- [ ] If the fleet lacks the machinery or crew vanilla requires, it scouts instead and says what was missing.
- [ ] **Hunt in a system**: patrols looking for hostile fleets for up to 10 days, takes fights a plain patrol would not, still retreats when outmatched, then follows the standing order.
- [ ] A mission order sent out of contact waits and is applied when contact returns; the report comes back late.
- [ ] A fleet lost while carrying a haul loses it.

## 6. Losses, wrecks and captains (#70)
- [ ] Let a fleet lose ships. Ordinary ships: no wreck. A report says the ship was lost and (if it had a human captain) that the captain is unaccounted for, with **no** position.
- [ ] A **protected ship** (legendary hull, or one with the always-recoverable flag): a wreck is left at the defeat site. It is discoverable and does not expire. It can be recovered with the vanilla recovery dialog.
- [ ] Recovering it yourself leaves nothing behind and nothing is duplicated. The legendary hull is not respawned elsewhere as a "new" one.
- [ ] Wreck captain's fate: the captain is missing in a pod, a planetary shelter or a damaged vessel (shelter only inside a system).
- [ ] **Distress call**: pass within a few thousand units of a missing captain. You get one distress call (once) and an Intel marker. Fly close (under 300 units) to rescue: the captain joins your fleet as an officer.
- [ ] **Return home**: leave a captain alone for several days: they set off for friendly space, arrive on their own, rejoin your fleet and bring tracking codes. The wrecks of that fleet's unrecovered protected ships appear in Intel with positions.
- [ ] A wreck you already recovered is not listed in the tracking codes.
- [ ] If you have no officer slot free, the captain waits and joins when there is room.
- [ ] The captain's words differ by personality and circumstance.
- [ ] Captains of protected ships always survive; ordinary captains usually do (about 4 in 5).

## 7. Search and rescue by your fleets (#70)
- [ ] Mission... lists **Recover: the wreck of X** and **Rescue: <captain>** only for things you know about.
- [ ] A recovery fleet travels to the wreck, recovers the ship once, and the ship joins that fleet; the wreck is gone and not offered again.
- [ ] A rescue fleet goes to the captain's last known position, picks them up, and carries them. When the fleet rejoins you, the captain is handed over once.
- [ ] Two fleets sent to the same target: one gets it, the other arrives and finds nothing (no duplicate).
- [ ] With hostile forces near the target, the fleet falls back, reports, leaves the target untouched, and tries again once it is safe.
- [ ] A rescue fleet lost with a captain aboard: the captain is missing again near where the fleet was last seen.

## 8. Intel and map
- [ ] Fleet entries use the commander portrait as the map marker.
- [ ] Known wrecks and missing captains each get an Intel item with a map marker; resolved ones disappear.
- [ ] The Fleet Command overview shows the "Lost ships and missing captains" list while there are any.
- [ ] Creating or changing fleets refreshes the Intel list without leaving and reopening it.
- [ ] Orders, funding and recalls show immediately on the fleet page.

## 9. Saves and safety
- [ ] Save and load while: an order is in flight, a fleet is waiting for funds, a fleet carries salvage, a wreck exists, a captain is missing or returning, a captain is aboard a rescue fleet. All states come back the same.
- [ ] No duplicated ships, officers, loot or wrecks after loading.
- [ ] No errors or stack traces in `starsector.log` during any of the above.
- [ ] With Fleet Command switched off, the game behaves as before.

## Known limits (do not report as bugs)
- A recovered ship has a new id; per-ship AI subroutine and personality records do not follow it.
- Recovered wrecks come back at average condition, not their old damage.
- Distress ranges are simple distances, not the game's sensor model.
- Salvaging does not consume machinery or crew and skips vanilla's salvage hazards.
- Patrols loop until changed; other fleets only do search and rescue when sent.
- The game's own fleet AI still handles real combat.

## Round 2
- [ ] Go to / Patrol / Recall / Set home list all places in pages, nearest first; choosing one shows it on the map, then Confirm.
- [ ] Set home changes the home shown on the fleet page; Recall goes there.
- [ ] Meeting a fleet in space and opening comms offers "Reabsorb the fleet into mine"; it works mid-journey.
- [ ] "Rejoin my fleet" in Intel is available whenever the fleet is beside you.
- [ ] Comms delay is about 0.25 day per light year.
- [ ] A new fleet takes crew and some heavy machinery from your cargo; a salvage mission on an eligible derelict completes.
- [ ] The commander's portrait shows on the flagship in battle (new fleets).

## Round 3: ships and sweeps
- [ ] Salvage an unguarded derelict ship: the ship joins the fleet with D-mods, shows in the fleet's ship list, and comes back on rejoin.
- [ ] A defended or special derelict is not touched.
- [ ] Mission... > Sweep a system: the fleet visits targets in turn, finds hidden salvage, salvages unguarded ones, lists the rest under "Needs you", then surveys planets.
- [ ] Surveyed planets show as surveyed on the map/planet info; supplies and heavy machinery were deducted.

## Round 3b
- [ ] Mission... lists kinds as separate options; each opens a tile grid with pictures; paging works; Back returns to the kinds.
- [ ] A sweep goes to a jump point of the system, not the star.
- [ ] If a derelict target is reported gone, the report and starsector.log say why (please send the log line). The fleet does not idle in hyperspace.

## Round 4
- [ ] History reads latest first.
- [ ] Mission picker shows three compact columns; paging works.
- [ ] Wrecks have a Show on map button; places needing a decision are listed in Points of interest instead of on the fleet pages.

## Round 5
- [ ] Rejoin a fleet whose ships have captains, hero captains included: every captain is still in the ship afterwards and in your officer list. If one is lost, send the "Fleet Command rejoin:" lines from starsector.log.
- [ ] The Unyielding Dominator deploys in battle without crashing.
- [ ] After creating a fleet, the sector-view tooltip shows the chosen commander, and in battle their portrait shows on the flagship. The log line "Fleet Command: set X as commander of ..." appears if the game had changed it.
- [ ] Create a fleet with several human captains: all are in their ships after creation and after rejoin. Send the "putting them back" log lines if any were restored.
