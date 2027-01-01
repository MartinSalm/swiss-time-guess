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
			       game.lutte_suisse_champion,
			       BOOL_OR(guess.place_id = challenge.place_id) AS won,
			       COUNT(*) AS attempts,
			       ROUND(MIN(SQRT(POWER(guessed.easting - answer.easting, 2)
			                    + POWER(guessed.northing - answer.northing, 2))) / 1000)::BIGINT AS closest_distance_km,
			       EXTRACT(EPOCH FROM MAX(guess.guessed_at) - game.started_at)::BIGINT AS duration_seconds
			FROM game
			JOIN challenge ON challenge.challenge_date = game.challenge_date
			JOIN place AS answer ON answer.id = challenge.place_id
			JOIN guess ON guess.game_id = game.id
			JOIN place AS guessed ON guessed.id = guess.place_id
			WHERE game.challenge_date = ? AND game.nickname IS NOT NULL
			GROUP BY game.id
			ORDER BY won DESC, attempts, closest_distance_km, MAX(guess.guessed_at) - game.started_at
			LIMIT ?
			""";

	private final JdbcTemplate jdbcTemplate;

	public LeaderboardRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public List<LeaderboardEntry> findBest(LocalDate challengeDate, int limit) {
		return jdbcTemplate.query(BEST_GAMES_QUERY, (row, rowNumber) -> new LeaderboardEntry(
				row.getString("nickname"),
				row.getBoolean("won"),
				row.getInt("attempts"),
				row.getLong("closest_distance_km"),
				row.getLong("duration_seconds"),
				row.getBoolean("lutte_suisse_champion")), challengeDate, limit);
	}

}
