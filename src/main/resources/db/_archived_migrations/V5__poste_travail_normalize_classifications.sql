-- ============================================================================
-- V5: Normalize PosteTravail classification fields
-- Replace String columns with proper FK references
-- Old String columns are kept temporarily for compatibility
-- ============================================================================

-- Step 1: Add new FK columns
ALTER TABLE poste_travail ADD COLUMN IF NOT EXISTS famille_professionnelle_id BIGINT;
ALTER TABLE poste_travail ADD COLUMN IF NOT EXISTS famille_emploi_id BIGINT;
ALTER TABLE poste_travail ADD COLUMN IF NOT EXISTS emploi_id BIGINT;

-- Step 2: Migrate existing String data to FK references by matching labels
-- NOTE: These UPDATE statements match by name. If the String values don't
-- exactly match the reference table labels, some rows will remain NULL.

-- 2a: Famille professionnelle
UPDATE poste_travail pt
SET famille_professionnelle_id = fp.id
FROM famille_professionnelle fp
WHERE LOWER(TRIM(pt.famille_professionnelle)) = LOWER(TRIM(fp.famille))
  AND pt.famille_professionnelle IS NOT NULL
  AND pt.famille_professionnelle_id IS NULL;

-- 2b: Famille d'emploi
UPDATE poste_travail pt
SET famille_emploi_id = fe.id
FROM famille_emploi fe
WHERE LOWER(TRIM(pt.famille_emploi)) = LOWER(TRIM(fe.familles_emploi))
  AND pt.famille_emploi IS NOT NULL
  AND pt.famille_emploi_id IS NULL;

-- 2c: Emploi
UPDATE poste_travail pt
SET emploi_id = e.id
FROM emploi e
WHERE LOWER(TRIM(pt.emploi)) = LOWER(TRIM(e.emploi))
  AND pt.emploi IS NOT NULL
  AND pt.emploi_id IS NULL;

-- Step 3: Add FK constraints (guarded)
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_pt_famille_professionnelle') THEN
        ALTER TABLE poste_travail ADD CONSTRAINT fk_pt_famille_professionnelle
            FOREIGN KEY (famille_professionnelle_id) REFERENCES famille_professionnelle(id);
    END IF;
END $$;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_pt_famille_emploi') THEN
        ALTER TABLE poste_travail ADD CONSTRAINT fk_pt_famille_emploi
            FOREIGN KEY (famille_emploi_id) REFERENCES famille_emploi(id);
    END IF;
END $$;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_pt_emploi') THEN
        ALTER TABLE poste_travail ADD CONSTRAINT fk_pt_emploi
            FOREIGN KEY (emploi_id) REFERENCES emploi(id);
    END IF;
END $$;
