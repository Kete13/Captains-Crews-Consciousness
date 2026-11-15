Version 0.11.0 adds four shared group commissions, twelve ships/captains, multi-speaker scenes, group support and delayed call-and-response combat chatter. Kade and Holt keep one shared campaign mission and one joint combat test. See NEW_GROUPS_0.11.0.md and documentation/Current_Roster_0.11.0.json.

Version 0.10.2 fixes startup failure from incompatible copied loadouts and retains the 0.10.1 glow fix. See HOTFIX_0.10.2.md.

Version 0.10.1 fixes missing Last Witness glow textures. See HOTFIX_0.10.1.md.

Version 0.10.0 adds The Last Witness, Widowmaker, The Carrion King, The Quietus and Saint of Ashes: five captains, ships, recruitment commissions and asymmetrical combat tests. See NEW_HEROES_0.10.0.md and documentation/Current_Roster_0.10.0.json for the current 29-captain roster. Earlier version notes below are historical.

Version 0.9.6 adds coloured estimated difficulty to mission introductions before acceptance. See DIFFICULTY_0.9.6.md.

Version 0.9.5: LunaLib setting "Offer 1 hero mission per X bars", default 8. New offers use a single explicit chance; completed-mission contacts remain guaranteed. See FREQUENCY_0.9.5.md.

Version 0.9.4 makes completed-mission follow-up contacts persistently available in ordinary bars, including for already completed commissions in existing saves. See BAR_RETURN_FIX_0.9.4.md.

Version 0.9.2 corrects Pulse Laser weapon IDs in Needle and Saint Elmo, and includes the 0.9.1 system AI hotfix. See HOTFIX_0.9.2.md.

Version 0.9.1 fixes missing required aiType in all eight custom-AI system definitions. See HOTFIX_0.9.1.md.

Version 0.9.0: adds Paper Tiger, Needle and Wretched, completing the detailed written catalogue. See NEW_HEROES_0.9.0.md for installation, abilities, escort behaviour and testing status.

Version 0.8.0: fixes the system/description types using the user-supplied working files and adds six heroes. See NEW_HEROES_0.8.0.md for installation, abilities, recruitment and test status.

Update 0.7.0: adds Iron Testament, Pale Equation and Gilded Lie. See NEW_HEROES_0.7.0.md for additions, numerical balance, recruitment choices and test instructions.

LEGENDS OF THE SECTOR - HERO HULLS 0.4.1
First test build for Starsector 0.98a-RC8. No other mods required.

INSTALL
Extract the HeroHulls folder into Starsector/mods, then enable
Legends of the Sector - Hero Hulls in the launcher.
The mod registers its campaign script when a campaign is loaded, including
existing campaigns. No new game is required by its implementation.

INCLUDED
The Unbroken (Onslaught) - Scars of Defiance
Widow's Wake (Omen) - Predatory Discharge
Red Ledger (Hammerhead) - Unsettled Accounts
Lamplighter (Heron) - Guiding Light
Far Horizon (Apogee) - Beyond the Charts
Crown of Tides (Conquest) - Ebb and Flow
Afterimage (Medusa) - Phase Echo
Bloodhound (Wolf) - Run to Ground + Hunting Pair
Headsman (Sunder) - Sentence Passed + Hunting Pair
Dead Reckoning (Doom) - Silent Running
The Ark (Astral) - Sanctuary Hangars
King's Ransom (Atlas) - Royal Charter

Each retains its vanilla base hull layout, ship system (except Widow's Wake's
upgraded EMP payload), OP budget, deployment cost and ordinary stats.
Approved reskins and emblems have been prepared as transparent game assets.
Hullmods are built into their named ships and cannot be installed elsewhere.
Full ship histories appear in the in-game descriptions and in
 documentation/Ship_Descriptions.md.

