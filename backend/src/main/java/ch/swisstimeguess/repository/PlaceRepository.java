package ch.swisstimeguess.repository;

import ch.swisstimeguess.model.Place;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PlaceRepository {

	static final RowMapper<Place> PLACE_MAPPER = (row, rowNumber) -> new Place(
			row.getInt("id"),
			row.getString("name"),
			row.getInt("easting"),
			row.getInt("northing"));

	private final JdbcTemplate jdbcTemplate;

	public PlaceRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public List<Place> findAll() {
		return jdbcTemplate.query("SELECT id, name, easting, northing FROM place ORDER BY name", PLACE_MAPPER);
	}

	public Optional<Place> findById(int placeId) {
		return jdbcTemplate.query("SELECT id, name, easting, northing FROM place WHERE id = ?", PLACE_MAPPER, placeId)
				.stream()
				.findFirst();
	}

}
