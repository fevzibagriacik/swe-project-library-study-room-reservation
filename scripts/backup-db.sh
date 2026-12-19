#!/usr/bin/env bash
# KAN-60 (course guide Section 8): backs up the SQLite database of the Docker Compose deployment.
#
# Stops the API for a moment (no write can happen during the copy), copies /data/app.db from the
# volume db-data to backups/app-YYYYMMDD-HHMMSS.db, prints its SHA-256 and starts the API again.
# The web client shows errors while the API is stopped (a few seconds plus the API start time).
#
# Run from any folder:  bash scripts/backup-db.sh
# Other folder:         BACKUP_DIR=/path/to/folder bash scripts/backup-db.sh
# Restore with scripts/restore-db.sh. Backup files hold personal data: keep them out of Git.
set -euo pipefail
cd "$(dirname "$0")/.."

DIR="${BACKUP_DIR:-backups}"
mkdir -p "$DIR"
DIR="$(cd "$DIR" && pwd)"
NAME="app-$(date +%Y%m%d-%H%M%S).db"

# The API is started again even if the copy fails.
trap 'docker compose up -d --wait > /dev/null' EXIT

echo "[backup] stopping the API"
docker compose stop api
echo "[backup] copying /data/app.db to $DIR/$NAME"
docker compose run --rm --no-deps --user root --entrypoint sh -v "$DIR:/backup" api \
  -c "test -f /data/app.db && cp /data/app.db /backup/$NAME && sha256sum /backup/$NAME"
echo "[backup] starting the API"
docker compose up -d --wait
trap - EXIT
echo "[backup] done: $DIR/$NAME"
