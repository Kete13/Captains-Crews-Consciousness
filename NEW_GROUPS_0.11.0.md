# Hero Hulls 0.11.0 — Shared group commissions

Author: Kete. Target: Starsector 0.98.5a-RC4.

This build contains 41 named captains/ships, 32 campaign commissions and 32 standalone combat tests. Replace the existing HeroHulls folder, restart the game and load your save. Existing indexes 0–28, mission state and approval flags are retained. All four new group commissions are in the ordinary bar pool, at half the offer weight of a single-captain mission with the same difficulty. The overall default remains one new offer per eight eligible bars, configurable through LunaLib.

## Shared mission structure

Each group has one lead job, one offer, one intel entry and one persistent return-bar contact. Member ship discoveries also lead to that shared entry. The initial scenes name several speakers and switch the displayed portrait as they speak; members also contribute to objective scenes. After completion, recruit individual captains as officer slots permit. Recruiting the lead does not remove the other members' contact, and each captain grants only their own ship under the existing ownership check.

| Group | Commission | Playable stages |
|---|---|---|
| The Black Ledger | Terms and Conditions | Decode the contract; trace the facility; fight its corporate recovery fleet alongside all three heroes; purge the identification archive; debrief. |
| The Ironbound | No One Left Behind | Prepare two civilian transports; defend three successive pirate waves in separate engagements; deploy a transport in every engagement and keep at least one deployed transport alive; authorise evacuation; debrief. |
| The Ghost Convoy | Nothing to Declare | Meet the physical follow fleet; keep or jettison the experimental device; escort through a fuel-based patrol-evasion checkpoint and paid customs inspection; reach the marked hyperspace exit; defeat the pursuit; confirm convoy safety; debrief. |
| The Drowned Choir | Two Minds, One Grave | Recover the neural diagnostic; deploy both experimental ships against automated quarantine ships; neither may be disabled or destroyed; sever the station's coercive uplink; debrief. |

The Ghost Convoy's checkpoints require player and convoy to be in the same location and within 1000 units of the marker. Patrol evasion costs 20 fuel; customs uses a scripted 30000-credit inspection bond rather than altering vanilla customs inspections. Retaining the experimental device brings a heavier final fleet. The convoy stays out of that engagement. This is an escort/encounter storyline, not a global change to patrol behaviour.

Ironbound transports are temporary player-fleet ships for each engagement and must be deployed manually. Surviving transports carry forward in number between waves. A failed survival check leaves the commission open for another attempt. Choir ships are similarly temporary allies; keeping them in reserve does not satisfy the objective. A retreat never advances a combat stage. There are no deadlines.

## Kade and Holt

The Broken Chain was already a shared campaign job at index 7, with index 8 referring to it. That mapping and all save progress remain intact. Their joint offer now includes lines from both hunters, and bar/intel labels identify Kade and Holt together. Redundant standalone Bloodhound and Headsman tests have been removed; the joint Broken Chain test remains. No completed campaign job or captain is deleted.

## The two Ledgers

Octavian Rehn's former employer is the corporate network that betrayed Mateo Rook. Rehn refused the order to eliminate Rook's survivors, then found his own team listed for termination. The Black Ledger archive contains operative identities; purging it does not erase Rook's financial evidence. Either recruitment order works: having Rehn present adds context to Rook's offer; having Rook present changes the Ledger team's introduction. Once both join, a one-time exchange records their uneasy reconciliation. They also have a linked deployment exchange in combat.

## Combat conversation and support

Related captains can exchange a call and delayed response when deployed alive, on the same side and within 2000 units. Responses are queued for 1.5 seconds, checked again before display and rate-limited to one exchange per 25 seconds across the battle. Replies are suppressed if either participant dies, departs, changes side or moves out of range. Solo deployment retains ordinary individual chatter. These are text messages and floating text, not recorded audio. Kade and Holt participate too.

Ship-specific support effects belong to the named hulls; ordinary personal signature skills follow the officers. Support effects use named non-stacking modifiers, expiry timers and range checks. Missing partners remove pair bonuses. Ghost Convoy campaign bonuses require active, non-mothballed player-fleet hulls: two members grant a five-percent fleet sensor-profile reduction, and all four grant a five-percent fuel-use reduction. Dead Drop's Supply Network gives a three-percent fleet maintenance reduction and five-percent additional generated supplies/machinery when actually deployed. Removing or storing ships clears fleet modifiers.

### Black Ledger — Octavian Rehn

Base hull: Fury. Hostile Takeover: Marks the selected enemy within 1200 units. Allied weapon EMP against it increases by 25 percent within 1200 of Black Ledger. With a second Ledger ship nearby, allied weapon damage against the mark also increases by 5 percent.

