package ch.swisstimeguess.repository

import ch.swisstimeguess.IntegrationSpecification
import ch.swisstimeguess.model.LeaderboardEntry
import org.springframework.beans.factory.annotation.Autowired

import java.time.Instant
import java.time.LocalDate

class LeaderboardRepositoryTest extends IntegrationSpecification {

    static final LocalDate DATE = LocalDate.of(2026, 12, 19)
    static final Instant START = Instant.parse("2026-12-19T08:00:00Z")

    @Autowired
    GameRepository gameRepository

    @Autowired
    LeaderboardRepository leaderboardRepository

    def "ranks by attempts, then by time"() {
        given:
        scheduleChallenge(DATE, "Bern")
        playGame("Slow", ["Bern"], 90)
        playGame("Three tries", ["Chur", "Sion", "Bern"], 10)
        playGame("Fast", ["Bern"], 20)
        playGame(null, ["Bern"], 5)

        expect:
        leaderboardRepository.findBest(DATE, 10) == [
                new LeaderboardEntry("Fast", 1, 20),
                new LeaderboardEntry("Slow", 1, 90),
                new LeaderboardEntry("Three tries", 3, 10)]
        leaderboardRepository.findBest(DATE, 1)*.nickname() == ["Fast"]
        leaderboardRepository.findBest(DATE.plusDays(1), 10) == []
    }

    private void playGame(String nickname, List<String> placeNames, long durationSeconds) {
        UUID gameId = UUID.randomUUID()
        gameRepository.create(gameId, DATE, START)
        placeNames.eachWithIndex { placeName, index ->
            gameRepository.addGuess(gameId, index + 1, placeId(placeName), START.plusSeconds(durationSeconds))
        }
        gameRepository.saveNickname(gameId, nickname)
    }

}
