CREATE TABLE IF NOT EXISTS applied_event (
  event_id text PRIMARY KEY,
  instrument text NOT NULL,
  delta bigint NOT NULL
);
CREATE TABLE IF NOT EXISTS inventory_view (
  instrument text PRIMARY KEY,
  units bigint NOT NULL
);

-- One transaction owns the dedup check and the projection update.
CREATE OR REPLACE FUNCTION apply_inventory_event(p_id text, p_instrument text, p_delta bigint)
RETURNS boolean LANGUAGE plpgsql AS $$
DECLARE saved applied_event%ROWTYPE;
BEGIN
  INSERT INTO applied_event(event_id, instrument, delta) VALUES (p_id, p_instrument, p_delta)
    ON CONFLICT (event_id) DO NOTHING;
  IF NOT FOUND THEN
    SELECT * INTO saved FROM applied_event WHERE event_id = p_id;
    IF saved.instrument IS DISTINCT FROM p_instrument OR saved.delta IS DISTINCT FROM p_delta THEN
      RAISE EXCEPTION 'conflicting business event';
    END IF;
    RETURN false;
  END IF;

  INSERT INTO inventory_view (instrument, units) VALUES (p_instrument, p_delta)
    ON CONFLICT (instrument) DO UPDATE SET units = inventory_view.units + EXCLUDED.units;
  RETURN true;
END;
$$;
