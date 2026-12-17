# Fleet Command

Open **Intel → Fleet management → Fleet Command** to create and manage fleets. The module is enabled by default. Ships assigned to an autonomous fleet are real ships transferred out of your fleet; combat and losses are possible.

## Getting started

1. Choose ships and a human officer commanding one of them. The player, AI cores and your current flagship are not eligible commander/flagship selections.
2. Choose the fleet's role and a non-hostile base where you can use storage. Abandoned stations with accessible free storage, including derelict terraforming platforms, are also supported.
3. Stock the base with supplies, fuel and heavy machinery. Review the fleet's purse and retained earnings share.
4. Read its Intel page for its current phase, orders, last report and reasons for waiting.

| Role | Main work | What comes back |
|---|---|---|
| Explorer | Sweeps reachable systems, surveys and salvages unguarded discoveries | Goods and recovered ships deposited at base; complicated discoveries flagged for you |
| Trader | Stocks the base, sells Sale Dock ships and makes profitable trade runs | Stock for shared fleets, and your share of trading/sale proceeds |
| Privateer | Selects suitable person or system bounty targets within reach | Your share of bounty earnings; salvage after successful hunts where possible |

## Money, range and orders

The fleet has its own purse for buying supplies, repairs and ships. New fleets keep **50%** of earnings by default; available share choices are **10%, 25%, 40% or 50%**. You can add funds and change its share on its Intel page.

Explorers check round-trip fuel and supplies before leaving. An empty purse or base can make a fleet wait; forming it is not a guarantee that it can afford its first trip. Range also depends on fuel capacity and fleet consumption.

Orders and reports use a communications model: default link range **18 LY**, delay **0.25 days per LY**, minimum **0.25 days**. Outside contact, orders may wait and the last reported position can be stale.

Recall, stand down, resume and move-base controls let you manage work. Rejoining requires the appropriate fleet state and proximity; the remaining purse returns with the fleet. Command Crew and AI records stay associated with ships while they are away.

## Trader stocking and fuel capacity

Base targets default to **150 supplies, 200 fuel and 15 heavy machinery per fleet based there**. A commodity becomes short only when storage falls below **50% of its target**; a stocking run then aims to refill the full target. Change the trigger percentage under LunaLib’s **Traders** settings. Cargo space, availability, purse and price limits can reduce the actual haul.

After a stocking run, a trader takes a profitable run before stocking again when one is available. If fuel is the only shortage but no worthwhile fuel run is possible, that shortage no longer prevents profitable trading.

Fuel purchases must fit the trader’s tanks and leave at least the minimum worthwhile haul after the trip home. At least half the purchased fuel must survive that return trip. A trader whose tanks make otherwise possible fuel deliveries uneconomic reports the problem and prioritises shopping for more fuel capacity, subject to its purse and available ships.

## Sale Docks

While you have a Trader fleet, accessible storage markets can show a **Sale Dock**. Leave ships there for a Trader to collect and sell at a friendly open market. Hero hulls and ships with an officer aboard are refused.

The defaults are **eight ships per run** and **10% sale commission**. Base stocking takes priority. Failed or abandoned runs return their sale cargo to the base's Sale Dock where possible. Check the fleet log for proceeds and commission.

## Dangerous systems

Autonomous fleets check the system's own threat rating first; a visible warning beacon is a fallback rather than a requirement. Native Remnant themes map to high (Resurgent), medium (Suppressed) and low (Destroyed). Compatible Convergence system ratings are also recognised.

| Fleet activity | Systems avoided |
|---|---|
| Every autonomous fleet | High danger and hostile-controlled systems |
| Explorers, traders and ship-shopping trips | Any positive danger rating: low, medium or high |
| Privateers below 150 fleet points | Medium and high danger |
| Privateers at least 150 fleet points | High danger; medium danger is allowed by this rule |

A fleet's own home system is exempt. These checks govern destination selection, including trading, shopping, Sale Docks and bounty targets; they do not guarantee a safe route or immunity to nearby hostile fleets. A safe-looking system can still be excluded without a beacon.

## Safety and losses

Fleets can retreat, resupply, lose ships or be destroyed. Commander temperament affects decisions within safety limits. Explorers avoid neutron star systems and skip specified event-horizon danger zones; ordinary game movement can still expose them to hazards.

Protected hero losses can generate recovery wrecks, and missing captains can be rescued or return. Follow Intel markers and rescue reports; protection is not a promise that every destroyed ship is immediately available.

Fallen fleets retain a limited final service record. Fleets lost before that recording feature cannot have their full history reconstructed. Check [Troubleshooting](Troubleshooting) when a fleet waits or stops reporting.

## Fallen fleets and recovery

A destroyed autonomous fleet keeps a final record under **Fallen fleets**: name, role, commander, last-known place, work completed, ships, money and a short final log. The latest 10 are displayed, with up to 40 retained; its last six log entries are saved. Fleets removed before this feature cannot have a full history reconstructed.

Ships and captains still attached when contact is lost are processed individually. Protected hero ships can leave tracked wrecks and missing captains can be rescued or return. Rescue reports can reveal the ship's last position; check the associated **Show on map** actions. Ship recovery and captain rescue are separate events.

For the new captain groups, members in the same autonomous fleet can form their team together. A member in one autonomous fleet does not count as together with a member in your fleet or another autonomous fleet. See [Group liveries](Group-Liveries#forming-a-team).
