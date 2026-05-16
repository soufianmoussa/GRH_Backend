-- V14 : Table des demandes de modification (bancaire / enfant) avec workflow approbation

CREATE TABLE demandes_modification (
    id              BIGSERIAL       PRIMARY KEY,
    agent_id        BIGINT          NOT NULL REFERENCES agent(id),
    type            VARCHAR(20)     NOT NULL,
    statut          VARCHAR(20)     NOT NULL DEFAULT 'EN_ATTENTE',
    payload         TEXT,
    date_creation   TIMESTAMP       NOT NULL DEFAULT NOW(),
    date_traitement TIMESTAMP,
    traite_par      VARCHAR(255),
    commentaire_admin VARCHAR(500)
);

CREATE INDEX idx_dm_agent  ON demandes_modification(agent_id);
CREATE INDEX idx_dm_statut ON demandes_modification(statut);
CREATE INDEX idx_dm_type   ON demandes_modification(type);

-- Lien optionnel stored_files -> demande_modification
ALTER TABLE stored_files ADD COLUMN demande_modification_id BIGINT REFERENCES demandes_modification(id);
CREATE INDEX idx_stored_file_demande_modif ON stored_files(demande_modification_id);
