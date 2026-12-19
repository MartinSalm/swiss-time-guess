#!/usr/bin/env bash
# Local only: erases every game and makes the place played least recently today's challenge.
set -euo pipefail
cd "$(dirname "$0")/.."

docker compose exec -T postgres sh -c 'psql -q -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB"' <<'SQL'
BEGIN;
TRUNCATE guess, game;
DELETE FROM challenge WHERE challenge_date > (now() AT TIME ZONE 'Europe/Zurich')::date;
-- Today becomes yesterday, and so on. Two steps, because dates must stay unique while rows are updated.
UPDATE challenge SET challenge_date = challenge_date - 10000;
UPDATE challenge SET challenge_date = challenge_date + 9999;
COMMIT;
SQL
docker compose run --rm --no-deps schedule-challenges > /dev/null
echo "New challenge ready: reload http://localhost:8000"
