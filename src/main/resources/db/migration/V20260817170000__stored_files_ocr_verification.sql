-- =============================================================================
-- Vérification OCR generique sur les fichiers stockes
-- -----------------------------------------------------------------------------
-- L'onboarding portait deja son verdict OCR sur `onboarding_documents`, sa ligne de
-- revue. Les deux nouveaux usages n'ont pas d'equivalent : une demande de modification
-- (RIB, enfant) et un justificatif de conge sont directement des `stored_files`.
--
-- On attache donc le verdict au FICHIER lui-meme, ce qui rend la verification
-- disponible pour n'importe quel document du systeme sans nouvelle table.
--
--   verification_status       MATCH / MISMATCH / MISSING / ERROR / UNSUPPORTED
--   verification_details_json detail ligne a ligne de la confrontation (DocumentFieldCheck[])
--   verification_message      synthese lisible du verdict
--   verification_confidence   confiance Azure [0..1] sur l'extraction
--   verified_at               horodatage de la derniere analyse
-- =============================================================================

ALTER TABLE stored_files
    ADD COLUMN IF NOT EXISTS verification_status       VARCHAR(40),
    ADD COLUMN IF NOT EXISTS verification_details_json TEXT,
    ADD COLUMN IF NOT EXISTS verification_message      VARCHAR(500),
    ADD COLUMN IF NOT EXISTS verification_confidence   NUMERIC(5,4),
    ADD COLUMN IF NOT EXISTS verified_at               TIMESTAMP;

CREATE INDEX IF NOT EXISTS idx_stored_file_verification_status
    ON stored_files (verification_status);
