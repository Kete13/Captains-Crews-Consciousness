# The Quiet Hours — integration design (draft for review)

Status: **draft proposal, nothing implemented.** Content marked *proposed* is mine and needs your approval or edits. Art is on main under `assets/last_word_quiet_hours/` and `graphics/hullmods/crest_lwqh_*.png`; ship geometry (slots, engines) for all nine hulls is approved and on main (`data/config/ccc_group_ships.json`, built by `tools/prepare_group_ships.py`). Shared rules (independent progression, group conversations, team paintjobs as MagicLib paintjobs) are in `group_team_paintjobs.md`. Roster indices: Anouk 53, Oswald 54, Leonie 55.

## Captains and ships

| Captain | Role | Personality | Ship path | Ship names (*proposed*) |
| --- | --- | --- | --- | --- |
| Anouk Bisset | Patrol captain, screening and covering a withdrawal | steady | Centurion → Enforcer | Third Watch → Still Awake |
| Oswald Nkrumah | Listening-post operator, reconnaissance and disruption | cautious | Shade → Harbinger | Dead Air → Carrier Wave |
| Leonie Sokolov | Evacuation smuggler, interception and escape | aggressive | Kite → Shrike | Second Door → Third Way Out |

Personalities are *proposed*. Upgrades use the standard hero upgrade flow (45–75 day service, donor ship plus 30-day absence, collection at the nearest safe market). Custom hulls are the captains' own ships; the standard-hull recolours and team versions are MagicLib paintjobs. Team art exists for the Enforcer, Harbinger and Shrike only. The Centurion, Shade and Kite have no team version, so team paintjobs for those stages are not offered unless art is supplied.

## Recruitment (*proposed*)

Each captain is recruited separately through a normal bar offer and a short individual job, using the existing mission machinery (marker artwork, opposition fleet, debrief at a named bar). No shared commission.

| Captain | Job title | Objective marker | Opposition | Bar offer |
| --- | --- | --- | --- | --- |
| Anouk | Double Shift | patrol outpost | The relief commander's inspection fleet | any market with a military presence |
| Oswald | Dead Air | listening post | The station owner's salvage crew | low-traffic, low-stability markets |
| Leonie | Second Door | stranded convoy | The creditor's collection fleet | independent, Persean League and free ports |

Difficulty (bar weight 1/difficulty): Anouk 3.5, Oswald 4.0, Leonie 3.5 (*proposed*). Mission text for each follows once this table is approved.

## Abilities (*proposed*)

One crest per captain (`crest_lwqh_anouk`, `_oswald`, `_leonie`), shared between the signature skill and the ship hullmod. Numbers follow the scale of existing signatures (5–15 percent).

| Captain | Signature skill | Ship hullmod |
| --- | --- | --- |
| Anouk | Still on Watch: allied ships within 600 su take 6 percent less damage while she is deployed | Patrol Plating: +10 percent armour, +8 percent shield efficiency while below half flux |
| Oswald | Listen First: enemy ships within 1000 su have weapon turn rate reduced by 8 percent | Receiver Array: phase cloak cooldown and flux upkeep reduced by 12 percent |
| Leonie | Practised Departures: +10 percent top speed and maneuverability | Evacuation Fairings: +15 percent zero-flux boost, +10 percent engine durability |

Team colours are cosmetic only: no team bonus.

## Group conversations

Triggers are as in `group_team_paintjobs.md`. The lines are already in `data/config/ccc_captain_groups.json` as drafts and need your review. The founding text there reads: "They each learned, slowly, that the others can keep an escape route open. Suspicion gives way to a working trust, and they agree to run as one team."

- **Anouk:** "I've been awake for three days. I noticed you were awake too. That's enough to start with."
- **Oswald:** "I heard you before I saw you. Some signals are worth following."
- **Leonie:** "If this goes badly, I know three ways out. I'll show you the first one when we need it."

## Finding the others

Once any Quiet Hours captain is recruited the odds of the other members' bar offers rise (×3), the recruited captain mentions the others by name and role, and the recruitment Intel and dialog carry a "Known associates" line. No locations. This is already implemented in the shared group system.

## Implementation plan

1. **Ship data.** The nine hulls are ready (`tools/prepare_group_ships.py`); the generated hull, skin, variant, ship_data and MagicLib paintjob rows go into the mod.
2. **Roster.** Add three captains to the parallel arrays in `CaptainRoster` and the lists that follow its indices; portraits (before and team).
3. **Hero upgrades.** `ccc_hero_upgrades.json` entries and `HeroUpgradePlans` for the three paths.
4. **Missions.** Three individual jobs and their text.
5. **Abilities.** Three signature skills and three hullmods with crests.

Each step ships as its own PR.

## Open decisions

- Ship names, personalities, mission concepts, abilities and numbers above.
- Whether team paintjobs are wanted for the Centurion, Shade and Kite (needs art).
- The Kite custom hull still carries a faint backdrop halo noted in the art README; I haven't cleaned it up.
