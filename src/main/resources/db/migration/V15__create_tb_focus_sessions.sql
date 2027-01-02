CREATE TABLE IF NOT EXISTS tb_focus_sessions (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255),
    planned_minutes INTEGER NOT NULL DEFAULT 25,
    actual_minutes INTEGER NOT NULL DEFAULT 0,
    started_at TIMESTAMP,
    ended_at TIMESTAMP,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    notes TEXT,
    user_id UUID,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_tb_focus_sessions_user_id ON tb_focus_sessions(user_id);
CREATE INDEX IF NOT EXISTS idx_tb_focus_sessions_created_at ON tb_focus_sessions(created_at);
