# Troubleshooting

| Symptom | Check |
|---|---|
| CCC does not appear in the launcher | Verify folder nesting and `mod_info.json`; remove duplicate old installations |
| Startup or load error | Confirm Starsector version and LunaLib; retain the relevant `starsector.log` error and stack trace |
| No Command Crew page | Look under **Intel → Fleet management**; load the campaign with the current packaged mod enabled |
| No crew candidate | Check market bars, cooldown and revisit settings; recruitment is probabilistic |
| Cannot see a newly documented group | Check the actual build/commit; current main has merged group content beyond earlier 0.83.0 packages |
| No notable captain offer | Check mission frequency and notable captain limit; not every registered identity has its own bar commission |
| Cannot assign a specialist | Check department duplication, ship capacity and carrier/phase role compatibility |
| Familiarity seems unchanged | Check active service with that captain and completed tier threshold; default gains occur every 50 eligible days |
| Cannot find a conversation entry | Captain and crew conversation entries are currently hidden from the mission index |
| Recruitment card disappeared | Recruitment Intel ends when recruitment is finished; use Officer roster or Fleet & crew for the recruited character |
| Cannot select an upgrade donor | Bring the exact requested stock hull into the fleet; remove flagship/player/AI-core exclusions |
| Refit finished but no collection | Travel physically to the current rendezvous; use its bar or the Intel collection action |
| AI personality not offered | Check service gate, core eligibility, existing binding and protected named characters |
| Matrix cannot be claimed | Its portrait may already be on the roster; a refused duplicate remains in cargo |
| Fleet waits at base | Read its reason; check base storage, purse, fuel capacity, safe targets and role-specific opportunities |
| Remote order seems ignored | Check link range, communication delay and the age of the last report |
| Lost hero has no visible wreck | Read missing-captain/recovery reports; check the log and whether the loss predates the applicable recovery fix |

## Reporting a problem

Include CCC version, Starsector version, other relevant mods, what you did, expected and actual behaviour, and the relevant log excerpt. For UI problems, include the screen/tab and a screenshot. For Fleet Command, include the fleet's role, current phase, base and recent log.

Back up the save before reproducing a destructive failure. State whether it occurs after saving and reloading and whether the save predates the feature or fix. Avoid posting unrelated personal file paths or credentials from logs.

[Open an issue](https://github.com/Kete13/Captains-Crews-Consciousness/issues). This wiki was checked against documentation and source; it is not a claim that every feature has passed an in-game playtest.

## Current mission and group checks

- **Job done, but no recruitment button in Intel:** go to the named bar and speak with the returning captain. Intel Contact is for an unaccepted offer. A captain already with you can finish through their conversation.
- **Cannot find the next objective:** open the **Recruitment - <name>** card and use **Show on map**. The map changes from the objective to the meeting port when appropriate. The six objective images identify different sites; they are not functioning comm relays or capturable campaign objectives.
- **A team conversation has not appeared:** have two recruited members in your own fleet/unassigned roster, or in the same autonomous fleet. Characters away on upgrades do not count toward that meeting. Exit other dialogs, battles and menus and allow a safe campaign moment.
- **Team paintjob unavailable:** the founding conversation unlocks the group's registered team set through optional MagicLib. It does not create new hulls, grant unrecruited captains or add a combat bonus. Late-installed MagicLib and later-added team entries are resynchronised after the group has formed.
- **An autonomous fleet refuses a system with no beacon:** its system threat metadata can already mark it dangerous. See [Fleet danger rules](Fleet-Command#dangerous-systems).
- **Ilyra does not appear in bars:** she belongs to the optional Convergence integration, not normal CCC bar recruitment.
- **A feature stops while the campaign continues:** the mod's safety nets log errors to **starsector.log** and try to keep other modules running. Keep the first relevant stack trace; continuing to run does not prove the affected feature succeeded.

## AI liveries and recent fleet changes

| Symptom | Check |
|---|---|
| A new personality is missing from the gallery in your game | Verify the actual packaged build; the wiki uses the 17 December main snapshot. Existing saved personalities are retained rather than redrawn |
| A personality’s filename mentions another core | Art has moved between new-draw pools while retaining stable filenames; use the current core pool and temperament, not the filename prefix |
| Remnant paint is locked | Enable MagicLib’s paintjob system and acquire a qualifying personality into the active or reserve roster in this save. Bare cores, unaccepted offers, matrices still in cargo and enemy sightings do not unlock it |
| A Beta personality does not automatically use violet | Beta defaults to midnight navy and silver. Violet and indigo is an additional manual choice |
| An old paint unlock disappears after loading | Availability is reconciled with the loaded campaign’s qualifying personality roster |
| Manual paint differs from the personality’s colour | A manually selected MagicLib paintjob takes priority |
| Abandoned station absent from base options | Use a current build and check that its storage is accessible and the station meets the normal base eligibility checks |
| Trader repeatedly tops up small shortages | Current defaults restock only below 50% of a commodity target. Existing LunaLib values override defaults |
| Trader cannot deliver worthwhile fuel | Read its fuel-capacity report. The homeward trip must leave a worthwhile haul; a tank-limited trader can seek a ship with more fuel capacity |
| New group upgrade hull causes a captain-lookup crash | Update to a build containing the merged upgrade-hull lookup fix (#230), and retain the first error trace if it persists |

[Remnant livery rules and gallery](AI-Liveries) · [Trader stocking](Fleet-Command#trader-stocking-and-fuel-capacity).
