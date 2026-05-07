CREATE SCHEMA IF NOT EXISTS xlevon;

CREATE TABLE IF NOT EXISTS xlevon.mission_kafka_outbox (
    id BIGSERIAL PRIMARY KEY,
    mission_id INT NOT NULL,
    trace_id VARCHAR(64) NOT NULL,
    keywords TEXT,
    site TEXT,
    created_at TIMESTAMPTZ DEFAULT now(),
    CONSTRAINT uq_mission_kafka_trace UNIQUE (trace_id)
);

CREATE TABLE IF NOT EXISTS xlevon.crawler_idempotent (
    id BIGSERIAL PRIMARY KEY,
    mission_id INT NOT NULL,
    trace_id VARCHAR(64) NOT NULL,
    processed_at TIMESTAMPTZ DEFAULT now(),
    CONSTRAINT uq_crawler_idem UNIQUE (mission_id, trace_id)
);
