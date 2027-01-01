package ch.swisstimeguess.repository;

import ch.swisstimeguess.model.Game;
import ch.swisstimeguess.model.Place;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class GameRepository {

	private static final String SELECT_GAME = """
			SELECT game.id AS game_id, game.challenge_date, game.nickname,
			       place.id, place.name, place.easting, place.northing
			FROM game
			JOIN challenge ON challenge.challenge_date = game.challenge_date
			JOIN place ON place.id = challenge.place_id
			WHERE game.id = ?
			""";

	private static final String SELECT_GUESSES = """
			SELECT place.id, place.name, place.easting, place.northing
			FROM guess
			JOIN place ON place.id = guess.place_id
			WHERE guess.game_id = ?
			ORDER BY guess.attempt
			""";

	private final JdbcTemplate jdbcTemplate;

	public GameRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public void create(UUID gameId, LocalDate challengeDate, Instant startedAt) {
		jdbcTemplate.update("INSERT INTO game (id, challenge_date, started_at) VALUES (?, ?, ?)",
				gameId, challengeDate, Timestamp.from(startedAt));
	}

	public Optional<Game> findById(UUID gameId) {
		return find(SELECT_GAME, gameId);
	}

	public Optional<Game> findByIdForUpdate(UUID gameId) {
		return find(SELECT_GAME + " FOR UPDATE OF game", gameId);
	}

	public void addGuess(UUID gameId, int attempt, int placeId, Instant guessedAt) {
		jdbcTemplate.update("INSERT INTO guess (game_id, attempt, place_id, guessed_at) VALUES (?, ?, ?, ?)",
				gameId, attempt, placeId, Timestamp.from(guessedAt));
	}

	public boolean isNicknameTaken(LocalDate challengeDate, String nickname) {
		return Boolean.TRUE.equals(jdbcTemplate.queryForObject(
				"SELECT EXISTS (SELECT 1 FROM game WHERE challenge_date = ? AND LOWER(nickname) = LOWER(?))",
				Boolean.class, challengeDate, nickname));
	}

	public void saveNickname(UUID gameId, String nickname, boolean lutteSuisseChampion) {
		jdbcTemplate.update("UPDATE game SET nickname = ?, lutte_suisse_champion = ? WHERE id = ?",
				nickname, lutteSuisseChampion, gameId);
	}

	private Optional<Game> find(String gameQuery, UUID gameId) {
		return jdbcTemplate.query(gameQuery, (row, rowNumber) -> new Game(
				row.getObject("game_id", UUID.class),
				row.getObject("challenge_date", LocalDate.class),
				PlaceRepository.PLACE_MAPPER.mapRow(row, rowNumber),
				findGuesses(gameId),
				row.getString("nickname")), gameId)
				.stream()
				.findFirst();
	}

	private List<Place> findGuesses(UUID gameId) {
		return jdbcTemplate.query(SELECT_GUESSES, PlaceRepository.PLACE_MAPPER, gameId);
	}

}
