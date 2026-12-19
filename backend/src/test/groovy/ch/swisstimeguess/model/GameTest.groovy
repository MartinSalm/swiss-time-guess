package ch.swisstimeguess.model

import spock.lang.Specification

import java.time.LocalDate

class GameTest extends Specification {

    static final Place ANSWER = new Place(100, "Answer", 2_600_000, 1_200_000)

    def "#wrongGuesses wrong guesses then found=#found gives #status with #photoCount photos"() {
        given:
        List<Place> guesses = (0..<wrongGuesses).collect { new Place(it, "Wrong $it", 2_500_000, 1_100_000) }
        if (found) {
            guesses << ANSWER
        }
        Game game = new Game(UUID.randomUUID(), LocalDate.of(2026, 12, 19), ANSWER, guesses, null)

        expect:
        game.status() == status
        game.revealedPhotoCount() == photoCount

        where:
        wrongGuesses | found || status                 | photoCount
        0            | false || GameStatus.IN_PROGRESS | 1
        1            | false || GameStatus.IN_PROGRESS | 2
        5            | false || GameStatus.IN_PROGRESS | 6
        6            | false || GameStatus.LOST        | 6
        0            | true  || GameStatus.WON         | 6
        5            | true  || GameStatus.WON         | 6
    }

}
