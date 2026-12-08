CREATE TABLE IF NOT EXISTS user_profiles (
    id                VARCHAR(64) PRIMARY KEY,
    name              VARCHAR(120) NOT NULL,
    email             VARCHAR(254) NOT NULL UNIQUE,
    phone             VARCHAR(20)  NOT NULL UNIQUE,
    email_verified    BOOLEAN      NOT NULL DEFAULT FALSE,
    phone_verified    BOOLEAN      NOT NULL DEFAULT FALSE,
    preferred_city_id VARCHAR(64)
);
