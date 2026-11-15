# Hero Hulls 0.7.0 — Kete

Built on the supplied HeroHulls (2).zip / 0.6.0, preserving the existing twelve heroes and their expanded missions.

| Captain | Ship | Commission | Starting personality | Visible signature |
|---|---|---|---|---|
| Admiral Cassian Thorne | Iron Testament / Dominator | The Court of Ashes | Steady | Veteran of the Ashes: 10% less armour damage |
| Dr. Elian Vey | Pale Equation / Paragon | The Silence Between Stars | Cautious | Constrained Prediction: 10% less energy firing flux |
| Seraphine Marr | Gilded Lie / Odyssey | The Price of a Crown | Aggressive | Royal Improvisation: 10% shorter system cooldown |

All three start at level 6 with six ordinary skills (first three elite) plus their signature. They retain the existing individual level-10 progression mechanism and can earn experience. Portraits are supplied portraits 13–15. Sprites use approved native paintjobs, preserving the vanilla alpha mask, silhouette, mount and engine locations. Author: Kete.

## Ship abilities and first-pass balance
- Unyielding Doctrine: +20% armour, +15% hull, -10% maximum combat speed. Hold the Line replaces Burn Drive: an 8-second defensive system with a 30-second cooldown. A hit within the previous 2 seconds enables 20% shield/armour/hull damage resistance and 20% lower weapon firing flux while the system is running.
- Predictive Combat Matrix: +10% ballistic/energy range, +20% projectile speed, -20% maximum recoil and recoil per shot, +10% ballistic/energy firing flux. Calculated Annihilation replaces Fortress Shield: +20% energy weapon damage against the enemy selected at activation for 8 seconds, 30-second cooldown. The lock stays on that enemy; other targets receive no bonus.
- Fortune Favours the Bold: +10% speed, +20% acceleration/deceleration/turn rate/turn acceleration, -15% armour. Keeps native Plasma Burn. Grand Entrance grants +15% maximum speed and weapon damage for 5 seconds after Plasma Burn ends; refreshing does not stack.

These numerical values and captain signature names are implementation choices for the approved qualitative concepts; adjust after playtesting. New hullmods use existing packaged emblems to avoid missing icons.

## Recruitment and testing
The three new commissions are available from the guaranteed hero recruitment debug terminal in player-owned bars (debugPlayerBars=true). They remain unsigned-off for ordinary random bar offers, matching the supplied build's playtest/sign-off workflow. The existing signed-off missions retain their previous status.

Thorne: fight beside his Dominator against an Onslaught, two cruisers and destroyers. Or surrender him for 75000 credits, permanently closing recruitment. Vey: fight alongside his Paragon at 50% hull and 45% CR against an automated capital command vessel and escorts. Disabling/destroying the command ship completes the objective; surviving drones disperse. Marr: escort to a buyer, fight the mercenary ambush beside her Odyssey, then destroy the archive or sell it for 50000 credits at port. Both archive decisions allow recruitment.

Successful commissions retain their intel and can be collected at port when an officer slot is free. Recruiting awards the named ship unless it is already in the player's fleet or storage. Existing duplicate-retirement and Ship of Legend recovery rules apply. The new ships participate in the existing very rare Independent/pirate fleet replacement and persistent derelict systems.

Three new asymmetrical standalone combat tests have mission source, compiled classes, descriptions and JPEG icons. The Pale Equation standalone test starts damaged and requires defeating the full enemy fleet; campaign recruitment only requires the command ship. Standalone tests do not change a campaign save.

## Installation
Replace the installed HeroHulls folder with the folder in this archive. Keep the same mod id; do not install two copies. Back up your save before testing. Existing saves are supported by the existing on-load registration and stable original hero indexes.

## Validation
Compiled against the available public Starsector API, checked data and asset links, mission completeness, native sprite alpha masks and original-asset preservation, and exercised new combat modifiers with API test doubles. Full Starsector 0.98a runtime and mission balance still require in-game testing.
