package ch.swisstimeguess.swisstopo

import ch.swisstimeguess.model.PhotoFraming
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.test.web.client.ExpectedCount
import org.springframework.test.web.client.MockRestServiceServer
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import spock.lang.Specification

import javax.imageio.ImageIO
import java.awt.Color
import java.awt.image.BufferedImage

import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess

class SwisstopoPhotoClientTest extends Specification {

    static final String BASE_URL = "https://wmts.example"
    static final PhotoFraming TILE_ALIGNED_FRAMING =
            new PhotoFraming(2_420_000 + 12 * 256 * 5, 1_350_000 - 22 * 256 * 5, 21)

    RestClient.Builder restClientBuilder = RestClient.builder()
    MockRestServiceServer server = MockRestServiceServer.bindTo(restClientBuilder).ignoreExpectOrder(true).build()
    SwisstopoPhotoClient photoClient = new SwisstopoPhotoClient(restClientBuilder, BASE_URL)

    def "assembles the tiles of #year from the layer #layer"() {
        given:
        for (int column in 10..13) {
            for (int row in 20..23) {
                Color color = column == 10 && row == 20 ? Color.WHITE : Color.BLACK
                server.expect(requestTo("$BASE_URL/1.0.0/$layer/default/$year/2056/21/$column/${row}.jpeg"))
                        .andRespond(withSuccess(tile(color), MediaType.IMAGE_JPEG))
            }
        }

        when:
        BufferedImage photo = ImageIO.read(new ByteArrayInputStream(photoClient.fetchJpeg(TILE_ALIGNED_FRAMING, year)))

        then:
        server.verify()
        photo.width == 1024
        photo.height == 1024
        new Color(photo.getRGB(100, 100)).red > 240
        new Color(photo.getRGB(400, 100)).red < 15
        new Color(photo.getRGB(100, 400)).red < 15

        where:
        year | layer
        1946 | "ch.swisstopo.swissimage-product_1946"
        1980 | "ch.swisstopo.swissimage-product"
    }

    def "fails when a tile does not exist"() {
        given:
        server.expect(ExpectedCount.manyTimes(), { }).andRespond(withStatus(HttpStatus.NOT_IMPLEMENTED))

        when:
        photoClient.fetchJpeg(TILE_ALIGNED_FRAMING, 1965)

        then:
        thrown(RestClientException)
    }

    private static byte[] tile(Color color) {
        BufferedImage image = new BufferedImage(256, 256, BufferedImage.TYPE_INT_RGB)
        image.createGraphics().with {
            setColor(color)
            fillRect(0, 0, 256, 256)
            dispose()
        }
        ByteArrayOutputStream output = new ByteArrayOutputStream()
        ImageIO.write(image, "jpg", output)
        output.toByteArray()
    }

}
