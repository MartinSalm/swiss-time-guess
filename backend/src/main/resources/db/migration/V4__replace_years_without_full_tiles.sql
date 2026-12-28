-- swisstopo has no full-resolution tiles for parts of these photos (HTTP 501), so the import always failed.
-- The replacement years were checked tile by tile at the photos' resolution.
UPDATE photo
SET year = replacement.new_year, image = NULL
FROM (VALUES
    ('Diga di Contra (Verzasca)', 1955, 1960),
    ('Flughafen Bern-Belp', 1965, 1970),
    ('Lac d''Emosson', 1975, 1980)
) AS replacement (place_name, old_year, new_year)
JOIN place ON place.name = replacement.place_name
WHERE photo.place_id = place.id AND photo.year = replacement.old_year;
