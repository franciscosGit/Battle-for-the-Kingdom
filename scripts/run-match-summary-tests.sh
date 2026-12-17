#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
BUILD_DIR=$(mktemp -d)
trap 'rm -rf "$BUILD_DIR"' EXIT
javac -d "$BUILD_DIR" src/model/*.java src/exception/*.java src/service/*.java src/app/Main.java src/app/ConsoleGame.java tests/MatchSummaryTest.java
java -cp "$BUILD_DIR" MatchSummaryTest
printf 'summary\nend\nsummary\nquit\n' | java -cp "$BUILD_DIR" app.Main > "$BUILD_DIR/console.out"
grep -q 'Match summary | Turn 1' "$BUILD_DIR/console.out"
grep -q 'Match summary | Turn 2' "$BUILD_DIR/console.out"
grep -q 'Player 1: 3/3 units remaining' "$BUILD_DIR/console.out"
grep -q 'Player 2: 3/3 units remaining' "$BUILD_DIR/console.out"
echo 'PASS: Console summary command and turn number'
