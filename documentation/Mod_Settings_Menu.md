# Mod settings menu (LunaLib)

The settings are in LunaLib's mod settings screen. They are grouped into tabs, and each tab into headed sections. Every row shows its default in its description; changes apply from the next time the value is read, which for most is straight away.

Setting ids never change, so values you have already saved carry over when the menu is reorganised.


## Hero missions

### Recruitment missions

How often the bars offer notable captain missions.

| Setting | Default | Range |
|---|---|---|
| Offer 1 hero mission per X bars | 8 | 1 to 1000 |

### Notable captains

Notable captains are the named hero captains you recruit from missions.

| Setting | Default | Range |
|---|---|---|
| Notable captain limit | 0 | 0 to 100 |

## Recruitment

### Chances

One offer per fleet activity. Changes affect future unclaimed events and visits.

| Setting | Default | Range |
|---|---|---|
| Base battle recruitment chance (percent) | 30 | 0 to 100 |
| Base salvage recruitment chance (percent) | 25 | 0 to 100 |
| Base survey recruitment chance (percent) | 25 | 0 to 100 |
| Base discovery recruitment chance (percent) | 20 | 0 to 100 |
| Base combined station offer chance (percent) | 10 | 0 to 100 |
| Bar primary venue share (percent) | 50 | 0 to 100 |

### Timing

How often offers can come.

| Setting | Default | Range |
|---|---|---|
| Shared recruitment cooldown (days) | 1.5 | 0 to 60 |
| Same-market revisit interval (days) | 30 | 1 to 365 |

### Battle recruits: department weights

Which department the officer offered after a battle activity is likely to belong to. All six weights for this activity are normalised together.

| Setting | Default | Range |
|---|---|---|
| Battle: Command and Tactics weight | 30 | 1 to 100 |
| Battle: Engineering weight | 11 | 1 to 100 |
| Battle: Science and Intelligence weight | 13 | 1 to 100 |
| Battle: Navigation weight | 17 | 1 to 100 |
| Battle: Operations and Logistics weight | 9 | 1 to 100 |
| Battle: Medical and Personnel weight | 20 | 1 to 100 |

### Salvage recruits: department weights

Which department the officer offered after a salvage activity is likely to belong to. All six weights for this activity are normalised together.

| Setting | Default | Range |
|---|---|---|
| Salvage: Command and Tactics weight | 8 | 1 to 100 |
| Salvage: Engineering weight | 22 | 1 to 100 |
| Salvage: Science and Intelligence weight | 13 | 1 to 100 |
| Salvage: Navigation weight | 16 | 1 to 100 |
| Salvage: Operations and Logistics weight | 25 | 1 to 100 |
| Salvage: Medical and Personnel weight | 16 | 1 to 100 |

### Survey recruits: department weights

Which department the officer offered after a survey activity is likely to belong to. All six weights for this activity are normalised together.

| Setting | Default | Range |
|---|---|---|
| Survey: Command and Tactics weight | 8 | 1 to 100 |
| Survey: Engineering weight | 16 | 1 to 100 |
| Survey: Science and Intelligence weight | 35 | 1 to 100 |
| Survey: Navigation weight | 14 | 1 to 100 |
| Survey: Operations and Logistics weight | 15 | 1 to 100 |
| Survey: Medical and Personnel weight | 12 | 1 to 100 |

### Exploration recruits: department weights

Which department the officer offered after a exploration activity is likely to belong to. All six weights for this activity are normalised together.

| Setting | Default | Range |
|---|---|---|
| Exploration: Command and Tactics weight | 10 | 1 to 100 |
| Exploration: Engineering weight | 15 | 1 to 100 |
| Exploration: Science and Intelligence weight | 35 | 1 to 100 |
| Exploration: Navigation weight | 20 | 1 to 100 |
| Exploration: Operations and Logistics weight | 10 | 1 to 100 |
| Exploration: Medical and Personnel weight | 10 | 1 to 100 |

## Command Crew

### Command Crew

| Setting | Default | Range |
|---|---|---|
| Officers per ship | 6 | 1 to 6 |
| New crew portraits | Crew and captain portraits | Crew portraits only, Crew and captain portraits, Captain portraits only |

