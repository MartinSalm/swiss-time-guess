CREATE TABLE place (
    id       INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name     TEXT    NOT NULL UNIQUE,
    easting  INTEGER NOT NULL,
    northing INTEGER NOT NULL
);

COMMENT ON TABLE place IS 'Every place a player can guess, with Swiss LV95 coordinates in metres';

CREATE TABLE photo_framing (
    place_id        INTEGER  PRIMARY KEY REFERENCES place (id),
    center_easting  INTEGER  NOT NULL,
    center_northing INTEGER  NOT NULL,
    zoom_level      SMALLINT NOT NULL
);

COMMENT ON TABLE photo_framing IS 'Places that can be the answer of a challenge, and the area their photos show';

CREATE TABLE photo (
    place_id INTEGER  NOT NULL REFERENCES photo_framing (place_id),
    position SMALLINT NOT NULL CHECK (position BETWEEN 1 AND 6),
    year     SMALLINT NOT NULL,
    image    BYTEA,
    PRIMARY KEY (place_id, position),
    UNIQUE (place_id, year)
);

COMMENT ON COLUMN photo.image IS 'JPEG downloaded by the import-photos job, null until then';

CREATE TABLE challenge (
    challenge_date DATE    PRIMARY KEY,
    place_id       INTEGER NOT NULL REFERENCES photo_framing (place_id)
);

CREATE TABLE game (
    id             UUID        PRIMARY KEY,
    challenge_date DATE        NOT NULL REFERENCES challenge (challenge_date),
    started_at     TIMESTAMPTZ NOT NULL,
    nickname       TEXT
);

CREATE INDEX game_leaderboard_index ON game (challenge_date) WHERE nickname IS NOT NULL;

CREATE TABLE guess (
    game_id    UUID        NOT NULL REFERENCES game (id),
    attempt    SMALLINT    NOT NULL CHECK (attempt BETWEEN 1 AND 6),
    place_id   INTEGER     NOT NULL REFERENCES place (id),
    guessed_at TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (game_id, attempt),
    UNIQUE (game_id, place_id)
);
