package ch.swisstimeguess.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ScoreRequest(@NotBlank @Size(max = 20) String nickname, Boolean lutteSuisseChampion) {

	public boolean isLutteSuisseChampion() {
		return Boolean.TRUE.equals(lutteSuisseChampion);
	}
}
