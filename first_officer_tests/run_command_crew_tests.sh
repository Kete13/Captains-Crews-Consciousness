#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
: "${STARSECTOR_CORE:?Set STARSECTOR_CORE to your starsector-core folder}"
LUNALIB_JAR="${LUNALIB_JAR:-$STARSECTOR_CORE/../mods/LunaLib/jars/LunaLib.jar}"
[ -f jars/HeroHulls.jar ] || { echo 'Build the mod with build.sh first'; exit 1; }
test_classes=$(mktemp -d)
trap 'rm -rf "$test_classes"' EXIT HUP INT TERM
cp="jars/HeroHulls.jar"
for dependency in "$STARSECTOR_CORE"/*.jar; do cp="$cp:$dependency"; done
cp="$cp:$LUNALIB_JAR"
javac -Xlint:-options -source 8 -target 8 -cp "$cp" -d "$test_classes" \
  first_officer_tests/BridgeCrewTests.java first_officer_tests/NamedCrewTests.java \
  first_officer_tests/FamiliarityTests.java first_officer_tests/NpcCrewTests.java \
  first_officer_tests/FamiliarityCampaignTests.java first_officer_tests/CampaignSyncWorkTests.java \
  first_officer_tests/FamiliarityTierTests.java \
  first_officer_tests/CaptainCrewTests.java first_officer_tests/CommandCrewTerminologyTests.java \
  first_officer_tests/ShipPortraitTests.java \
  first_officer_tests/NpcCrewCountTests.java first_officer_tests/CombatCrewPipTests.java first_officer_tests/GroupPortraitTests.java first_officer_tests/RoleExpansionTests.java first_officer_tests/RefitIntegrationTests.java first_officer_tests/CrewBonusSummaryTests.java first_officer_tests/AiSubroutineTests.java
for suite in GroupPortraitTests NpcCrewCountTests CombatCrewPipTests CrewBonusSummaryTests RoleExpansionTests CaptainCrewTests CommandCrewTerminologyTests ShipPortraitTests FamiliarityCampaignTests FamiliarityTests NpcCrewTests CampaignSyncWorkTests FamiliarityTierTests AiSubroutineTests; do
  java -cp "$test_classes:$cp" "kete.fo.$suite"
done

