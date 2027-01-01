package ch.swisstimeguess.model;

public record LeaderboardEntry(String nickname, boolean won, int attempts, long closestDistanceKm, long durationSeconds,
		boolean lutteSuisseChampion) {
}
