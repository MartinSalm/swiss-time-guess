package ch.swisstimeguess.dto;

import ch.swisstimeguess.model.Direction;
import ch.swisstimeguess.model.Place;

public record GuessResponse(PlaceResponse place, boolean correct, long distanceKm, Direction direction) {

	public static GuessResponse of(Place guess, Place answer) {
		boolean correct = guess.equals(answer);
		return new GuessResponse(
				PlaceResponse.of(guess),
				correct,
				guess.kilometersTo(answer),
				correct ? null : guess.directionTo(answer));
	}

}
