# Recruitment input and upgrade livery fix

Refs #128; follow-up to #126 after the user reported no visible difference.

The earlier fix changed the contact handler but missed the enclosing tooltips.
`CrewRosterView.createRecruitment` added its left index and right detail panes
without registering them with `updateUIElementSizeAndMakeItProcessInput`.
The working tabs and fleet controls already use that registration. Both
recruitment panes now do as well, so their native buttons receive input before
the existing polling/dispatch can act.

The new regression renders the full CrewBoard with detached child panels and a
real root Intel owner. It requires each clicked control's containing tooltip to
be registered for input. It fails on the previous main jar at the missing pane
registration and passes after this change. This closes a gap in the earlier
tests, which manually toggled buttons without validating their input surface.
The original saved request and donor remain valid; no restart is needed.

Upgrade paintjobs are now earned on receipt of the corresponding II/III custom
ship. The CSV no longer automatically unlocks unearned upgrades. Collection
synchronises rewards immediately; load and periodic synchronisation backfill
completed stages and custom upgrades in the active fleet or player storage.
Stock donor ownership, an ongoing refit and an uncollected ready ship do not
earn the reward. Existing install-wide unlocks are never revoked.

The old MagicLib fixture exposed `isPaintjobUnlocked`, which was not present in
the actual MagicLib jar available here. The production adapter now uses its
public `getUnlockedPaintjobIds()` and `unlockPaintjob()` API. The fixture matches
those public signatures. A separate contract test executes the production
adapter with the actual MagicLib.jar and verifies unlock persistence and
idempotence, without the MagicLib fixture on its classpath.

Verification includes full-board input, hero upgrade flow, earned-livery
collection/stages/storage/reload/optional-dependency checks, original livery
regressions, runtime safety and all registered ship/paintjob data. New/changed
unlock code is compiled against the real MagicLib and Starsector APIs. The
unchanged GraphicsLib adapter is retained byte-for-byte from the existing jar;
its compile-only fixture is excluded from the runtime, as are all test/API
classes. Reproduce livery tests with `run_hero_livery_tests.sh`; set MAGICLIB_JAR
and KOTLIN_JAR for the separate real-library contract test.

No renderer/campaign playtest was performed. In-game acceptance: load the
affected save, reopen the same Intel request, select/confirm its donor, then
collect the upgraded ship and select its standard-hull paintjob in MagicLib.
Keep #128 open pending user verification. Version unchanged for the pending
0.26.0 release; Project status was not edited because tooling is unavailable.
