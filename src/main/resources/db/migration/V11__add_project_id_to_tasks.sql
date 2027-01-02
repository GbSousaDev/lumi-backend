ALTER TABLE tb_tasks
    ADD COLUMN IF NOT EXISTS project_id BIGINT;

CREATE INDEX IF NOT EXISTS idx_tb_tasks_project_id ON tb_tasks(project_id);
