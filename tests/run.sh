#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/.."
d=$(mktemp -d); trap 'rm -rf "$d"' EXIT
javac -encoding UTF-8 -d "$d" app/src/main/java/com/ryu/frogsfate/Game.java tests/GameTest.java
java -cp "$d" com.ryu.frogsfate.GameTest
