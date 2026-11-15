# Hero Hulls 0.8.0 — Kete

Adds six approved ships and captains to 0.7.0: Mara Venn / Penitent (Retribution), Elias Corven / Hollow Crown (Executor), Dr. Nadiya Sol / Carrion Saint (Legion), Juno Rask / Last Laugh (Afflictor), Elias Finch / Saint Elmo (Tempest), and Petra Korr / Undertow (Manticore). Includes the approved enhanced navy/gold Hollow Crown design and all six black-background portraits.

## Fixes supplied by the user
Both existing custom system definitions now use `STAT_MOD`, exactly as in the supplied working files. All eight stat-script systems use that type. The user-supplied description rows are preserved; all system descriptions use `SHIP_SYSTEM`. The prior values `STATS` and `SYSTEM` were incorrect. Validation now checks all description types against the public API's actual Description.Type enum and checks every stat-system type against the supplied working definitions.

## Assets and progression
Native sprite dimensions, alpha masks and mounting/nozzle anchor pixels are retained. Afflictor phase glow companions are included. Portraits are 256x256. Every ship carries Ship of Legend and participates in the existing very rare Independent/pirate encounters and persistent derelict pools. All six captains start at level 6, with six ordinary skills (the first three elite) and a visible signature skill combining their two special abilities. The existing personal level-10 experience progression is retained. Existing hero indexes and signed-off quest status remain stable.

## Recruitment
All six commissions are available from the guaranteed hero terminal in player-owned bars with debugPlayerBars enabled. They remain unsigned-off for ordinary random bar offers until playtested, following the supplied mod's existing workflow. No deadlines.

| Captain | Commission | Completion and choices |
|---|---|---|
| Mara Venn | The Weight of Sin | Fight alongside Penitent at 50% CR against a Pather fleet. A vanilla Prometheus Mk.II is the modified assault capital; no extra mod dependency or IED detonation mechanic. |
| Elias Corven | A Kingdom for a Ship | Fight beside Hollow Crown against a capital-led prison convoy. Victory recovers his family as mission passengers; return to port. |
| Dr. Nadiya Sol | The Dead Have Their Uses | Fight beside Carrion Saint at 60% hull against false repossession claimants. At port choose recruitment or a one-time 100000-credit payment. Taking cash permanently closes recruitment. |
| Juno Rask | A Matter of Timing | Break the executive's guards, then return to the marked relay to capture the executive alive. Their shuttle remains docked rather than becoming a combat target. Return to port. |
| Elias Finch | The Perfect Storm | Recover the capacitor at the station, then pay 40000 credits or fight the corporate recovery squadron. Return to port. |
| Petra Korr | The Guns of Orpheus | Defeat the pirate screen, then return to the relay and authorise the scripted fortress bombardment. Return to port. |

The named ship is granted on recruitment unless already in the player's fleet or storage. Officer-slot requirements still apply. Extra copies elsewhere are retired under the existing uniqueness logic.

## Combat implementation and balance choices
- Venn: 25% less low-CR weapon malfunction chance. Once per battle below 30% hull, 25% shield/armour/hull damage reduction for 12 seconds. Burden of Atonement scales to 20% less armour damage at zero hull and up to 15% extra weapon damage below half hull. The 25% supply penalty uses the native recovery-supply stat, covering repair and deployment recovery. Final Absolution is a forward acceleration/speed burst with 30% damage resistance, 2000 activation flux, 8-second duration and 35-second cooldown; it grants 20% ballistic rate of fire for 8 seconds afterwards.
- Corven: 10% less CR degradation; nearby allied cruisers/destroyers get 10% less armour damage. Royal Prerogative grants 15% ballistic/energy range, 10% dissipation and 10% less acceleration/turning; nearby noncapital warships get 5% ballistic/energy range. Sovereign Command grants nearby allied warships 15% firing-flux efficiency and 10% shield/armour/hull resistance for 12 seconds; cooldown 40. Auras use 1200 range, do not stack with duplicate sources, and clear after separation or source loss.
- Sol: 10% extra generated supplies/heavy machinery when deployed; 15% faster fighter replacement and 10% less deployment CR loss. Reclamation Architecture adds 20% faster replacement, 15% less replacement-reserve depletion, 10% less armour, and 25% extra generated supplies/heavy machinery if Carrion Saint deployed. The salvage bonuses add to 35% when both participated and do not create rare items or recovered ships. Emergency Fabrication restores 25 percentage points of depleted replacement reserves, capped at normal reserves, plus 50% faster replacement for 10 seconds; cooldown 60. It does not spawn extra wings. There is no separate native consumable fighter-spawn cost: the proposed replacement-cost discount is implemented as reserve depletion reduction.
- Rask: first weapon hit after leaving phase gets 15% extra damage, with a 10-second cooldown; incoming damage is reduced by 20% for 3 seconds after phase exit. Ghost in the Machine reduces phase activation flux by 20%, increases phased movement speed by 15%, and reduces armour by 15%. Killing Window locks the selected enemy within 1200 range at activation and makes it take 20% extra damage from all sources for 5 seconds; cooldown 30. Duplicate windows do not stack. Native phase cloak is retained.
- Finch: 20% extra EMP. Energy hits on overloaded enemies add 2 percentage points of weapon/engine malfunction chance for up to 3 seconds while overload persists. Capacitor Overcharge adds 10% energy damage and 30% EMP, losing 15% capacity. Arc Cascade strikes the nearest valid enemy within 700 range for 600 EMP, then up to two more within 400 of the previous target; no hull damage, cooldown 15, activation flux 300. EMP bonuses apply to its payload as well.
- Korr: 10% less ballistic firing flux and 10% more weapon damage against exposed armour, with no shield/bare-hull bonus. Siege Calibration adds 15% ballistic range and 20% projectile speed, losing 10% speed. Anchored Barrage gives 25% ballistic rate of fire and 30% lower recoil for 8 seconds at half maximum speed; cooldown 25.

New systems have explicit AI activation logic. Existing packaged emblems are reused for hullmods and native icons for signatures. Each captain has chatter for deployment, kills, heavy kills, damage, low hull, overload, allied losses and victory.

## Installation and tests
Replace the existing HeroHulls folder with the folder in the archive. Keep a backup save. Do not install this alongside another copy of the same mod.

All 22 registered standalone missions have descriptor, text, icon, source and compiled class. The six new missions are asymmetrical combat tests; they do not award campaign progress. Penitent begins at 50% CR, Carrion Saint at 60% hull.

Validation: production source compiled against the available public API. 105 assertions exercised combat modifiers, cleanup, reserve restoration, auras, stable roster indexes and the real description-type enum. Asset/data audit checks native alpha and dimensions, compatible weapon slots, phase companions, class links, packaged icons, user corrections and original assets. Full 0.98a runtime loading, campaign flow and numerical balance still need in-game testing.
