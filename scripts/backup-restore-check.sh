#!/usr/bin/env bash
# KAN-60 (course guide Section 8): rehearses the backup and restore procedure end to end.
#
# 1. Makes 8 bookings through the API (4 seeded members, 2 days) and cancels one.
# 2. Reads the bookings of both days as staff (GET /api/bookings?date=), backs up with
#    scripts/backup-db.sh and makes one more booking, which the backup does not hold.
# 3. Loses the data on purpose: "docker compose down -v" deletes the volume; the API starts
#    on a new, seeded database without bookings.
# 4. Restores with scripts/restore-db.sh and reads the bookings again.
# Threshold: the bookings after the restore equal those before the backup (100 %), and the
# booking made after the backup is missing (it is lost, as the procedure says).
#
# Run from the repository root on a fresh volume; it deletes the volume of the project:
#   docker compose up -d --build --wait && bash scripts/backup-restore-check.sh
# Needs curl and jq (bodies are built in a variable first: bash 3.2 on macOS splits them otherwise).
# Exit code 0 when the threshold is met.
set -euo pipefail

API="${API_URL:-http://localhost:8080}"
STAFF_EMAIL="manager@library.test"
STAFF_PASSWORD="staff123"
MEMBER_PASSWORD="member123"
MEMBERS=4
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT

say() { echo "[backup-restore] $*"; }

xsrf() { awk '$6 == "XSRF-TOKEN" { print $7 }' "$1"; }

login() {
  local email="$1" password="$2" jar="$3"
  rm -f "$jar"
  curl -fs -c "$jar" -o /dev/null "$API/api/auth/csrf"
  curl -fs -b "$jar" -c "$jar" -o /dev/null -H 'Content-Type: application/json' -H "X-XSRF-TOKEN: $(xsrf "$jar")" \
    -d "{\"email\": \"$email\", \"password\": \"$password\"}" "$API/api/auth/login"
}

# post JAR URL [BODY]: prints the response body; fails on an HTTP error.
post() {
  curl -fs -b "$1" -H "X-XSRF-TOKEN: $(xsrf "$1")" -H 'Content-Type: application/json' -d "${3:-}" "$API$2"
}

day() { jq -nr --argjson d "$1" 'now + 86400 * ($d + 2) | strftime("%Y-%m-%d")'; }

STAFF_JAR="$WORK/staff.jar"

snapshot() {
  for d in 0 1; do curl -fs -b "$STAFF_JAR" "$API/api/bookings?date=$(day "$d")"; done | jq -s -S 'add | sort_by(.id)' > "$1"
}

login "$STAFF_EMAIL" "$STAFF_PASSWORD" "$STAFF_JAR"
if [ "$(curl -fs -b "$STAFF_JAR" "$API/api/bookings?date=$(day 0)" | jq length)" != "0" ]; then
  say "run on a fresh volume: there are bookings already"
  exit 1
fi

emails=(); places=()
while read -r line; do emails+=("$line"); done < <(curl -fs -b "$STAFF_JAR" "$API/api/users" \
  | jq -r '[.[] | select(.role == "MEMBER")] | sort_by(.id) | .[].email' | head -n "$MEMBERS")
while read -r line; do places+=("$line"); done < <(curl -fs -b "$STAFF_JAR" "$API/api/places" \
  | jq -r 'sort_by(.id) | .[].id' | head -n "$MEMBERS")

ids=()
for m in $(seq 0 $((MEMBERS - 1))); do
  login "${emails[$m]}" "$MEMBER_PASSWORD" "$WORK/m$m.jar"
  for d in 0 1; do
    body="{\"placeId\": ${places[$m]}, \"start\": \"$(day "$d")T10:00:00\", \"end\": \"$(day "$d")T11:00:00\"}"
    ids+=("$(post "$WORK/m$m.jar" /api/bookings "$body" | jq .id)")
  done
done
post "$WORK/m0.jar" "/api/bookings/${ids[0]}/cancel" > /dev/null
snapshot "$WORK/before.json"
say "bookings before the backup: $(jq length "$WORK/before.json") ($(jq '[.[] | select(.state == "CANCELLED")] | length' "$WORK/before.json") cancelled)"

t0=$(date +%s)
bash scripts/backup-db.sh | tee "$WORK/backup.log"
backup_file="$(sed -n 's/^\[backup\] done: //p' "$WORK/backup.log")"
say "backup took $(( $(date +%s) - t0 )) s"

# Sessions end when the API stops (KAN-53), so the member logs in again.
login "${emails[1]}" "$MEMBER_PASSWORD" "$WORK/m1.jar"
body="{\"placeId\": ${places[1]}, \"start\": \"$(day 0)T13:00:00\", \"end\": \"$(day 0)T14:00:00\"}"
late_id="$(post "$WORK/m1.jar" /api/bookings "$body" | jq .id)"
say "booking $late_id made after the backup"

say "losing the data on purpose: docker compose down -v, then up"
docker compose down -v
docker compose up -d --wait
login "$STAFF_EMAIL" "$STAFF_PASSWORD" "$STAFF_JAR"
snapshot "$WORK/lost.json"
say "bookings after the loss: $(jq length "$WORK/lost.json")"

t0=$(date +%s)
bash scripts/restore-db.sh "$backup_file"
say "restore took $(( $(date +%s) - t0 )) s"
login "$STAFF_EMAIL" "$STAFF_PASSWORD" "$STAFF_JAR"
snapshot "$WORK/after.json"

total="$(jq length "$WORK/before.json")"
same=$(jq -n --slurpfile a "$WORK/before.json" --slurpfile b "$WORK/after.json" \
  '[$a[0][] as $x | select($b[0] | index($x) != null)] | length')
after_total="$(jq length "$WORK/after.json")"
late_present="$(jq --argjson id "$late_id" '[.[] | select(.id == $id)] | length' "$WORK/after.json")"
say "bookings unchanged after the restore: $same of $total (after the restore: $after_total)"
say "booking made after the backup present: $late_present (expected 0: lost)"

if [ "$same" -eq "$total" ] && [ "$after_total" -eq "$total" ] && [ "$late_present" -eq 0 ]; then
  say "Result: met"
else
  say "Result: NOT MET"
  exit 1
fi
