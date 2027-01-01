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

    def "ranks winners by attempts then time, then the others by their closest guess"() {
        given:
        scheduleChallenge(DATE, "Bern")
        playGame("Slow", ["Bern"], 90)
        playGame("Three tries", ["Chur", "Sion", "Bern"], 10)
        playGame("Fast", ["Bern"], 20)
        playGame(null, ["Bern"], 5)
        playGame("Far", ["Chur", "Sion", "Zug", "Basel", "Lugano", "Genève"], 30)
        playGame("Close", ["Chur", "Sion", "Zug", "Basel", "Lugano", "Thun"], 60)

        expect:
        leaderboardRepository.findBest(DATE, 10) == [
                new LeaderboardEntry("Fast", true, 1, 0, 20, false),
                new LeaderboardEntry("Slow", true, 1, 0, 90, false),
                new LeaderboardEntry("Three tries", true, 3, 0, 10, false),
                new LeaderboardEntry("Close", false, 6, 26, 60, false),
                new LeaderboardEntry("Far", false, 6, 69, 30, false)]
        leaderboardRepository.findBest(DATE, 1)*.nickname() == ["Fast"]
        leaderboardRepository.findBest(DATE.plusDays(1), 10) == []
    }

    def "marks the players who won Lutte suisse"() {
        given:
        scheduleChallenge(DATE, "Bern")
        playGame("Heidi", ["Bern"], 20, true)
        playGame("Peter", ["Bern"], 30)

        expect:
        leaderboardRepository.findBest(DATE, 10)*.lutteSuisseChampion() == [true, false]
    }

    private void playGame(String nickname, List<String> placeNames, long durationSeconds, boolean lutteSuisseChampion = false) {
        UUID gameId = UUID.randomUUID()
        gameRepository.create(gameId, DATE, START)
        placeNames.eachWithIndex { placeName, index ->
            gameRepository.addGuess(gameId, index + 1, placeId(placeName), START.plusSeconds(durationSeconds))
        }
        gameRepository.saveNickname(gameId, nickname, lutteSuisseChampion)
    }

}
