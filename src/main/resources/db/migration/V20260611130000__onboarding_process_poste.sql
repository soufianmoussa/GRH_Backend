-- Le poste sélectionné par l'Admin lors de l'invitation n'était persisté nulle part : il était
-- seulement validé puis perdu, si bien qu'après validation finale aucune affectation n'était créée.
-- On mémorise désormais le poste prévu sur le dossier d'onboarding pour pouvoir affecter l'agent
-- automatiquement à la validation.
ALTER TABLE onboarding_processes
    ADD COLUMN poste_id BIGINT;

ALTER TABLE onboarding_processes
    ADD CONSTRAINT fk_onboarding_process_poste
        FOREIGN KEY (poste_id) REFERENCES postes (id);
