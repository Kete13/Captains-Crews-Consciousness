#!/bin/sh
# Clean build of HeroHulls.jar. Usage: STARSECTOR_CORE=/path/to/starsector-core ./build.sh
set -e
cd "$(dirname "$0")"
[ -n "$STARSECTOR_CORE" ] || { echo "Set STARSECTOR_CORE to your starsector-core folder"; exit 1; }
LUNALIB_JAR="${LUNALIB_JAR:-$STARSECTOR_CORE/../mods/LunaLib/jars/LunaLib.jar}"
[ -f "$LUNALIB_JAR" ] || { echo "Set LUNALIB_JAR to your LunaLib.jar path for compilation"; exit 1; }
# Optional at runtime; public API jars are required to compile the isolated adapters.
MAGICLIB_JAR="${MAGICLIB_JAR:-$STARSECTOR_CORE/../mods/MagicLib/jars/MagicLib.jar}"
GRAPHICSLIB_JAR="${GRAPHICSLIB_JAR:-$STARSECTOR_CORE/../mods/GraphicsLib/jars/GraphicsLib.jar}"
[ -f "$MAGICLIB_JAR" ] || { echo "Set MAGICLIB_JAR to your MagicLib.jar path for compilation"; exit 1; }
[ -f "$GRAPHICSLIB_JAR" ] || { echo "Set GRAPHICSLIB_JAR to your GraphicsLib.jar path for compilation"; exit 1; }
rm -rf build jars/HeroHulls.jar
mkdir -p build/classes jars
find src -name '*.java' > build/sources.txt
javac -Xlint:-options -source 8 -target 8 -sourcepath src -cp "$STARSECTOR_CORE/*:$LUNALIB_JAR:$MAGICLIB_JAR:$GRAPHICSLIB_JAR" -d build/classes @build/sources.txt
jar cf jars/HeroHulls.jar -C build/classes .
rm -rf build
echo "Built jars/HeroHulls.jar"

