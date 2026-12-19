package ch.swisstimeguess.service;

import ch.swisstimeguess.model.PendingPhoto;
import ch.swisstimeguess.repository.PhotoRepository;
import ch.swisstimeguess.swisstopo.SwisstopoPhotoClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PhotoImporter {

	private static final Logger LOGGER = LoggerFactory.getLogger(PhotoImporter.class);

	private final PhotoRepository photoRepository;
	private final SwisstopoPhotoClient photoClient;

	public PhotoImporter(PhotoRepository photoRepository, SwisstopoPhotoClient photoClient) {
		this.photoRepository = photoRepository;
		this.photoClient = photoClient;
	}

	public void importPending() {
		List<PendingPhoto> pendingPhotos = photoRepository.findPending();
		LOGGER.info("{} photos to import", pendingPhotos.size());
		int failureCount = 0;
		for (PendingPhoto photo : pendingPhotos) {
			try {
				byte[] image = photoClient.fetchJpeg(photo.framing(), photo.year());
				photoRepository.saveImage(photo.placeId(), photo.position(), image);
				LOGGER.info("Imported {} {}", photo.placeName(), photo.year());
			}
			catch (RuntimeException exception) {
				failureCount++;
				LOGGER.error("Import of {} {} failed", photo.placeName(), photo.year(), exception);
			}
		}
		if (failureCount > 0) {
			throw new IllegalStateException(failureCount + " photos could not be imported");
		}
	}

}
