-- ============================================================
-- V8: Make stored_files.agent_id nullable
-- Previously handled by SchemaMigration.java (ApplicationRunner hack).
-- Moved into a proper Flyway migration for reproducibility.
-- ============================================================

ALTER TABLE stored_files ALTER COLUMN agent_id DROP NOT NULL;
