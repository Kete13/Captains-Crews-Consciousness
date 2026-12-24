# Recent changes

Checked **24 December 2026** against [CCC 0.84.0](https://github.com/Kete13/Captains-Crews-Consciousness/releases/tag/0.84.0), source [5e04a7b](https://github.com/Kete13/Captains-Crews-Consciousness/commit/5e04a7bb339bd2caf2560c8f04e40c7ff02f8176). Starsector compatibility remains **0.98.5a-RC8**.

## New in this wiki refresh

- **[Ship-class attunement](AI-Attunement):** each personality prefers frigate, destroyer, cruiser, capital, carrier or phase. Finish three subroutines, then serve on the matching class for the configured 30–60 days to earn its permanent class bonus. This replaces earlier single/dual favourite-hull designs, preserving the greater old progress counter.
- **[Attunement artwork](AI-Attunement#attunement-artwork):** 48 circuitry-and-cabling textures across six themes and eight Remnant hulls. Other matching hulls still get the class bonus; manual paint takes priority.
- **[AI core window](AI-Personalities#ai-core-window-on-fleet-and-refit):** fit and swap cargo cores, choose a compatible free personality, or detach/remove them directly from Fleet and Refit. Cards show cargo, assignment, temperament, quirks and favourite class.
- **Personality first:** a new blank core's subroutine service begins only after its personality offer has been shown or a personality has taken command. Declining a shown offer does not block subroutines forever.
- **[Combat chatter and voices](Combat-Voices):** optional player-side recordings, AI temperament/quirk line sets, portrait voice looks, tier-based pitch, and last words on actual destruction. Status voice reports have their own priority layer; missing recordings remain text-only.
- **[Upgrade donors](Ship-Upgrades#choosing-a-donor):** faction, pirate and recognised modded hull-family versions can qualify. Hero hulls remain excluded.
- **Ship artwork:** Afterimage, Carrion II and Jackdaw II use approved new sprites with reviewed mounts/engines, collision geometry and lighting.
- **Ilyra Sable:** explicitly female, with existing saved copies corrected on load.
- **Personality gallery:** still base-game cores only; each entry now also gives favourite class and voice look.

## Earlier additions included in 0.84.0

- **AI personalities:** the full configured roster now has 488 portraits across 18 effective pools, with at least five in every temperament per pool. This wiki continues to show only base-game core personalities: **50 Gamma, 76 Beta, 50 Alpha and 30 Omega** (206 total). Artwork and temperament assignments are refreshed; moved art retains its stable filename and saved identity. [Updated personality gallery](AI-Personality-Gallery).
- **Remnant liveries:** five finishes on eight hulls, plus matching Flare/Lux fighters. Gamma uses graphite/orange, Beta navy/silver (with violet available manually), Alpha brass/crimson and Omega ivory/gold. Active and reserve personalities qualify; bare cores and sightings do not. Manual paint takes priority. [Unlock rules and 50-image gallery](AI-Liveries).
- **Fleet bases:** abandoned stations with accessible storage are eligible, including derelict terraforming platforms.
- **Traders:** stocking starts below 50% of a target by default; profitable runs can interrupt repeated stocking. Fuel runs account for tank size and return-trip consumption. Tank-limited fleets can shop for more fuel capacity. [Fleet Command](Fleet-Command#trader-stocking-and-fuel-capacity).
- **Captain recruitment:** newly granted ships bring their minimum crew. Rescue freighters were removed from the relevant hostile mission fleets.
- **Groups:** the newer groups hint at associates by role rather than revealing names. Forming a group unlocks both its team set and all members’ individual starting/upgrade paintjobs. The new groups’ upgrade-hull captain lookup crash is fixed.
- **Combat chatter:** each of the 63 captain identities has 27 takes across the original combat events, plus two last-word lines, with immediate-repeat avoidance and priority for critical-hull warnings.
- **Unbroken Vigil:** Ilyra’s entry uses Convergence’s current blackened-metal, emerald and ivory in-game sprite.

## Captain content included in 0.84.0

- **The Quiet Hours:** Anouk Bisset, Oswald Nkrumah and Leonie Sokolov, with six custom ship stages.
- **The Unclaimed:** Bridget Penrose, Felix Dumas, Dr Priya Deshmukh and Oksana Belov, with nine custom ship stages.
- **The Last Word:** Beatrice Havelock, Rafael Montoya and Edith Farrow, with eight custom ship stages.
- Each of these ten captains has an individual commission, signature and hull ability. Group conversations and cosmetic team paintjobs are shared systems; upgrades remain independent. [Captain grids](Notable-Captains#the-quiet-hours) · [Livery gallery](Group-Liveries).
- **Ilyra Sable:** optional Convergence-linked captain with Still Occupied. CCC supplies her officer/signature, while the companion integration supplies recruitment; she is not a bar offer or an extra hull grant from CCC.
- **The Ninth Throne:** Valeria and Aurelian's joint progression, including Jill and Jack's first-mate roles and later independent commands. [Captain story](Notable-Captains#the-ninth-throne) · [First mates](Named-Command-Crew#the-ninth-throne-first-mates).

## Recruitment and the Intel interface

The four Command Crew tabs are now **Fleet & crew**, **Officer roster**, **Missions** and **AI personalities**. Each captain recruitment has a dedicated map-visible Intel card, next-step instructions, an opposition list and a map button. Completion messages name the meeting bar. [Recruitment guide and six objective images](Recruitment-Missions).

Normal crew recruitment can balance future offers toward underrepresented departments once six crew are hired. The strength slider defaults to 100%; saved offers are preserved. [Command Crew](Command-Crew#recruiting-and-assigning) · [Settings](Settings).

## Fleet Command and protection

Autonomous fleets read system threat metadata before warning beacons. Everyone avoids high danger and hostile-controlled systems; explorers, traders and shoppers avoid all rated danger, while small privateers also avoid medium danger. Home systems are exempt. Lost fleets retain records, and protected ship/captain losses are reconciled separately. [Fleet Command](Fleet-Command#dangerous-systems).

Hero hulls no longer appear in ordinary market stock or Custom Production Orders and are also excluded from ordinary ship sales. General callback safety nets log feature errors while allowing other modules to continue; include the first relevant log trace in a bug report.

## Character and compatibility corrections

Hana, Amara, Elian Vey, Nadiya Sol, Petra, Mei Arakawa, Ivo Reznik and Gideon Shaw now use steady combat AI; saved copies are migrated once. Aurelian changes from cautious to steady after his first upgrade. Ilyra uses aggressive combat AI. Lin Qadir's pronouns are corrected, and Sol Renn's current display title is **Officer Emeritus** (older recruited copies can keep their saved name).

## Validation limits

These pages describe merged runtime definitions, not unimplemented design proposals. The ten newest captains' ship mounts, engines and encounters still require in-game review; the earlier eight sprite redraws also retain their stated alignment-check limits. Nothing in this documentation update changes gameplay, versions or your save.

[Full changelog](https://github.com/Kete13/Captains-Crews-Consciousness/blob/main/documentation/CHANGELOG.txt) · [Troubleshooting](Troubleshooting).
