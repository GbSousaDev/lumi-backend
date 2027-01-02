CREATE TABLE IF NOT EXISTS tb_habits (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    color VARCHAR(20),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    user_id UUID,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_tb_habits_user_id ON tb_habits(user_id);

CREATE TABLE IF NOT EXISTS tb_habit_entries (
    id BIGSERIAL PRIMARY KEY,
    habit_id BIGINT NOT NULL,
    user_id UUID,
    entry_date DATE NOT NULL,
    completed BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_tb_habit_entries_habit_date UNIQUE (habit_id, entry_date)
);

CREATE INDEX IF NOT EXISTS idx_tb_habit_entries_user_date ON tb_habit_entries(user_id, entry_date);
CREATE INDEX IF NOT EXISTS idx_tb_habit_entries_habit ON tb_habit_entries(habit_id);
