# Hero mission follow-up — issue 39

Owner reported no clear next action after Sister Ysabet's encounter. Her mission, The Heretic's Mercy (index 28), deliberately has two remaining steps: return to the saved mission relay with 20 fuel to evacuate prisoners, then debrief at a port/bar or via the mission Contact control while at port. Winning the battle alone does not complete recruitment.

## Changes

- Hero inline mission detail now shows Current status and a Show mission destination on map button. Ysabet's evacuation stage explicitly shows Evacuate prisoners — 20 fuel required. Mission index buttons include the current status.
- Mission records are also recovered from persistent captain mission state when an Intel-manager query omits hidden cards. Already-active/evacuation-stage saved missions remain accessible without restarting the quest.
- Five new-captain battle objectives send portrait-bearing clickable updates including the real next action and saved destination. Repeated victory callbacks at the same stage do not duplicate the update.
- Moving to debrief sends another update using the current persistent instructions. Contact dialogs refresh the hub after closing.
- No objectives are skipped or completed remotely. Ysabet still consumes exactly 20 fuel at the rendezvous, once. Insufficient fuel leaves the mission active.

Changed LegendIntel, FiveMissions, LegendRecruitment, CrewIntelView, new CrewMissionNotice, focused tests and rebuilt jars/HeroHulls.jar. Java 8 target, declared gameVersion 0.98.5a-RC4. Version metadata is unchanged; proposed patch maintenance within the upcoming feature release, coordinate final numbering before release.

## Validation

955 checks pass against the combined shipped JAR: 14 hero follow-up checks, 120 recruitment checks and 821 existing origin/hub/serialization/recruitment/assignment checks. Hero checks cover battle-to-evacuation state, one update per stage, destination/fuel instructions, hidden-record fallback, inline map control and actual target, insufficient fuel, one-time 20-fuel payment and debrief instructions. No Starsector launch or playtest is claimed.

## Stacked review/test branch

This branch is based on the latest PR #37 recruitment follow-up so one install can test both reports. Its PR targets PR #37's branch; merge #37 first, then retarget this PR to main before merging the hero follow-up. The source and JAR include the pending-recommendation visibility and Recruitment checks panel.

## In-game checklist

1. Load the existing Ysabet mission after battle; open Command Crew > Officer Roster > Recruit / promote and select The Heretic's Mercy.
2. Check the 20-fuel evacuation status and next-action instructions. Use Show mission destination on map, travel to that saved relay and choose Fuel the evacuation shuttles.
3. Check exact 20-fuel payment and the debrief message. Visit a port/bar or use the mission Contact control while at a port to finish recruitment.
4. Test a different new hero mission after battle, save/reload and open its existing record. Ensure updates, map and status remain usable.
5. For missing generic recommendations, check the pending count in the Intel title and the top of the recruitment page. Recruitment checks distinguishes events, actual rolls, cooldown/no-ship exclusions and recommendations. Those values or the affected save/log are still needed if no genuine activity rolls occur. Generic activity offers are recommendations, not new hero mission cards; approved rates remain unchanged.

Leave issue 39 open for owner acceptance. Project status access unavailable.

## Second playtest follow-up: unique missions, native Intel map and separate lists

Owner reported unique-crew Locate/Show on map buttons doing nothing and no Intel-map markers. The prior tests verified only that showOnMap received a token. They did not account for CrewBoard's full-size large description replacing the standard map, or hidden mission cards no longer publishing visible icons.

All map actions in consolidated details (unique dossier missions, Yara, hero missions and reports) now route through CrewBoard.locateMission. It changes the hub to the native small-description/map layout, recreates/selects that visible Intel item, then centres the actual saved target. The visible Command Crew entry exposes the selected getMapLocation marker and getArrowData routes to all active unique/hero mission objectives. It participates in the Missions filter when active objectives exist. Back to crew restores the selected mission and existing crew view. No duplicate standalone mission cards are introduced.

Unique dossier and Yara mission records are also recovered from persistent state if a filtered manager query omits their hidden cards. Completed/expired destinations do not contribute active mission routes. Map-view selection stores only the existing persistent mission record, not a renderer or UI reference, and survives serialization.

The owner also requested separating missions and conversations: the shared index now has distinct Missions, Conversations and Reports headings, with the same detail/back navigation.

The combined shipped JAR passes 971 checks (16 new mission-map checks, 14 hero follow-up, 120 recruitment and 821 existing). Map checks exercise the real polled inline action path, assert the native map layout is enabled before rebuilding/centring, check selected marker/active routes and Missions filtering, hidden-state fallback, expired/completed route exclusion, map-back state, serialization and split list headings. No in-game visual map test is claimed.

Please update this PR's full mod/JAR, restart and use an existing unique mission: Locate should open the standard map with the objective selected. Check another unique mission and Ysabet, the active destination routes, Back to crew, split list headings and save/reload. The previous showOnMap-only implementation is superseded by this native map-view transition.

## Sector map and independent recruitment tab

Owner confirmed map navigation works, then requested the sector map instead of the local system map, consistent behaviour from both map controls, and a dedicated recruitment tab.

Locate and the native map marker now resolve system-local mission targets to their star system's hyperspace anchor. Hyperspace targets remain unchanged. Both explicit Locate controls and the native Intel map control use that same sector destination; the actual saved mission entity remains unchanged for interaction/objective completion. Routes use sector endpoints too.

Command Crew now has three main tabs: Fleet & Crew, Officer Roster, Recruit / promote. The third tab uses the full content width for recommendations, offers, missions, conversations and reports. The former roster sub-button is removed. Notifications and mission links open the third tab, map Back returns there, and roster search/detail/scroll state remains separate. Recruitment has its own saved scroll offset. Navigation text is updated accordingly. This supersedes the original two-tab design at the owner's request.

All 979 checks pass, including 24 mission-map/tab checks. Added cases exercise the hyperspace anchor for both explicit/native map paths, returning to the recruitment tab, all three main tab controls, full-width recruitment content, removal of the old embedded control and retained roster search/detail state. These revisions still need in-game UI verification.

## Two-column recruitment and remaining map button

The recruitment tab now has two independently scrolling columns: mission/conversation/report index on the left, recommendations/offers or selected details on the right. Mission and point-of-interest entries display player-to-target distance in LY; missing destinations are labelled unavailable. Completed missions are excluded from both the index and saved selected detail, retaining their persistent records.

The native map-view custom controls now use CrewButtons polling, matching the working main-screen controls, rather than depending on native button forwarding. This covers the first Show mission destination on map control and Back; generation invalidation prevents stale dispatch after transitions. Sector destinations remain unchanged.

All 988 checks pass against the rebuilt combined JAR, including 33 mission-map/layout checks. New checks exercise the polled first map button, two separate columns, completed mission exclusion, and mission/POI LY distances. In-game verification remains pending.

## Independent selected mission destinations

The visible hub retained its last map mission or fell back to the first active objective while a different mission detail was selected. It now reads the selected report's saved destination outside map mode, and the explicitly located mission in map mode. Native map-button forwarding uses that same selection. Missing selected destinations never borrow another mission's marker. Existing mission records/progress are untouched; current-stage objectives are created on acceptance and preserved during restore. Multi-stage missions may move at their own stage transitions; different missions may legitimately occupy the same system but own separate objective entities.

All 1,007 checks pass against the rebuilt JAR, including 52 mission-map checks. Added checks cover three concurrent acceptances with immediate separate objective entities, destination preservation on restore, three-system selection, native map button, list selection replacing a prior map target, progression isolation and no fallback on missing selected coordinates. In-game validation remains pending.
