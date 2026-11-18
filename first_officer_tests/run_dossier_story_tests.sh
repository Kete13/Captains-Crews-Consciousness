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
  first_officer_tests/DossierCoreTests.java first_officer_tests/DossierRecruitmentTests.java \
  first_officer_tests/DossierStoryTests.java first_officer_tests/CrewHubTests.java \
  first_officer_tests/BarSaveSerializationTests.java
for suite in DossierStoryTests DossierCoreTests DossierRecruitmentTests CrewHubTests BarSaveSerializationTests; do
  java -cp "$test_classes:$cp" "kete.fo.$suite"
done
