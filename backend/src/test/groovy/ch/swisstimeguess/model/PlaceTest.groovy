package ch.swisstimeguess.model

import spock.lang.Specification

class PlaceTest extends Specification {

    static final Place BERN = new Place(1, "Bern", 2_600_000, 1_200_000)

    def "measures the distance and the direction to another place"() {
        given:
        Place other = new Place(2, "Other", BERN.easting() + eastward, BERN.northing() + northward)

        expect:
        BERN.kilometersTo(other) == kilometers
        BERN.directionTo(other) == direction

        where:
        eastward | northward || kilometers | direction
        0        | 10_000    || 10         | Direction.NORTH
        3_000    | 4_000     || 5          | Direction.NORTH_EAST
        10_000   | 0         || 10         | Direction.EAST
        3_000    | -4_000    || 5          | Direction.SOUTH_EAST
        0        | -10_400   || 10         | Direction.SOUTH
        -3_000   | -4_000    || 5          | Direction.SOUTH_WEST
        -10_600  | 0         || 11         | Direction.WEST
        -3_000   | 4_000     || 5          | Direction.NORTH_WEST
        -100     | 10_000    || 10         | Direction.NORTH
    }

}
