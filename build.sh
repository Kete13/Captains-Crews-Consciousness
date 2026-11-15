#!/bin/sh
# Clean build of HeroHulls.jar. Usage: STARSECTOR_CORE=/path/to/starsector-core ./build.sh
set -e
cd "$(dirname "$0")"
[ -n "$STARSECTOR_CORE" ] || { echo "Set STARSECTOR_CORE to your starsector-core folder"; exit 1; }
LUNALIB_JAR="${LUNALIB_JAR:-$STARSECTOR_CORE/../mods/LunaLib/jars/LunaLib.jar}"
[ -f "$LUNALIB_JAR" ] || { echo "Set LUNALIB_JAR to your LunaLib.jar path for compilation"; exit 1; }
rm -rf build jars/HeroHulls.jar
mkdir -p build/classes jars
find src -name '*.java' > build/sources.txt
javac -Xlint:-options -source 8 -target 8 -cp "$STARSECTOR_CORE/*:$LUNALIB_JAR" -d build/classes @build/sources.txt
jar cf jars/HeroHulls.jar -C build/classes .
rm -rf build
echo "Built jars/HeroHulls.jar"
