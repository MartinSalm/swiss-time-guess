package ch.swisstimeguess.model;

public enum Direction {

	NORTH, NORTH_EAST, EAST, SOUTH_EAST, SOUTH, SOUTH_WEST, WEST, NORTH_WEST;

	private static final double SECTOR_DEGREES = 360.0 / values().length;

	public static Direction of(double eastward, double northward) {
		double degreesFromNorth = Math.toDegrees(Math.atan2(eastward, northward));
		int sector = (int) Math.round(degreesFromNorth / SECTOR_DEGREES);
		return values()[Math.floorMod(sector, values().length)];
	}

}
