-- ============================================================================
-- V4: Add proper FK column poste_travail_id to postes table
-- Replaces the old raw Long field poste_de_travail_id
-- ============================================================================

-- Step 1: Add the new FK column (nullable to allow safe migration)
ALTER TABLE postes ADD COLUMN IF NOT EXISTS poste_travail_id BIGINT;

-- Step 2: Migrate existing data from the old raw Long column (if it has data)
UPDATE postes
SET poste_travail_id = poste_de_travail_id
WHERE poste_de_travail_id IS NOT NULL
  AND poste_travail_id IS NULL;

-- Step 3: Add FK constraint (guarded)
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_poste_poste_travail') THEN
        ALTER TABLE postes ADD CONSTRAINT fk_poste_poste_travail
            FOREIGN KEY (poste_travail_id) REFERENCES poste_travail(id);
    END IF;
END $$;
