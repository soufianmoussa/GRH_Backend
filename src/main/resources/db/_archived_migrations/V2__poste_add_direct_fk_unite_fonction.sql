-- ============================================================================
-- Migration: Add direct FK columns to postes table
-- Context:   Replaces the indirect liaison tables:
--              - liaisons_unite_poste  (Poste <-> Unite link)
--              - post_fonctions        (Poste <-> Fonction link)
-- ============================================================================

-- STEP 1: Add new nullable columns (IF NOT EXISTS for idempotency)
-- ============================================================================
ALTER TABLE postes ADD COLUMN IF NOT EXISTS unite_id    BIGINT NULL;
ALTER TABLE postes ADD COLUMN IF NOT EXISTS fonction_id BIGINT NULL;

-- Add FK constraints (guarded: skip if constraint already exists)
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_poste_unite') THEN
        ALTER TABLE postes ADD CONSTRAINT fk_poste_unite
            FOREIGN KEY (unite_id) REFERENCES unites_structurelles(id);
    END IF;
END $$;

DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_poste_fonction') THEN
        ALTER TABLE postes ADD CONSTRAINT fk_poste_fonction
            FOREIGN KEY (fonction_id) REFERENCES fonctions(id);
    END IF;
END $$;


-- STEP 2: Migrate data from legacy liaison tables (PostgreSQL syntax)
-- ============================================================================

-- For unite: take the MOST RECENT liaison per poste (latest dateLiaison)
UPDATE postes
SET unite_id = src.unite_id
FROM (
    SELECT lup.poste_id, lup.unite_id
    FROM liaisons_unite_poste lup
    INNER JOIN (
        SELECT poste_id, MAX(date_liaison) AS max_date
        FROM liaisons_unite_poste
        GROUP BY poste_id
    ) latest ON lup.poste_id = latest.poste_id
             AND lup.date_liaison = latest.max_date
) src
WHERE postes.id = src.poste_id
  AND postes.unite_id IS NULL;

-- For fonction: take the MOST RECENT nomination per poste (latest dateNomination)
UPDATE postes
SET fonction_id = src.fonction_id
FROM (
    SELECT pf.poste_id, pf.fonction_id
    FROM post_fonctions pf
    INNER JOIN (
        SELECT poste_id, MAX(date_nomination) AS max_date
        FROM post_fonctions
        GROUP BY poste_id
    ) latest ON pf.poste_id = latest.poste_id
             AND pf.date_nomination = latest.max_date
) src
WHERE postes.id = src.poste_id
  AND postes.fonction_id IS NULL;
