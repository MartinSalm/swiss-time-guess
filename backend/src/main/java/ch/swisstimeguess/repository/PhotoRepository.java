package ch.swisstimeguess.repository;

import ch.swisstimeguess.model.PendingPhoto;
import ch.swisstimeguess.model.PhotoFraming;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PhotoRepository {

	private static final String PENDING_PHOTOS_QUERY = """
			SELECT photo.place_id, place.name, photo.position, photo.year,
			       photo_framing.center_easting, photo_framing.center_northing, photo_framing.zoom_level
			FROM photo
			JOIN photo_framing ON photo_framing.place_id = photo.place_id
			JOIN place ON place.id = photo.place_id
			WHERE photo.image IS NULL
			ORDER BY photo.place_id, photo.position
			""";

	private final JdbcTemplate jdbcTemplate;

	public PhotoRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public List<PendingPhoto> findPending() {
		return jdbcTemplate.query(PENDING_PHOTOS_QUERY, (row, rowNumber) -> new PendingPhoto(
				row.getInt("place_id"),
				row.getString("name"),
				row.getInt("position"),
				row.getInt("year"),
				new PhotoFraming(
						row.getInt("center_easting"),
						row.getInt("center_northing"),
						row.getInt("zoom_level"))));
	}

	public void saveImage(int placeId, int position, byte[] image) {
		jdbcTemplate.update("UPDATE photo SET image = ? WHERE place_id = ? AND position = ?", image, placeId, position);
	}

	public List<Integer> findYears(int placeId) {
		return jdbcTemplate.queryForList("SELECT year FROM photo WHERE place_id = ? ORDER BY position",
				Integer.class, placeId);
	}

	public Optional<byte[]> findImage(int placeId, int position) {
		return jdbcTemplate.queryForList(
				"SELECT image FROM photo WHERE place_id = ? AND position = ? AND image IS NOT NULL",
				byte[].class, placeId, position)
				.stream()
				.findFirst();
	}

}
