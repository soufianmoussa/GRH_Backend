-- =============================================================================
-- Onboarding documents : dé-duplication + traçabilité OCR
-- -----------------------------------------------------------------------------
-- Problème corrigé
--   La revue admin affichait chaque pièce DEUX FOIS : une ligne `onboarding_documents`
--   (créée par le pont de soumission) ET la carte `agent_documents` d'origine. Pire,
--   le pont recréait une ligne à chaque nouveau fichier (ACTE_NAISSANCE ré-téléversé,
--   re-soumission après rejet), accumulant des doublons en base.
--
-- Correctif structurel
--   `onboarding_documents.agent_document_id` matérialise le lien vers la pièce source.
--   Une ligne de revue = une pièce agent (unicité (process_id, agent_document_id)),
--   ce qui rend le pont idempotent et permet de propager la décision de revue
--   (valider / rejeter) vers `agent_documents`.
--
-- OCR (Azure Document Intelligence)
--   Les colonnes extracted_data_json / confidence_score / verification_status /
--   verification_errors_json / manual_override existaient déjà (V20260517130000)
--   mais n'étaient jamais alimentées. On ajoute seulement l'horodatage d'analyse.
-- =============================================================================

ALTER TABLE onboarding_documents
    ADD COLUMN IF NOT EXISTS agent_document_id BIGINT,
    ADD COLUMN IF NOT EXISTS analyzed_at       TIMESTAMP;

-- 1) Rattacher les lignes existantes à leur pièce agent via le fichier partagé.
UPDATE onboarding_documents od
SET agent_document_id = sf.agent_document_id
FROM stored_files sf
WHERE sf.id = od.stored_file_id
  AND sf.agent_document_id IS NOT NULL
  AND od.agent_document_id IS NULL;

-- 2) Purger les doublons hérités : on conserve la ligne la plus ancienne (celle qui
--    porte l'historique de revue), on supprime les rééditions.
DELETE FROM onboarding_documents od
    USING onboarding_documents keep
WHERE od.agent_document_id IS NOT NULL
  AND keep.agent_document_id = od.agent_document_id
  AND keep.process_id = od.process_id
  AND keep.id < od.id;

DELETE FROM onboarding_documents od
    USING onboarding_documents keep
WHERE od.stored_file_id IS NOT NULL
  AND keep.stored_file_id = od.stored_file_id
  AND keep.process_id = od.process_id
  AND keep.id < od.id;

-- 3) Contraintes : une pièce agent ne peut alimenter qu'une seule ligne de revue.
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_onboarding_document_agent_document') THEN
        ALTER TABLE onboarding_documents
            ADD CONSTRAINT fk_onboarding_document_agent_document
                FOREIGN KEY (agent_document_id) REFERENCES agent_documents (id) ON DELETE CASCADE;
    END IF;
END $$;

CREATE UNIQUE INDEX IF NOT EXISTS uk_onboarding_document_source
    ON onboarding_documents (process_id, agent_document_id)
    WHERE agent_document_id IS NOT NULL;
