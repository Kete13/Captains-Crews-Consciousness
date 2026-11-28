# Issues 83 and 88 – Autonomous, base-driven fleets: first slice (Explorer)

Part of the Fleet Command epic (#66). #88 is the concrete form of #83; this change builds the foundation and the first role. Privateer is **not** in this change; the Trader is described at the end.

## What the player gets
Intel > Fleet management > Fleet Command > **Create an explorer fleet...** asks for the ships, the commander and a **base** (a friendly market where you can use storage). No budget, no running cost.

The old player-directed fleets (prepaid budget; Go to, Patrol, Mission, Set home, standing orders, Send funds) have been removed. Their fields stay on the saved record only so older saves still load.

An Explorer fleet:
1. Goes to its base, **unloads its haul into the base's storage**, and keeps a **share of the haul's value** as credits in its own **purse** (default 25%; 10 / 25 / 40% on offer; change it with the button on its page).
2. **Restocks** supplies, fuel and heavy machinery from the base's storage (up to the amounts a fleet normally keeps aboard), then buys any shortfall from its purse (never more than half of it in one visit).
3. Rests a day, then **sweeps the nearest system within its own range of the base** (about 75 percent of the round trip its fuel tanks allow: tank capacity divided by its fuel cost per light year, halved, times 0.75; the old fixed 12 LY limit is gone) that still has something to explore: scout, salvage what is unguarded, take intact derelict ships, survey planets (the existing sweep mission). Anything complicated is listed on its page as "Needs you".
4. Returns to the base and repeats. If it falls back from a system because of hostile forces it **abandons that sweep and keeps away from the system for 30 days**.

Controls on the fleet page: **Recall to base and stand down**, **Stand down at your next visit to the base / Resume exploring**, **Move base...**, **Fleet keeps N% of earnings (change)**, plus the existing Go to, Patrol, Mission and Rejoin. A mission you give is carried out, then the fleet goes home to its base. The "Send credits", "Set home" and "When done" controls are hidden for explorers (the base is home; they always return to it).

All of these are **orders** and follow the existing comms rules (delay, held while out of contact). The existing doctrine (personality, retreat, hard limits, resupply stops) applies unchanged; resupply stops are paid from the purse.

## Rules and numbers
- **The cut:** whole units only, cheapest items first, never more than the agreed share of the haul's value, so rounding favours you. A single item worth more than the share is never taken. Items with no base value are never taken. Value is the game's base value per unit.
- **What is hauled:** everything in the fleet's cargo except crew and marines. Supplies and fuel up to their keep-aboard targets, and 20 heavy machinery, stay aboard as working stock.
- **No funding:** an explorer is never charged a running cost and has no grace period. Its purse only pays for resupply stops. A dry purse never ends the fleet; it simply buys nothing.
- **If supplies are short** after docking and the base store cannot cover it, the fleet waits at the base (and says so every 5 days) instead of setting out.
- **If nothing is left to explore** within reach it waits at the base, says so once, and looks again every 10 days.
- **Base lost:** if the base stops being valid (lost, hostile, closed to you, no storage) the fleet stops where it is, reports once, and waits for a **Move base** order. If the base returns it says so.
- **Reputation:** an Explorer only scouts, salvages unguarded entities and surveys, so it has no faction effect. Reputation rules are left for the Privateer and Autotrader roles.
- **Rejoin:** the ships return and what is left of the purse is handed to you; cargo still aboard comes with them.

- Trip check before setting out: for the nearest system it would explore, the fleet works out the round trip. Fuel is the distance in light years, there and back, times the fleet's own fuel cost per light year, plus 25 percent. Supplies are the fleet's daily upkeep over the travel days and an assumed 10-day sweep, plus 25 percent. If it is short it first takes the difference from the base's storage, then buys it from its purse (at most half the purse). If it is still short it does not set out, says what is missing and what the base holds, and tries again the next day. A system that would need more fuel than the tanks can hold is refused with a reason. Nearest first: if the nearest cannot be afforded, nothing farther can.
- Sweep targets more than 60000 units from a system's centre are ignored, and a fleet already heading for one drops it. (A save showed a fleet flying to a station 1.5 million units out.)
- The fleet log now records the trip plan on setting out (distance, fuel and supplies needed against aboard, purse) and, on every docking, the purse (earned, kept, spent) and what the base's storage holds (supplies, fuel, heavy machinery and the value of other goods).
- Ships the fleet recovers are put into the base's storage (as mothballed ships) each time it docks, so it does not carry them on the next trip. A base that cannot take them leaves them aboard. Ships it already carried before this change stay with it.
- Buying priorities by role, for when more than one shortage applies (1 range, 2 cargo, 3 power): explorer 1, 2, 3; trader 2, 3, 1; privateer 3, 1, 2. Only the explorer exists so far; the other two orders are ready for when those roles are built.
- Buying ships: after a mission, at the base, the fleet asks what it is short of, in this order. **Out of targets within range** means it wants range, so it buys the ship with the most fuel capacity. **A hold that came home 90 percent full or more** means cargo capacity. **Two or more retreats in 60 days** means military power (warships only). It looks at ships for sale in the open market of every friendly market within its range of the base, not only the base's own, and takes the best one the purse covers. The price is the hull in its standard fit (the hull's stock "Standard" variant, or else its cheapest fitted stock variant) plus the cost of crewing it; all of it comes out of the purse. The purse must also keep a month's supplies for the enlarged fleet. The ship is taken out of that market's stock and joins the fleet fitted, with crew added. At most one attempt every 5 days; if nothing is affordable it says so every 20 days at most. Bought ships are never treated as salvage.
- A base can be any non-hostile market where you can use storage, including empty stations and other markets hidden from the economy lists.
- Event horizons: a sweep skips any target inside a black hole's event horizon or within a set distance of it (Luna setting "Fleet keeps clear of event horizons by (units)", default 2000, 0 turns it off), and any target whose straight run from the system's entry point would cross that zone. A fleet already heading for such a target drops it. The fleet's actual flight path between legs is still chosen by the game, so a leg can pass nearer than the limit. Autonomous fleets keep out of neutron star systems altogether (a neutron star alone or in a binary, or pulsar beams): such a system is never chosen to explore. Coronas are not avoided; they drain combat readiness for ships inside them. If a fleet has to turn back from the same target twice (a resupply or a fall-back on the way there), it gives that target up for 180 days and carries on with the rest of the sweep, so a fleet too big to cross a corona does not burn its supplies trying again and again.

