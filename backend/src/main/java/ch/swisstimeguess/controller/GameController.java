package ch.swisstimeguess.controller;

import ch.swisstimeguess.dto.GameResponse;
import ch.swisstimeguess.dto.GuessRequest;
import ch.swisstimeguess.dto.ScoreRequest;
import ch.swisstimeguess.model.Game;
import ch.swisstimeguess.service.GameService;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.UUID;

@RestController
@RequestMapping("/api/games")
public class GameController {

	private static final Duration PHOTO_CACHE_DURATION = Duration.ofDays(1);

	private final GameService gameService;

	public GameController(GameService gameService) {
		this.gameService = gameService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public GameResponse start() {
		return toResponse(gameService.start());
	}

	@GetMapping("/{gameId}")
	public GameResponse find(@PathVariable UUID gameId) {
		return toResponse(gameService.find(gameId));
	}

	@PostMapping("/{gameId}/guesses")
	public GameResponse guess(@PathVariable UUID gameId, @Valid @RequestBody GuessRequest request) {
		return toResponse(gameService.guess(gameId, request.placeId()));
	}

	@PutMapping("/{gameId}/score")
	public GameResponse publishScore(@PathVariable UUID gameId, @Valid @RequestBody ScoreRequest request) {
		return toResponse(gameService.publishScore(gameId, request.nickname(), request.isLutteSuisseChampion()));
	}

	@GetMapping("/{gameId}/photos/{position}")
	public ResponseEntity<byte[]> photo(@PathVariable UUID gameId, @PathVariable int position) {
		return ResponseEntity.ok()
				.contentType(MediaType.IMAGE_JPEG)
				.cacheControl(CacheControl.maxAge(PHOTO_CACHE_DURATION).cachePrivate())
				.body(gameService.revealedPhoto(gameId, position));
	}

	private GameResponse toResponse(Game game) {
		return GameResponse.of(game, gameService.revealedYears(game));
	}

}
