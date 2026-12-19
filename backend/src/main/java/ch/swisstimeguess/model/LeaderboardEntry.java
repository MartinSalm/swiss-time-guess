package ch.swisstimeguess.model;

public record LeaderboardEntry(String nickname, int attempts, long durationSeconds) {
}
