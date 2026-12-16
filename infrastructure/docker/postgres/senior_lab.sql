-- Run only against the owned, disposable TradingLab PostgreSQL database.
-- Idempotent seed, intentionally no query solutions or performance assertions.
BEGIN;
CREATE SCHEMA IF NOT EXISTS tradinglab_senior;
CREATE TABLE IF NOT EXISTS tradinglab_senior.instruments (
    symbol text PRIMARY KEY,
    display_name text NOT NULL
);
CREATE TABLE IF NOT EXISTS tradinglab_senior.trade_history (
    event_id integer PRIMARY KEY,
    symbol text NOT NULL REFERENCES tradinglab_senior.instruments,
    executed_at timestamptz NOT NULL,
    price_ticks bigint NOT NULL CHECK (price_ticks > 0),
    units bigint NOT NULL CHECK (units > 0)
);
INSERT INTO tradinglab_senior.instruments VALUES
    ('EUR/USD', 'Euro / US Dollar'),
    ('GBP/USD', 'Pound / US Dollar'),
    ('USD/JPY', 'US Dollar / Yen')
ON CONFLICT DO NOTHING;

INSERT INTO tradinglab_senior.trade_history
SELECT n, (ARRAY['EUR/USD', 'GBP/USD', 'USD/JPY'])[1 + (n / 2) % 3],
       TIMESTAMPTZ '2027-01-10 00:00:00+00' + (n / 2) * INTERVAL '1 second',
       110000 + n % 113, 1 + n % 17
FROM generate_series(1, 12000) AS seed(n)
ON CONFLICT DO NOTHING;
COMMIT;
ANALYZE tradinglab_senior.trade_history;
