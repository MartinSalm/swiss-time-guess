package ch.swisstimeguess.controller

import ch.swisstimeguess.IntegrationSpecification
import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder

import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.time.ZoneId

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put

class GameControllerTest extends IntegrationSpecification {

    static final LocalDate TODAY = LocalDate.now(ZoneId.of("Europe/Zurich"))
    static final List<String> WRONG_PLACES = ["Bern", "Basel", "Chur", "Sion", "Thun", "Zug"]

    @Autowired
    MockMvc mockMvc

    def setup() {
        storePhotos("Lausanne")
    }

    def "starts a game without revealing the answer"() {
        when:
        Map game = startGame()

        then:
        game.status == "IN_PROGRESS"
        game.challengeDate == TODAY.toString()
        game.photoYears == [1946]
        game.guesses == []
        game.answer == null
    }

    def "returns 503 when no challenge is scheduled today"() {
        expect:
        perform(post("/api/games")).status == 503
    }

    def "a wrong guess gives distance, direction and a later photo"() {
        given:
        Map game = startGame()

        when:
        Map updatedGame = json(guess(game.id, "Bern"))

        then:
        updatedGame.status == "IN_PROGRESS"
        updatedGame.answer == null
        updatedGame.photoYears == [1946, 1955]
        with(updatedGame.guesses[0]) {
            place.name == "Bern"
            !correct
            distanceKm == 78
            direction == "SOUTH_WEST"
        }
    }

    def "the right guess wins and reveals everything"() {
        given:
        Map game = startGame()

        when:
        Map wonGame = json(guess(game.id, "Lausanne"))

        then:
        wonGame.status == "WON"
        wonGame.answer.name == "Lausanne"
        wonGame.photoYears.size() == 6
        wonGame.guesses[0].correct
        wonGame.guesses[0].direction == null
    }

    def "six wrong guesses lose, and no further guess is accepted"() {
        given:
        Map game = startGame()

        when:
        WRONG_PLACES.each { guess(game.id, it) }
        Map lostGame = json(perform(get("/api/games/$game.id")))

        then:
        lostGame.status == "LOST"
        lostGame.answer.name == "Lausanne"
        guess(game.id, "Lausanne").status == 409
    }

    def "rejects a repeated, an unknown and a missing place"() {
        given:
        Map game = startGame()
        guess(game.id, "Bern")

        expect:
        guess(game.id, "Bern").status == 409
        sendJson(post("/api/games/$game.id/guesses"), [placeId: -1]).status == 400
        sendJson(post("/api/games/$game.id/guesses"), [:]).status == 400
    }

    def "serves only the photos already revealed"() {
        given:
        Map game = startGame()

        when:
        MockHttpServletResponse firstPhoto = perform(get("/api/games/$game.id/photos/1"))

        then:
        firstPhoto.status == 200
        firstPhoto.contentType == "image/jpeg"
        firstPhoto.contentAsString == "photo 1"
        perform(get("/api/games/$game.id/photos/2")).status == 404
        perform(get("/api/games/$game.id/photos/0")).status == 404

        when:
        guess(game.id, "Bern")

        then:
        perform(get("/api/games/$game.id/photos/2")).status == 200
        perform(get("/api/games/$game.id/photos/3")).status == 404
    }

    def "a won game enters the leaderboard once"() {
        given:
        Map game = startGame()
        guess(game.id, "Bern")
        guess(game.id, "Lausanne")

        expect:
        json(publishScore(game.id, " Heidi ")).nickname == "Heidi"
        publishScore(game.id, "Peter").status == 409

        when:
        List leaderboard = json(perform(get("/api/challenges/$TODAY/leaderboard"))) as List

        then:
        leaderboard.size() == 1
        leaderboard[0].nickname == "Heidi"
        leaderboard[0].attempts == 2
        leaderboard[0].lutteSuisseChampion == false
    }

    def "a Lutte suisse champion keeps the badge on the leaderboard"() {
        given:
        Map game = startGame()
        guess(game.id, "Lausanne")

        when:
        sendJson(put("/api/games/$game.id/score"), [nickname: "Heidi", lutteSuisseChampion: true])
        List leaderboard = json(perform(get("/api/challenges/$TODAY/leaderboard"))) as List

        then:
        leaderboard[0].lutteSuisseChampion == true
    }

    def "a lost game enters the leaderboard with its closest guess"() {
        given:
        Map game = startGame()
        WRONG_PLACES.each { placeName -> guess(game.id, placeName) }

        when:
        publishScore(game.id, "Peter")
        List leaderboard = json(perform(get("/api/challenges/$TODAY/leaderboard"))) as List

        then:
        leaderboard.size() == 1
        leaderboard[0].won == false
        leaderboard[0].closestDistanceKm == 65
    }

    def "a nickname enters the leaderboard once a day, whatever its case"() {
        given:
        Map firstGame = startGame()
        guess(firstGame.id, "Lausanne")
        publishScore(firstGame.id, "Heidi")
        Map secondGame = json(perform(post("/api/games"))) as Map
        guess(secondGame.id, "Lausanne")

        expect:
        publishScore(secondGame.id, " heidi ").status == 409
        json(publishScore(secondGame.id, "Peter")).nickname == "Peter"
    }

    def "an unfinished game does not enter the leaderboard"() {
        expect:
        publishScore(startGame().id, "Heidi").status == 409
    }

    def "rejects the nickname '#nickname'"() {
        expect:
        publishScore(startGame().id, nickname).status == 400

        where:
        nickname << [null, "  ", "a" * 21]
    }

    def "returns 404 for an unknown game"() {
        expect:
        perform(get("/api/games/${UUID.randomUUID()}")).status == 404
    }

    private Map startGame() {
        scheduleChallenge(TODAY, "Lausanne")
        MockHttpServletResponse response = perform(post("/api/games"))
        assert response.status == 201
        json(response) as Map
    }

    private MockHttpServletResponse guess(Object gameId, String placeName) {
        sendJson(post("/api/games/$gameId/guesses"), [placeId: placeId(placeName)])
    }

    private MockHttpServletResponse publishScore(Object gameId, String nickname) {
        sendJson(put("/api/games/$gameId/score"), [nickname: nickname])
    }

    private MockHttpServletResponse sendJson(MockHttpServletRequestBuilder request, Map body) {
        perform(request.contentType(MediaType.APPLICATION_JSON).content(JsonOutput.toJson(body)))
    }

    private MockHttpServletResponse perform(MockHttpServletRequestBuilder request) {
        mockMvc.perform(request).andReturn().response
    }

    private static Object json(MockHttpServletResponse response) {
        new JsonSlurper().parseText(response.getContentAsString(StandardCharsets.UTF_8))
    }

}
