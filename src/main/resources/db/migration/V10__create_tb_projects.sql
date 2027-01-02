CREATE TABLE IF NOT EXISTS tb_projects (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    description TEXT,
    color VARCHAR(20),
    status VARCHAR(20) NOT NULL DEFAULT 'active',
    user_id UUID,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_tb_projects_user_id ON tb_projects(user_id);
