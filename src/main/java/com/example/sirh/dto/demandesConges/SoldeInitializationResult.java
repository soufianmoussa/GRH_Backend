package com.example.sirh.dto.demandesConges;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Rapport synthétique du traitement d'initialisation automatique
 * des soldes de congé.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SoldeInitializationResult {

    /** Année cible de l'initialisation. */
    private Integer annee;

    /** Nombre total d'agents parcourus. */
    private int agentsProcessed;

    /** Nouveaux soldes créés (tous types confondus). */
    private int soldesCreated;

    /** Soldes existants mis à jour (joursBase recalé). */
    private int soldesUpdated;

    /** Soldes existants laissés inchangés (politique : ignorer). */
    private int soldesSkipped;

    /** Agents en erreur durant le traitement. */
    private int agentsFailed;
}
