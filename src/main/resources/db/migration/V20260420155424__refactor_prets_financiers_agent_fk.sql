-- 1. Add agent_id column
ALTER TABLE prets_financiers ADD COLUMN agent_id BIGINT;

-- 2. Migrate data by matching matricule
UPDATE prets_financiers pf
SET agent_id = a.id
FROM agent a
WHERE pf.matricule = a.matricule;

-- 3. Enforce NOT NULL on agent_id
ALTER TABLE prets_financiers ALTER COLUMN agent_id SET NOT NULL;

-- 4. Add the foreign key constraint
ALTER TABLE prets_financiers
    ADD CONSTRAINT fk_prets_financiers_agent
        FOREIGN KEY (agent_id) REFERENCES agent(id);

-- 5. Drop the old matricule column
ALTER TABLE prets_financiers DROP COLUMN matricule;
