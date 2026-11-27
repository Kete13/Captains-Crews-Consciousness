# Playtest checklist for 0.25.0 (PR #114: Voss, Medical roles, officer cap, Explorer / Trader / Privateer fleets)

Tick each box as you go. "FC" = Fleet Command. Everything about fleets here has only been tested against a fake game, so please report anything that looks wrong, even if small. When something goes wrong, send the fleet's log (the history on its Intel page) and the lines containing "Fleet Command" from `starsector.log`.

## 0. Setup
- [ ] Luna settings > Command Crew: **Fleet Command enabled** is on (it is off by default).
- [x] Load an existing save: it loads with no errors, existing notable captains, crews and any old fleets are intact. Start a new campaign too if you can.
- [x] The main menu's **Missions** list no longer has any Hero Hull test missions.
- [ ] Intel > Fleet management shows Fleet Command, Points of interest and Command Crew.
- [ ] `starsector.log` has no errors or stack traces during any of the below.

## 1. Creating fleets
- [x] Create a fleet: pick ships, then a commander (a human officer), then the role. The role choices are **Explorer**, **Trader** and **Privateer**, each with a one-line description.
- [ ] Then pick a base (a friendly market or empty station where you can use storage); the chosen place shows on the map before you confirm.
- [ ] The fleet is named for its commander ("<Name>'s explorers", "...traders", "...privateers") and shows in Intel as "Active explorer fleet: ...", "Active trader fleet: ...", "Active privateer fleet: ...".
- [ ] The fleet goes to the base, docks, and sets out on its own. No budget is asked for.
- [x] There is no way to create a directed fleet (no budget, Go to, Patrol, Mission, Set home, Send funds), and no minimum budget setting.
- [ ] Command Crew and AI subroutines go with their ship, stay active while it is away, and are there when it returns.
- [ ] The fleet page opens with the commander's portrait, large, then sprites of all the fleet's ships.

## 2. Fleet page and orders (all roles)
- [ ] The buttons are wide enough to read. **Recall to base and stand down**, **Stand down at your next visit to the base** (becomes **Resume exploring / trading / hunting** once set), **Move base...**, **Fleet keeps N% of ... (change)** and **Give 50,000 / 100,000 / 200,000** are present.
- [ ] The share wording matches the role: "earnings" (Explorer), "profit" (Trader), "bounties" (Privateer).
- [ ] The share can be 10, 25, 40 or 50 percent; new fleets default to 50 and existing ones keep their share.
- [ ] Give money: your credits drop at once and the purse rises, wherever the fleet is.
- [ ] Move base: pick a place, confirm; the order shows as on its way and applies when it arrives (comms delay).
- [ ] Recall: the fleet goes home and stands down. Stand down at next visit: it finishes its trip first, then waits at the base. Resume starts it again.
- [ ] Comms: orders are delayed (about 0.25 day per light year) outside contact and applied in order; a recall out of contact is not applied early; messages arrive late with event time and received time.
- [ ] The fleet page no longer lists the places needing your decision; they are in Points of interest.
- [ ] Meeting a fleet in space and opening comms offers **Reabsorb the fleet into mine**; it works and returns the purse. Every captain is still in their ship afterwards.
- [ ] Messages on the campaign screen come only for a fleet back at its base and for emergencies (loss, retreat, base lost, funds running out), with the commander's portrait; clicking one opens that fleet's page.

- [ ] Meet a fleet and open comms: **Transfer ships and their captains to this fleet** offers your ships (not the flagship or wings). The ships join the fleet with their captains, the log says "Took on N ships from you", and a fleet at 30 ships refuses more.
- [ ] Rescue a lost captain, recover their ship, strip it of any captain, then transfer it: the captain goes back aboard and the log says "Back aboard".
- [ ] The Fleet Command overview no longer lists past fleets; disbanded fleets disappear from Intel.
- [ ] After 60 days, a fleet's routine log entries (decision working, hunt progress, arrivals) are cleared when it docks; purchases, payouts and losses stay.
- [ ] Finding a captain (distress call, rescue, return, joining) and finding a lost ship's wreck each pop up on the campaign screen with the portrait.

## 3. Explorer fleets
- [ ] Before setting out the log shows a trip plan (fuel for the round trip, supplies, purse, base storage). If it cannot cover the trip it stays home and says what is missing.
- [ ] It sweeps nearby systems, salvages unguarded finds, and unloads into the base's storage when it docks, keeping its share of their value.
- [ ] Its range comes from its own fuel tanks (no fixed limit); it never goes more than about 75 percent of a round trip.
- [ ] It keeps out of neutron star systems and away from black hole event horizons (setting in the mod menu; 0 turns the distance off), and gives up a target it has had to turn back from twice, leaving it for 180 days.
- [ ] Targets more than 60000 units from a system's centre are ignored.
- [ ] **Salvage decisions**: for each derelict ship the log has its own entry with worth now, 75% of pristine, the fleet median, the three rules, which applied and what was done. Sell: sold at a market after the trip (share kept, rest to you). Store: put in base storage. Salvage: the hull is left and the derelict salvaged as the game's Salvage does, with what the game gave (or why not) logged. A derelict left alone says so.
- [ ] Ships you command yourself still recover every ship.
- [ ] Retreat, resupply and survival override still behave as before (cautious falls back sooner than aggressive; a badly damaged fleet goes home).

