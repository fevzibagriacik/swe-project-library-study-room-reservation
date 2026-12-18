#!/usr/bin/env bash
# KAN-45, NFR-06 (SRS Section 7): data is kept after "docker compose down" and "up".
#
# 1. Creates 100 bookings through the API (20 seeded members, 5 days, 20 places a day).
# 2. Reads all places and accounts through the API, and for each booking checks that its place
#    is missing from the free place search of its hour (there is no booking list endpoint yet).
# 3. Runs "docker compose down" (the volume is kept) and "docker compose up -d".
# 4. Reads everything again and compares. Threshold: 100 % unchanged.
#
# Run from the repository root on a fresh volume ("docker compose down -v" first deletes it):
#   docker compose up -d --build && bash scripts/nfr06-restart-check.sh
# Needs curl and jq. Exit code 0 when the threshold is met.
# KAN-53: every account logs in once with POST /api/auth/login (CSRF token from GET /api/auth/csrf)
# and then uses its session cookie; sessions end with the restart, so staff logs in again after it.
set -euo pipefail

API="${API_URL:-http://localhost:8080}"
STAFF_EMAIL="manager@library.test"
STAFF_PASSWORD="staff123"
MEMBER_PASSWORD="member123"
BOOKINGS=100
MEMBERS=20
DAYS=$((BOOKINGS / MEMBERS))
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT

say() {
  echo "[NFR-06] $*"
  if [ -n "${GITHUB_STEP_SUMMARY:-}" ]; then echo "- $*" >> "$GITHUB_STEP_SUMMARY"; fi
}

wait_until_healthy() {
  for _ in $(seq 1 90); do
    if curl -fs "$API/actuator/health" | jq -e '.status == "UP"' > /dev/null 2>&1; then return 0; fi
    sleep 2
  done
  say "API not healthy after 180 s"
  exit 1
}

# CSRF token stored in a curl cookie jar (cookie jar columns: 6 = name, 7 = value).
xsrf() { awk '$6 == "XSRF-TOKEN" { print $7 }' "$1"; }

# login EMAIL PASSWORD JAR: one login; the session and CSRF cookies are kept in JAR.
login() {
  local email="$1" password="$2" jar="$3"
  rm -f "$jar"
  curl -fs -c "$jar" -o /dev/null "$API/api/auth/csrf"
  curl -fs -b "$jar" -c "$jar" -o /dev/null -H 'Content-Type: application/json' -H "X-XSRF-TOKEN: $(xsrf "$jar")" \
    -d "{\"email\": \"$email\", \"password\": \"$password\"}" "$API/api/auth/login"
}

STAFF_JAR="$WORK/staff.jar"

# Day offsets start at 2, so the dates stay inside the 14-day booking window in any time zone.
day() { jq -nr --argjson d "$1" 'now + 86400 * ($d + 2) | strftime("%Y-%m-%d")'; }

snapshot() {
  local out="$1"
  curl -fs -b "$STAFF_JAR" "$API/api/places" | jq -S 'sort_by(.id)' > "$out-places.json"
  curl -fs -b "$STAFF_JAR" "$API/api/users" | jq -S 'sort_by(.id)' > "$out-users.json"
  for d in $(seq 0 $((DAYS - 1))); do
    curl -fs -b "$STAFF_JAR" "$API/api/places/free?date=$(day "$d")&start=10:00&end=11:00" \
      | jq '[.[].id] | sort' > "$out-free-$d.json"
  done
}

# Bookings whose place is missing from the free list of its day and hour.
bookings_present() {
  local out="$1" present=0
  while read -r d place; do
    if ! jq -e --argjson p "$place" 'index($p) != null' "$out-free-$d.json" > /dev/null; then
      present=$((present + 1))
    fi
  done < "$WORK/created.txt"
  echo "$present"
}

say "API: $API"
wait_until_healthy

if [ "$(curl -s -o /dev/null -w '%{http_code}' "$API/actuator/health")" != "200" ]; then
  say "health endpoint is not open without login"
  exit 1
fi

