-- Players who won the Schlussgang of Lutte suisse, on the same domain, show an oak-leaf badge on the leaderboard.
ALTER TABLE game ADD COLUMN lutte_suisse_champion BOOLEAN NOT NULL DEFAULT FALSE;
