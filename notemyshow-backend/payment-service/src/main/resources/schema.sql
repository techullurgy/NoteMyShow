CREATE TABLE IF NOT EXISTS payments (
    payment_intent_id VARCHAR(120) PRIMARY KEY,
    booking_id        VARCHAR(64)  NOT NULL UNIQUE,
    user_id           VARCHAR(64)  NOT NULL,
    amount_minor      BIGINT       NOT NULL,
    currency          VARCHAR(3)   NOT NULL,
    client_secret     VARCHAR(255) NOT NULL,
    status            VARCHAR(24)  NOT NULL,
    created_at        TIMESTAMPTZ  NOT NULL,
    failure_reason    VARCHAR(300)
);
