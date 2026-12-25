CREATE TABLE level_scores (
    canonical TEXT PRIMARY KEY NOT NULL,
    name TEXT NOT NULL CHECK (length(name) BETWEEN 1 AND 24),
    score INTEGER NOT NULL CHECK (typeof(score) = 'integer' AND score BETWEEN 0 AND 9999)
);

INSERT INTO level_scores (canonical, name, score)
SELECT canonical, name, score FROM shot_scores;

DROP TABLE shot_scores;
ALTER TABLE level_scores RENAME TO shot_scores;
