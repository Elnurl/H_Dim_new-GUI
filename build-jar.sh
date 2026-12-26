#!/bin/sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
BUILD="$ROOT/build"
DIST="$ROOT/dist"
rm -rf "$BUILD"
mkdir -p "$BUILD/classes" "$DIST"
javac -encoding UTF-8 -d "$BUILD/classes" "$ROOT"/src/az/hdimension/*.java
cp -R "$ROOT"/resources/. "$BUILD/classes/"
printf 'Main-Class: az.hdimension.HDimensionApp\n' > "$BUILD/manifest.txt"
jar --create --file "$DIST/h-dimension.jar" --manifest "$BUILD/manifest.txt" -C "$BUILD/classes" .
echo "Hazirdir: $DIST/h-dimension.jar"
