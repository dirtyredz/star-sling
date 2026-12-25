CREATE TABLE devices (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    token_hash TEXT UNIQUE NOT NULL,
    last_seen INTEGER NOT NULL,
    revoked INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE limits_by_window (
    bucket TEXT PRIMARY KEY NOT NULL,
    expires INTEGER NOT NULL,
    hits INTEGER NOT NULL
);
CREATE INDEX limit_expiry ON limits_by_window(expires);
