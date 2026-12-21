#!/usr/bin/env bash
# Foreground server start: binds 0.0.0.0 on $PORT (default 8080) and stays up.
# POSIX-safe so it works under sh as well as bash.
set -eu
cd "$(dirname "$0")"

PORT="${PORT:-8080}"
export PORT

JAR=$(ls -S build/libs/*-all.jar 2>/dev/null | head -1 || true)
if [ -z "${JAR}" ]; then
  echo "[start] No built jar found — building it now (this is the slow path)."
  if [ -f gradlew ]; then
    sh ./gradlew --no-daemon --console=plain -q shadowJar
  else
    gradle --no-daemon --console=plain -q shadowJar
  fi
  JAR=$(ls -S build/libs/*-all.jar | head -1)
fi

mkdir -p data
echo "[start] listening on 0.0.0.0:${PORT} — Ukulele Orchestra Songbook"
exec java -jar "${JAR}"