### Familiarity

Crew grow familiar with the ship they serve on, which raises their bonuses.

| Setting | Default | Range |
|---|---|---|
| Days of service per familiarity step | 50 | 5 to 365 |

### Combat display

| Setting | Default | Range |
|---|---|---|
| Command Crew pip opacity | 55 | 10 to 100 |

## AI cores

### AI subroutines

Subroutines developed on AI cores after they have served on a ship.

| Setting | Default | Range |
|---|---|---|
| Service days before a subroutine can be developed | 60 | 1 to 730 |
| Development days: first subroutine | 30 | 1 to 730 |
| Development days: second subroutine | 60 | 1 to 730 |
| Development days: third subroutine | 90 | 1 to 730 |
| Credits: first subroutine | 15000 | 0 to 10000000 |
| Credits: second subroutine | 30000 | 0 to 10000000 |
| Credits: third subroutine | 60000 | 0 to 10000000 |
| Supply upkeep per subroutine (percent) | 10 | 0 to 50 |
| Automation penalty reduction per subroutine (percent) | 10 | 0 to 30 |

### AI personalities

Personalities develop on AI cores after service, and enemy AI captains receive one.

| Setting | Default | Range |
|---|---|---|
| AI personalities | true | on or off |
| Service days before a personality develops | 30 | 1 to 365 |
| Personality temperaments | true | on or off |
| Personality temperament in combat | true | on or off |

### Recovering enemy personalities

Chance that a defeated enemy AI captain leaves a Neural Network Matrix in the salvage.

| Setting | Default | Range |
|---|---|---|
| Recover enemy personality: Gamma (percent) | 15 | 0 to 100 |
| Recover enemy personality: Beta (percent) | 25 | 0 to 100 |
| Recover enemy personality: Alpha and above (percent) | 40 | 0 to 100 |

### Chatter

| Setting | Default | Range |
|---|---|---|
| AI personality chatter | 0 | 0 to 2 |

## Fleet Command

### Fleet Command

Autonomous Explorer, Trader and Privateer fleets that work from a base. Settings for each role are on their own tabs.

| Setting | Default | Range |
|---|---|---|
| Fleet Command | false | on or off |

### Communications

Reports and orders travel at a delay that grows with distance, and stop altogether beyond the link range.

| Setting | Default | Range |
|---|---|---|
| Link range (light years) | 18 | 1 to 500 |
| Link delay per light year (days) | 0.25 | 0 to 2 |
| Shortest link delay (days) | 0.25 | 0 to 10 |
| Days of silence before a fleet is presumed lost | 10 | 1 to 60 |
| Failed contact checks before a fleet is declared lost | 3 | 1 to 20 |

### Reports and records

What a fleet reports and how much of its history is saved.

| Setting | Default | Range |
|---|---|---|
| Days to keep routine log entries | 60 | 10 to 3650 |
| Most log entries kept per fleet | 500 | 100 to 5000 |
| Days between repeated reminders | 5 | 1 to 30 |

### Money

Each fleet works from its own purse, and the share it keeps is set per fleet in its Intel page.

| Setting | Default | Range |
|---|---|---|
| Share a new fleet keeps | 50 | 10, 25, 40, 50 |
| Share of its purse spent on each docking | 50 | 0 to 100 |
| Most of its budget spent on one resupply stop | 25 | 1 to 100 |
| Days between resupply stops | 10 | 0 to 60 |

### Routine

| Setting | Default | Range |
|---|---|---|
| Days a fleet rests at its base between trips | 1 | 0 to 30 |
| Days before it looks again when nothing is worth doing | 10 | 1 to 60 |
| Days it keeps away from a system it retreated from | 30 | 1 to 365 |

### Safety

When a fleet breaks off. A cautious or reckless commander moves these limits, but nobody passes the hard limits below.

