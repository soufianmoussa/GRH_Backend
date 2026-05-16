-- V10: Refactor indemnites_complementaires and indemnites_permanentes to use agent_id rather than matricule string

-- 1. Add agent_id columns
ALTER TABLE indemnites_complementaires ADD COLUMN IF NOT EXISTS agent_id BIGINT;
ALTER TABLE indemnites_permanentes ADD COLUMN IF NOT EXISTS agent_id BIGINT;

-- 2. Migrate data by linking on the existing matricules
UPDATE indemnites_complementaires m
SET agent_id = a.id
FROM agent a
WHERE m.matricule = a.matricule AND m.agent_id IS NULL;

UPDATE indemnites_permanentes m
SET agent_id = a.id
FROM agent a
WHERE m.matricule = a.matricule AND m.agent_id IS NULL;

-- 3. Delete orphans that could not be matched to an existing agent
DELETE FROM indemnites_complementaires WHERE agent_id IS NULL;
DELETE FROM indemnites_permanentes WHERE agent_id IS NULL;

-- 4. Mark agent_id as NOT NULL
ALTER TABLE indemnites_complementaires ALTER COLUMN agent_id SET NOT NULL;
ALTER TABLE indemnites_permanentes ALTER COLUMN agent_id SET NOT NULL;

-- 5. Add Foreign Key Constraints
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.table_constraints 
                   WHERE constraint_name = 'fk_indemnites_comp_agent') THEN
        ALTER TABLE indemnites_complementaires ADD CONSTRAINT fk_indemnites_comp_agent
        FOREIGN KEY (agent_id) REFERENCES agent (id);
    END IF;
    
    IF NOT EXISTS (SELECT 1 FROM information_schema.table_constraints 
                   WHERE constraint_name = 'fk_indemnites_perm_agent') THEN
        ALTER TABLE indemnites_permanentes ADD CONSTRAINT fk_indemnites_perm_agent
        FOREIGN KEY (agent_id) REFERENCES agent (id);
    END IF;
END $$;

-- 6. Add Indexes
CREATE INDEX IF NOT EXISTS idx_indem_comp_agent_id ON indemnites_complementaires(agent_id);
CREATE INDEX IF NOT EXISTS idx_indem_perm_agent_id ON indemnites_permanentes(agent_id);

-- 7. Drop legacy matricule columns
ALTER TABLE indemnites_complementaires DROP COLUMN IF EXISTS matricule;
ALTER TABLE indemnites_permanentes DROP COLUMN IF EXISTS matricule;
