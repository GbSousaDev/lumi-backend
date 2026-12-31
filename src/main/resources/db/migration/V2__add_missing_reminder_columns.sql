-- Ensure schema is compatible when tb_reminders already existed (older version)
ALTER TABLE tb_reminders ADD COLUMN IF NOT EXISTS created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE tb_reminders ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;

-- Backfill safety (for rows that might exist with nulls in older/manual schemas)
UPDATE tb_reminders SET created_at = CURRENT_TIMESTAMP WHERE created_at IS NULL;
UPDATE tb_reminders SET updated_at = CURRENT_TIMESTAMP WHERE updated_at IS NULL;
