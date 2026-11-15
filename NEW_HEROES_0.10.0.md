# Hero Hulls 0.10.0 — Five new heroes

Author: Kete. Target: Starsector 0.98.5a-RC4.

Replace the existing HeroHulls folder, restart Starsector and load your save. Existing captain indexes and saved commissions are preserved. New heroes are available in existing campaigns; a new game is not required by this implementation. The five new recruitment commissions are in the normal bar pool but remain marked as awaiting in-game playtesting. Their standalone combat missions do not complete campaign commissions.

## New commissions

| Captain / ship | Mission | Playable objectives | Difficulty |
|---|---|---|---|
| Dr. Ivo Reznik / The Last Witness (Harbinger) | The Things We Forgot | Recover the mnemonic log; defeat automated custodians; publish or seal the victims' identities; debrief in any bar. | Moderate |
| Zora Flint / Widowmaker (Eradicator) | A Debt Written in Blood | Fight beside Widowmaker against a cruiser and escorts; return to free the bonded crew; debrief. | Hard |
| Balthazar Pike / The Carrion King (Venture) | The Graveyard That Moves | Fight the salvage claimants or pay 45000 credits; deliver 30 supplies and 10 heavy machinery to rescue survivors; debrief. | Moderate |
| Commander Tamsin Dacre / The Quietus (Shrike) | Dead Air | Silence three marked relays; defeat the pursuit squadron; erase the tracking archive; debrief. | Moderate |
| Sister Ysabet / Saint of Ashes (Vanguard) | The Heretic's Mercy | Defeat the prison convoy; return with 20 fuel for evacuation shuttles; debrief. | Easy |

All five reward the named captain and their ship, subject to free officer space and the existing single-ship ownership check. They have no deadlines. A retreat does not satisfy a combat objective. Completed contacts use the persistent return-bar event, independent of the normal offer roll. New-offer frequency remains 1 in 8 eligible bars by default, configurable through LunaLib. Difficulty appears before acceptance in the existing green / amber / red scheme.

## Ships and captains

The approved portraits and paintjobs are included. Sprite dimensions and alpha masks match the supplied vanilla sprites exactly. Hull skins inherit original mounts, systems and hull statistics. Loadouts are copied from valid fitted stock variants in the installed game on application load; no speculative weapon identifiers or mount names are loaded from the new variant files. Each selected source loadout is logged. The new named ships remain eligible for the existing rare Independent/pirate fleet replacement and persistent derelict systems. Ship of Legend guarantees recovery when the post-battle recovery screen is available.

Each captain starts at level 6 with six ordinary skills (first three elite), has a visible personal signature skill, retains the existing personal level-10 progression, and has chatter for deployment, kills, major kills, damage, critical hull, overload, allied losses and victory. Their signature skills follow the officer when reassigned; ship-specific hullmods stay with the hull.

The mechanics use practical versions of the concepts: Widowmaker enhances its existing ballistic battery instead of adding a new spinal mount. Carrion Harvest provides a bounded near-wreck workshop repair reserve and faster regenerating non-missile ammunition; it does not add new autonomous repair drones or generate missiles. Quietus uses non-stacking targeted interference and campaign sensor concealment. Saint of Ashes applies a shield-blocked, non-stacking timed burn and low-hull resistance. The Harbinger gains a temporary dissipation benefit from new nearby enemy ship deaths.

### The Last Witness — Dr. Ivo Reznik

Echo Protocol: Each newly destroyed enemy ship within 1200 units grants 15 percent additional flux dissipation for 8 seconds. Refreshes without stacking. Fighters and pre-existing wrecks do not trigger it.

Burden of Memory: Phase-cloak upkeep decreases by 10 percent and weapon repair time decreases by 20 percent.

### Widowmaker — Zora Flint

Executioner's Verdict: Keeping the same living selected enemy within 1200 units builds up to 15 percent extra ballistic damage against that ship over 4 seconds. Retargeting or losing range resets the bonus. While tracking, ballistic recoil increases by 15 percent. Uses existing weapon mounts.

Dead Certain: Ballistic projectile speed increases by 15 percent and ballistic firing flux decreases by 5 percent.

### The Carrion King — Balthazar Pike

Carrion Harvest: While within 900 units of a destroyed non-fighter ship and not hit for 5 seconds, restore 0.2 percent of maximum hull per second, up to 10 percent per battle. Non-missile weapons that regenerate ammunition recover it 15 percent faster. Does not create missiles or repair armour.

Make Do: Routine supply maintenance decreases by 15 percent and disabled weapons and engines repair 15 percent faster.

### The Quietus — Commander Tamsin Dacre

Ghost Signal / Silent Running: Energy weapons deal 20 percent more EMP damage. A living selected enemy within 800 units has flux dissipation reduced by 10 percent while this ship is unphased and not overloaded. Does not stack with another Quietus. Campaign sensor profile decreases by 20 percent.

Signal Discipline: EMP damage increases by 15 percent and ship-system cooldown decreases by 10 percent.

### Saint of Ashes — Sister Ysabet

Purifying Flame / Martyr's Resolve: Weapon hits against an enemy ship's exposed hull or armour apply a 3-second burn dealing 15 high-explosive damage per second. Refreshes without stacking; shields prevent application. Below 35 percent hull, armour and hull damage taken decrease by 15 percent. No healing.

Mercy in Fire: High-explosive weapon damage increases by 10 percent. Below 35 percent hull, armour and hull damage taken decrease by 10 percent.

## Validation and remaining playtest

Production sources and standalone missions compiled with the available Starsector API dependencies. The compiled API is 0.98a-RC7; full 0.98.5a-RC4 game runtime is not present here. Tests exercise the real compiled mission-stage logic with API proxies, including defeated-fleet callbacks, retreats, insufficient resources, one-time payments, relay progression and actual port-debrief menus. Combat checks cover capped repairs, Echo expiry, tracking reset, non-stacking interference and shield-blocked burn expiry. Stock-loadout copying is tested for slot fidelity and repeat initialization. These are not an in-game engine or visual test.

Please playtest each recruitment flow, the initial menu/difficulty text, new hullmod tooltips, combat balance and weapon/muzzle alignment in 0.98.5a-RC4. The hull definitions retain exact vanilla mount positions, but final rendered art alignment needs in-game inspection. No playtest flags have been promoted by this update.
