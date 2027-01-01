package ch.swisstimeguess.service;

import ch.swisstimeguess.exception.ChallengeNotFoundException;
import ch.swisstimeguess.exception.GameNotFoundException;
import ch.swisstimeguess.exception.GameRuleException;
import ch.swisstimeguess.exception.NicknameTakenException;
import ch.swisstimeguess.exception.PhotoNotAvailableException;
import ch.swisstimeguess.exception.UnknownPlaceException;
import ch.swisstimeguess.model.Game;
import ch.swisstimeguess.model.Place;
import ch.swisstimeguess.repository.ChallengeRepository;
import ch.swisstimeguess.repository.GameRepository;
import ch.swisstimeguess.repository.PhotoRepository;
import ch.swisstimeguess.repository.PlaceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class GameService {

	private final GameRepository gameRepository;
	private final ChallengeRepository challengeRepository;
	private final PlaceRepository placeRepository;
	private final PhotoRepository photoRepository;
	private final Clock clock;

	public GameService(GameRepository gameRepository, ChallengeRepository challengeRepository,
			PlaceRepository placeRepository, PhotoRepository photoRepository, Clock clock) {
		this.gameRepository = gameRepository;
		this.challengeRepository = challengeRepository;
		this.placeRepository = placeRepository;
		this.photoRepository = photoRepository;
		this.clock = clock;
	}

	@Transactional
	public Game start() {
		LocalDate today = LocalDate.now(clock);
		if (!challengeRepository.existsOn(today)) {
			throw new ChallengeNotFoundException(today);
		}
		UUID gameId = UUID.randomUUID();
		gameRepository.create(gameId, today, clock.instant());
		return find(gameId);
	}

	public Game find(UUID gameId) {
		return gameRepository.findById(gameId).orElseThrow(() -> new GameNotFoundException(gameId));
	}

	@Transactional
	public Game guess(UUID gameId, int placeId) {
		Game game = findForUpdate(gameId);
		Place guessedPlace = placeRepository.findById(placeId).orElseThrow(() -> new UnknownPlaceException(placeId));
		if (game.isOver()) {
			throw new GameRuleException("The game is over");
		}
		if (game.guesses().contains(guessedPlace)) {
			throw new GameRuleException(guessedPlace.name() + " was already guessed");
		}
		gameRepository.addGuess(gameId, game.guesses().size() + 1, placeId, clock.instant());
		return find(gameId);
	}

	@Transactional
	public Game publishScore(UUID gameId, String nickname, boolean lutteSuisseChampion) {
		Game game = findForUpdate(gameId);
		if (!game.isOver()) {
			throw new GameRuleException("Only a finished game enters the leaderboard");
		}
		if (game.nickname() != null) {
			throw new GameRuleException("The score is already published");
		}
		String strippedNickname = nickname.strip();
		if (gameRepository.isNicknameTaken(game.challengeDate(), strippedNickname)) {
			throw new NicknameTakenException(strippedNickname);
		}
		gameRepository.saveNickname(gameId, strippedNickname, lutteSuisseChampion);
		return find(gameId);
	}

	public List<Integer> revealedYears(Game game) {
		return photoRepository.findYears(game.answer().id())
				.stream()
				.limit(game.revealedPhotoCount())
				.toList();
	}

	public byte[] revealedPhoto(UUID gameId, int position) {
		Game game = find(gameId);
		if (position > game.revealedPhotoCount()) {
			throw new PhotoNotAvailableException(gameId, position);
		}
		return photoRepository.findImage(game.answer().id(), position)
				.orElseThrow(() -> new PhotoNotAvailableException(gameId, position));
	}

	private Game findForUpdate(UUID gameId) {
		return gameRepository.findByIdForUpdate(gameId).orElseThrow(() -> new GameNotFoundException(gameId));
	}

}
