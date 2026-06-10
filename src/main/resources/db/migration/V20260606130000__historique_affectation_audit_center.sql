-- =============================================================================
-- Audit center refactor of historique_affectation
--
-- Promotes the historique_affectation table from a thin movement log to a full
-- audit table by adding: explicit movement type, status, performedBy, motif,
-- agent / poste / unite foreign keys, agent name snapshots, and createdAt.
-- Legacy text columns (ancienne_imp_budg / nouvelle_imp_budg / ancienne_localite
-- / nouvelle_localite) are kept for back-compat and as the source of truth for
-- the backfill.
-- =============================================================================

ALTER TABLE historique_affectation
    ADD COLUMN type               VARCHAR(20),
    ADD COLUMN statut             VARCHAR(20),
    ADD COLUMN performed_by       VARCHAR(120),
    ADD COLUMN motif              VARCHAR(500),
    ADD COLUMN agent_id           BIGINT,
    ADD COLUMN ancien_poste_id    BIGINT,
    ADD COLUMN nouveau_poste_id   BIGINT,
    ADD COLUMN ancienne_unite_id  BIGINT,
    ADD COLUMN nouvelle_unite_id  BIGINT,
    ADD COLUMN agent_nom_snapshot     VARCHAR(120),
    ADD COLUMN agent_prenom_snapshot  VARCHAR(120),
    ADD COLUMN created_at         TIMESTAMP;

ALTER TABLE historique_affectation
    ADD CONSTRAINT fk_hist_aff_agent           FOREIGN KEY (agent_id)          REFERENCES agent(id),
    ADD CONSTRAINT fk_hist_aff_ancien_poste    FOREIGN KEY (ancien_poste_id)   REFERENCES postes(id),
    ADD CONSTRAINT fk_hist_aff_nouveau_poste   FOREIGN KEY (nouveau_poste_id)  REFERENCES postes(id),
    ADD CONSTRAINT fk_hist_aff_ancienne_unite  FOREIGN KEY (ancienne_unite_id) REFERENCES unites_structurelles(id),
    ADD CONSTRAINT fk_hist_aff_nouvelle_unite  FOREIGN KEY (nouvelle_unite_id) REFERENCES unites_structurelles(id);

-- -----------------------------------------------------------------------------
-- Backfill
-- -----------------------------------------------------------------------------

-- 1. Movement type — inferred from null pattern of the legacy text columns.
UPDATE historique_affectation
SET type = CASE
        WHEN ancienne_imp_budg IS NULL AND nouvelle_imp_budg IS NOT NULL THEN 'CREATION'
        WHEN nouvelle_imp_budg IS NULL AND ancienne_imp_budg IS NOT NULL THEN 'CLOTURE'
        WHEN ancienne_imp_budg IS NOT NULL AND nouvelle_imp_budg IS NOT NULL THEN 'TRANSFERT'
        ELSE 'CREATION'
    END
WHERE type IS NULL;

-- 2. Resulting statut — CLOTUREE iff the movement leaves the agent without a new poste.
UPDATE historique_affectation
SET statut = CASE
        WHEN nouvelle_imp_budg IS NULL THEN 'CLOTUREE'
        ELSE 'ACTIVE'
    END
WHERE statut IS NULL;

-- 3. Agent FK + name snapshots — match on matricule.
UPDATE historique_affectation h
SET agent_id              = a.id,
    agent_nom_snapshot    = a.nom,
    agent_prenom_snapshot = a.prenom
FROM agent a
WHERE h.agent_id IS NULL
  AND a.matricule = h.matricule;

-- 4. Poste FKs — match on poste.code_court.
UPDATE historique_affectation h
SET ancien_poste_id = p.id
FROM postes p
WHERE h.ancien_poste_id IS NULL
  AND h.ancienne_imp_budg IS NOT NULL
  AND p.code_court = h.ancienne_imp_budg;

UPDATE historique_affectation h
SET nouveau_poste_id = p.id
FROM postes p
WHERE h.nouveau_poste_id IS NULL
  AND h.nouvelle_imp_budg IS NOT NULL
  AND p.code_court = h.nouvelle_imp_budg;

-- 5. Unite FKs — the localite snapshot is "posteLabel — uniteLibelle" with an em-dash.
--    Accept the em-dash separator (U+2014) primarily and fall back to ASCII " - ".
--    Real units have a non-empty libelle, so an empty split_part will not match.
UPDATE historique_affectation h
SET ancienne_unite_id = u.id
FROM unites_structurelles u
WHERE h.ancienne_unite_id IS NULL
  AND h.ancienne_localite IS NOT NULL
  AND (
        u.libelle = split_part(h.ancienne_localite, ' — ', 2)
     OR u.libelle = split_part(h.ancienne_localite, ' - ', 2)
  );

UPDATE historique_affectation h
SET nouvelle_unite_id = u.id
FROM unites_structurelles u
WHERE h.nouvelle_unite_id IS NULL
  AND h.nouvelle_localite IS NOT NULL
  AND (
        u.libelle = split_part(h.nouvelle_localite, ' — ', 2)
     OR u.libelle = split_part(h.nouvelle_localite, ' - ', 2)
  );

-- 6. created_at — fall back to date_effet at midnight for legacy rows.
UPDATE historique_affectation
SET created_at = date_effet::timestamp
WHERE created_at IS NULL;

-- -----------------------------------------------------------------------------
-- Indexes
-- -----------------------------------------------------------------------------
CREATE INDEX idx_hist_aff_agent_id      ON historique_affectation(agent_id);
CREATE INDEX idx_hist_aff_type          ON historique_affectation(type);
CREATE INDEX idx_hist_aff_created_at    ON historique_affectation(created_at DESC);
CREATE INDEX idx_hist_aff_ancien_poste  ON historique_affectation(ancien_poste_id);
CREATE INDEX idx_hist_aff_nouveau_poste ON historique_affectation(nouveau_poste_id);
CREATE INDEX idx_hist_aff_ancienne_unite ON historique_affectation(ancienne_unite_id);
CREATE INDEX idx_hist_aff_nouvelle_unite ON historique_affectation(nouvelle_unite_id);
