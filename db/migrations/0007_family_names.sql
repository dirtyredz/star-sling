CREATE TABLE family_names (
    board INTEGER NOT NULL REFERENCES boards(id),
    canonical TEXT NOT NULL,
    name TEXT NOT NULL,
    PRIMARY KEY (board, canonical)
) STRICT;
