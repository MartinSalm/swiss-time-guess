package ch.swisstimeguess.service

import ch.swisstimeguess.IntegrationSpecification
import ch.swisstimeguess.repository.ChallengeRepository
import org.springframework.beans.factory.annotation.Autowired

import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId

class ChallengeSchedulerTest extends IntegrationSpecification {

    static final ZoneId SWISS_ZONE = ZoneId.of("Europe/Zurich")
    static final LocalDate TODAY = LocalDate.of(2026, 12, 19)
    static final Clock CLOCK = Clock.fixed(TODAY.atStartOfDay(SWISS_ZONE).toInstant(), SWISS_ZONE)

    @Autowired
    ChallengeRepository challengeRepository

    def "schedules today and the coming days, using every place before repeating one"() {
        given:
        ["Lausanne", "Bern", "Lugano"].each { storePhotos(it) }

        when:
        new ChallengeScheduler(challengeRepository, CLOCK, 5).scheduleUpcoming()

        then:
        List<Map> challenges = scheduledChallenges()
        challenges*.date == (0..5).collect { TODAY.plusDays(it) }
        challenges.take(3)*.place as Set == ["Lausanne", "Bern", "Lugano"] as Set
        challenges.drop(3)*.place as Set == ["Lausanne", "Bern", "Lugano"] as Set
    }

    def "keeps the challenges already scheduled when it runs again"() {
        given:
        storePhotos("Bern")
        scheduleChallenge(TODAY, "Lausanne")

        when:
        2.times { new ChallengeScheduler(challengeRepository, CLOCK, 1).scheduleUpcoming() }

        then:
        scheduledChallenges()*.place == ["Lausanne", "Bern"]
    }

    def "fails when no place has all its photos"() {
        given:
        storePhotos("Bern")
        jdbcTemplate.update("UPDATE photo SET image = NULL WHERE position = 6")

        when:
        new ChallengeScheduler(challengeRepository, CLOCK, 0).scheduleUpcoming()

        then:
        thrown(IllegalStateException)
    }

    private List<Map> scheduledChallenges() {
        jdbcTemplate.query("""
                SELECT challenge_date, name FROM challenge JOIN place ON place.id = challenge.place_id
                ORDER BY challenge_date
                """, { row, rowNumber ->
            [date: row.getObject("challenge_date", LocalDate), place: row.getString("name")]
        })
    }

}
