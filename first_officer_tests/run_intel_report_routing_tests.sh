#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
: "${STARSECTOR_CORE:?Set STARSECTOR_CORE to your starsector-core folder}"
LUNALIB_JAR="${LUNALIB_JAR:-$STARSECTOR_CORE/../mods/LunaLib/jars/LunaLib.jar}"
test_classes=$(mktemp -d)
trap 'rm -rf "$test_classes"' EXIT HUP INT TERM
cp="jars/HeroHulls.jar:$LUNALIB_JAR"
for dependency in "$STARSECTOR_CORE"/*.jar; do cp="$cp:$dependency"; done
javac -implicit:none -sourcepath '' -Xlint:-options -source 8 -target 8 -cp "$cp" -d "$test_classes" \
 src/kete/fo/CrewBoard.java src/kete/fo/CrewIntelView.java src/kete/fo/PoiIntel.java src/kete/fo/CrewHub.java src/kete/fo/CrewRosterView.java \
 src/kete/fo/OfficerEvents.java src/kete/fo/DossierCrew.java \
 src/kete/fo/DossierDiscoveryIntel.java src/kete/fo/DossierNotice.java src/kete/fo/OfficerEventIntel.java \
 first_officer_tests/BridgeCrewTests.java first_officer_tests/NamedCrewTests.java \
 first_officer_tests/DossierCoreTests.java first_officer_tests/DossierRecruitmentTests.java \
 first_officer_tests/CrewHubTests.java first_officer_tests/IntelReportRoutingTests.java \
 first_officer_tests/RefitIntegrationTests.java first_officer_tests/RoadmapTests.java \
 first_officer_tests/ShipPortraitTests.java first_officer_tests/SkillEventTests.java \
 first_officer_tests/HistoryRetentionTests.java first_officer_tests/RecruitmentPaneInputTests.java first_officer_tests/NativeUpgradeCallbackTests.java
# Modern JDK module opens for the game's old XStream can be passed here, test-only.
for suite in NativeUpgradeCallbackTests RecruitmentPaneInputTests IntelReportRoutingTests CrewHubTests SkillEventTests HistoryRetentionTests; do
 java ${INTEL_TEST_JAVA_OPTS:-} -cp "$test_classes:$cp" "kete.fo.$suite"
done
