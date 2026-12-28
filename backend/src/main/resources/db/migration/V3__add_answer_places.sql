-- 22 more places that can be the answer. Years chosen from swisstopo previews: no gaps, seams or marks
-- (except CERN's corner in France, which swisstopo doesn't cover).
INSERT INTO photo_framing (place_id, center_easting, center_northing, zoom_level)
SELECT place.id, place.easting, place.northing, 21
FROM place
WHERE place.name IN (
    'Basel', 'Genève', 'Zürich', 'St. Gallen', 'Chur', 'Sion', 'Bellinzona', 'Locarno', 'Thun',
    'Interlaken', 'Neuchâtel', 'Fribourg', 'Davos', 'St. Moritz', 'Verbier', 'Spreitenbach',
    'Lac de Moiry', 'Barrage de Mauvoisin', 'Flughafen Bern-Belp', 'Diga di Contra (Verzasca)',
    'Lac d''Emosson', 'CERN'
);

INSERT INTO photo (place_id, position, year)
SELECT place.id, chosen_year.position, chosen_year.year
FROM (VALUES
    ('Basel', ARRAY[1946, 1965, 1980, 1990, 2005, 2026]),
    ('Genève', ARRAY[1946, 1960, 1975, 1990, 2005, 2026]),
    ('Zürich', ARRAY[1946, 1960, 1975, 1990, 2005, 2026]),
    ('St. Gallen', ARRAY[1946, 1960, 1975, 1990, 2005, 2026]),
    ('Chur', ARRAY[1946, 1970, 1980, 1995, 2010, 2026]),
    ('Sion', ARRAY[1946, 1955, 1975, 1990, 2010, 2026]),
    ('Bellinzona', ARRAY[1946, 1965, 1980, 1995, 2015, 2026]),
    ('Locarno', ARRAY[1946, 1980, 1990, 2000, 2015, 2026]),
    ('Thun', ARRAY[1946, 1965, 1980, 1990, 2005, 2026]),
    ('Interlaken', ARRAY[1946, 1960, 1980, 2005, 2010, 2026]),
    ('Neuchâtel', ARRAY[1946, 1985, 1990, 2010, 2015, 2026]),
    ('Fribourg', ARRAY[1946, 1965, 1980, 1990, 2005, 2026]),
    ('Davos', ARRAY[1946, 1970, 1980, 1995, 2010, 2026]),
    ('St. Moritz', ARRAY[1946, 1960, 1975, 1990, 2010, 2026]),
    ('Verbier', ARRAY[1946, 1965, 1975, 1990, 2005, 2026]),
    ('Spreitenbach', ARRAY[1946, 1965, 1975, 1990, 2005, 2026]),
    ('Lac de Moiry', ARRAY[1946, 1970, 1985, 1995, 2010, 2026]),
    ('Barrage de Mauvoisin', ARRAY[1946, 1980, 1990, 2005, 2015, 2026]),
    ('Flughafen Bern-Belp', ARRAY[1946, 1965, 1980, 1995, 2010, 2026]),
    ('Diga di Contra (Verzasca)', ARRAY[1946, 1955, 1965, 1985, 2010, 2026]),
    ('Lac d''Emosson', ARRAY[1946, 1960, 1975, 1990, 2010, 2026]),
    ('CERN', ARRAY[1946, 1970, 1990, 2000, 2010, 2026])
) AS selection (place_name, years)
JOIN place ON place.name = selection.place_name
CROSS JOIN LATERAL unnest(selection.years) WITH ORDINALITY AS chosen_year (year, position);
