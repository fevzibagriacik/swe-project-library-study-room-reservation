#!/usr/bin/env bash
# Checks a running release: the API is healthy, the web client answers, and one seeded member
# logs in through the web client (nginx -> API -> database). Exit code 0 when all checks pass.
# The account is a synthetic test account from README.md.
#
#   docker compose -f docker-compose.release.yml up -d && bash scripts/release-check.sh
set -euo pipefail

API="${API_URL:-http://localhost:8080}"
WEB="${WEB_URL:-http://localhost:3000}"
EMAIL="ayse.yilmaz@library.test"
PASSWORD="member123"
JAR="$(mktemp)"
trap 'rm -f "$JAR"' EXIT

say() {
  echo "[release] $*"
  if [ -n "${GITHUB_STEP_SUMMARY:-}" ]; then echo "- $*" >> "$GITHUB_STEP_SUMMARY"; fi
}
fail() { say "FAILED: $*"; exit 1; }

healthy=no
for _ in $(seq 1 "${HEALTH_TRIES:-60}"); do
  if curl -fs "$API/actuator/health" 2> /dev/null | grep -q '"status":"UP"'; then healthy=yes; break; fi
  sleep 2
done
[ "$healthy" = yes ] || fail "health status is not UP"
say "health status: UP"

page="$(curl -fs --retry 10 --retry-delay 2 --retry-all-errors "$WEB/")" || fail "web client does not answer"
grep -q '<div id="root">' <<< "$page" || fail "web client page is not the React app"
say "web client answers"

curl -fs -c "$JAR" -o /dev/null "$WEB/api/auth/csrf" || fail "no CSRF token"
token="$(awk '$6 == "XSRF-TOKEN" { print $7 }' "$JAR")"
curl -fs -b "$JAR" -c "$JAR" -o /dev/null -H 'Content-Type: application/json' -H "X-XSRF-TOKEN: $token" \
  -d "{\"email\": \"$EMAIL\", \"password\": \"$PASSWORD\"}" "$WEB/api/auth/login" || fail "login rejected"
account="$(curl -fs -b "$JAR" "$WEB/api/auth/me")" || fail "no session after the login"
grep -q "\"$EMAIL\"" <<< "$account" || fail "the session belongs to another account"
say "login works: $EMAIL"
