package ch.swisstimeguess.dto;

import ch.swisstimeguess.model.Game;
import ch.swisstimeguess.model.GameStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record GameResponse(
		UUID id,
		LocalDate challengeDate,
		GameStatus status,
		int maxAttempts,
		List<Integer> photoYears,
		List<GuessResponse> guesses,
		PlaceResponse answer,
		String nickname) {

	public static GameResponse of(Game game, List<Integer> revealedYears) {
		return new GameResponse(
				game.id(),
				game.challengeDate(),
				game.status(),
				Game.MAX_ATTEMPTS,
				revealedYears,
				game.guesses().stream().map(guess -> GuessResponse.of(guess, game.answer())).toList(),
				game.isOver() ? PlaceResponse.of(game.answer()) : null,
				game.nickname());
	}

}
