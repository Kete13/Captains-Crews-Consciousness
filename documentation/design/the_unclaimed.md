# The Unclaimed — integration design (approved; implemented in PR #227)

Status: **approved and implemented.** "Proposed" marks wording I drafted that is open to edits. Art is on main under `assets/unclaimed/` and `graphics/hullmods/crest_unclaimed_*.png`. Shared rules (independent progression, group conversations, team paintjobs as MagicLib paintjobs) are in `group_team_paintjobs.md`.

## Captains and ships

| Captain | Role | Personality | Ship path | Ship names (*proposed*) |
| --- | --- | --- | --- | --- |
| Bridget Penrose | Capital anchor, rescue and defence | steady | Enforcer → Dominator → Onslaught | Right of Passage → Safe Harbour → Last Lifeboat |
| Felix Dumas | Mobile flanker, pursuit | aggressive | Wolf → Medusa | Dead Letter → Return to Sender |
| Dr Priya Deshmukh | Concentrated energy fire | steady | Lasher → Sunder | Field Notes → Peer Review |
| Oksana Belov | Carrier and expedition support | steady | Condor → Heron | Buyout → Clear Title |

Personalities are *proposed*. Upgrades use the standard hero upgrade flow (45–75 day service, donor ship plus 30-day absence, collection at the nearest safe market). Custom hulls are the captains' own ships; the standard-hull recolours and team versions are MagicLib paintjobs.

## Recruitment (*proposed*)

Each captain is recruited separately through a normal bar offer and a short individual job, using the existing mission machinery (marker artwork, opposition fleet, debrief at a named bar). No shared commission.

| Captain | Job title | Objective marker | Opposition | Bar offer |
| --- | --- | --- | --- | --- |
| Bridget | Cargo or Souls | rescue wreck | The convoy company's bounty hunters | independent and Hegemony markets |
| Felix | Return to Sender | cargo cache | The client's hired pursuit fleet | any market with a free port or pirate presence |
| Priya | Unpublished | survey probe | Her former employer's security detachment | markets with research or academic leanings (any market, weighted by research-heavy industries) |
| Oksana | Debt Cancelled | supply depot | The contract holder's enforcement fleet | independent, Persean League and low-stability markets |

Difficulty (bar weight 1/difficulty): Bridget 4.5, Felix 3.5, Priya 4.0, Oksana 3.5 (*proposed*). Mission text for each will follow once the table is approved.

## Abilities (*proposed*)

One crest per captain, shared between the personal signature skill and the ship hullmod (`crest_unclaimed_*`). Numbers follow the scale of existing signatures (5–15 percent).

| Captain | Signature skill | Ship hullmod |
| --- | --- | --- |
| Bridget | Nobody Left Behind: allied ships within 800 su take 8 percent less hull damage while she is deployed | Rescue Plating: +10 percent armour, +10 percent hull repair rate between engagements |
| Felix | Always an Exit: +10 percent top speed while flux is below half | Courier's Fairings: +15 percent system and zero-flux boost duration |
| Priya | Cite Your Sources: energy weapons gain 8 percent range | Instrument Housings: energy weapons generate 10 percent less flux |
| Oksana | Right of Salvage: fighter replacement 15 percent faster | Salvage Winches: +15 percent recoverable wrecks chance after battle |

Team colours are cosmetic only: no team bonus.

## Group conversations

Triggers are as in `group_team_paintjobs.md`. Each new member brings a short line; the first meeting unlocks all four team paintjobs. Draft lines (*proposed*), spoken by the new arrival:

- **Bridget:** "I don't do speeches. If someone's in trouble, I go. If you're all like that, we'll get along."
- **Felix:** "Don't mind me. I'm just checking the exits. You never know when you need one."
- **Priya:** "I'd tell you my results, but you'd need a proper citation. I'll settle for allies instead."
- **Oksana:** "Everyone's work gets a fair price here. Nobody on my ships is for sale."

## Finding the others

Once any Unclaimed captain is recruited:
- the odds of the other members' bar offers rise (weight ×3 on their offer, *proposed*);
- that captain mentions the others by name and role in conversation;
- the Missions tab and the recruitment Intel entry carry a "Known associates" line with names and roles, recruited or not. No locations.

## Implementation plan

1. **Ship files.** Needs the vanilla `.ship` and sprite files for the nine base hulls: enforcer, dominator, onslaught, wolf, medusa, lasher, sunder, condor, heron. Slots, engines and bays must match.
2. **Data and sprites.** Fit the 28 Unclaimed ship images to native size, register weapon slots, create hull and variant files, `ccc_hero_upgrades.json` entries, and the MagicLib paintjob rows (individual and team).
3. **Roster.** Add four captains to the parallel arrays in `CaptainRoster` and the lists that follow its indices; portraits, before and after team.
4. **Missions.** Four individual jobs and their text.
5. **Group system.** Founding and joining conversations, the unlock, the hint, and the bar-odds boost, written once and reused for The Last Word and The Quiet Hours.
6. **Abilities.** Four signature skills and four hullmods with crests.

Each step ships as its own PR.

## Open decisions

- Ship names, personalities, mission concepts, abilities and numbers above.
- Whether team custom hulls replace the captain's custom hull when applied (paintjob on the custom hull) or sit alongside it.

## As built

| Captain | Index | Hull ids (stage 1, 2, 3) | Signature skill | Hullmod |
| --- | --- | --- | --- | --- |
| Bridget Penrose | 56 | `lh_right_of_passage`, `lh_safe_harbour`, `lh_last_lifeboat` | `lh_sig_nobody_left_behind` | `lh_unc_bridget` |
| Felix Dumas | 57 | `lh_dead_letter`, `lh_return_to_sender` | `lh_sig_always_an_exit` | `lh_unc_felix` |
| Dr Priya Deshmukh | 58 | `lh_field_notes`, `lh_peer_review` | `lh_sig_cite_your_sources` | `lh_unc_priya` |
| Oksana Belov | 59 | `lh_buyout`, `lh_clear_title` | `lh_sig_right_of_salvage` | `lh_unc_oksana` |

Effects live in `UnclaimedCaptains.java`. Two changes from the proposal, because the API has no matching stat: Felix's hullmod is system regeneration +15 percent and system cooldown -15 percent (was "system and zero-flux boost duration"), and Oksana's hullmod raises the chance that wrecks are recovered by 15 percent. Mount and engine positions come from the automatic fit; they have not been hand-checked yet.