login "$STAFF_EMAIL" "$STAFF_PASSWORD" "$STAFF_JAR"

# (while-read instead of mapfile: macOS ships bash 3.2)
member_emails=(); place_ids=()
while read -r line; do member_emails+=("$line"); done < <(curl -fs -b "$STAFF_JAR" "$API/api/users" \
  | jq -r '[.[] | select(.role == "MEMBER")] | sort_by(.id) | .[].email' | head -n "$MEMBERS")
while read -r line; do place_ids+=("$line"); done < <(curl -fs -b "$STAFF_JAR" "$API/api/places" \
  | jq -r 'sort_by(.id) | .[].id' | head -n "$MEMBERS")
if [ "${#member_emails[@]}" -lt "$MEMBERS" ] || [ "${#place_ids[@]}" -lt "$MEMBERS" ]; then
  say "not enough seeded members or places"
  exit 1
fi

for m in $(seq 0 $((MEMBERS - 1))); do
  login "${member_emails[$m]}" "$MEMBER_PASSWORD" "$WORK/member-$m.jar"
done

# One 1-hour booking per member and day, so no member rule (daily limit, one place at a time) rejects it.
: > "$WORK/created.txt"
created=0
for i in $(seq 0 $((BOOKINGS - 1))); do
  m=$((i % MEMBERS)); d=$((i / MEMBERS)); date="$(day "$d")"; place="${place_ids[$m]}"
  body="{\"placeId\": $place, \"start\": \"${date}T10:00:00\", \"end\": \"${date}T11:00:00\"}"
  jar="$WORK/member-$m.jar"
  code="$(curl -s -o "$WORK/response.json" -w '%{http_code}' -b "$jar" -H "X-XSRF-TOKEN: $(xsrf "$jar")" \
    -H 'Content-Type: application/json' -d "$body" "$API/api/bookings")"
  if [ "$code" = "201" ]; then
    created=$((created + 1))
    echo "$d $place" >> "$WORK/created.txt"
  else
    say "booking $i rejected with HTTP $code: $(cat "$WORK/response.json") (run on a fresh volume)"
  fi
done
say "bookings created through the API: $created of $BOOKINGS"
[ "$created" -eq "$BOOKINGS" ] || exit 1

snapshot "$WORK/before"
before_present="$(bookings_present "$WORK/before")"

say "docker compose down (volume kept) and up"
docker compose down
docker compose up -d
wait_until_healthy
login "$STAFF_EMAIL" "$STAFF_PASSWORD" "$STAFF_JAR"

snapshot "$WORK/after"
after_present="$(bookings_present "$WORK/after")"

places_total="$(jq length "$WORK/before-places.json")"
users_total="$(jq length "$WORK/before-users.json")"
places_same=$(jq -n --slurpfile a "$WORK/before-places.json" --slurpfile b "$WORK/after-places.json" \
  '[$a[0][] as $x | select($b[0] | index($x) != null)] | length')
users_same=$(jq -n --slurpfile a "$WORK/before-users.json" --slurpfile b "$WORK/after-users.json" \
  '[$a[0][] as $x | select($b[0] | index($x) != null)] | length')
free_same=0
for d in $(seq 0 $((DAYS - 1))); do
  cmp -s "$WORK/before-free-$d.json" "$WORK/after-free-$d.json" && free_same=$((free_same + 1))
done

say "places unchanged: $places_same of $places_total"
say "accounts unchanged: $users_same of $users_total"
say "bookings present before the restart: $before_present of $BOOKINGS; after: $after_present of $BOOKINGS"
say "free place lists of the booked hours unchanged: $free_same of $DAYS"

if [ "$places_same" -eq "$places_total" ] && [ "$users_same" -eq "$users_total" ] \
  && [ "$before_present" -eq "$BOOKINGS" ] && [ "$after_present" -eq "$BOOKINGS" ] && [ "$free_same" -eq "$DAYS" ]; then
  say "Result: met (threshold 100 %)"
else
  say "Result: NOT MET (threshold 100 %)"
  exit 1
fi
