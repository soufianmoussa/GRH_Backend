-- V23: Add diplome_id and formation_id FK columns to stored_files
-- to support optional file uploads for diplômes and formations.

-- 1. Add nullable diplome_id column
ALTER TABLE stored_files ADD COLUMN IF NOT EXISTS diplome_id BIGINT;

-- 2. Add nullable formation_id column
ALTER TABLE stored_files ADD COLUMN IF NOT EXISTS formation_id BIGINT;

-- 3. Foreign key for diplome (idempotent)
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.table_constraints
                   WHERE constraint_name = 'fk_stored_file_diplome') THEN
        ALTER TABLE stored_files ADD CONSTRAINT fk_stored_file_diplome
            FOREIGN KEY (diplome_id) REFERENCES diplomes(id);
    END IF;
END$$;

-- 4. Foreign key for formation (idempotent)
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.table_constraints
                   WHERE constraint_name = 'fk_stored_file_formation') THEN
        ALTER TABLE stored_files ADD CONSTRAINT fk_stored_file_formation
            FOREIGN KEY (formation_id) REFERENCES formations(id);
    END IF;
END$$;

-- 5. Indexes for lookup performance
CREATE INDEX IF NOT EXISTS idx_stored_file_diplome ON stored_files(diplome_id);
CREATE INDEX IF NOT EXISTS idx_stored_file_formation ON stored_files(formation_id);