RARE CAMPAIGN ENCOUNTERS
A 1% roll per eligible Independent or pirate fleet; at most one hero per fleet.
Eligibility requires the matching original vanilla hull or its ordinary degraded
skin. No capital ship is added to a smaller fleet. Other modded special refits
are excluded. The existing fit is preserved. Named legendary captains use the new portraits;
legendary captains now use their approved fixed starting builds.
Player-owned captains are never overwritten.
SHIP OF LEGEND
All twelve hero hulls also have the zero-OP built-in hullmod Ship of Legend.
It sets the engine's always_recoverable variant flag, guaranteeing ordinary
post-battle recoverability for enemy and player-owned heroes, disabled or
otherwise destroyed, whenever the battle permits ship recovery. It does not
make the ship invulnerable or provide recovery after total defeat/no recovery
screen, nor does it suppress damage, D-mods, deliberate scrapping or story-wide
no-recovery rules. Recovery remains a player choice, subject to fleet capacity.
Existing hero variants in fleets, wrecks and storage are updated by the campaign
census and hullmod lifecycle hooks. Damaged hero identities are supported.
The hullmod uses the game's Reinforced Bulkheads icon; it does not add that
hullmod's hull-HP bonus.

ONE ACTIVE COPY, REPEAT OPPORTUNITIES
Each hero can have one active spawned copy at a time, across fleets, wrecks,
ship markets and storage. Before spawning, the script checks the whole sector.
If an NPC fleet disappears without the player acquiring the hero, that ship
returns to the eligible pool for future rare fleets or derelict discoveries.
Appearance alone no longer permanently removes it from the pool.
Once the player acquires a hero, further spawning of that hero stops permanently,
even if it is later sold, stored, lost or destroyed. Acquisitions are recorded
by recovery and market-transaction listeners as well as player-fleet checks.

PERSISTENT DERELICTS
Unclaimed heroes absent from the sector also have a 0.2% daily chance each to
appear as a derelict; at most one new wreck is added per day. This is a separate
rare route, not a guarantee of a nearby discovery. Wrecks use accessible star
systems outside populated core/hidden/special systems and the current system.
A wreck can be left and revisited later: it has no normal expiry timer. Existing
vanilla battle wrecks containing hero ships are also made persistent when found
by the census. Normal recovery mechanics, hull condition and D-mods still apply.
Scrapping an unclaimed wreck removes that active copy, making another opportunity
possible later; simply leaving it intact preserves the original wreck.
Fleets and wrecks share the same active-copy and acquisition checks.
The mod does not add heroes to faction doctrine, blueprints or shop stock.
Fleet appearance and derelict daily chances are configurable in
 data/config/hero_hulls.json. Saving/reloading does not reroll a fleet or the
same day's derelict trial, and large time skips do not cause spawn bursts.

UPDATING FROM EARLIER 0.1.x BUILDS
Replace the existing HeroHulls folder; keep only one installed copy enabled.
Load your existing campaign. Existing hero fleet/wreck copies are detected;
heroes currently in your fleet or storage are marked as acquired. The old
once-issued ledger no longer prevents missed ships appearing again. Previously
checked fleets are not rerolled. If a hero was acquired and completely lost
before this update, 0.1.0 did not record that history, so it cannot be inferred.

QUICK TEST
Open Missions from the main menu and select any of the nine 'Hero Hull:' missions.
Each fields its hero in a distinct asymmetrical encounter, sometimes with support,
with refit available beforehand.
These are test encounters, not balanced story missions.
A tenth mission, 'Hero Hulls: The Broken Chain', fields Bloodhound and Headsman
together to demonstrate their 1200-unit Hunting Pair bonus.
The new ships are individually eligible under the existing rare-fleet/derelict
rules; the campaign does not force the two hunters to appear together.


HULLMOD NOTES
Phase Echo: +20% energy damage and energy weapon flux cost for 3 seconds after a
completed Phase Skimmer cycle. Another jump refreshes the duration without stacking.
Run to Ground: Bloodhound's energy hits deal +20% damage to shields only.
Sentence Passed: Headsman's energy hits deal +15% damage to armour/hull only.
Hunting Pair: both hunters gain +10% flux dissipation while operational, allied
and within 1200 units. Bonuses end on separation or loss of a partner; each
ship's individual damage bonus works on its own. Damage bonuses cover energy
beams and projectiles, not ballistic weapons or missile mounts.
Ebb and Flow is the approved permanent handling bonus: +25% turn rate and turn
acceleration, +20% acceleration/deceleration; no maximum-speed increase or timers.
Guiding Light applies to this carrier's own fighters returning for recovery,
within 1000 units. An attached fighter listener removes it if the carrier dies.
Red Ledger applies only to ballistic hits against the selected enemy. Full
strength now takes 3 seconds. Each enemy has its own solution, which fades from
full strength to zero over 8 seconds while unselected or out of range. Selecting
that enemy again resumes from the remaining progress; charge cannot transfer
to another enemy.
Widow's Wake uses an otherwise vanilla EMP Emitter with 625 instead of 500 EMP.
Weapon EMP receives a separate 25% EMP-only supplement so normal damage and
repeated beam payloads are not multiplied. This needs an engine-level playtest.

