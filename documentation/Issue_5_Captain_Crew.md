# Captain-associated Command Crew — issue 5

Each player's crew member remembers a captain ID independently of their current hull. Existing saves bind current ship assignments to their present eligible captain on first reconciliation. No assignment, trait, advancement or familiarity history is reset. A legacy ship without a captain retains its crew until its first eligible captain arrives; the previous captain cannot be reconstructed if already absent before this update.

Transfers are processed as a batch before placement, supporting swaps and temporary captain unassignment. Unassigned captains' crews wait in reserve and rejoin when the captain returns. Crew of removed ships are preserved. Automatic transfers allow at most three crew (or the configured capacity if lower), as requested in issue 5; the current main branch permits up to six manually configured crew, which is intentionally unchanged here. One specialisation category per destination is enforced, as are fighter-bay requirements. Existing destination crew take precedence; incoming crew are considered in roster order. Conflicts preserve the captain association, show a notification and reserve details, and retry without repeating the same notification. Manual assignment binds a new captain; explicit crew unassignment clears the association.

Association and warning fields are additive serialized Officer fields. Existing keys/classes and progression fields are retained. Reconciliation runs during existing campaign sync and before familiarity accrual. Active combat is unchanged; resume campaign time after using Fleet/Refit for updates. Mothballed ships retain inactive assignments as before. Duplicate captain IDs on multiple ships use the safe reserve fallback.

## In-game checks
- Load a populated existing save, move a captain to an empty hull, and confirm crew follow with traits/advancement/familiarity intact.
- Swap two crewed captains; unassign one captain and later place them on a different ship. Save/reload while their crew wait in reserve.
- Test capacity, occupied category and carrier-to-noncarrier conflicts. Check reserve reason, free the conflict and verify automatic retry.
- Manually assign waiting crew to a different captain, and explicitly unassign through both Intel and Refit; they must not return to the old captain.
- Remove/store/recover a ship, test mothballing, and confirm no crew duplicates or disappears and bonuses move to the new hull.

No Starsector playtest has been performed. Headless tests cover the placement algorithm, campaign sync and refit assignment paths; rendered UI and actual game serialization still require maintainer verification.

## Automated verification
The combined branch compiles for Java 8 against the available 0.98a-RC7 API and LunaLib; declared compatibility remains 0.98.5a-RC4. The checked-in `first_officer_tests/run_command_crew_tests.sh` passes all eight suites (2,067 assertions). The broader available run passes 34/37 suites (5,148 assertions in passing suites). The same baseline failures remain: RoadmapTests and ThreeOfficerTests assume a fixed three-slot global setting; NotesUpdateTests expects an older fleet badge hook. ReturnBarTests lacks HeroTests support and ScriptLoaderCheck needs an unavailable engine loader; neither is claimed tested.

The familiarity transfer fixtures now remove the captain from the original hull when moving them, and explicitly bind crew when testing a manual captain change. They no longer give the same captain two ships at once. Dedicated transfer tests verify the safe ambiguous-identity reserve fallback.

## Rejected playtest follow-up: Fleet and Refit captain moves

The maintainer reported that captain reassignment from either core screen left crew on their old ship. The original tests called reconciliation directly and missed engine scheduling. Sync did not run while paused and required positive campaign time before checking transfers. Fleet/Refit screens are paused and deliver zero elapsed campaign time.

Sync now runs while paused and reconciles placement on the first paused frame and every ten frames thereafter, without granting service time, running events, rebuilding ship stats or replacing variants. Normal campaign sync refreshes bonuses on resuming. RefitCrewBox aligns only the crew effect link on the current edited variant, leaving other uncommitted refit edits intact. Captain/crew association fields remain unchanged.

A new regression simulates engine delivery (runWhilePaused plus advance(0)) for both Fleet and Refit. It failed before the fix and passes afterwards. It covers immediate placement, no familiarity accrual and captain unassignment to reserve. All eleven focused suites pass (1,859 assertions); compiled production and tests target Java 8 against the available 0.98a-RC7 API/LunaLib. Declared game compatibility remains 0.98.5a-RC4. The current 50-day familiarity schedule and mod version 0.20.1 are retained.

Issue #5 remains unapproved. In-game re-test: move/swap captains while Fleet stays open; repeat while Refit stays open with unsaved loadout edits; check crew placement, reserve behaviour, preserved refit edits, then close screens/resume and check old/new ship bonuses and save/reload. No engine playtest has been performed for this follow-up.
