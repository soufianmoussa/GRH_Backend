-- V13: Permet à un agent d'avoir plusieurs adresses (PRINCIPALE, SECONDAIRE, ...).
-- - Lève la contrainte 1-1 (unique sur agent_id).
-- - Renomme `type_adresse` en `type` et le rend NOT NULL (enum TypeAdresse).
-- - Backfill les lignes existantes à 'PRINCIPALE'.
-- - Garantit au plus une adresse PRINCIPALE par agent via un index unique partiel.

ALTER TABLE agent_adresse DROP CONSTRAINT IF EXISTS uk_adresse_agent;

ALTER TABLE agent_adresse RENAME COLUMN type_adresse TO type;

UPDATE agent_adresse SET type = 'PRINCIPALE' WHERE type IS NULL OR type = '';

ALTER TABLE agent_adresse ALTER COLUMN type SET NOT NULL;

CREATE INDEX IF NOT EXISTS idx_agent_adresse_agent ON agent_adresse(agent_id);

CREATE UNIQUE INDEX uk_agent_adresse_principale
    ON agent_adresse(agent_id)
    WHERE type = 'PRINCIPALE';
