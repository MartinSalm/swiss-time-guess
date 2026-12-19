package ch.swisstimeguess.controller

import ch.swisstimeguess.IntegrationSpecification
import groovy.json.JsonSlurper
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.web.servlet.MockMvc

import java.nio.charset.StandardCharsets

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get

class PlaceControllerTest extends IntegrationSpecification {

    @Autowired
    MockMvc mockMvc

    def "lists every place by name only, so that nothing hints at the answers"() {
        when:
        String body = mockMvc.perform(get("/api/places")).andReturn().response.getContentAsString(StandardCharsets.UTF_8)
        List<Map> places = new JsonSlurper().parseText(body) as List<Map>

        then:
        places.size() == 153
        places.every { it.keySet() == ["id", "name"] as Set }
        places*.name.containsAll(["Genève Aéroport", "Zürich", "Château-d'Oex"])
    }

}
