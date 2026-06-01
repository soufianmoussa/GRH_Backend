-- =============================================================================
-- Diplomes & Echelle referentials refactor — entity FKs to plain VARCHAR
-- -----------------------------------------------------------------------------
-- Removes the four referential tables (niveaux_diplome, specialites,
-- etablissements, types_etablissement) and the now-orphan formations_initiales,
-- replacing the foreign-key columns on `diplomes` and `situation_echelle`
-- with free-text VARCHAR columns. The UI uses curated suggestion lists with a
-- p-autoComplete component, so we keep referential consistency at the UI layer
-- and let the database store plain strings.
--
-- Migration steps:
--   1. Add new VARCHAR columns on `diplomes` and `situation_echelle`.
--   2. Backfill them from the existing referentials via the FK ids.
--   3. Drop FK constraints + id columns.
--   4. Drop the now-unused referential tables.
--
-- Engine: PostgreSQL.
-- =============================================================================

-- -------------------------------------------------------------------
-- 1. New VARCHAR columns
-- -------------------------------------------------------------------
ALTER TABLE diplomes ADD COLUMN IF NOT EXISTS niveau        VARCHAR(100);
ALTER TABLE diplomes ADD COLUMN IF NOT EXISTS specialite    VARCHAR(200);
ALTER TABLE diplomes ADD COLUMN IF NOT EXISTS etablissement VARCHAR(200);

ALTER TABLE situation_echelle ADD COLUMN IF NOT EXISTS niveau_diplome VARCHAR(100);

-- -------------------------------------------------------------------
-- 2. Backfill from referentials (best-effort: keeps the libelle)
-- -------------------------------------------------------------------
UPDATE diplomes d
SET niveau = n.libelle
FROM niveaux_diplome n
WHERE d.niveau_id = n.id
  AND d.niveau IS NULL;

UPDATE diplomes d
SET specialite = s.libelle
FROM specialites s
WHERE d.specialite_id = s.id
  AND d.specialite IS NULL;

UPDATE diplomes d
SET etablissement = e.libelle
FROM etablissements e
WHERE d.etablissement_id = e.id
  AND d.etablissement IS NULL;

UPDATE situation_echelle se
SET niveau_diplome = n.libelle
FROM niveaux_diplome n
WHERE se.niveau_diplome_id = n.id
  AND se.niveau_diplome IS NULL;

-- -------------------------------------------------------------------
-- 3. Drop FK constraints + legacy id columns
-- -------------------------------------------------------------------
ALTER TABLE diplomes DROP CONSTRAINT IF EXISTS fk_diplome_niveau;
ALTER TABLE diplomes DROP CONSTRAINT IF EXISTS fk_diplome_etab;
ALTER TABLE diplomes DROP CONSTRAINT IF EXISTS fk_diplome_spec;
ALTER TABLE diplomes DROP COLUMN IF EXISTS niveau_id;
ALTER TABLE diplomes DROP COLUMN IF EXISTS etablissement_id;
ALTER TABLE diplomes DROP COLUMN IF EXISTS specialite_id;

ALTER TABLE situation_echelle DROP CONSTRAINT IF EXISTS fk_echelle_niveau;
ALTER TABLE situation_echelle DROP COLUMN IF EXISTS niveau_diplome_id;

-- -------------------------------------------------------------------
-- 4. Drop the now-unused referential tables.
--    `CASCADE` cleans up the internal FKs:
--      - specialites.formation_initiale_id -> formations_initiales
--      - etablissements.type_etab_id       -> types_etablissement
--    Drop child tables first to avoid noise, but CASCADE is the safety net.
-- -------------------------------------------------------------------
DROP TABLE IF EXISTS specialites           CASCADE;
DROP TABLE IF EXISTS formations_initiales  CASCADE;
DROP TABLE IF EXISTS etablissements        CASCADE;
DROP TABLE IF EXISTS types_etablissement   CASCADE;
DROP TABLE IF EXISTS niveaux_diplome       CASCADE;
