ALTER TABLE tb_reminders ADD COLUMN IF NOT EXISTS color VARCHAR(32);
UPDATE tb_reminders SET color = '#792BFF' WHERE color IS NULL;
