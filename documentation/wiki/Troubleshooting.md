# Troubleshooting

| Symptom | Check |
|---|---|
| CCC does not appear in the launcher | Verify folder nesting and `mod_info.json`; remove duplicate old installations |
| Startup or load error | Confirm Starsector version and LunaLib; retain the relevant `starsector.log` error and stack trace |
| No Command Crew page | Look under **Intel → Fleet management**; load the campaign with the current packaged mod enabled |
| No crew candidate | Check market bars, cooldown and revisit settings; recruitment is probabilistic |
| No notable captain offer | Check mission frequency and notable captain limit; not every registered identity has its own bar commission |
| Cannot assign a specialist | Check department duplication, ship capacity and carrier/phase role compatibility |
| Familiarity seems unchanged | Check active service with that captain and completed tier threshold; default gains occur every 50 eligible days |
| Cannot find a conversation entry | Captain and crew conversation entries are currently hidden from the mission index |
| Cannot find a completed mission | Completed missions are hidden from the active list; do not assume their saved records were erased |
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
