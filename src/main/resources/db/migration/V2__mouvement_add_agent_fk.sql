-- V2: Add agent_id foreign key to mouvement table (one-to-many: Agent -> Mouvement)

-- 1. Add nullable column (idempotent)
ALTER TABLE mouvement ADD COLUMN IF NOT EXISTS agent_id BIGINT;

-- 2. Populate agent_id from existing matricule data
UPDATE mouvement m
SET agent_id = a.id
FROM agent a
WHERE m.matricule = a.matricule
  AND m.agent_id IS NULL;

-- 3. Add foreign key constraint (idempotent)
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.table_constraints
                   WHERE constraint_name = 'fk_mouvement_agent') THEN
        ALTER TABLE mouvement ADD CONSTRAINT fk_mouvement_agent
            FOREIGN KEY (agent_id) REFERENCES agent(id);
    END IF;
END$$;

-- 4. Add index for performance (idempotent)
CREATE INDEX IF NOT EXISTS idx_mouvement_agent_id ON mouvement(agent_id);
