ALTER TABLE tb_reminders
    ADD COLUMN IF NOT EXISTS recurrence_type VARCHAR(20) NOT NULL DEFAULT 'none',
    ADD COLUMN IF NOT EXISTS recurrence_days VARCHAR(50),
    ADD COLUMN IF NOT EXISTS recurrence_until DATE,
    ADD COLUMN IF NOT EXISTS excluded_dates TEXT;
