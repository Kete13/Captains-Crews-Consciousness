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
 src/legendaryhulls/HeroLiveries.java src/legendaryhulls/HeroCampaign.java src/legendaryhulls/LegendState.java \
 first_officer_tests/fixtures/org/magiclib/paintjobs/MagicPaintjobManager.java \
 first_officer_tests/fixtures/org/dark/shaders/util/TextureData.java first_officer_tests/HeroLiveryTests.java
java -cp "$test_classes:$cp" legendaryhulls.HeroLiveryTests
