-- V20: Refactor primes_extra_budgetaires to use agent_id rather than matricule
-- primes_extra_budgetaires.matricule is replaced with primes_extra_budgetaires.agent_id
-- to match the new PrimeExtraBudgEntity mapping (@JoinColumn name="agent_id").

-- 1. Add nullable agent_id column
ALTER TABLE primes_extra_budgetaires ADD COLUMN IF NOT EXISTS agent_id BIGINT;

-- 2. Backfill from existing matricule values
UPDATE primes_extra_budgetaires p
SET agent_id = a.id
FROM agent a
WHERE p.matricule = a.matricule
  AND p.agent_id IS NULL;

-- 3. Drop orphans so NOT NULL is safe
DELETE FROM primes_extra_budgetaires WHERE agent_id IS NULL;

-- 4. Enforce NOT NULL
ALTER TABLE primes_extra_budgetaires ALTER COLUMN agent_id SET NOT NULL;

-- 5. Foreign key (idempotent)
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.table_constraints
                   WHERE constraint_name = 'fk_peb_agent') THEN
        ALTER TABLE primes_extra_budgetaires ADD CONSTRAINT fk_peb_agent
            FOREIGN KEY (agent_id) REFERENCES agent(id);
    END IF;
END$$;

-- 6. Index for lookup by agent
CREATE INDEX IF NOT EXISTS idx_primes_extra_budg_agent_id ON primes_extra_budgetaires(agent_id);

-- 7. Drop legacy matricule column
ALTER TABLE primes_extra_budgetaires DROP COLUMN IF EXISTS matricule;
