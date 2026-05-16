-- V8: Refactor actes_visa to use agent_id rather than matricule string

-- 1. Add nullable column
ALTER TABLE actes_visa ADD COLUMN IF NOT EXISTS agent_id BIGINT;

-- 2. Populate agent_id from existing matricule data if any exists
UPDATE actes_visa m
SET agent_id = a.id
FROM agent a
WHERE m.matricule = a.matricule
  AND m.agent_id IS NULL;

-- 3. Delete any rows that couldn't be matched so we can enforce NOT NULL safely 
-- (Since we exclusively rely on seeders here, this safely drops orphaned dummy rows)
DELETE FROM actes_visa WHERE agent_id IS NULL;

-- 4. Apply NOT NULL constraint now that orphaned rows are gone
ALTER TABLE actes_visa ALTER COLUMN agent_id SET NOT NULL;

-- 5. Add foreign key constraint (idempotent block)
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.table_constraints
                   WHERE constraint_name = 'fk_actes_visa_agent') THEN
        ALTER TABLE actes_visa ADD CONSTRAINT fk_actes_visa_agent
            FOREIGN KEY (agent_id) REFERENCES agent(id);
    END IF;
END$$;

-- 6. Add index for performance
CREATE INDEX IF NOT EXISTS idx_actes_visa_agent_id ON actes_visa(agent_id);

-- 7. Drop the old matricule column since we no longer track it in the Entity
ALTER TABLE actes_visa DROP COLUMN IF EXISTS matricule;