## 4. Points of interest report
- [x] Intel > Fleet management > **Points of interest** lists every place your fleets found and left for you, each with a **Show on map** button.
- [x] Each entry shows the object as it looks in campaign view: a derelict ship as its own hull sprite; other objects with their campaign sprite, or no icon at all (please report which objects show no icon).
- [x] A place leaves the list once it has been salvaged, recovered or dealt with.
- [ ] Wrecks and missing captains from lost ships still appear in Intel, and you can still find and rescue them by flying to them.

## 5. Trader fleets
- [ ] First it checks the base's storage for supplies, fuel and heavy machinery (150, 200 and 15 per fleet working from the base). If any is short it buys the most-needed one from the cheapest friendly market in range, at no silly price, and delivers it to the base's storage. The log says why.
- [ ] Once the base is stocked it picks the best buy-low, sell-high run in range (at least a 15% margin and 1,000 profit), buys with at most 60% of its purse, sells, and shares the profit: the fleet keeps its share, the rest comes to you. A loss falls on the purse.
- [ ] Stock runs are paid from the purse and bring no income (please check the prices look sensible: which of the game's two price functions means "charge" and which "pay" is not confirmed).
- [ ] Unsold goods are handled sensibly (kept for the next market or stored); nothing is lost or duplicated.
- [ ] A trader with a hostile fleet near its destination falls back and reports.
- [ ] With nothing worth trading and money in the purse, it buys a ship (cargo first, then power, then range).

## 6. Privateer fleets
- [ ] At the base it logs a **Bounty decision**: the limit (75% of its commander's retreat point), up to five candidate bounties with reward, strength and distance, which was taken, and why each of the others was refused or passed over.
- [ ] A cautious commander takes only easy targets; a reckless one takes harder ones. Targets stronger than the limit and bounties under 5,000 are refused with the numbers shown.
- [ ] It sets out after the target. The log every few days says where the target is, how far off, and what the game is ordering the fleet to do. If it goes to the wrong place or never meets the target, send these lines.
- [ ] It travels to the target's system first if it is elsewhere, then intercepts and fights, even a target close to the limit.
- [ ] On a kill, the reward is paid: the fleet keeps its share in the purse, the rest comes to you ("Bounty collected" message).
- [ ] If you or someone else kills the target first, the fleet reports it is gone and nothing is paid.
- [ ] It gives up on a target it cannot catch after 25 days, and abandons a hunt that turns dangerous. After a resupply it resumes the hunt if the target is still alive. A recall order ends the hunt.
- [ ] After a win it sweeps the system for the derelicts and debris the battle left (log line "Going through what the fight left in ..."), then goes home and unloads. Please report whether wrecks and debris really appear after the fight.
- [ ] If no bounty is takeable it says why and buys: power when they are too strong, range when they are out of reach (it looks out to three times its range and lists those as "out of reach"). With nothing worth having it just waits and keeps its money.

## 7. Buying ships
- [ ] Any fleet with fewer than 10 ships of its own buys a ship even when nothing is lacking, taking the first need in its role's order (Explorer: range, cargo, power; Trader: cargo, power, range; Privateer: power, range, cargo).
- [ ] Explorers buy fuel capacity when they run out of targets, cargo capacity when the hold comes home nearly full, military power after repeated retreats.
- [ ] Ships are bought from open markets in range, in standard fit with crew, from the purse, keeping a month's upkeep in hand. The fleet stops at 30 ships and then swaps one for a clearly better one (at least 25 percent more for the need, not losing more than half in the others, difference affordable).
- [ ] A fleet of 10 to 29 ships with nothing lacking and enough in the purse adds a military ship (power), and stops at 30. One that cannot afford a military ship buys nothing.

## 8. Voss, Medical roles and the officer cap
- [x] "Where the Compass Breaks" appears as a recruitment commission and plays through: abandoned probe, damaged Last Meridian, the survey shuttle, the anomalous beacon, and the defence. A retreat never counts and the Last Meridian fights beside you.
- [x] Voss (Steady, level 5, Dead Reckoning) joins with The Last Meridian (Survey Crest, always recoverable). Dead Reckoning: after 6 seconds without firing or taking damage, +20% sight range and steadier aim, and the first hit spoils the target's accuracy for 3 seconds.
- [x] The three Medical roles (Epidemiologist, Combat medic, Flight surgeon) can be assigned, scale with advancement, and respect one Medical officer per ship.
- [x] Each notable captain in your fleet adds one officer slot; regular officers keep exactly the vanilla cap. The old catch-up bonus is gone. The "Notable captain limit" setting (0 = unlimited) caps new recruits without removing existing ones.

## 9. Saves and safety
- [ ] Save and load while: a fleet is docked, out sweeping, on a trade run, on a hunt, retreating, waiting for an order, carrying salvage or goods. All states come back the same.
- [x] No duplicated ships, officers, loot, goods or wrecks after loading; every captain still in their ship.
- [ ] With Fleet Command switched off the game behaves as before.

## Known limits (do not report as bugs)
- A recovered ship has a new id; per-ship AI subroutine and personality records do not follow it.
- Privateers take only person bounties on wanted captains; system bounties and mission bounties are not used.
- A privateer sweeps the whole system after a win, not just the battle site.
- An idle trader keeps buying ships while it has money beyond its upkeep reserve.
- Distress ranges are simple distances, not the game's sensor model.
- The game's own fleet AI still handles real combat.
