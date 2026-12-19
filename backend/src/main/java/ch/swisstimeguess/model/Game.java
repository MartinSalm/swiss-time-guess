package ch.swisstimeguess.model;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record Game(UUID id, LocalDate challengeDate, Place answer, List<Place> guesses, String nickname) {

	public static final int MAX_ATTEMPTS = 6;

	public GameStatus status() {
		if (guesses.contains(answer)) {
			return GameStatus.WON;
		}
		return guesses.size() == MAX_ATTEMPTS ? GameStatus.LOST : GameStatus.IN_PROGRESS;
	}

	public boolean isOver() {
		return status() != GameStatus.IN_PROGRESS;
	}

	public int revealedPhotoCount() {
		return isOver() ? MAX_ATTEMPTS : guesses.size() + 1;
	}

}
