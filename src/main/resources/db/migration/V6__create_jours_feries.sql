CREATE TABLE jours_feries (
    id           BIGSERIAL       PRIMARY KEY,
    date         DATE            NOT NULL,
    label        VARCHAR(120)    NOT NULL,
    type         VARCHAR(30),
    recurring    BOOLEAN         NOT NULL DEFAULT FALSE,
    country_code VARCHAR(5)      NOT NULL DEFAULT 'MA',
    CONSTRAINT uk_jour_ferie_date UNIQUE (date)
);
