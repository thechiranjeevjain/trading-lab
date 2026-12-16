-- Reference for the Day 26 round. Run senior_lab.sql first in the owned disposable database.
WITH ranked AS (
    SELECT i.display_name, t.symbol, t.event_id, t.executed_at, t.units,
           row_number() OVER (PARTITION BY t.symbol ORDER BY t.executed_at DESC, t.event_id DESC) AS position
    FROM tradinglab_senior.trade_history AS t
    JOIN tradinglab_senior.instruments AS i USING (symbol)
)
SELECT display_name, symbol, event_id, executed_at, units
FROM ranked WHERE position <= 3 ORDER BY symbol, position;

EXPLAIN (ANALYZE, BUFFERS)
SELECT event_id, executed_at, units FROM tradinglab_senior.trade_history
WHERE symbol = 'EUR/USD' ORDER BY executed_at DESC, event_id DESC LIMIT 25;

CREATE INDEX IF NOT EXISTS trade_history_recent_by_symbol
    ON tradinglab_senior.trade_history (symbol, executed_at DESC, event_id DESC);
ANALYZE tradinglab_senior.trade_history;

EXPLAIN (ANALYZE, BUFFERS)
SELECT event_id, executed_at, units FROM tradinglab_senior.trade_history
WHERE symbol = 'EUR/USD' ORDER BY executed_at DESC, event_id DESC LIMIT 25;

-- To practise the concurrent case, apply infrastructure/docker/postgres/schema.sql first.
-- Terminal 1: BEGIN; SELECT apply_inventory_event('senior-retry-lab1','LAB/SENIOR',7);
-- Terminal 2: BEGIN; SELECT apply_inventory_event('senior-retry-lab1','LAB/SENIOR',7);
-- In Terminal 1: COMMIT. Observe Terminal 2's return value, then COMMIT there.
-- The final value for LAB/SENIOR increases exactly once by 7 in a fresh lab.
-- Use a fresh synthetic ID and instrument for a new attempt.
