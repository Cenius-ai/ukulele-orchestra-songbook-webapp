#!/usr/bin/env bash
# Installs, builds and seeds the Ukulele Orchestra Songbook. Never starts the server.
# POSIX-safe so it works under sh as well as bash.
set -eu
cd "$(dirname "$0")"

GRADLE_OPTS="${GRADLE_OPTS:--Xmx1g}"
export GRADLE_OPTS

if [ -f gradlew ]; then
  GRADLE="sh ./gradlew"
elif command -v gradle >/dev/null 2>&1; then
  GRADLE="gradle"
else
  echo "[install] No Gradle wrapper and no system Gradle found. Install Gradle 8.x or restore gradlew." >&2
  exit 1
fi

mkdir -p data

echo "[install] Resolving dependencies and building the runnable jar"
$GRADLE --no-daemon --console=plain -q shadowJar

JAR=$(ls -S build/libs/*-all.jar 2>/dev/null | head -1 || true)
if [ -z "${JAR}" ]; then
  echo "[install] Build finished but no *-all.jar was produced." >&2
  exit 1
fi
echo "[install] Built ${JAR}"

echo "[install] Creating the H2 schema and seeding the demo songbook"
sh ./seed.sh

echo "[install] Done. Start the app with: sh start.sh"
