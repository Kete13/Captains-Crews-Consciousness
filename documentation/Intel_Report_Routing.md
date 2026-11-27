# Recruitment and POI report routing

Refs #124. Recruitment & Missions now indexes accepted missions, hero upgrades
and captain conversations. Routine crew updates, officer contributions and
coordinate reports are excluded, including records already present in saves.
The redundant Reports heading has been removed from that screen.

Points of interest displays existing intercepted-transmission, discovery and
last-known-fleet-position records alongside autonomous-fleet POIs. Descriptions,
portraits, coordinates and original expiry rules are retained. Records are read
directly rather than copied, so there is no migration duplication or reset
deadline. The POI report is installed by Command Crew and remains visible for
these reports even when Fleet Command is disabled. Expired targets/reports are
omitted, and map actions cannot switch target when reports expire or redraw.

Officer event rewards, temporary effects and cooldowns are unchanged. Crew
updates and contributions still produce immediate portrait notifications, but
new Intel cards, officer-event lists and diary entries are no longer recorded
for those notices. Legacy save classes and pre-existing diary entries are kept.
Recruitment, assignment, battle and other service history are unaffected.

Validation: Java 8 SDK compilation; 14 routing/lifecycle checks, 105 crew-hub
checks, 618 officer-event reward checks and 49 history-retention checks passed.
Reproduce with `sh first_officer_tests/run_intel_report_routing_tests.sh` and
`STARSECTOR_CORE`/`LUNALIB_JAR` (modern-JDK test-only XStream opens go in
`INTEL_TEST_JAVA_OPTS`). The bundled jar contains only changed production classes and retains unrelated
entries. The unrelated EventDebugTests assertion "recruitment eligibility and
ship roll visible" fails identically with the original main jar and this build;
it is not changed here. No renderer/campaign playtest was performed.

In-game acceptance: load a save containing the old updates/reports; verify the
recruitment screen is clear and the POI report contains its coordinates. Open
map actions, let a fleet-position report expire and repeat with Fleet Command
disabled. Confirm new rewards notify without adding routine history cards.

Version is unchanged; include this in the pending 0.26.0 release. Keep #124 open
pending in-game acceptance. Project status was not edited; Projects tooling is
unavailable in this session.