Personal skill — Director's Discretion: Energy weapons generate 10 percent less firing flux.

### Redacted — Ilya Chen

Base hull: Scarab. System Breach: Activating the ship system increases a selected enemy's weapon firing flux by 10 percent for 4 seconds, while within 900 units. Repeated applications refresh rather than stack.

Personal skill — Clean Entry: Ship-system cooldown decreases by 10 percent.

### Final Notice — Dax Mercer

Base hull: Brawler. Collection Due: While attacking a selected enemy within 800 units, gain 15 percent speed and 10 percent weapon damage. Damage rises to 15 percent if the enemy is also marked by a nearby Black Ledger.

Personal skill — Firm Delivery: Acceleration and deceleration increase by 20 percent.

### Iron Oath — Admiral Roland Harker

Base hull: Mora. Hold the Line: Allied ships within 900 units take 8 percent less armour damage. Does not stack with another Iron Oath.

Personal skill — Veteran Deck Crews: Fighter replacement time decreases by 10 percent.

### Last Bastion — Lieutenant Branka Drazic

Base hull: Centurion. Guardian Protocol: Activating the ship system protects the nearest other allied ship within 600 units for 4 seconds, reducing shield, armour and hull damage taken by 15 percent. Does not stack.

Personal skill — Stand Fast: Disabled weapons and engines repair 15 percent faster.

### Broken Spear — Commander Gideon Shaw

Base hull: Condor. Counterstrike: When an allied non-fighter ship within 900 units loses hull, own fighters gain 10 percent additional weapon damage for 6 seconds. Refreshes without stacking.

Personal skill — Measured Counterattack: Own fighters deal 10 percent more weapon damage, including replacement wings.

### Ghostrunner — Captain Rhea Vance

Base hull: Falcon. Slipstream: Activating the ship system gives allies within 900 units 10 percent speed and 20 percent acceleration and turning for 4 seconds. Does not stack with another Ghostrunner.

Personal skill — Find the Gap: Maximum combat speed increases by 5 percent.

### False Manifest — Tomas Greaves

Base hull: Mule. Hidden Compartments: Cargo capacity increases by 30 percent. Built-in Shielded Cargo Holds use the vanilla contraband-scan protection mechanic.

Personal skill — Plausible Paperwork: Peak combat performance time increases by 20 percent.

### Needle's Eye — Jett Halden

Base hull: Kite. Impossible Escape: Once per battle below 30 percent hull, gain 50 percent speed and 25 percent shield, armour and hull damage resistance for 5 seconds. No healing.

Personal skill — Reckless Precision: Maximum combat speed increases by 5 percent.

### Dead Drop — Mavis Tolland

Base hull: Buffalo. Supply Network: While Dead Drop is active in the player fleet, all ships use 3 percent fewer routine maintenance supplies. If it deploys, generated post-battle supplies and heavy machinery increase by 5 percent. Does not stack.

Personal skill — Lean Provisioning: Routine supply maintenance decreases by 15 percent.

### First Voice — Dr. Selene Arct

Base hull: Aurora. Resonance Link: Activating the ship system gives Second Voice 15 percent more flux dissipation for 6 seconds while within 1200 units. While paired nearby, both gain 5 percent flux capacity. Either system activation grants the partner 10 percent less firing flux for 4 seconds.

Personal skill — Neural Equilibrium: Flux dissipation increases by 5 percent.

### Second Voice — Unit ECHO-7

Base hull: Manticore. Feedback Cascade: While First Voice is nearby and its flux is falling, gain 10 percent weapon damage and rate of fire. While paired within 1200 units, both gain 5 percent flux capacity. Either system activation grants the partner 10 percent less firing flux for 4 seconds.

Personal skill — Parallel Solution: Ballistic weapons generate 10 percent less firing flux.

## Assets, compatibility and validation

All 12 approved ship paintjobs and portraits are included under the renamed identities. Native sprite canvases and alpha masks match the supplied originals; hull skins inherit vanilla mount geometry and systems. Icons and dedicated descriptions are included. Exact muzzle/art alignment, escort navigation and overall balance still need inspection in the actual 0.98.5a-RC4 engine.

The 0.10.1 Harbinger glow files and 0.10.2 compatible-loadout fallback remain included. Existing ship-system definitions and previously corrected weapon variants are unchanged. New fitted variants use valid installed templates; unsupported mounts are logged and left empty for refit instead of aborting startup. No new gameplay code uses reflection or filesystem access.

Production code compiles to Java 8 bytecode against the available 0.98a-RC7 API dependencies. Automated tests exercise real compiled code using API proxies; they do not emulate the game engine. All four new commissions remain awaiting in-game playtesting and have not been marked signed off. See validation/release_audit_0.11.0.json for the packaged checks.
