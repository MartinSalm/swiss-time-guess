-- A nickname enters each day's leaderboard once, whatever its case. Earlier duplicates keep only their first game.
UPDATE game
SET nickname = NULL
WHERE nickname IS NOT NULL
  AND EXISTS (
      SELECT 1
      FROM game AS earlier_game
      WHERE earlier_game.challenge_date = game.challenge_date
        AND LOWER(earlier_game.nickname) = LOWER(game.nickname)
        AND (earlier_game.started_at, earlier_game.id) < (game.started_at, game.id)
  );

CREATE UNIQUE INDEX game_nickname_per_day_index ON game (challenge_date, LOWER(nickname)) WHERE nickname IS NOT NULL;
