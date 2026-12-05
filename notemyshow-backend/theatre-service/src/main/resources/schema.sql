CREATE TABLE IF NOT EXISTS theatres (
    id                     VARCHAR(96) PRIMARY KEY,
    name                   VARCHAR(160) NOT NULL,
    brand                  VARCHAR(120) NOT NULL,
    city_id                VARCHAR(64)  NOT NULL,
    address                VARCHAR(300) NOT NULL,
    latitude               DOUBLE PRECISION NOT NULL,
    longitude              DOUBLE PRECISION NOT NULL,
    amenities              TEXT NOT NULL DEFAULT '',
    cancellation_available BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE INDEX IF NOT EXISTS idx_theatres_city ON theatres (city_id);
