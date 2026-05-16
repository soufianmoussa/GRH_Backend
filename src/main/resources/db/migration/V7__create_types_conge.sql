CREATE TABLE types_conge (
    id                          BIGSERIAL       PRIMARY KEY,
    code                        VARCHAR(30)     NOT NULL,
    label                       VARCHAR(100)    NOT NULL,
    deductible                  BOOLEAN         NOT NULL DEFAULT FALSE,
    requires_attachment         BOOLEAN         NOT NULL DEFAULT FALSE,
    requires_medical_certificate BOOLEAN        NOT NULL DEFAULT FALSE,
    max_duration_days           INTEGER,
    min_advance_notice_days     INTEGER,
    active                      BOOLEAN         NOT NULL DEFAULT TRUE,
    counts_working_days_only    BOOLEAN         NOT NULL DEFAULT TRUE,
    requires_approval           BOOLEAN         NOT NULL DEFAULT TRUE,
    default_base_days           INTEGER         NOT NULL DEFAULT 0,
    CONSTRAINT uk_type_conge_code UNIQUE (code)
);
