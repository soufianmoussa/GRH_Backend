package com.example.sirh.modules.leave.service.impl;

import com.example.sirh.modules.leave.dto.SoldeInitializationResult;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.leave.entity.HistoriqueSoldeCongeEntity;
import com.example.sirh.modules.leave.entity.SoldeCongeEntity;
import com.example.sirh.modules.leave.entity.TypeCongeEntity;
import com.example.sirh.modules.leave.enums.TypeOperationSoldeConge;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.leave.repository.HistoriqueSoldeCongeRepository;
import com.example.sirh.modules.leave.repository.SoldeCongeRepository;
import com.example.sirh.modules.leave.repository.TypeCongeRepository;
import com.example.sirh.modules.leave.service.SoldeCongeInitializationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Implémentation du service d'initialisation des soldes de congé.
 *
 * <p>Chaque agent est traité dans une transaction indépendante
 * ({@link Propagation#REQUIRES_NEW}) pour qu'une erreur sur un agent ne
 * fasse pas échouer tout le lot. La contrainte unique
 * {@code (agent_id, annee, type_conge)} protège contre les doublons,
 * y compris en cas d'exécution concurrente.
 */
@Slf4j
@Service
public class SoldeCongeInitializationServiceImpl implements SoldeCongeInitializationService {

    private final AgentRepository agentRepository;
    private final SoldeCongeRepository soldeCongeRepository;
    private final HistoriqueSoldeCongeRepository historiqueRepository;
    private final TypeCongeRepository typeCongeRepository;

    /**
     * Auto-injection du proxy Spring pour bénéficier de
     * {@link Propagation#REQUIRES_NEW} malgré l'invocation interne.
     */
    private final SoldeCongeInitializationService self;

    @Autowired
    public SoldeCongeInitializationServiceImpl(
            AgentRepository agentRepository,
            SoldeCongeRepository soldeCongeRepository,
            HistoriqueSoldeCongeRepository historiqueRepository,
            TypeCongeRepository typeCongeRepository,
            @Lazy SoldeCongeInitializationService self) {
        this.agentRepository = agentRepository;
        this.soldeCongeRepository = soldeCongeRepository;
        this.historiqueRepository = historiqueRepository;
        this.typeCongeRepository = typeCongeRepository;
        this.self = self;
    }

    @Override
    @Transactional
    public SoldeInitializationResult initializeForAgent(Long agentId, Integer annee, boolean force) {

        int year = resolveYear(annee);

        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent introuvable, id=" + agentId));

        SoldeInitializationResult result = SoldeInitializationResult.builder()
                .annee(year)
                .agentsProcessed(0)
                .soldesCreated(0)
                .soldesUpdated(0)
                .soldesSkipped(0)
                .agentsFailed(0)
                .build();

        processAgent(agent, year, force, result);

        log.info("Init soldes (agent id={}) année={} → créés={}, mis à jour={}, ignorés={}",
                agentId, year, result.getSoldesCreated(), result.getSoldesUpdated(), result.getSoldesSkipped());

        return result;
    }

    @Override
    @Transactional(propagation = Propagation.NEVER)
    public SoldeInitializationResult initializeForAllAgents(Integer annee, boolean force) {

        int year = resolveYear(annee);
        long start = System.currentTimeMillis();

        List<Agent> agents = agentRepository.findAll();
        log.info("Init soldes global : {} agent(s) à traiter pour l'année {} (force={})",
                agents.size(), year, force);

        SoldeInitializationResult result = SoldeInitializationResult.builder()
                .annee(year)
                .agentsProcessed(0)
                .soldesCreated(0)
                .soldesUpdated(0)
                .soldesSkipped(0)
                .agentsFailed(0)
                .build();

        for (Agent agent : agents) {
            try {
                // Passage par le proxy Spring (self) pour que REQUIRES_NEW
                // soit réellement appliqué.
                self.processOneAgentInNewTx(agent, year, force, result);
            } catch (Exception ex) {
                result.setAgentsFailed(result.getAgentsFailed() + 1);
                log.error("Init soldes : échec pour l'agent id={} matricule={} : {}",
                        agent.getId(), agent.getMatricule(), ex.getMessage(), ex);
            }
        }

        long elapsed = System.currentTimeMillis() - start;
        log.info("Init soldes global terminé en {} ms → agents traités={}, créés={}, mis à jour={}, ignorés={}, erreurs={}",
                elapsed,
                result.getAgentsProcessed(),
                result.getSoldesCreated(),
                result.getSoldesUpdated(),
                result.getSoldesSkipped(),
                result.getAgentsFailed());

        return result;
    }

    // ─────────────── internals ───────────────

    /**
     * Traite un agent dans une transaction isolée : un échec sur un agent
     * (contrainte, donnée invalide…) ne casse pas le lot entier.
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void processOneAgentInNewTx(Agent agent, int year, boolean force, SoldeInitializationResult result) {
        processAgent(agent, year, force, result);
    }

    private void processAgent(Agent agent, int year, boolean force, SoldeInitializationResult result) {

        result.setAgentsProcessed(result.getAgentsProcessed() + 1);

        // Les types de congé sont administrables : on initialise un solde pour chaque type ACTIF
        // du référentiel, et non plus pour une liste figée dans le code. Un type ajouté par
        // l'administration est donc pris en compte au prochain lancement de l'initialisation.
        for (TypeCongeEntity typeConge : typeCongeRepository.findByActiveTrue()) {

            String type = typeConge.getCode();
            int baseDays = typeConge.getDefaultBaseDays() == null ? 0 : typeConge.getDefaultBaseDays();

            Optional<SoldeCongeEntity> existing =
                    soldeCongeRepository.findByAgentIdAndAnneeAndTypeConge(agent.getId(), year, type);

            if (existing.isPresent()) {

                if (!force) {
                    result.setSoldesSkipped(result.getSoldesSkipped() + 1);
                    continue;
                }

                SoldeCongeEntity entity = existing.get();
                int before = totalSolde(entity);
                int previousBase = entity.getJoursBase() == null ? 0 : entity.getJoursBase();

                if (previousBase == baseDays) {
                    // Rien à changer, on évite un save inutile + une entrée d'historique bruitée
                    result.setSoldesSkipped(result.getSoldesSkipped() + 1);
                    continue;
                }

                entity.setJoursBase(baseDays);
                SoldeCongeEntity saved = soldeCongeRepository.save(entity);
                int after = totalSolde(saved);

                writeHistory(saved, before, after - before, after,
                        "Recalage automatique des jours de base (force=true)");

                result.setSoldesUpdated(result.getSoldesUpdated() + 1);
                continue;
            }

            // Pas d'existant → on crée.
            SoldeCongeEntity entity = SoldeCongeEntity.builder()
                    .agent(agent)
                    .annee(year)
                    .typeConge(type)
                    .joursBase(baseDays)
                    .joursReportes(0)
                    .joursAjustement(0)
                    .ouvertLe(LocalDate.now())
                    .premierAnneeEligible(false)
                    .build();

            try {
                SoldeCongeEntity saved = soldeCongeRepository.save(entity);
                int after = totalSolde(saved);

                writeHistory(saved, 0, after, after,
                        "Initialisation automatique du solde");

                result.setSoldesCreated(result.getSoldesCreated() + 1);
            } catch (DataIntegrityViolationException dup) {
                // Création concurrente : la contrainte unique a parlé. Safe, on ignore.
                log.warn("Init soldes : solde déjà créé en parallèle pour agent id={} type={} année={}",
                        agent.getId(), type, year);
                result.setSoldesSkipped(result.getSoldesSkipped() + 1);
            }
        }
    }

    private int resolveYear(Integer annee) {
        return annee != null ? annee : LocalDate.now().getYear();
    }

    private int totalSolde(SoldeCongeEntity entity) {
        int base = entity.getJoursBase() == null ? 0 : entity.getJoursBase();
        int reportes = entity.getJoursReportes() == null ? 0 : entity.getJoursReportes();
        int ajust = entity.getJoursAjustement() == null ? 0 : entity.getJoursAjustement();
        return base + reportes + ajust;
    }

    private void writeHistory(SoldeCongeEntity solde, int before, int variation, int after, String commentaire) {
        HistoriqueSoldeCongeEntity hist = HistoriqueSoldeCongeEntity.builder()
                .agent(solde.getAgent())
                .annee(solde.getAnnee())
                .typeConge(solde.getTypeConge())
                .typeOperation(TypeOperationSoldeConge.INITIALISATION)
                .ancienneValeur(before)
                .variation(variation)
                .nouvelleValeur(after)
                .commentaire(commentaire)
                .updatedBy("system")
                .build();
        historiqueRepository.save(hist);
    }
}
