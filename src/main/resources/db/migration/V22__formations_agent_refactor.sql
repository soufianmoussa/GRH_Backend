-- V22: Refactor formations to use agent_id rather than matricule
-- Matches the new FormationEntity mapping (@JoinColumn name="agent_id").
-- Follows the same pattern as V17 (accidents_maladie), V19 (diplomes),
-- V20 (primes_extra_budgetaires).

-- 1. Add nullable agent_id column
ALTER TABLE formations ADD COLUMN IF NOT EXISTS agent_id BIGINT;

-- 2. Backfill from existing matricule values (if column still exists)
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.columns
               WHERE table_name = 'formations' AND column_name = 'matricule') THEN
        UPDATE formations f
        SET agent_id = a.id
        FROM agent a
        WHERE f.matricule = a.matricule
          AND f.agent_id IS NULL;
    END IF;
END$$;

-- 3. Drop orphan rows so NOT NULL can be enforced safely
DELETE FROM formations WHERE agent_id IS NULL;

-- 4. Enforce NOT NULL
ALTER TABLE formations ALTER COLUMN agent_id SET NOT NULL;

-- 5. Foreign key (idempotent)
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.table_constraints
                   WHERE constraint_name = 'fk_formation_agent') THEN
        ALTER TABLE formations ADD CONSTRAINT fk_formation_agent
            FOREIGN KEY (agent_id) REFERENCES agent(id);
    END IF;
END$$;

-- 6. Index for lookup by agent
CREATE INDEX IF NOT EXISTS idx_formations_agent_id ON formations(agent_id);

-- 7. Drop legacy matricule column
ALTER TABLE formations DROP COLUMN IF EXISTS matricule;
