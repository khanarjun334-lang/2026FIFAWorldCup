ALTER TABLE publication_snapshots
  ADD COLUMN fact_key VARCHAR(100) NULL AFTER entity_id;

UPDATE publication_snapshots
SET fact_key = JSON_UNQUOTE(JSON_EXTRACT(snapshot_json, '$.factKey'))
WHERE fact_key IS NULL;

ALTER TABLE publication_snapshots
  MODIFY COLUMN fact_key VARCHAR(100) NOT NULL;

ALTER TABLE publication_snapshots
  DROP INDEX uk_publication_snapshots_batch_entity;

CREATE INDEX idx_publication_snapshots_entity_fact
  ON publication_snapshots (entity_type, entity_id, fact_key);

CREATE INDEX idx_publication_snapshots_current_fact
  ON publication_snapshots (entity_type, entity_id, fact_key, is_current);

ALTER TABLE publication_snapshots
  ADD UNIQUE KEY uk_publication_snapshots_batch_entity_fact (
    publication_batch_id,
    entity_type,
    entity_id,
    fact_key
  );
