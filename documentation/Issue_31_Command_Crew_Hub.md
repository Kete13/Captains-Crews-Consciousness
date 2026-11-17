# Command Crew hub — issue 31

Consolidates management into the existing Command Crew Intel with Fleet & Crew and Officer Roster tabs. Mission-specific Intel remains available for objectives and map navigation. The supplied visual reference is in images/command_crew_roster_mockup.png; the implementation uses native Starsector UI and actual advancement rather than the mockup's fictional XP levels.

The roster supports search, assignment/category filters, seven sorts, full-row selection, profiles, validated assignment controls, portrait changes, dismissal confirmation, recruiting/promotions, role reference and older fleet records. Profile and diary scroll positions are stored separately. Named biographies are retained; regular biographies are generated once and saved.

Service records use officer IDs and shared text/portrait snapshots, independent of ship assignment. They include recruitment, assignment changes, advancement, successful exploration/salvage activity, discoveries, actual completed conversations and battles. Battle attendance comes from the player's ever-deployed engagement members, including lost hulls; reserve/undeployed ships receive no credit. Repeated callbacks are deduplicated and final outcomes update pending records. Battle history begins with installation; earlier battles cannot be reconstructed. Legacy records without reliable dates remain explicitly undated, and records without unambiguous ownership remain in Fleet history.

Only durable IDs, strings, collections and scalar values are persisted. Renderer/tooltips/portrait-grid references are transient. Old saved classes remain loadable; management/index entries redirect to the hub. Pending issue-11 personal quest scheduling is not enabled by this change.

## Verification
Built with Java 8 target against available 0.98a-RC7 API dependencies (the declared game compatibility remains 0.98.5a-RC4). The rebuilt shipped JAR passed 758 checks: CrewHubTests 68, BarSaveSerializationTests 13, DossierRecruitmentTests 298, NamedCrewTests 55, CaptainCrewTests 45 and CrewAutoAssignTests 279. Hub tests exercise API-facade rendering and real XStream round trips, migration, filtering/sorting, selection, assignment/dismissal, shared records, activity claims and battle callbacks. All packaged classes target version 52; no test classes are packaged.

No Starsector launch or visual playtest was performed. Please test:
1. Load an existing save: one management entry, previous roster/diaries/read flags retained, mission Intel still usable.
2. Switch both tabs; search/filter/sort, select the far edge of rows, scroll and reassign without unwanted jumps. Check compact and large UI sizes.
3. Open profiles, portraits, hiring/promotions, role reference, fleet history and confirmed/cancelled dismissal.
4. Read a new conversation and reopen the full transcript from each participant's diary; transfer an officer and verify history remains.
5. Deploy some ships and leave others in reserve. Win and lose/withdraw; check dates, attendance, ship names, deduplication and final results, including a destroyed deployed hull.
6. Save/reload after opening all panels and dialogs; confirm biographies, records, selection and scroll remain intact.

Proposed release version: 0.23.0 from 0.22.1. Metadata is unchanged pending maintainer approval. Refs #31; keep open for in-game acceptance.

## Playtest follow-up: unresponsive tabs and fleet controls
The initial in-game test showed that both tabs rendered but the roster did not open and fleet controls did not respond. The hub now passes its original IntelUIAPI explicitly into the nested fleet and roster views, creates the body through its owning panel, delegates fleet native-button actions explicitly, and registers manually positioned tab/control tooltips with updateUIElementSizeAndMakeItProcessInput. Runtime references remain transient or local. Nine additional checks exercise tab delegates, fleet and roster buttons and row callbacks with an Intel-owned root and detached children. The rebuilt JAR passes all 758 checks; this input repair still needs an in-game retest.
