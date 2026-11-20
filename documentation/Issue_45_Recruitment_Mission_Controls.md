# Recruitment rate adjustment and mission controls — issue 45

Maintainer request, 20 November 2026: halve Command Crew recruitment likelihood except battle recruitment, which doubles; place Restart beside ongoing Intel missions; remove unaccepted recruitment missions from Intel.

## Rates and existing saves

The existing settings remain base percentages. RecruitmentSettings applies the new multiplier after reading the saved LunaLib override or JSON fallback. Thus existing saves and custom settings receive the requested adjustment immediately for future rolls, without changing the stored values. LunaLib labels now explicitly say Base and describe the effective chance. Battle is capped at 100 percent. Setting the base to zero still disables that channel.

| Activity | Default base | Multiplier | Effective default |
|---|---:|---:|---:|
| Battle | 30 percent | 2 | 60 percent |
| Salvage | 25 percent | 0.5 | 12.5 percent |
| Survey | 25 percent | 0.5 | 12.5 percent |
| Discovery | 20 percent | 0.5 | 10 percent |
| Shared generic station offer | 10 percent | 0.5 | 5 percent |

The shared 1.5-day success cooldown, category weights, qualifying-visit rules, station venue split and existing queued recruits are retained. The earlier 6,500-per-category balance calculation described the previous activity rates; it is historical and no longer predicts an even mix at these new rates. No silent category rebalancing is performed.

Unique Command Crew commission slots change from one in 16 to one in 32 eligible market/month combinations. Previously saved commission offers remain available. Yara/Celia bar eligibility changes from one in eight to one in 16. Captain-linked crew remain linked to their captain; notable captain bar frequencies remain governed by their separate settings.

## Intel and restart

Unaccepted recruitment cards are excluded centrally from CrewIntelView.records, including cards recovered from saved state. This removes them from index, saved detail lookup and map routes without deleting their discovery state or preventing normal bar acceptance. Accepted missions remain visible through recruitment/debrief; completed entries remain excluded from the list.

Restart appears beside accepted, ongoing specialist recruitment missions, Yara's outpost, hero commissions and active personal quests. The first click opens a confirmation with Confirm restart and Cancel. Confirmation revalidates the mission and refuses to run during a player battle. Restart returns to the mission's first objective, replaces the old marker, removes mission opposition and temporary allied ships/escorts where applicable, and preserves unrelated missions, roster, assignments and already resolved financial decisions. Resources already spent are not refunded. Placement failure leaves the old objective and progress intact. Existing Intel identity is retained.

Recruited/declined/forfeited missions and partly recruited hero groups cannot restart, preventing duplicate officer/hull rewards. Specialist rescue stage rewards retain a persistent high-water mark across restart, including migration from an already progressed save. Personal quest final rewards remain protected by existing completion records. Restart deliberately permits replaying combat, so normal combat salvage is still available from a new mission encounter.

Compatibility target is updated to the maintainer's requested 0.98.5a-RC8. Mod release metadata is unchanged at 0.22.1; propose 0.23.0 when the pending feature release is approved.

## Verification

Run build.sh, then first_officer_tests/run_mission_restart_tests.sh with the normal Starsector/LunaLib environment. Focused tests exercise effective default/custom/capped chances, immediate accepted destinations, reset and expired marker rejection, failed placement, other-mission isolation, Yara, personal quest reset, hero/group guards, accepted filtering and two-step UI confirmation/cancellation.

No in-game launch or visual playtest is claimed. Maintainer checklist:

1. Existing save: inspect Recruitment settings and live Recruitment checks; base 30 battle should report effective 60, base 25 survey/salvage should give 12.5, base 20 discovery gives 10, and base 10 station gives 5. Existing offers remain reviewable.
2. Check that unaccepted hero offers disappear from Intel, but can still be accepted at bars and then appear with their own destination.
3. Click Restart beside an ongoing mission, cancel and verify progress unchanged. Confirm another restart and check first-stage text, new objective/map, cleanup of old opponents/allies, and no changes to another active mission.
4. Save/load after restart. Check Yara, a personal quest, a multi-stage unique specialist mission and a post-battle hero commission. Recruited and partly recruited group missions must not expose Restart.

Leave issue 45 open pending maintainer acceptance. GitHub Project status has not been updated.

### Automated result

The clean rebuilt JAR passes 1,545 checks across 12 suites (41 focused mission/rate lifecycle, 120 recruitment, 52 map, 14 hero follow-up, 32 origin, 99 hub, 13 bar serialization, 298 dossier recruitment, 497 personal story/quest/save, 55 named crew, 45 captain transfer, 279 auto-assignment). All 115 nonempty LunaLib label/description/tab strings pass Java String.format, guarding against the previous literal-percent settings crash. Packaged classes target Java 8, with no test classes included. Built against the available 0.98a-RC7 API dependencies; declared target is 0.98.5a-RC8. Results are recorded in validation/issue_45_tests.json. No game-engine playtest was performed.
