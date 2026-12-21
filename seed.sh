#!/usr/bin/env bash
# Runs the idempotent demo-data seeder and exits. Never binds the HTTP port.
# POSIX-safe so it works under sh as well as bash.
set -eu
cd "$(dirname "$0")"

JAR=$(ls -S build/libs/*-all.jar 2>/dev/null | head -1 || true)
if [ -z "${JAR}" ]; then
  echo "[seed] No built jar found. Run 'sh install.sh' first." >&2
  exit 1
fi

mkdir -p data
exec java -cp "${JAR}" club.ukulele.songbook.seed.SeedMain
