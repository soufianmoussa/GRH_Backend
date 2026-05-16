-- ============================================================================
-- Migration: Add indexes to support business validation queries
-- Context:   Overlap detection and membership checks for organizational module
-- ============================================================================

-- AffectationAgentPoste: overlap detection by agent + date range
CREATE INDEX IF NOT EXISTS idx_aap_agent_dates
    ON affectations_agent_poste (agent_id, date_debut, date_fin);

-- AffectationAgentPoste: overlap detection by poste + date range
CREATE INDEX IF NOT EXISTS idx_aap_poste_dates
    ON affectations_agent_poste (poste_id, date_debut, date_fin);

-- AffectationAgentPoste: membership check (agent active in a given unite)
-- Covers: existsActiveAffectationForAgentInUnite() via join to postes.unite_id
CREATE INDEX IF NOT EXISTS idx_aap_agent_statut
    ON affectations_agent_poste (agent_id, statut);

-- ResponsableUnite: overlap detection by unite + date range
CREATE INDEX IF NOT EXISTS idx_resp_unite_dates
    ON responsables_unite (unite_id, date_debut, date_fin);

-- Postes: FK lookups for delete protection
CREATE INDEX IF NOT EXISTS idx_poste_unite
    ON postes (unite_id);

CREATE INDEX IF NOT EXISTS idx_poste_fonction
    ON postes (fonction_id);

-- UniteStructurelle: children lookup for delete protection
CREATE INDEX IF NOT EXISTS idx_unite_parent
    ON unites_structurelles (parent_id);
