# AI Subroutine bonus summary (Intel)

Intel > Fleet management > Command Crew > **AI Ships**: selecting an AI ship now shows a **Combined bonuses** block under its subroutine slots. It lists every stat changed by that ship's active subroutines, scaled by the core grade (gamma x1.0, beta x1.25, alpha x1.5, omega x1.75, other cores x1.0), for example:

- Autofire accuracy +15%, Weapon turn rate +10% (Tactical Coordination)
- Acceleration, Deceleration, Turn acceleration, Maximum turn rate +10% (Predictive Navigation)
- Engine repair time -15%, Weapon repair time -15%, Campaign hull repair rate +10%, EMP damage taken -8% (Autonomous Repair)
- Fighter replacement time -15%; Phase cloak upkeep -10%; Supply and Fuel consumption -8%; Sensor strength +15%; ECM rating +5 points

On automated hulls it also shows the supply upkeep increase and the Automation penalty reduction. The block is empty for ships with no active subroutines.

## Accuracy
The listed amounts live in `AiSub.bonuses()`. `AiBonusSummaryTests` applies every specialisation to a test ship at every core grade and checks each listed figure against the stat change the game logic really makes, so the display cannot drift from the effects.

## Not verified in game
How the block looks in the AI Ships panel (spacing, scrolling with three subroutines on an automated hull).
