-- ============================================================
-- V7: Final cleanup — drop legacy tables and deprecated columns
-- ============================================================

-- 1. Drop legacy tables (IF EXISTS for safety)
DROP TABLE IF EXISTS liaisons_structurelles CASCADE;
DROP TABLE IF EXISTS liaisons_unite_poste CASCADE;
DROP TABLE IF EXISTS post_fonctions CASCADE;
DROP TABLE IF EXISTS affectations_tuteur_poste CASCADE;
DROP TABLE IF EXISTS poste_occupe CASCADE;
DROP TABLE IF EXISTS relation_poste_activite CASCADE;
DROP TABLE IF EXISTS affectation_poste_unite CASCADE;

-- 2. Remove deprecated columns from poste_travail
ALTER TABLE poste_travail DROP COLUMN IF EXISTS famille_professionnelle;
ALTER TABLE poste_travail DROP COLUMN IF EXISTS famille_emploi;
ALTER TABLE poste_travail DROP COLUMN IF EXISTS emploi;

-- 3. Remove deprecated column from postes
ALTER TABLE postes DROP COLUMN IF EXISTS poste_de_travail_id;

-- 4. Add NOT NULL constraints where safe
-- (poste_travail_id on activite is already NOT NULL from V6)

-- 5. Add indexes for FK columns (IF NOT EXISTS for safety)
CREATE INDEX IF NOT EXISTS idx_postes_poste_travail_id ON postes (poste_travail_id);
CREATE INDEX IF NOT EXISTS idx_postes_unite_id ON postes (unite_id);
CREATE INDEX IF NOT EXISTS idx_postes_fonction_id ON postes (fonction_id);
CREATE INDEX IF NOT EXISTS idx_poste_travail_famille_prof_id ON poste_travail (famille_professionnelle_id);
CREATE INDEX IF NOT EXISTS idx_poste_travail_famille_emploi_id ON poste_travail (famille_emploi_id);
CREATE INDEX IF NOT EXISTS idx_poste_travail_emploi_id ON poste_travail (emploi_id);
CREATE INDEX IF NOT EXISTS idx_activite_poste_travail_id ON activite (poste_travail_id);
CREATE INDEX IF NOT EXISTS idx_affectations_agent_poste_agent_id ON affectations_agent_poste (agent_id);
CREATE INDEX IF NOT EXISTS idx_affectations_agent_poste_poste_id ON affectations_agent_poste (poste_id);
CREATE INDEX IF NOT EXISTS idx_affectations_agent_poste_statut ON affectations_agent_poste (statut);
