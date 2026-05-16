-- V17: Refactor accidents_maladie to use agent_id rather than matricule string
-- Note: accidents_maladie was originally created in V1 with a matricule column.
-- This migration backfills agent_id from the existing matricule relation,
-- then drops the matricule column so the entity can rely on the FK alone.

-- 1. Add nullable agent_id column
ALTER TABLE accidents_maladie ADD COLUMN IF NOT EXISTS agent_id BIGINT;

-- 2. Populate agent_id from existing matricule values
UPDATE accidents_maladie m
SET agent_id = a.id
FROM agent a
WHERE m.matricule = a.matricule
  AND m.agent_id IS NULL;

-- 3. Drop orphan rows so NOT NULL can be enforced safely
DELETE FROM accidents_maladie WHERE agent_id IS NULL;

-- 4. Enforce NOT NULL
ALTER TABLE accidents_maladie ALTER COLUMN agent_id SET NOT NULL;

-- 5. Add foreign key (idempotent)
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.table_constraints
                   WHERE constraint_name = 'fk_am_agent') THEN
        ALTER TABLE accidents_maladie ADD CONSTRAINT fk_am_agent
            FOREIGN KEY (agent_id) REFERENCES agent(id);
    END IF;
END$$;

-- 6. Index for query performance
CREATE INDEX IF NOT EXISTS idx_accidents_maladie_agent_id ON accidents_maladie(agent_id);

-- 7. Drop legacy matricule column
ALTER TABLE accidents_maladie DROP COLUMN IF EXISTS matricule;
