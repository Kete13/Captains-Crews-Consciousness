#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
: "${STARSECTOR_CORE:?Set STARSECTOR_CORE to your starsector-core folder}"
LUNALIB_JAR="${LUNALIB_JAR:-$STARSECTOR_CORE/../mods/LunaLib/jars/LunaLib.jar}"
mod_classes="${MOD_CLASSES:-jars/HeroHulls.jar}"
test_classes=$(mktemp -d)
trap 'rm -rf "$test_classes"' EXIT HUP INT TERM
cp="$mod_classes:$LUNALIB_JAR"
for dependency in "$STARSECTOR_CORE"/*.jar; do cp="$cp:$dependency"; done
javac -proc:none -implicit:none -sourcepath '' -Xlint:-options -source 8 -target 8 -cp "$cp" -d "$test_classes" first_officer_tests/NinthThroneArcTests.java
java -cp "$test_classes:$cp" legendaryhulls.NinthThroneArcTests
