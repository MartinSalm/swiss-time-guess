package ch.swisstimeguess

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.transaction.annotation.Transactional
import spock.lang.Specification

import java.time.LocalDate

@Import(TestcontainersConfiguration)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
abstract class IntegrationSpecification extends Specification {

    @Autowired
    JdbcTemplate jdbcTemplate

    int placeId(String name) {
        jdbcTemplate.queryForObject("SELECT id FROM place WHERE name = ?", Integer, name)
    }

    void scheduleChallenge(LocalDate date, String placeName) {
        jdbcTemplate.update("INSERT INTO challenge (challenge_date, place_id) VALUES (?, ?)", date, placeId(placeName))
    }

    void storePhotos(String placeName) {
        jdbcTemplate.update("UPDATE photo SET image = convert_to('photo ' || position, 'UTF8') WHERE place_id = ?", placeId(placeName))
    }

}
