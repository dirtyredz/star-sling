CREATE TABLE player_pictures (
    board INTEGER NOT NULL DEFAULT 0,
    canonical TEXT NOT NULL,
    picture_id INTEGER NOT NULL CHECK (picture_id BETWEEN 0 AND 11),
    PRIMARY KEY (board, canonical)
) STRICT;
