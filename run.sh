#!/bin/sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
OUT="$ROOT/out"
mkdir -p "$OUT"
javac -encoding UTF-8 -d "$OUT" "$ROOT"/src/az/hdimension/*.java
cp -R "$ROOT"/resources/. "$OUT"/
exec java -cp "$OUT" az.hdimension.HDimensionApp
