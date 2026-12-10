#!/usr/bin/env bash
# Compiles src/ into "Superweapons Arsenal/jars/Superweapons.jar".
#
# Usage:  STARSECTOR_DIR=/path/to/Starsector ./build.sh
#
# STARSECTOR_DIR is the game's install folder (the one that contains "mods").
# LazyLib, MagicLib and GraphicsLib must be installed in its mods folder.
# Needs a JDK (javac + jar) on PATH. Starsector 0.98a runs on Java 17;
# JAVA_RELEASE defaults to 17 and can be overridden.
set -euo pipefail

: "${STARSECTOR_DIR:?Set STARSECTOR_DIR to your Starsector install folder}"
JAVA_RELEASE="${JAVA_RELEASE:-17}"

ROOT="$(cd "$(dirname "$0")" && pwd)"
MOD="$ROOT/Superweapons Arsenal"
OUT="$ROOT/build/classes"

# Game jars: starsector-core on Windows/Linux, Contents/Resources/Java on macOS.
CORE=""
for d in "$STARSECTOR_DIR/starsector-core" "$STARSECTOR_DIR/Contents/Resources/Java" "$STARSECTOR_DIR"; do
  if [ -f "$d/starfarer.api.jar" ]; then CORE="$d"; break; fi
done
[ -n "$CORE" ] || { echo "starfarer.api.jar not found under $STARSECTOR_DIR" >&2; exit 1; }

CP=""
for j in "$CORE"/*.jar "$STARSECTOR_DIR"/mods/*/jars/*.jar; do
  case "$j" in *Superweapons.jar) continue ;; esac
  [ -f "$j" ] && CP="$CP${CP:+:}$j"
done

rm -rf "$OUT" && mkdir -p "$OUT"
find "$ROOT/src" -name '*.java' > "$ROOT/build/sources.txt"
# -sourcepath keeps javac from compiling the .java files some library jars ship (GraphicsLib, LazyLib).
javac --release "$JAVA_RELEASE" -encoding UTF-8 -sourcepath "$ROOT/src" -cp "$CP" -d "$OUT" @"$ROOT/build/sources.txt"
mkdir -p "$MOD/jars"
jar cf "$MOD/jars/Superweapons.jar" -C "$OUT" .
echo "Built $MOD/jars/Superweapons.jar"
