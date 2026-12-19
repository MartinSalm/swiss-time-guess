package ch.swisstimeguess.dto;

import jakarta.validation.constraints.NotNull;

public record GuessRequest(@NotNull Integer placeId) {
}
