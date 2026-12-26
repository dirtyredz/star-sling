ALTER TABLE player_pictures ADD COLUMN extra_id INTEGER CHECK (extra_id BETWEEN 12 AND 17);
