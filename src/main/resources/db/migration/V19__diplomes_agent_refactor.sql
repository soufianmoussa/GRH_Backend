-- V19: Refactor diplomes to use agent_id rather than matricule string
-- diplomes.matricule (VARCHAR) is replaced with diplomes.agent_id (BIGINT FK)
-- to match the new DiplomeEntity mapping (@JoinColumn name="agent_id").

-- 1. Add nullable agent_id column
ALTER TABLE diplomes ADD COLUMN IF NOT EXISTS agent_id BIGINT;

-- 2. Backfill from existing matricule values
UPDATE diplomes d
SET agent_id = a.id
FROM agent a
WHERE d.matricule = a.matricule
  AND d.agent_id IS NULL;

-- 3. Drop orphaned rows so NOT NULL can be applied safely
DELETE FROM diplomes WHERE agent_id IS NULL;

-- 4. Enforce NOT NULL
ALTER TABLE diplomes ALTER COLUMN agent_id SET NOT NULL;

-- 5. Foreign key (idempotent)
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.table_constraints
                   WHERE constraint_name = 'fk_diplome_agent') THEN
        ALTER TABLE diplomes ADD CONSTRAINT fk_diplome_agent
            FOREIGN KEY (agent_id) REFERENCES agent(id);
    END IF;
END$$;

-- 6. Index for lookup by agent
CREATE INDEX IF NOT EXISTS idx_diplomes_agent_id ON diplomes(agent_id);

-- 7. Drop legacy matricule column
ALTER TABLE diplomes DROP COLUMN IF EXISTS matricule;
