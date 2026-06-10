-- Le RIB marocain comporte 24 chiffres, mais la colonne avait été créée en VARCHAR(20)
-- (V8), ce qui provoquait une erreur générique de troncature ("la valeur saisie dépasse
-- la taille maximale autorisée") dès qu'un RIB valide était saisi dans l'étape Coordonnées.
-- On aligne la colonne sur la réalité métier (24) ; le DTO et le frontend sont alignés sur la même valeur.
ALTER TABLE agent_coordonnees_bancaires
    ALTER COLUMN rib TYPE VARCHAR(24);
