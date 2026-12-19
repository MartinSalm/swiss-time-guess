package ch.swisstimeguess.swisstopo;

import ch.swisstimeguess.model.PhotoFraming;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;

@Component
public class SwisstopoPhotoClient {

	static final int PHOTO_PIXELS = 1024;

	private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
	private static final Duration READ_TIMEOUT = Duration.ofSeconds(30);
	private static final String TILE_PATH = "/1.0.0/{layer}/default/{year}/2056/{zoomLevel}/{column}/{row}.jpeg";
	private static final int FIRST_YEAR = 1946;
	private static final String FIRST_YEAR_LAYER = "ch.swisstopo.swissimage-product_1946";
	private static final String YEARLY_LAYER = "ch.swisstopo.swissimage-product";

	private final RestClient restClient;

	@Autowired
	public SwisstopoPhotoClient(@Value("${swisstopo.base-url}") String baseUrl) {
		this(RestClient.builder().requestFactory(requestFactoryWithTimeouts()), baseUrl);
	}

	SwisstopoPhotoClient(RestClient.Builder restClientBuilder, String baseUrl) {
		this.restClient = restClientBuilder.baseUrl(baseUrl).build();
	}

	public byte[] fetchJpeg(PhotoFraming framing, int year) {
		int zoomLevel = framing.zoomLevel();
		int left = TileGrid.pixelColumn(framing.centerEasting(), zoomLevel) - PHOTO_PIXELS / 2;
		int top = TileGrid.pixelRow(framing.centerNorthing(), zoomLevel) - PHOTO_PIXELS / 2;

		BufferedImage photo = new BufferedImage(PHOTO_PIXELS, PHOTO_PIXELS, BufferedImage.TYPE_INT_RGB);
		Graphics2D graphics = photo.createGraphics();
		try {
			for (int column = tileIndex(left); column <= tileIndex(left + PHOTO_PIXELS - 1); column++) {
				for (int row = tileIndex(top); row <= tileIndex(top + PHOTO_PIXELS - 1); row++) {
					BufferedImage tile = fetchTile(year, zoomLevel, column, row);
					graphics.drawImage(tile, column * TileGrid.TILE_PIXELS - left, row * TileGrid.TILE_PIXELS - top, null);
				}
			}
		}
		finally {
			graphics.dispose();
		}
		return toJpeg(photo);
	}

	private BufferedImage fetchTile(int year, int zoomLevel, int column, int row) {
		String layer = year == FIRST_YEAR ? FIRST_YEAR_LAYER : YEARLY_LAYER;
		byte[] tileBytes = restClient.get()
				.uri(TILE_PATH, layer, year, zoomLevel, column, row)
				.retrieve()
				.body(byte[].class);
		if (tileBytes == null) {
			throw new IllegalStateException("Empty tile " + column + "/" + row + " for " + year);
		}
		try {
			BufferedImage tile = ImageIO.read(new ByteArrayInputStream(tileBytes));
			if (tile == null) {
				throw new IllegalStateException("Unreadable tile " + column + "/" + row + " for " + year);
			}
			return tile;
		}
		catch (IOException exception) {
			throw new UncheckedIOException(exception);
		}
	}

	private static int tileIndex(int pixel) {
		return Math.floorDiv(pixel, TileGrid.TILE_PIXELS);
	}

	private static byte[] toJpeg(BufferedImage photo) {
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		try {
			ImageIO.write(photo, "jpg", output);
		}
		catch (IOException exception) {
			throw new UncheckedIOException(exception);
		}
		return output.toByteArray();
	}

	private static SimpleClientHttpRequestFactory requestFactoryWithTimeouts() {
		SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
		requestFactory.setConnectTimeout(CONNECT_TIMEOUT);
		requestFactory.setReadTimeout(READ_TIMEOUT);
		return requestFactory;
	}

}
