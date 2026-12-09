#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/.."
d=$(mktemp -d); trap 'rm -rf "$d"' EXIT
javac -encoding UTF-8 -d "$d" app/src/main/java/com/ryu/frogsfate/Game.java tests/GameTest.java app/src/main/java/com/ryu/frogsfate/HopMotion.java app/src/main/java/com/ryu/frogsfate/SceneScore.java tests/MotionScoreTest.java app/src/main/java/com/ryu/frogsfate/Arena.java tests/ArenaTest.java app/src/main/java/com/ryu/frogsfate/ArenaReport.java app/src/main/java/com/ryu/frogsfate/ArenaSeries.java tests/ArenaReportTest.java app/src/main/java/com/ryu/frogsfate/TitleMotion.java tests/TitleMotionTest.java app/src/main/java/com/ryu/frogsfate/HeroRigMotion.java tests/HeroRigMotionTest.java tests/ArenaRebuildTest.java app/src/main/java/com/ryu/frogsfate/BoardViewport.java tests/BoardViewportTest.java tests/ArenaItemTest.java
java -cp "$d" com.ryu.frogsfate.GameTest

java -cp "$d" com.ryu.frogsfate.MotionScoreTest

java -cp "$d" com.ryu.frogsfate.ArenaTest

java -cp "$d" com.ryu.frogsfate.ArenaReportTest

java -cp "$d" com.ryu.frogsfate.TitleMotionTest

java -cp "$d" com.ryu.frogsfate.HeroRigMotionTest

java -cp "$d" com.ryu.frogsfate.ArenaRebuildTest

java -cp "$d" com.ryu.frogsfate.BoardViewportTest

java -cp "$d" com.ryu.frogsfate.ArenaItemTest
