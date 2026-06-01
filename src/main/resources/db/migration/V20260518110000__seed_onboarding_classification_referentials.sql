-- Seed the business classification values used by smart onboarding.
-- These values are intentionally limited to the list validated for the onboarding UI.

INSERT INTO grades (code, libelle, description, cadre, corps, administration, active)
VALUES
    ('ADM_AA_4', 'Adjoint administratif 4e grade', 'Echelle 6', 'Administration', 'Administration', 'Administration', TRUE),
    ('ADM_AA_3', 'Adjoint administratif 3e grade', 'Echelle 7', 'Administration', 'Administration', 'Administration', TRUE),
    ('ADM_RED_4', 'Redacteur 4e grade', 'Echelle 8', 'Administration', 'Redacteurs', 'Administration', TRUE),
    ('ADM_RED_3', 'Redacteur 3e grade', 'Echelle 9', 'Administration', 'Redacteurs', 'Administration', TRUE),
    ('ADM_ADMIN_3', 'Administrateur 3e grade', 'Echelle 10', 'Administration', 'Administrateurs', 'Administration', TRUE),
    ('ADM_ADMIN_2', 'Administrateur 2e grade', 'Echelle 11', 'Administration', 'Administrateurs', 'Administration', TRUE),
    ('ADM_ADMIN_1', 'Administrateur 1er grade', 'Hors Echelle', 'Administration', 'Administrateurs', 'Administration', TRUE),
    ('TECH_4', 'Technicien 4e grade', 'Echelle 8', 'Techniciens', 'Techniciens', 'Administration', TRUE),
    ('TECH_3', 'Technicien 3e grade', 'Echelle 9', 'Techniciens', 'Techniciens', 'Administration', TRUE),
    ('TECH_2', 'Technicien 2e grade', 'Echelle 10', 'Techniciens', 'Techniciens', 'Administration', TRUE),
    ('TECH_1', 'Technicien 1er grade', 'Echelle 11', 'Techniciens', 'Techniciens', 'Administration', TRUE),
    ('ING_ETAT_1', 'Ingenieur d Etat 1er grade', 'Echelle 11', 'Ingenieurs', 'Ingenieurs', 'Administration', TRUE),
    ('ING_PRINCIPAL', 'Ingenieur principal', 'Hors Echelle', 'Ingenieurs', 'Ingenieurs', 'Administration', TRUE),
    ('ENS_PRIMAIRE', 'Professeur enseignement primaire', 'Echelle 10', 'Enseignement', 'Enseignants', 'Enseignement', TRUE),
    ('ENS_SECONDAIRE', 'Professeur enseignement secondaire', 'Echelle 10', 'Enseignement', 'Enseignants', 'Enseignement', TRUE),
    ('ENS_AGREGE', 'Professeur agrege', 'Echelle 11', 'Enseignement', 'Enseignants', 'Enseignement', TRUE),
    ('ENS_INSPECTEUR', 'Inspecteur', 'Hors Echelle', 'Enseignement', 'Inspection', 'Enseignement', TRUE),
    ('SANTE_INFIRMIER', 'Infirmier', 'Echelle 10', 'Sante', 'Infirmiers', 'Sante', TRUE),
    ('SANTE_MEDECIN', 'Medecin', 'Echelle 11', 'Sante', 'Medecins', 'Sante', TRUE),
    ('SANTE_PHARMACIEN', 'Pharmacien', 'Echelle 11', 'Sante', 'Pharmaciens', 'Sante', TRUE),
    ('SANTE_CHIRURGIEN', 'Chirurgien', 'Hors Echelle', 'Sante', 'Medecins', 'Sante', TRUE),
    ('JUST_GREFFIER', 'Greffier', 'Echelle 8 a 10', 'Justice et securite', 'Greffe', 'Justice', TRUE),
    ('SEC_COMMISSAIRE', 'Commissaire', 'Echelle 11', 'Justice et securite', 'Police', 'Securite', TRUE),
    ('SEC_OFFICIER_POLICE', 'Officier de police', 'Echelle 10', 'Justice et securite', 'Police', 'Securite', TRUE),
    ('JUST_MAGISTRAT', 'Magistrat', 'Hors Echelle', 'Justice et securite', 'Magistrature', 'Justice', TRUE)
ON CONFLICT (code) DO UPDATE
SET libelle = EXCLUDED.libelle,
    description = EXCLUDED.description,
    cadre = EXCLUDED.cadre,
    corps = EXCLUDED.corps,
    administration = EXCLUDED.administration,
    active = TRUE,
    updated_at = CURRENT_TIMESTAMP;

INSERT INTO situation_echelle (echelle, description)
SELECT 'HORS', 'Hors Echelle - Haute responsabilite'
WHERE NOT EXISTS (
    SELECT 1 FROM situation_echelle
    WHERE UPPER(echelle) = 'HORS'
       OR LOWER(description) LIKE '%hors echelle%'
);

DO $$
DECLARE
    echelle_row RECORD;
BEGIN
    FOR echelle_row IN
        SELECT id, echelle
        FROM situation_echelle
        WHERE (echelle ~ '^[0-9]+$' AND echelle::INTEGER BETWEEN 1 AND 11)
           OR UPPER(echelle) = 'HORS'
           OR LOWER(description) LIKE '%hors echelle%'
    LOOP
        INSERT INTO situation_echelons (echelon, description, echelle_id)
        SELECT '11', 'Echelon 11 de l''echelle ' || echelle_row.echelle, echelle_row.id
        WHERE NOT EXISTS (
            SELECT 1 FROM situation_echelons
            WHERE echelle_id = echelle_row.id
              AND echelon = '11'
        );

        INSERT INTO situation_echelons (echelon, description, echelle_id)
        SELECT 'EXC', 'Echelon exceptionnel de l''echelle ' || echelle_row.echelle, echelle_row.id
        WHERE NOT EXISTS (
            SELECT 1 FROM situation_echelons
            WHERE echelle_id = echelle_row.id
              AND (UPPER(echelon) = 'EXC' OR LOWER(description) LIKE '%exceptionnel%')
        );
    END LOOP;
END$$;

