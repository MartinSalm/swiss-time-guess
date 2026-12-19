package ch.swisstimeguess.service

import ch.swisstimeguess.model.PendingPhoto
import ch.swisstimeguess.model.PhotoFraming
import ch.swisstimeguess.repository.PhotoRepository
import ch.swisstimeguess.swisstopo.SwisstopoPhotoClient
import spock.lang.Specification

class PhotoImporterTest extends Specification {

    static final PhotoFraming FRAMING = new PhotoFraming(2_600_000, 1_200_000, 21)
    static final byte[] IMAGE = [1, 2, 3]

    PhotoRepository photoRepository = Mock()
    SwisstopoPhotoClient photoClient = Mock()
    PhotoImporter photoImporter = new PhotoImporter(photoRepository, photoClient)

    def "stores the other photos when one fails, then reports the failure"() {
        given:
        photoRepository.findPending() >> [
                new PendingPhoto(7, "Bern", 1, 1946, FRAMING),
                new PendingPhoto(7, "Bern", 2, 1960, FRAMING)]
        photoClient.fetchJpeg(FRAMING, 1946) >> { throw new IllegalStateException("swisstopo is down") }
        photoClient.fetchJpeg(FRAMING, 1960) >> IMAGE

        when:
        photoImporter.importPending()

        then:
        1 * photoRepository.saveImage(7, 2, IMAGE)
        0 * photoRepository.saveImage(*_)
        thrown(IllegalStateException)
    }

    def "downloads nothing when every photo is stored"() {
        given:
        photoRepository.findPending() >> []

        when:
        photoImporter.importPending()

        then:
        0 * photoClient._
    }

}
