-- =========================
-- BASIC SETUP
-- =========================

CREATE EXTENSION IF NOT EXISTS postgis;

-- =========================
-- EVENT STORE (RAW EVENTS)
-- =========================

CREATE TABLE IF NOT EXISTS seismic_events (
    id BIGSERIAL PRIMARY KEY,

    event_id VARCHAR(64) NOT NULL,
    magnitude DOUBLE PRECISION,
    place TEXT,
    time_epoch_ms BIGINT NOT NULL,

    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    depth_km DOUBLE PRECISION,

    source VARCHAR(32),

    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_seismic_events_event_id
    ON seismic_events (event_id);

CREATE INDEX IF NOT EXISTS idx_seismic_events_time
    ON seismic_events (time_epoch_ms);

CREATE INDEX IF NOT EXISTS idx_seismic_events_location
    ON seismic_events (latitude, longitude);

CREATE UNIQUE INDEX IF NOT EXISTS uq_seismic_events_event_id 
    ON seismic_events (event_id);
