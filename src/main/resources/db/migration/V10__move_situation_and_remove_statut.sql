-- Déplacement de la situation familiale vers la table agent, et suppression du statut d'emploi dans matricules

-- 1. Ajout de la situation à l'agent
ALTER TABLE agent 
ADD COLUMN situation VARCHAR(20);

-- Mettre à jour l'agent avec la situation actuelle si possible (si lié à un matricule)
-- (Optionnel) Au cas où certains auraient déjà des matricules, bien qu'on soit au début
UPDATE agent
SET situation = m.situation
FROM matricules m
WHERE agent.matricule = m.matricule;

-- 2. Suppression de situation et statut dans matricules
ALTER TABLE matricules
DROP COLUMN situation,
DROP COLUMN statut;
