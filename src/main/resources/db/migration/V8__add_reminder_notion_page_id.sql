ALTER TABLE tb_reminders
    ADD COLUMN IF NOT EXISTS notion_page_id VARCHAR(100);