| Setting | Default | Range |
|---|---|---|
| Always retreat when hostiles are this strong (percent of the fleet) | 175 | 50 to 1000 |
| Always retreat when hulls fall to (percent) | 35 | 5 to 90 |
| Always resupply when combat readiness falls to (percent) | 30 | 5 to 90 |
| Always resupply when supplies fall to (percent) | 10 | 0 to 90 |
| Always resupply when fuel falls to (percent) | 10 | 0 to 90 |
| Distance at which a hostile fleet counts as a threat (units) | 2500 | 500 to 20000 |
| Fleet keeps clear of event horizons by (units) | 2000 | 0 to 20000 |

### Lost ships and captains

What happens to the captains of ships a fleet loses.

| Setting | Default | Range |
|---|---|---|
| Chance a captain of a lost ship survives (percent) | 80 | 0 to 100 |
| Shortest time a survivor hides (days) | 3 | 0 to 60 |
| Longest time a survivor hides (days) | 6 | 0 to 60 |

## Explorers

### Trips

How an Explorer plans a sweep of a system.

| Setting | Default | Range |
|---|---|---|
| Days allowed to sweep each system | 10 | 1 to 60 |
| Fuel and supplies carried compared with the estimate (percent) | 125 | 100 to 300 |
| Times it turns back from a target before giving up on it | 2 | 1 to 10 |
| Days it then leaves that target alone | 180 | 10 to 720 |

### Salvage

Which derelict ships an Explorer recovers as hulls and which it salvages for goods.

| Setting | Default | Range |
|---|---|---|
| Fleets recover derelicts worth at least (credits) | 70000 | 0 to 10000000 |
| Always recover ships worth more than (percent of your credits) | 50 | 0 to 100 |

## Traders

### Profit runs

When a Trader thinks a run is worth making.

| Setting | Default | Range |
|---|---|---|
| Smallest profit margin worth a run (percent) | 15 | 0 to 500 |
| Smallest profit worth a run (credits) | 1000 | 0 to 1000000 |
| Most of its purse put into one run (percent) | 60 | 5 to 100 |
| Smallest profit haul (units) | 10 | 1 to 1000 |

### Stocking the base

A Trader keeps the base supplied for every fleet that works from it.

| Setting | Default | Range |
|---|---|---|
| Supplies to keep at the base for each fleet | 150 | 0 to 10000 |
| Fuel to keep at the base for each fleet | 200 | 0 to 10000 |
| Heavy machinery to keep at the base for each fleet | 15 | 0 to 1000 |
| Smallest stocking haul (units) | 20 | 1 to 1000 |
| Highest price paid when stocking the base (percent of base price) | 160 | 100 to 1000 |

### Sale Docks

A Trader can collect ships you leave in a Sale Dock and sell them at the nearest open market.

| Setting | Default | Range |
|---|---|---|
| Trader commission on Sale Dock ships (percent) | 10 | 0 to 100 |
| Most ships taken on one run | 8 | 1 to 30 |

## Privateers

### Choosing bounties

A Privateer takes only a bounty it expects to win, then the best reward for the distance.

| Setting | Default | Range |
|---|---|---|
| Strongest target it will take (percent of its retreat limit) | 75 | 10 to 200 |
| Smallest reward worth a hunt (credits) | 5000 | 0 to 10000000 |
| Days it chases one target before giving up | 25 | 2 to 120 |
| Fewest days left on a system bounty worth hunting | 15 | 1 to 365 |
| Fleets offered from one system bounty | 3 | 1 to 20 |

## Fleet ships

### Buying ships

Fleets buy ships at their base market when something is lacking: range, cargo space or fighting power.

| Setting | Default | Range |
|---|---|---|
| Fleets under this many ships keep buying | 10 | 0 to 100 |
| Fleets stop buying and start swapping at (ships) | 30 | 1 to 100 |
| Days between shopping attempts | 5 | 1 to 60 |
| Improvement a replacement ship must bring (percent) | 125 | 101 to 500 |
| Cargo space counts as lacking when filled to (percent) | 90 | 50 to 100 |
| Retreats that count as running often | 2 | 1 to 10 |
| Window for counting retreats (days) | 60 | 5 to 365 |

## Debug

### Debug

Leave these off unless you are testing.

| Setting | Default | Range |
|---|---|---|
| Enable debug mode | false | on or off |
| Add 1,000,000 credits (toggle and save) | false | on or off |
| AI personality debug log | false | on or off |
