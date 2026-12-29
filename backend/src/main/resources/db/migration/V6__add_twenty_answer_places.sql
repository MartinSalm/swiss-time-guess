-- 20 more places that can be the answer. Years checked at full resolution, and by eye for blank areas, seams and marks.
INSERT INTO photo_framing (place_id, center_easting, center_northing, zoom_level)
SELECT place.id, place.easting, place.northing, framing.zoom_level
FROM (VALUES
    ('Aeroporto Lugano-Agno', 21),
    ('Flugplatz Dübendorf', 21),
    ('Winterthur', 21),
    ('Yverdon-les-Bains', 21),
    ('Crans-Montana', 21),
    ('Saas-Fee', 22),
    ('Martigny', 21),
    ('Brig', 21),
    ('Rheinfall', 22),
    ('Grosser Aletschgletscher', 21),
    ('Biel/Bienne', 21),
    ('Zug', 21),
    ('Solothurn', 21),
    ('Vevey', 21),
    ('Nyon', 21),
    ('Grindelwald', 21),
    ('Arosa', 21),
    ('Engelberg', 21),
    ('Aarau', 21),
    ('La Chaux-de-Fonds', 21)
) AS framing (place_name, zoom_level)
JOIN place ON place.name = framing.place_name;

INSERT INTO photo (place_id, position, year)
SELECT place.id, chosen_year.position, chosen_year.year
FROM (VALUES
    ('Aeroporto Lugano-Agno', ARRAY[1946, 1960, 1985, 2000, 2010, 2026]),
    ('Flugplatz Dübendorf', ARRAY[1946, 1965, 1980, 1995, 2010, 2026]),
    ('Winterthur', ARRAY[1946, 1980, 1990, 2000, 2010, 2026]),
    ('Yverdon-les-Bains', ARRAY[1946, 1970, 1990, 2000, 2010, 2026]),
    ('Crans-Montana', ARRAY[1946, 1970, 1990, 2005, 2015, 2026]),
    ('Saas-Fee', ARRAY[1946, 1980, 1995, 2005, 2015, 2026]),
    ('Martigny', ARRAY[1946, 1980, 1985, 2000, 2010, 2026]),
    ('Brig', ARRAY[1946, 1980, 1990, 2000, 2015, 2026]),
    ('Rheinfall', ARRAY[1946, 1970, 1985, 2000, 2010, 2026]),
    ('Grosser Aletschgletscher', ARRAY[1946, 1980, 1995, 2005, 2015, 2026]),
    ('Biel/Bienne', ARRAY[1946, 1970, 1985, 1995, 2010, 2026]),
    ('Zug', ARRAY[1946, 1960, 1980, 1995, 2010, 2026]),
    ('Solothurn', ARRAY[1946, 1970, 1990, 2000, 2010, 2026]),
    ('Vevey', ARRAY[1946, 1980, 1995, 2005, 2015, 2026]),
    ('Nyon', ARRAY[1946, 1985, 1995, 2005, 2015, 2026]),
    ('Grindelwald', ARRAY[1946, 1970, 1985, 1995, 2010, 2026]),
    ('Arosa', ARRAY[1946, 1980, 1990, 2010, 2020, 2026]),
    ('Engelberg', ARRAY[1946, 1965, 1985, 1995, 2010, 2026]),
    ('Aarau', ARRAY[1946, 1960, 1980, 1990, 2010, 2026]),
    ('La Chaux-de-Fonds', ARRAY[1946, 1970, 1980, 1990, 2010, 2026])
) AS selection (place_name, years)
JOIN place ON place.name = selection.place_name
CROSS JOIN LATERAL unnest(selection.years) WITH ORDINALITY AS chosen_year (year, position);
