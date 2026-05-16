-- V4: Create historiques_soldes_conges table
--     Audit trail for leave balance (SoldeConge) operations:
--     INITIALISATION / AJOUT / DEDUCTION / AJUSTEMENT.

-- 1. Create table (idempotent)
CREATE TABLE IF NOT EXISTS historiques_soldes_conges (
    id               BIGSERIAL     PRIMARY KEY,
    agent_id         BIGINT        NOT NULL,
    annee            INTEGER       NOT NULL,
    type_conge       VARCHAR(30)   NOT NULL,
    type_operation   VARCHAR(20)   NOT NULL,
    ancienne_valeur  INTEGER       NOT NULL,
    variation        INTEGER       NOT NULL,
    nouvelle_valeur  INTEGER       NOT NULL,
    commentaire      VARCHAR(500),
    date_operation   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by       VARCHAR(100)
);

-- 2. Foreign key to agent (idempotent)
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.table_constraints
                   WHERE constraint_name = 'fk_hist_solde_agent') THEN
        ALTER TABLE historiques_soldes_conges
            ADD CONSTRAINT fk_hist_solde_agent
            FOREIGN KEY (agent_id) REFERENCES agent(id);
    END IF;
END $$;

-- 3. Indexes (idempotent)
CREATE INDEX IF NOT EXISTS idx_hist_solde_agent
    ON historiques_soldes_conges (agent_id);

CREATE INDEX IF NOT EXISTS idx_hist_solde_agent_year
    ON historiques_soldes_conges (agent_id, annee);
