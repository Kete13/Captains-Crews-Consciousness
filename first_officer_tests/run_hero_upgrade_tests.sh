#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
: "${STARSECTOR_CORE:?Set STARSECTOR_CORE to your starsector-core API/dependency directory}"
LUNALIB_JAR="${LUNALIB_JAR:-$STARSECTOR_CORE/../mods/LunaLib/jars/LunaLib.jar}"
test_classes=$(mktemp -d)
trap 'rm -rf "$test_classes"' EXIT HUP INT TERM
cp="jars/HeroHulls.jar:$LUNALIB_JAR"
for dependency in "$STARSECTOR_CORE"/*.jar; do cp="$cp:$dependency"; done
javac -implicit:none -sourcepath '' -Xlint:-options -source 8 -target 8 -cp "$cp" -d "$test_classes" \
 src/legendaryhulls/HeroUpgrade*.java src/legendaryhulls/DonorHulls.java src/legendaryhulls/HullFamilies.java src/legendaryhulls/LegendRecruitment.java \
 src/legendaryhulls/HeroPlugin.java src/legendaryhulls/HeroCampaign.java \
 src/kete/fo/CrewIntelView.java src/kete/fo/CrewBoard.java \
 first_officer_tests/HeroUpgradeProgressTests.java \
 first_officer_tests/DonorHullTests.java \
 first_officer_tests/HeroUpgradeMissionTests.java \
 first_officer_tests/HeroUpgradeIntelTests.java \
 first_officer_tests/HeroUpgradeSaveTests.java
java -cp "$test_classes:$cp" legendaryhulls.DonorHullTests
java -cp "$test_classes:$cp" legendaryhulls.HeroUpgradeProgressTests
java -cp "$test_classes:$cp" legendaryhulls.HeroUpgradeMissionTests
java -cp "$test_classes:$cp" legendaryhulls.HeroUpgradeIntelTests
# On JDK 17+ this old game XStream needs --add-opens for the serializer test.
# The game itself uses its supported Java runtime; do not change game VM flags.
java ${HERO_UPGRADE_TEST_JAVA_OPTS:-} -cp "$test_classes:$cp" legendaryhulls.HeroUpgradeSaveTests
