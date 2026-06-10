-- Soft-delete / archivage des unités structurelles et des postes.
-- Une valeur NULL signifie « actif » ; une date signifie « archivé à cette date ».
ALTER TABLE unites_structurelles ADD COLUMN date_archive DATE NULL;
ALTER TABLE postes               ADD COLUMN date_archive DATE NULL;
