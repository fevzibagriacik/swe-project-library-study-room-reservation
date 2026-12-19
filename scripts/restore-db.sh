#!/usr/bin/env bash
# KAN-60 (course guide Section 8): restores a backup made by scripts/backup-db.sh.
#
# 1. Stops the API.
# 2. Saves the current database as backups/pre-restore-YYYYMMDD-HHMMSS.db, so a wrong restore
#    can be undone with this script.
# 3. Puts the backup file in place of /data/app.db (owner: the API user) and starts the API.
# Everything written after the backup was made is lost (it is only in the pre-restore file).
#
# Run from any folder:  bash scripts/restore-db.sh backups/app-20261219-180000.db
set -euo pipefail

if [ $# -ne 1 ] || [ ! -f "$1" ]; then
  echo "usage: bash scripts/restore-db.sh BACKUP_FILE" >&2
  exit 2
fi
SRC_DIR="$(cd "$(dirname "$1")" && pwd)"
SRC_NAME="$(basename "$1")"
cd "$(dirname "$0")/.."

DIR="${BACKUP_DIR:-backups}"
mkdir -p "$DIR"
DIR="$(cd "$DIR" && pwd)"
SAVED="pre-restore-$(date +%Y%m%d-%H%M%S).db"

trap 'docker compose up -d --wait > /dev/null' EXIT

echo "[restore] stopping the API"
docker compose stop api
echo "[restore] saving the current database as $DIR/$SAVED and putting $SRC_NAME in place"
docker compose run --rm --no-deps --user root --entrypoint sh -v "$DIR:/backup" -v "$SRC_DIR:/restore:ro" api -c "
  set -e
  if [ -f /data/app.db ]; then cp /data/app.db /backup/$SAVED; fi
  rm -f /data/app.db-journal /data/app.db-wal /data/app.db-shm
  cp /restore/$SRC_NAME /data/app.db
  chown app:app /data/app.db
  sha256sum /data/app.db"
echo "[restore] starting the API"
docker compose up -d --wait
trap - EXIT
echo "[restore] done"