VALIDATION / LIMITATIONS
Java compilation passed and 97 behavioural API-proxy checks passed. All nine
stock test fits match vanilla OP budgets (including Heavy Ballistics Integration)
and their slot/weapon references and sprite canvas sizes were verified.
The available compilation API jar is older than the target game; used methods
were cross-checked against current API source. This is NOT an in-game validation.
Startup on 0.98a-RC8, derelict creation/recovery in the actual engine,
weapon/engine visual alignment, EMP processing and combat balance still need
checking in Starsector. See documentation/Validation.txt.
If a load error occurs, the relevant starsector.log excerpt will identify it.

SOURCE
Java source is under src. The runtime jar contains no API stubs, game libraries,
compiler dependencies or test harness classes. Rebuild with a JDK and the jars
from the target installation's starsector-core directory. See documentation/BUILDING.txt.
Removing a content mod after its ships have entered a save is unsupported.

0.2.3 VISUAL / MISSION UPDATE
All ten missions use unequal hull compositions rather than mirror duels.
Descriptions and force lists are in documentation/Mission_Scenarios.json.
Hullmod icons are bundled 8-bit RGBA PNGs; mission thumbnails are opaque
256x256 RGB JPEGs. Lamplighter and Far Horizon icons were re-extracted in colour.
Ship of Legend now has a bundled local shield emblem.
Crown of Tides' enclosed central void uses the vanilla Conquest's transparent
opening. No hull artwork outside that opening was modified by this fix.

0.3.0 UPDATE - AUTHOR: Kete
Adds three hero ships, twelve captain portraits and three asymmetric missions.
All twelve retain the existing rare encounter, persistent derelict, unique-copy
and always-recoverable rules. Legendary captains appear aboard NPC heroes and
in test missions; derelicts remain uncrewed. Recruitment encounters added in 0.4.0; see documentation/Recruitment_Guide.md.
Replace the previous HeroHulls folder with this one; do not install both.
Existing player-owned captains and recovered ships remain untouched.
Full in-game runtime testing remains necessary; see Validation_0.3.0.txt.

0.3.1: Added required mission_text.txt briefings to all three new missions.
Every registered mission was audited directly inside the finished ZIP.

0.3.2: Packaged Doom phase-glow companion textures under the Dead Reckoning
sprite name. Audited native glow companions for all twelve base hulls.

0.3.3: Mission-specific captain assignment bypasses the campaign player guard;
mission commanders receive the matching identity and portraits are explicitly
preloaded. Campaign player-owned captains are still protected.

0.4.0 RECRUITMENT TEST BUILD
Start with an Independent or pirate bar, speak to a legendary NPC fleet,
recover a hero ship's logs, or discover a survivor transponder. Follow the
new contact in Intel > Missions. Complete the commission, return to an
Independent/pirate port and accept recruitment. No deadlines or expiring offers.
Recruitment rewards the captain and their legendary ship (0.4.2); if you already own the hull, only the captain joins.
All start at level 6 with six skills (three elite), fixed personality and one
signature. Normal officer XP/levelling continues towards level 10; higher
global caps from other mods are respected. Signatures use a zero-OP hullmod
that follows the captain and consumes no skill picks.
This is a first, short-objective implementation, not a fully staged narrative
campaign. Refugees/convoy survivors use a mission manifest rather than separate
AI-controlled civilian escort fleets. The combat jobs spawn real hostile ships.
Existing campaigns are supported by the load-time registration. Back up the
save before testing this substantial campaign feature update.
Full 0.98a-RC8 runtime remains untested in this environment.

0.4.1 DEBUG PLAYER BARS
Visit any player-owned colony's bar and select
  Hero recruitment terminal [debug]
Choose any of the twelve captains to accept or review a job. The terminal is
persistent and bypasses random bar-event selection, including already visited
bars. Player-owned ports can complete the return/debrief stage in debug mode.
It does not bypass job requirements, officer capacity or one-time recruitment.
To disable, set debugPlayerBars to false in data/config/hero_hulls.json, then
restart the game. Normal Independent/pirate encounters remain enabled.
