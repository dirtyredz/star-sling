CREATE TABLE IF NOT EXISTS boards (
    id INTEGER PRIMARY KEY,
    owner_device INTEGER REFERENCES devices(id),
    invite_digest TEXT UNIQUE,
    invite_expires INTEGER
) STRICT;

CREATE TABLE IF NOT EXISTS board_members (
    device_id INTEGER PRIMARY KEY REFERENCES devices(id) ON DELETE CASCADE,
    board INTEGER NOT NULL REFERENCES boards(id),
    terms_version INTEGER NOT NULL DEFAULT 0
) STRICT;
CREATE INDEX IF NOT EXISTS members_by_board ON board_members(board);

CREATE TABLE IF NOT EXISTS board_scores (
    board INTEGER NOT NULL REFERENCES boards(id) CHECK (board > 0),
    canonical TEXT NOT NULL,
    name TEXT NOT NULL CHECK (length(name) BETWEEN 1 AND 24),
    score INTEGER NOT NULL CHECK (score BETWEEN 0 AND 9999),
    PRIMARY KEY (board, canonical)
) STRICT;

CREATE TABLE IF NOT EXISTS removed_names (
    board INTEGER NOT NULL REFERENCES boards(id),
    canonical TEXT NOT NULL,
    PRIMARY KEY (board, canonical)
) STRICT;

CREATE TABLE IF NOT EXISTS name_reports (
    board INTEGER NOT NULL REFERENCES boards(id),
    canonical TEXT NOT NULL,
    device_id INTEGER NOT NULL REFERENCES devices(id) ON DELETE CASCADE,
    reason TEXT NOT NULL,
    PRIMARY KEY (board, canonical, device_id)
) STRICT;

-- Only the first insertion of board 0 admits the legacy installations.
CREATE TRIGGER IF NOT EXISTS seed_family AFTER INSERT ON boards
WHEN NEW.id = 0
BEGIN
    INSERT INTO board_members(device_id, board)
    SELECT id, 0 FROM devices WHERE revoked = 0;
END;

INSERT INTO boards(id) VALUES (0) ON CONFLICT(id) DO NOTHING;
