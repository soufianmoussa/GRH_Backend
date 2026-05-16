-- V9: Retirer les données personnelles de la table matricules.
-- Le champ 'situation' est CONSERVÉ car utilisé par la validation conjoint
-- dans AgentCreationService.validateConjointRule().
--
-- Colonnes supprimées : prenom, nom, date_naissance, nb_enfant
-- Ces données appartiennent à l'entité Agent, pas au matricule.

ALTER TABLE matricules DROP COLUMN IF EXISTS prenom;
ALTER TABLE matricules DROP COLUMN IF EXISTS nom;
ALTER TABLE matricules DROP COLUMN IF EXISTS date_naissance;
ALTER TABLE matricules DROP COLUMN IF EXISTS nb_enfant;
