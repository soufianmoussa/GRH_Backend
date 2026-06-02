-- =============================================================================
-- AgentDocument review lifecycle
-- -----------------------------------------------------------------------------
-- Adds review fields so the admin can validate / reject every uploaded agent
-- document (CIN scan, attestation RIB, acte de mariage, acte de naissance,
-- profile picture, …) — not just the legacy OnboardingDocument(CIN).
--
-- All existing rows are treated as PENDING_REVIEW; the admin can re-process
-- them after migration.
-- =============================================================================

ALTER TABLE agent_documents
    ADD COLUMN IF NOT EXISTS status            VARCHAR(30) NOT NULL DEFAULT 'PENDING_REVIEW',
    ADD COLUMN IF NOT EXISTS reviewed_by       VARCHAR(150),
    ADD COLUMN IF NOT EXISTS reviewed_at       TIMESTAMP,
    ADD COLUMN IF NOT EXISTS rejection_reason  VARCHAR(500);

CREATE INDEX IF NOT EXISTS idx_agent_document_status
    ON agent_documents (status);
