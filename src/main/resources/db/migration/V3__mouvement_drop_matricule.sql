-- V3: Drop matricule column from mouvement (now derived from agent relationship)
ALTER TABLE mouvement DROP COLUMN IF EXISTS matricule;
