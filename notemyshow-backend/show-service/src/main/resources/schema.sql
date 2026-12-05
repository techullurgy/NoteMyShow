CREATE TABLE IF NOT EXISTS shows (
    id          VARCHAR(160) PRIMARY KEY,
    movie_id    VARCHAR(96)  NOT NULL,
    theatre_id  VARCHAR(96)  NOT NULL,
    screen_id   VARCHAR(120) NOT NULL,
    screen_name VARCHAR(120) NOT NULL,
    starts_at   TIMESTAMPTZ  NOT NULL,
    format      VARCHAR(16)  NOT NULL,
    language    VARCHAR(40)  NOT NULL,
    currency    VARCHAR(3)   NOT NULL DEFAULT 'INR'
);
CREATE INDEX IF NOT EXISTS idx_shows_movie_time ON shows (movie_id, starts_at);
CREATE INDEX IF NOT EXISTS idx_shows_theatre_time ON shows (theatre_id, starts_at);
