package ch.swisstimeguess.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public class ChallengeRepository {

	private static final String INSERT_LEAST_RECENTLY_USED_PLACE = """
			INSERT INTO challenge (challenge_date, place_id)
			SELECT ?, photo_framing.place_id
			FROM photo_framing
			LEFT JOIN challenge ON challenge.place_id = photo_framing.place_id
			WHERE NOT EXISTS (SELECT 1 FROM photo
			                  WHERE photo.place_id = photo_framing.place_id AND photo.image IS NULL)
			GROUP BY photo_framing.place_id
			ORDER BY MAX(challenge.challenge_date) NULLS FIRST, random()
			LIMIT 1
			ON CONFLICT (challenge_date) DO NOTHING
			""";

	private final JdbcTemplate jdbcTemplate;

	public ChallengeRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public boolean existsOn(LocalDate date) {
		return Boolean.TRUE.equals(jdbcTemplate.queryForObject(
				"SELECT EXISTS (SELECT 1 FROM challenge WHERE challenge_date = ?)", Boolean.class, date));
	}

	public void createIfMissing(LocalDate date) {
		jdbcTemplate.update(INSERT_LEAST_RECENTLY_USED_PLACE, date);
	}

}
