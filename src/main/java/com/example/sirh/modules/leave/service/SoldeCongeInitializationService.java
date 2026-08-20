package com.example.sirh.modules.leave.service;

import com.example.sirh.modules.leave.dto.SoldeInitializationResult;
import com.example.sirh.modules.agent.entity.Agent;

/**
 * Service dédié à l'initialisation automatique des soldes de congé.
 * <p>
 * Règles :
 * <ul>
 *   <li>Chaque agent possède un solde par type de congé et par année.</li>
 *   <li>Les jours de base proviennent du référentiel {@code types_conge} ({@code defaultBaseDays}), pour chaque type actif.</li>
 *   <li>Si un solde existe déjà pour (agent, année, type) :
 *       <ul>
 *         <li>mode {@code force=false} → on ignore (jamais d'écrasement des ajustements).</li>
 *         <li>mode {@code force=true}  → on recale uniquement {@code joursBase}.</li>
 *       </ul>
 *   </li>
 * </ul>
 */
public interface SoldeCongeInitializationService {

    /**
     * Initialise les soldes de congé pour un agent donné, pour l'année indiquée.
     *
     * @param agentId identifiant de l'agent
     * @param annee   année cible ; {@code null} = année courante
     * @param force   si {@code true}, recale {@code joursBase} des soldes existants
     * @return rapport synthétique du traitement
     */
    SoldeInitializationResult initializeForAgent(Long agentId, Integer annee, boolean force);

    /**
     * Initialise les soldes de congé pour tous les agents existants.
     *
     * @param annee année cible ; {@code null} = année courante
     * @param force si {@code true}, recale {@code joursBase} des soldes existants
     * @return rapport synthétique du traitement
     */
    SoldeInitializationResult initializeForAllAgents(Integer annee, boolean force);

    /**
     * Traite un agent dans une transaction indépendante. Méthode interne
     * utilisée par {@link #initializeForAllAgents(Integer, boolean)} via
     * le proxy Spring, afin qu'un échec sur un agent n'annule pas le lot.
     * <p>
     * Expose la méthode sur l'interface pour contourner la limitation
     * d'auto-invocation des proxys JDK sur les services transactionnels.
     */
    void processOneAgentInNewTx(Agent agent, int year, boolean force, SoldeInitializationResult result);
}