## Salvage by value and crews that travel

- Each derelict ship an Explorer fleet is offered is judged on three numbers: s (the ship now, with its damage-mods), ps (75% of the same ship pristine) and sif (the median value of the ships already in the fleet, not counting stock it is carrying). sif > s and s >= ps: recover and sell after the trip. sif > s and s < ps: leave the hull and salvage the derelict the way the game's own Salvage option does (same drop table and machinery/crew requirements; if the fleet cannot meet them the derelict is left as it was). s >= sif: recover and store at the base. Rules live in `FleetSalvage`.
- Every ship weighed is logged in the recovery report by `FleetSalvage.describe`: value now, 75% of pristine, fleet median, the decision and why.
- Selling: at the base dock the fleet sells to the base's own market if it has an open submarket for ships, otherwise the nearest friendly market within its range. The ship is moved into that market's open stock, the price is the ship's sell value, the fleet keeps its cut (as for hauls) and the remainder is added to your credits. With no market it keeps the ship aboard and says so.
- Command Crew and AI subroutines stay bound to their ship while it is in a Fleet Command fleet, remain active on it, and are on the ship again when it returns. `Plugin.away(officer)` marks crew whose ship is away; they are skipped by captain-following and auto-assign.

## Points of interest and fleet screens

- `FleetCommand.Poi` records each place a fleet flags for the player (one per place, in the saved state). `FleetCommand.pois()` returns only those still open (`World.poiOpen`: the entity exists, has not expired and has not been dealt with) and drops the rest. `PoiIntel` shows them under Fleet management with a Show on map button each.
- The per-fleet description starts with the commander's portrait (128 px) and a ship list: live ships through the game's own fleet list, otherwise the hull sprites last seen (`Fleet.shipSprites`).

## Funding and swaps

