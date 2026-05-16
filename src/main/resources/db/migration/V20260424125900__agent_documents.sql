-- V24: Generic per-agent documents (CIN, passeport, contrat, ...) with optional attached file.

CREATE TABLE IF NOT EXISTS agent_documents (
    id            BIGSERIAL PRIMARY KEY,
    agent_id      BIGINT       NOT NULL,
    document_type VARCHAR(40)  NOT NULL,
    title         VARCHAR(150) NOT NULL,
    description   VARCHAR(500),
    issued_at     DATE,
    expires_at    DATE,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_agent_document_agent FOREIGN KEY (agent_id) REFERENCES agent(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_agent_document_agent ON agent_documents(agent_id);
CREATE INDEX IF NOT EXISTS idx_agent_document_type  ON agent_documents(document_type);

-- Link stored_files to an optional agent_document (1 file per document).
ALTER TABLE stored_files ADD COLUMN IF NOT EXISTS agent_document_id BIGINT;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.table_constraints
                   WHERE constraint_name = 'fk_stored_file_agent_document') THEN
        ALTER TABLE stored_files ADD CONSTRAINT fk_stored_file_agent_document
            FOREIGN KEY (agent_document_id) REFERENCES agent_documents(id);
    END IF;
END$$;

CREATE INDEX IF NOT EXISTS idx_stored_file_agent_document ON stored_files(agent_document_id);
