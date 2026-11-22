# Issue #54 - Remove Station Offers and Recruitment Checks from the Recruitment tab

Refs #54. No version bump is included; the maintainer decides. A patch bump (0.23.1) would suit.

## What changed
- The **Station offers** section (heading, list of offers, Recruit and Decline buttons, and the "No outstanding station
  offers" text) is gone from the Recruitment tab.
- The **Recruitment checks** section (cooldown, chances and counters text) is gone.
- Nothing else moved by hand: the tab is a flowing list, so the remaining sections (mission reports, promotion
  recommendations, the debug-only commission list) close up with no blank sections.

## Unchanged on purpose
- Station offers are still generated and still recruitable in the game world: as bar events and in the Command Crew
  directory at the station. Only the Intel tab copy was removed.
- `RecruitmentVisits`, `ActivityRecruitment` and their data are untouched, including `ActivityRecruitment.status()`,
  which now has no caller in the UI.

## One judgement call - please confirm
The tab also had an **"Existing offers (before recruitment update)"** block for officers offered in saves made before
the station-offer system. Those officers can be recruited **nowhere else**, so removing the block would strand them.
It is kept, and it only appears when such offers exist (none in a new or already-cleared save). It is not part of the
Station Offers section named in the issue. If you want it gone too, say so; it is a one-line change, but those officers
would be lost to the player.

## Verification
- Builds with `build.sh`; compiles with `--release 8`.
- `MissionRestartTests` gained `tabSections` (52 checks in the suite): promotion recommendations still show; no Station
  offers, no Recruitment checks and none of their text; no Recruit or Decline button for a station offer; the legacy block
  appears with a working button only when legacy offers exist; the offer data and status data still exist and a station
  offer can still be recruited.
- Mutation-checked: restoring the original tab makes the test fail; hiding the legacy block makes it fail.
- Full `first_officer_tests/` sweep: same 18 pre-existing failures as `main`.

## Not verified (game not launched)
How the tab looks and reflows in Starsector, and the final spacing.

## In-game checklist
1. Open Intel > Command Crew > Recruitment. There is no Station offers or Recruitment checks section, and no gap where
   they were.
2. Mission reports, promotion recommendations and Restart mission still work.
3. Visit a station with an offer: it still appears at the bar or in the Command Crew directory and can be recruited.
4. A save from before the station-offer update with pending offers: they still appear under Existing offers.
