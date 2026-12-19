package ch.swisstimeguess.job;

import ch.swisstimeguess.service.PhotoImporter;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("import-photos")
class ImportPhotosJob implements ApplicationRunner {

	private final PhotoImporter photoImporter;

	ImportPhotosJob(PhotoImporter photoImporter) {
		this.photoImporter = photoImporter;
	}

	@Override
	public void run(ApplicationArguments arguments) {
		photoImporter.importPending();
	}

}
