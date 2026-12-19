package ch.swisstimeguess.repository;

import ch.swisstimeguess.model.LeaderboardEntry;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public class LeaderboardRepository {

	private static final String BEST_GAMES_QUERY = """
			SELECT game.nickname,
			       COUNT(*) AS attempts,
			       EXTRACT(EPOCH FROM MAX(guess.guessed_at) - game.started_at)::BIGINT AS duration_seconds
			FROM game
			JOIN guess ON guess.game_id = game.id
			WHERE game.challenge_date = ? AND game.nickname IS NOT NULL
			GROUP BY game.id
			ORDER BY attempts, MAX(guess.guessed_at) - game.started_at
			LIMIT ?
			""";

	private final JdbcTemplate jdbcTemplate;

	public LeaderboardRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public List<LeaderboardEntry> findBest(LocalDate challengeDate, int limit) {
		return jdbcTemplate.query(BEST_GAMES_QUERY, (row, rowNumber) -> new LeaderboardEntry(
				row.getString("nickname"),
				row.getInt("attempts"),
				row.getLong("duration_seconds")), challengeDate, limit);
	}

}