- `FleetCommand.fundPurse` charges your credits and adds to the Explorer purse at once (no order, no comms delay); the Intel page offers 50k, 100k and 200k.
- At `FleetShopping.MAX_SHIPS` (30, not counting recovered ships being carried to storage or sale) `shop` calls `swap` instead of buying: `FleetShopping.chooseSwap` picks a sale and a purchase where the new ship scores at least `MIN_GAIN` (1.25x) higher for the need, keeps at least half of the old ship's other fuel, cargo and combat strength, and is affordable after the sale with a month's upkeep in hand. Captained ships (including the commander's) are never sold. The sale goes through `sellShips` with the fleet taking all of it.

## Messages, default share and names

- `FleetCommand.Msg.ticker` marks the reports that are also published on the campaign screen (`World.announce`, which shows a `FleetMessage` with the commander's portrait): docking at the base (`dockAtBase`), a directed fleet arriving home, lost ships and fleets, retreats and survival overrides, abandoning or withdrawing from a target, a lost base and funds running out. `note` and all other reports go to the log only.
- `FleetBase.CUTS` is 10/25/40/50% and `DEFAULT_CUT` is 50%.
- `FleetIntel.prefix` names a fleet's Intel entry `Active <role> fleet: <name>`.

## Not in this change
Autotrader and Privateer roles; hero-captain-specific eligibility, skills or personality effects on the share; a player-set risk appetite beyond the existing doctrine; selling recovered ships into base storage (recovered ships join the fleet); a configurable explore radius; reputation. No existing prepaid fleets needed migrating (none exist); saves without the new fields load as directed fleets.

## Saves
New fields on the fleet record (`role`, `baseId`, `baseName`, `phase`, `cut`, `purse`, `restUntil`, `earned`, `kept`, `trips`, `baseLost`, `standDown`, `noTargets`, `avoid`). Ids, names and numbers only. Old saves load unchanged as directed fleets.

## Verified
`ExplorerFleetTests` (104 checks, game replaced by the Fleet Command fakes): the cut arithmetic (cheapest first, whole units, never above the share, free items and single expensive items untouched, share cycling), creation and its refusals, docking and the report, the purse, resting and setting out, the full trip loop for weeks without any budget, flagged items kept across trips, nothing-left-to-explore, abandoning and avoiding a dangerous system, stand down and resume, recall, share and base changes, base loss and recovery, waiting for supplies, resupply from the purse, rejoin returning the purse, directed fleets refusing explorer orders, save round-trip and an old save, plus source checks of the real game side (storage access, crew never hauled, working stock kept, item removed before it is stored). Mutation-checked (13 mutants; the only survivors are equivalent: a zero charge for an explorer, and the "trip complete" recall which the safety net would also catch). Full sweep: 42 pass, the same 18 baseline failures as main. Jar rebuilt.

## Not verified in game – playtest checklist
1. Enable Fleet Command. Create a fleet, choose **Explorer fleet**, choose a base. It is formed free of charge and heads for the base.
2. At the base, check the Intel page: it unloads (empty at first), rests, then sets out for a nearby system.
3. After a sweep with a salvage haul, it returns; the report gives the haul's value and its share; **open the base's storage** and find the rest of the haul. Check no crew or marines were removed and it still carries supplies and fuel.
4. Change the share (10 / 25 / 40%); the next haul uses it.
5. **Stand down** at the base; it stays. **Resume** sets it out again. **Recall** sends it to the base and stands it down.
6. **Move base** to another market; it travels there and unloads there.
7. Let the base become hostile or lose storage access (or use debug): the fleet stops and says so; a new base restarts it.
8. Meet hostile fleets: it falls back, abandons that system, and does not return to it for 30 days.
9. Leave the base's supplies empty and the purse at zero: it waits at the base and reports, rather than going out short.
10. Save, quit and load at each stage: the fleet, purse and phase survive; nothing duplicates in storage.
11. **Rejoin** an explorer: the purse comes back to you.


## Trader (second slice)
Creating a fleet asks for a role after the commander: **Explorer** or **Trader**. Intel names follow the role ("Active trader fleet: ...").

A Trader uses the same base, purse, cut, resting, restocking, retreat, ship buying and swapping as an Explorer. Instead of sweeping it runs one job at a time from the base:
1. **Stock run** if the base's storage is short of supplies, fuel or heavy machinery (targets of 150 / 200 / 15 for every active fleet that works from the base). The commodity furthest below its target goes first. It buys from the cheapest friendly market in range that has at least 20 units to spare, never above 1.6 times the commodity's base price, spending at most 60% of its purse and the free cargo room, then goes home and puts it into the base's storage. The player pays nothing beyond what the fleet's purse spent.
2. **Profit run** only when nothing is short: buy at one market, sell at another, then home. A run must clear a 15% margin over the buying price and 1,000 credits of profit; quantities are limited by cargo room, 60% of the purse and what the markets can spare (excess) or need (deficit). Nearer runs score higher (profit divided by 2 plus the light years to each market).
3. **Profit sharing**: the purse gets back what it spent plus its share of the profit; the rest is paid to the player. A loss falls on the purse alone. Units a market would not take are put into the base's storage.

Pure rules are in `FleetTrade` (tested without the game). In the game, `FleetCommandWorld.Handle` supplies `quotes`, `stored`, `cargoRoom`, `basePrices`, `buy`, `sell` and `deposit`. Prices are read from the market's own supply and demand prices at quantity 1; because the two can be read either way round, the dearer is taken as what the market charges and the cheaper as what it pays, and the open market's tariff is added to the first and taken off the second. Markets in neutron star systems and hostile or hidden markets are left out.

New fields on the fleet record: `tradeCommodity`, `tradeBuyId`, `tradeBuyName`, `tradeSellId`, `tradeSellName`, `tradeLeg`, `tradeQty`, `tradeCost`, `tradeProfit`, `tradeStock`, `runs`, `delivered`.

Tests: `TraderFleetTests` (62 checks) with the Fleet Command fakes: stock targets and shortages, stock and profit selection, the profit split, the full buy-sell-home cycle, a losing run, an unsold remainder, a failed sale or purchase, retreat on a threat, saving and wiring.

## Privateer (third slice)
The creation dialog offers **Privateer** as a third role ("Active privateer fleet: ..." in Intel). It shares the base, purse, cut, resting, restocking, retreat and ship buying with the other roles.

At the base, rested and restocked, it lists the active person bounties (`PersonBountyIntel`) and the hostile fleets in systems with an active system bounty (`SystemBountyIntel`; valued as the game values them, size number times base amount per ship, at most three per bounty, only with 15 or more days left) within fuel range of the base and applies the rules in `FleetBounty` (pure, tested without the game):
- the target's fleet points divided by the fleet's own must be at most **75% of the commander's retreat ratio** (`FleetDoctrine.retreatRatio`: cautious .6, steady 1.0, aggressive 1.4, reckless 2.0), and the reward at least **5,000**;
- of the targets that pass, the best reward per (2 + light years from the base) is taken;
- the fleet log gets a "Bounty decision" entry listing up to five candidates, the limit, which was taken and why each other was refused.

In the game, `FleetCommandWorld.Handle` supplies `bounties`, `chase` and `bountyState`. `chase` gives the fleet an INTERCEPT assignment on the target and attaches a `BountyWatch` listener (ids only) to the target; when a battle involving both fleets ends with ours on the winning side and the target not, it records the win in our fleet's memory. Vanilla pays a person bounty only to the player, so the privateer pays itself: its cut goes into the purse and the rest to the player via `world.refund`.

A hunt (`objType` "bounty") ends in a win (paid), a target that is gone (nothing paid), 25 days without catching it, a retreat (the hunt is abandoned) or a recall order. After a resupply it resumes the chase if the target is still alive. After a win, if the system holds anything a sweep would visit (the derelicts and debris the battle left, and anything else salvageable there), the privateer sweeps that system with the Explorer's salvage rules and decision logging before heading home; unloading, selling and storing at the base work as for an Explorer. New fleet fields: `bountyName`, `bountyReward`, `bountyDays`, `bounties`.

Buying: when it takes nothing, `FleetBounty.shortfall` says whether it lacks power (a bounty of at least the minimum reward is too strong), range (one is beyond the fleet's range; bounties are listed out to 3 times the range so these are visible) or neither, and the fleet shops for that need with its purse through the usual ship-buying rules (including swaps when full).

Not covered: system bounties, mission bounties and pirate system bounties. Not yet played in the game.

Tests: `PrivateerFleetTests` (60 checks) with the Fleet Command fakes.

## Growing fleets
`FleetCommand.grow` buys for the first need in the role's priority order (`FleetShopping.priority`) that an affordable ship answers. It is used (a) by any fleet with fewer than `FleetShopping.SMALL_FLEET` (10) ships of its own when it lacks nothing in particular (and, from 10 up to the 30-ship limit, for a military ship only, whenever the purse can pay for one), and (b) by a Trader that has nothing worth trading. It is throttled by its own timer (`nextGrow`) so a failed look does not use up the normal shopping delay, and it buys through `shopFor`, so the purse, upkeep reserve and swap rules are unchanged.

