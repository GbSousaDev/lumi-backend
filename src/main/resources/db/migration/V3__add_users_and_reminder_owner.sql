CREATE TABLE IF NOT EXISTS tb_users (
    id UUID PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255),
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE tb_reminders ADD COLUMN IF NOT EXISTS user_id UUID;
CREATE INDEX IF NOT EXISTS idx_tb_reminders_user_time ON tb_reminders (user_id, reminder_time);
CREATE INDEX IF NOT EXISTS idx_tb_reminders_user_completed_time ON tb_reminders (user_id, completed, reminder_time);
