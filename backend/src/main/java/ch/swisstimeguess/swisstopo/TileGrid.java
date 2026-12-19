package ch.swisstimeguess.swisstopo;

import java.util.Map;

/** swisstopo's LV95 tile grid: tiles are counted from the north-west corner, eastwards and southwards. */
final class TileGrid {

	static final int TILE_PIXELS = 256;

	private static final int ORIGIN_EASTING = 2_420_000;
	private static final int ORIGIN_NORTHING = 1_350_000;
	private static final Map<Integer, Double> METERS_PER_PIXEL = Map.of(21, 5.0, 22, 2.5);

	private TileGrid() {
	}

	static int pixelColumn(int easting, int zoomLevel) {
		return (int) Math.round((easting - ORIGIN_EASTING) / metersPerPixel(zoomLevel));
	}

	static int pixelRow(int northing, int zoomLevel) {
		return (int) Math.round((ORIGIN_NORTHING - northing) / metersPerPixel(zoomLevel));
	}

	private static double metersPerPixel(int zoomLevel) {
		Double metersPerPixel = METERS_PER_PIXEL.get(zoomLevel);
		if (metersPerPixel == null) {
			throw new IllegalArgumentException("Unsupported zoom level: " + zoomLevel);
		}
		return metersPerPixel;
	}

}
