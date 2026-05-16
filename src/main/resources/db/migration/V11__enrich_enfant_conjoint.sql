-- Enrichissement des tables enfant et conjoint avec les champs manquants

-- 1. Enfant : niveau scolaire
ALTER TABLE agent_enfant ADD COLUMN niveau_scolaire VARCHAR(50);

-- 2. Conjoint : lieu, nationalité, date de situation, matricule
ALTER TABLE agent_conjoint ADD COLUMN lieu VARCHAR(80);
ALTER TABLE agent_conjoint ADD COLUMN nationalite VARCHAR(50);
ALTER TABLE agent_conjoint ADD COLUMN date_situation DATE;
ALTER TABLE agent_conjoint ADD COLUMN matricule VARCHAR(20);
