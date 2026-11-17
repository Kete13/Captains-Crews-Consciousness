# Command Crew hub — issue 31

Consolidates management into the existing Command Crew Intel with Fleet & Crew and Officer Roster tabs. Recruitment missions, crew reports and captain conversations are displayed inside Officer Roster > Recruit / promote; their standalone Intel entries are hidden while their saved records remain intact. The supplied visual reference is in images/command_crew_roster_mockup.png; the implementation uses native Starsector UI and actual advancement rather than the mockup's fictional XP levels.

The roster supports search, assignment/category filters, seven sorts, full-row selection, profiles, validated assignment controls, portrait changes, dismissal confirmation, recruiting/promotions, role reference and older fleet records. Profile and diary scroll positions are stored separately. Named biographies are retained; regular biographies are generated once and saved.

Service records use officer IDs and shared text/portrait snapshots, independent of ship assignment. They include recruitment, assignment changes, advancement, successful exploration/salvage activity, discoveries, actual completed conversations and battles. Battle attendance comes from the player's ever-deployed engagement members, including lost hulls; reserve/undeployed ships receive no credit. Repeated callbacks are deduplicated and final outcomes update pending records. Battle history begins with installation; earlier battles cannot be reconstructed. Legacy records without reliable dates remain explicitly undated, and records without unambiguous ownership remain in Fleet history.

Only durable IDs, strings, collections and scalar values are persisted. Renderer/tooltips/portrait-grid references are transient. Old saved classes remain loadable; management/index entries redirect to the hub. Existing mission/report records remain managed for lifecycle and save compatibility but are hidden from standalone category listings. Pending issue-11 personal quest scheduling is not enabled by this change.

## Verification
Built with Java 8 target against available 0.98a-RC7 API dependencies (the declared game compatibility remains 0.98.5a-RC4). The rebuilt shipped JAR passed 789 checks: CrewHubTests 99, BarSaveSerializationTests 13, DossierRecruitmentTests 298, NamedCrewTests 55, CaptainCrewTests 45 and CrewAutoAssignTests 279. Hub tests exercise API-facade rendering and real XStream round trips, migration, filtering/sorting, selection, assignment/dismissal, shared records, activity claims and battle callbacks. All packaged classes target version 52; no test classes are packaged.

No Starsector launch or visual playtest was performed. Please test:
1. Load an existing save: one management entry, previous roster/diaries/read flags retained, missions and map actions accessible inside Recruit / promote.
2. Switch both tabs; search/filter/sort, select the far edge of rows, scroll and reassign without unwanted jumps. Check compact and large UI sizes.
3. Open profiles, portraits, hiring/promotions, role reference, fleet history and confirmed/cancelled dismissal.
4. Read a new conversation and reopen the full transcript from each participant's diary; transfer an officer and verify history remains.
5. Deploy some ships and leave others in reserve. Win and lose/withdraw; check dates, attendance, ship names, deduplication and final results, including a destroyed deployed hull.
6. Save/reload after opening all panels and dialogs; confirm biographies, records, selection and scroll remain intact.

Proposed release version: 0.23.0 from 0.22.1. Metadata is unchanged pending maintainer approval. Refs #31; keep open for in-game acceptance.

## Playtest follow-up: unresponsive tabs and fleet controls
The initial in-game test showed that both tabs rendered but the roster did not open and fleet controls did not respond. The hub now passes its original IntelUIAPI explicitly into the nested fleet and roster views, creates the body through its owning panel, delegates fleet native-button actions explicitly, and registers manually positioned tab/control tooltips with updateUIElementSizeAndMakeItProcessInput. Runtime references remain transient or local. Nine additional checks exercise tab delegates, fleet and roster buttons and row callbacks with an Intel-owned root and detached children. The rebuilt JAR passes all 758 checks; this input repair still needs an in-game retest.

## Second playtest follow-up: native buttons and slot deselection
The first input repair restored custom portraits/slots/ship rows in-game, but native tabs, filters, Auto-assign and Unassign all remained unresponsive. CrewButtons now polls native ButtonAPI checked state from a CustomUIPanelPlugin, resets it before invoking the action, ignores disabled controls and discards stale screen callbacks. Both tabs and all native fleet/roster controls (including commission buttons) use this path instead of tooltip action delegates. Re-clicking the selected empty department slot cancels its assignment selection; occupied slots retain officer selection toggling. Tests now exercise native button checked state rather than calling action delegates directly. The shipped JAR passes 770 checks. Another in-game test is required for native input and deselection.

## Header portrait and complete Intel consolidation
Click the selected officer portrait in the right-hand roster header to open the existing faction portrait picker, including from a diary or alternate detail view. Choosing a portrait refreshes the header/list; Return to profile keeps the officer selected. The existing Change portrait button remains available.

Recruit / promote now indexes dossier recruitment missions, Yara's mission, notable captain missions, captain conversations, discoveries, site/fleet intelligence and crew event/update reports. Selecting an entry renders its full content in place, with Back navigation and polled native actions. Map, restore-coordinates, specialist recruitment, captain contact and conversation actions remain available. Old standalone entries are hidden, not deleted; mission state and report lifetimes are preserved. This replaces the earlier requirement to leave mission-specific Intel visible in other categories, at the owner's request. Newly added site/fleet report map buttons preserve location access. Existing commission links open the hub detail. Notifications point to the new navigation.

All 789 checks pass against the rebuilt JAR, including 99 hub checks. The prior native-button repair was confirmed working by the owner. Please retest header portrait selection, inline missions and map/contact/recruitment actions, category deduplication on an existing save, and save/reload. These latest changes have not been playtested in-game.
