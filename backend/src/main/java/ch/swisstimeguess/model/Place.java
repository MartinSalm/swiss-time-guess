package ch.swisstimeguess.model;

public record Place(int id, String name, int easting, int northing) {

	private static final double METERS_PER_KILOMETER = 1000;

	public long kilometersTo(Place other) {
		double meters = Math.hypot(other.easting - easting, other.northing - northing);
		return Math.round(meters / METERS_PER_KILOMETER);
	}

	public Direction directionTo(Place other) {
		return Direction.of(other.easting - easting, other.northing - northing);
	}

}
