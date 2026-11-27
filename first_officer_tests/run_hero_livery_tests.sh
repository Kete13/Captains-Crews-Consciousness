#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
: "${STARSECTOR_CORE:?Set STARSECTOR_CORE to the target game SDK}"
mod_classes="${MOD_CLASSES:-jars/HeroHulls.jar}"
cp="$mod_classes"
for dependency in "$STARSECTOR_CORE"/*.jar; do cp="$cp:$dependency"; done
test_classes=$(mktemp -d)
trap 'rm -rf "$test_classes"' EXIT HUP INT TERM
javac -Xlint:-options -source 8 -target 8 -cp "$cp" -d "$test_classes" \
 first_officer_tests/fixtures/org/magiclib/paintjobs/MagicPaintjobManager.java \
 first_officer_tests/fixtures/org/dark/shaders/util/TextureData.java first_officer_tests/HeroLiveryTests.java \
 first_officer_tests/HeroUpgradeMissionTests.java first_officer_tests/UpgradeLiveryTests.java
java -Dhero.runtime.jar="$mod_classes" -cp "$test_classes:$cp" legendaryhulls.HeroLiveryTests


java -cp "$test_classes:$cp" legendaryhulls.UpgradeLiveryTests
if [ -n "${MAGICLIB_JAR:-}" ]; then
 mkdir -p "$test_classes/real"
 real_cp="$MAGICLIB_JAR:${KOTLIN_JAR:-}:$cp"
 javac -implicit:none -sourcepath '' -Xlint:-options -source 8 -target 8 -cp "$real_cp" -d "$test_classes/real" first_officer_tests/MagicLibUnlockContractTests.java
 java -cp "$test_classes/real:$real_cp" legendaryhulls.MagicLibUnlockContractTests
fi
