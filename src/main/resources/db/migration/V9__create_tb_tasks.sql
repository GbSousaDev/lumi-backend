CREATE TABLE IF NOT EXISTS tb_tasks (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    due_date DATE,
    priority VARCHAR(20) NOT NULL DEFAULT 'medium',
    category VARCHAR(60),
    color VARCHAR(20),
    user_id UUID,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_tb_tasks_user_id ON tb_tasks(user_id);
CREATE INDEX IF NOT EXISTS idx_tb_tasks_due_date ON tb_tasks(due_date);
