# notable recruitment — 0.4.0

Author: Kete. First recruitment test build for Starsector 0.98a-RC8.

## Finding a captain

- Independent and pirate bars can offer a private comm-terminal contact.
- notable NPC fleets offer an additional conversation option without removing normal fleet interaction/combat.
- Defeating a notable ship can reveal its survivor transponder and contact. Completing that captain's outstanding obligation is still required.
- Rare emergency transponders can reveal captains absent from NPC fleets.
- Recovering a notable hull unlocks its captain contact through the recovered logs.

All discovered contacts persist in Intel > Missions, including a map marker and a contact button. Declining, leaving or lacking an officer slot does not consume an offer. There are no deadlines.

## Completing a commission

Accept the job to generate a reachable rendezvous. Visit it and select the recovery, supply, settlement or combat option. Combat requires defeating all marked ships; a retreat does not finish the task. After recovering the survivors or property, travel to an Independent or pirate port and contact the captain through the bar or intel. Remote contact alone does not count as safe passage.

| Captain | Job | Current objective |
|---|---|---|
| Irena Voss | The Last Transport | Extreme. Fight beside her damaged Unbroken against a blockade fleet so the convoy can escape, then speak with her at port. |
| Sable Okonkwo | A Voice in the Static | Find her hidden signal at fixed coordinates and break the anti-electronic-warfare smuggler blockade. |
| Mateo Rook | Outstanding Balance | Choose: intercept the corporate courier and recover the evidence, or take the corporation's payment (closes the contact for 90 days). |
| Hana Imani | The Empty Flight Deck | High difficulty. Intercept a prison transport escorted by a cruiser and fighter-heavy carriers, recover her pilots, and bring them to her at port. |
| Lin Qadir | Beyond the Last Beacon | Moderate-high. Travel to a remote system, find the Far Horizon and destroy the automated defence fleet (drones and a cruiser-sized guardian). |
| Lucien Valcourt | The Last Claimant | Very high. Fight beside Valcourt in the Crown of Tides against a noble fleet led by a capital ship. |
| Nyx Serrano | The Ghost Protocol | Fly to an abandoned test facility, take the encrypted data core, defeat the security fleet it triggers, then hand the core to Nyx at port. |
| Esme Kade and Darius Holt | Broken Chain | High. Fight beside Bloodhound and Headsman against a fortified pirate fleet led by a cruiser. Both join together; two free officer slots are needed. |
| Darius Holt | The Broken Chain | Shares Esme's bounty; can recruit either partner first. |
| Sevrin Vale | The Ship That Wasn't There | Very high. Travel to a remote test-range system and destroy a rogue phase squadron (a Doom-class cruiser with phase frigates and destroyers). |
| Amara Sayegh | A Thousand Souls | Extreme. Fight beside The Ark (her wings depleted) against a major blockade fleet led by a capital ship with cruiser escorts. The refugees are evacuated through dialogue. |
| Basilio Quill | The Price of Freedom | Low-moderate. Obtain the shipping records from a corrupt customs official by paying a 60000-credit bribe or defeating a small security fleet, then bring them to Quill at port. |

## Officer progression and signatures

Recruitment adds the canonical person to the ordinary officer roster. All start at level 6 with six skills, the first three elite. They earn XP normally and can advance towards level 10. Per-officer modifiers allow up to seven elite skills and respect higher global caps. The starting build is initialized once; reloads do not reset earned levels, XP or extra skills.

Each captain's signature is a captain skill (see data/characters/skills), given only to that captain and applied to the ship they command. They do not use up skill picks. Basilio's benefit covers routine maintenance only, not repairs or deployment recovery. Amara's fighter benefit includes replacement fighters.

Recruiting a captain (0.4.2+) rewards both the officer and their notable ship: the hull joins your fleet with the captain aboard. If you already own the hull (fleet or storage) no second copy is issued. Any NPC fleet copy or wreck of the ship is removed so only one active copy exists. Recruiting a captain also removes that officer from NPC ship assignments. Dismissing a recruited captain does not generate a duplicate replacement.

## First-build scope

Jobs use brief conversations and concrete objectives, real combat fleets, resource payments and port returns. Passenger and convoy stages use mission manifests rather than separate civilian AI escort fleets. Peaceful routes are settlements rather than extended negotiation trees. Defeat and random-rescue contacts feed into the captain's main outstanding obligation; bespoke alternative quest chains remain future work.

The campaign registration supports existing saves. A full game runtime is unavailable here: test bar integration, dialogue transitions, quest fleets, officer XP and save/reload in a backed-up campaign.

## Debug access (0.12.0)

Debug mode is off by default. Enable it in LunaLib: **Notable Captains > Debug > Enable debug mode**. Close and reopen the bar. Ordinary non-hidden markets of any faction then show **Hero debug console**. Disable the same setting to remove the console without disturbing normal offers or return contacts. Without LunaLib, the fallback is `debugMode` in `data/config/hero_hulls.json`; the old `debugPlayerBars` field is ignored.

The console retains mission access and adds **Instant recruitment** for any captain. **Recruit all seven conversation-test captains** adds Mateo Rook, Octavian Rehn, Roland Harker, Branka Drazic, Gideon Shaw, Selene Arct and ECHO-7. This explicitly skips their commissions and officer limit. Unique ships are granted only if not already owned; temporary mission ships and objectives are cleaned up. Unrecruited group partners keep their shared return contact. This is a test shortcut, not a replay/reset tool, and does not undo recruitment after debug mode is disabled.

**Captain conversations: testing tools** can unlock the next scene of each arc. Recruit its full cast and finish previous scenes first. The shortcut skips only the shared-combat requirement; it never clears transcripts or repeats completed scenes.

See `Conversation_Guide.md` for the new story sequences. Older sections below document earlier releases; current bar frequency remains 1 in 8 by default and all implemented jobs are eligible independently of playtest signoff.

## Bar offers (0.4.6)

Bars of any faction can carry a hero job offer: a base 1 in 6 chance per bar (`barMissionChance`), rolled once per bar per month. The offered job is weighted by 1 / difficulty (see `CaptainRoster.DIFFICULTY`). Only jobs listed in `CaptainRoster.SIGNED_OFF` are offered; the debug terminal tags them "[signed off]". Currently signed off: Nyx Serrano.

## Starting levels (0.13.0)

Easy: level 3, zero elite skills. Moderate: level 4, one elite. Hard: level 5, two elites. Very hard: level 6, three elites. Extreme: level 7, four elites. The number of ordinary starting skills matches the starting level; captain signature skills are additional. Shared commission members use the same mission difficulty. Normal experience progression and the existing level-ten cap remain.

Untouched captains from the old fixed level-six builds are rebuilt once to this scale, including their starting XP. Captains who have already earned XP above the old baseline, have unspent skill points, or have advanced to another level retain their build and progression. Internal IDs are unchanged for save compatibility.
