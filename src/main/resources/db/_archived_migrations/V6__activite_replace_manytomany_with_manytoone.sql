-- ============================================================================
-- V6: Refactor Activite — replace ManyToMany with ManyToOne to PosteTravail
--
-- BEFORE: Activite <-> PosteTravail was @ManyToMany via join table
--         `relation_poste_activite` (poste_id, activite_id)
-- AFTER:  Activite -> PosteTravail is @ManyToOne via activite.poste_travail_id
-- ============================================================================

-- Step 1: Add the new FK column to activite table
ALTER TABLE activite ADD COLUMN IF NOT EXISTS poste_travail_id BIGINT;

-- Step 2: Add ordre_affichage column
ALTER TABLE activite ADD COLUMN IF NOT EXISTS ordre_affichage INTEGER;

-- Step 3: Widen designation_objet column from 40 to 100 characters
ALTER TABLE activite ALTER COLUMN designation_objet TYPE VARCHAR(100);

-- Step 4: Migrate data from the old join table
-- For each activite, pick one poste_travail (the lowest id if multiple exist)
UPDATE activite a
SET poste_travail_id = (
    SELECT rpa.poste_id
    FROM relation_poste_activite rpa
    WHERE rpa.activite_id = a.id
    ORDER BY rpa.poste_id ASC
    LIMIT 1
)
WHERE a.poste_travail_id IS NULL
  AND EXISTS (
    SELECT 1 FROM relation_poste_activite rpa WHERE rpa.activite_id = a.id
);

-- Step 5: Add FK constraint (guarded)
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_activite_poste_travail') THEN
        ALTER TABLE activite ADD CONSTRAINT fk_activite_poste_travail
            FOREIGN KEY (poste_travail_id) REFERENCES poste_travail(id);
    END IF;
END $$;

-- Step 6: Add index for performance
CREATE INDEX IF NOT EXISTS idx_activite_poste_travail_id
    ON activite(poste_travail_id);
