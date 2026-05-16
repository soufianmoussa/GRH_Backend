-- V21: Drop the orphan formations.agent_id column left behind by a WIP
-- migration (previously recorded as V15 "agent diplomes formations documents"
-- and since removed from flyway_schema_history). FormationEntity still
-- maps the matricule column, so the agent_id NOT NULL constraint was
-- causing every POST /api/formations to fail with a 409.

-- Idempotent: developers whose DB never had the phantom V15 see a no-op.

-- 1. Drop FK if present
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.table_constraints
               WHERE constraint_name = 'fk_formation_agent'
                 AND table_name = 'formations') THEN
        ALTER TABLE formations DROP CONSTRAINT fk_formation_agent;
    END IF;
END$$;

-- 2. Drop index if present
DROP INDEX IF EXISTS idx_formation_agent_id;

-- 3. Drop the column if present
ALTER TABLE formations DROP COLUMN IF EXISTS agent_id;
