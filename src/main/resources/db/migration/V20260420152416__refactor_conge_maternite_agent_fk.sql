-- V22: Refactor conges_maternite to use agent_id foreign key instead of matricule

-- 1. Add agent_id column
ALTER TABLE conges_maternite ADD COLUMN agent_id BIGINT;

-- 2. Migrate existing data based on matricule mapping
UPDATE conges_maternite cm
SET agent_id = a.id
FROM agent a
WHERE cm.matricule = a.matricule;

-- 3. Clean up any orphaned records that did not map (required for NOT NULL constraint)
DELETE FROM conges_maternite WHERE agent_id IS NULL;

-- 4. Enforce NOT NULL
ALTER TABLE conges_maternite ALTER COLUMN agent_id SET NOT NULL;

-- 5. Drop the legacy matricule column
ALTER TABLE conges_maternite DROP COLUMN matricule;

-- 6. Create the foreign key constraint
ALTER TABLE conges_maternite ADD CONSTRAINT fk_cm_agent FOREIGN KEY (agent_id) REFERENCES agent(id);
