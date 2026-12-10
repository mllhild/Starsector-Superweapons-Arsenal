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

# On Git Bash / MSYS the JDK is a Windows program: hand it C:/ style paths and a ';' separator,
# since paths inside the @sources file are not converted for it.
SEP=":"; topath() { printf '%s' "$1"; }
if command -v cygpath >/dev/null 2>&1; then SEP=";"; topath() { cygpath -m "$1"; }; fi

# Only the game and the three declared dependencies, so the build cannot pick up
# a class from some other installed mod that players will not have.
CP=""
for j in "$CORE"/*.jar "$STARSECTOR_DIR"/mods/*/jars/*.jar; do
  case "$j" in *Superweapons.jar) continue ;; esac
  case "$j" in "$CORE"/*|*/LazyLib/jars/*|*/MagicLib/jars/*|*/GraphicsLib/jars/*) ;; *) continue ;; esac
  [ -f "$j" ] && CP="$CP${CP:+$SEP}$(topath "$j")"
done

rm -rf "$OUT" && mkdir -p "$OUT"
find "$ROOT/src" -name '*.java' | while read -r f; do topath "$f"; echo; done > "$ROOT/build/sources.txt"
# -sourcepath keeps javac from compiling the .java files some library jars ship (GraphicsLib, LazyLib).
javac --release "$JAVA_RELEASE" -encoding UTF-8 -sourcepath "$(topath "$ROOT/src")" -cp "$CP" -d "$(topath "$OUT")" @"$(topath "$ROOT/build/sources.txt")"
mkdir -p "$MOD/jars"
jar cf "$(topath "$MOD/jars/Superweapons.jar")" -C "$(topath "$OUT")" .
echo "Built $MOD/jars/Superweapons.jar"
